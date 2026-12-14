package com.example.domain

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

object MoneyMath {
    private val usSymbols = DecimalFormatSymbols(Locale.US)
    private val moneyFormatter = DecimalFormat("#,##0.00", usSymbols)
    private val wholeMoneyFormatter = DecimalFormat("#,##0", usSymbols)
    private val rateFormatter = DecimalFormat("#,##0.####", usSymbols)
    private val qtyFormatter = DecimalFormat("#,##0.###", usSymbols)

    /**
     * Global display preference controlled reactively by AppSettingsEntity.showDecimals.
     * Kept true by default so standalone JVM math/messaging checks stay deterministic,
     * while AppSettingsEntity defaults to false for Yemeni Rial / whole-number display.
     */
    @Volatile
    var showDecimalsDefault: Boolean = true

    fun round2(value: Double): Double =
        BigDecimal.valueOf(if (value.isNaN() || value.isInfinite()) 0.0 else value)
            .setScale(2, RoundingMode.HALF_UP)
            .toDouble()

    fun round3(value: Double): Double =
        BigDecimal.valueOf(if (value.isNaN() || value.isInfinite()) 0.0 else value)
            .setScale(3, RoundingMode.HALF_UP)
            .toDouble()

    fun round4(value: Double): Double =
        BigDecimal.valueOf(if (value.isNaN() || value.isInfinite()) 0.0 else value)
            .setScale(4, RoundingMode.HALF_UP)
            .toDouble()

    fun add(a: Double, b: Double): Double =
        BigDecimal.valueOf(if (a.isNaN() || a.isInfinite()) 0.0 else a)
            .add(BigDecimal.valueOf(if (b.isNaN() || b.isInfinite()) 0.0 else b))
            .setScale(2, RoundingMode.HALF_UP).toDouble()

    fun subtract(a: Double, b: Double): Double =
        BigDecimal.valueOf(if (a.isNaN() || a.isInfinite()) 0.0 else a)
            .subtract(BigDecimal.valueOf(if (b.isNaN() || b.isInfinite()) 0.0 else b))
            .setScale(2, RoundingMode.HALF_UP).toDouble()

    fun multiply(a: Double, b: Double): Double =
        BigDecimal.valueOf(if (a.isNaN() || a.isInfinite()) 0.0 else a)
            .multiply(BigDecimal.valueOf(if (b.isNaN() || b.isInfinite()) 0.0 else b))
            .setScale(2, RoundingMode.HALF_UP).toDouble()

    /**
     * Exact BigDecimal conversion from a transaction currency to the activity base currency:
     * baseAmount = foreignAmount * rateToBase
     */
    fun convertForeignToBase(foreignAmount: Double, rateToBase: Double): Double {
        if (foreignAmount.isNaN() || foreignAmount.isInfinite()) return 0.0
        val cleanRate = if (rateToBase.isNaN() || rateToBase.isInfinite() || rateToBase <= 0.0) 1.0 else rateToBase
        return BigDecimal.valueOf(foreignAmount)
            .multiply(BigDecimal.valueOf(cleanRate))
            .setScale(2, RoundingMode.HALF_UP)
            .toDouble()
    }

    /**
     * Exact BigDecimal conversion from the activity base currency to a target collection currency:
     * foreignAmount = baseAmount / rateToBase
     */
    fun convertBaseToForeign(baseAmount: Double, rateToBase: Double): Double {
        if (baseAmount.isNaN() || baseAmount.isInfinite()) return 0.0
        val cleanRate = if (rateToBase.isNaN() || rateToBase.isInfinite() || rateToBase <= 0.0) 1.0 else rateToBase
        return BigDecimal.valueOf(baseAmount)
            .divide(BigDecimal.valueOf(cleanRate), 2, RoundingMode.HALF_UP)
            .toDouble()
    }

    /**
     * FX Gain/Loss when collecting a customer receipt in foreign currency:
     * If customer pays $100 @ 530 (cashBaseValue = 53,000) to settle 50,000 base debt -> +3,000 FX Gain.
     */
    fun computeReceiptFxGainLoss(cashBaseValue: Double, settledDebtBase: Double): Double =
        subtract(cashBaseValue, settledDebtBase)

    /**
     * FX Gain/Loss when paying a supplier in foreign currency:
     * If we settle 53,000 base payable by paying $100 @ 500 (cashBasePaid = 50,000) -> +3,000 FX Gain.
     */
    fun computePaymentFxGainLoss(cashBasePaid: Double, settledPayableBase: Double): Double =
        subtract(settledPayableBase, cashBasePaid)

    /**
     * Weighted Average Cost (WAC):
     * ((oldQty * oldCost) + (addedQty * newCost)) / (oldQty + addedQty)
     */
    fun computeWeightedAverageCost(
        oldQty: Double,
        oldCost: Double,
        addedQty: Double,
        newCost: Double
    ): Double {
        if (addedQty <= 0.0) return round2(oldCost)
        if (oldQty <= 0.0) return round2(newCost)
        val totalQty = BigDecimal.valueOf(oldQty).add(BigDecimal.valueOf(addedQty))
        if (totalQty.compareTo(BigDecimal.ZERO) <= 0) return round2(newCost)
        val oldVal = BigDecimal.valueOf(oldQty).multiply(BigDecimal.valueOf(oldCost))
        val newVal = BigDecimal.valueOf(addedQty).multiply(BigDecimal.valueOf(newCost))
        return oldVal.add(newVal)
            .divide(totalQty, 2, RoundingMode.HALF_UP)
            .toDouble()
    }

    fun formatMoney(
        amount: Double,
        currency: String = "",
        showDecimals: Boolean = showDecimalsDefault
    ): String {
        val formatted = formatPlainNumber(amount, showDecimals)
        return if (currency.isBlank()) formatted else "$formatted $currency"
    }

    fun formatPlainNumber(
        amount: Double,
        showDecimals: Boolean = showDecimalsDefault
    ): String {
        val clean = if (amount.isNaN() || amount.isInfinite()) 0.0 else amount
        return if (showDecimals) {
            moneyFormatter.format(round2(clean))
        } else {
            val roundedWhole = BigDecimal.valueOf(clean).setScale(0, RoundingMode.HALF_UP).toDouble()
            wholeMoneyFormatter.format(roundedWhole)
        }
    }

    fun formatRate(rate: Double): String = rateFormatter.format(round4(rate))

    fun formatQty(qty: Double): String = qtyFormatter.format(round3(qty))

    fun isPositive(amount: Double): Boolean = amount > 0.005

    fun isNegative(amount: Double): Boolean = amount < -0.005

    fun isZero(amount: Double): Boolean = abs(amount) <= 0.005

    fun formatDateTime(epochMillis: Long): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
        return sdf.format(Date(epochMillis))
    }

    fun formatDate(epochMillis: Long): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date(epochMillis))
    }

    fun formatDateCompact(epochMillis: Long): String {
        val sdf = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US)
        return sdf.format(Date(epochMillis))
    }

    fun parseDateOrNull(dateStr: String): Long? {
        val clean = dateStr.trim()
        if (clean.isEmpty()) return null
        val patterns = listOf("yyyy-MM-dd", "dd/MM/yyyy", "yyyy/MM/dd", "dd-MM-yyyy")
        for (pattern in patterns) {
            try {
                val sdf = SimpleDateFormat(pattern, Locale.US).apply { isLenient = false }
                val parsed = sdf.parse(clean)
                if (parsed != null) return parsed.time
            } catch (_: Exception) {
            }
        }
        return null
    }

    fun startOfTodayMillis(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun startOfWeekMillis(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_WEEK, cal.firstDayOfWeek)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun startOfMonthMillis(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun startOfYearMillis(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_YEAR, 1)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun startOfDayMillis(epochMillis: Long): Long {
        val cal = Calendar.getInstance().apply { timeInMillis = epochMillis }
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun endOfDayMillis(epochMillis: Long): Long {
        val cal = Calendar.getInstance().apply { timeInMillis = epochMillis }
        cal.set(Calendar.HOUR_OF_DAY, 23)
        cal.set(Calendar.MINUTE, 59)
        cal.set(Calendar.SECOND, 59)
        cal.set(Calendar.MILLISECOND, 999)
        return cal.timeInMillis
    }

    fun daysFromNowMillis(days: Int): Long =
        startOfTodayMillis() + days * 24L * 60L * 60L * 1000L

    fun startOfDaysAgoMillis(daysAgo: Int): Long =
        startOfTodayMillis() - daysAgo * 24L * 60L * 60L * 1000L

    fun startOfLastMonthMillis(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.add(Calendar.MONTH, -1)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun endOfLastMonthMillis(): Long = startOfMonthMillis() - 1L

    fun shortDayNameAr(epochMillis: Long): String = shortDayName(epochMillis, AppLanguage.AR)

    fun shortDayName(epochMillis: Long, lang: AppLanguage = L10n.currentLanguage): String {
        val cal = Calendar.getInstance().apply { timeInMillis = epochMillis }
        val day = cal.get(Calendar.DAY_OF_WEEK)
        return when (lang) {
            AppLanguage.AR -> when (day) {
                Calendar.SATURDAY -> "سبت"
                Calendar.SUNDAY -> "أحد"
                Calendar.MONDAY -> "إثنين"
                Calendar.TUESDAY -> "ثلاثاء"
                Calendar.WEDNESDAY -> "أربعاء"
                Calendar.THURSDAY -> "خميس"
                Calendar.FRIDAY -> "جمعة"
                else -> ""
            }
            AppLanguage.UR -> when (day) {
                Calendar.SATURDAY -> "ہفتہ"
                Calendar.SUNDAY -> "اتوار"
                Calendar.MONDAY -> "پیر"
                Calendar.TUESDAY -> "منگل"
                Calendar.WEDNESDAY -> "بدھ"
                Calendar.THURSDAY -> "جمعرات"
                Calendar.FRIDAY -> "جمعہ"
                else -> ""
            }
            AppLanguage.FR -> when (day) {
                Calendar.SATURDAY -> "Sam"
                Calendar.SUNDAY -> "Dim"
                Calendar.MONDAY -> "Lun"
                Calendar.TUESDAY -> "Mar"
                Calendar.WEDNESDAY -> "Mer"
                Calendar.THURSDAY -> "Jeu"
                Calendar.FRIDAY -> "Ven"
                else -> ""
            }
            AppLanguage.TR -> when (day) {
                Calendar.SATURDAY -> "Cmt"
                Calendar.SUNDAY -> "Paz"
                Calendar.MONDAY -> "Pzt"
                Calendar.TUESDAY -> "Sal"
                Calendar.WEDNESDAY -> "Çar"
                Calendar.THURSDAY -> "Per"
                Calendar.FRIDAY -> "Cum"
                else -> ""
            }
            AppLanguage.ES -> when (day) {
                Calendar.SATURDAY -> "Sáb"
                Calendar.SUNDAY -> "Dom"
                Calendar.MONDAY -> "Lun"
                Calendar.TUESDAY -> "Mar"
                Calendar.WEDNESDAY -> "Mié"
                Calendar.THURSDAY -> "Jue"
                Calendar.FRIDAY -> "Vie"
                else -> ""
            }
            AppLanguage.EN -> when (day) {
                Calendar.SATURDAY -> "Sat"
                Calendar.SUNDAY -> "Sun"
                Calendar.MONDAY -> "Mon"
                Calendar.TUESDAY -> "Tue"
                Calendar.WEDNESDAY -> "Wed"
                Calendar.THURSDAY -> "Thu"
                Calendar.FRIDAY -> "Fri"
                else -> ""
            }
        }
    }

    fun computeVat(
        netAfterDiscount: Double,
        vatRatePercent: Double,
        vatInclusive: Boolean,
        vatEnabled: Boolean
    ): Double {
        if (!vatEnabled || vatRatePercent <= 0.0 || netAfterDiscount <= 0.0) return 0.0
        val net = BigDecimal.valueOf(netAfterDiscount)
        val rate = BigDecimal.valueOf(vatRatePercent).divide(BigDecimal.valueOf(100), 6, RoundingMode.HALF_UP)
        return if (vatInclusive) {
            val divisor = BigDecimal.ONE.add(rate)
            val base = net.divide(divisor, 4, RoundingMode.HALF_UP)
            net.subtract(base).setScale(2, RoundingMode.HALF_UP).toDouble()
        } else {
            net.multiply(rate).setScale(2, RoundingMode.HALF_UP).toDouble()
        }
    }

    fun computeTotalWithVat(
        netAfterDiscount: Double,
        vatAmount: Double,
        vatInclusive: Boolean
    ): Double {
        if (netAfterDiscount <= 0.0) return 0.0
        return if (vatInclusive) round2(netAfterDiscount) else add(netAfterDiscount, vatAmount)
    }

    fun normalizePhoneForWhatsApp(phone: String): String {
        val digits = phone.filter { it.isDigit() }
        return if (digits.startsWith("00")) digits.drop(2) else digits
    }

    data class AccountPaymentProgress(
        val totalCharged: Double,
        val totalPaid: Double,
        val remainingBalance: Double,
        val paidPercent: Double,
        val unpaidPercent: Double,
        val isBelowThreshold: Boolean
    )

    fun computeAccountPaymentProgress(
        balance: Double,
        netBilledFromInvoices: Double,
        thresholdPercent: Double
    ): AccountPaymentProgress {
        val cleanThreshold = thresholdPercent.coerceIn(0.0, 100.0)
        if (balance <= 0.005) {
            val charged = round2(maxOf(netBilledFromInvoices, 0.0))
            return AccountPaymentProgress(
                totalCharged = charged,
                totalPaid = charged,
                remainingBalance = 0.0,
                paidPercent = 100.0,
                unpaidPercent = 0.0,
                isBelowThreshold = false
            )
        }
        val charged = round2(maxOf(netBilledFromInvoices, balance))
        val paid = subtract(charged, balance).coerceAtLeast(0.0)
        val paidPct = if (charged > 0.005) round2(((paid / charged) * 100.0).coerceIn(0.0, 100.0)) else 0.0
        val unpaidPct = round2((100.0 - paidPct).coerceIn(0.0, 100.0))
        val below = cleanThreshold > 0.0 && (paidPct + 0.01 < cleanThreshold)
        return AccountPaymentProgress(
            totalCharged = charged,
            totalPaid = paid,
            remainingBalance = round2(balance),
            paidPercent = paidPct,
            unpaidPercent = unpaidPct,
            isBelowThreshold = below
        )
    }
}

