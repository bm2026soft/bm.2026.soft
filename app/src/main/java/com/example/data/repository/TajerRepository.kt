package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.local.AccountEntity
import com.example.data.local.AccountTier
import com.example.data.local.ActivityProfileEntity
import com.example.data.local.AppSettingsEntity
import com.example.data.local.AuditLogEntity
import com.example.data.local.ChartOfAccounts
import com.example.data.local.CostingMethod
import com.example.data.local.CurrencyEntity
import com.example.data.local.DocumentStatus
import com.example.data.local.ExpenseCategoryStat
import com.example.data.local.ExpenseEntity
import com.example.data.local.HeldCartEntity
import com.example.data.local.InvoiceCurrencyFlowStat
import com.example.data.local.InvoiceEntity
import com.example.data.local.InvoiceLineEntity
import com.example.data.local.InvoiceType
import com.example.data.local.ItemBatchEntity
import com.example.data.local.ItemEntity
import com.example.data.local.JournalEntryEntity
import com.example.data.local.JournalLineEntity
import com.example.data.local.MessageLogEntity
import com.example.data.local.MessageTemplateEntity
import com.example.data.local.OwnerDrawingEntity
import com.example.data.local.PartyType
import com.example.data.local.PaymentMethod
import com.example.data.local.RecurringExpenseEntity
import com.example.data.local.ShiftClosingEntity
import com.example.data.local.SimpleCurrencyOutflowStat
import com.example.data.local.TajerDatabase
import com.example.data.local.TemplateMode
import com.example.data.local.TopSellingItemStat
import com.example.data.local.VoucherCurrencyFlowStat
import com.example.data.local.VoucherEntity
import com.example.data.local.VoucherType
import com.example.domain.ActivityType
import com.example.domain.AppLanguage
import com.example.domain.CurrencyCatalog
import com.example.domain.L10n
import com.example.domain.MoneyMath
import com.example.domain.labels
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext
import java.util.Calendar
import kotlin.math.abs

data class DailyChartStat(
    val label: String,
    val salesTotal: Double,
    val expensesTotal: Double
)

data class CurrencyVaultRow(
    val symbol: String,
    val name: String,
    val isBase: Boolean,
    val currentRateToBase: Double,
    val cashBalance: Double,
    val cardBankBalance: Double,
    val totalForeign: Double,
    val inflowForeign: Double,
    val outflowForeign: Double,
    val equivalentInBase: Double
)

data class DashboardMetrics(
    val todaySales: Double = 0.0,
    val todayPurchases: Double = 0.0,
    val creditPurchasesTotal: Double = 0.0,
    val cashDrawerBalance: Double = 0.0,
    val cardBankBalance: Double = 0.0,
    val totalReceivables: Double = 0.0,
    val totalPayables: Double = 0.0,
    val todayExpenses: Double = 0.0,
    val allExpensesTotal: Double = 0.0,
    val monthNetProfit: Double = 0.0,
    val vouchersTotal: Double = 0.0,
    val vouchersCount: Int = 0,
    val allInvoicesCount: Int = 0,
    val itemsCount: Int = 0,
    val inventoryCostValue: Double = 0.0,
    val suppliersCount: Int = 0,
    val customersCount: Int = 0,
    val lowStockCount: Int = 0,
    val expiringSoonCount: Int = 0,
    val debtorCount: Int = 0,
    val expiringSubscriptionsCount: Int = 0,
    val weeklyChartPoints: List<DailyChartStat> = emptyList(),
    val currencyVaults: List<CurrencyVaultRow> = emptyList(),
    val totalTreasuryInBase: Double = 0.0
)

data class ProfitLossSummary(
    val salesTotal: Double = 0.0,
    val cogsTotal: Double = 0.0,
    val grossProfit: Double = 0.0,
    val expensesTotal: Double = 0.0,
    val spoilageTotal: Double = 0.0,
    val fxGainLossTotal: Double = 0.0,
    val netProfit: Double = 0.0,
    val vatCollected: Double = 0.0,
    val cashInSales: Double = 0.0,
    val cashInReceipts: Double = 0.0,
    val cashOutPurchases: Double = 0.0,
    val cashOutPayments: Double = 0.0,
    val cashOutExpenses: Double = 0.0,
    val ownerDrawingsTotal: Double = 0.0,
    val cashDrawerBalance: Double = 0.0,
    val cardBankBalance: Double = 0.0,
    val currencyVaults: List<CurrencyVaultRow> = emptyList(),
    val totalTreasuryInBase: Double = 0.0
)

data class StatementEntry(
    val dateMillis: Long,
    val docNumber: String,
    val description: String,
    val debit: Double,
    val credit: Double,
    val runningBalance: Double,
    val isCancelled: Boolean
)

data class StatementResult(
    val openingBalance: Double = 0.0,
    val closingBalance: Double = 0.0,
    val entries: List<StatementEntry> = emptyList()
)

data class JournalEntryWithLines(
    val entry: JournalEntryEntity,
    val lines: List<JournalLineEntity>
)

data class TrialBalanceLine(
    val accountCode: String,
    val accountNameAr: String,
    val periodDebit: Double,
    val periodCredit: Double,
    val closingDebit: Double,
    val closingCredit: Double
)

data class TrialBalanceReport(
    val lines: List<TrialBalanceLine> = emptyList(),
    val totalPeriodDebit: Double = 0.0,
    val totalPeriodCredit: Double = 0.0,
    val totalClosingDebit: Double = 0.0,
    val totalClosingCredit: Double = 0.0
) {
    val isBalanced: Boolean
        get() = MoneyMath.isZero(MoneyMath.subtract(totalClosingDebit, totalClosingCredit)) &&
            MoneyMath.isZero(MoneyMath.subtract(totalPeriodDebit, totalPeriodCredit))
}

data class IncomeStatementReport(
    val grossSales: Double = 0.0,
    val salesReturns: Double = 0.0,
    val netSales: Double = 0.0,
    val cogs: Double = 0.0,
    val grossProfit: Double = 0.0,
    val operatingExpenses: Double = 0.0,
    val spoilageLoss: Double = 0.0,
    val fxNetGainLoss: Double = 0.0,
    val netProfit: Double = 0.0
)

data class BalanceSheetReport(
    val cashOnHand: Double = 0.0,
    val bankBalance: Double = 0.0,
    val accountsReceivable: Double = 0.0,
    val supplierAdvances: Double = 0.0,
    val inventoryAtCost: Double = 0.0,
    val totalAssets: Double = 0.0,
    val accountsPayable: Double = 0.0,
    val customerAdvances: Double = 0.0,
    val netVatPayable: Double = 0.0,
    val totalLiabilities: Double = 0.0,
    val ownerCapital: Double = 0.0,
    val cumulativeNetProfit: Double = 0.0,
    val ownerDrawings: Double = 0.0,
    val totalEquity: Double = 0.0
) {
    val totalLiabilitiesAndEquity: Double
        get() = MoneyMath.add(totalLiabilities, totalEquity)
    val isBalanced: Boolean
        get() = MoneyMath.isZero(MoneyMath.subtract(totalAssets, totalLiabilitiesAndEquity))
}

data class CashFlowStatementReport(
    val operatingCashInSales: Double = 0.0,
    val operatingCashInReceipts: Double = 0.0,
    val operatingCashOutPurchases: Double = 0.0,
    val operatingCashOutPayments: Double = 0.0,
    val operatingCashOutExpenses: Double = 0.0,
    val netOperatingCashFlow: Double = 0.0,
    val netInvestingCashFlow: Double = 0.0,
    val financingOwnerDrawings: Double = 0.0,
    val netFinancingCashFlow: Double = 0.0,
    val netChangeInCash: Double = 0.0,
    val openingCashAndBank: Double = 0.0,
    val closingCashAndBank: Double = 0.0
)

data class EquityChangesReport(
    val openingAndImpliedCapital: Double = 0.0,
    val netProfitForPeriod: Double = 0.0,
    val ownerDrawingsForPeriod: Double = 0.0,
    val endingEquity: Double = 0.0
)

data class FinancialStatementsBundle(
    val trialBalance: TrialBalanceReport = TrialBalanceReport(),
    val incomeStatement: IncomeStatementReport = IncomeStatementReport(),
    val balanceSheet: BalanceSheetReport = BalanceSheetReport(),
    val cashFlow: CashFlowStatementReport = CashFlowStatementReport(),
    val equityChanges: EquityChangesReport = EquityChangesReport(),
    val journalEntries: List<JournalEntryWithLines> = emptyList(),
    val journalEntryCount: Int = 0
)

data class ActivitySummaryRow(
    val activity: ActivityProfileEntity,
    val totalSales: Double,
    val totalExpenses: Double,
    val netProfit: Double,
    val cashDrawer: Double,
    val receivables: Double
)

data class InventoryValuationSummary(
    val totalItemsCount: Int = 0,
    val serviceItemsCount: Int = 0,
    val totalUnitsInStock: Double = 0.0,
    val totalCostValue: Double = 0.0,
    val totalRetailValue: Double = 0.0,
    val expectedGrossMargin: Double = 0.0,
    val lowStockCount: Int = 0,
    val expiringCount: Int = 0
)

enum class SettingsResetScope(val titleAr: String, val subtitleAr: String) {
    ALL_SETTINGS("كافة الإعدادات والضبط", "إرجاع الخط والألوان والضريبة والصلاحيات والظهور للوضع الافتراضي مع بقاء كل بياناتك"),
    APPEARANCE("المظهر والخط والألوان", "إرجاع الخط والحجم ولوحة الألوان والوضع النهاري/الليلي للافتراضي"),
    UI_VISIBILITY("ظهور الشاشات والقوائم المخفية ⋮", "إرجاع ترتيب وأماكن الأزرار في النشاط الحالي للوضع المتوازن الافتراضي"),
    TEMPLATES("قوالب الرسائل الذكية", "إرجاع نص رسالة التذكير الافتراضي للنشاط الحالي"),
    GUARDS_AND_TAX("الضريبة والضوابط والحدود", "إيقاف الضريبة وإرجاع حد السداد (50%) وتنبيه الصلاحية (90 يوم)"),
    RBAC("الصلاحيات ورمز المرور PIN", "إيقاف قفل الشاشة وإعادة تعيين رموز المدير والكاشير للافتراضي")
}

enum class DataClearScope(val titleAr: String, val subtitleAr: String) {
    TRANSACTIONS_AND_BALANCES("مسح الفواتير والسندات وتصفير الأرصدة", "يحذف جميع الفواتير والسندات والورديات ويصفر أرصدة العملاء/الموردين مع الإبقاء على أسماء الحسابات والأصناف"),
    ACCOUNTS("مسح العملاء والموردين وحركاتهم", "يحذف سجل العملاء والطلاب والموردين والسندات والفواتير المرتبطة بهم"),
    INVENTORY("مسح المخزون والأصناف", "يحذف جميع الأصناف والمنتجات والرسوم في النشاط الحالي فقط"),
    EXPENSES_AND_LOGS("مسح المصروفات والمسحوبات والسجلات", "يحذف المصروفات التشغيلية والمسحوبات وسجل الرسائل وسجل التدقيق"),
    FACTORY_WIPE("إعادة ضبط المصنع الكاملة (مسح كل شيء)", "يحذف جميع الأنشطة والحسابات والأصناف والفواتير والإعدادات للبدء من الصفر")
}

data class ActivityDbCounts(
    val items: Int = 0,
    val accounts: Int = 0,
    val invoices: Int = 0,
    val vouchers: Int = 0,
    val expenses: Int = 0
) {
    val total: Int get() = items + accounts + invoices + vouchers + expenses
}

class TajerRepository(private val db: TajerDatabase) {
    private val settingsDao = db.settingsDao()
    private val itemDao = db.itemDao()
    private val itemBatchDao = db.itemBatchDao()
    private val accountDao = db.accountDao()
    private val invoiceDao = db.invoiceDao()
    private val expMsgDao = db.expenseMessagingDao()
    private val txDao = db.accountingTxDao()
    private val journalDao = db.journalDao()

    fun observeSettings(): Flow<AppSettingsEntity?> = settingsDao.observeSettings()
    fun observeAllActivities(): Flow<List<ActivityProfileEntity>> = settingsDao.observeAllActivities()

    fun observeActivityDbCounts(activityId: Long): Flow<ActivityDbCounts> = combine(
        itemDao.observeItemCount(activityId),
        accountDao.observeAccountCount(activityId),
        invoiceDao.observeInvoiceCount(activityId),
        invoiceDao.observeVoucherCount(activityId),
        expMsgDao.observeExpenseCount(activityId)
    ) { items, accounts, invoices, vouchers, expenses ->
        ActivityDbCounts(items, accounts, invoices, vouchers, expenses)
    }

    fun observeCurrencies(activityId: Long): Flow<List<CurrencyEntity>> =
        settingsDao.observeCurrencies(activityId)

    suspend fun ensureCurrenciesForActivity(activity: ActivityProfileEntity) =
        withContext(Dispatchers.IO) {
            val existing = settingsDao.getCurrenciesOnce(activity.id)
            if (existing.isEmpty()) {
                seedDefaultCurrenciesForActivity(activity.id, activity.currencySymbol)
            }
        }

    private suspend fun seedDefaultCurrenciesForActivity(activityId: Long, baseSymbol: String) {
        val cleanBase = baseSymbol.trim().ifEmpty { CurrencyCatalog.DEFAULT_BASE_CURRENCY }
        val basePreset = CurrencyCatalog.findPresetBySymbol(cleanBase)
        val basePresetRateInYer = basePreset?.defaultRateToYemeniRial ?: 1.0
        val now = System.currentTimeMillis()

        val seeded = mutableListOf(
            CurrencyEntity(
                activityId = activityId,
                code = basePreset?.code ?: "BASE",
                symbol = cleanBase,
                nameAr = basePreset?.nameAr ?: cleanBase,
                nameEn = basePreset?.nameEn ?: cleanBase,
                rateToBase = 1.0,
                isBase = true,
                isActive = true,
                updatedAt = now
            )
        )
        val defaultsToAdd = listOf("ر.ي", "ر.س", "$", "د.إ", "€")
        for (sym in defaultsToAdd) {
            if (sym.equals(cleanBase, ignoreCase = true)) continue
            val preset = CurrencyCatalog.findPresetBySymbol(sym) ?: continue
            val rateToBase = MoneyMath.round4(
                if (cleanBase == CurrencyCatalog.DEFAULT_BASE_CURRENCY) {
                    preset.defaultRateToYemeniRial
                } else {
                    (preset.defaultRateToYemeniRial / basePresetRateInYer).coerceAtLeast(0.0001)
                }
            )
            seeded.add(
                CurrencyEntity(
                    activityId = activityId,
                    code = preset.code,
                    symbol = preset.symbol,
                    nameAr = preset.nameAr,
                    nameEn = preset.nameEn,
                    rateToBase = rateToBase,
                    isBase = false,
                    isActive = sym in setOf("ر.ي", "ر.س", "$"),
                    updatedAt = now
                )
            )
        }
        settingsDao.upsertCurrencies(seeded)
    }

    suspend fun upsertCurrency(currency: CurrencyEntity): Long = withContext(Dispatchers.IO) {
        val cleanRate = if (currency.isBase) 1.0 else currency.rateToBase.coerceAtLeast(0.0001)
        val id = settingsDao.upsertCurrency(
            currency.copy(
                symbol = currency.symbol.trim(),
                code = currency.code.trim().ifEmpty { currency.symbol.trim() },
                rateToBase = MoneyMath.round4(cleanRate),
                updatedAt = System.currentTimeMillis()
            )
        )
        expMsgDao.insertAuditLog(
            AuditLogEntity(
                activityId = currency.activityId,
                entityType = "CURRENCY",
                entityId = id,
                action = if (currency.id == 0L) "CREATE" else "RATE_UPDATE",
                summary = "عملة ${currency.symbol} (${currency.nameAr}) — سعر الصرف: ${MoneyMath.formatRate(cleanRate)}"
            )
        )
        id
    }

    suspend fun deleteCurrency(id: Long, activityId: Long) = withContext(Dispatchers.IO) {
        val list = settingsDao.getCurrenciesOnce(activityId)
        val target = list.firstOrNull { it.id == id } ?: return@withContext
        if (!target.isBase) {
            settingsDao.deleteCurrency(id, activityId)
        }
    }

    suspend fun changeBaseCurrency(activityId: Long, newSymbol: String, newNameAr: String = "", newNameEn: String = "") =
        withContext(Dispatchers.IO) {
            val cleanSymbol = newSymbol.trim().ifEmpty { CurrencyCatalog.DEFAULT_BASE_CURRENCY }
            db.withTransaction {
                val act = settingsDao.getActivityById(activityId) ?: return@withTransaction
                if (act.currencySymbol == cleanSymbol) return@withTransaction

                val existing = settingsDao.getCurrenciesOnce(activityId)
                val targetExisting = existing.firstOrNull { it.symbol.equals(cleanSymbol, ignoreCase = true) }
                val conversionFactor = targetExisting?.rateToBase?.takeIf { it > 0.0 } ?: 1.0
                val preset = CurrencyCatalog.findPresetBySymbol(cleanSymbol)
                val now = System.currentTimeMillis()

                settingsDao.updateActivity(act.copy(currencySymbol = cleanSymbol))

                if (existing.isEmpty()) {
                    seedDefaultCurrenciesForActivity(activityId, cleanSymbol)
                } else {
                    val updated = existing.map { cur ->
                        if (cur.symbol.equals(cleanSymbol, ignoreCase = true)) {
                            cur.copy(isBase = true, isActive = true, rateToBase = 1.0, updatedAt = now)
                        } else {
                            val newRate = if (conversionFactor != 1.0) {
                                MoneyMath.round4((cur.rateToBase / conversionFactor).coerceAtLeast(0.0001))
                            } else {
                                cur.rateToBase
                            }
                            cur.copy(isBase = false, rateToBase = newRate, updatedAt = now)
                        }
                    }.toMutableList()

                    if (targetExisting == null) {
                        updated.add(
                            CurrencyEntity(
                                activityId = activityId,
                                code = preset?.code ?: cleanSymbol,
                                symbol = cleanSymbol,
                                nameAr = newNameAr.ifBlank { preset?.nameAr ?: cleanSymbol },
                                nameEn = newNameEn.ifBlank { preset?.nameEn ?: cleanSymbol },
                                rateToBase = 1.0,
                                isBase = true,
                                isActive = true,
                                updatedAt = now
                            )
                        )
                    }
                    settingsDao.upsertCurrencies(updated)
                }

                expMsgDao.insertAuditLog(
                    AuditLogEntity(
                        activityId = activityId,
                        entityType = "CURRENCY",
                        entityId = activityId,
                        action = "BASE_CHANGE",
                        summary = "تغيير العملة الأساسية للنشاط إلى $cleanSymbol"
                    )
                )
            }
        }

    suspend fun createActivityAndActivate(
        businessName: String,
        senderName: String,
        currencySymbol: String,
        activityType: ActivityType,
        loadSampleData: Boolean,
        phoneNumbers: String = "",
        businessAddress: String = "",
        footerNote: String = ""
    ): Long = withContext(Dispatchers.IO) {
        val cleanBusiness = businessName.trim().ifEmpty { "متجري" }
        val cleanSender = senderName.trim().ifEmpty { cleanBusiness }
        val cleanCurrency = currencySymbol.trim().ifEmpty { CurrencyCatalog.DEFAULT_BASE_CURRENCY }
        val id = settingsDao.insertActivity(
            ActivityProfileEntity(
                businessName = cleanBusiness,
                senderName = cleanSender,
                currencySymbol = cleanCurrency,
                activityType = activityType.code,
                phoneNumbers = phoneNumbers.trim(),
                businessAddress = businessAddress.trim(),
                footerNote = footerNote.trim()
            )
        )
        val existing = settingsDao.getSettingsOnce()
        settingsDao.upsertSettings(
            (existing ?: AppSettingsEntity()).copy(activeActivityId = id)
        )
        seedDefaultCurrenciesForActivity(id, cleanCurrency)
        val labels = activityType.labels()
        expMsgDao.upsertTemplate(
            MessageTemplateEntity(
                activityId = id,
                title = labels.defaultTemplateTitle,
                mode = TemplateMode.VARIABLE,
                body = labels.defaultTemplateBody,
                isDefault = true
            )
        )
        if (loadSampleData) {
            seedSampleDataForActivity(id, activityType)
        }
        id
    }

    suspend fun setActiveActivity(activityId: Long) = withContext(Dispatchers.IO) {
        val current = settingsDao.getSettingsOnce() ?: AppSettingsEntity()
        settingsDao.upsertSettings(current.copy(activeActivityId = activityId))
    }

    suspend fun updateActivityProfile(activity: ActivityProfileEntity) = withContext(Dispatchers.IO) {
        settingsDao.updateActivity(activity)
    }

    suspend fun updateSettings(transform: (AppSettingsEntity) -> AppSettingsEntity) =
        withContext(Dispatchers.IO) {
            val current = settingsDao.getSettingsOnce() ?: AppSettingsEntity()
            settingsDao.upsertSettings(transform(current))
        }

    suspend fun resetSettingsOnly(activityId: Long, scope: SettingsResetScope) =
        withContext(Dispatchers.IO) {
            db.withTransaction {
                val cur = settingsDao.getSettingsOnce() ?: AppSettingsEntity()
                when (scope) {
                    SettingsResetScope.APPEARANCE -> {
                        settingsDao.upsertSettings(
                            cur.copy(
                                themeMode = "SYSTEM",
                                fontFamily = "CAIRO",
                                fontScale = 1.0f,
                                boldTextMode = false,
                                colorPalette = "EMERALD"
                            )
                        )
                    }
                    SettingsResetScope.UI_VISIBILITY -> {
                        settingsDao.getActivityById(activityId)?.let { act ->
                            settingsDao.updateActivity(act.copy(uiConfigJson = ""))
                        }
                    }
                    SettingsResetScope.TEMPLATES -> {
                        val act = settingsDao.getActivityById(activityId)
                        if (act != null) {
                            val labels = ActivityType.fromCode(act.activityType).labels()
                            expMsgDao.deleteTemplatesForActivity(activityId)
                            expMsgDao.upsertTemplate(
                                MessageTemplateEntity(
                                    activityId = activityId,
                                    title = labels.defaultTemplateTitle,
                                    mode = TemplateMode.VARIABLE,
                                    body = labels.defaultTemplateBody,
                                    isDefault = true
                                )
                            )
                        }
                    }
                    SettingsResetScope.GUARDS_AND_TAX -> {
                        settingsDao.upsertSettings(
                            cur.copy(
                                vatEnabled = false,
                                vatRatePercent = 15.0,
                                vatInclusive = true,
                                secondaryCurrency = "",
                                exchangeRate = 1.0,
                                closedBeforeMillis = 0L,
                                preventBelowCostSale = false,
                                enforceCreditLimit = false,
                                allowOutOfStockSale = false,
                                schoolPaymentThresholdPercent = 50.0,
                                expiryAlertDays = 90,
                                costingMethod = CostingMethod.WAC,
                                enforceSystemPrice = false,
                                enableProfitMarginCheck = false,
                                minProfitMarginPercent = 0.0,
                                goldenMaxDelayDays = 3,
                                delinquentMinDelayDays = 14,
                                stoppedInactiveDays = 45,
                                dueReminderDaysBefore = 3
                            )
                        )
                    }
                    SettingsResetScope.RBAC -> {
                        settingsDao.upsertSettings(
                            cur.copy(
                                rbacEnabled = false,
                                adminPin = "1234",
                                cashierPin = "0000",
                                activeRole = com.example.data.local.UserRole.ADMIN
                            )
                        )
                    }
                    SettingsResetScope.ALL_SETTINGS -> {
                        settingsDao.upsertSettings(
                            AppSettingsEntity(
                                id = 1,
                                activeActivityId = cur.activeActivityId,
                                lastBackupAt = cur.lastBackupAt,
                                lastDriveBackupAt = cur.lastDriveBackupAt,
                                appLanguage = cur.appLanguage
                            )
                        )
                        settingsDao.getActivityById(activityId)?.let { act ->
                            settingsDao.updateActivity(act.copy(uiConfigJson = ""))
                        }
                    }
                }
                expMsgDao.insertAuditLog(
                    AuditLogEntity(
                        activityId = activityId,
                        entityType = "SETTINGS",
                        entityId = activityId,
                        action = "RESET",
                        summary = "إعادة ضبط الإعدادات: ${scope.titleAr} (مع الاحتفاظ بكامل البيانات)"
                    )
                )
            }
        }

    suspend fun clearDataScope(activityId: Long, scope: DataClearScope) =
        withContext(Dispatchers.IO) {
            if (scope == DataClearScope.FACTORY_WIPE) {
                db.clearAllTables()
                return@withContext
            }
            val now = System.currentTimeMillis()
            db.withTransaction {
                when (scope) {
                    DataClearScope.TRANSACTIONS_AND_BALANCES -> {
                        invoiceDao.deleteInvoiceLinesForActivity(activityId)
                        invoiceDao.deleteInvoicesForActivity(activityId)
                        invoiceDao.deleteVouchersForActivity(activityId)
                        invoiceDao.deleteHeldCartsForActivity(activityId)
                        journalDao.deleteJournalLinesForActivity(activityId)
                        journalDao.deleteJournalEntriesForActivity(activityId)
                        expMsgDao.deleteShiftClosingsForActivity(activityId)
                        accountDao.resetAccountBalancesForActivity(activityId, now)
                    }
                    DataClearScope.ACCOUNTS -> {
                        invoiceDao.deleteVouchersForActivity(activityId)
                        invoiceDao.deleteAccountLinkedInvoiceLinesForActivity(activityId)
                        invoiceDao.deleteAccountLinkedInvoicesForActivity(activityId)
                        accountDao.deleteAllAccountsForActivity(activityId)
                    }
                    DataClearScope.INVENTORY -> {
                        itemBatchDao.deleteBatchesForActivity(activityId)
                        itemDao.deleteAllItemsForActivity(activityId)
                    }
                    DataClearScope.EXPENSES_AND_LOGS -> {
                        expMsgDao.deleteExpensesForActivity(activityId)
                        expMsgDao.deleteRecurringForActivity(activityId)
                        expMsgDao.deleteDrawingsForActivity(activityId)
                        expMsgDao.deleteMessageLogsForActivity(activityId)
                        expMsgDao.deleteAuditLogsForActivity(activityId)
                    }
                    DataClearScope.FACTORY_WIPE -> Unit
                }
                if (scope != DataClearScope.EXPENSES_AND_LOGS) {
                    expMsgDao.insertAuditLog(
                        AuditLogEntity(
                            activityId = activityId,
                            entityType = "DATA_RESET",
                            entityId = activityId,
                            action = "CLEAR",
                            summary = scope.titleAr
                        )
                    )
                }
            }
        }

    fun observePagedItems(
        activityId: Long,
        query: String,
        filterMode: String,
        limit: Int,
        expiryAlertDays: Int = 90
    ): Flow<List<ItemEntity>> = itemDao.observePagedItems(
        activityId = activityId,
        query = query.trim(),
        filterMode = filterMode,
        expiryThreshold = MoneyMath.daysFromNowMillis(expiryAlertDays),
        limit = limit
    )

    fun observeFavoriteItems(activityId: Long): Flow<List<ItemEntity>> =
        itemDao.observeFavoriteItems(activityId)

    fun observeLowStockItems(activityId: Long): Flow<List<ItemEntity>> =
        itemDao.observeLowStockItems(activityId)

    fun observeExpiringItems(activityId: Long, days: Int = 90): Flow<List<ItemEntity>> =
        itemDao.observeExpiringItems(activityId, MoneyMath.daysFromNowMillis(days))

    suspend fun getAllItems(activityId: Long): List<ItemEntity> = withContext(Dispatchers.IO) {
        itemDao.getAllItemsForActivity(activityId)
    }

    suspend fun findItemByBarcode(activityId: Long, barcode: String): ItemEntity? =
        withContext(Dispatchers.IO) {
            itemDao.findByBarcode(activityId, barcode.trim())
        }

    fun observeBatchesForActivity(activityId: Long): Flow<List<ItemBatchEntity>> =
        itemBatchDao.observeBatchesForActivity(activityId)

    fun observeBatchesForItem(itemId: Long): Flow<List<ItemBatchEntity>> =
        itemBatchDao.observeBatchesForItem(itemId)

    suspend fun getAllBatches(activityId: Long): List<ItemBatchEntity> = withContext(Dispatchers.IO) {
        itemBatchDao.getAllBatchesForActivity(activityId)
    }

    suspend fun upsertBatch(batch: ItemBatchEntity): Long = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis().coerceAtLeast(1L)
        val cleanQty = MoneyMath.round3(batch.remainingQtyBase.coerceAtLeast(0.0))
        val cleanInit = MoneyMath.round3(batch.initialQtyBase.coerceAtLeast(cleanQty))
        val cleanCost = MoneyMath.round2(abs(batch.unitCostBase))
        db.withTransaction {
            val existing = if (batch.id > 0L) itemBatchDao.getBatchById(batch.id) else null
            val savedId = itemBatchDao.insertBatch(
                batch.copy(
                    batchNumber = batch.batchNumber.trim(),
                    unitCostBase = cleanCost,
                    initialQtyBase = cleanInit,
                    remainingQtyBase = cleanQty,
                    receivedAt = batch.receivedAt.takeIf { it > 0L } ?: now
                )
            )
            // Keep item total stockQuantity in sync with batch delta
            val item = itemDao.getItemById(batch.itemId)
            if (item != null && !item.isService) {
                val allItemBatches = itemBatchDao.getBatchesForItemOnce(item.id)
                val sumBatches = MoneyMath.round3(allItemBatches.sumOf { it.remainingQtyBase.coerceAtLeast(0.0) })
                val prevQty = existing?.remainingQtyBase ?: 0.0
                val delta = MoneyMath.round3(cleanQty - prevQty)
                val targetStock = if (allItemBatches.isNotEmpty()) {
                    MoneyMath.round3(maxOf(sumBatches, (item.stockQuantity + delta).coerceAtLeast(0.0)))
                } else {
                    MoneyMath.round3((item.stockQuantity + delta).coerceAtLeast(0.0))
                }
                val earliest = allItemBatches.filter { it.remainingQtyBase > 0.0001 }
                    .sortedWith(compareBy<ItemBatchEntity>({ it.expiryDate == null }, { it.expiryDate ?: Long.MAX_VALUE }, { it.receivedAt }))
                    .firstOrNull()
                itemDao.upsertItem(
                    item.copy(
                        stockQuantity = targetStock,
                        batchNumber = earliest?.batchNumber?.ifBlank { item.batchNumber } ?: item.batchNumber,
                        expiryDate = earliest?.expiryDate ?: item.expiryDate,
                        updatedAt = now
                    )
                )
            }
            savedId
        }
    }

    suspend fun upsertItem(item: ItemEntity): Long = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis().coerceAtLeast(1L)
        val sanitized = item.copy(
            name = item.name.trim(),
            barcode = item.barcode.trim(),
            purchasePrice = MoneyMath.round2(abs(item.purchasePrice)),
            sellingPrice = MoneyMath.round2(abs(item.sellingPrice)),
            wholesalePrice = MoneyMath.round2(abs(item.wholesalePrice)),
            unitConversionFactor = if (item.unitConversionFactor <= 0.0 || item.unitConversionFactor.isNaN()) 1.0 else item.unitConversionFactor,
            stockQuantity = MoneyMath.round3(item.stockQuantity.coerceAtLeast(0.0)),
            minStockAlert = MoneyMath.round3(item.minStockAlert.coerceAtLeast(0.0)),
            updatedAt = now
        )
        val id = itemDao.upsertItem(sanitized)
        if (!sanitized.isService && sanitized.stockQuantity > 0.0001) {
            val existingBatches = itemBatchDao.getBatchesForItemOnce(id)
            if (existingBatches.isEmpty()) {
                itemBatchDao.insertBatch(
                    ItemBatchEntity(
                        activityId = sanitized.activityId,
                        itemId = id,
                        batchNumber = sanitized.batchNumber.ifBlank { "OPN-$id" },
                        expiryDate = sanitized.expiryDate,
                        unitCostBase = sanitized.purchasePrice,
                        initialQtyBase = sanitized.stockQuantity,
                        remainingQtyBase = sanitized.stockQuantity,
                        receivedAt = now,
                        notes = "رصيد تشغيلة افتتاحي"
                    )
                )
            }
        }
        expMsgDao.insertAuditLog(
            AuditLogEntity(
                activityId = sanitized.activityId,
                entityType = "ITEM",
                entityId = id,
                action = if (sanitized.id == 0L) "CREATE" else "ADJUST",
                summary = "${if (sanitized.id == 0L) "إضافة" else "تحديث"} صنف: ${sanitized.name} (الكمية: ${MoneyMath.formatQty(sanitized.stockQuantity)})",
                createdAt = now
            )
        )
        id
    }

    suspend fun bulkImportItems(
        activityId: Long,
        incoming: List<ItemEntity>,
        updateExisting: Boolean
    ): Pair<Int, Int> = withContext(Dispatchers.IO) {
        var inserted = 0
        var updated = 0
        db.withTransaction {
            val toWrite = mutableListOf<ItemEntity>()
            for (raw in incoming) {
                val existing = (if (raw.barcode.isNotBlank()) itemDao.findByBarcode(activityId, raw.barcode) else null)
                    ?: itemDao.findByName(activityId, raw.name)
                if (existing != null) {
                    if (updateExisting) {
                        toWrite.add(
                            existing.copy(
                                name = raw.name,
                                barcode = raw.barcode.ifBlank { existing.barcode },
                                unit = raw.unit,
                                purchasePrice = raw.purchasePrice,
                                sellingPrice = raw.sellingPrice,
                                stockQuantity = raw.stockQuantity,
                                minStockAlert = raw.minStockAlert,
                                isService = raw.isService,
                                batchNumber = raw.batchNumber,
                                expiryDate = raw.expiryDate,
                                updatedAt = System.currentTimeMillis()
                            )
                        )
                        updated++
                    }
                } else {
                    toWrite.add(raw.copy(id = 0L, activityId = activityId, updatedAt = System.currentTimeMillis()))
                    inserted++
                }
            }
            toWrite.chunked(500).forEach { chunk ->
                itemDao.upsertItems(chunk)
            }
            expMsgDao.insertAuditLog(
                AuditLogEntity(
                    activityId = activityId,
                    entityType = "ITEM",
                    entityId = 0L,
                    action = "IMPORT",
                    summary = "استيراد أصناف من Excel: إضافة $inserted وتحديث $updated"
                )
            )
        }
        inserted to updated
    }

    suspend fun applyStocktaking(
        activityId: Long,
        adjustments: List<Pair<Long, Double>>,
        notes: String
    ): Int = withContext(Dispatchers.IO) {
        txDao.applyStocktakingAdjustmentsAtomically(activityId, adjustments, notes)
    }

    fun observePagedAccounts(
        activityId: Long,
        partyType: String,
        query: String,
        balanceFilter: String,
        limit: Int
    ): Flow<List<AccountEntity>> = accountDao.observePagedAccounts(
        activityId = activityId,
        partyType = partyType,
        query = query.trim(),
        balanceFilter = balanceFilter,
        nowMillis = System.currentTimeMillis(),
        subThreshold = MoneyMath.daysFromNowMillis(14),
        limit = limit
    )

    fun observeAllAccounts(activityId: Long): Flow<List<AccountEntity>> =
        accountDao.observeAllAccountsForActivity(activityId)

    fun observeAccountPaymentProgressMap(
        activityId: Long,
        thresholdPercent: Double
    ): Flow<Map<Long, MoneyMath.AccountPaymentProgress>> = combine(
        accountDao.observeAllAccountsForActivity(activityId),
        invoiceDao.observeAccountBilledStats(activityId)
    ) { accounts, billedList ->
        val billedMap = billedList.associate { it.accountId to it.netBilled }
        accounts.associate { acc ->
            acc.id to MoneyMath.computeAccountPaymentProgress(
                balance = acc.balance,
                netBilledFromInvoices = billedMap[acc.id] ?: 0.0,
                thresholdPercent = thresholdPercent
            )
        }
    }

    fun observeExpiringSubscriptions(activityId: Long, days: Int = 14): Flow<List<AccountEntity>> =
        accountDao.observeExpiringSubscriptions(activityId, MoneyMath.daysFromNowMillis(days))

    suspend fun getAllAccounts(activityId: Long): List<AccountEntity> = withContext(Dispatchers.IO) {
        accountDao.getAllAccountsForActivity(activityId)
    }

    suspend fun getAllInvoices(activityId: Long): List<InvoiceEntity> = withContext(Dispatchers.IO) {
        invoiceDao.getAllInvoicesForActivity(activityId)
    }

    fun observeAllInvoices(activityId: Long): Flow<List<InvoiceEntity>> =
        invoiceDao.observeAllInvoicesForActivity(activityId)

    suspend fun getAllVouchers(activityId: Long): List<VoucherEntity> = withContext(Dispatchers.IO) {
        invoiceDao.getAllVouchersForActivity(activityId)
    }

    fun observeAllVouchers(activityId: Long): Flow<List<VoucherEntity>> =
        invoiceDao.observeAllVouchersForActivity(activityId)

    suspend fun getCustomersByGroup(activityId: Long, groupTag: String): List<AccountEntity> =
        withContext(Dispatchers.IO) {
            accountDao.getCustomersByGroup(activityId, groupTag)
        }

    suspend fun upsertAccount(account: AccountEntity): Long = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis().coerceAtLeast(1L)
        val sanitized = account.copy(
            name = account.name.trim(),
            phone = account.phone.trim(),
            creditLimit = MoneyMath.round2(abs(account.creditLimit)),
            loyaltyPoints = account.loyaltyPoints.coerceAtLeast(0),
            createdAt = account.createdAt.takeIf { it > 0L } ?: now,
            updatedAt = now
        )
        accountDao.upsertAccount(sanitized)
    }

    suspend fun bulkImportAccounts(
        activityId: Long,
        incoming: List<AccountEntity>,
        updateExisting: Boolean
    ): Pair<Int, Int> = withContext(Dispatchers.IO) {
        var inserted = 0
        var updated = 0
        db.withTransaction {
            val toWrite = mutableListOf<AccountEntity>()
            for (raw in incoming) {
                val existing = (if (raw.phone.isNotBlank()) accountDao.findByPhone(activityId, raw.phone) else null)
                    ?: accountDao.findByNameAndType(activityId, raw.name, raw.partyType)
                if (existing != null) {
                    if (updateExisting) {
                        toWrite.add(
                            existing.copy(
                                name = raw.name,
                                phone = raw.phone.ifBlank { existing.phone },
                                notes = raw.notes,
                                creditLimit = raw.creditLimit,
                                updatedAt = System.currentTimeMillis()
                            )
                        )
                        updated++
                    }
                } else {
                    toWrite.add(raw.copy(id = 0L, activityId = activityId, updatedAt = System.currentTimeMillis()))
                    inserted++
                }
            }
            toWrite.chunked(500).forEach { chunk ->
                accountDao.upsertAccounts(chunk)
            }
            expMsgDao.insertAuditLog(
                AuditLogEntity(
                    activityId = activityId,
                    entityType = "ACCOUNT",
                    entityId = 0L,
                    action = "IMPORT",
                    summary = "استيراد حسابات من Excel: إضافة $inserted وتحديث $updated"
                )
            )
        }
        inserted to updated
    }

    suspend fun postBatchSchoolFee(
        activityId: Long,
        students: List<AccountEntity>,
        feeItem: ItemEntity,
        notes: String
    ): Int = withContext(Dispatchers.IO) {
        txDao.postBatchSchoolFeeAtomically(activityId, students, feeItem, notes)
    }

    fun observePagedInvoices(
        activityId: Long,
        typeFilter: String,
        query: String,
        limit: Int,
        fromMillis: Long = 0L,
        toMillis: Long = Long.MAX_VALUE
    ): Flow<List<InvoiceEntity>> =
        invoiceDao.observePagedInvoices(activityId, typeFilter, query.trim(), fromMillis, toMillis, limit)

    suspend fun getInvoiceWithLines(invoiceId: Long): Pair<InvoiceEntity?, List<InvoiceLineEntity>> =
        withContext(Dispatchers.IO) {
            invoiceDao.getInvoiceById(invoiceId) to invoiceDao.getLinesForInvoice(invoiceId)
        }

    suspend fun postInvoice(
        activityId: Long,
        invoiceType: String,
        accountId: Long?,
        accountNameSnapshot: String,
        paymentMethod: String,
        discount: Double,
        vatAmount: Double,
        vatInclusive: Boolean,
        paidAmount: Double,
        cashReceived: Double,
        isQuotation: Boolean,
        isReturn: Boolean,
        parentInvoiceId: Long?,
        notes: String,
        lines: List<InvoiceLineEntity>,
        paymentCurrency: String = "",
        exchangeRateToBase: Double = 1.0,
        foreignPaidAmountInput: Double? = null,
        fxGainLossBase: Double = 0.0
    ): Long = withContext(Dispatchers.IO) {
        txDao.postInvoiceAtomically(
            activityId = activityId,
            invoiceType = invoiceType,
            accountId = accountId,
            accountNameSnapshot = accountNameSnapshot,
            paymentMethod = paymentMethod,
            discount = discount,
            vatAmount = vatAmount,
            vatInclusive = vatInclusive,
            paidAmount = paidAmount,
            cashReceived = cashReceived,
            isQuotation = isQuotation,
            isReturn = isReturn,
            parentInvoiceId = parentInvoiceId,
            notes = notes,
            draftLines = lines,
            paymentCurrency = paymentCurrency,
            exchangeRateToBase = exchangeRateToBase,
            foreignPaidAmountInput = foreignPaidAmountInput,
            fxGainLossBase = fxGainLossBase
        )
    }

    suspend fun updatePostedInvoice(
        activityId: Long,
        existingInvoiceId: Long,
        invoiceType: String,
        accountId: Long?,
        accountNameSnapshot: String,
        paymentMethod: String,
        discount: Double,
        vatAmount: Double,
        vatInclusive: Boolean,
        paidAmount: Double,
        cashReceived: Double,
        isQuotation: Boolean,
        notes: String,
        lines: List<InvoiceLineEntity>,
        paymentCurrency: String = "",
        exchangeRateToBase: Double = 1.0,
        foreignPaidAmountInput: Double? = null,
        fxGainLossBase: Double = 0.0
    ): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        txDao.updatePostedInvoiceAtomically(
            activityId = activityId,
            existingInvoiceId = existingInvoiceId,
            invoiceType = invoiceType,
            accountId = accountId,
            accountNameSnapshot = accountNameSnapshot,
            paymentMethod = paymentMethod,
            discount = discount,
            vatAmount = vatAmount,
            vatInclusive = vatInclusive,
            paidAmount = paidAmount,
            cashReceived = cashReceived,
            isQuotation = isQuotation,
            notes = notes,
            draftLines = lines,
            paymentCurrency = paymentCurrency,
            exchangeRateToBase = exchangeRateToBase,
            foreignPaidAmountInput = foreignPaidAmountInput,
            fxGainLossBase = fxGainLossBase
        )
    }

    suspend fun convertQuotationToInvoice(activityId: Long, quotationId: Long): Long? =
        withContext(Dispatchers.IO) {
            txDao.convertQuotationToInvoiceAtomically(activityId, quotationId)
        }

    suspend fun cancelInvoice(activityId: Long, invoiceId: Long, reason: String): Pair<Boolean, String> =
        withContext(Dispatchers.IO) {
            txDao.cancelInvoiceAtomically(activityId, invoiceId, reason)
        }

    fun observeHeldCarts(activityId: Long): Flow<List<HeldCartEntity>> =
        invoiceDao.observeHeldCarts(activityId)

    suspend fun saveHeldCart(cart: HeldCartEntity): Long = withContext(Dispatchers.IO) {
        invoiceDao.insertHeldCart(cart)
    }

    suspend fun deleteHeldCart(id: Long, activityId: Long) = withContext(Dispatchers.IO) {
        invoiceDao.deleteHeldCart(id, activityId)
    }

    fun observePagedVouchers(
        activityId: Long,
        limit: Int,
        query: String = "",
        fromMillis: Long = 0L,
        toMillis: Long = Long.MAX_VALUE
    ): Flow<List<VoucherEntity>> =
        invoiceDao.observePagedVouchers(activityId, query.trim(), fromMillis, toMillis, limit)

    suspend fun postVoucher(
        activityId: Long,
        voucherType: String,
        accountId: Long,
        amount: Double,
        paymentChannel: String,
        notes: String,
        paymentCurrency: String = "",
        exchangeRateToBase: Double = 1.0,
        foreignAmountInput: Double? = null,
        settledBaseAmount: Double? = null
    ): Long = withContext(Dispatchers.IO) {
        txDao.postVoucherAtomically(
            activityId = activityId,
            voucherType = voucherType,
            accountId = accountId,
            amount = amount,
            paymentChannel = paymentChannel,
            notes = notes,
            paymentCurrency = paymentCurrency,
            exchangeRateToBase = exchangeRateToBase,
            foreignAmountInput = foreignAmountInput,
            settledBaseAmount = settledBaseAmount
        )
    }

    suspend fun cancelVoucher(activityId: Long, voucherId: Long, reason: String): Pair<Boolean, String> =
        withContext(Dispatchers.IO) {
            txDao.cancelVoucherAtomically(activityId, voucherId, reason)
        }

    private fun signedInvoiceAccountEffect(inv: InvoiceEntity, partyType: String): Double {
        if (inv.status == DocumentStatus.CANCELLED || inv.status == DocumentStatus.QUOTATION) return 0.0
        val rem = MoneyMath.round2(abs(inv.remainingAmount))
        if (rem <= 0.005) return 0.0
        return if (partyType == PartyType.SUPPLIER) {
            when {
                inv.invoiceType == InvoiceType.PURCHASE && !inv.isReturn -> rem
                inv.invoiceType == InvoiceType.PURCHASE && inv.isReturn -> -rem
                inv.invoiceType == InvoiceType.SALE && !inv.isReturn -> -rem
                inv.invoiceType == InvoiceType.SALE && inv.isReturn -> rem
                else -> 0.0
            }
        } else {
            when {
                inv.invoiceType == InvoiceType.SALE && !inv.isReturn -> rem
                inv.invoiceType == InvoiceType.SALE && inv.isReturn -> -rem
                inv.invoiceType == InvoiceType.PURCHASE && !inv.isReturn -> -rem
                inv.invoiceType == InvoiceType.PURCHASE && inv.isReturn -> rem
                else -> 0.0
            }
        }
    }

    private fun signedVoucherAccountEffect(v: VoucherEntity, partyType: String): Double {
        if (v.status == DocumentStatus.CANCELLED) return 0.0
        val amt = MoneyMath.round2(abs(v.amount))
        if (amt <= 0.005) return 0.0
        return if (partyType == PartyType.SUPPLIER) {
            if (v.voucherType == VoucherType.PAYMENT) -amt else amt
        } else {
            if (v.voucherType == VoucherType.RECEIPT) -amt else amt
        }
    }

    suspend fun buildStatementWithOpening(
        activityId: Long,
        accountId: Long,
        fromMillis: Long,
        toMillis: Long
    ): StatementResult = withContext(Dispatchers.IO) {
        val account = accountDao.getAccountById(accountId) ?: return@withContext StatementResult()
        val partyType = account.partyType
        val isSupplier = partyType == PartyType.SUPPLIER

        val allInvoices = invoiceDao.getInvoicesForAccountInRange(activityId, accountId, 0L, Long.MAX_VALUE)
        val allVouchers = invoiceDao.getVouchersForAccountInRange(activityId, accountId, 0L, Long.MAX_VALUE)

        val allTimeDelta = MoneyMath.round2(
            allInvoices.sumOf { signedInvoiceAccountEffect(it, partyType) } +
                allVouchers.sumOf { signedVoucherAccountEffect(it, partyType) }
        )
        val initialOpening = MoneyMath.subtract(account.balance, allTimeDelta)
        val prePeriodDelta = MoneyMath.round2(
            allInvoices.filter { it.createdAt < fromMillis }.sumOf { signedInvoiceAccountEffect(it, partyType) } +
                allVouchers.filter { it.createdAt < fromMillis }.sumOf { signedVoucherAccountEffect(it, partyType) }
        )
        val periodOpening = MoneyMath.add(initialOpening, prePeriodDelta)

        val invoicesInRange = allInvoices.filter { it.createdAt in fromMillis..toMillis }
        val vouchersInRange = allVouchers.filter { it.createdAt in fromMillis..toMillis }

        val rawEvents = mutableListOf<Triple<Long, String, StatementEntry>>()
        for (inv in invoicesInRange) {
            val isCancelled = inv.status == DocumentStatus.CANCELLED
            val label = when {
                inv.isReturn -> "إشعار مرتجع"
                inv.invoiceType == InvoiceType.PURCHASE -> "فاتورة مشتريات (${inv.paymentMethod})"
                else -> "فاتورة مبيعات/رسوم"
            }
            val fxInfo = if (inv.paymentCurrency.isNotBlank() && inv.exchangeRateToBase != 1.0 && inv.foreignPaidAmount > 0.0) {
                " • ${MoneyMath.formatPlainNumber(inv.foreignPaidAmount)} ${inv.paymentCurrency} @ ${MoneyMath.formatRate(inv.exchangeRateToBase)}"
            } else ""

            val isImmediateCash = inv.paymentMethod == PaymentMethod.CASH || inv.paymentMethod == PaymentMethod.CARD_BANK
            val delta = signedInvoiceAccountEffect(inv, partyType)

            // Cash invoices never affect customer/supplier debit/payable balance (Rule II.2)
            val (debit, credit) = when {
                isImmediateCash -> 0.0 to 0.0
                !isSupplier && delta >= 0.0 -> inv.totalAmount to inv.paidAmount
                !isSupplier && delta < 0.0 -> inv.paidAmount to inv.totalAmount
                isSupplier && delta >= 0.0 -> inv.paidAmount to inv.totalAmount
                else -> inv.totalAmount to inv.paidAmount
            }
            val desc = when {
                isCancelled -> "$label - ملغاة"
                isImmediateCash -> "$label (نقدي مسدد: ${MoneyMath.formatPlainNumber(inv.totalAmount)} — لا يؤثر على الرصيد$fxInfo)"
                else -> "$label (إجمالي: ${MoneyMath.formatPlainNumber(inv.totalAmount)} | مدفوع: ${MoneyMath.formatPlainNumber(inv.paidAmount)}$fxInfo)"
            }
            rawEvents.add(
                Triple(
                    inv.createdAt,
                    inv.invoiceNumber,
                    StatementEntry(
                        dateMillis = inv.createdAt,
                        docNumber = inv.invoiceNumber,
                        description = desc,
                        debit = debit,
                        credit = credit,
                        runningBalance = 0.0,
                        isCancelled = isCancelled
                    )
                )
            )
        }

        for (v in vouchersInRange) {
            val isCancelled = v.status == DocumentStatus.CANCELLED
            val label = if (v.voucherType == VoucherType.RECEIPT) "سند قبض" else "سند صرف"
            val fxInfo = if (v.paymentCurrency.isNotBlank() && v.exchangeRateToBase != 1.0 && v.foreignAmount > 0.0) {
                " [${MoneyMath.formatPlainNumber(v.foreignAmount)} ${v.paymentCurrency} @ ${MoneyMath.formatRate(v.exchangeRateToBase)}]"
            } else ""
            val fxDiff = if (!MoneyMath.isZero(v.fxGainLossBase)) {
                " (فرق صرف: ${MoneyMath.formatPlainNumber(v.fxGainLossBase)})"
            } else ""

            // Rule II.3 & II.4:
            // Customer RECEIPT -> Credit (reduces debit); Customer PAYMENT -> Debit (adds to debit)
            // Supplier PAYMENT -> Debit (reduces payable); Supplier RECEIPT -> Credit (adds to payable)
            val (debit, credit) = if (v.voucherType == VoucherType.RECEIPT) {
                0.0 to v.amount
            } else {
                v.amount to 0.0
            }

            rawEvents.add(
                Triple(
                    v.createdAt,
                    v.voucherNumber,
                    StatementEntry(
                        dateMillis = v.createdAt,
                        docNumber = v.voucherNumber,
                        description = if (isCancelled) "$label - ملغى" else "$label ${v.notes}$fxInfo$fxDiff".trim(),
                        debit = debit,
                        credit = credit,
                        runningBalance = 0.0,
                        isCancelled = isCancelled
                    )
                )
            )
        }

        val sorted = rawEvents.sortedWith(compareBy<Triple<Long, String, StatementEntry>>({ it.first }, { it.second }))
        var running = periodOpening
        val finalEntries = sorted.map { (_, _, entry) ->
            if (!entry.isCancelled) {
                val step = if (isSupplier) {
                    MoneyMath.subtract(entry.credit, entry.debit)
                } else {
                    MoneyMath.subtract(entry.debit, entry.credit)
                }
                running = MoneyMath.add(running, step)
            }
            entry.copy(runningBalance = running)
        }
        StatementResult(
            openingBalance = periodOpening,
            closingBalance = running,
            entries = finalEntries
        )
    }

    suspend fun buildStatementOfAccount(
        activityId: Long,
        accountId: Long,
        fromMillis: Long,
        toMillis: Long
    ): List<StatementEntry> = buildStatementWithOpening(activityId, accountId, fromMillis, toMillis).entries

    fun observePagedExpenses(
        activityId: Long,
        category: String,
        query: String,
        limit: Int,
        fromMillis: Long = 0L,
        toMillis: Long = Long.MAX_VALUE
    ): Flow<List<ExpenseEntity>> =
        expMsgDao.observePagedExpenses(activityId, category, query.trim(), fromMillis, toMillis, limit)

    suspend fun getAllExpenses(activityId: Long): List<ExpenseEntity> = withContext(Dispatchers.IO) {
        expMsgDao.getAllExpensesForActivity(activityId)
    }

    private suspend fun insertJournalForCashOutflow(
        activityId: Long,
        sourceType: String,
        sourceId: Long,
        referenceNumber: String,
        description: String,
        entryDate: Long,
        debitAccountCode: String,
        creditAccountCode: String,
        amount: Double
    ) {
        val cleanAmt = MoneyMath.round2(abs(amount))
        if (cleanAmt <= 0.005) return
        val cleanDate = entryDate.takeIf { it > 0L } ?: System.currentTimeMillis().coerceAtLeast(1L)
        val seq = journalDao.countJournalEntries(activityId) + 1
        val entryNumber = "JRN-${seq.toString().padStart(6, '0')}"
        val entryId = journalDao.insertJournalEntry(
            JournalEntryEntity(
                activityId = activityId,
                entryNumber = entryNumber,
                sourceType = sourceType,
                sourceId = sourceId,
                referenceNumber = referenceNumber,
                description = description,
                entryDate = cleanDate,
                totalDebit = cleanAmt,
                totalCredit = cleanAmt,
                isReversed = false,
                createdAt = cleanDate
            )
        )
        journalDao.insertJournalLines(
            listOf(
                JournalLineEntity(
                    activityId = activityId,
                    entryId = entryId,
                    accountCode = debitAccountCode,
                    accountNameAr = ChartOfAccounts.nameAr(debitAccountCode),
                    debit = cleanAmt,
                    credit = 0.0,
                    lineMemo = description
                ),
                JournalLineEntity(
                    activityId = activityId,
                    entryId = entryId,
                    accountCode = creditAccountCode,
                    accountNameAr = ChartOfAccounts.nameAr(creditAccountCode),
                    debit = 0.0,
                    credit = cleanAmt,
                    lineMemo = description
                )
            )
        )
    }

    suspend fun insertExpense(expense: ExpenseEntity): Long = withContext(Dispatchers.IO) {
        val cleanAmt = MoneyMath.round2(abs(expense.amount))
        if (cleanAmt <= 0.005) return@withContext 0L
        val cleanDate = expense.incurredAt.takeIf { it > 0L } ?: System.currentTimeMillis().coerceAtLeast(1L)
        val sanitized = expense.copy(
            amount = cleanAmt,
            foreignAmount = MoneyMath.round2(abs(expense.foreignAmount).takeIf { it > 0.0 } ?: cleanAmt),
            incurredAt = cleanDate
        )
        db.withTransaction {
            val id = expMsgDao.insertExpense(sanitized)
            insertJournalForCashOutflow(
                activityId = sanitized.activityId,
                sourceType = "EXPENSE",
                sourceId = id,
                referenceNumber = "EXP-$id",
                description = "مصروف: ${sanitized.category} — ${sanitized.description}",
                entryDate = cleanDate,
                debitAccountCode = ChartOfAccounts.OPERATING_EXPENSES,
                creditAccountCode = ChartOfAccounts.CASH,
                amount = cleanAmt
            )
            id
        }
    }

    suspend fun bulkImportExpenses(activityId: Long, expenses: List<ExpenseEntity>): Int =
        withContext(Dispatchers.IO) {
            db.withTransaction {
                val sanitizedList = expenses.mapNotNull { exp ->
                    val amt = MoneyMath.round2(abs(exp.amount))
                    if (amt <= 0.005) null
                    else exp.copy(
                        id = 0L,
                        activityId = activityId,
                        amount = amt,
                        incurredAt = exp.incurredAt.takeIf { it > 0L } ?: System.currentTimeMillis().coerceAtLeast(1L)
                    )
                }
                sanitizedList.chunked(500).forEach { expMsgDao.insertExpenses(it) }
                sanitizedList.forEach { exp ->
                    insertJournalForCashOutflow(
                        activityId = activityId,
                        sourceType = "EXPENSE_IMPORT",
                        sourceId = 0L,
                        referenceNumber = "IMP-${exp.category}",
                        description = "مصروف مستورد: ${exp.category} — ${exp.description}",
                        entryDate = exp.incurredAt,
                        debitAccountCode = ChartOfAccounts.OPERATING_EXPENSES,
                        creditAccountCode = ChartOfAccounts.CASH,
                        amount = exp.amount
                    )
                }
                expMsgDao.insertAuditLog(
                    AuditLogEntity(
                        activityId = activityId,
                        entityType = "EXPENSE",
                        entityId = 0L,
                        action = "IMPORT",
                        summary = "استيراد ${sanitizedList.size} مصروف من Excel"
                    )
                )
                sanitizedList.size
            }
        }

    suspend fun deleteExpense(id: Long, activityId: Long) = withContext(Dispatchers.IO) {
        db.withTransaction {
            val existing = expMsgDao.getAllExpensesForActivity(activityId).firstOrNull { it.id == id }
            expMsgDao.deleteExpense(id, activityId)
            if (existing != null && existing.amount > 0.005) {
                journalDao.markReversed(activityId, "EXPENSE", id)
                insertJournalForCashOutflow(
                    activityId = activityId,
                    sourceType = "EXPENSE_CANCEL",
                    sourceId = id,
                    referenceNumber = "EXP-$id",
                    description = "عكس حذف مصروف: ${existing.description}",
                    entryDate = System.currentTimeMillis().coerceAtLeast(1L),
                    debitAccountCode = ChartOfAccounts.CASH,
                    creditAccountCode = ChartOfAccounts.OPERATING_EXPENSES,
                    amount = existing.amount
                )
            }
        }
    }

    // Recurring Expenses
    fun observeRecurringExpenses(activityId: Long): Flow<List<RecurringExpenseEntity>> =
        expMsgDao.observeRecurringExpenses(activityId)

    suspend fun upsertRecurringExpense(rec: RecurringExpenseEntity): Long = withContext(Dispatchers.IO) {
        val cleanAmt = MoneyMath.round2(abs(rec.amount))
        expMsgDao.upsertRecurringExpense(rec.copy(amount = cleanAmt))
    }

    suspend fun deleteRecurringExpense(id: Long, activityId: Long) = withContext(Dispatchers.IO) {
        expMsgDao.deleteRecurringExpense(id, activityId)
    }

    // Owner Drawings
    fun observeOwnerDrawings(activityId: Long): Flow<List<OwnerDrawingEntity>> =
        expMsgDao.observeOwnerDrawings(activityId)

    suspend fun addOwnerDrawing(drawing: OwnerDrawingEntity): Long = withContext(Dispatchers.IO) {
        val cleanAmt = MoneyMath.round2(abs(drawing.amount))
        if (cleanAmt <= 0.005) return@withContext 0L
        val cleanDate = drawing.drawnAt.takeIf { it > 0L } ?: System.currentTimeMillis().coerceAtLeast(1L)
        val sanitized = drawing.copy(
            amount = cleanAmt,
            foreignAmount = MoneyMath.round2(abs(drawing.foreignAmount).takeIf { it > 0.0 } ?: cleanAmt),
            drawnAt = cleanDate
        )
        db.withTransaction {
            val id = expMsgDao.insertOwnerDrawing(sanitized)
            insertJournalForCashOutflow(
                activityId = sanitized.activityId,
                sourceType = "DRAWING",
                sourceId = id,
                referenceNumber = "DRW-$id",
                description = "مسحوبات شخصية: ${sanitized.partnerName}",
                entryDate = cleanDate,
                debitAccountCode = ChartOfAccounts.OWNER_DRAWINGS,
                creditAccountCode = ChartOfAccounts.CASH,
                amount = cleanAmt
            )
            expMsgDao.insertAuditLog(
                AuditLogEntity(
                    activityId = sanitized.activityId,
                    entityType = "DRAWING",
                    entityId = id,
                    action = "CREATE",
                    summary = "مسحوبات شخصية (${sanitized.partnerName}) بقيمة ${MoneyMath.formatPlainNumber(sanitized.amount)}",
                    createdAt = cleanDate
                )
            )
            id
        }
    }

    // Shift Closings (Z-Report)
    fun observeShiftClosings(activityId: Long): Flow<List<ShiftClosingEntity>> =
        expMsgDao.observeShiftClosings(activityId)

    suspend fun closeShift(shift: ShiftClosingEntity): Long = withContext(Dispatchers.IO) {
        val id = expMsgDao.insertShiftClosing(shift)
        expMsgDao.insertAuditLog(
            AuditLogEntity(
                activityId = shift.activityId,
                entityType = "SHIFT",
                entityId = id,
                action = "CLOSE",
                summary = "إقفال وردية (Z-Report): الفعلي ${MoneyMath.formatPlainNumber(shift.actualCash)} | الفارق ${MoneyMath.formatPlainNumber(shift.variance)}"
            )
        )
        id
    }

    fun observeTemplates(activityId: Long): Flow<List<MessageTemplateEntity>> =
        expMsgDao.observeTemplates(activityId)

    suspend fun upsertTemplate(template: MessageTemplateEntity): Long = withContext(Dispatchers.IO) {
        expMsgDao.upsertTemplate(template)
    }

    suspend fun deleteTemplate(id: Long, activityId: Long) = withContext(Dispatchers.IO) {
        expMsgDao.deleteTemplate(id, activityId)
    }

    fun observeMessageLogs(activityId: Long, limit: Int = 100): Flow<List<MessageLogEntity>> =
        expMsgDao.observeMessageLogs(activityId, limit)

    suspend fun logMessageSent(log: MessageLogEntity) = withContext(Dispatchers.IO) {
        expMsgDao.insertMessageLog(log)
    }

    fun observeAuditLogs(activityId: Long, limit: Int = 100): Flow<List<AuditLogEntity>> =
        expMsgDao.observeAuditLogs(activityId, limit)

    fun observeTopSellingItems(activityId: Long): Flow<List<TopSellingItemStat>> =
        invoiceDao.observeTopSellingItems(activityId)

    fun observeWeeklyChartPoints(activityId: Long): Flow<List<DailyChartStat>> {
        val start7 = MoneyMath.startOfDaysAgoMillis(6)
        return combine(
            invoiceDao.observeApprovedSalesSince(activityId, start7),
            expMsgDao.observeExpensesSince(activityId, start7)
        ) { sales, expenses ->
            val cal = Calendar.getInstance()
            fun dayKey(ts: Long): Int {
                cal.timeInMillis = ts
                return cal.get(Calendar.YEAR) * 1000 + cal.get(Calendar.DAY_OF_YEAR)
            }
            val salesByDay = sales.groupBy { dayKey(it.createdAt) }
            val expByDay = expenses.groupBy { dayKey(it.incurredAt) }

            (6 downTo 0).map { daysAgo ->
                val dayStart = MoneyMath.startOfDaysAgoMillis(daysAgo)
                val key = dayKey(dayStart)
                val daySales = salesByDay[key]?.sumOf { if (it.isReturn) -it.totalAmount else it.totalAmount } ?: 0.0
                val dayExp = expByDay[key]?.sumOf { it.amount } ?: 0.0
                DailyChartStat(
                    label = MoneyMath.shortDayName(dayStart, L10n.currentLanguage),
                    salesTotal = MoneyMath.round2(daySales.coerceAtLeast(0.0)),
                    expensesTotal = MoneyMath.round2(dayExp.coerceAtLeast(0.0))
                )
            }
        }
    }

    private fun buildCurrencyVaults(
        baseCurrencySymbol: String,
        currencies: List<CurrencyEntity>,
        invFlows: List<InvoiceCurrencyFlowStat>,
        voucherFlows: List<VoucherCurrencyFlowStat>,
        expFlows: List<SimpleCurrencyOutflowStat>,
        drawFlows: List<SimpleCurrencyOutflowStat>,
        lang: AppLanguage
    ): List<CurrencyVaultRow> {
        val cleanBase = baseCurrencySymbol.trim().ifEmpty { CurrencyCatalog.DEFAULT_BASE_CURRENCY }
        val configuredMap = currencies.associateBy { it.symbol.trim() }

        fun norm(raw: String): String = raw.trim().ifEmpty { cleanBase }

        val allSymbols = linkedSetOf<String>()
        allSymbols.add(cleanBase)
        currencies.filter { it.isActive || it.isBase }.forEach { allSymbols.add(it.symbol.trim()) }
        invFlows.forEach { allSymbols.add(norm(it.currencySymbol)) }
        voucherFlows.forEach { allSymbols.add(norm(it.currencySymbol)) }
        expFlows.forEach { allSymbols.add(norm(it.currencySymbol)) }
        drawFlows.forEach { allSymbols.add(norm(it.currencySymbol)) }

        val invByCur = invFlows.groupBy { norm(it.currencySymbol) }
        val vchByCur = voucherFlows.groupBy { norm(it.currencySymbol) }
        val expByCur = expFlows.groupBy { norm(it.currencySymbol) }
        val drwByCur = drawFlows.groupBy { norm(it.currencySymbol) }

        return allSymbols.mapNotNull { sym ->
            val conf = configuredMap[sym]
            val isBase = sym == cleanBase || (conf?.isBase == true)
            val rate = if (isBase) 1.0 else (conf?.rateToBase?.takeIf { it > 0.0 } ?: 1.0)

            val invList = invByCur[sym].orEmpty()
            val vchList = vchByCur[sym].orEmpty()
            val expList = expByCur[sym].orEmpty()
            val drwList = drwByCur[sym].orEmpty()

            val saleCash = invList.sumOf { it.saleCashForeign }
            val saleCard = invList.sumOf { it.saleCardForeign }
            val purCash = invList.sumOf { it.purchaseCashForeign }
            val purCard = invList.sumOf { it.purchaseCardForeign }

            val rcvCash = vchList.sumOf { it.receiptCashForeign }
            val rcvCard = vchList.sumOf { it.receiptCardForeign }
            val payCash = vchList.sumOf { it.paymentCashForeign }
            val payCard = vchList.sumOf { it.paymentCardForeign }

            val expOut = expList.sumOf { it.outflowForeign }
            val drwOut = drwList.sumOf { it.outflowForeign }

            val cashBal = MoneyMath.round2(saleCash + rcvCash - purCash - payCash - expOut - drwOut)
            val cardBal = MoneyMath.round2(saleCard + rcvCard - purCard - payCard)
            val totalForeign = MoneyMath.add(cashBal, cardBal)
            val inflow = MoneyMath.round2(saleCash + saleCard + rcvCash + rcvCard)
            val outflow = MoneyMath.round2(purCash + purCard + payCash + payCard + expOut + drwOut)
            val eqBase = MoneyMath.convertForeignToBase(totalForeign, rate)

            val hasActivity = !MoneyMath.isZero(totalForeign) || !MoneyMath.isZero(inflow) || !MoneyMath.isZero(outflow)
            if (!isBase && conf?.isActive == false && !hasActivity) {
                null
            } else {
                val localizedName = when {
                    conf != null && (lang == AppLanguage.AR || lang == AppLanguage.UR) -> conf.nameAr
                    conf != null -> conf.nameEn
                    else -> CurrencyCatalog.displayName(sym, lang)
                }
                CurrencyVaultRow(
                    symbol = sym,
                    name = localizedName,
                    isBase = isBase,
                    currentRateToBase = rate,
                    cashBalance = cashBal,
                    cardBankBalance = cardBal,
                    totalForeign = totalForeign,
                    inflowForeign = inflow,
                    outflowForeign = outflow,
                    equivalentInBase = eqBase
                )
            }
        }
    }

    private fun observeVaultsFlow(activityId: Long): Flow<List<CurrencyVaultRow>> = combine(
        settingsDao.observeAllActivities(),
        settingsDao.observeCurrencies(activityId),
        invoiceDao.observeInvoiceTreasuryByCurrency(activityId),
        invoiceDao.observeVoucherTreasuryByCurrency(activityId),
        expMsgDao.observeExpenseByCurrency(activityId),
        expMsgDao.observeDrawingByCurrency(activityId)
    ) { arr ->
        @Suppress("UNCHECKED_CAST")
        val acts = arr[0] as List<ActivityProfileEntity>
        @Suppress("UNCHECKED_CAST")
        val currencies = arr[1] as List<CurrencyEntity>
        @Suppress("UNCHECKED_CAST")
        val invFlows = arr[2] as List<InvoiceCurrencyFlowStat>
        @Suppress("UNCHECKED_CAST")
        val vchFlows = arr[3] as List<VoucherCurrencyFlowStat>
        @Suppress("UNCHECKED_CAST")
        val expFlows = arr[4] as List<SimpleCurrencyOutflowStat>
        @Suppress("UNCHECKED_CAST")
        val drwFlows = arr[5] as List<SimpleCurrencyOutflowStat>

        val baseSym = acts.firstOrNull { it.id == activityId }?.currencySymbol
            ?: CurrencyCatalog.DEFAULT_BASE_CURRENCY
        buildCurrencyVaults(baseSym, currencies, invFlows, vchFlows, expFlows, drwFlows, L10n.currentLanguage)
    }

    fun observeDashboardMetrics(activityId: Long, expiryAlertDays: Int = 90): Flow<DashboardMetrics> {
        val todayStart = MoneyMath.startOfTodayMillis()
        val monthStart = MoneyMath.startOfMonthMillis()
        val now = System.currentTimeMillis() + 86_400_000L

        val vaultsFlow = observeVaultsFlow(activityId)

        val monthProfitFlow = combine(
            invoiceDao.observeSalesTotal(activityId, monthStart, now),
            invoiceDao.observeCogsTotal(activityId, monthStart, now),
            expMsgDao.observeExpensesTotal(activityId, monthStart, now),
            invoiceDao.observeSpoilageTotal(activityId, monthStart, now),
            combine(
                invoiceDao.observeInvoiceFxGainLossTotal(activityId, monthStart, now),
                invoiceDao.observeVoucherFxGainLossTotal(activityId, monthStart, now)
            ) { invFx, vchFx -> MoneyMath.add(invFx, vchFx) }
        ) { sales, cogs, exp, spoil, fxGain ->
            MoneyMath.round2(sales - cogs - exp - spoil + fxGain)
        }

        val alertsFlow = combine(
            itemDao.observeLowStockItems(activityId),
            itemDao.observeExpiringItems(activityId, MoneyMath.daysFromNowMillis(expiryAlertDays)),
            accountDao.observeDebtorCount(activityId),
            accountDao.observeExpiringSubscriptions(activityId, MoneyMath.daysFromNowMillis(14))
        ) { low, exp, debtors, expSubs ->
            listOf(low.size, exp.size, debtors, expSubs.size)
        }

        val extraCountsFlow = combine(
            invoiceDao.observePurchasesTotal(activityId, todayStart, now),
            invoiceDao.observeCreditPurchasesTotal(activityId),
            invoiceDao.observeApprovedVouchersTotal(activityId),
            invoiceDao.observeApprovedVoucherCount(activityId),
            invoiceDao.observeInvoiceCount(activityId)
        ) { todayPur, creditPur, vchTotal, vchCnt, invCnt ->
            listOf(todayPur, creditPur, vchTotal, vchCnt.toDouble(), invCnt.toDouble())
        }

        val inventoryAccountsCountsFlow = combine(
            expMsgDao.observeAllExpensesTotal(activityId),
            itemDao.observeItemCount(activityId),
            itemDao.observeInventoryCostValue(activityId),
            accountDao.observeSuppliersCount(activityId),
            accountDao.observeCustomersCount(activityId)
        ) { allExp, itemsCnt, invCost, supCnt, custCnt ->
            listOf(allExp, itemsCnt.toDouble(), invCost, supCnt.toDouble(), custCnt.toDouble())
        }

        return combine(
            invoiceDao.observeSalesTotal(activityId, todayStart, now),
            vaultsFlow,
            accountDao.observeTotalReceivables(activityId),
            accountDao.observeTotalPayables(activityId),
            expMsgDao.observeExpensesTotal(activityId, todayStart, now),
            monthProfitFlow,
            alertsFlow,
            observeWeeklyChartPoints(activityId),
            extraCountsFlow,
            inventoryAccountsCountsFlow
        ) { values ->
            val todaySales = values[0] as Double
            @Suppress("UNCHECKED_CAST")
            val vaults = values[1] as List<CurrencyVaultRow>
            val rec = values[2] as Double
            val pay = values[3] as Double
            val todayExp = values[4] as Double
            val netProfit = values[5] as Double
            @Suppress("UNCHECKED_CAST")
            val alerts = values[6] as List<Int>
            @Suppress("UNCHECKED_CAST")
            val chartPoints = values[7] as List<DailyChartStat>
            @Suppress("UNCHECKED_CAST")
            val extra = values[8] as List<Double>
            @Suppress("UNCHECKED_CAST")
            val invAcc = values[9] as List<Double>

            val cashBase = MoneyMath.round2(vaults.sumOf { MoneyMath.convertForeignToBase(it.cashBalance, it.currentRateToBase) })
            val cardBase = MoneyMath.round2(vaults.sumOf { MoneyMath.convertForeignToBase(it.cardBankBalance, it.currentRateToBase) })
            val totalTreasury = MoneyMath.round2(vaults.sumOf { it.equivalentInBase })

            DashboardMetrics(
                todaySales = todaySales,
                todayPurchases = extra[0],
                creditPurchasesTotal = extra[1],
                cashDrawerBalance = cashBase,
                cardBankBalance = cardBase,
                totalReceivables = rec,
                totalPayables = pay,
                todayExpenses = todayExp,
                allExpensesTotal = invAcc[0],
                monthNetProfit = netProfit,
                vouchersTotal = extra[2],
                vouchersCount = extra[3].toInt(),
                allInvoicesCount = extra[4].toInt(),
                itemsCount = invAcc[1].toInt(),
                inventoryCostValue = invAcc[2],
                suppliersCount = invAcc[3].toInt(),
                customersCount = invAcc[4].toInt(),
                lowStockCount = alerts[0],
                expiringSoonCount = alerts[1],
                debtorCount = alerts[2],
                expiringSubscriptionsCount = alerts[3],
                weeklyChartPoints = chartPoints,
                currencyVaults = vaults,
                totalTreasuryInBase = totalTreasury
            )
        }
    }

    fun observeProfitLoss(
        activityId: Long,
        fromMillis: Long,
        toMillis: Long
    ): Flow<ProfitLossSummary> {
        val periodFlow = combine(
            invoiceDao.observeSalesTotal(activityId, fromMillis, toMillis),
            invoiceDao.observeCogsTotal(activityId, fromMillis, toMillis),
            expMsgDao.observeExpensesTotal(activityId, fromMillis, toMillis),
            invoiceDao.observeSpoilageTotal(activityId, fromMillis, toMillis),
            invoiceDao.observeVatCollectedTotal(activityId, fromMillis, toMillis),
            combine(
                invoiceDao.observeInvoiceFxGainLossTotal(activityId, fromMillis, toMillis),
                invoiceDao.observeVoucherFxGainLossTotal(activityId, fromMillis, toMillis)
            ) { invFx, vchFx -> MoneyMath.add(invFx, vchFx) }
        ) { arr ->
            val sales = arr[0]
            val cogs = arr[1]
            val exp = arr[2]
            val spoil = arr[3]
            val vat = arr[4]
            val fxGain = arr[5]
            val gross = MoneyMath.subtract(sales, cogs)
            val net = MoneyMath.round2(gross - exp - spoil + fxGain)
            listOf(sales, cogs, gross, exp, spoil, fxGain, net, vat)
        }

        val drawerBaseFlow = combine(
            invoiceDao.observeAllSaleCashPaidTotal(activityId),
            invoiceDao.observeAllReceiptVouchersTotal(activityId),
            invoiceDao.observeAllPurchaseCashPaidTotal(activityId),
            invoiceDao.observeAllPaymentVouchersTotal(activityId),
            expMsgDao.observeAllExpensesTotal(activityId)
        ) { saleCash, rcvCash, purCash, payCash, allExp ->
            listOf(saleCash, rcvCash, purCash, payCash, allExp)
        }

        return combine(
            periodFlow,
            drawerBaseFlow,
            expMsgDao.observeAllDrawingsTotal(activityId),
            observeVaultsFlow(activityId)
        ) { p, d, drawings, vaults ->
            val cashBase = MoneyMath.round2(vaults.sumOf { MoneyMath.convertForeignToBase(it.cashBalance, it.currentRateToBase) })
            val cardBase = MoneyMath.round2(vaults.sumOf { MoneyMath.convertForeignToBase(it.cardBankBalance, it.currentRateToBase) })
            val totalTreasury = MoneyMath.round2(vaults.sumOf { it.equivalentInBase })

            ProfitLossSummary(
                salesTotal = p[0],
                cogsTotal = p[1],
                grossProfit = p[2],
                expensesTotal = p[3],
                spoilageTotal = p[4],
                fxGainLossTotal = p[5],
                netProfit = p[6],
                vatCollected = p[7],
                cashInSales = d[0],
                cashInReceipts = d[1],
                cashOutPurchases = d[2],
                cashOutPayments = d[3],
                cashOutExpenses = d[4],
                ownerDrawingsTotal = drawings,
                cashDrawerBalance = cashBase,
                cardBankBalance = cardBase,
                currencyVaults = vaults,
                totalTreasuryInBase = totalTreasury
            )
        }
    }

    fun observeExpensesByCategory(
        activityId: Long,
        fromMillis: Long,
        toMillis: Long
    ): Flow<List<ExpenseCategoryStat>> = expMsgDao.observeExpensesByCategory(activityId, fromMillis, toMillis)

    fun observeFinancialStatements(
        activityId: Long,
        fromMillis: Long,
        toMillis: Long
    ): Flow<FinancialStatementsBundle> = combine(
        observeVaultsFlow(activityId),
        accountDao.observeAllAccountsForActivity(activityId),
        itemDao.observeAllItemsForActivity(activityId),
        invoiceDao.observeApprovedSalesSince(activityId, 0L),
        journalDao.observeJournalEntries(activityId, 60),
        journalDao.observeAllJournalLines(activityId)
    ) { arr ->
        @Suppress("UNCHECKED_CAST")
        val vaults = arr[0] as List<CurrencyVaultRow>
        @Suppress("UNCHECKED_CAST")
        val accounts = arr[1] as List<AccountEntity>
        @Suppress("UNCHECKED_CAST")
        val items = arr[2] as List<ItemEntity>
        @Suppress("UNCHECKED_CAST")
        val recentEntries = arr[4] as List<JournalEntryEntity>
        @Suppress("UNCHECKED_CAST")
        val allJLines = arr[5] as List<JournalLineEntity>

        withContext(Dispatchers.IO) {
            computeFinancialStatementsBundle(
                activityId = activityId,
                fromMillis = fromMillis,
                toMillis = toMillis,
                vaults = vaults,
                accounts = accounts,
                items = items,
                recentEntries = recentEntries,
                allJLines = allJLines
            )
        }
    }

    suspend fun getFinancialStatementsSnapshot(
        activityId: Long,
        fromMillis: Long,
        toMillis: Long
    ): FinancialStatementsBundle = withContext(Dispatchers.IO) {
        val acts = settingsDao.getAllActivitiesOnce()
        val currencies = settingsDao.getCurrenciesOnce(activityId)
        val baseSym = acts.firstOrNull { it.id == activityId }?.currencySymbol ?: CurrencyCatalog.DEFAULT_BASE_CURRENCY

        val allInvoices = invoiceDao.getAllInvoicesForActivity(activityId).filter { it.status == DocumentStatus.APPROVED }
        val allVouchers = invoiceDao.getAllVouchersForActivity(activityId).filter { it.status == DocumentStatus.APPROVED }
        val allExpenses = expMsgDao.getAllExpensesForActivity(activityId)
        val allDrawings = expMsgDao.getAllDrawingsForActivity(activityId)
        val accounts = accountDao.getAllAccountsForActivity(activityId)
        val items = itemDao.getAllItemsForActivity(activityId)

        val invFlows = allInvoices.groupBy { it.paymentCurrency }.map { (sym, list) ->
            fun paidAmt(inv: InvoiceEntity) = if (inv.foreignPaidAmount > 0.0) inv.foreignPaidAmount else inv.paidAmount
            fun signedPaid(inv: InvoiceEntity) = if (inv.isReturn) -paidAmt(inv) else paidAmt(inv)
            InvoiceCurrencyFlowStat(
                currencySymbol = sym,
                saleCashForeign = list.filter { it.invoiceType == InvoiceType.SALE && it.paymentMethod != PaymentMethod.CARD_BANK }.sumOf { signedPaid(it) },
                saleCardForeign = list.filter { it.invoiceType == InvoiceType.SALE && it.paymentMethod == PaymentMethod.CARD_BANK }.sumOf { signedPaid(it) },
                purchaseCashForeign = list.filter { it.invoiceType == InvoiceType.PURCHASE && it.paymentMethod != PaymentMethod.CARD_BANK }.sumOf { signedPaid(it) },
                purchaseCardForeign = list.filter { it.invoiceType == InvoiceType.PURCHASE && it.paymentMethod == PaymentMethod.CARD_BANK }.sumOf { signedPaid(it) }
            )
        }
        val vchFlows = allVouchers.groupBy { it.paymentCurrency }.map { (sym, list) ->
            fun vAmt(v: VoucherEntity) = if (v.foreignAmount > 0.0) v.foreignAmount else v.amount
            VoucherCurrencyFlowStat(
                currencySymbol = sym,
                receiptCashForeign = list.filter { it.voucherType == VoucherType.RECEIPT && it.paymentChannel == "CASH" }.sumOf { vAmt(it) },
                receiptCardForeign = list.filter { it.voucherType == VoucherType.RECEIPT && it.paymentChannel != "CASH" }.sumOf { vAmt(it) },
                paymentCashForeign = list.filter { it.voucherType == VoucherType.PAYMENT && it.paymentChannel == "CASH" }.sumOf { vAmt(it) },
                paymentCardForeign = list.filter { it.voucherType == VoucherType.PAYMENT && it.paymentChannel != "CASH" }.sumOf { vAmt(it) }
            )
        }
        val expFlows = allExpenses.groupBy { it.currencySymbol }.map { (sym, list) ->
            SimpleCurrencyOutflowStat(sym, list.sumOf { if (it.foreignAmount > 0.0) it.foreignAmount else it.amount })
        }
        val drwFlows = allDrawings.groupBy { it.currencySymbol }.map { (sym, list) ->
            SimpleCurrencyOutflowStat(sym, list.sumOf { if (it.foreignAmount > 0.0) it.foreignAmount else it.amount })
        }
        val vaults = buildCurrencyVaults(baseSym, currencies, invFlows, vchFlows, expFlows, drwFlows, L10n.currentLanguage)
        val recentEntries = journalDao.getAllJournalEntries(activityId).sortedByDescending { it.entryDate }.take(60)
        val allJLines = journalDao.getAllJournalLines(activityId)

        computeFinancialStatementsBundle(
            activityId = activityId,
            fromMillis = fromMillis,
            toMillis = toMillis,
            vaults = vaults,
            accounts = accounts,
            items = items,
            recentEntries = recentEntries,
            allJLines = allJLines
        )
    }

    private suspend fun computeFinancialStatementsBundle(
        activityId: Long,
        fromMillis: Long,
        toMillis: Long,
        vaults: List<CurrencyVaultRow>,
        accounts: List<AccountEntity>,
        items: List<ItemEntity>,
        recentEntries: List<JournalEntryEntity>,
        allJLines: List<JournalLineEntity>
    ): FinancialStatementsBundle {
        val allInvoices = invoiceDao.getAllInvoicesForActivity(activityId).filter { it.status == DocumentStatus.APPROVED }
        val allLines = invoiceDao.getAllInvoiceLinesForActivity(activityId)
        val allVouchers = invoiceDao.getAllVouchersForActivity(activityId).filter { it.status == DocumentStatus.APPROVED }
        val allExpenses = expMsgDao.getAllExpensesForActivity(activityId)
        val allDrawings = expMsgDao.getAllDrawingsForActivity(activityId)
        val allJournalEntries = journalDao.getAllJournalEntries(activityId)

        val lineByInvoice = allLines.groupBy { it.invoiceId }

        fun calcIncome(invs: List<InvoiceEntity>, vchs: List<VoucherEntity>, exps: List<ExpenseEntity>): IncomeStatementReport {
            val saleInvs = invs.filter { it.invoiceType == InvoiceType.SALE }
            val grossSales = MoneyMath.round2(saleInvs.filter { !it.isReturn }.sumOf { MoneyMath.subtract(it.totalAmount, it.vatAmount) })
            val salesReturns = MoneyMath.round2(saleInvs.filter { it.isReturn }.sumOf { MoneyMath.subtract(it.totalAmount, it.vatAmount) })
            val netSales = MoneyMath.subtract(grossSales, salesReturns)
            val cogs = MoneyMath.round2(
                saleInvs.sumOf { inv ->
                    val c = (lineByInvoice[inv.id].orEmpty()).filter { !it.isServiceSnapshot }
                        .sumOf { it.quantity * it.conversionFactor * it.costAtSale }
                    if (inv.isReturn) -c else c
                }
            )
            val grossProfit = MoneyMath.subtract(netSales, cogs)
            val opExp = MoneyMath.round2(exps.sumOf { it.amount })
            val spoil = MoneyMath.round2(invs.filter { it.invoiceType == InvoiceType.SPOILAGE }.sumOf { it.totalAmount })
            val fxNet = MoneyMath.round2(invs.sumOf { it.fxGainLossBase } + vchs.sumOf { it.fxGainLossBase })
            val netProfit = MoneyMath.round2(grossProfit - opExp - spoil + fxNet)
            return IncomeStatementReport(
                grossSales = grossSales,
                salesReturns = salesReturns,
                netSales = netSales,
                cogs = cogs,
                grossProfit = grossProfit,
                operatingExpenses = opExp,
                spoilageLoss = spoil,
                fxNetGainLoss = fxNet,
                netProfit = netProfit
            )
        }

        val periodInvs = allInvoices.filter { it.createdAt in fromMillis..toMillis }
        val periodVchs = allVouchers.filter { it.createdAt in fromMillis..toMillis }
        val periodExps = allExpenses.filter { it.incurredAt in fromMillis..toMillis }
        val periodDrawings = allDrawings.filter { it.drawnAt in fromMillis..toMillis }

        val periodIncome = calcIncome(periodInvs, periodVchs, periodExps)
        val allTimeIncome = calcIncome(allInvoices, allVouchers, allExpenses)

        // Live Balance Sheet
        val cashOnHand = MoneyMath.round2(vaults.sumOf { MoneyMath.convertForeignToBase(it.cashBalance, it.currentRateToBase) })
        val bankBalance = MoneyMath.round2(vaults.sumOf { MoneyMath.convertForeignToBase(it.cardBankBalance, it.currentRateToBase) })
        val receivables = MoneyMath.round2(accounts.filter { it.partyType == PartyType.CUSTOMER && it.balance > 0.005 }.sumOf { it.balance })
        val supplierAdvances = MoneyMath.round2(accounts.filter { it.partyType == PartyType.SUPPLIER && it.balance < -0.005 }.sumOf { -it.balance })
        val allBatchesByItem = itemBatchDao.getAllBatchesForActivity(activityId).groupBy { it.itemId }
        val inventoryAtCost = MoneyMath.round2(
            items.filter { !it.isService }.sumOf { computeItemStockValuationBase(it, allBatchesByItem[it.id].orEmpty()) }
        )
        val totalAssets = MoneyMath.round2(cashOnHand + bankBalance + receivables + supplierAdvances + inventoryAtCost)

        val payables = MoneyMath.round2(accounts.filter { it.partyType == PartyType.SUPPLIER && it.balance > 0.005 }.sumOf { it.balance })
        val customerAdvances = MoneyMath.round2(accounts.filter { it.partyType == PartyType.CUSTOMER && it.balance < -0.005 }.sumOf { -it.balance })
        val netVatPayable = MoneyMath.round2(
            allInvoices.sumOf { inv ->
                when {
                    inv.invoiceType == InvoiceType.SALE && !inv.isReturn -> inv.vatAmount
                    inv.invoiceType == InvoiceType.SALE && inv.isReturn -> -inv.vatAmount
                    inv.invoiceType == InvoiceType.PURCHASE && !inv.isReturn -> -inv.vatAmount
                    inv.invoiceType == InvoiceType.PURCHASE && inv.isReturn -> inv.vatAmount
                    else -> 0.0
                }
            }
        )
        val totalLiabilities = MoneyMath.round2(payables + customerAdvances + netVatPayable)

        val allTimeDrawings = MoneyMath.round2(allDrawings.sumOf { it.amount })
        val ownerCapital = MoneyMath.round2(totalAssets - totalLiabilities - allTimeIncome.netProfit + allTimeDrawings)
        val totalEquity = MoneyMath.round2(ownerCapital + allTimeIncome.netProfit - allTimeDrawings)

        val balanceSheet = BalanceSheetReport(
            cashOnHand = cashOnHand,
            bankBalance = bankBalance,
            accountsReceivable = receivables,
            supplierAdvances = supplierAdvances,
            inventoryAtCost = inventoryAtCost,
            totalAssets = totalAssets,
            accountsPayable = payables,
            customerAdvances = customerAdvances,
            netVatPayable = netVatPayable,
            totalLiabilities = totalLiabilities,
            ownerCapital = ownerCapital,
            cumulativeNetProfit = allTimeIncome.netProfit,
            ownerDrawings = allTimeDrawings,
            totalEquity = totalEquity
        )

        // Cash Flow Statement for selected period
        val opCashSales = MoneyMath.round2(
            periodInvs.filter { it.invoiceType == InvoiceType.SALE }.sumOf { if (it.isReturn) -it.paidAmount else it.paidAmount }
        )
        val opCashReceipts = MoneyMath.round2(periodVchs.filter { it.voucherType == VoucherType.RECEIPT }.sumOf { it.amount })
        val opCashPurchases = MoneyMath.round2(
            periodInvs.filter { it.invoiceType == InvoiceType.PURCHASE }.sumOf { if (it.isReturn) -it.paidAmount else it.paidAmount }
        )
        val opCashPayments = MoneyMath.round2(periodVchs.filter { it.voucherType == VoucherType.PAYMENT }.sumOf { it.amount })
        val opCashExpenses = MoneyMath.round2(periodExps.sumOf { it.amount })
        val netOperatingCash = MoneyMath.round2(opCashSales + opCashReceipts - opCashPurchases - opCashPayments - opCashExpenses)
        val finDrawings = MoneyMath.round2(periodDrawings.sumOf { it.amount })
        val netFinancingCash = MoneyMath.round2(-finDrawings)
        val netChangeInCash = MoneyMath.add(netOperatingCash, netFinancingCash)
        val closingCashAndBank = MoneyMath.add(cashOnHand, bankBalance)
        val openingCashAndBank = MoneyMath.subtract(closingCashAndBank, netChangeInCash)

        val cashFlow = CashFlowStatementReport(
            operatingCashInSales = opCashSales,
            operatingCashInReceipts = opCashReceipts,
            operatingCashOutPurchases = opCashPurchases,
            operatingCashOutPayments = opCashPayments,
            operatingCashOutExpenses = opCashExpenses,
            netOperatingCashFlow = netOperatingCash,
            netInvestingCashFlow = 0.0,
            financingOwnerDrawings = finDrawings,
            netFinancingCashFlow = netFinancingCash,
            netChangeInCash = netChangeInCash,
            openingCashAndBank = openingCashAndBank,
            closingCashAndBank = closingCashAndBank
        )

        // Statement of Changes in Owner's Equity
        val prePeriodIncome = calcIncome(
            allInvoices.filter { it.createdAt < fromMillis },
            allVouchers.filter { it.createdAt < fromMillis },
            allExpenses.filter { it.incurredAt < fromMillis }
        )
        val prePeriodDrawings = MoneyMath.round2(allDrawings.filter { it.drawnAt < fromMillis }.sumOf { it.amount })
        val openingEquity = MoneyMath.round2(ownerCapital + prePeriodIncome.netProfit - prePeriodDrawings)
        val periodDrawingsTotal = MoneyMath.round2(periodDrawings.sumOf { it.amount })
        val endingEquity = MoneyMath.round2(openingEquity + periodIncome.netProfit - periodDrawingsTotal)

        val equityChanges = EquityChangesReport(
            openingAndImpliedCapital = openingEquity,
            netProfitForPeriod = periodIncome.netProfit,
            ownerDrawingsForPeriod = periodDrawingsTotal,
            endingEquity = endingEquity
        )

        // Trial Balance (Period movements from Double-Entry Journal + Exact Balanced Closing Accounts)
        val periodEntryIds = allJournalEntries.filter { it.entryDate in fromMillis..toMillis }.map { it.id }.toSet()
        val periodLinesByCode = allJLines.filter { it.entryId in periodEntryIds }.groupBy { it.accountCode }

        val closingSignedMap = linkedMapOf(
            ChartOfAccounts.CASH to cashOnHand,
            ChartOfAccounts.BANK to bankBalance,
            ChartOfAccounts.AR_CUSTOMERS to receivables,
            ChartOfAccounts.SUPPLIER_ADVANCES to supplierAdvances,
            ChartOfAccounts.INVENTORY to inventoryAtCost,
            ChartOfAccounts.AP_SUPPLIERS to payables,
            ChartOfAccounts.CUSTOMER_ADVANCES to customerAdvances,
            ChartOfAccounts.VAT_PAYABLE to netVatPayable,
            ChartOfAccounts.OWNER_CAPITAL to ownerCapital,
            ChartOfAccounts.OWNER_DRAWINGS to allTimeDrawings,
            ChartOfAccounts.SALES_REVENUE to allTimeIncome.grossSales,
            ChartOfAccounts.SALES_RETURNS to allTimeIncome.salesReturns,
            ChartOfAccounts.COGS to allTimeIncome.cogs,
            ChartOfAccounts.OPERATING_EXPENSES to allTimeIncome.operatingExpenses,
            ChartOfAccounts.SPOILAGE_LOSS to allTimeIncome.spoilageLoss,
            ChartOfAccounts.FX_GAIN to if (allTimeIncome.fxNetGainLoss >= 0.0) allTimeIncome.fxNetGainLoss else 0.0,
            ChartOfAccounts.FX_LOSS to if (allTimeIncome.fxNetGainLoss < 0.0) abs(allTimeIncome.fxNetGainLoss) else 0.0
        )

        val orderedCodes = (closingSignedMap.keys + periodLinesByCode.keys).distinct().sorted()
        val tbLines = orderedCodes.mapNotNull { code ->
            val pLines = periodLinesByCode[code].orEmpty()
            val pDebit = MoneyMath.round2(pLines.sumOf { it.debit })
            val pCredit = MoneyMath.round2(pLines.sumOf { it.credit })
            val signedBal = closingSignedMap[code] ?: 0.0
            val (cDebit, cCredit) = if (ChartOfAccounts.isDebitNormal(code)) {
                if (signedBal >= 0.0) MoneyMath.round2(signedBal) to 0.0 else 0.0 to MoneyMath.round2(abs(signedBal))
            } else {
                if (signedBal >= 0.0) 0.0 to MoneyMath.round2(signedBal) else MoneyMath.round2(abs(signedBal)) to 0.0
            }
            if (MoneyMath.isZero(pDebit) && MoneyMath.isZero(pCredit) && MoneyMath.isZero(cDebit) && MoneyMath.isZero(cCredit)) {
                null
            } else {
                TrialBalanceLine(
                    accountCode = code,
                    accountNameAr = ChartOfAccounts.nameAr(code),
                    periodDebit = pDebit,
                    periodCredit = pCredit,
                    closingDebit = cDebit,
                    closingCredit = cCredit
                )
            }
        }
        val trialBalance = TrialBalanceReport(
            lines = tbLines,
            totalPeriodDebit = MoneyMath.round2(tbLines.sumOf { it.periodDebit }),
            totalPeriodCredit = MoneyMath.round2(tbLines.sumOf { it.periodCredit }),
            totalClosingDebit = MoneyMath.round2(tbLines.sumOf { it.closingDebit }),
            totalClosingCredit = MoneyMath.round2(tbLines.sumOf { it.closingCredit })
        )

        val linesByEntry = allJLines.groupBy { it.entryId }
        val jWithLines = recentEntries.map { e -> JournalEntryWithLines(e, linesByEntry[e.id].orEmpty()) }

        return FinancialStatementsBundle(
            trialBalance = trialBalance,
            incomeStatement = periodIncome,
            balanceSheet = balanceSheet,
            cashFlow = cashFlow,
            equityChanges = equityChanges,
            journalEntries = jWithLines,
            journalEntryCount = allJournalEntries.size
        )
    }

    suspend fun verifyDoubleEntryJournalIntegrity(activityId: Long): Pair<Boolean, Int> =
        withContext(Dispatchers.IO) {
            val entries = journalDao.getAllJournalEntries(activityId)
            val linesByEntry = journalDao.getAllJournalLines(activityId).groupBy { it.entryId }
            val allBalanced = entries.all { entry ->
                val lines = linesByEntry[entry.id].orEmpty()
                val d = MoneyMath.round2(lines.sumOf { it.debit })
                val c = MoneyMath.round2(lines.sumOf { it.credit })
                lines.size >= 2 &&
                    MoneyMath.isZero(MoneyMath.subtract(d, c)) &&
                    MoneyMath.isZero(MoneyMath.subtract(d, entry.totalDebit)) &&
                    entry.entryDate > 0L
            }
            allBalanced to entries.size
        }

    private fun computeItemStockValuationBase(
        item: ItemEntity,
        batchesForItem: List<ItemBatchEntity>
    ): Double {
        if (item.isService || item.stockQuantity <= 0.0001) return 0.0
        val active = batchesForItem.filter { it.remainingQtyBase > 0.0001 }
        if (active.isEmpty()) {
            return MoneyMath.multiply(item.stockQuantity.coerceAtLeast(0.0), item.purchasePrice.coerceAtLeast(0.0))
        }
        var batchQtySum = 0.0
        var batchValue = 0.0
        for (b in active) {
            batchQtySum += b.remainingQtyBase
            batchValue += b.remainingQtyBase * b.unitCostBase.coerceAtLeast(0.0)
        }
        val unbatched = (item.stockQuantity - batchQtySum).coerceAtLeast(0.0)
        return MoneyMath.round2(batchValue + unbatched * item.purchasePrice.coerceAtLeast(0.0))
    }

    fun observeInventoryValuation(
        activityId: Long,
        expiryAlertDays: Int = 90
    ): Flow<InventoryValuationSummary> = combine(
        itemDao.observeAllItemsForActivity(activityId),
        itemBatchDao.observeBatchesForActivity(activityId)
    ) { items, allBatches ->
        val threshold = MoneyMath.daysFromNowMillis(expiryAlertDays)
        val batchesByItem = allBatches.groupBy { it.itemId }
        val physical = items.filter { !it.isService }
        val totalUnits = MoneyMath.round2(physical.sumOf { it.stockQuantity.coerceAtLeast(0.0) })
        val totalCost = MoneyMath.round2(physical.sumOf { computeItemStockValuationBase(it, batchesByItem[it.id].orEmpty()) })
        val totalRetail = MoneyMath.round2(physical.sumOf { it.stockQuantity.coerceAtLeast(0.0) * it.sellingPrice })
        val lowCount = physical.count { it.stockQuantity <= it.minStockAlert }
        val expCount = items.count { it.expiryDate != null && it.expiryDate <= threshold }
        InventoryValuationSummary(
            totalItemsCount = items.size,
            serviceItemsCount = items.count { it.isService },
            totalUnitsInStock = totalUnits,
            totalCostValue = totalCost,
            totalRetailValue = totalRetail,
            expectedGrossMargin = MoneyMath.subtract(totalRetail, totalCost),
            lowStockCount = lowCount,
            expiringCount = expCount
        )
    }

    suspend fun getAllActivitiesSummary(): List<ActivitySummaryRow> = withContext(Dispatchers.IO) {
        val activities = settingsDao.getAllActivitiesOnce()
        activities.map { act ->
            val invoices = invoiceDao.getAllInvoicesForActivity(act.id).filter { it.status == DocumentStatus.APPROVED }
            val lines = invoiceDao.getAllInvoiceLinesForActivity(act.id)
            val approvedSaleMap = invoices.filter { it.invoiceType == InvoiceType.SALE }.associateBy { it.id }
            val approvedSpoilIds = invoices.filter { it.invoiceType == InvoiceType.SPOILAGE }.map { it.id }.toSet()
            val totalSales = MoneyMath.round2(
                invoices.filter { it.invoiceType == InvoiceType.SALE }
                    .sumOf { if (it.isReturn) -it.totalAmount else it.totalAmount }
            )
            val cogs = MoneyMath.round2(
                lines.mapNotNull { line ->
                    approvedSaleMap[line.invoiceId]?.let { inv ->
                        val c = line.quantity * line.conversionFactor * line.costAtSale
                        if (inv.isReturn) -c else c
                    }
                }.sum()
            )
            val spoil = MoneyMath.round2(lines.filter { it.invoiceId in approvedSpoilIds }.sumOf { it.lineTotal })
            val expenses = MoneyMath.round2(expMsgDao.getAllExpensesForActivity(act.id).sumOf { it.amount })
            val drawings = MoneyMath.round2(expMsgDao.getAllDrawingsForActivity(act.id).sumOf { it.amount })
            val vouchers = invoiceDao.getAllVouchersForActivity(act.id).filter { it.status == DocumentStatus.APPROVED }
            val fxGain = MoneyMath.round2(
                invoices.sumOf { it.fxGainLossBase } + vouchers.sumOf { it.fxGainLossBase }
            )
            val cashSales = invoices.filter { it.invoiceType == InvoiceType.SALE && it.paymentMethod != PaymentMethod.CARD_BANK }
                .sumOf { if (it.isReturn) -it.paidAmount else it.paidAmount }
            val cashPurchases = invoices.filter { it.invoiceType == InvoiceType.PURCHASE && it.paymentMethod != PaymentMethod.CARD_BANK }
                .sumOf { if (it.isReturn) -it.paidAmount else it.paidAmount }
            val receipts = vouchers.filter { it.voucherType == VoucherType.RECEIPT && it.paymentChannel == "CASH" }.sumOf { it.amount }
            val payments = vouchers.filter { it.voucherType == VoucherType.PAYMENT && it.paymentChannel == "CASH" }.sumOf { it.amount }
            val accounts = accountDao.getAllAccountsForActivity(act.id)
            val receivables = MoneyMath.round2(accounts.filter { it.partyType == PartyType.CUSTOMER && it.balance > 0 }.sumOf { it.balance })

            ActivitySummaryRow(
                activity = act,
                totalSales = totalSales,
                totalExpenses = expenses,
                netProfit = MoneyMath.round2(totalSales - cogs - expenses - spoil + fxGain),
                cashDrawer = MoneyMath.round2(cashSales + receipts - cashPurchases - payments - expenses - drawings),
                receivables = receivables
            )
        }
    }

    suspend fun seedSampleDataForActivity(activityId: Long, activityType: ActivityType) =
        withContext(Dispatchers.IO) {
            val now = System.currentTimeMillis()
            val items = when (activityType) {
                ActivityType.GROCERY -> listOf(
                    ItemEntity(activityId = activityId, name = "طماطم بلدي طازجة", barcode = "1001", unit = "كجم", purchasePrice = 3.5, sellingPrice = 5.5, wholesalePrice = 4.5, secondaryUnit = "صندوق (5 كجم)", unitConversionFactor = 5.0, isFavorite = true, stockQuantity = 45.5, minStockAlert = 10.0),
                    ItemEntity(activityId = activityId, name = "بطاطس ممتازة", barcode = "1002", unit = "كجم", purchasePrice = 2.8, sellingPrice = 4.5, wholesalePrice = 3.8, isFavorite = true, stockQuantity = 80.0, minStockAlert = 15.0),
                    ItemEntity(activityId = activityId, name = "تفاح أحمر مستورد", barcode = "1003", unit = "كجم", purchasePrice = 7.0, sellingPrice = 10.5, wholesalePrice = 9.0, stockQuantity = 8.0, minStockAlert = 10.0),
                    ItemEntity(activityId = activityId, name = "زيت زيتون بكر 1 لتر", barcode = "6281004", unit = "حبة", purchasePrice = 28.0, sellingPrice = 38.0, wholesalePrice = 34.0, secondaryUnit = "كرتون (6 حبات)", unitConversionFactor = 6.0, isFavorite = true, stockQuantity = 24.0, minStockAlert = 5.0, expiryDate = MoneyMath.daysFromNowMillis(14)),
                    ItemEntity(activityId = activityId, name = "أرز بسمتي 5 كجم", barcode = "6281005", unit = "كيس", purchasePrice = 34.0, sellingPrice = 44.0, wholesalePrice = 40.0, stockQuantity = 18.0, minStockAlert = 5.0, expiryDate = MoneyMath.daysFromNowMillis(55))
                )
                ActivityType.PHARMACY -> listOf(
                    ItemEntity(activityId = activityId, name = "بنادول إكسترا 24 قرص", barcode = "6285001", unit = "شريط", purchasePrice = 5.5, sellingPrice = 8.25, wholesalePrice = 7.5, secondaryUnit = "علبة (2 شريط)", unitConversionFactor = 2.0, scientificName = "Paracetamol + Caffeine", isFavorite = true, stockQuantity = 60.0, minStockAlert = 15.0, batchNumber = "B-402", expiryDate = MoneyMath.daysFromNowMillis(210)),
                    ItemEntity(activityId = activityId, name = "أوجمنتين 1 جم مضاد حيوي", barcode = "6285002", unit = "علبة", purchasePrice = 42.0, sellingPrice = 56.0, wholesalePrice = 50.0, scientificName = "Amoxicillin / Clavulanic Acid", isFavorite = true, stockQuantity = 14.0, minStockAlert = 10.0, batchNumber = "AUG-19", expiryDate = MoneyMath.daysFromNowMillis(22)),
                    ItemEntity(activityId = activityId, name = "فيتامين د3 5000 وحدة", barcode = "6285003", unit = "علبة", purchasePrice = 25.0, sellingPrice = 38.0, wholesalePrice = 33.0, scientificName = "Cholecalciferol 5000 IU", stockQuantity = 7.0, minStockAlert = 10.0, batchNumber = "VD-88", expiryDate = MoneyMath.daysFromNowMillis(50)),
                    ItemEntity(activityId = activityId, name = "شراب كحة عشبي طبيعي", barcode = "6285004", unit = "زجاجة", purchasePrice = 16.0, sellingPrice = 24.0, scientificName = "Ivy Leaf Extract", stockQuantity = 28.0, minStockAlert = 8.0, batchNumber = "SYR-07", expiryDate = MoneyMath.daysFromNowMillis(80))
                )
                ActivityType.BOOKSTORE -> listOf(
                    ItemEntity(activityId = activityId, name = "طباعة ملونة A4", barcode = "SRV-01", unit = "ورقة", purchasePrice = 0.25, sellingPrice = 1.5, isFavorite = true, stockQuantity = 0.0, minStockAlert = 0.0, isService = true),
                    ItemEntity(activityId = activityId, name = "تغليف حراري وتجليد", barcode = "SRV-02", unit = "خدمة", purchasePrice = 1.0, sellingPrice = 6.0, isFavorite = true, stockQuantity = 0.0, minStockAlert = 0.0, isService = true),
                    ItemEntity(activityId = activityId, name = "دفتر جامعي 100 ورقة", barcode = "6283001", unit = "قطعة", purchasePrice = 4.5, sellingPrice = 8.0, wholesalePrice = 6.5, secondaryUnit = "درزن (12 قطعة)", unitConversionFactor = 12.0, isFavorite = true, stockQuantity = 95.0, minStockAlert = 20.0),
                    ItemEntity(activityId = activityId, name = "طقم أقلام جاف فاخر", barcode = "6283002", unit = "علبة", purchasePrice = 12.0, sellingPrice = 20.0, wholesalePrice = 17.0, stockQuantity = 6.0, minStockAlert = 10.0)
                )
                ActivityType.SCHOOL -> listOf(
                    ItemEntity(activityId = activityId, name = "رسوم الفصل الدراسي الأول", barcode = "FEE-01", unit = "قسط", purchasePrice = 0.0, sellingPrice = 2500.0, isFavorite = true, stockQuantity = 0.0, minStockAlert = 0.0, isService = true),
                    ItemEntity(activityId = activityId, name = "رسوم النقل المدرسي (الباص)", barcode = "FEE-02", unit = "اشتراك شهري", purchasePrice = 0.0, sellingPrice = 350.0, isFavorite = true, stockQuantity = 0.0, minStockAlert = 0.0, isService = true),
                    ItemEntity(activityId = activityId, name = "حقيبة الكتب المنهجية", barcode = "BK-01", unit = "طقم", purchasePrice = 180.0, sellingPrice = 260.0, isFavorite = true, stockQuantity = 40.0, minStockAlert = 10.0),
                    ItemEntity(activityId = activityId, name = "الزي المدرسي الرسمي", barcode = "UNI-01", unit = "طقم", purchasePrice = 95.0, sellingPrice = 150.0, stockQuantity = 12.0, minStockAlert = 15.0)
                )
                ActivityType.GENERAL -> listOf(
                    ItemEntity(activityId = activityId, name = "منتج أساسي رقم 1", barcode = "8001", unit = "قطعة", purchasePrice = 45.0, sellingPrice = 65.0, wholesalePrice = 56.0, secondaryUnit = "كرتون (10 قطع)", unitConversionFactor = 10.0, isFavorite = true, stockQuantity = 32.0, minStockAlert = 8.0),
                    ItemEntity(activityId = activityId, name = "منتج مميز رقم 2", barcode = "8002", unit = "كرتون", purchasePrice = 120.0, sellingPrice = 165.0, wholesalePrice = 148.0, isFavorite = true, stockQuantity = 5.0, minStockAlert = 6.0),
                    ItemEntity(activityId = activityId, name = "خدمة تركيب وصيانة", barcode = "SRV-10", unit = "خدمة", purchasePrice = 0.0, sellingPrice = 80.0, isFavorite = true, stockQuantity = 0.0, minStockAlert = 0.0, isService = true)
                )
            }
            itemDao.upsertItems(items)
            val savedItems = itemDao.getAllItemsForActivity(activityId)
            val openingBatches = savedItems.filter { !it.isService && it.stockQuantity > 0.0001 }.map { it ->
                ItemBatchEntity(
                    activityId = activityId,
                    itemId = it.id,
                    batchNumber = it.batchNumber.ifBlank { "OPN-${it.id}" },
                    expiryDate = it.expiryDate,
                    unitCostBase = it.purchasePrice,
                    initialQtyBase = it.stockQuantity,
                    remainingQtyBase = it.stockQuantity,
                    receivedAt = now,
                    notes = "رصيد افتتاحي"
                )
            }
            if (openingBatches.isNotEmpty()) {
                itemBatchDao.insertBatches(openingBatches)
            }

            val accounts = when (activityType) {
                ActivityType.SCHOOL -> listOf(
                    AccountEntity(activityId = activityId, partyType = PartyType.CUSTOMER, name = "أحمد محمد العتيبي", phone = "966501112233", notes = "ولي الأمر: محمد العتيبي", groupTag = "الصف الخامس", subscriptionEndDate = MoneyMath.daysFromNowMillis(5), dueDate = now - 86_400_000L),
                    AccountEntity(activityId = activityId, partyType = PartyType.CUSTOMER, name = "سارة خالد الدوسري", phone = "966504445566", notes = "ولي الأمر: خالد الدوسري", groupTag = "الصف الخامس", subscriptionEndDate = MoneyMath.daysFromNowMillis(25), dueDate = now + 7 * 86_400_000L),
                    AccountEntity(activityId = activityId, partyType = PartyType.SUPPLIER, name = "مطبعة المعارف التعليمية", phone = "966507778899", notes = "مورد الكتب")
                )
                else -> listOf(
                    AccountEntity(activityId = activityId, partyType = PartyType.CUSTOMER, name = "عبدالله سليمان المنصور", phone = "966501234567", notes = "عميل دائم", creditLimit = 2000.0, tier = AccountTier.RETAIL, loyaltyPoints = 45, dueDate = now - 86_400_000L),
                    AccountEntity(activityId = activityId, partyType = PartyType.CUSTOMER, name = "مؤسسة الأفق التجارية", phone = "966559876543", notes = "حساب جملة", creditLimit = 5000.0, tier = AccountTier.WHOLESALE, groupTag = "جملة"),
                    AccountEntity(activityId = activityId, partyType = PartyType.SUPPLIER, name = "شركة الإمداد الوطنية", phone = "966541112233", notes = "مورد رئيسي")
                )
            }
            accountDao.upsertAccounts(accounts)
            val savedAccounts = accountDao.getAllAccountsForActivity(activityId)
            val firstCustomer = savedAccounts.firstOrNull { it.partyType == PartyType.CUSTOMER }
            val firstSupplier = savedAccounts.firstOrNull { it.partyType == PartyType.SUPPLIER }

            val secondCustomer = savedAccounts.filter { it.partyType == PartyType.CUSTOMER }.getOrNull(1)
            if (savedItems.isNotEmpty() && firstCustomer != null) {
                val item0 = savedItems[0]
                val totalFirst = MoneyMath.multiply(if (activityType == ActivityType.SCHOOL) 1.0 else 2.0, item0.sellingPrice)
                val paidFirst = if (activityType == ActivityType.SCHOOL) MoneyMath.round2(totalFirst * 0.2) else item0.sellingPrice
                txDao.postInvoiceAtomically(
                    activityId = activityId,
                    invoiceType = InvoiceType.SALE,
                    accountId = firstCustomer.id,
                    accountNameSnapshot = firstCustomer.name,
                    paymentMethod = PaymentMethod.PARTIAL,
                    discount = 0.0,
                    vatAmount = 0.0,
                    vatInclusive = true,
                    paidAmount = paidFirst,
                    cashReceived = paidFirst,
                    isQuotation = false,
                    isReturn = false,
                    parentInvoiceId = null,
                    notes = "فاتورة تجريبية أولى",
                    draftLines = listOf(
                        InvoiceLineEntity(
                            activityId = activityId,
                            invoiceId = 0L,
                            itemId = item0.id,
                            itemNameSnapshot = item0.name,
                            unitSnapshot = item0.unit,
                            conversionFactor = 1.0,
                            quantity = if (activityType == ActivityType.SCHOOL) 1.0 else 2.0,
                            unitPrice = item0.sellingPrice,
                            costAtSale = item0.purchasePrice,
                            lineTotal = totalFirst,
                            isServiceSnapshot = item0.isService
                        )
                    )
                )
            }
            if (activityType == ActivityType.SCHOOL && savedItems.isNotEmpty() && secondCustomer != null) {
                val item0 = savedItems[0]
                val paidSecond = MoneyMath.round2(item0.sellingPrice * 0.72)
                txDao.postInvoiceAtomically(
                    activityId = activityId,
                    invoiceType = InvoiceType.SALE,
                    accountId = secondCustomer.id,
                    accountNameSnapshot = secondCustomer.name,
                    paymentMethod = PaymentMethod.PARTIAL,
                    discount = 0.0,
                    vatAmount = 0.0,
                    vatInclusive = true,
                    paidAmount = paidSecond,
                    cashReceived = paidSecond,
                    isQuotation = false,
                    isReturn = false,
                    parentInvoiceId = null,
                    notes = "قسط طالب مسدد بنسبة 72%",
                    draftLines = listOf(
                        InvoiceLineEntity(
                            activityId = activityId,
                            invoiceId = 0L,
                            itemId = item0.id,
                            itemNameSnapshot = item0.name,
                            unitSnapshot = item0.unit,
                            conversionFactor = 1.0,
                            quantity = 1.0,
                            unitPrice = item0.sellingPrice,
                            costAtSale = item0.purchasePrice,
                            lineTotal = item0.sellingPrice,
                            isServiceSnapshot = item0.isService
                        )
                    )
                )
            }
            if (savedItems.size >= 2) {
                val item1 = savedItems[1]
                txDao.postInvoiceAtomically(
                    activityId = activityId,
                    invoiceType = InvoiceType.SALE,
                    accountId = null,
                    accountNameSnapshot = "عميل نقدي",
                    paymentMethod = PaymentMethod.CASH,
                    discount = 0.0,
                    vatAmount = 0.0,
                    vatInclusive = true,
                    paidAmount = MoneyMath.multiply(3.0, item1.sellingPrice),
                    cashReceived = MoneyMath.multiply(3.0, item1.sellingPrice),
                    isQuotation = false,
                    isReturn = false,
                    parentInvoiceId = null,
                    notes = "بيع نقدي سريع",
                    draftLines = listOf(
                        InvoiceLineEntity(
                            activityId = activityId,
                            invoiceId = 0L,
                            itemId = item1.id,
                            itemNameSnapshot = item1.name,
                            unitSnapshot = item1.unit,
                            conversionFactor = 1.0,
                            quantity = 3.0,
                            unitPrice = item1.sellingPrice,
                            costAtSale = item1.purchasePrice,
                            lineTotal = MoneyMath.multiply(3.0, item1.sellingPrice),
                            isServiceSnapshot = item1.isService
                        )
                    )
                )
            }
            if (firstSupplier != null && savedItems.isNotEmpty()) {
                val item0 = savedItems[0]
                txDao.postInvoiceAtomically(
                    activityId = activityId,
                    invoiceType = InvoiceType.PURCHASE,
                    accountId = firstSupplier.id,
                    accountNameSnapshot = firstSupplier.name,
                    paymentMethod = PaymentMethod.CREDIT,
                    discount = 0.0,
                    vatAmount = 0.0,
                    vatInclusive = true,
                    paidAmount = 0.0,
                    cashReceived = 0.0,
                    isQuotation = false,
                    isReturn = false,
                    parentInvoiceId = null,
                    notes = "توريد آجل تجريبي",
                    draftLines = listOf(
                        InvoiceLineEntity(
                            activityId = activityId,
                            invoiceId = 0L,
                            itemId = item0.id,
                            itemNameSnapshot = item0.name,
                            unitSnapshot = item0.unit,
                            conversionFactor = 1.0,
                            quantity = 5.0,
                            unitPrice = item0.purchasePrice,
                            costAtSale = item0.purchasePrice,
                            lineTotal = MoneyMath.multiply(5.0, item0.purchasePrice),
                            isServiceSnapshot = item0.isService
                        )
                    )
                )
            }

            expMsgDao.insertExpense(
                ExpenseEntity(
                    activityId = activityId,
                    category = "كهرباء ومياه",
                    description = "فاتورة كهرباء شهرية",
                    amount = 140.0,
                    incurredAt = now
                )
            )
            expMsgDao.upsertRecurringExpense(
                RecurringExpenseEntity(
                    activityId = activityId,
                    category = "إيجار",
                    description = "إيجار المحل الشهري",
                    amount = 1500.0
                )
            )
        }
}
