package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

object PartyType {
    const val CUSTOMER = "CUSTOMER"
    const val SUPPLIER = "SUPPLIER"
}

object AccountTier {
    const val RETAIL = "RETAIL"
    const val WHOLESALE = "WHOLESALE"
    const val VIP = "VIP"

    fun labelAr(tier: String): String = when (tier) {
        WHOLESALE -> "جملة"
        VIP -> "عميل مميز"
        else -> "قطاعي"
    }
}

object InvoiceType {
    const val SALE = "SALE"
    const val PURCHASE = "PURCHASE"
    const val SPOILAGE = "SPOILAGE"
}

object PaymentMethod {
    const val CASH = "CASH"
    const val CARD_BANK = "CARD_BANK"
    const val CREDIT = "CREDIT"
    const val PARTIAL = "PARTIAL"
}

object DocumentStatus {
    const val APPROVED = "APPROVED"
    const val CANCELLED = "CANCELLED"
    const val QUOTATION = "QUOTATION"
}

object VoucherType {
    const val RECEIPT = "RECEIPT"
    const val PAYMENT = "PAYMENT"
}

object MessageChannel {
    const val WHATSAPP = "WHATSAPP"
    const val SMS = "SMS"
}

object TemplateMode {
    const val VARIABLE = "VARIABLE"
    const val UNIFIED = "UNIFIED"
}

object UserRole {
    const val ADMIN = "ADMIN"
    const val CASHIER = "CASHIER"
}

object CostingMethod {
    const val WAC = "WAC"
    const val FIFO = "FIFO"
    const val FEFO = "FEFO"

    fun labelAr(code: String): String = when (code) {
        FIFO -> "الوارد أولاً يُصرف أولاً (FIFO)"
        FEFO -> "الأقرب انتهاءً يُصرف أولاً (FEFO)"
        else -> "المتوسط المرجح (WAC)"
    }
}

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val activeActivityId: Long = 0L,
    val multiActivityEnabled: Boolean = false,
    val cloudBackupEnabled: Boolean = false,
    val lastBackupAt: Long? = null,
    val themeMode: String = "SYSTEM",
    val thermalWidthMm: Int = 80,
    val rbacEnabled: Boolean = false,
    val adminPin: String = "1234",
    val cashierPin: String = "0000",
    val activeRole: String = UserRole.ADMIN,
    val vatEnabled: Boolean = false,
    val vatRatePercent: Double = 15.0,
    val vatInclusive: Boolean = true,
    val secondaryCurrency: String = "",
    val exchangeRate: Double = 1.0,
    val closedBeforeMillis: Long = 0L,
    val preventBelowCostSale: Boolean = false,
    val enforceCreditLimit: Boolean = false,
    val allowOutOfStockSale: Boolean = false,
    val schoolPaymentThresholdPercent: Double = 50.0,
    val expiryAlertDays: Int = 90,
    val fontFamily: String = "CAIRO",
    val fontScale: Float = 1.0f,
    val boldTextMode: Boolean = false,
    val colorPalette: String = "EMERALD",
    val appLanguage: String = "ar",
    val showDecimals: Boolean = false,
    val driveAccountEmail: String = "",
    val driveAutoBackupDaily: Boolean = false,
    val driveDeleteOldAfterUpload: Boolean = false,
    val driveFolderId: String = "",
    val lastDriveBackupAt: Long? = null,
    val lastDriveBackupStatus: String = "",
    val costingMethod: String = CostingMethod.WAC,
    val enforceSystemPrice: Boolean = false,
    val enableProfitMarginCheck: Boolean = false,
    val minProfitMarginPercent: Double = 10.0,
    val goldenMaxDelayDays: Int = 7,
    val delinquentMinDelayDays: Int = 15,
    val stoppedInactiveDays: Int = 60,
    val dueReminderDaysBefore: Int = 3
)

@Entity(
    tableName = "currencies",
    indices = [Index(value = ["activityId", "symbol"])]
)
data class CurrencyEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val activityId: Long,
    val code: String,
    val symbol: String,
    val nameAr: String,
    val nameEn: String,
    val rateToBase: Double = 1.0,
    val isBase: Boolean = false,
    val isActive: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "activities")
data class ActivityProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val businessName: String,
    val senderName: String,
    val currencySymbol: String,
    val activityType: String,
    val uiConfigJson: String = "",
    val phoneNumbers: String = "",
    val businessAddress: String = "",
    val footerNote: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "items",
    indices = [
        Index(value = ["activityId", "name"]),
        Index(value = ["activityId", "barcode"]),
        Index(value = ["activityId", "stockQuantity"]),
        Index(value = ["activityId", "expiryDate"])
    ]
)
data class ItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val activityId: Long,
    val name: String,
    val barcode: String = "",
    val unit: String = "قطعة",
    val purchasePrice: Double = 0.0,
    val sellingPrice: Double = 0.0,
    val wholesalePrice: Double = 0.0,
    val secondaryUnit: String = "",
    val unitConversionFactor: Double = 1.0,
    val scientificName: String = "",
    val isFavorite: Boolean = false,
    val stockQuantity: Double = 0.0,
    val minStockAlert: Double = 5.0,
    val isService: Boolean = false,
    val batchNumber: String = "",
    val expiryDate: Long? = null,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "item_batches",
    indices = [
        Index(value = ["activityId", "itemId"]),
        Index(value = ["activityId", "expiryDate"]),
        Index(value = ["purchaseInvoiceId"])
    ]
)
data class ItemBatchEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val activityId: Long,
    val itemId: Long,
    val batchNumber: String = "",
    val expiryDate: Long? = null,
    val unitCostBase: Double = 0.0,
    val initialQtyBase: Double = 0.0,
    val remainingQtyBase: Double = 0.0,
    val receivedAt: Long = System.currentTimeMillis(),
    val purchaseInvoiceId: Long? = null,
    val notes: String = ""
)

@Entity(
    tableName = "accounts",
    indices = [
        Index(value = ["activityId", "partyType", "name"]),
        Index(value = ["activityId", "balance"]),
        Index(value = ["activityId", "phone"])
    ]
)
data class AccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val activityId: Long,
    val partyType: String = PartyType.CUSTOMER,
    val name: String,
    val phone: String = "",
    val notes: String = "",
    val balance: Double = 0.0,
    val creditLimit: Double = 0.0,
    val dueDate: Long? = null,
    val tier: String = AccountTier.RETAIL,
    val groupTag: String = "",
    val subscriptionEndDate: Long? = null,
    val loyaltyPoints: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val manualBehaviorTier: String = ""
)

@Entity(
    tableName = "invoices",
    indices = [
        Index(value = ["activityId", "createdAt"]),
        Index(value = ["activityId", "accountId", "createdAt"]),
        Index(value = ["activityId", "status"]),
        Index(value = ["activityId", "invoiceType"])
    ]
)
data class InvoiceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val activityId: Long,
    val invoiceNumber: String,
    val invoiceType: String = InvoiceType.SALE,
    val accountId: Long? = null,
    val accountNameSnapshot: String = "عميل نقدي",
    val paymentMethod: String = PaymentMethod.CASH,
    val subtotal: Double,
    val discount: Double = 0.0,
    val vatAmount: Double = 0.0,
    val totalAmount: Double,
    val paidAmount: Double,
    val remainingAmount: Double,
    val cashReceived: Double = 0.0,
    val status: String = DocumentStatus.APPROVED,
    val isReturn: Boolean = false,
    val parentInvoiceId: Long? = null,
    val cancelReason: String? = null,
    val cancelledAt: Long? = null,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val paymentCurrency: String = "",
    val exchangeRateToBase: Double = 1.0,
    val foreignTotalAmount: Double = 0.0,
    val foreignPaidAmount: Double = 0.0,
    val fxGainLossBase: Double = 0.0
)

@Entity(
    tableName = "invoice_lines",
    indices = [
        Index(value = ["invoiceId"]),
        Index(value = ["activityId", "itemId"])
    ]
)
data class InvoiceLineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val activityId: Long,
    val invoiceId: Long,
    val itemId: Long,
    val itemNameSnapshot: String,
    val unitSnapshot: String,
    val conversionFactor: Double = 1.0,
    val quantity: Double,
    val unitPrice: Double,
    val costAtSale: Double,
    val discount: Double = 0.0,
    val lineTotal: Double,
    val isServiceSnapshot: Boolean = false,
    val belowCostLoss: Double = 0.0,
    val batchDeductions: String = "",
    val batchNumberSnapshot: String = "",
    val expiryDateSnapshot: Long? = null
)

@Entity(
    tableName = "vouchers",
    indices = [
        Index(value = ["activityId", "createdAt"]),
        Index(value = ["activityId", "accountId", "createdAt"]),
        Index(value = ["activityId", "status"])
    ]
)
data class VoucherEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val activityId: Long,
    val voucherNumber: String,
    val voucherType: String = VoucherType.RECEIPT,
    val accountId: Long,
    val accountNameSnapshot: String,
    val amount: Double,
    val paymentChannel: String = "CASH",
    val notes: String = "",
    val status: String = DocumentStatus.APPROVED,
    val cancelReason: String? = null,
    val cancelledAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val paymentCurrency: String = "",
    val exchangeRateToBase: Double = 1.0,
    val foreignAmount: Double = 0.0,
    val fxGainLossBase: Double = 0.0
)

@Entity(
    tableName = "expenses",
    indices = [
        Index(value = ["activityId", "incurredAt"]),
        Index(value = ["activityId", "category"])
    ]
)
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val activityId: Long,
    val category: String,
    val description: String,
    val amount: Double,
    val attachmentUri: String = "",
    val incurredAt: Long = System.currentTimeMillis(),
    val currencySymbol: String = "",
    val exchangeRateToBase: Double = 1.0,
    val foreignAmount: Double = 0.0
)

@Entity(
    tableName = "recurring_expenses",
    indices = [Index(value = ["activityId"])]
)
data class RecurringExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val activityId: Long,
    val category: String,
    val description: String,
    val amount: Double,
    val lastLoggedAt: Long? = null
)

@Entity(
    tableName = "owner_drawings",
    indices = [Index(value = ["activityId", "drawnAt"])]
)
data class OwnerDrawingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val activityId: Long,
    val partnerName: String,
    val amount: Double,
    val notes: String = "",
    val drawnAt: Long = System.currentTimeMillis(),
    val currencySymbol: String = "",
    val exchangeRateToBase: Double = 1.0,
    val foreignAmount: Double = 0.0
)

@Entity(
    tableName = "held_carts",
    indices = [Index(value = ["activityId", "createdAt"])]
)
data class HeldCartEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val activityId: Long,
    val label: String,
    val accountId: Long? = null,
    val accountName: String = "عميل نقدي",
    val cartJson: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "shift_closings",
    indices = [Index(value = ["activityId", "closedAt"])]
)
data class ShiftClosingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val activityId: Long,
    val openedAt: Long,
    val closedAt: Long = System.currentTimeMillis(),
    val expectedCash: Double,
    val actualCash: Double,
    val variance: Double,
    val cardBankTotal: Double,
    val salesTotal: Double,
    val notes: String = ""
)

@Entity(
    tableName = "message_templates",
    indices = [Index(value = ["activityId"])]
)
data class MessageTemplateEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val activityId: Long,
    val title: String,
    val mode: String = TemplateMode.VARIABLE,
    val body: String,
    val isDefault: Boolean = false
)

@Entity(
    tableName = "message_logs",
    indices = [
        Index(value = ["activityId", "sentAt"]),
        Index(value = ["activityId", "accountId"])
    ]
)
data class MessageLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val activityId: Long,
    val accountId: Long? = null,
    val recipientName: String,
    val recipientPhone: String,
    val channel: String,
    val messageBody: String,
    val sentAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "audit_logs",
    indices = [Index(value = ["activityId", "createdAt"])]
)
data class AuditLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val activityId: Long,
    val entityType: String,
    val entityId: Long,
    val action: String,
    val summary: String,
    val reason: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

object ChartOfAccounts {
    const val CASH = "1101"
    const val BANK = "1102"
    const val AR_CUSTOMERS = "1201"
    const val SUPPLIER_ADVANCES = "1202"
    const val INVENTORY = "1301"
    const val AP_SUPPLIERS = "2101"
    const val CUSTOMER_ADVANCES = "2102"
    const val VAT_PAYABLE = "2201"
    const val OWNER_CAPITAL = "3101"
    const val OWNER_DRAWINGS = "3201"
    const val SALES_REVENUE = "4101"
    const val SALES_RETURNS = "4102"
    const val FX_GAIN = "4201"
    const val COGS = "5101"
    const val OPERATING_EXPENSES = "5201"
    const val SPOILAGE_LOSS = "5202"
    const val FX_LOSS = "5203"

    fun nameAr(code: String): String = when (code) {
        CASH -> "الصندوق النقدي"
        BANK -> "البنك والشبكة"
        AR_CUSTOMERS -> "الذمم المدينة - العملاء"
        SUPPLIER_ADVANCES -> "دفعات مقدمة للموردين"
        INVENTORY -> "المخزون السلعي"
        AP_SUPPLIERS -> "الذمم الدائنة - الموردين"
        CUSTOMER_ADVANCES -> "دفعات مقدمة من العملاء"
        VAT_PAYABLE -> "ضريبة القيمة المضافة المستحقة"
        OWNER_CAPITAL -> "رأس المال والأرصدة الافتتاحية"
        OWNER_DRAWINGS -> "مسحوبات المالك"
        SALES_REVENUE -> "إيرادات المبيعات والرسوم"
        SALES_RETURNS -> "مردودات المبيعات"
        FX_GAIN -> "أرباح فروق العملة"
        COGS -> "تكلفة البضاعة المباعة"
        OPERATING_EXPENSES -> "المصروفات التشغيلية"
        SPOILAGE_LOSS -> "خسائر التالف والعجز"
        FX_LOSS -> "خسائر فروق العملة"
        else -> code
    }

    fun isDebitNormal(code: String): Boolean = when (code) {
        CASH, BANK, AR_CUSTOMERS, SUPPLIER_ADVANCES, INVENTORY,
        OWNER_DRAWINGS, SALES_RETURNS, COGS, OPERATING_EXPENSES, SPOILAGE_LOSS, FX_LOSS -> true
        else -> false
    }
}

@Entity(
    tableName = "journal_entries",
    indices = [
        Index(value = ["activityId", "entryDate"]),
        Index(value = ["activityId", "sourceType", "sourceId"])
    ]
)
data class JournalEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val activityId: Long,
    val entryNumber: String,
    val sourceType: String,
    val sourceId: Long,
    val referenceNumber: String,
    val description: String,
    val entryDate: Long,
    val totalDebit: Double,
    val totalCredit: Double,
    val isReversed: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "journal_lines",
    indices = [
        Index(value = ["entryId"]),
        Index(value = ["activityId", "accountCode"])
    ]
)
data class JournalLineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val activityId: Long,
    val entryId: Long,
    val accountCode: String,
    val accountNameAr: String,
    val debit: Double = 0.0,
    val credit: Double = 0.0,
    val lineMemo: String = ""
)

