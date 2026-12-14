package com.example.domain

import com.example.data.local.AccountEntity
import com.example.data.local.AppSettingsEntity
import com.example.data.local.DocumentStatus
import com.example.data.local.InvoiceEntity
import com.example.data.local.InvoiceType
import com.example.data.local.PartyType
import com.example.data.local.VoucherEntity
import com.example.data.local.VoucherType
import java.util.Calendar

enum class CustomerBehaviorTier(
    val code: String,
    val stars: Int,
    val titleAr: String,
    val titleEn: String,
    val starsLabel: String,
    val badgeAr: String,
    val badgeEn: String
) {
    GOLDEN(
        code = "GOLDEN",
        stars = 5,
        titleAr = "ذهبي ملتزم",
        titleEn = "Golden Loyal",
        starsLabel = "★★★★★",
        badgeAr = "★★★★★ ذهبي ملتزم",
        badgeEn = "★★★★★ Golden"
    ),
    REGULAR(
        code = "REGULAR",
        stars = 4,
        titleAr = "عادي ملتزم",
        titleEn = "Regular",
        starsLabel = "★★★★☆",
        badgeAr = "★★★★☆ عادي ملتزم",
        badgeEn = "★★★★☆ Regular"
    ),
    STOPPED(
        code = "STOPPED",
        stars = 3,
        titleAr = "متوقف عن الشراء",
        titleEn = "Inactive / Stopped",
        starsLabel = "★★★☆☆",
        badgeAr = "★★★☆☆ متوقف عن الشراء",
        badgeEn = "★★★☆☆ Inactive"
    ),
    DELINQUENT(
        code = "DELINQUENT",
        stars = 2,
        titleAr = "مماطل متأخر",
        titleEn = "Delinquent / Overdue",
        starsLabel = "★★☆☆☆",
        badgeAr = "★★☆☆☆ مماطل متأخر",
        badgeEn = "★★☆☆☆ Overdue"
    ),
    BLOCKED_CREDIT(
        code = "BLOCKED_CREDIT",
        stars = 1,
        titleAr = "محظور آجل",
        titleEn = "Credit Blocked",
        starsLabel = "★☆☆☆☆",
        badgeAr = "★☆☆☆☆ محظور آجل",
        badgeEn = "★☆☆☆☆ Blocked"
    );

    companion object {
        fun fromCodeOrNull(code: String?): CustomerBehaviorTier? {
            if (code.isNullOrBlank()) return null
            return entries.firstOrNull { it.code.equals(code.trim(), ignoreCase = true) }
        }
    }
}

data class CustomerBehaviorStatus(
    val accountId: Long,
    val tier: CustomerBehaviorTier,
    val isManualOverride: Boolean,
    val lastPurchaseAt: Long?,
    val daysSinceLastPurchase: Int?,
    val overdueDays: Int,
    val daysUntilDue: Int?,
    val isDueSoon: Boolean,
    val isOverdue: Boolean,
    val dueReminderLabelAr: String,
    val dueReminderLabelEn: String,
    val totalPurchasesCount: Int,
    val totalBilled: Double,
    val totalPaidVouchers: Double,
    val paidPercent: Double
)

object CustomerBehaviorEvaluator {

    private const val DAY_MS = 86_400_000L

    private fun startOfDayUtcSafe(millis: Long): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = millis
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun evaluateAccount(
        account: AccountEntity,
        accountInvoices: List<InvoiceEntity>,
        accountVouchers: List<VoucherEntity>,
        settings: AppSettingsEntity,
        nowMillis: Long = System.currentTimeMillis()
    ): CustomerBehaviorStatus {
        val todayStart = startOfDayUtcSafe(nowMillis)
        val goldenMaxDelay = settings.goldenMaxDelayDays.coerceIn(0, 60)
        val delinquentMinDelay = settings.delinquentMinDelayDays.coerceIn(1, 180)
        val stoppedDays = settings.stoppedInactiveDays.coerceIn(7, 365)
        val dueReminderDays = settings.dueReminderDaysBefore.coerceIn(1, 14)

        val approvedSales = accountInvoices.filter {
            it.invoiceType == InvoiceType.SALE &&
                it.status == DocumentStatus.APPROVED &&
                !it.isReturn
        }
        val approvedSaleReturns = accountInvoices.filter {
            it.invoiceType == InvoiceType.SALE &&
                it.status == DocumentStatus.APPROVED &&
                it.isReturn
        }
        val approvedPurchases = accountInvoices.filter {
            it.invoiceType == InvoiceType.PURCHASE &&
                it.status == DocumentStatus.APPROVED &&
                !it.isReturn
        }
        val approvedReceipts = accountVouchers.filter {
            it.voucherType == VoucherType.RECEIPT &&
                it.status == DocumentStatus.APPROVED
        }

        val relevantDocs = if (account.partyType == PartyType.SUPPLIER) approvedPurchases else approvedSales
        val lastPurchaseAt = relevantDocs.maxOfOrNull { it.createdAt }
        val daysSinceLastPurchase = lastPurchaseAt?.let {
            ((todayStart - startOfDayUtcSafe(it)) / DAY_MS).toInt().coerceAtLeast(0)
        }

        val grossBilled = MoneyMath.round2(
            approvedSales.sumOf { it.totalAmount } - approvedSaleReturns.sumOf { it.totalAmount }
        ).coerceAtLeast(0.0)
        val totalInvoicePaid = MoneyMath.round2(
            approvedSales.sumOf { it.paidAmount } - approvedSaleReturns.sumOf { it.paidAmount }
        ).coerceAtLeast(0.0)
        val totalVoucherPaid = MoneyMath.round2(approvedReceipts.sumOf { it.amount }).coerceAtLeast(0.0)
        val effectivePaid = MoneyMath.round2(totalInvoicePaid + totalVoucherPaid)
        val totalExposure = maxOf(grossBilled, account.balance.coerceAtLeast(0.0))
        val paidPercent = when {
            account.balance <= 0.005 -> 100.0
            totalExposure > 0.005 -> ((totalExposure - account.balance.coerceAtLeast(0.0)) / totalExposure * 100.0).coerceIn(0.0, 100.0)
            else -> 100.0
        }

        val dueDate = account.dueDate
        val daysUntilDue: Int? = if (dueDate != null && account.balance > 0.005) {
            ((startOfDayUtcSafe(dueDate) - todayStart) / DAY_MS).toInt()
        } else null

        val fallbackCreditAgeOverdue: Int = if (dueDate == null && account.balance > 0.005) {
            val oldestCreditSale = approvedSales
                .filter { it.remainingAmount > 0.005 }
                .minByOrNull { it.createdAt }
            if (oldestCreditSale != null) {
                val ageDays = ((todayStart - startOfDayUtcSafe(oldestCreditSale.createdAt)) / DAY_MS).toInt()
                (ageDays - 30).coerceAtLeast(0)
            } else 0
        } else 0

        val overdueDays = when {
            daysUntilDue != null && daysUntilDue < 0 -> -daysUntilDue
            dueDate == null -> fallbackCreditAgeOverdue
            else -> 0
        }

        val isOverdue = overdueDays > 0 && account.balance > 0.005
        val isDueSoon = daysUntilDue != null && daysUntilDue in 0..dueReminderDays && account.balance > 0.005

        val manualTier = CustomerBehaviorTier.fromCodeOrNull(account.manualBehaviorTier)
        val computedTier = manualTier ?: when {
            account.partyType == PartyType.SUPPLIER -> {
                if (account.balance > 0.005 && overdueDays >= delinquentMinDelay) {
                    CustomerBehaviorTier.DELINQUENT
                } else {
                    CustomerBehaviorTier.REGULAR
                }
            }
            account.creditLimit > 0.0 &&
                account.balance > account.creditLimit * 1.25 &&
                overdueDays >= delinquentMinDelay * 2 -> CustomerBehaviorTier.BLOCKED_CREDIT
            overdueDays >= delinquentMinDelay && account.balance > 0.005 -> CustomerBehaviorTier.DELINQUENT
            daysSinceLastPurchase != null &&
                daysSinceLastPurchase >= stoppedDays &&
                account.balance <= 0.005 -> CustomerBehaviorTier.STOPPED
            overdueDays <= goldenMaxDelay &&
                account.balance >= 0.0 &&
                (approvedSales.size >= 2 || (grossBilled > 0.005 && paidPercent >= 85.0)) -> CustomerBehaviorTier.GOLDEN
            else -> CustomerBehaviorTier.REGULAR
        }

        val dueLabelAr = when {
            daysUntilDue != null && daysUntilDue < 0 -> "متأخر ${-daysUntilDue} يوم"
            daysUntilDue == 0 -> "يستحق اليوم"
            daysUntilDue != null && daysUntilDue <= dueReminderDays -> "يستحق خلال $daysUntilDue يوم"
            daysUntilDue != null -> "استحقاق ${MoneyMath.formatDate(dueDate!!)}"
            overdueDays > 0 -> "متأخر $overdueDays يوم"
            else -> ""
        }
        val dueLabelEn = when {
            daysUntilDue != null && daysUntilDue < 0 -> "${-daysUntilDue}d overdue"
            daysUntilDue == 0 -> "Due today"
            daysUntilDue != null && daysUntilDue <= dueReminderDays -> "Due in ${daysUntilDue}d"
            daysUntilDue != null -> "Due ${MoneyMath.formatDate(dueDate!!)}"
            overdueDays > 0 -> "${overdueDays}d overdue"
            else -> ""
        }

        return CustomerBehaviorStatus(
            accountId = account.id,
            tier = computedTier,
            isManualOverride = manualTier != null,
            lastPurchaseAt = lastPurchaseAt,
            daysSinceLastPurchase = daysSinceLastPurchase,
            overdueDays = overdueDays,
            daysUntilDue = daysUntilDue,
            isDueSoon = isDueSoon,
            isOverdue = isOverdue,
            dueReminderLabelAr = dueLabelAr,
            dueReminderLabelEn = dueLabelEn,
            totalPurchasesCount = relevantDocs.size,
            totalBilled = grossBilled,
            totalPaidVouchers = effectivePaid,
            paidPercent = MoneyMath.round2(paidPercent)
        )
    }

    fun evaluateAll(
        accounts: List<AccountEntity>,
        invoices: List<InvoiceEntity>,
        vouchers: List<VoucherEntity>,
        settings: AppSettingsEntity,
        nowMillis: Long = System.currentTimeMillis()
    ): Map<Long, CustomerBehaviorStatus> {
        val invoicesByAccount = invoices.filter { it.accountId != null }.groupBy { it.accountId!! }
        val vouchersByAccount = vouchers.filter { it.accountId != null }.groupBy { it.accountId!! }
        return accounts.associate { acc ->
            acc.id to evaluateAccount(
                account = acc,
                accountInvoices = invoicesByAccount[acc.id].orEmpty(),
                accountVouchers = vouchersByAccount[acc.id].orEmpty(),
                settings = settings,
                nowMillis = nowMillis
            )
        }
    }
}
