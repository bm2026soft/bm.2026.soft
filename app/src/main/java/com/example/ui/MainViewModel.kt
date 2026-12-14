package com.example.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import android.content.IntentSender
import android.net.Uri
import android.provider.OpenableColumns
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AccountEntity
import com.example.data.local.AccountTier
import com.example.data.local.ActivityProfileEntity
import com.example.data.local.AppSettingsEntity
import com.example.data.local.AuditLogEntity
import com.example.data.local.CostingMethod
import com.example.data.local.CurrencyEntity
import com.example.data.local.DocumentStatus
import com.example.data.local.ExpenseCategoryStat
import com.example.data.local.ExpenseEntity
import com.example.data.local.HeldCartEntity
import com.example.data.local.InvoiceEntity
import com.example.data.local.InvoiceLineEntity
import com.example.data.local.InvoiceType
import com.example.data.local.ItemBatchEntity
import com.example.data.local.ItemEntity
import com.example.data.local.MessageChannel
import com.example.data.local.MessageLogEntity
import com.example.data.local.MessageTemplateEntity
import com.example.data.local.OwnerDrawingEntity
import com.example.data.local.PartyType
import com.example.data.local.PaymentMethod
import com.example.data.local.RecurringExpenseEntity
import com.example.data.local.ShiftClosingEntity
import com.example.data.local.TajerDatabase
import com.example.data.local.TopSellingItemStat
import com.example.data.local.UserRole
import com.example.data.local.VoucherEntity
import com.example.data.local.VoucherType
import com.example.data.repository.ActivityDbCounts
import com.example.data.repository.ActivitySummaryRow
import com.example.data.repository.DashboardMetrics
import com.example.data.repository.DataClearScope
import com.example.data.repository.FinancialStatementsBundle
import com.example.data.repository.InventoryValuationSummary
import com.example.data.repository.ProfitLossSummary
import com.example.data.repository.SettingsResetScope
import com.example.data.repository.StatementEntry
import com.example.data.repository.TajerRepository
import com.example.domain.ActivityType
import com.example.domain.ActivityUiConfig
import com.example.domain.AppFontChoice
import com.example.domain.AppLanguage
import com.example.domain.AppPaletteTheme
import com.example.domain.CurrencyCatalog
import com.example.domain.CustomerBehaviorEvaluator
import com.example.domain.CustomerBehaviorStatus
import com.example.domain.CustomerBehaviorTier
import com.example.domain.HomeTileKey
import com.example.domain.L10n
import com.example.domain.MoneyMath
import com.example.domain.PdfColorTheme
import com.example.domain.TajerStrings
import com.example.domain.branding
import com.example.domain.labels
import com.example.ui.theme.ThemeMode
import com.example.util.DriveAuthException
import com.example.util.DriveAuthorizationResolutionRequiredException
import com.example.util.DriveBackupFile
import com.example.util.DriveBackupScheduler
import com.example.util.DriveBackupSecurity
import com.example.util.DriveConsentRequiredException
import com.example.util.DriveUnauthorizedException
import com.example.util.ExcelImportPreview
import com.example.util.ExcelSection
import com.example.util.GoogleDriveAuthManager
import com.example.util.GoogleDriveRestClient
import com.example.util.JsonBackupEngine
import com.example.util.LicenseManager
import com.example.util.LicenseStatusInfo
import com.example.util.MessagingHelper
import com.example.util.PdfExportEngine
import com.example.util.TajerBackupCrypto
import com.example.util.XlsxEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

enum class MainDestination(val route: String, val titleAr: String) {
    DASHBOARD("dashboard", "الرئيسية"),
    POS("pos", "نقطة البيع"),
    ACCOUNTS("accounts", "الحسابات"),
    INVENTORY("inventory", "المخزون"),
    REPORTS("reports", "التقارير"),
    EXPENSES("expenses", "المصروفات"),
    MESSAGING("messaging", "المراسلات"),
    BACKUP("backup", "النسخ الاحتياطي"),
    BACKUP_DRIVE("backup_drive", "نسخ Google Drive"),
    BACKUP_EMAIL("backup_email", "النسخ عبر البريد الإلكتروني"),
    BACKUP_LOCAL("backup_local", "النسخ الاحتياطي المحلي"),
    WELCOME("welcome", "شاشة الترحيب"),
    GUIDE("guide", "دليل الاستخدام"),
    DISCLAIMER("disclaimer", "إخلاء المسؤولية والشروط"),
    SETTINGS("settings", "الإعدادات"),
    ACTIVATION("activation", "التفعيل والاشتراك"),
    ABOUT("about", "حول تاجر برو");

    fun localizedTitle(s: TajerStrings): String = when (this) {
        DASHBOARD -> s.navDashboard
        POS -> s.navPos
        ACCOUNTS -> s.navAccounts
        INVENTORY -> s.navInventory
        REPORTS -> s.navReports
        EXPENSES -> s.navExpenses
        MESSAGING -> s.navMessaging
        BACKUP -> s.navBackup
        BACKUP_DRIVE -> "Google Drive"
        BACKUP_EMAIL -> "البريد الإلكتروني"
        BACKUP_LOCAL -> "النسخ المحلية"
        WELCOME -> "شاشة الترحيب"
        GUIDE -> "دليل الاستخدام"
        DISCLAIMER -> "إخلاء المسؤولية والشروط"
        SETTINGS -> s.navSettings
        ACTIVATION -> "التفعيل والاشتراك"
        ABOUT -> s.navAbout
    }
}

enum class ReportPeriod(val labelAr: String) {
    TODAY("اليوم"),
    WEEK("هذا الأسبوع"),
    MONTH("هذا الشهر"),
    YEAR("هذه السنة"),
    SPECIFIC_DATE("تاريخ معين"),
    CUSTOM_RANGE("من - إلى"),
    ALL("الكل");

    fun localizedLabel(s: TajerStrings): String = when (this) {
        TODAY -> s.periodToday
        WEEK -> s.periodWeek
        MONTH -> s.periodMonth
        YEAR -> s.periodYear
        SPECIFIC_DATE -> s.periodSpecificDate
        CUSTOM_RANGE -> s.periodCustomRange
        ALL -> s.periodAll
    }
}

data class CartLine(
    val item: ItemEntity,
    val quantity: Double,
    val unitPrice: Double,
    val unit: String,
    val discount: Double = 0.0,
    val useSecondaryUnit: Boolean = false
) {
    val conversionFactor: Double
        get() = if (useSecondaryUnit && item.unitConversionFactor > 1.0) item.unitConversionFactor else 1.0

    val lineTotal: Double
        get() = MoneyMath.round2((quantity * unitPrice - discount).coerceAtLeast(0.0))
}

data class PosDraftState(
    val editingInvoiceId: Long? = null,
    val editingInvoiceNumber: String = "",
    val invoiceType: String = InvoiceType.SALE,
    val selectedAccount: AccountEntity? = null,
    val paymentMethod: String = PaymentMethod.CASH,
    val discount: Double = 0.0,
    val paidAmountInput: String = "",
    val cashReceivedInput: String = "",
    val notes: String = "",
    val isQuotation: Boolean = false,
    val vatEnabled: Boolean = false,
    val vatRatePercent: Double = 15.0,
    val vatInclusive: Boolean = true,
    val cart: List<CartLine> = emptyList(),
    val paymentCurrency: String = "",
    val exchangeRateToBase: Double = 1.0
) {
    val subtotal: Double get() = MoneyMath.round2(cart.sumOf { it.lineTotal })
    val netAfterDiscount: Double get() = MoneyMath.round2((subtotal - discount).coerceAtLeast(0.0))
    val vatAmount: Double
        get() = if (invoiceType == InvoiceType.SPOILAGE) 0.0
        else MoneyMath.computeVat(netAfterDiscount, vatRatePercent, vatInclusive, vatEnabled)
    val total: Double
        get() = if (invoiceType == InvoiceType.SPOILAGE) netAfterDiscount
        else MoneyMath.computeTotalWithVat(netAfterDiscount, vatAmount, vatInclusive)
    val totalInSelectedCurrency: Double
        get() = MoneyMath.convertBaseToForeign(total, exchangeRateToBase)
}

data class PosGuardAlert(
    val title: String,
    val message: String,
    val requiresPin: Boolean,
    val allowBypass: Boolean = true,
    val isOutOfStockBlock: Boolean = false
)

data class ReturnInvoiceDialogState(
    val parentInvoice: InvoiceEntity,
    val originalLines: List<InvoiceLineEntity>
)

data class BulkQueueState(
    val recipients: List<AccountEntity>,
    val currentIndex: Int = 0,
    val templateBody: String,
    val templateMode: String,
    val includeOrgSignature: Boolean = true
) {
    val currentAccount: AccountEntity? get() = recipients.getOrNull(currentIndex)
    val totalCount: Int get() = recipients.size
    val isFinished: Boolean get() = currentIndex >= recipients.size
}

data class StatementDialogState(
    val account: AccountEntity,
    val fromMillis: Long,
    val toMillis: Long,
    val entries: List<StatementEntry>,
    val openingBalance: Double = 0.0
)

data class InvoiceReceiptDialogState(
    val invoice: InvoiceEntity,
    val lines: List<InvoiceLineEntity>
)

data class BackupProgressState(
    val isRunning: Boolean = false,
    val isExport: Boolean = true,
    val processedCount: Int = 0,
    val label: String = ""
)

data class PdfPreviewState(
    val title: String,
    val suggestedFileName: String,
    val file: File
)

data class DriveUiState(
    val backups: List<DriveBackupFile> = emptyList(),
    val isLinking: Boolean = false,
    val isRefreshing: Boolean = false,
    val isUploading: Boolean = false,
    val isRestoring: Boolean = false,
    val deletingFileId: String? = null,
    val showBackupsDialog: Boolean = false,
    val pendingConsentIntent: Intent? = null,
    val pendingResolutionSender: IntentSender? = null,
    val lastAuthError: String? = null,
    val lastAuthErrorCode: String = "",
    val pendingEncryptedRestoreFile: DriveBackupFile? = null,
    val decryptError: String? = null
)

data class LocalEncryptedRestoreState(
    val uri: Uri? = null,
    val fileName: String = "",
    val errorMessage: String? = null,
    val isRestoring: Boolean = false
)

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val db = TajerDatabase.getInstance(application)
    private val repo = TajerRepository(db)

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastEvents = _toastEvents.asSharedFlow()

    val settings: StateFlow<AppSettingsEntity?> = repo.observeSettings()
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val allActivities: StateFlow<List<ActivityProfileEntity>> = repo.observeAllActivities()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val activeActivity: StateFlow<ActivityProfileEntity?> = combine(settings, allActivities) { s, list ->
        if (list.isEmpty()) null
        else list.firstOrNull { it.id == s?.activeActivityId } ?: list.first()
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val activeUiConfig: StateFlow<ActivityUiConfig> = activeActivity
        .map { act ->
            if (act == null) ActivityUiConfig()
            else ActivityUiConfig.fromJson(act.uiConfigJson, ActivityType.fromCode(act.activityType))
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, ActivityUiConfig())

    val themeMode: StateFlow<ThemeMode> = settings.combine(MutableStateFlow(Unit)) { s, _ ->
        runCatching { ThemeMode.valueOf(s?.themeMode ?: "SYSTEM") }.getOrDefault(ThemeMode.SYSTEM)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, ThemeMode.SYSTEM)

    val appLanguage: StateFlow<AppLanguage> = settings
        .map { AppLanguage.fromCode(it?.appLanguage) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppLanguage.AR)

    val showDecimals: StateFlow<Boolean> = settings
        .map { it?.showDecimals ?: false }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val isAdmin: StateFlow<Boolean> = settings.combine(MutableStateFlow(Unit)) { s, _ ->
        val rbacOn = s?.rbacEnabled ?: false
        !rbacOn || (s?.activeRole ?: UserRole.ADMIN) == UserRole.ADMIN
    }.stateIn(viewModelScope, SharingStarted.Eagerly, true)

    private val _isSessionLocked = MutableStateFlow(false)
    val isSessionLocked = _isSessionLocked.asStateFlow()
    private var initialLockEvaluated = false

    private val _showWelcomeOverlay = MutableStateFlow(true)
    val showWelcomeOverlay = _showWelcomeOverlay.asStateFlow()

    val isReadOnly: StateFlow<Boolean> = LicenseManager.isReadOnly
    val licenseStatus: StateFlow<LicenseStatusInfo> = LicenseManager.statusInfo

    private val _showSubscriptionExpiredDialog = MutableStateFlow(false)
    val showSubscriptionExpiredDialog = _showSubscriptionExpiredDialog.asStateFlow()

    fun openSubscriptionExpiredDialog() {
        _showSubscriptionExpiredDialog.value = true
    }

    fun dismissSubscriptionExpiredDialog() {
        _showSubscriptionExpiredDialog.value = false
    }

    fun verifyLicenseCode(code: String): Result<LicenseStatusInfo> =
        LicenseManager.verifyCode(getApplication(), code)

    fun refreshLicenseStatus() {
        LicenseManager.ensureTrialInitialized(getApplication())
    }

    fun dismissWelcomeOverlay() {
        _showWelcomeOverlay.value = false
    }

    val isLoadingInitial = MutableStateFlow(true)

    private val _posDraft = MutableStateFlow(PosDraftState())
    val posDraft = _posDraft.asStateFlow()

    private val activeActivityIdFlow = activeActivity.combine(MutableStateFlow(Unit)) { a, _ -> a?.id ?: 0L }

    val activeCurrencies: StateFlow<List<CurrencyEntity>> = activeActivityIdFlow.flatMapLatest { actId ->
        if (actId == 0L) flowOf(emptyList()) else repo.observeCurrencies(actId)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    init {
        LicenseManager.ensureTrialInitialized(application)
        viewModelScope.launch {
            allActivities.collect {
                isLoadingInitial.value = false
            }
        }
        viewModelScope.launch {
            activeActivity.collect { act ->
                if (act != null) {
                    repo.ensureCurrenciesForActivity(act)
                }
            }
        }
        viewModelScope.launch {
            settings.collect { s ->
                if (s != null) {
                    val lang = AppLanguage.fromCode(s.appLanguage)
                    L10n.currentLanguage = lang
                    MoneyMath.showDecimalsDefault = s.showDecimals
                    if (!initialLockEvaluated) {
                        initialLockEvaluated = true
                        if (s.rbacEnabled) {
                            _isSessionLocked.value = true
                        }
                    }
                    _posDraft.update {
                        it.copy(
                            vatEnabled = s.vatEnabled,
                            vatRatePercent = s.vatRatePercent,
                            vatInclusive = s.vatInclusive
                        )
                    }
                }
            }
        }
    }

    private val expiryAlertDaysFlow = settings
        .map { (it?.expiryAlertDays ?: 90).coerceIn(7, 365) }
        .distinctUntilChanged()

    private val thresholdPercentFlow = settings
        .map { (it?.schoolPaymentThresholdPercent ?: 50.0).coerceIn(0.0, 100.0) }
        .distinctUntilChanged()

    // Inventory Search & Pagination
    private val _itemSearch = MutableStateFlow("")
    val itemSearch = _itemSearch.asStateFlow()
    private val _itemFilter = MutableStateFlow("ALL")
    val itemFilter = _itemFilter.asStateFlow()
    private val _itemLimit = MutableStateFlow(40)

    val pagedItems: StateFlow<List<ItemEntity>> = combine(
        activeActivityIdFlow,
        _itemSearch.debounce(180),
        _itemFilter,
        _itemLimit,
        expiryAlertDaysFlow
    ) { actId, q, filter, limit, alertDays ->
        listOf(actId, q, filter, limit, alertDays)
    }.flatMapLatest { params ->
        val actId = params[0] as Long
        if (actId == 0L) flowOf(emptyList())
        else repo.observePagedItems(
            activityId = actId,
            query = params[1] as String,
            filterMode = params[2] as String,
            limit = params[3] as Int,
            expiryAlertDays = params[4] as Int
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteItems: StateFlow<List<ItemEntity>> = activeActivityIdFlow.flatMapLatest { actId ->
        if (actId == 0L) flowOf(emptyList()) else repo.observeFavoriteItems(actId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val lowStockItems: StateFlow<List<ItemEntity>> = activeActivityIdFlow.flatMapLatest { actId ->
        if (actId == 0L) flowOf(emptyList()) else repo.observeLowStockItems(actId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val expiringItems: StateFlow<List<ItemEntity>> = combine(activeActivityIdFlow, expiryAlertDaysFlow) { actId, alertDays ->
        actId to alertDays
    }.flatMapLatest { (actId, alertDays) ->
        if (actId == 0L) flowOf(emptyList()) else repo.observeExpiringItems(actId, alertDays)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allItemBatches: StateFlow<List<ItemBatchEntity>> = activeActivityIdFlow.flatMapLatest { actId ->
        if (actId == 0L) flowOf(emptyList()) else repo.observeBatchesForActivity(actId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Accounts Search, Payment Progress & Pagination
    private val _accountPartyTab = MutableStateFlow(PartyType.CUSTOMER)
    val accountPartyTab = _accountPartyTab.asStateFlow()
    private val _accountSearch = MutableStateFlow("")
    val accountSearch = _accountSearch.asStateFlow()
    private val _accountBalanceFilter = MutableStateFlow("ALL")
    val accountBalanceFilter = _accountBalanceFilter.asStateFlow()
    private val _accountLimit = MutableStateFlow(40)

    val allAccountsForPicker: StateFlow<List<AccountEntity>> = activeActivityIdFlow.flatMapLatest { actId ->
        if (actId == 0L) flowOf(emptyList()) else repo.observeAllAccounts(actId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val accountProgressMap: StateFlow<Map<Long, MoneyMath.AccountPaymentProgress>> = combine(
        activeActivityIdFlow,
        thresholdPercentFlow
    ) { actId, threshold -> actId to threshold }
        .flatMapLatest { (actId, threshold) ->
            if (actId == 0L) flowOf(emptyMap())
            else repo.observeAccountPaymentProgressMap(actId, threshold)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val belowThresholdCustomers: StateFlow<List<AccountEntity>> = combine(
        allAccountsForPicker,
        accountProgressMap
    ) { accounts, progress ->
        accounts.filter { acc ->
            acc.partyType == PartyType.CUSTOMER && (progress[acc.id]?.isBelowThreshold == true)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allInvoicesForBehavior: StateFlow<List<InvoiceEntity>> = activeActivityIdFlow.flatMapLatest { actId ->
        if (actId == 0L) flowOf(emptyList()) else repo.observeAllInvoices(actId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allVouchersForBehavior: StateFlow<List<VoucherEntity>> = activeActivityIdFlow.flatMapLatest { actId ->
        if (actId == 0L) flowOf(emptyList()) else repo.observeAllVouchers(actId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customerBehaviorMap: StateFlow<Map<Long, CustomerBehaviorStatus>> = combine(
        allAccountsForPicker,
        allInvoicesForBehavior,
        allVouchersForBehavior,
        settings
    ) { accounts, invoices, vouchers, st ->
        CustomerBehaviorEvaluator.evaluateAll(
            accounts = accounts,
            invoices = invoices,
            vouchers = vouchers,
            settings = st ?: AppSettingsEntity()
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val dueSoonCustomers: StateFlow<List<Pair<AccountEntity, CustomerBehaviorStatus>>> = combine(
        allAccountsForPicker,
        customerBehaviorMap
    ) { accounts, behaviorMap ->
        accounts.mapNotNull { acc ->
            val st = behaviorMap[acc.id] ?: return@mapNotNull null
            if (acc.partyType == PartyType.CUSTOMER && acc.balance > 0.005 && (st.isDueSoon || st.isOverdue)) {
                acc to st
            } else null
        }.sortedBy { it.second.daysUntilDue ?: Int.MAX_VALUE }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pagedAccounts: StateFlow<List<AccountEntity>> = combine(
        activeActivityIdFlow,
        _accountPartyTab,
        _accountSearch.debounce(180),
        _accountBalanceFilter,
        _accountLimit
    ) { actId, party, q, filter, limit ->
        listOf(actId, party, q, filter, limit)
    }.flatMapLatest { p ->
        val actId = p[0] as Long
        val party = p[1] as String
        val query = (p[2] as String).trim()
        val filter = p[3] as String
        val limit = p[4] as Int
        when {
            actId == 0L -> flowOf(emptyList())
            filter == "BELOW_THRESHOLD" -> combine(allAccountsForPicker, accountProgressMap) { all, prog ->
                all.filter { acc ->
                    acc.partyType == party &&
                        (prog[acc.id]?.isBelowThreshold == true) &&
                        (query.isEmpty() || acc.name.contains(query, ignoreCase = true) || acc.phone.contains(query))
                }.take(limit)
            }
            filter == "DUE_SOON" || filter.startsWith("TIER_") -> combine(allAccountsForPicker, customerBehaviorMap) { all, bMap ->
                all.filter { acc ->
                    val status = bMap[acc.id]
                    val matchFilter = when (filter) {
                        "DUE_SOON" -> status != null && acc.balance > 0.005 && (status.isDueSoon || status.isOverdue)
                        else -> {
                            val targetTier = CustomerBehaviorTier.fromCodeOrNull(filter.removePrefix("TIER_"))
                            targetTier != null && status?.tier == targetTier
                        }
                    }
                    acc.partyType == party &&
                        matchFilter &&
                        (query.isEmpty() || acc.name.contains(query, ignoreCase = true) || acc.phone.contains(query))
                }.take(limit)
            }
            else -> repo.observePagedAccounts(actId, party, query, filter, limit)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val expiringSubscriptions: StateFlow<List<AccountEntity>> = activeActivityIdFlow.flatMapLatest { actId ->
        if (actId == 0L) flowOf(emptyList()) else repo.observeExpiringSubscriptions(actId, 14)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Shared Sub-Screen Date Filter & Voucher Search
    private val _sectionDatePeriod = MutableStateFlow(ReportPeriod.ALL)
    val sectionDatePeriod = _sectionDatePeriod.asStateFlow()
    private val _sectionCustomDateMillis = MutableStateFlow(MoneyMath.startOfTodayMillis())
    val sectionCustomDateMillis = _sectionCustomDateMillis.asStateFlow()
    private val _sectionCustomFromMillis = MutableStateFlow(MoneyMath.startOfMonthMillis())
    val sectionCustomFromMillis = _sectionCustomFromMillis.asStateFlow()
    private val _sectionCustomToMillis = MutableStateFlow(MoneyMath.startOfTodayMillis())
    val sectionCustomToMillis = _sectionCustomToMillis.asStateFlow()

    // Invoices, Vouchers, Held Carts
    private val _invoiceSearch = MutableStateFlow("")
    val invoiceSearch = _invoiceSearch.asStateFlow()
    private val _invoiceFilter = MutableStateFlow("ALL")
    val invoiceFilter = _invoiceFilter.asStateFlow()
    private val _invoiceLimit = MutableStateFlow(30)

    val pagedInvoices: StateFlow<List<InvoiceEntity>> = combine<Any?, List<Any?>>(
        activeActivityIdFlow,
        _invoiceFilter,
        _invoiceSearch.debounce(180),
        _invoiceLimit,
        _sectionDatePeriod,
        _sectionCustomDateMillis,
        _sectionCustomFromMillis,
        _sectionCustomToMillis
    ) { arr ->
        listOf(arr[0], arr[1], arr[2], arr[3], arr[4], arr[5], arr[6], arr[7])
    }.flatMapLatest { p ->
        val actId = p[0] as Long
        if (actId == 0L) flowOf(emptyList())
        else {
            val (fromMs, toMs) = dateRangeFor(
                p[4] as ReportPeriod,
                p[5] as Long,
                p[6] as Long,
                p[7] as Long
            )
            repo.observePagedInvoices(actId, p[1] as String, p[2] as String, p[3] as Int, fromMs, toMs)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val heldCarts: StateFlow<List<HeldCartEntity>> = activeActivityIdFlow.flatMapLatest { actId ->
        if (actId == 0L) flowOf(emptyList()) else repo.observeHeldCarts(actId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _voucherSearch = MutableStateFlow("")
    val voucherSearch = _voucherSearch.asStateFlow()
    private val _voucherLimit = MutableStateFlow(30)
    val pagedVouchers: StateFlow<List<VoucherEntity>> = combine<Any?, List<Any?>>(
        activeActivityIdFlow,
        _voucherLimit,
        _voucherSearch.debounce(180),
        _sectionDatePeriod,
        _sectionCustomDateMillis,
        _sectionCustomFromMillis,
        _sectionCustomToMillis
    ) { arr ->
        listOf(arr[0], arr[1], arr[2], arr[3], arr[4], arr[5], arr[6])
    }.flatMapLatest { p ->
        val actId = p[0] as Long
        if (actId == 0L) flowOf(emptyList())
        else {
            val (fromMs, toMs) = dateRangeFor(
                p[3] as ReportPeriod,
                p[4] as Long,
                p[5] as Long,
                p[6] as Long
            )
            repo.observePagedVouchers(actId, p[1] as Int, p[2] as String, fromMs, toMs)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Expenses, Recurring, Drawings, Shifts
    private val _expenseSearch = MutableStateFlow("")
    val expenseSearch = _expenseSearch.asStateFlow()
    private val _expenseCategory = MutableStateFlow("ALL")
    val expenseCategory = _expenseCategory.asStateFlow()
    private val _expenseLimit = MutableStateFlow(40)

    val pagedExpenses: StateFlow<List<ExpenseEntity>> = combine<Any?, List<Any?>>(
        activeActivityIdFlow,
        _expenseCategory,
        _expenseSearch.debounce(180),
        _expenseLimit,
        _sectionDatePeriod,
        _sectionCustomDateMillis,
        _sectionCustomFromMillis,
        _sectionCustomToMillis
    ) { arr ->
        listOf(arr[0], arr[1], arr[2], arr[3], arr[4], arr[5], arr[6], arr[7])
    }.flatMapLatest { p ->
        val actId = p[0] as Long
        if (actId == 0L) flowOf(emptyList())
        else {
            val (fromMs, toMs) = dateRangeFor(
                p[4] as ReportPeriod,
                p[5] as Long,
                p[6] as Long,
                p[7] as Long
            )
            repo.observePagedExpenses(actId, p[1] as String, p[2] as String, p[3] as Int, fromMs, toMs)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recurringExpenses: StateFlow<List<RecurringExpenseEntity>> = activeActivityIdFlow.flatMapLatest { actId ->
        if (actId == 0L) flowOf(emptyList()) else repo.observeRecurringExpenses(actId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val ownerDrawings: StateFlow<List<OwnerDrawingEntity>> = activeActivityIdFlow.flatMapLatest { actId ->
        if (actId == 0L) flowOf(emptyList()) else repo.observeOwnerDrawings(actId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val shiftClosings: StateFlow<List<ShiftClosingEntity>> = activeActivityIdFlow.flatMapLatest { actId ->
        if (actId == 0L) flowOf(emptyList()) else repo.observeShiftClosings(actId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Dashboard & Reports
    val dashboardMetrics: StateFlow<DashboardMetrics> = combine(activeActivityIdFlow, expiryAlertDaysFlow) { actId, alertDays ->
        actId to alertDays
    }.flatMapLatest { (actId, alertDays) ->
        if (actId == 0L) flowOf(DashboardMetrics()) else repo.observeDashboardMetrics(actId, alertDays)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardMetrics())

    private val _reportPeriod = MutableStateFlow(ReportPeriod.MONTH)
    val reportPeriod = _reportPeriod.asStateFlow()
    private val _reportCustomDateMillis = MutableStateFlow(MoneyMath.startOfTodayMillis())
    val reportCustomDateMillis = _reportCustomDateMillis.asStateFlow()
    private val _reportCustomFromMillis = MutableStateFlow(MoneyMath.startOfMonthMillis())
    val reportCustomFromMillis = _reportCustomFromMillis.asStateFlow()
    private val _reportCustomToMillis = MutableStateFlow(MoneyMath.startOfTodayMillis())
    val reportCustomToMillis = _reportCustomToMillis.asStateFlow()

    val profitLossSummary: StateFlow<ProfitLossSummary> = combine<Any?, List<Any?>>(
        activeActivityIdFlow,
        _reportPeriod,
        _reportCustomDateMillis,
        _reportCustomFromMillis,
        _reportCustomToMillis
    ) { arr -> listOf(arr[0], arr[1], arr[2], arr[3], arr[4]) }
        .flatMapLatest { p ->
            val actId = p[0] as Long
            if (actId == 0L) flowOf(ProfitLossSummary())
            else {
                val (from, to) = dateRangeFor(p[1] as ReportPeriod, p[2] as Long, p[3] as Long, p[4] as Long)
                repo.observeProfitLoss(actId, from, to)
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ProfitLossSummary())

    val expensesByCategory: StateFlow<List<ExpenseCategoryStat>> = combine<Any?, List<Any?>>(
        activeActivityIdFlow,
        _reportPeriod,
        _reportCustomDateMillis,
        _reportCustomFromMillis,
        _reportCustomToMillis
    ) { arr -> listOf(arr[0], arr[1], arr[2], arr[3], arr[4]) }
        .flatMapLatest { p ->
            val actId = p[0] as Long
            if (actId == 0L) flowOf(emptyList())
            else {
                val (from, to) = dateRangeFor(p[1] as ReportPeriod, p[2] as Long, p[3] as Long, p[4] as Long)
                repo.observeExpensesByCategory(actId, from, to)
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val inventoryValuation: StateFlow<InventoryValuationSummary> = combine(activeActivityIdFlow, expiryAlertDaysFlow) { actId, alertDays ->
        actId to alertDays
    }.flatMapLatest { (actId, alertDays) ->
        if (actId == 0L) flowOf(InventoryValuationSummary())
        else repo.observeInventoryValuation(actId, alertDays)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), InventoryValuationSummary())

    val financialStatements: StateFlow<FinancialStatementsBundle> = combine<Any?, List<Any?>>(
        activeActivityIdFlow,
        _reportPeriod,
        _reportCustomDateMillis,
        _reportCustomFromMillis,
        _reportCustomToMillis
    ) { arr -> listOf(arr[0], arr[1], arr[2], arr[3], arr[4]) }
        .flatMapLatest { p ->
            val actId = p[0] as Long
            if (actId == 0L) flowOf(FinancialStatementsBundle())
            else {
                val (from, to) = dateRangeFor(p[1] as ReportPeriod, p[2] as Long, p[3] as Long, p[4] as Long)
                repo.observeFinancialStatements(actId, from, to)
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), FinancialStatementsBundle())

    private fun dateRangeFor(
        period: ReportPeriod,
        customDateMillis: Long,
        customFromMillis: Long = MoneyMath.startOfMonthMillis(),
        customToMillis: Long = MoneyMath.startOfTodayMillis()
    ): Pair<Long, Long> {
        val futureEnd = System.currentTimeMillis() + 86_400_000L
        return when (period) {
            ReportPeriod.TODAY -> MoneyMath.startOfTodayMillis() to futureEnd
            ReportPeriod.WEEK -> MoneyMath.startOfWeekMillis() to futureEnd
            ReportPeriod.MONTH -> MoneyMath.startOfMonthMillis() to futureEnd
            ReportPeriod.YEAR -> MoneyMath.startOfYearMillis() to futureEnd
            ReportPeriod.SPECIFIC_DATE -> MoneyMath.startOfDayMillis(customDateMillis) to MoneyMath.endOfDayMillis(customDateMillis)
            ReportPeriod.CUSTOM_RANGE -> {
                val start = minOf(customFromMillis, customToMillis)
                val end = maxOf(customFromMillis, customToMillis)
                MoneyMath.startOfDayMillis(start) to MoneyMath.endOfDayMillis(end)
            }
            ReportPeriod.ALL -> 0L to futureEnd
        }
    }

    val lastMonthSummary: StateFlow<ProfitLossSummary> = activeActivityIdFlow.flatMapLatest { actId ->
        if (actId == 0L) flowOf(ProfitLossSummary())
        else repo.observeProfitLoss(actId, MoneyMath.startOfLastMonthMillis(), MoneyMath.endOfLastMonthMillis())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ProfitLossSummary())

    val topSellingItems: StateFlow<List<TopSellingItemStat>> = activeActivityIdFlow.flatMapLatest { actId ->
        if (actId == 0L) flowOf(emptyList()) else repo.observeTopSellingItems(actId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val auditLogs: StateFlow<List<AuditLogEntity>> = activeActivityIdFlow.flatMapLatest { actId ->
        if (actId == 0L) flowOf(emptyList()) else repo.observeAuditLogs(actId, 80)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val templates: StateFlow<List<MessageTemplateEntity>> = activeActivityIdFlow.flatMapLatest { actId ->
        if (actId == 0L) flowOf(emptyList()) else repo.observeTemplates(actId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val messageLogs: StateFlow<List<MessageLogEntity>> = activeActivityIdFlow.flatMapLatest { actId ->
        if (actId == 0L) flowOf(emptyList()) else repo.observeMessageLogs(actId, 100)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Dialog States
    private val _receiptDialog = MutableStateFlow<InvoiceReceiptDialogState?>(null)
    val receiptDialog = _receiptDialog.asStateFlow()

    private val _returnDialog = MutableStateFlow<ReturnInvoiceDialogState?>(null)
    val returnDialog = _returnDialog.asStateFlow()

    private val _posGuardAlert = MutableStateFlow<PosGuardAlert?>(null)
    val posGuardAlert = _posGuardAlert.asStateFlow()

    private val _statementDialog = MutableStateFlow<StatementDialogState?>(null)
    val statementDialog = _statementDialog.asStateFlow()

    private val _excelPreview = MutableStateFlow<ExcelImportPreview?>(null)
    val excelPreview = _excelPreview.asStateFlow()

    private val _bulkQueue = MutableStateFlow<BulkQueueState?>(null)
    val bulkQueue = _bulkQueue.asStateFlow()

    private val _allActivitiesSummary = MutableStateFlow<List<ActivitySummaryRow>>(emptyList())
    val allActivitiesSummary = _allActivitiesSummary.asStateFlow()

    val activeDbCounts: StateFlow<ActivityDbCounts> = activeActivityIdFlow.flatMapLatest { actId ->
        if (actId == 0L) flowOf(ActivityDbCounts()) else repo.observeActivityDbCounts(actId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ActivityDbCounts())

    private val _backupProgress = MutableStateFlow(BackupProgressState())
    val backupProgress = _backupProgress.asStateFlow()

    private val _pdfPreview = MutableStateFlow<PdfPreviewState?>(null)
    val pdfPreview = _pdfPreview.asStateFlow()
    private var _lastPdfGenerator: (suspend (PdfColorTheme) -> PdfPreviewState)? = null

    private val _driveUiState = MutableStateFlow(DriveUiState())
    val driveUiState = _driveUiState.asStateFlow()

    private val _localEncryptedRestore = MutableStateFlow(LocalEncryptedRestoreState())
    val localEncryptedRestore = _localEncryptedRestore.asStateFlow()

    private val _isSendingEmailBackup = MutableStateFlow(false)
    val isSendingEmailBackup = _isSendingEmailBackup.asStateFlow()

    private val driveRestClient = GoogleDriveRestClient()
    private var pendingDriveRetryAction: (() -> Unit)? = null

    fun emitToast(msg: String) {
        _toastEvents.tryEmit(msg)
    }

    fun dismissPdfPreview() {
        _pdfPreview.value = null
        _lastPdfGenerator = null
    }

    // --- Onboarding & Activities ---
    fun createActivity(
        businessName: String,
        senderName: String,
        phoneNumbers: String = "",
        businessAddress: String = "",
        currencySymbol: String,
        activityType: ActivityType,
        loadSampleData: Boolean,
        footerNote: String = ""
    ) {
        viewModelScope.launch {
            if (isReadOnly.value) return@launch
            repo.createActivityAndActivate(
                businessName = businessName,
                senderName = senderName,
                currencySymbol = currencySymbol,
                activityType = activityType,
                loadSampleData = loadSampleData,
                phoneNumbers = phoneNumbers,
                businessAddress = businessAddress,
                footerNote = footerNote
            )
            resetPosDraft()
            emitToast("تم تجهيز النشاط بنجاح")
        }
    }

    fun switchActivity(activityId: Long) {
        viewModelScope.launch {
            repo.setActiveActivity(activityId)
            resetPosDraft()
            emitToast("تم التبديل إلى النشاط المحدد")
        }
    }

    fun updateActiveActivityProfile(
        businessName: String,
        senderName: String,
        phoneNumbers: String,
        businessAddress: String,
        footerNote: String,
        currency: String
    ) {
        val current = activeActivity.value ?: return
        val newCurrency = currency.trim().ifEmpty { current.currencySymbol }
        viewModelScope.launch {
            if (isReadOnly.value) return@launch
            repo.updateActivityProfile(
                current.copy(
                    businessName = businessName.trim().ifEmpty { current.businessName },
                    senderName = senderName.trim().ifEmpty { businessName.trim().ifEmpty { current.businessName } },
                    phoneNumbers = phoneNumbers.trim(),
                    businessAddress = businessAddress.trim(),
                    footerNote = footerNote.trim()
                )
            )
            if (!newCurrency.equals(current.currencySymbol, ignoreCase = true)) {
                repo.changeBaseCurrency(current.id, newCurrency)
                resetPosDraft()
            }
            emitToast("تم حفظ بيانات المنشأة وأرقام التواصل")
        }
    }

    fun setAppLanguage(lang: AppLanguage) {
        if (isReadOnly.value) return
        L10n.currentLanguage = lang
        viewModelScope.launch {
            if (isReadOnly.value) return@launch
            repo.updateSettings { it.copy(appLanguage = lang.code) }
            emitToast("${lang.nativeName}")
        }
    }

    fun setShowDecimals(enabled: Boolean) {
        if (isReadOnly.value) return
        MoneyMath.showDecimalsDefault = enabled
        viewModelScope.launch {
            if (isReadOnly.value) return@launch
            repo.updateSettings { it.copy(showDecimals = enabled) }
            emitToast(L10n.strings().let { if (enabled) it.withDecimals else it.withoutDecimals })
        }
    }

    fun upsertCurrency(currency: CurrencyEntity) {
        val actId = activeActivity.value?.id ?: return
        viewModelScope.launch {
            if (isReadOnly.value) return@launch
            repo.upsertCurrency(currency.copy(activityId = actId))
            emitToast("تم تحديث بيانات العملة وسعر الصرف")
        }
    }

    fun deleteCurrency(id: Long) {
        val actId = activeActivity.value?.id ?: return
        viewModelScope.launch {
            if (isReadOnly.value) return@launch
            repo.deleteCurrency(id, actId)
            emitToast("تم حذف العملة")
        }
    }

    fun changeBaseCurrency(newSymbol: String, newNameAr: String = "", newNameEn: String = "") {
        val actId = activeActivity.value?.id ?: return
        viewModelScope.launch {
            if (isReadOnly.value) return@launch
            repo.changeBaseCurrency(actId, newSymbol, newNameAr, newNameEn)
            resetPosDraft()
            emitToast("تم تغيير العملة الأساسية إلى $newSymbol")
        }
    }

    fun setMultiActivityEnabled(enabled: Boolean) {
        viewModelScope.launch {
            if (isReadOnly.value) return@launch
            repo.updateSettings { it.copy(multiActivityEnabled = enabled) }
        }
    }

    fun setCloudBackupEnabled(enabled: Boolean) {
        viewModelScope.launch { repo.updateSettings { it.copy(cloudBackupEnabled = enabled) } }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            if (isReadOnly.value) return@launch
            repo.updateSettings { it.copy(themeMode = mode.name) }
        }
    }

    fun updateAppearanceSettings(
        fontChoice: AppFontChoice,
        fontScale: Float,
        boldTextMode: Boolean,
        colorPalette: AppPaletteTheme
    ) {
        viewModelScope.launch {
            if (isReadOnly.value) return@launch
            repo.updateSettings {
                it.copy(
                    fontFamily = fontChoice.code,
                    fontScale = fontScale.coerceIn(0.85f, 1.35f),
                    boldTextMode = boldTextMode,
                    colorPalette = colorPalette.code
                )
            }
            emitToast("تم تحديث الخط والألوان بنجاح")
        }
    }

    fun updateActivityUiConfig(activityId: Long, config: ActivityUiConfig) {
        val target = allActivities.value.firstOrNull { it.id == activityId } ?: return
        viewModelScope.launch {
            if (isReadOnly.value) return@launch
            repo.updateActivityProfile(target.copy(uiConfigJson = config.toJson()))
        }
    }

    fun updateActiveUiConfig(transform: (ActivityUiConfig) -> ActivityUiConfig) {
        val current = activeActivity.value ?: return
        val actType = ActivityType.fromCode(current.activityType)
        val updated = transform(ActivityUiConfig.fromJson(current.uiConfigJson, actType))
        viewModelScope.launch {
            if (isReadOnly.value) return@launch
            repo.updateActivityProfile(current.copy(uiConfigJson = updated.toJson()))
        }
    }

    fun toggleHomeTileVisibility(tile: HomeTileKey) {
        updateActiveUiConfig { it.toggleHomeTile(tile) }
    }

    fun toggleBottomBarTile(tile: HomeTileKey) {
        updateActiveUiConfig { it.toggleBottomBarTile(tile) }
    }

    fun resetBottomBarTiles() {
        updateActiveUiConfig { it.withDefaultBottomBar() }
        if (!isReadOnly.value) {
            emitToast("تمت استعادة أيقونات الشريط السفلي الافتراضية")
        }
    }

    fun setPdfColorTheme(theme: PdfColorTheme) {
        updateActiveUiConfig { it.withPdfColorTheme(theme) }
        emitToast("تم تغيير لون تقارير PDF إلى (${theme.titleAr})")
        val gen = _lastPdfGenerator
        if (_pdfPreview.value != null && gen != null) {
            viewModelScope.launch {
                runCatching { gen(theme) }
                    .onSuccess { _pdfPreview.value = it }
            }
        }
    }

    fun setThermalWidthMm(widthMm: Int) {
        viewModelScope.launch {
            if (isReadOnly.value) return@launch
            repo.updateSettings { it.copy(thermalWidthMm = if (widthMm == 58) 58 else 80) }
            emitToast("تم ضبط عرض الورق الحراري على ${if (widthMm == 58) "58mm" else "80mm"}")
        }
    }

    fun updateSchoolThresholdPercent(percent: Double) {
        val clean = percent.coerceIn(0.0, 100.0)
        viewModelScope.launch {
            if (isReadOnly.value) return@launch
            repo.updateSettings { it.copy(schoolPaymentThresholdPercent = clean) }
            emitToast("تم تحديد حد متابعة السداد عند ${clean.toInt()}%")
        }
    }

    fun updateExpiryAlertDays(days: Int) {
        val clean = days.coerceIn(7, 365)
        viewModelScope.launch {
            if (isReadOnly.value) return@launch
            repo.updateSettings { it.copy(expiryAlertDays = clean) }
            emitToast("تم ضبط تنبيه انتهاء الصلاحية على $clean يوم")
        }
    }

    fun updateVatAndCurrencySettings(
        vatEnabled: Boolean,
        vatRatePercent: Double,
        vatInclusive: Boolean,
        secondaryCurrency: String,
        exchangeRate: Double
    ) {
        viewModelScope.launch {
            if (isReadOnly.value) return@launch
            repo.updateSettings {
                it.copy(
                    vatEnabled = vatEnabled,
                    vatRatePercent = vatRatePercent.coerceIn(0.0, 50.0),
                    vatInclusive = vatInclusive,
                    secondaryCurrency = secondaryCurrency.trim(),
                    exchangeRate = exchangeRate.coerceAtLeast(0.0001)
                )
            }
            emitToast("تم حفظ إعدادات الضريبة والعملة الموازية")
        }
    }

    fun updateAccountingGuards(
        preventBelowCostSale: Boolean,
        enforceCreditLimit: Boolean,
        allowOutOfStockSale: Boolean = settings.value?.allowOutOfStockSale ?: false
    ) {
        viewModelScope.launch {
            if (isReadOnly.value) return@launch
            repo.updateSettings {
                it.copy(
                    preventBelowCostSale = preventBelowCostSale,
                    enforceCreditLimit = enforceCreditLimit,
                    allowOutOfStockSale = allowOutOfStockSale
                )
            }
            emitToast("تم تحديث ضوابط الحماية والمخزون")
        }
    }

    fun updateCostingAndPricingSettings(
        costingMethod: String,
        enforceSystemPrice: Boolean,
        enableProfitMarginCheck: Boolean,
        minProfitMarginPercent: Double
    ) {
        val cleanMethod = if (costingMethod in setOf(CostingMethod.WAC, CostingMethod.FIFO, CostingMethod.FEFO)) {
            costingMethod
        } else CostingMethod.WAC
        val cleanMargin = minProfitMarginPercent.coerceIn(0.0, 500.0)
        viewModelScope.launch {
            if (isReadOnly.value) return@launch
            repo.updateSettings {
                it.copy(
                    costingMethod = cleanMethod,
                    enforceSystemPrice = enforceSystemPrice,
                    enableProfitMarginCheck = enableProfitMarginCheck,
                    minProfitMarginPercent = cleanMargin
                )
            }
            emitToast("تم حفظ إعدادات التكلفة وتسعير نقطة البيع")
        }
    }

    fun updateBehaviorSettings(
        goldenMaxDelayDays: Int,
        delinquentMinDelayDays: Int,
        stoppedInactiveDays: Int,
        dueReminderDaysBefore: Int
    ) {
        viewModelScope.launch {
            if (isReadOnly.value) return@launch
            repo.updateSettings {
                it.copy(
                    goldenMaxDelayDays = goldenMaxDelayDays.coerceIn(0, 60),
                    delinquentMinDelayDays = delinquentMinDelayDays.coerceIn(1, 180),
                    stoppedInactiveDays = stoppedInactiveDays.coerceIn(7, 365),
                    dueReminderDaysBefore = dueReminderDaysBefore.coerceIn(1, 14)
                )
            }
            emitToast("تم تحديث إعدادات تصنيف العملاء والتذكيرات")
        }
    }

    fun lockFinancialPeriod(closedBeforeMillis: Long) {
        viewModelScope.launch {
            if (isReadOnly.value) return@launch
            repo.updateSettings { it.copy(closedBeforeMillis = closedBeforeMillis) }
            val actId = activeActivity.value?.id
            if (actId != null) {
                emitToast(if (closedBeforeMillis > 0L) "تم إقفال الفترة المالية حتى ${MoneyMath.formatDate(closedBeforeMillis)}" else "تم فتح الفترة المالية")
            }
        }
    }

    fun configureRbac(enabled: Boolean, adminPin: String, cashierPin: String) {
        val cleanAdmin = adminPin.trim().ifEmpty { "1234" }
        val cleanCashier = cashierPin.trim().ifEmpty { "0000" }
        viewModelScope.launch {
            if (isReadOnly.value) return@launch
            repo.updateSettings {
                it.copy(
                    rbacEnabled = enabled,
                    adminPin = cleanAdmin,
                    cashierPin = cleanCashier,
                    activeRole = if (!enabled) UserRole.ADMIN else it.activeRole
                )
            }
            emitToast(if (enabled) "تم تفعيل نظام المستخدمين والصلاحيات" else "تم إيقاف قفل الصلاحيات")
        }
    }

    fun lockScreen() { _isSessionLocked.value = true }

    fun unlockWithRole(role: String, enteredPin: String): Boolean {
        val s = settings.value ?: return false
        val expected = if (role == UserRole.ADMIN) s.adminPin else s.cashierPin
        return if (enteredPin.trim() == expected) {
            viewModelScope.launch { repo.updateSettings { it.copy(activeRole = role) } }
            _isSessionLocked.value = false
            true
        } else false
    }

    fun verifyAdminPin(enteredPin: String): Boolean {
        val s = settings.value ?: return true
        return enteredPin.trim() == s.adminPin
    }

    fun onBarcodeScannedInPos(barcode: String) {
        val actId = activeActivity.value?.id ?: return
        viewModelScope.launch {
            val found = repo.findItemByBarcode(actId, barcode)
            if (found != null) {
                addItemToCart(found)
                emitToast("تمت إضافة: ${found.name}")
            } else {
                _itemSearch.value = barcode
                emitToast("لم يتم العثور على صنف بالباركود ($barcode)")
            }
        }
    }

    // --- PDF Previews & Exports ---
    private fun createTempPdfFile(context: Context, prefix: String): File {
        val dir = File(context.cacheDir, "pdf_previews").apply { mkdirs() }
        val cutoff = System.currentTimeMillis() - 3_600_000L
        dir.listFiles()?.filter { it.lastModified() < cutoff }?.forEach { runCatching { it.delete() } }
        return File(dir, "${prefix}_${System.currentTimeMillis()}.pdf")
    }

    fun savePreviewPdfToUri(context: Context, uri: Uri) {
        val file = _pdfPreview.value?.file ?: return
        viewModelScope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        FileInputStream(file).use { input ->
                            input.copyTo(out)
                        }
                        out.flush()
                    } ?: error("تعذر فتح مسار الحفظ")
                }
            }.onSuccess {
                emitToast("تم حفظ ملف PDF في الجهاز بنجاح")
            }.onFailure {
                emitToast("فشل حفظ PDF: ${it.message}")
            }
        }
    }

    private fun currentPdfTheme(): PdfColorTheme = activeUiConfig.value.pdfColorTheme()

    private fun launchPdfPreview(
        failPrefix: String = "فشل تجهيز PDF",
        generator: suspend (PdfColorTheme) -> PdfPreviewState
    ) {
        _lastPdfGenerator = generator
        val theme = currentPdfTheme()
        viewModelScope.launch {
            runCatching { generator(theme) }
                .onSuccess { _pdfPreview.value = it }
                .onFailure { emitToast("$failPrefix: ${it.message}") }
        }
    }

    fun previewInvoicePdf(context: Context, invoiceId: Long) {
        val act = activeActivity.value ?: return
        launchPdfPreview { theme ->
            val (inv, lines) = repo.getInvoiceWithLines(invoiceId)
            if (inv == null) error("الفاتورة غير موجودة")
            val file = createTempPdfFile(context, "invoice_$invoiceId")
            PdfExportEngine.exportInvoicePdfToUri(context, Uri.fromFile(file), act, inv, lines, theme)
            PdfPreviewState(
                title = "معاينة الفاتورة #${inv.invoiceNumber}",
                suggestedFileName = "tajer_pro_invoice_${inv.invoiceNumber}.pdf",
                file = file
            )
        }
    }

    fun previewStatementPdf(context: Context, state: StatementDialogState) {
        val act = activeActivity.value ?: return
        launchPdfPreview("فشل تجهيز كشف الحساب PDF") { theme ->
            val file = createTempPdfFile(context, "statement_${state.account.id}")
            PdfExportEngine.exportStatementPdfToUri(
                context,
                Uri.fromFile(file),
                act,
                state.account,
                state.fromMillis,
                state.toMillis,
                state.entries,
                state.openingBalance,
                theme
            )
            PdfPreviewState(
                title = "كشف حساب: ${state.account.name}",
                suggestedFileName = "tajer_pro_statement_${state.account.id}.pdf",
                file = file
            )
        }
    }

    fun previewAccountStatementPdfDirect(context: Context, account: AccountEntity) {
        val act = activeActivity.value ?: return
        val toMillis = System.currentTimeMillis() + 86_400_000L
        launchPdfPreview { theme ->
            val statement = repo.buildStatementWithOpening(act.id, account.id, 0L, toMillis)
            val file = createTempPdfFile(context, "statement_${account.id}")
            PdfExportEngine.exportStatementPdfToUri(
                context,
                Uri.fromFile(file),
                act,
                account,
                0L,
                toMillis,
                statement.entries,
                statement.openingBalance,
                theme
            )
            PdfPreviewState(
                title = "كشف حساب: ${account.name}",
                suggestedFileName = "tajer_pro_statement_${account.id}.pdf",
                file = file
            )
        }
    }

    fun previewBarcodeLabelsPdf(context: Context, selectedItems: List<ItemEntity>? = null) {
        val act = activeActivity.value ?: return
        launchPdfPreview("فشل توليد الملصقات") { _ ->
            val items = selectedItems?.takeIf { it.isNotEmpty() } ?: repo.getAllItems(act.id)
            val file = createTempPdfFile(context, "barcodes")
            PdfExportEngine.exportBarcodeLabelsPdfToUri(context, Uri.fromFile(file), act, items)
            PdfPreviewState(
                title = "معاينة ملصقات الباركود (${items.size} صنف)",
                suggestedFileName = "tajer_pro_barcodes.pdf",
                file = file
            )
        }
    }

    fun previewReorderListPdf(context: Context) {
        val act = activeActivity.value ?: return
        launchPdfPreview("تعذر التجهيز") { theme ->
            val low = lowStockItems.value
            if (low.isEmpty()) error("لا توجد أصناف منخفضة المخزون حالياً")
            val file = createTempPdfFile(context, "reorder")
            PdfExportEngine.exportReorderListPdfToUri(context, Uri.fromFile(file), act, low, theme)
            PdfPreviewState(
                title = "معاينة طلب الشراء وإعادة التموين",
                suggestedFileName = "tajer_pro_reorder.pdf",
                file = file
            )
        }
    }

    fun previewBalancesPdf(context: Context, partyFilter: String = "ALL") {
        val act = activeActivity.value ?: return
        val progress = accountProgressMap.value
        val threshold = settings.value?.schoolPaymentThresholdPercent ?: 50.0
        launchPdfPreview("فشل تجهيز التقرير") { theme ->
            val accounts = repo.getAllAccounts(act.id)
            val file = createTempPdfFile(context, "balances")
            PdfExportEngine.exportAccountsBalancesPdfToUri(
                context = context,
                uri = Uri.fromFile(file),
                activity = act,
                accounts = accounts,
                progressMap = progress,
                thresholdPercent = threshold,
                partyFilter = partyFilter,
                pdfTheme = theme
            )
            PdfPreviewState(
                title = when (partyFilter) {
                    "BELOW_THRESHOLD" -> "معاينة تقرير غير المسددين"
                    PartyType.CUSTOMER -> "معاينة تقرير دين لك (${actTypeLabels(act).customersTabTitle})"
                    PartyType.SUPPLIER -> "معاينة تقرير دين عليك (${actTypeLabels(act).suppliersTabTitle})"
                    else -> "معاينة تقرير الأرصدة"
                },
                suggestedFileName = "tajer_pro_balances.pdf",
                file = file
            )
        }
    }

    fun previewExpiringItemsPdf(context: Context) {
        val act = activeActivity.value ?: return
        val alertDays = settings.value?.expiryAlertDays ?: 90
        launchPdfPreview("تعذر التجهيز") { theme ->
            val items = expiringItems.value
            if (items.isEmpty()) error("لا توجد منتجات قريبة من انتهاء الصلاحية")
            val file = createTempPdfFile(context, "expiring")
            PdfExportEngine.exportExpiringItemsPdfToUri(context, Uri.fromFile(file), act, items, alertDays, theme)
            PdfPreviewState(
                title = "معاينة تقرير الصلاحية (${items.size} صنف)",
                suggestedFileName = "tajer_pro_expiring.pdf",
                file = file
            )
        }
    }

    fun previewComprehensiveReportPdf(context: Context) {
        val act = activeActivity.value ?: return
        val period = reportPeriod.value
        val pl = profitLossSummary.value
        val expCats = expensesByCategory.value
        val invVal = inventoryValuation.value
        val progress = accountProgressMap.value
        val threshold = settings.value?.schoolPaymentThresholdPercent ?: 50.0
        val top = topSellingItems.value
        val expItems = expiringItems.value
        val alertDays = settings.value?.expiryAlertDays ?: 90
        val statements = financialStatements.value
        launchPdfPreview("فشل تجهيز التقرير الشامل") { theme ->
            val accounts = repo.getAllAccounts(act.id)
            val file = createTempPdfFile(context, "comprehensive_report")
            val localizedPeriod = activePeriodLabel(period, reportCustomDateMillis.value, reportCustomFromMillis.value, reportCustomToMillis.value)
            PdfExportEngine.exportComprehensiveReportPdfToUri(
                context = context,
                uri = Uri.fromFile(file),
                activity = act,
                periodLabel = localizedPeriod,
                profitLoss = pl,
                expensesByCategory = expCats,
                inventoryValuation = invVal,
                accounts = accounts,
                progressMap = progress,
                thresholdPercent = threshold,
                topItems = top,
                expiringItems = expItems,
                expiryAlertDays = alertDays,
                financialStatements = statements,
                pdfTheme = theme
            )
            PdfPreviewState(
                title = "${L10n.strings().navReports} ($localizedPeriod)",
                suggestedFileName = "tajer_pro_report_${period.name.lowercase()}.pdf",
                file = file
            )
        }
    }

    fun previewFinancialStatementsPdf(context: Context) {
        val act = activeActivity.value ?: return
        val period = reportPeriod.value
        val statements = financialStatements.value
        launchPdfPreview("فشل تجهيز القوائم المالية PDF") { theme ->
            val localizedPeriod = activePeriodLabel(period, reportCustomDateMillis.value, reportCustomFromMillis.value, reportCustomToMillis.value)
            val file = createTempPdfFile(context, "financial_statements")
            PdfExportEngine.exportFinancialStatementsPdfToUri(
                context = context,
                uri = Uri.fromFile(file),
                activity = act,
                periodLabel = localizedPeriod,
                statements = statements,
                pdfTheme = theme
            )
            PdfPreviewState(
                title = "${L10n.strings().financialStatements} ($localizedPeriod)",
                suggestedFileName = "tajer_pro_financial_statements_${period.name.lowercase()}.pdf",
                file = file
            )
        }
    }

    private fun actTypeLabels(act: ActivityProfileEntity) =
        ActivityType.fromCode(act.activityType).labels()

    private fun activePeriodLabel(
        period: ReportPeriod,
        specificMillis: Long,
        fromMillis: Long,
        toMillis: Long
    ): String {
        return when (period) {
            ReportPeriod.SPECIFIC_DATE -> MoneyMath.formatDate(specificMillis)
            ReportPeriod.CUSTOM_RANGE -> "من ${MoneyMath.formatDate(minOf(fromMillis, toMillis))} إلى ${MoneyMath.formatDate(maxOf(fromMillis, toMillis))}"
            else -> period.localizedLabel(L10n.strings())
        }
    }

    /**
     * Generates a tailored PDF report (supporting Preview, Direct Print, Save, and Share)
     * for EVERY single one of the 16 Home hub icons.
     */
    fun previewHomeTileReportPdf(context: Context, tile: HomeTileKey) {
        val act = activeActivity.value ?: return
        val labels = actTypeLabels(act)
        val currency = act.currencySymbol

        when (tile) {
            HomeTileKey.RECEIVABLES_DUE -> previewBalancesPdf(context, PartyType.CUSTOMER)
            HomeTileKey.PAYABLES_DUE -> previewBalancesPdf(context, PartyType.SUPPLIER)
            HomeTileKey.REPORTS -> previewComprehensiveReportPdf(context)
            HomeTileKey.NEW_SALE -> launchPdfPreview("فشل تجهيز تقرير المبيعات") { theme ->
                val invoices = repo.getAllInvoices(act.id)
                    .filter { it.invoiceType == InvoiceType.SALE }
                    .sortedByDescending { it.createdAt }
                val activeTotal = invoices.filter { it.status == DocumentStatus.APPROVED && !it.isReturn }.sumOf { it.totalAmount }
                val file = createTempPdfFile(context, "sales_report")
                PdfExportEngine.exportStructuredTablePdfToUri(
                    context = context,
                    uri = Uri.fromFile(file),
                    activity = act,
                    reportTitle = "تقرير ${labels.saleTitle} والمبيعات",
                    reportSubtitle = "كشف الفواتير الصادرة",
                    summaryLine = "إجمالي المبيعات المعتمدة: ${MoneyMath.formatMoney(activeTotal, currency)}",
                    headers = listOf("التاريخ", "رقم الفاتورة", labels.customerSingular, "الدفع", "الإجمالي"),
                    columnWeights = listOf(1.1f, 1.0f, 1.8f, 0.9f, 1.2f),
                    rows = invoices.map { inv ->
                        val method = when (inv.paymentMethod) {
                            PaymentMethod.CASH -> "نقدي"
                            PaymentMethod.CARD_BANK -> "بنكي"
                            PaymentMethod.CREDIT -> "آجل"
                            else -> "جزئي"
                        }
                        listOf(
                            MoneyMath.formatDate(inv.createdAt),
                            "#${inv.invoiceNumber}" + if (inv.isReturn) " (مرتجع)" else "",
                            inv.accountNameSnapshot,
                            method,
                            MoneyMath.formatMoney(inv.totalAmount, currency)
                        )
                    },
                    emptyMessage = "لا توجد فواتير بيع مسجلة حتى الآن.",
                    pdfTheme = theme
                )
                PdfPreviewState("تقرير المبيعات والفواتير", "tajer_pro_sales_report.pdf", file)
            }
            HomeTileKey.NEW_PURCHASE -> launchPdfPreview("فشل تجهيز تقرير المشتريات") { theme ->
                val purchases = repo.getAllInvoices(act.id)
                    .filter { it.invoiceType == InvoiceType.PURCHASE }
                    .sortedByDescending { it.createdAt }
                val total = purchases.filter { it.status == DocumentStatus.APPROVED }.sumOf { it.totalAmount }
                val file = createTempPdfFile(context, "purchases_report")
                PdfExportEngine.exportStructuredTablePdfToUri(
                    context = context,
                    uri = Uri.fromFile(file),
                    activity = act,
                    reportTitle = "تقرير ${labels.purchaseTitle}",
                    reportSubtitle = "فواتير التوريد والشراء",
                    summaryLine = "إجمالي المشتريات: ${MoneyMath.formatMoney(total, currency)}",
                    headers = listOf("التاريخ", "الفاتورة", labels.supplierSingular, "الدفع", "الإجمالي"),
                    columnWeights = listOf(1.1f, 1.0f, 1.8f, 0.9f, 1.2f),
                    rows = purchases.map { inv ->
                        val method = when (inv.paymentMethod) {
                            PaymentMethod.CASH -> "نقدي"
                            PaymentMethod.CARD_BANK -> "بنكي"
                            PaymentMethod.CREDIT -> "آجل"
                            else -> "جزئي"
                        }
                        listOf(
                            MoneyMath.formatDate(inv.createdAt),
                            "#${inv.invoiceNumber}",
                            inv.accountNameSnapshot,
                            method,
                            MoneyMath.formatMoney(inv.totalAmount, currency)
                        )
                    },
                    emptyMessage = "لا توجد فواتير شراء مسجلة.",
                    pdfTheme = theme
                )
                PdfPreviewState("تقرير فواتير الشراء", "tajer_pro_purchases_report.pdf", file)
            }
            HomeTileKey.DEBT_SETTLEMENT, HomeTileKey.PAYMENTS_LOG -> launchPdfPreview("فشل تجهيز تقرير التسديدات") { theme ->
                val vouchers = repo.getAllVouchers(act.id).sortedByDescending { it.createdAt }
                val receiptsSum = vouchers.filter { it.voucherType == VoucherType.RECEIPT && it.status == DocumentStatus.APPROVED }.sumOf { it.amount }
                val paymentsSum = vouchers.filter { it.voucherType == VoucherType.PAYMENT && it.status == DocumentStatus.APPROVED }.sumOf { it.amount }
                val file = createTempPdfFile(context, "vouchers_report")
                PdfExportEngine.exportStructuredTablePdfToUri(
                    context = context,
                    uri = Uri.fromFile(file),
                    activity = act,
                    reportTitle = if (tile == HomeTileKey.DEBT_SETTLEMENT) "تقرير السندات والتسديد" else "سجل التسديدات وسندات القبض والصرف",
                    reportSubtitle = "جميع حركات التحصيل والدفع",
                    summaryLine = "سندات القبض: ${MoneyMath.formatMoney(receiptsSum, currency)}  |  سندات الصرف: ${MoneyMath.formatMoney(paymentsSum, currency)}",
                    headers = listOf("التاريخ", "السند", "الحساب / الطرف", "النوع", "المبلغ"),
                    columnWeights = listOf(1.1f, 0.9f, 1.8f, 0.9f, 1.2f),
                    rows = vouchers.map { v ->
                        listOf(
                            MoneyMath.formatDate(v.createdAt),
                            "#${v.voucherNumber}",
                            v.accountNameSnapshot,
                            if (v.voucherType == VoucherType.RECEIPT) "قبض" else "صرف",
                            MoneyMath.formatMoney(v.amount, currency)
                        )
                    },
                    emptyMessage = "لا توجد سندات تسديد مسجلة.",
                    pdfTheme = theme
                )
                PdfPreviewState("تقرير سجل التسديدات والسندات", "tajer_pro_vouchers_log.pdf", file)
            }
            HomeTileKey.CASH_EXPENSE, HomeTileKey.CASH_EXPENSES_LOG -> launchPdfPreview("فشل تجهيز تقرير المصاريف") { theme ->
                val expenses = repo.getAllExpenses(act.id).sortedByDescending { it.incurredAt }
                val totalExp = expenses.sumOf { it.amount }
                val file = createTempPdfFile(context, "expenses_report")
                PdfExportEngine.exportStructuredTablePdfToUri(
                    context = context,
                    uri = Uri.fromFile(file),
                    activity = act,
                    reportTitle = "تقرير المصروفات النقدية",
                    reportSubtitle = "سجل المصاريف التشغيلية",
                    summaryLine = "إجمالي المصروفات: ${MoneyMath.formatMoney(totalExp, currency)}",
                    headers = listOf("التاريخ", "البند / الفئة", "البيان والتفاصيل", "المبلغ"),
                    columnWeights = listOf(1.1f, 1.3f, 2.3f, 1.2f),
                    rows = expenses.map { e ->
                        listOf(
                            MoneyMath.formatDate(e.incurredAt),
                            e.category,
                            e.description.ifBlank { "-" },
                            MoneyMath.formatMoney(e.amount, currency)
                        )
                    },
                    emptyMessage = "لا توجد مصروفات مسجلة.",
                    pdfTheme = theme
                )
                PdfPreviewState("تقرير المصروفات النقدية", "tajer_pro_expenses_log.pdf", file)
            }
            HomeTileKey.SUPPLIERS_STORES -> launchPdfPreview("فشل تجهيز دليل المحلات والموردين") { theme ->
                val suppliers = repo.getAllAccounts(act.id)
                    .filter { it.partyType == PartyType.SUPPLIER }
                    .sortedByDescending { it.balance }
                val totalOwed = suppliers.filter { it.balance > 0.0 }.sumOf { it.balance }
                val file = createTempPdfFile(context, "suppliers_report")
                PdfExportEngine.exportStructuredTablePdfToUri(
                    context = context,
                    uri = Uri.fromFile(file),
                    activity = act,
                    reportTitle = "دليل ${labels.suppliersTabTitle}",
                    reportSubtitle = "المحلات والموردون وأرصدتهم",
                    summaryLine = "إجمالي المستحق للموردين: ${MoneyMath.formatMoney(totalOwed, currency)}",
                    headers = listOf("الاسم / المحل", "الجوال", "ملاحظات / فئة", "الرصيد الحالي"),
                    columnWeights = listOf(1.8f, 1.2f, 1.5f, 1.3f),
                    rows = suppliers.map { acc ->
                        listOf(
                            acc.name,
                            acc.phone.ifBlank { "-" },
                            acc.groupTag.ifBlank { labels.supplierSingular },
                            MoneyMath.formatMoney(acc.balance, currency)
                        )
                    },
                    emptyMessage = "لا يوجد موردون أو محلات مسجلة.",
                    pdfTheme = theme
                )
                PdfPreviewState("تقرير المحلات والموردين", "tajer_pro_suppliers.pdf", file)
            }
            HomeTileKey.OPERATIONS_LOG -> launchPdfPreview("فشل تجهيز سجل العمليات") { theme ->
                val allInv = repo.getAllInvoices(act.id).sortedByDescending { it.createdAt }
                val postedSum = allInv.filter { it.status == DocumentStatus.APPROVED }.sumOf { it.totalAmount }
                val file = createTempPdfFile(context, "operations_log")
                PdfExportEngine.exportStructuredTablePdfToUri(
                    context = context,
                    uri = Uri.fromFile(file),
                    activity = act,
                    reportTitle = "سجل العمليات الشامل",
                    reportSubtitle = "جميع الفواتير والمرتجعات",
                    summaryLine = "إجمالي قيمة العمليات المعتمدة: ${MoneyMath.formatMoney(postedSum, currency)}",
                    headers = listOf("التاريخ", "النوع", "الرقم", "الطرف", "الإجمالي"),
                    columnWeights = listOf(1.0f, 1.0f, 0.9f, 1.7f, 1.2f),
                    rows = allInv.map { inv ->
                        val typeStr = when {
                            inv.isReturn -> "مرتجع"
                            inv.invoiceType == InvoiceType.PURCHASE -> "شراء"
                            inv.invoiceType == InvoiceType.SPOILAGE -> "تالف"
                            else -> "بيع"
                        }
                        listOf(
                            MoneyMath.formatDate(inv.createdAt),
                            typeStr,
                            "#${inv.invoiceNumber}",
                            inv.accountNameSnapshot,
                            MoneyMath.formatMoney(inv.totalAmount, currency)
                        )
                    },
                    emptyMessage = "لا توجد عمليات مسجلة.",
                    pdfTheme = theme
                )
                PdfPreviewState("سجل العمليات الشامل", "tajer_pro_operations_log.pdf", file)
            }
            HomeTileKey.CREDIT_PURCHASES_LOG -> launchPdfPreview("فشل تجهيز سجل المشتريات الآجلة") { theme ->
                val creditPurchases = repo.getAllInvoices(act.id)
                    .filter { it.invoiceType == InvoiceType.PURCHASE && it.remainingAmount > 0.005 }
                    .sortedByDescending { it.createdAt }
                val totalRem = creditPurchases.filter { it.status == DocumentStatus.APPROVED }.sumOf { it.remainingAmount }
                val file = createTempPdfFile(context, "credit_purchases")
                PdfExportEngine.exportStructuredTablePdfToUri(
                    context = context,
                    uri = Uri.fromFile(file),
                    activity = act,
                    reportTitle = "سجل المشتريات الآجلة",
                    reportSubtitle = "المشتريات المتبقي عليها ذمة للموردين",
                    summaryLine = "إجمالي المتبقي على المشتريات الآجلة: ${MoneyMath.formatMoney(totalRem, currency)}",
                    headers = listOf("التاريخ", "الفاتورة", labels.supplierSingular, "الإجمالي", "المتبقي"),
                    columnWeights = listOf(1.0f, 0.9f, 1.7f, 1.1f, 1.1f),
                    rows = creditPurchases.map { inv ->
                        listOf(
                            MoneyMath.formatDate(inv.createdAt),
                            "#${inv.invoiceNumber}",
                            inv.accountNameSnapshot,
                            MoneyMath.formatMoney(inv.totalAmount, currency),
                            MoneyMath.formatMoney(inv.remainingAmount, currency)
                        )
                    },
                    emptyMessage = "لا توجد مشتريات آجلة متبقية.",
                    pdfTheme = theme
                )
                PdfPreviewState("تقرير المشتريات الآجلة", "tajer_pro_credit_purchases.pdf", file)
            }
            HomeTileKey.INVENTORY -> launchPdfPreview("فشل تجهيز تقرير المخزون") { theme ->
                val items = repo.getAllItems(act.id).sortedBy { it.name }
                val valSummary = inventoryValuation.value
                val file = createTempPdfFile(context, "inventory_report")
                PdfExportEngine.exportStructuredTablePdfToUri(
                    context = context,
                    uri = Uri.fromFile(file),
                    activity = act,
                    reportTitle = "جرد وتقييم ${labels.itemsTitle}",
                    reportSubtitle = "الكميات والأسعار والقيمة المالية",
                    summaryLine = "التكلفة: ${MoneyMath.formatMoney(valSummary.totalCostValue, currency)}  |  قيمة البيع: ${MoneyMath.formatMoney(valSummary.totalRetailValue, currency)}",
                    headers = listOf(labels.itemSingular, "الكمية", "سعر الشراء", "سعر البيع", "قيمة التكلفة"),
                    columnWeights = listOf(1.9f, 1.0f, 1.0f, 1.0f, 1.2f),
                    rows = items.map { item ->
                        val costVal = if (item.isService) 0.0 else MoneyMath.multiply(item.stockQuantity.coerceAtLeast(0.0), item.purchasePrice)
                        listOf(
                            item.name,
                            if (item.isService) "خدمة" else "${MoneyMath.formatQty(item.stockQuantity)} ${item.unit}",
                            MoneyMath.formatMoney(item.purchasePrice, currency),
                            MoneyMath.formatMoney(item.sellingPrice, currency),
                            MoneyMath.formatMoney(costVal, currency)
                        )
                    },
                    emptyMessage = "لا توجد أصناف مسجلة في المخزون.",
                    pdfTheme = theme
                )
                PdfPreviewState("تقرير جرد المخزون والأصناف", "tajer_pro_inventory_report.pdf", file)
            }
            HomeTileKey.MESSAGING -> launchPdfPreview("فشل تجهيز سجل المراسلات") { theme ->
                val logs = messageLogs.value
                val debtors = dashboardMetrics.value.debtorCount
                val file = createTempPdfFile(context, "messaging_report")
                PdfExportEngine.exportStructuredTablePdfToUri(
                    context = context,
                    uri = Uri.fromFile(file),
                    activity = act,
                    reportTitle = "تقرير وسجل المراسلات",
                    reportSubtitle = "الرسائل الصادرة للمطالبات والتنبيهات",
                    summaryLine = "إجمالي الرسائل المسجلة: ${logs.size}  |  حسابات لديها رصيد مدين حالياً: $debtors",
                    headers = listOf("التاريخ", "المستلم", "القناة", "الجوال", "نص الرسالة"),
                    columnWeights = listOf(1.0f, 1.3f, 0.7f, 1.1f, 2.0f),
                    rows = logs.map { m ->
                        listOf(
                            MoneyMath.formatDate(m.sentAt),
                            m.recipientName,
                            m.channel,
                            m.recipientPhone.ifBlank { "-" },
                            m.messageBody.take(70)
                        )
                    },
                    emptyMessage = "لم يتم إرسال رسائل بعد.",
                    pdfTheme = theme
                )
                PdfPreviewState("تقرير سجل المراسلات", "tajer_pro_messaging_log.pdf", file)
            }
            HomeTileKey.BACKUP -> launchPdfPreview("فشل تجهيز تقرير النسخ الاحتياطي") { theme ->
                val counts = activeDbCounts.value
                val curSettings = settings.value
                val lastLocal = curSettings?.lastBackupAt?.takeIf { it > 0L }?.let { MoneyMath.formatDateTime(it) } ?: "لم يُنفذ بعد"
                val lastDrive = curSettings?.lastDriveBackupAt?.takeIf { it > 0L }?.let { MoneyMath.formatDateTime(it) } ?: "غير مرتبط"
                val file = createTempPdfFile(context, "backup_summary")
                PdfExportEngine.exportStructuredTablePdfToUri(
                    context = context,
                    uri = Uri.fromFile(file),
                    activity = act,
                    reportTitle = "تقرير حالة قاعدة البيانات والنسخ الاحتياطي",
                    reportSubtitle = "إحصائيات السجلات والمزامنة السحابية",
                    summaryLine = "آخر نسخة محلية: $lastLocal  |  آخر نسخة سحابية: $lastDrive",
                    headers = listOf("القسم / الجدول", "تفصيل السجلات", "العدد / الحالة"),
                    columnWeights = listOf(1.8f, 2.5f, 1.3f),
                    rows = listOf(
                        listOf("الأصناف والمنتجات", "الأصناف والمخزون المسجل بالنشاط", "${counts.items} صنف"),
                        listOf("العملاء والموردون", "الحسابات والجهات المسجلة", "${counts.accounts} حساب"),
                        listOf("الفواتير والعمليات", "فواتير البيع والشراء والمرتجعات", "${counts.invoices} فاتورة"),
                        listOf("السندات", "سندات القبض والصرف", "${counts.vouchers} سند"),
                        listOf("المصروفات", "سجلات المصروفات النقدية", "${counts.expenses} مصروف"),
                        listOf("حساب Google Drive", curSettings?.driveAccountEmail?.ifBlank { "غير مربوط" } ?: "غير مربوط", curSettings?.lastDriveBackupStatus?.ifBlank { "جاهز للربط" } ?: "جاهز")
                    ),
                    pdfTheme = theme
                )
                PdfPreviewState("تقرير حالة النسخ الاحتياطي", "tajer_pro_backup_status.pdf", file)
            }
            HomeTileKey.SETTINGS -> launchPdfPreview("فشل تجهيز بطاقة إعدادات النشاط") { theme ->
                val curSettings = settings.value
                val currencies = activeCurrencies.value
                val file = createTempPdfFile(context, "settings_summary")
                PdfExportEngine.exportStructuredTablePdfToUri(
                    context = context,
                    uri = Uri.fromFile(file),
                    activity = act,
                    reportTitle = "ملخص إعدادات النشاط والضبط المحاسبي",
                    reportSubtitle = ActivityType.fromCode(act.activityType).titleAr,
                    summaryLine = "العملة الأساسية: ${act.currencySymbol}  |  عدد العملات المفعلة: ${currencies.size}  |  لون PDF: ${theme.titleAr}",
                    headers = listOf("الإعداد", "القيمة الحالية", "ملاحظة"),
                    columnWeights = listOf(1.6f, 1.8f, 2.0f),
                    rows = listOf(
                        listOf("اسم النشاط", act.businessName, act.senderName),
                        listOf("العملة الأساسية", act.currencySymbol, "تُقوّم بها التقارير والميزان"),
                        listOf("الكسور العشرية", if (curSettings?.showDecimals != false) "مفعّلة (.00)" else "مخفية (أرقام صحيحة)", "تنسيق عرض المبالغ"),
                        listOf("الضريبة (VAT)", if (curSettings?.vatEnabled == true) "مفعّلة (${curSettings.vatRatePercent}%)" else "معطّلة", if (curSettings?.vatInclusive == true) "شاملة السعر" else "مضافة على السعر"),
                        listOf("البيع بدون مخزون", if (curSettings?.allowOutOfStockSale == true) "مسموح مع تنبيه" else "ممنوع لحماية المخزون", "ضوابط نقطة البيع"),
                        listOf("عرض الورق الحراري", "${curSettings?.thermalWidthMm ?: 80}mm", "لطباعة الإيصالات الحرارية"),
                        listOf("النسخ اليومي السحابي", if (curSettings?.driveAutoBackupDaily == true) "مفعّل" else "معطّل", curSettings?.driveAccountEmail?.ifBlank { "لا يوجد حساب مرتبط" } ?: "")
                    ),
                    pdfTheme = theme
                )
                PdfPreviewState("تقرير إعدادات النشاط", "tajer_pro_settings_summary.pdf", file)
            }
        }
    }

    fun exportInvoicePdf(context: Context, invoiceId: Long, uri: Uri) {
        val act = activeActivity.value ?: return
        val theme = currentPdfTheme()
        viewModelScope.launch {
            runCatching {
                val (inv, lines) = repo.getInvoiceWithLines(invoiceId)
                if (inv == null) error("الفاتورة غير موجودة")
                PdfExportEngine.exportInvoicePdfToUri(context, uri, act, inv, lines, theme)
            }.onSuccess { emitToast("تم تصدير الفاتورة PDF بنجاح") }
                .onFailure { emitToast("فشل تصدير PDF: ${it.message}") }
        }
    }

    fun exportStatementPdf(context: Context, state: StatementDialogState, uri: Uri) {
        val act = activeActivity.value ?: return
        val theme = currentPdfTheme()
        viewModelScope.launch {
            runCatching {
                PdfExportEngine.exportStatementPdfToUri(
                    context, uri, act, state.account, state.fromMillis, state.toMillis, state.entries, state.openingBalance, theme
                )
            }.onSuccess { emitToast("تم تصدير كشف الحساب PDF بنجاح") }
                .onFailure { emitToast("فشل تصدير PDF: ${it.message}") }
        }
    }

    fun exportAccountStatementPdfDirect(context: Context, account: AccountEntity, uri: Uri) {
        val act = activeActivity.value ?: return
        val theme = currentPdfTheme()
        val toMillis = System.currentTimeMillis() + 86_400_000L
        viewModelScope.launch {
            runCatching {
                val statement = repo.buildStatementWithOpening(act.id, account.id, 0L, toMillis)
                PdfExportEngine.exportStatementPdfToUri(
                    context, uri, act, account, 0L, toMillis, statement.entries, statement.openingBalance, theme
                )
            }.onSuccess { emitToast("تم تصدير كشف حساب ${account.name} PDF بنجاح") }
                .onFailure { emitToast("فشل تصدير PDF: ${it.message}") }
        }
    }

    fun exportBarcodeLabelsPdf(context: Context, uri: Uri, selectedItems: List<ItemEntity>? = null) {
        val act = activeActivity.value ?: return
        viewModelScope.launch {
            runCatching {
                val items = selectedItems?.takeIf { it.isNotEmpty() } ?: repo.getAllItems(act.id)
                PdfExportEngine.exportBarcodeLabelsPdfToUri(context, uri, act, items)
            }.onSuccess { emitToast("تم توليد ملف ملصقات الباركود PDF بنجاح") }
                .onFailure { emitToast("فشل توليد الملصقات: ${it.message}") }
        }
    }

    fun exportReorderListPdf(context: Context, uri: Uri) {
        val act = activeActivity.value ?: return
        val theme = currentPdfTheme()
        viewModelScope.launch {
            runCatching {
                val low = lowStockItems.value
                if (low.isEmpty()) error("لا توجد أصناف منخفضة المخزون حالياً")
                PdfExportEngine.exportReorderListPdfToUri(context, uri, act, low, theme)
            }.onSuccess { emitToast("تم تصدير قائمة طلب الشراء PDF بنجاح") }
                .onFailure { emitToast("تعذر التصدير: ${it.message}") }
        }
    }

    fun exportBalancesPdf(context: Context, uri: Uri, partyFilter: String = "ALL") {
        val act = activeActivity.value ?: return
        val theme = currentPdfTheme()
        val progress = accountProgressMap.value
        val threshold = settings.value?.schoolPaymentThresholdPercent ?: 50.0
        viewModelScope.launch {
            runCatching {
                val accounts = repo.getAllAccounts(act.id)
                PdfExportEngine.exportAccountsBalancesPdfToUri(
                    context = context,
                    uri = uri,
                    activity = act,
                    accounts = accounts,
                    progressMap = progress,
                    thresholdPercent = threshold,
                    partyFilter = partyFilter,
                    pdfTheme = theme
                )
            }.onSuccess { emitToast("تم تصدير تقرير الأرصدة PDF بنجاح") }
                .onFailure { emitToast("فشل تصدير التقرير: ${it.message}") }
        }
    }

    fun exportExpiringItemsPdf(context: Context, uri: Uri) {
        val act = activeActivity.value ?: return
        val theme = currentPdfTheme()
        val alertDays = settings.value?.expiryAlertDays ?: 90
        viewModelScope.launch {
            runCatching {
                val items = expiringItems.value
                if (items.isEmpty()) error("لا توجد منتجات قريبة من انتهاء الصلاحية")
                PdfExportEngine.exportExpiringItemsPdfToUri(context, uri, act, items, alertDays, theme)
            }.onSuccess { emitToast("تم تصدير تقرير صلاحية المنتجات PDF بنجاح") }
                .onFailure { emitToast("تعذر التصدير: ${it.message}") }
        }
    }

    fun exportComprehensiveReportPdf(context: Context, uri: Uri) {
        val act = activeActivity.value ?: return
        val theme = currentPdfTheme()
        val period = reportPeriod.value
        val periodLabel = activePeriodLabel(period, reportCustomDateMillis.value, reportCustomFromMillis.value, reportCustomToMillis.value)
        val pl = profitLossSummary.value
        val expCats = expensesByCategory.value
        val invVal = inventoryValuation.value
        val progress = accountProgressMap.value
        val threshold = settings.value?.schoolPaymentThresholdPercent ?: 50.0
        val top = topSellingItems.value
        val expItems = expiringItems.value
        val alertDays = settings.value?.expiryAlertDays ?: 90
        val statements = financialStatements.value
        viewModelScope.launch {
            runCatching {
                val accounts = repo.getAllAccounts(act.id)
                PdfExportEngine.exportComprehensiveReportPdfToUri(
                    context = context,
                    uri = uri,
                    activity = act,
                    periodLabel = periodLabel,
                    profitLoss = pl,
                    expensesByCategory = expCats,
                    inventoryValuation = invVal,
                    accounts = accounts,
                    progressMap = progress,
                    thresholdPercent = threshold,
                    topItems = top,
                    expiringItems = expItems,
                    expiryAlertDays = alertDays,
                    financialStatements = statements,
                    pdfTheme = theme
                )
            }.onSuccess { emitToast("تم تصدير التقرير المالي الشامل PDF بنجاح") }
                .onFailure { emitToast("فشل تصدير التقرير الشامل: ${it.message}") }
        }
    }

    // --- Search & Pagination Controls ---
    fun setItemSearch(q: String) { _itemSearch.value = q }
    fun setItemFilter(f: String) { _itemFilter.value = f }
    fun loadMoreItems() { _itemLimit.update { it + 40 } }

    fun setAccountPartyTab(p: String) { _accountPartyTab.value = p }
    fun setAccountSearch(q: String) { _accountSearch.value = q }
    fun setAccountBalanceFilter(f: String) { _accountBalanceFilter.value = f }
    fun loadMoreAccounts() { _accountLimit.update { it + 40 } }

    fun setInvoiceSearch(q: String) { _invoiceSearch.value = q }
    fun setInvoiceFilter(f: String) { _invoiceFilter.value = f }
    fun loadMoreInvoices() { _invoiceLimit.update { it + 30 } }
    fun setVoucherSearch(q: String) { _voucherSearch.value = q }
    fun loadMoreVouchers() { _voucherLimit.update { it + 30 } }

    fun setSectionDatePeriod(period: ReportPeriod) { _sectionDatePeriod.value = period }
    fun setSectionCustomDate(epochMillis: Long) {
        _sectionCustomDateMillis.value = epochMillis
        _sectionDatePeriod.value = ReportPeriod.SPECIFIC_DATE
    }
    fun setSectionCustomRange(fromMillis: Long, toMillis: Long) {
        val s = minOf(fromMillis, toMillis)
        val e = maxOf(fromMillis, toMillis)
        _sectionCustomFromMillis.value = s
        _sectionCustomToMillis.value = e
        _sectionDatePeriod.value = ReportPeriod.CUSTOM_RANGE
    }

    fun setExpenseSearch(q: String) { _expenseSearch.value = q }
    fun setExpenseCategory(c: String) { _expenseCategory.value = c }
    fun loadMoreExpenses() { _expenseLimit.update { it + 40 } }

    fun setReportPeriod(period: ReportPeriod) { _reportPeriod.value = period }
    fun setReportCustomDate(epochMillis: Long) {
        _reportCustomDateMillis.value = epochMillis
        _reportPeriod.value = ReportPeriod.SPECIFIC_DATE
    }
    fun setReportCustomRange(fromMillis: Long, toMillis: Long) {
        val s = minOf(fromMillis, toMillis)
        val e = maxOf(fromMillis, toMillis)
        _reportCustomFromMillis.value = s
        _reportCustomToMillis.value = e
        _reportPeriod.value = ReportPeriod.CUSTOM_RANGE
    }

    fun refreshAllActivitiesSummary() {
        viewModelScope.launch { _allActivitiesSummary.value = repo.getAllActivitiesSummary() }
    }

    // --- POS Operations ---
    private fun resolveUnitPrice(item: ItemEntity, invoiceType: String, account: AccountEntity?, useSecondary: Boolean): Double {
        val base = when (invoiceType) {
            InvoiceType.PURCHASE, InvoiceType.SPOILAGE -> item.purchasePrice
            else -> {
                if (account?.tier == AccountTier.WHOLESALE && item.wholesalePrice > 0.0) item.wholesalePrice
                else item.sellingPrice
            }
        }
        val factor = if (useSecondary && item.unitConversionFactor > 1.0) item.unitConversionFactor else 1.0
        return MoneyMath.multiply(base, factor)
    }

    fun setPosInvoiceType(type: String) {
        _posDraft.update {
            it.copy(
                invoiceType = type,
                selectedAccount = null,
                isQuotation = if (type != InvoiceType.SALE) false else it.isQuotation,
                paymentMethod = if (type == InvoiceType.SPOILAGE) PaymentMethod.CASH else it.paymentMethod,
                cart = emptyList()
            )
        }
    }

    fun setPosAccount(account: AccountEntity?) {
        _posDraft.update { state ->
            val updatedCart = if (state.invoiceType == InvoiceType.SALE) {
                state.cart.map { line ->
                    line.copy(unitPrice = resolveUnitPrice(line.item, state.invoiceType, account, line.useSecondaryUnit))
                }
            } else state.cart
            state.copy(selectedAccount = account, cart = updatedCart)
        }
    }

    fun setPosPaymentMethod(method: String) { _posDraft.update { it.copy(paymentMethod = method) } }
    fun setPosDiscount(discount: Double) { _posDraft.update { it.copy(discount = discount.coerceAtLeast(0.0)) } }
    fun setPosPaidInput(input: String) { _posDraft.update { it.copy(paidAmountInput = input) } }
    fun setPosCashReceivedInput(input: String) { _posDraft.update { it.copy(cashReceivedInput = input) } }
    fun setPosNotes(notes: String) { _posDraft.update { it.copy(notes = notes) } }
    fun setPosQuotation(isQuotation: Boolean) { _posDraft.update { it.copy(isQuotation = isQuotation) } }

    fun setPosPaymentCurrency(symbol: String, customRate: Double? = null) {
        val baseSym = activeActivity.value?.currencySymbol ?: CurrencyCatalog.DEFAULT_BASE_CURRENCY
        val cleanSym = symbol.trim().ifEmpty { baseSym }
        val isBase = cleanSym.equals(baseSym, ignoreCase = true)
        val matchedRate = customRate?.takeIf { it > 0.0 }
            ?: activeCurrencies.value.firstOrNull { it.symbol.equals(cleanSym, ignoreCase = true) }?.rateToBase?.takeIf { it > 0.0 }
            ?: 1.0
        _posDraft.update {
            it.copy(
                paymentCurrency = if (isBase) "" else cleanSym,
                exchangeRateToBase = if (isBase) 1.0 else MoneyMath.round4(matchedRate)
            )
        }
    }

    fun addItemToCart(item: ItemEntity) {
        if (isReadOnly.value) {
            openSubscriptionExpiredDialog()
            return
        }
        _posDraft.update { state ->
            val defaultPrice = resolveUnitPrice(item, state.invoiceType, state.selectedAccount, useSecondary = false)
            val existingIdx = state.cart.indexOfFirst { it.item.id == item.id && !it.useSecondaryUnit }
            val updatedCart = if (existingIdx >= 0) {
                state.cart.mapIndexed { idx, line ->
                    if (idx == existingIdx) line.copy(quantity = MoneyMath.round3(line.quantity + 1.0)) else line
                }
            } else {
                state.cart + CartLine(
                    item = item,
                    quantity = 1.0,
                    unitPrice = defaultPrice,
                    unit = item.unit,
                    useSecondaryUnit = false
                )
            }
            state.copy(cart = updatedCart)
        }
    }

    fun toggleCartLineUnit(index: Int) {
        if (isReadOnly.value) {
            openSubscriptionExpiredDialog()
            return
        }
        _posDraft.update { state ->
            if (index !in state.cart.indices) return@update state
            val line = state.cart[index]
            if (line.item.secondaryUnit.isBlank() || line.item.unitConversionFactor <= 1.0) return@update state
            val nextSec = !line.useSecondaryUnit
            val nextUnit = if (nextSec) line.item.secondaryUnit else line.item.unit
            val nextPrice = resolveUnitPrice(line.item, state.invoiceType, state.selectedAccount, nextSec)
            state.copy(
                cart = state.cart.mapIndexed { i, l ->
                    if (i == index) l.copy(useSecondaryUnit = nextSec, unit = nextUnit, unitPrice = nextPrice) else l
                }
            )
        }
    }

    fun updateCartLine(index: Int, quantity: Double, unitPrice: Double, discount: Double) {
        if (isReadOnly.value) {
            openSubscriptionExpiredDialog()
            return
        }
        _posDraft.update { state ->
            if (index !in state.cart.indices) return@update state
            if (quantity <= 0.0) {
                state.copy(cart = state.cart.filterIndexed { i, _ -> i != index })
            } else {
                state.copy(
                    cart = state.cart.mapIndexed { i, line ->
                        if (i == index) {
                            line.copy(
                                quantity = MoneyMath.round3(quantity),
                                unitPrice = MoneyMath.round2(unitPrice.coerceAtLeast(0.0)),
                                discount = MoneyMath.round2(discount.coerceAtLeast(0.0))
                            )
                        } else line
                    }
                )
            }
        }
    }

    fun removeCartLine(index: Int) {
        if (isReadOnly.value) {
            openSubscriptionExpiredDialog()
            return
        }
        _posDraft.update { state ->
            state.copy(cart = state.cart.filterIndexed { i, _ -> i != index })
        }
    }

    fun resetPosDraft() {
        val s = settings.value
        _posDraft.value = PosDraftState(
            vatEnabled = s?.vatEnabled ?: false,
            vatRatePercent = s?.vatRatePercent ?: 15.0,
            vatInclusive = s?.vatInclusive ?: true
        )
    }

    fun cancelEditInvoice() {
        resetPosDraft()
        emitToast("تم إلغاء وضع تعديل الفاتورة")
    }

    fun loadInvoiceForEdit(invoiceId: Long, onLoaded: () -> Unit = {}) {
        val actId = activeActivity.value?.id ?: return
        val s = settings.value
        viewModelScope.launch {
            if (isReadOnly.value) return@launch
            val (inv, lines) = repo.getInvoiceWithLines(invoiceId)
            if (inv == null || inv.activityId != actId) {
                emitToast("تعذر العثور على الفاتورة")
                return@launch
            }
            if (inv.status == DocumentStatus.CANCELLED) {
                emitToast("لا يمكن تعديل فاتورة ملغاة")
                return@launch
            }
            if (inv.isReturn) {
                emitToast("لا يمكن تعديل إشعار مرتجع")
                return@launch
            }
            if (s != null && s.closedBeforeMillis > 0L && inv.createdAt <= s.closedBeforeMillis && inv.status != DocumentStatus.QUOTATION) {
                emitToast("الفاتورة ضمن فترة مالية مقفلة ولا يمكن تعديلها")
                return@launch
            }
            val itemMap = repo.getAllItems(actId).associateBy { it.id }
            val acc = inv.accountId?.let { id -> repo.getAllAccounts(actId).firstOrNull { it.id == id } }
            val cartLines = lines.map { line ->
                val item = itemMap[line.itemId] ?: ItemEntity(
                    id = line.itemId,
                    activityId = actId,
                    name = line.itemNameSnapshot,
                    unit = line.unitSnapshot,
                    purchasePrice = line.costAtSale,
                    sellingPrice = line.unitPrice,
                    isService = line.isServiceSnapshot,
                    unitConversionFactor = line.conversionFactor
                )
                val useSec = line.conversionFactor > 1.0 && item.unitConversionFactor > 1.0
                CartLine(
                    item = item,
                    quantity = line.quantity,
                    unitPrice = line.unitPrice,
                    unit = line.unitSnapshot,
                    discount = line.discount,
                    useSecondaryUnit = useSec
                )
            }
            val wasVatIncl = if (inv.vatAmount > 0.005) {
                kotlin.math.abs((inv.subtotal - inv.discount) - inv.totalAmount) <= 0.05
            } else {
                s?.vatInclusive ?: true
            }
            val rateToBase = inv.exchangeRateToBase.takeIf { it > 0.0 } ?: 1.0
            val paidInputStr = when {
                inv.paymentMethod != PaymentMethod.PARTIAL -> ""
                rateToBase != 1.0 && inv.foreignPaidAmount > 0.0 -> MoneyMath.formatPlainNumber(inv.foreignPaidAmount).replace(",", "")
                else -> MoneyMath.formatPlainNumber(inv.paidAmount).replace(",", "")
            }
            val cashRecStr = if (inv.cashReceived > 0.005) {
                MoneyMath.formatPlainNumber(inv.cashReceived).replace(",", "")
            } else ""
            _posDraft.value = PosDraftState(
                editingInvoiceId = inv.id,
                editingInvoiceNumber = inv.invoiceNumber,
                invoiceType = inv.invoiceType,
                selectedAccount = acc,
                paymentMethod = inv.paymentMethod,
                discount = inv.discount,
                paidAmountInput = paidInputStr,
                cashReceivedInput = cashRecStr,
                notes = inv.notes,
                isQuotation = inv.status == DocumentStatus.QUOTATION,
                vatEnabled = inv.vatAmount > 0.005 || (s?.vatEnabled ?: false),
                vatRatePercent = s?.vatRatePercent ?: 15.0,
                vatInclusive = wasVatIncl,
                cart = cartLines,
                paymentCurrency = inv.paymentCurrency,
                exchangeRateToBase = rateToBase
            )
            emitToast("تم تحميل ${inv.invoiceNumber} للتعديل أو إضافة أصناف")
            onLoaded()
        }
    }

    fun dismissGuardAlert() { _posGuardAlert.value = null }

    fun submitPosInvoice(bypassGuards: Boolean = false) {
        val act = activeActivity.value ?: return
        val draft = _posDraft.value
        val s = settings.value
        if (draft.cart.isEmpty()) {
            emitToast("أضف صنفاً واحداً على الأقل")
            return
        }
        if (!draft.isQuotation &&
            draft.invoiceType != InvoiceType.SPOILAGE &&
            draft.paymentMethod != PaymentMethod.CASH &&
            draft.paymentMethod != PaymentMethod.CARD_BANK &&
            draft.selectedAccount == null
        ) {
            emitToast("يرجى اختيار الحساب للآجل أو الدفع الجزئي")
            return
        }

        val isForeign = draft.paymentCurrency.isNotBlank() &&
            !draft.paymentCurrency.equals(act.currencySymbol, ignoreCase = true) &&
            draft.exchangeRateToBase > 0.0
        val effectiveRate = if (isForeign) draft.exchangeRateToBase else 1.0
        val effectiveCurrency = if (isForeign) draft.paymentCurrency else act.currencySymbol

        val paidInForeignInput = if (draft.paymentMethod == PaymentMethod.PARTIAL) {
            draft.paidAmountInput.toDoubleOrNull() ?: 0.0
        } else null

        val paidBase = when {
            draft.isQuotation -> 0.0
            draft.paymentMethod == PaymentMethod.CASH || draft.paymentMethod == PaymentMethod.CARD_BANK -> draft.total
            draft.paymentMethod == PaymentMethod.CREDIT -> 0.0
            isForeign -> MoneyMath.convertForeignToBase(paidInForeignInput ?: 0.0, effectiveRate).coerceIn(0.0, draft.total)
            else -> MoneyMath.round2((paidInForeignInput ?: 0.0).coerceIn(0.0, draft.total))
        }
        val foreignPaidExact: Double? = when {
            !isForeign -> null
            draft.isQuotation || draft.invoiceType == InvoiceType.SPOILAGE -> 0.0
            draft.paymentMethod == PaymentMethod.CASH || draft.paymentMethod == PaymentMethod.CARD_BANK -> draft.totalInSelectedCurrency
            draft.paymentMethod == PaymentMethod.CREDIT -> 0.0
            else -> MoneyMath.round2((paidInForeignInput ?: 0.0).coerceAtLeast(0.0))
        }
        val remaining = MoneyMath.subtract(draft.total, paidBase).coerceAtLeast(0.0)

        if (!draft.isQuotation && draft.invoiceType == InvoiceType.SALE) {
            val stockIssues = buildList {
                val groupedByItem = draft.cart
                    .filter { !it.item.isService }
                    .groupBy { it.item.id }
                groupedByItem.values.forEach { linesForItem ->
                    val item = linesForItem.first().item
                    val neededBase = linesForItem.sumOf { it.quantity * it.conversionFactor }
                    if (item.stockQuantity <= 0.0001 || neededBase > item.stockQuantity + 0.0001) {
                        val availStr = MoneyMath.formatQty(item.stockQuantity.coerceAtLeast(0.0))
                        val needStr = MoneyMath.formatQty(neededBase)
                        add("• ${item.name}: المتوفر ($availStr ${item.unit}) — المطلوب ($needStr ${item.unit})")
                    }
                }
            }
            if (stockIssues.isNotEmpty()) {
                val issueText = stockIssues.joinToString("\n")
                if (s?.allowOutOfStockSale != true) {
                    _posGuardAlert.value = PosGuardAlert(
                        title = "تنبيه نفاد المخزون — البيع غير مسموح",
                        message = "لا توجد كمية كافية في المخزن للأصناف التالية:\n\n$issueText\n\nالبيع بدون كمية متوفرة معطّل حالياً من الإعدادات لحماية المخزون.",
                        requiresPin = false,
                        allowBypass = false,
                        isOutOfStockBlock = true
                    )
                    return
                } else if (!bypassGuards) {
                    _posGuardAlert.value = PosGuardAlert(
                        title = "تنبيه قبل قطع الفاتورة — نفاد كمية",
                        message = "الأصناف التالية غير متوفرة بالكمية الكافية في المخزن:\n\n$issueText\n\nهل تريد السماح ببيعها وإصدار الفاتورة على أي حال؟",
                        requiresPin = false,
                        allowBypass = true,
                        isOutOfStockBlock = false
                    )
                    return
                }
            }
        }

        if (!bypassGuards && !draft.isQuotation && draft.invoiceType == InvoiceType.SALE) {
            if (s?.preventBelowCostSale == true) {
                val belowCost = draft.cart.firstOrNull { line ->
                    val costInUnit = MoneyMath.multiply(line.item.purchasePrice, line.conversionFactor)
                    !line.item.isService && costInUnit > 0.0 && (line.lineTotal / line.quantity.coerceAtLeast(0.001)) < costInUnit
                }
                if (belowCost != null) {
                    _posGuardAlert.value = PosGuardAlert(
                        title = "تنبيه بيع بأقل من التكلفة",
                        message = "سعر بيع (${belowCost.item.name}) أقل من سعر التكلفة! هل تريد المتابعة على أي حال؟",
                        requiresPin = !isAdmin.value
                    )
                    return
                }
            }
            if (s?.enableProfitMarginCheck == true && s.minProfitMarginPercent > 0.0) {
                val minMarginPct = s.minProfitMarginPercent.coerceAtLeast(0.0)
                val lowMarginLine = draft.cart.firstOrNull { line ->
                    val costInUnit = MoneyMath.multiply(line.item.purchasePrice, line.conversionFactor)
                    val minAllowedUnit = MoneyMath.round2(costInUnit * (1.0 + minMarginPct / 100.0))
                    val effectiveUnit = line.lineTotal / line.quantity.coerceAtLeast(0.001)
                    !line.item.isService && costInUnit > 0.0 && effectiveUnit + 0.005 < minAllowedUnit
                }
                if (lowMarginLine != null) {
                    val costInUnit = MoneyMath.multiply(lowMarginLine.item.purchasePrice, lowMarginLine.conversionFactor)
                    val minAllowedUnit = MoneyMath.round2(costInUnit * (1.0 + minMarginPct / 100.0))
                    _posGuardAlert.value = PosGuardAlert(
                        title = "انخفاض هامش الربح المسموح (${MoneyMath.formatQty(minMarginPct)}%)",
                        message = "سعر بيع (${lowMarginLine.item.name}) أقل من الحد الأدنى المطلوب (${MoneyMath.formatMoney(minAllowedUnit, act.currencySymbol)}). هل تريد الاعتماد؟",
                        requiresPin = !isAdmin.value
                    )
                    return
                }
            }
            if (draft.selectedAccount != null && remaining > 0.005) {
                val behavior = customerBehaviorMap.value[draft.selectedAccount.id]
                if (behavior?.tier == CustomerBehaviorTier.BLOCKED_CREDIT) {
                    _posGuardAlert.value = PosGuardAlert(
                        title = "عميل محظور آجل (${behavior.tier.starsLabel})",
                        message = "الحساب (${draft.selectedAccount.name}) مصنف ضمن فئة (${behavior.tier.titleAr}) ولا يُسمح له بالبيع الآجل أو الجزئي. يرجى التحصيل نقداً أو اعتماد المدير.",
                        requiresPin = !isAdmin.value,
                        allowBypass = isAdmin.value
                    )
                    return
                }
            }
            if (s?.enforceCreditLimit == true && draft.selectedAccount != null && draft.selectedAccount.creditLimit > 0.0 && remaining > 0.005) {
                val projected = MoneyMath.add(draft.selectedAccount.balance, remaining)
                if (projected > draft.selectedAccount.creditLimit) {
                    _posGuardAlert.value = PosGuardAlert(
                        title = "تجاوز الحد الائتماني",
                        message = "الرصيد الجديد (${MoneyMath.formatMoney(projected, act.currencySymbol)}) يتجاوز حد الائتمان المسموح (${MoneyMath.formatMoney(draft.selectedAccount.creditLimit, act.currencySymbol)}).",
                        requiresPin = !isAdmin.value
                    )
                    return
                }
            }
        }

        val cashRecBase = if (draft.paymentMethod == PaymentMethod.CASH) {
            val rawInput = draft.cashReceivedInput.toDoubleOrNull()
            when {
                rawInput == null -> paidBase
                isForeign -> MoneyMath.convertForeignToBase(rawInput, effectiveRate)
                else -> rawInput
            }
        } else 0.0

        viewModelScope.launch {
            if (isReadOnly.value) return@launch
            val accountName = draft.selectedAccount?.name ?: when (draft.invoiceType) {
                InvoiceType.PURCHASE -> "مورد نقدي"
                InvoiceType.SPOILAGE -> "تسجيل تالف / هالك"
                else -> "عميل نقدي"
            }
            val lines = draft.cart.map { c ->
                InvoiceLineEntity(
                    activityId = act.id,
                    invoiceId = 0L,
                    itemId = c.item.id,
                    itemNameSnapshot = c.item.name,
                    unitSnapshot = c.unit,
                    conversionFactor = c.conversionFactor,
                    quantity = c.quantity,
                    unitPrice = c.unitPrice,
                    costAtSale = c.item.purchasePrice,
                    discount = c.discount,
                    lineTotal = c.lineTotal,
                    isServiceSnapshot = c.item.isService
                )
            }
            val editId = draft.editingInvoiceId
            if (editId != null) {
                val (ok, msg) = repo.updatePostedInvoice(
                    activityId = act.id,
                    existingInvoiceId = editId,
                    invoiceType = draft.invoiceType,
                    accountId = draft.selectedAccount?.id,
                    accountNameSnapshot = accountName,
                    paymentMethod = draft.paymentMethod,
                    discount = draft.discount,
                    vatAmount = draft.vatAmount,
                    vatInclusive = draft.vatInclusive,
                    paidAmount = paidBase,
                    cashReceived = cashRecBase,
                    isQuotation = draft.isQuotation,
                    notes = draft.notes,
                    lines = lines,
                    paymentCurrency = effectiveCurrency,
                    exchangeRateToBase = effectiveRate,
                    foreignPaidAmountInput = foreignPaidExact
                )
                if (ok) {
                    resetPosDraft()
                    val (savedInv, savedLines) = repo.getInvoiceWithLines(editId)
                    if (savedInv != null) {
                        _receiptDialog.value = InvoiceReceiptDialogState(savedInv, savedLines)
                    }
                }
                emitToast(msg)
            } else {
                val invoiceId = repo.postInvoice(
                    activityId = act.id,
                    invoiceType = draft.invoiceType,
                    accountId = draft.selectedAccount?.id,
                    accountNameSnapshot = accountName,
                    paymentMethod = draft.paymentMethod,
                    discount = draft.discount,
                    vatAmount = draft.vatAmount,
                    vatInclusive = draft.vatInclusive,
                    paidAmount = paidBase,
                    cashReceived = cashRecBase,
                    isQuotation = draft.isQuotation,
                    isReturn = false,
                    parentInvoiceId = null,
                    notes = draft.notes,
                    lines = lines,
                    paymentCurrency = effectiveCurrency,
                    exchangeRateToBase = effectiveRate,
                    foreignPaidAmountInput = foreignPaidExact
                )
                resetPosDraft()
                val (savedInv, savedLines) = repo.getInvoiceWithLines(invoiceId)
                if (savedInv != null) {
                    _receiptDialog.value = InvoiceReceiptDialogState(savedInv, savedLines)
                }
                emitToast(if (draft.isQuotation) "تم حفظ عرض السعر" else "تم اعتماد الفاتورة بنجاح")
            }
        }
    }

    // --- Hold / Park Carts ---
    fun holdCurrentCart(labelInput: String) {
        val actId = activeActivity.value?.id ?: return
        val draft = _posDraft.value
        if (draft.cart.isEmpty()) {
            emitToast("السلة فارغة لا يمكن تعليقها")
            return
        }
        viewModelScope.launch {
            if (isReadOnly.value) return@launch
            val arr = JSONArray()
            draft.cart.forEach { c ->
                arr.put(JSONObject().apply {
                    put("itemId", c.item.id)
                    put("quantity", c.quantity)
                    put("unitPrice", c.unitPrice)
                    put("unit", c.unit)
                    put("discount", c.discount)
                    put("useSecondaryUnit", c.useSecondaryUnit)
                })
            }
            val label = labelInput.trim().ifEmpty { draft.selectedAccount?.name ?: "فاتورة معلقة ${MoneyMath.formatDateTime(System.currentTimeMillis())}" }
            repo.saveHeldCart(
                HeldCartEntity(
                    activityId = actId,
                    label = label,
                    accountId = draft.selectedAccount?.id,
                    accountName = draft.selectedAccount?.name ?: "عميل نقدي",
                    cartJson = arr.toString()
                )
            )
            resetPosDraft()
            emitToast("تم تعليق الفاتورة بنجاح")
        }
    }

    fun resumeHeldCart(held: HeldCartEntity) {
        val actId = activeActivity.value?.id ?: return
        viewModelScope.launch {
            if (isReadOnly.value) return@launch
            val itemMap = repo.getAllItems(actId).associateBy { it.id }
            val account = held.accountId?.let { id -> allAccountsForPicker.value.firstOrNull { it.id == id } }
            val arr = JSONArray(held.cartJson)
            val lines = mutableListOf<CartLine>()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val item = itemMap[o.getLong("itemId")] ?: continue
                lines.add(
                    CartLine(
                        item = item,
                        quantity = o.optDouble("quantity", 1.0),
                        unitPrice = o.optDouble("unitPrice", item.sellingPrice),
                        unit = o.optString("unit", item.unit),
                        discount = o.optDouble("discount", 0.0),
                        useSecondaryUnit = o.optBoolean("useSecondaryUnit", false)
                    )
                )
            }
            _posDraft.update { it.copy(selectedAccount = account, cart = lines, isQuotation = false) }
            repo.deleteHeldCart(held.id, actId)
            emitToast("تم استرجاع الفاتورة المعلقة (${held.label})")
        }
    }

    fun deleteHeldCart(id: Long) {
        val actId = activeActivity.value?.id ?: return
        viewModelScope.launch {
            if (isReadOnly.value) return@launch
            repo.deleteHeldCart(id, actId)
        }
    }

    fun convertQuotation(quotationId: Long) {
        val actId = activeActivity.value?.id ?: return
        viewModelScope.launch {
            if (isReadOnly.value) return@launch
            val newId = repo.convertQuotationToInvoice(actId, quotationId)
            if (newId != null) {
                emitToast("تم تحويل عرض السعر إلى فاتورة بيع معتمدة")
                openInvoiceReceipt(newId)
            } else {
                emitToast("تعذر تحويل عرض السعر")
            }
        }
    }

    fun openReturnDialogForInvoice(invoiceId: Long) {
        viewModelScope.launch {
            if (isReadOnly.value) return@launch
            val (inv, lines) = repo.getInvoiceWithLines(invoiceId)
            if (inv != null && lines.isNotEmpty()) {
                _returnDialog.value = ReturnInvoiceDialogState(inv, lines)
            } else {
                emitToast("تعذر تحميل بنود الفاتورة للإرجاع")
            }
        }
    }

    fun dismissReturnDialog() { _returnDialog.value = null }

    fun submitPartialReturn(
        parentInvoice: InvoiceEntity,
        selectedLines: List<Pair<InvoiceLineEntity, Double>>,
        paymentMethod: String,
        notes: String
    ) {
        val actId = activeActivity.value?.id ?: return
        val valid = selectedLines.filter { it.second > 0.0001 }
        if (valid.isEmpty()) {
            emitToast("حدد كمية صنف واحد على الأقل للإرجاع")
            return
        }
        viewModelScope.launch {
            if (isReadOnly.value) return@launch
            val draftLines = valid.map { (orig, retQty) ->
                val clampedQty = retQty.coerceIn(0.0, orig.quantity)
                orig.copy(
                    id = 0L,
                    invoiceId = 0L,
                    quantity = MoneyMath.round3(clampedQty),
                    discount = 0.0,
                    lineTotal = MoneyMath.multiply(clampedQty, orig.unitPrice)
                )
            }
            val returnSubtotal = MoneyMath.round2(draftLines.sumOf { it.lineTotal })
            val wasInclusive = if (parentInvoice.vatAmount > 0.005) {
                kotlin.math.abs((parentInvoice.subtotal - parentInvoice.discount) - parentInvoice.totalAmount) <= 0.05
            } else {
                true
            }
            val ratio = if (parentInvoice.subtotal > 0.005) {
                (returnSubtotal / parentInvoice.subtotal).coerceIn(0.0, 1.0)
            } else 0.0
            val proratedVat = MoneyMath.round2(parentInvoice.vatAmount * ratio)
            val totalReturn = MoneyMath.computeTotalWithVat(returnSubtotal, proratedVat, wasInclusive)
            val paid = if (paymentMethod == PaymentMethod.CASH || paymentMethod == PaymentMethod.CARD_BANK) totalReturn else 0.0
            val retId = repo.postInvoice(
                activityId = actId,
                invoiceType = parentInvoice.invoiceType,
                accountId = parentInvoice.accountId,
                accountNameSnapshot = parentInvoice.accountNameSnapshot,
                paymentMethod = paymentMethod,
                discount = 0.0,
                vatAmount = proratedVat,
                vatInclusive = wasInclusive,
                paidAmount = paid,
                cashReceived = 0.0,
                isQuotation = false,
                isReturn = true,
                parentInvoiceId = parentInvoice.id,
                notes = notes.ifBlank { "مرتجع على الفاتورة ${parentInvoice.invoiceNumber}" },
                lines = draftLines
            )
            _returnDialog.value = null
            emitToast("تم اعتماد إشعار المرتجع وتعديل المخزون والرصيد")
            openInvoiceReceipt(retId)
        }
    }

    fun openInvoiceReceipt(invoiceId: Long) {
        viewModelScope.launch {
            val (inv, lines) = repo.getInvoiceWithLines(invoiceId)
            if (inv != null) {
                _receiptDialog.value = InvoiceReceiptDialogState(inv, lines)
            }
        }
    }

    fun dismissInvoiceReceipt() { _receiptDialog.value = null }

    fun cancelInvoice(invoiceId: Long, reason: String) {
        val actId = activeActivity.value?.id ?: return
        if (reason.trim().isEmpty()) {
            emitToast("يجب كتابة سبب الإلغاء")
            return
        }
        viewModelScope.launch {
            if (isReadOnly.value) return@launch
            val (_, msg) = repo.cancelInvoice(actId, invoiceId, reason)
            emitToast(msg)
        }
    }

    // --- Items, Stocktaking, Accounts, Vouchers, Expenses ---
    fun saveItem(item: ItemEntity) {
        val actId = activeActivity.value?.id ?: return
        viewModelScope.launch {
            if (isReadOnly.value) return@launch
            repo.upsertItem(item.copy(activityId = actId))
            emitToast("تم حفظ الصنف")
        }
    }

    fun toggleItemFavorite(item: ItemEntity) {
        viewModelScope.launch {
            if (isReadOnly.value) return@launch
            repo.upsertItem(item.copy(isFavorite = !item.isFavorite))
        }
    }

    fun submitStocktaking(adjustments: List<Pair<Long, Double>>, notes: String) {
        val actId = activeActivity.value?.id ?: return
        viewModelScope.launch {
            if (isReadOnly.value) return@launch
            val adjusted = repo.applyStocktaking(actId, adjustments, notes)
            emitToast(if (adjusted > 0) "تمت تسوية الجرد لـ $adjusted صنف" else "المخزون مطابق للعد الفعلي")
        }
    }

    fun saveAccount(account: AccountEntity) {
        val actId = activeActivity.value?.id ?: return
        viewModelScope.launch {
            if (isReadOnly.value) return@launch
            repo.upsertAccount(account.copy(activityId = actId))
            emitToast("تم حفظ الحساب")
        }
    }

    fun postBatchSchoolFee(groupTag: String, feeItem: ItemEntity, notes: String) {
        val actId = activeActivity.value?.id ?: return
        viewModelScope.launch {
            if (isReadOnly.value) return@launch
            val students = if (groupTag == "ALL") {
                allAccountsForPicker.value.filter { it.partyType == PartyType.CUSTOMER }
            } else {
                repo.getCustomersByGroup(actId, groupTag)
            }
            if (students.isEmpty()) {
                emitToast("لا يوجد طلاب/عملاء ضمن المجموعة المحددة")
                return@launch
            }
            val count = repo.postBatchSchoolFee(actId, students, feeItem, notes)
            emitToast("تم قيد (${feeItem.name}) لـ $count طالب/عميل بنجاح")
        }
    }

    fun createVoucher(
        voucherType: String,
        account: AccountEntity,
        amount: Double,
        paymentChannel: String,
        notes: String,
        paymentCurrency: String = "",
        exchangeRateToBase: Double = 1.0,
        foreignAmountInput: Double? = null,
        settledBaseAmount: Double? = null
    ) {
        val actId = activeActivity.value?.id ?: return
        val effectiveInput = foreignAmountInput ?: amount
        if (effectiveInput <= 0.0) {
            emitToast("أدخل مبلغاً صحيحاً أكبر من الصفر")
            return
        }
        viewModelScope.launch {
            if (isReadOnly.value) return@launch
            repo.postVoucher(
                activityId = actId,
                voucherType = voucherType,
                accountId = account.id,
                amount = amount,
                paymentChannel = paymentChannel,
                notes = notes,
                paymentCurrency = paymentCurrency,
                exchangeRateToBase = exchangeRateToBase,
                foreignAmountInput = foreignAmountInput,
                settledBaseAmount = settledBaseAmount
            )
            emitToast("تم اعتماد السند وتحديث الرصيد")
        }
    }

    fun cancelVoucher(voucherId: Long, reason: String) {
        val actId = activeActivity.value?.id ?: return
        if (reason.trim().isEmpty()) {
            emitToast("يجب كتابة سبب الإلغاء")
            return
        }
        viewModelScope.launch {
            if (isReadOnly.value) return@launch
            val (_, msg) = repo.cancelVoucher(actId, voucherId, reason)
            emitToast(msg)
        }
    }

    fun openStatementOfAccount(account: AccountEntity, fromMillis: Long, toMillis: Long) {
        val actId = activeActivity.value?.id ?: return
        viewModelScope.launch {
            val result = repo.buildStatementWithOpening(actId, account.id, fromMillis, toMillis)
            _statementDialog.value = StatementDialogState(
                account = account,
                fromMillis = fromMillis,
                toMillis = toMillis,
                entries = result.entries,
                openingBalance = result.openingBalance
            )
        }
    }

    fun dismissStatementDialog() { _statementDialog.value = null }

    fun addExpense(
        category: String,
        description: String,
        amount: Double,
        attachmentUri: String = "",
        currencySymbol: String = "",
        exchangeRateToBase: Double = 1.0
    ) {
        val act = activeActivity.value ?: return
        if (amount <= 0.0) {
            emitToast("أدخل مبلغاً صحيحاً")
            return
        }
        val isForeign = currencySymbol.isNotBlank() &&
            !currencySymbol.equals(act.currencySymbol, ignoreCase = true) &&
            exchangeRateToBase > 0.0
        val cleanCurrency = if (isForeign) currencySymbol.trim() else act.currencySymbol
        val cleanRate = if (isForeign) MoneyMath.round4(exchangeRateToBase) else 1.0
        val baseAmount = if (isForeign) MoneyMath.convertForeignToBase(amount, cleanRate) else MoneyMath.round2(amount)
        val foreignAmt = if (isForeign) MoneyMath.round2(amount) else baseAmount
        viewModelScope.launch {
            if (isReadOnly.value) return@launch
            repo.insertExpense(
                ExpenseEntity(
                    activityId = act.id,
                    category = category.ifBlank { "عامة" },
                    description = description.ifBlank { category },
                    amount = baseAmount,
                    attachmentUri = attachmentUri,
                    currencySymbol = cleanCurrency,
                    exchangeRateToBase = cleanRate,
                    foreignAmount = foreignAmt
                )
            )
            emitToast("تم تسجيل المصروف")
        }
    }

    fun deleteExpense(id: Long) {
        val actId = activeActivity.value?.id ?: return
        viewModelScope.launch {
            if (isReadOnly.value) return@launch
            repo.deleteExpense(id, actId)
            emitToast("تم حذف المصروف")
        }
    }

    fun addRecurringExpense(category: String, description: String, amount: Double) {
        val actId = activeActivity.value?.id ?: return
        if (amount <= 0.0) return
        viewModelScope.launch {
            if (isReadOnly.value) return@launch
            repo.upsertRecurringExpense(
                RecurringExpenseEntity(
                    activityId = actId,
                    category = category.ifBlank { "عامة" },
                    description = description.ifBlank { category },
                    amount = MoneyMath.round2(amount)
                )
            )
            emitToast("تم حفظ قالب المصروف المتكرر")
        }
    }

    fun logRecurringExpenseNow(rec: RecurringExpenseEntity) {
        val actId = activeActivity.value?.id ?: return
        val now = System.currentTimeMillis()
        viewModelScope.launch {
            if (isReadOnly.value) return@launch
            repo.insertExpense(
                ExpenseEntity(
                    activityId = actId,
                    category = rec.category,
                    description = rec.description,
                    amount = rec.amount,
                    incurredAt = now
                )
            )
            repo.upsertRecurringExpense(rec.copy(lastLoggedAt = now))
            emitToast("تم تسجيل المصروف المتكرر (${rec.description})")
        }
    }

    fun deleteRecurringExpense(id: Long) {
        val actId = activeActivity.value?.id ?: return
        viewModelScope.launch {
            if (isReadOnly.value) return@launch
            repo.deleteRecurringExpense(id, actId)
        }
    }

    fun addOwnerDrawing(
        partnerName: String,
        amount: Double,
        notes: String,
        currencySymbol: String = "",
        exchangeRateToBase: Double = 1.0
    ) {
        val act = activeActivity.value ?: return
        if (amount <= 0.0) {
            emitToast("أدخل مبلغاً صحيحاً")
            return
        }
        val isForeign = currencySymbol.isNotBlank() &&
            !currencySymbol.equals(act.currencySymbol, ignoreCase = true) &&
            exchangeRateToBase > 0.0
        val cleanCurrency = if (isForeign) currencySymbol.trim() else act.currencySymbol
        val cleanRate = if (isForeign) MoneyMath.round4(exchangeRateToBase) else 1.0
        val baseAmount = if (isForeign) MoneyMath.convertForeignToBase(amount, cleanRate) else MoneyMath.round2(amount)
        val foreignAmt = if (isForeign) MoneyMath.round2(amount) else baseAmount
        viewModelScope.launch {
            if (isReadOnly.value) return@launch
            repo.addOwnerDrawing(
                OwnerDrawingEntity(
                    activityId = act.id,
                    partnerName = partnerName.trim().ifBlank { "المالك" },
                    amount = baseAmount,
                    notes = notes.trim(),
                    currencySymbol = cleanCurrency,
                    exchangeRateToBase = cleanRate,
                    foreignAmount = foreignAmt
                )
            )
            emitToast("تم تسجيل المسحوبات الشخصية وخصمها من الصندوق")
        }
    }

    fun closeShift(actualCash: Double, notes: String) {
        val actId = activeActivity.value?.id ?: return
        val m = dashboardMetrics.value
        val expectedCash = m.cashDrawerBalance
        val variance = MoneyMath.subtract(actualCash, expectedCash)
        val lastClosed = shiftClosings.value.firstOrNull()?.closedAt ?: MoneyMath.startOfTodayMillis()
        viewModelScope.launch {
            if (isReadOnly.value) return@launch
            repo.closeShift(
                ShiftClosingEntity(
                    activityId = actId,
                    openedAt = lastClosed,
                    closedAt = System.currentTimeMillis(),
                    expectedCash = expectedCash,
                    actualCash = MoneyMath.round2(actualCash),
                    variance = variance,
                    cardBankTotal = m.cardBankBalance,
                    salesTotal = m.todaySales,
                    notes = notes.trim()
                )
            )
            emitToast("تم إقفال الوردية وحفظ تقرير المطابقة")
        }
    }

    // --- Excel Import & Export ---
    fun downloadBlankTemplate(context: Context, section: ExcelSection, uri: Uri) {
        val act = activeActivity.value ?: return
        val actType = ActivityType.fromCode(act.activityType)
        viewModelScope.launch {
            runCatching {
                val headers = XlsxEngine.headersFor(section, actType)
                XlsxEngine.writeXlsxToUri(context, uri, "${act.businessName} - نموذج", headers, emptyList())
            }.onSuccess { emitToast("تم حفظ نموذج Excel الفارغ بنجاح") }
                .onFailure { emitToast("خطأ: ${it.message}") }
        }
    }

    fun exportExcelSection(context: Context, section: ExcelSection, uri: Uri) {
        val act = activeActivity.value ?: return
        val actType = ActivityType.fromCode(act.activityType)
        viewModelScope.launch {
            runCatching {
                val headers = XlsxEngine.headersFor(section, actType)
                val rows: List<List<String>> = when (section) {
                    ExcelSection.INVENTORY -> repo.getAllItems(act.id).map { item ->
                        when (actType) {
                            ActivityType.PHARMACY -> listOf(
                                item.name, item.barcode, item.unit,
                                MoneyMath.formatPlainNumber(item.purchasePrice),
                                MoneyMath.formatPlainNumber(item.sellingPrice),
                                MoneyMath.formatQty(item.stockQuantity),
                                MoneyMath.formatQty(item.minStockAlert),
                                item.batchNumber,
                                item.expiryDate?.let { MoneyMath.formatDate(it) } ?: ""
                            )
                            ActivityType.SCHOOL, ActivityType.BOOKSTORE -> listOf(
                                item.name, item.barcode, item.unit,
                                MoneyMath.formatPlainNumber(item.purchasePrice),
                                MoneyMath.formatPlainNumber(item.sellingPrice),
                                MoneyMath.formatQty(item.stockQuantity),
                                MoneyMath.formatQty(item.minStockAlert),
                                if (item.isService) "نعم" else "لا"
                            )
                            else -> listOf(
                                item.name, item.barcode, item.unit,
                                MoneyMath.formatPlainNumber(item.purchasePrice),
                                MoneyMath.formatPlainNumber(item.sellingPrice),
                                MoneyMath.formatQty(item.stockQuantity),
                                MoneyMath.formatQty(item.minStockAlert)
                            )
                        }
                    }
                    ExcelSection.ACCOUNTS -> repo.getAllAccounts(act.id).map { acc ->
                        listOf(
                            acc.name,
                            if (acc.partyType == PartyType.SUPPLIER) "مورد" else actType.labels().customerSingular,
                            acc.phone,
                            MoneyMath.formatPlainNumber(acc.balance),
                            acc.notes
                        )
                    }
                    ExcelSection.EXPENSES -> repo.getAllExpenses(act.id).map { exp ->
                        listOf(
                            exp.category,
                            exp.description,
                            MoneyMath.formatPlainNumber(exp.amount),
                            MoneyMath.formatDate(exp.incurredAt)
                        )
                    }
                    ExcelSection.REPORTS -> {
                        val pl = profitLossSummary.value
                        listOf(
                            listOf("إجمالي المبيعات", MoneyMath.formatPlainNumber(pl.salesTotal), act.currencySymbol),
                            listOf("تكلفة البضاعة المباعة", MoneyMath.formatPlainNumber(pl.cogsTotal), act.currencySymbol),
                            listOf("مجمل الربح", MoneyMath.formatPlainNumber(pl.grossProfit), act.currencySymbol),
                            listOf("المصروفات التشغيلية", MoneyMath.formatPlainNumber(pl.expensesTotal), act.currencySymbol),
                            listOf("التالف والهالك", MoneyMath.formatPlainNumber(pl.spoilageTotal), act.currencySymbol),
                            listOf("صافي الربح", MoneyMath.formatPlainNumber(pl.netProfit), act.currencySymbol),
                            listOf("رصيد الصندوق النقدي", MoneyMath.formatPlainNumber(pl.cashDrawerBalance), act.currencySymbol),
                            listOf("رصيد الشبكة / البنك", MoneyMath.formatPlainNumber(pl.cardBankBalance), act.currencySymbol)
                        )
                    }
                }
                XlsxEngine.writeXlsxToUri(context, uri, "${act.businessName} - ${section.titleAr}", headers, rows)
            }.onSuccess { emitToast("تم تصدير ${section.titleAr} إلى Excel بنجاح") }
                .onFailure { emitToast("فشل التصدير: ${it.message}") }
        }
    }

    fun prepareExcelImport(context: Context, section: ExcelSection, uri: Uri) {
        val act = activeActivity.value ?: return
        val actType = ActivityType.fromCode(act.activityType)
        viewModelScope.launch {
            if (isReadOnly.value) return@launch
            runCatching {
                val rawRows = XlsxEngine.readRowsFromUri(context, uri)
                val existingItems = if (section == ExcelSection.INVENTORY) repo.getAllItems(act.id) else emptyList()
                val existingAccounts = if (section == ExcelSection.ACCOUNTS) repo.getAllAccounts(act.id) else emptyList()
                XlsxEngine.analyzeImport(section, act.id, actType, rawRows, existingItems, existingAccounts)
            }.onSuccess { _excelPreview.value = it }
                .onFailure { emitToast("تعذر قراءة الملف: ${it.message}") }
        }
    }

    fun confirmExcelImport(updateExisting: Boolean) {
        val actId = activeActivity.value?.id ?: return
        val preview = _excelPreview.value ?: return
        viewModelScope.launch {
            if (isReadOnly.value) return@launch
            val msg = when (preview.section) {
                ExcelSection.INVENTORY -> {
                    val (ins, upd) = repo.bulkImportItems(actId, preview.parsedItems, updateExisting)
                    "تم استيراد $ins صنف جديد وتحديث $upd"
                }
                ExcelSection.ACCOUNTS -> {
                    val (ins, upd) = repo.bulkImportAccounts(actId, preview.parsedAccounts, updateExisting)
                    "تم استيراد $ins حساب جديد وتحديث $upd"
                }
                ExcelSection.EXPENSES -> {
                    val count = repo.bulkImportExpenses(actId, preview.parsedExpenses)
                    "تم استيراد $count مصروف"
                }
                ExcelSection.REPORTS -> ""
            }
            _excelPreview.value = null
            if (msg.isNotEmpty()) emitToast(msg)
        }
    }

    fun dismissExcelPreview() { _excelPreview.value = null }

    // --- Streaming JSON Backup (Unlimited DB Export / Restore) ---
    fun exportJsonBackup(context: Context, uri: Uri) {
        viewModelScope.launch {
            _backupProgress.value = BackupProgressState(
                isRunning = true,
                isExport = true,
                processedCount = 0,
                label = "جاري تجهيز وتصدير النسخة الاحتياطية..."
            )
            runCatching {
                JsonBackupEngine.exportBackupToUri(context, db, uri) { count ->
                    _backupProgress.update {
                        it.copy(
                            processedCount = count,
                            label = "تم تصدير $count سجل حتى الآن..."
                        )
                    }
                }
            }.onSuccess { count ->
                _backupProgress.value = BackupProgressState()
                emitToast("تم حفظ النسخة الاحتياطية الشاملة بنجاح ($count سجل)")
            }.onFailure {
                _backupProgress.value = BackupProgressState()
                emitToast("فشل النسخ الاحتياطي: ${it.message}")
            }
        }
    }

    fun restoreJsonBackup(context: Context, uri: Uri) {
        viewModelScope.launch {
            val isEncrypted = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        val head = ByteArray(512)
                        val n = input.read(head)
                        if (n > 0) TajerBackupCrypto.isEncryptedBackupBytes(head.copyOf(n)) else false
                    } ?: false
                }.getOrDefault(false)
            }

            if (isEncrypted) {
                val displayName = resolveUriDisplayName(context, uri)
                _localEncryptedRestore.value = LocalEncryptedRestoreState(
                    uri = uri,
                    fileName = displayName,
                    errorMessage = null,
                    isRestoring = false
                )
                return@launch
            }

            _backupProgress.value = BackupProgressState(
                isRunning = true,
                isExport = false,
                processedCount = 0,
                label = "جاري قراءة واستعادة البيانات..."
            )
            runCatching {
                JsonBackupEngine.restoreBackupFromUri(context, db, uri) { count ->
                    _backupProgress.update {
                        it.copy(
                            processedCount = count,
                            label = "تمت استعادة $count سجل حتى الآن..."
                        )
                    }
                }
            }.onSuccess { count ->
                _backupProgress.value = BackupProgressState()
                resetPosDraft()
                emitToast("تمت استعادة النسخة الاحتياطية بنجاح ($count سجل)")
            }.onFailure {
                _backupProgress.value = BackupProgressState()
                emitToast("فشلت الاستعادة: ${it.message}")
            }
        }
    }

    fun confirmEncryptedLocalRestore(context: Context, password: String) {
        val state = _localEncryptedRestore.value
        val targetUri = state.uri ?: return
        val cleanPwd = password.trim()
        if (cleanPwd.isEmpty()) {
            _localEncryptedRestore.update { it.copy(errorMessage = "يرجى إدخال كلمة مرور فك التشفير") }
            return
        }

        viewModelScope.launch {
            var encStaging: File? = null
            var plainStaging: File? = null
            _localEncryptedRestore.update { it.copy(isRestoring = true, errorMessage = null) }
            _backupProgress.value = BackupProgressState(
                isRunning = true,
                isExport = false,
                processedCount = 0,
                label = "جاري فك تشفير واستعادة الملف..."
            )
            val result = runCatching {
                val stamp = System.currentTimeMillis()
                encStaging = DriveBackupSecurity.resolveSafeStagingFile(context, "local_enc_$stamp.tajerenc")
                plainStaging = DriveBackupSecurity.resolveSafeStagingFile(context, "local_plain_$stamp.json")
                withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(targetUri)?.use { input ->
                        FileOutputStream(encStaging!!).use { out -> input.copyTo(out) }
                    } ?: error("تعذر قراءة الملف المحدد")
                }
                withContext(Dispatchers.Default) {
                    TajerBackupCrypto.decryptFile(encStaging!!, plainStaging!!, cleanPwd.toCharArray())
                }
                JsonBackupEngine.restoreBackupFromFile(db, plainStaging!!) { count ->
                    _backupProgress.update {
                        it.copy(
                            processedCount = count,
                            label = "تمت استعادة $count سجل مشفر..."
                        )
                    }
                }
            }

            DriveBackupSecurity.cleanupStagingFile(encStaging)
            DriveBackupSecurity.cleanupStagingFile(plainStaging)
            _backupProgress.value = BackupProgressState()

            result.onSuccess { count ->
                _localEncryptedRestore.value = LocalEncryptedRestoreState()
                resetPosDraft()
                emitToast("تم فك التشفير واستعادة $count سجل بنجاح")
            }.onFailure { err ->
                if (err is SecurityException) {
                    _localEncryptedRestore.update {
                        it.copy(
                            isRestoring = false,
                            errorMessage = err.message ?: "كلمة المرور غير صحيحة"
                        )
                    }
                } else {
                    _localEncryptedRestore.update { it.copy(isRestoring = false) }
                    emitToast("فشلت الاستعادة: ${err.message}")
                }
            }
        }
    }

    fun dismissEncryptedLocalRestore() {
        _localEncryptedRestore.value = LocalEncryptedRestoreState()
    }

    private fun resolveUriDisplayName(context: Context, uri: Uri): String {
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) cursor.getString(idx) else null
                } else null
            }
        }.getOrNull().orEmpty().ifBlank { "backup_encrypted.json" }
    }

    fun sendEncryptedBackupByEmail(context: Context, recipientEmail: String, password: String) {
        val cleanEmail = recipientEmail.trim()
        if (!DriveBackupSecurity.isValidAccountEmail(cleanEmail)) {
            emitToast("يرجى إدخال عنوان بريد إلكتروني صحيح")
            return
        }
        val cleanPwd = password.trim()
        if (cleanPwd.length < 4) {
            emitToast("كلمة مرور التشفير يجب أن تكون 4 أحرف أو أرقام على الأقل")
            return
        }

        viewModelScope.launch {
            var plainStaging: File? = null
            _isSendingEmailBackup.value = true
            _backupProgress.value = BackupProgressState(
                isRunning = true,
                isExport = true,
                processedCount = 0,
                label = "جاري تجهيز وتشفير النسخة (JSON) لإرسالها بالبريد..."
            )
            val result = runCatching {
                val stamp = MoneyMath.formatDateCompact(System.currentTimeMillis())
                plainStaging = DriveBackupSecurity.resolveSafeStagingFile(context, "email_plain_$stamp.json")
                val totalRecords = JsonBackupEngine.exportBackupToFile(db, plainStaging!!) { count ->
                    _backupProgress.update {
                        it.copy(
                            processedCount = count,
                            label = "تم تجهيز $count سجل للتشفير..."
                        )
                    }
                }

                val emailDir = File(context.cacheDir, "email_backups").apply {
                    if (!exists()) mkdirs()
                    // Clean stale files older than 2 hours
                    listFiles()?.forEach { old ->
                        if (old.isFile && System.currentTimeMillis() - old.lastModified() > 7_200_000L) {
                            runCatching { old.delete() }
                        }
                    }
                }
                val encryptedJsonFile = File(emailDir, "tajer_pro_encrypted_$stamp.json")
                withContext(Dispatchers.Default) {
                    TajerBackupCrypto.encryptFile(plainStaging!!, encryptedJsonFile, cleanPwd.toCharArray())
                }
                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    encryptedJsonFile
                )
                Triple(uri, totalRecords, stamp)
            }

            DriveBackupSecurity.cleanupStagingFile(plainStaging)
            _backupProgress.value = BackupProgressState()
            _isSendingEmailBackup.value = false

            result.onSuccess { (uri, totalRecords, stamp) ->
                val emailIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/json"
                    putExtra(Intent.EXTRA_EMAIL, arrayOf(cleanEmail))
                    putExtra(Intent.EXTRA_SUBJECT, "نسخة احتياطية مشفرة - تاجر برو ($stamp)")
                    putExtra(
                        Intent.EXTRA_TEXT,
                        "مرفق نسخة احتياطية مشفرة بصيغة JSON (AES-256) تحتوي على $totalRecords سجل من تطبيق تاجر برو.\n\n" +
                            "لاستعادة الملف لاحقاً: افتح النسخ الاحتياطي ← النسخ المحلية ← استعادة ملف خارجي، ثم أدخل كلمة مرور التشفير."
                    )
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    if (context !is android.app.Activity) {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                }
                val chooser = Intent.createChooser(emailIntent, "إرسال النسخة المشفرة إلى $cleanEmail").apply {
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    if (context !is android.app.Activity) {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                }
                runCatching { context.startActivity(chooser) }
                    .onSuccess {
                        emitToast("تم تجهيز النسخة المشفرة ($totalRecords سجل) بنجاح")
                    }
                    .onFailure {
                        emitToast("لا يوجد تطبيق بريد إلكتروني متاح على الجهاز لإرسال الملف")
                    }
            }.onFailure { err ->
                emitToast("تعذر تجهيز النسخة المشفرة: ${err.message}")
            }
        }
    }

    // --- Personal Google Drive Cloud Backup ---
    private suspend fun <T> runWithDriveToken(
        context: Context,
        email: String,
        block: suspend (token: String) -> T
    ): T {
        val firstToken = GoogleDriveAuthManager.getAccessToken(context, email, forceRefresh = false)
        return try {
            block(firstToken)
        } catch (_: DriveUnauthorizedException) {
            val freshToken = GoogleDriveAuthManager.getAccessToken(context, email, forceRefresh = true)
            block(freshToken)
        }
    }

    fun clearDriveAuthError() {
        _driveUiState.update { it.copy(lastAuthError = null, lastAuthErrorCode = "") }
    }

    private fun handleDriveAuthFailure(err: Throwable, prefix: String) {
        when (err) {
            is DriveAuthorizationResolutionRequiredException -> {
                _driveUiState.update {
                    it.copy(
                        isLinking = false,
                        isRefreshing = false,
                        isUploading = false,
                        isRestoring = false,
                        deletingFileId = null,
                        pendingResolutionSender = err.pendingIntent.intentSender
                    )
                }
            }
            is DriveConsentRequiredException -> {
                _driveUiState.update {
                    it.copy(
                        isLinking = false,
                        isRefreshing = false,
                        isUploading = false,
                        isRestoring = false,
                        deletingFileId = null,
                        pendingConsentIntent = err.consentIntent
                    )
                }
            }
            else -> {
                val code = (err as? DriveAuthException)?.technicalCode.orEmpty()
                val msg = err.message?.takeIf { it.isNotBlank() } ?: "خطأ غير متوقع في الاتصال بـ Google Drive"
                _driveUiState.update {
                    it.copy(
                        isLinking = false,
                        isRefreshing = false,
                        isUploading = false,
                        isRestoring = false,
                        deletingFileId = null,
                        lastAuthError = "$prefix: $msg",
                        lastAuthErrorCode = code
                    )
                }
                emitToast("$prefix: $msg")
            }
        }
    }

    /**
     * Primary 1-tap Google Drive linking using Play Services Identity.getAuthorizationClient.
     * Persists `driveAccountEmail` ONLY after OAuth token and app folder verification succeed.
     */
    fun startGoogleDriveConnect(context: Context) {
        viewModelScope.launch {
            _driveUiState.update {
                it.copy(
                    isLinking = true,
                    lastAuthError = null,
                    lastAuthErrorCode = "",
                    pendingResolutionSender = null,
                    pendingConsentIntent = null
                )
            }
            val authAttempt = runCatching {
                GoogleDriveAuthManager.authorizeInteractive(context, preferredEmail = null)
            }
            authAttempt.onSuccess { (email, token) ->
                finalizeDriveLinkWithToken(context, email, token)
            }.onFailure { err ->
                if (err is DriveAuthorizationResolutionRequiredException) {
                    pendingDriveRetryAction = null
                    _driveUiState.update {
                        it.copy(pendingResolutionSender = err.pendingIntent.intentSender)
                    }
                } else {
                    handleDriveAuthFailure(err, "تعذر ربط حساب Google Drive")
                }
            }
        }
    }

    fun handleDriveIntentSenderResult(context: Context, resultCode: Int, data: Intent?) {
        val retry = pendingDriveRetryAction
        pendingDriveRetryAction = null
        _driveUiState.update { it.copy(pendingResolutionSender = null) }

        if (resultCode != android.app.Activity.RESULT_OK && data == null) {
            _driveUiState.update {
                it.copy(
                    isLinking = false,
                    lastAuthError = "تم إلغاء نافذة الموافقة أو تعذر إتمام التسجيل في Google Drive",
                    lastAuthErrorCode = "INTENT_CANCELED"
                )
            }
            emitToast("لم تكتمل عملية الربط مع Google Drive")
            return
        }

        viewModelScope.launch {
            val res = runCatching {
                GoogleDriveAuthManager.completeAuthorizationFromIntent(context, data)
            }
            res.onSuccess { (email, token) ->
                if (retry != null) {
                    _driveUiState.update { it.copy(isLinking = false, lastAuthError = null, lastAuthErrorCode = "") }
                    retry.invoke()
                } else {
                    finalizeDriveLinkWithToken(context, email, token)
                }
            }.onFailure { err ->
                handleDriveAuthFailure(err, "تعذر إتمام موافقة Google Drive")
            }
        }
    }

    private suspend fun finalizeDriveLinkWithToken(
        context: Context,
        verifiedEmail: String,
        token: String
    ) {
        val previousEmail = settings.value?.driveAccountEmail.orEmpty()
        val currentSettings = settings.value ?: AppSettingsEntity()
        val folderAndList = runCatching {
            val knownFolder = if (previousEmail.equals(verifiedEmail, ignoreCase = true)) currentSettings.driveFolderId else ""
            val folderId = driveRestClient.findOrCreateAppFolder(accessToken = token, knownFolderId = knownFolder)
            val list = driveRestClient.listBackups(token, folderId)
            folderId to list
        }
        folderAndList.onSuccess { (folderId, list) ->
            if (previousEmail.isNotBlank() && !previousEmail.equals(verifiedEmail, ignoreCase = true)) {
                GoogleDriveAuthManager.revokeAndDisconnect(context, previousEmail)
                // Re-populate freshly authorized token/account in memory after revoking old one
                runCatching { GoogleDriveAuthManager.getAccessToken(context, verifiedEmail, forceRefresh = false) }
            }
            repo.updateSettings {
                it.copy(
                    driveAccountEmail = verifiedEmail,
                    driveFolderId = folderId,
                    lastDriveBackupStatus = "الحساب مرتبط وجاهز • ${list.size} نسخة في مجلد التطبيق"
                )
            }
            DriveBackupScheduler.syncDailyWork(
                context = context,
                enabled = currentSettings.driveAutoBackupDaily,
                accountEmail = verifiedEmail
            )
            _driveUiState.update {
                it.copy(
                    isLinking = false,
                    backups = list,
                    lastAuthError = null,
                    lastAuthErrorCode = ""
                )
            }
            emitToast("تم ربط حساب Google Drive بنجاح ($verifiedEmail)")
        }.onFailure { err ->
            handleDriveAuthFailure(err, "تعذر تهيئة مجلد Drive للحساب ($verifiedEmail)")
        }
    }

    /**
     * Fallback flow when user selects an account via Android System Account Picker.
     * Verifies token + Drive folder access BEFORE persisting `driveAccountEmail`.
     */
    fun connectGoogleAccount(context: Context, rawEmail: String) {
        val email = rawEmail.trim()
        if (!DriveBackupSecurity.isValidAccountEmail(email)) {
            emitToast("البريد الإلكتروني المختار غير صالح")
            return
        }
        viewModelScope.launch {
            _driveUiState.update {
                it.copy(isLinking = true, lastAuthError = null, lastAuthErrorCode = "")
            }
            val verifyAttempt = runCatching {
                runWithDriveToken(context, email) { token ->
                    val currentSettings = settings.value ?: AppSettingsEntity()
                    val knownFolder = if (currentSettings.driveAccountEmail.equals(email, ignoreCase = true)) {
                        currentSettings.driveFolderId
                    } else ""
                    val folderId = driveRestClient.findOrCreateAppFolder(accessToken = token, knownFolderId = knownFolder)
                    val list = driveRestClient.listBackups(token, folderId)
                    Triple(token, folderId, list)
                }
            }
            verifyAttempt.onSuccess { (_, folderId, list) ->
                val previousEmail = settings.value?.driveAccountEmail.orEmpty()
                val currentSettings = settings.value ?: AppSettingsEntity()
                if (previousEmail.isNotBlank() && !previousEmail.equals(email, ignoreCase = true)) {
                    GoogleDriveAuthManager.revokeAndDisconnect(context, previousEmail)
                    runCatching { GoogleDriveAuthManager.getAccessToken(context, email, forceRefresh = false) }
                }
                repo.updateSettings {
                    it.copy(
                        driveAccountEmail = email,
                        driveFolderId = folderId,
                        lastDriveBackupStatus = "الحساب مرتبط وجاهز • ${list.size} نسخة في مجلد التطبيق"
                    )
                }
                DriveBackupScheduler.syncDailyWork(
                    context = context,
                    enabled = currentSettings.driveAutoBackupDaily,
                    accountEmail = email
                )
                _driveUiState.update {
                    it.copy(
                        isLinking = false,
                        backups = list,
                        lastAuthError = null,
                        lastAuthErrorCode = ""
                    )
                }
                emitToast("تم ربط حساب Google Drive بنجاح ($email)")
            }.onFailure { err ->
                if (err is DriveConsentRequiredException || err is DriveAuthorizationResolutionRequiredException) {
                    pendingDriveRetryAction = { connectGoogleAccount(context, email) }
                }
                handleDriveAuthFailure(err, "تعذر ربط حساب ($email)")
            }
        }
    }

    fun handleDriveConsentResult(context: Context, approved: Boolean) {
        val retry = pendingDriveRetryAction
        pendingDriveRetryAction = null
        _driveUiState.update { it.copy(pendingConsentIntent = null) }
        if (approved) {
            retry?.invoke()
        } else {
            _driveUiState.update {
                it.copy(
                    isLinking = false,
                    lastAuthError = "لم تُمنح موافقة الوصول لمجلد النسخ الاحتياطي",
                    lastAuthErrorCode = "CONSENT_DENIED"
                )
            }
            emitToast("تم إلغاء التفويض دون حفظ أي رموز")
        }
    }

    fun disconnectGoogleDrive(context: Context) {
        val emailToRevoke = settings.value?.driveAccountEmail.orEmpty()
        pendingDriveRetryAction = null
        viewModelScope.launch {
            GoogleDriveAuthManager.revokeAndDisconnect(context, emailToRevoke)
            DriveBackupScheduler.syncDailyWork(context, enabled = false, accountEmail = "")
            DriveBackupSecurity.cleanupAllStagingFiles(context)
            repo.updateSettings {
                it.copy(
                    driveAccountEmail = "",
                    driveAutoBackupDaily = false,
                    driveFolderId = "",
                    lastDriveBackupStatus = "تم فصل الحساب وإلغاء الجلسة"
                )
            }
            _driveUiState.value = DriveUiState()
            emitToast("تم فصل حساب Google Drive وإلغاء الجلسة بنجاح")
        }
    }

    fun setDriveAutoBackupDaily(context: Context, enabled: Boolean) {
        viewModelScope.launch {
            val email = settings.value?.driveAccountEmail.orEmpty()
            repo.updateSettings { it.copy(driveAutoBackupDaily = enabled) }
            DriveBackupScheduler.syncDailyWork(context, enabled = enabled, accountEmail = email)
            emitToast(
                if (enabled) "تم تفعيل الرفع اليومي التلقائي إلى Google Drive"
                else "تم إيقاف الرفع اليومي التلقائي"
            )
        }
    }

    fun setDriveDeleteOldAfterUpload(enabled: Boolean) {
        viewModelScope.launch {
            repo.updateSettings { it.copy(driveDeleteOldAfterUpload = enabled) }
            emitToast(
                if (enabled) "سيتم حذف النسخ الأقدم تلقائياً بعد نجاح رفع النسخة الجديدة فقط"
                else "سيتم الاحتفاظ بجميع النسخ على Google Drive"
            )
        }
    }

    fun openDriveBackupsBrowser(context: Context) {
        _driveUiState.update { it.copy(showBackupsDialog = true) }
        refreshDriveBackups(context, openBrowserAfter = true)
    }

    fun dismissDriveBackupsBrowser() {
        _driveUiState.update { it.copy(showBackupsDialog = false) }
    }

    fun refreshDriveBackups(context: Context, openBrowserAfter: Boolean = false) {
        val email = settings.value?.driveAccountEmail.orEmpty().trim()
        if (!DriveBackupSecurity.isValidAccountEmail(email)) {
            emitToast("يرجى ربط حساب Google أولاً")
            return
        }
        viewModelScope.launch {
            _driveUiState.update { it.copy(isRefreshing = true, lastAuthError = null, lastAuthErrorCode = "") }
            val result = runCatching {
                runWithDriveToken(context, email) { token ->
                    val folderId = driveRestClient.findOrCreateAppFolder(
                        accessToken = token,
                        knownFolderId = settings.value?.driveFolderId.orEmpty()
                    )
                    val list = driveRestClient.listBackups(token, folderId)
                    folderId to list
                }
            }
            result.onSuccess { (folderId, list) ->
                repo.updateSettings {
                    it.copy(
                        driveFolderId = folderId,
                        lastDriveBackupStatus = "الحساب جاهز • ${list.size} نسخة في مجلد التطبيق"
                    )
                }
                _driveUiState.update {
                    it.copy(
                        backups = list,
                        isRefreshing = false,
                        showBackupsDialog = if (openBrowserAfter) true else it.showBackupsDialog
                    )
                }
            }.onFailure { err ->
                if (err is DriveConsentRequiredException || err is DriveAuthorizationResolutionRequiredException) {
                    pendingDriveRetryAction = { refreshDriveBackups(context, openBrowserAfter) }
                }
                handleDriveAuthFailure(err, "تعذر تحديث قائمة Drive")
            }
        }
    }

    fun uploadToGoogleDriveNow(context: Context, encryptionPassword: String? = null) {
        val currentSettings = settings.value
        val email = currentSettings?.driveAccountEmail.orEmpty().trim()
        if (!DriveBackupSecurity.isValidAccountEmail(email)) {
            emitToast("يرجى ربط حساب Google Drive أولاً")
            return
        }
        val cleanPassword = encryptionPassword?.trim().orEmpty()
        if (encryptionPassword != null && cleanPassword.length < 4) {
            emitToast("كلمة مرور التشفير يجب أن تكون 4 أحرف/أرقام على الأقل")
            return
        }

        viewModelScope.launch {
            var plainStaging: File? = null
            var encryptedStaging: File? = null
            _driveUiState.update { it.copy(isUploading = true) }
            _backupProgress.value = BackupProgressState(
                isRunning = true,
                isExport = true,
                processedCount = 0,
                label = "جاري تجهيز النسخة ورفعها إلى Google Drive..."
            )

            val result = runCatching {
                val stamp = MoneyMath.formatDateCompact(System.currentTimeMillis())
                val plainName = DriveBackupSecurity.sanitizeBackupFileName("tajer_drive_$stamp", encrypted = false)
                plainStaging = DriveBackupSecurity.resolveSafeStagingFile(context, plainName)

                val totalRecords = JsonBackupEngine.exportBackupToFile(db, plainStaging!!) { count ->
                    _backupProgress.update {
                        it.copy(
                            processedCount = count,
                            label = "تم تجهيز $count سجل للرفع السحابي..."
                        )
                    }
                }

                val isEncrypted = cleanPassword.isNotEmpty()
                val fileToUpload: File
                val targetName: String
                if (isEncrypted) {
                    val encName = DriveBackupSecurity.sanitizeBackupFileName("tajer_drive_$stamp", encrypted = true)
                    encryptedStaging = DriveBackupSecurity.resolveSafeStagingFile(context, encName)
                    withContext(Dispatchers.Default) {
                        TajerBackupCrypto.encryptFile(plainStaging!!, encryptedStaging!!, cleanPassword.toCharArray())
                    }
                    fileToUpload = encryptedStaging!!
                    targetName = encName
                } else {
                    fileToUpload = plainStaging!!
                    targetName = plainName
                }

                _backupProgress.update { it.copy(label = "جاري الرفع المشفر عبر HTTPS إلى مجلد التطبيق...") }

                val (folderId, uploaded, prunedCount, updatedList) = runWithDriveToken(context, email) { token ->
                    val folder = driveRestClient.findOrCreateAppFolder(token, currentSettings?.driveFolderId.orEmpty())
                    val up = driveRestClient.uploadBackupFile(
                        accessToken = token,
                        folderId = folder,
                        localFile = fileToUpload,
                        targetFileName = targetName,
                        isEncrypted = isEncrypted
                    )
                    val pruned = if (currentSettings?.driveDeleteOldAfterUpload == true &&
                        DriveBackupSecurity.verifyUploadedBackup(up)
                    ) {
                        driveRestClient.pruneOldBackupsAfterVerifiedUpload(token, folder, up)
                    } else 0
                    val latestList = driveRestClient.listBackups(token, folder)
                    listOf(folder, up, pruned, latestList)
                }

                val folderStr = folderId as String
                val uploadedFile = uploaded as DriveBackupFile
                val pruned = prunedCount as Int
                @Suppress("UNCHECKED_CAST")
                val list = updatedList as List<DriveBackupFile>

                val statusText = buildString {
                    append("تم رفع ")
                    append(if (isEncrypted) "نسخة مشفرة " else "نسخة ")
                    append("($totalRecords سجل)")
                    if (pruned > 0) append(" • وحُذفت $pruned نسخة قديمة")
                }

                repo.updateSettings {
                    it.copy(
                        driveFolderId = folderStr,
                        lastBackupAt = System.currentTimeMillis(),
                        lastDriveBackupAt = uploadedFile.createdTimeMillis.takeIf { ts -> ts > 0L } ?: System.currentTimeMillis(),
                        lastDriveBackupStatus = statusText
                    )
                }
                Triple(list, statusText, uploadedFile.name)
            }

            DriveBackupSecurity.cleanupStagingFile(plainStaging)
            DriveBackupSecurity.cleanupStagingFile(encryptedStaging)
            _backupProgress.value = BackupProgressState()
            _driveUiState.update { it.copy(isUploading = false) }

            result.onSuccess { (list, statusText, _) ->
                _driveUiState.update { it.copy(backups = list, lastAuthError = null, lastAuthErrorCode = "") }
                emitToast(statusText)
            }.onFailure { err ->
                if (err is DriveConsentRequiredException || err is DriveAuthorizationResolutionRequiredException) {
                    pendingDriveRetryAction = { uploadToGoogleDriveNow(context, encryptionPassword) }
                }
                handleDriveAuthFailure(err, "فشل الرفع إلى Drive")
            }
        }
    }

    fun requestRestoreFromDrive(context: Context, file: DriveBackupFile) {
        if (!DriveBackupSecurity.isValidDriveFileId(file.id)) {
            emitToast("معرّف ملف النسخة غير صالح")
            return
        }
        val email = settings.value?.driveAccountEmail.orEmpty().trim()
        if (!DriveBackupSecurity.isValidAccountEmail(email)) {
            emitToast("يرجى ربط حساب Google Drive أولاً")
            return
        }

        if (file.isEncrypted) {
            _driveUiState.update { it.copy(pendingEncryptedRestoreFile = file, decryptError = null) }
            return
        }

        viewModelScope.launch {
            var downloadedFile: File? = null
            var decryptedFile: File? = null
            _driveUiState.update { it.copy(isRestoring = true) }
            _backupProgress.value = BackupProgressState(
                isRunning = true,
                isExport = false,
                processedCount = 0,
                label = "جاري تنزيل النسخة من Google Drive..."
            )

            val result = runCatching {
                val safeName = DriveBackupSecurity.sanitizeBackupFileName(file.name, encrypted = false)
                downloadedFile = DriveBackupSecurity.resolveSafeStagingFile(context, "dl_$safeName")
                runWithDriveToken(context, email) { token ->
                    driveRestClient.downloadBackupFile(token, file.id, downloadedFile!!)
                }

                if (TajerBackupCrypto.isEncryptedBackupFile(downloadedFile!!)) {
                    throw IllegalStateException("ENCRYPTED_FILE_NEEDS_PASSWORD")
                }

                JsonBackupEngine.restoreBackupFromFile(db, downloadedFile!!) { count ->
                    _backupProgress.update {
                        it.copy(
                            processedCount = count,
                            label = "تمت استعادة $count سجل من Drive..."
                        )
                    }
                }
            }

            DriveBackupSecurity.cleanupStagingFile(downloadedFile)
            DriveBackupSecurity.cleanupStagingFile(decryptedFile)
            _backupProgress.value = BackupProgressState()
            _driveUiState.update { it.copy(isRestoring = false) }

            result.onSuccess { count ->
                resetPosDraft()
                _driveUiState.update { it.copy(showBackupsDialog = false, pendingEncryptedRestoreFile = null) }
                emitToast("تمت استعادة النسخة السحابية بنجاح ($count سجل)")
            }.onFailure { err ->
                when {
                    err is DriveConsentRequiredException || err is DriveAuthorizationResolutionRequiredException -> {
                        pendingDriveRetryAction = { requestRestoreFromDrive(context, file) }
                        handleDriveAuthFailure(err, "فشلت الاستعادة من Drive")
                    }
                    err.message == "ENCRYPTED_FILE_NEEDS_PASSWORD" -> {
                        _driveUiState.update {
                            it.copy(
                                pendingEncryptedRestoreFile = file.copy(isEncrypted = true),
                                decryptError = null
                            )
                        }
                    }
                    else -> handleDriveAuthFailure(err, "فشلت الاستعادة من Drive")
                }
            }
        }
    }

    fun confirmEncryptedRestoreFromDrive(context: Context, file: DriveBackupFile, password: String) {
        if (!DriveBackupSecurity.isValidDriveFileId(file.id)) {
            _driveUiState.update { it.copy(decryptError = "معرّف ملف النسخة غير صالح") }
            return
        }
        val cleanPwd = password.trim()
        if (cleanPwd.isEmpty()) {
            _driveUiState.update { it.copy(decryptError = "يرجى إدخال كلمة مرور فك التشفير") }
            return
        }
        val email = settings.value?.driveAccountEmail.orEmpty().trim()
        if (!DriveBackupSecurity.isValidAccountEmail(email)) {
            emitToast("يرجى ربط حساب Google Drive أولاً")
            return
        }

        viewModelScope.launch {
            var encryptedDownload: File? = null
            var decryptedPlain: File? = null
            _driveUiState.update { it.copy(isRestoring = true, decryptError = null) }
            _backupProgress.value = BackupProgressState(
                isRunning = true,
                isExport = false,
                processedCount = 0,
                label = "جاري تنزيل وفك تشفير النسخة من Google Drive..."
            )

            val result = runCatching {
                val safeEncName = DriveBackupSecurity.sanitizeBackupFileName(file.name, encrypted = true)
                val safePlainName = DriveBackupSecurity.sanitizeBackupFileName("plain_${file.name}", encrypted = false)
                encryptedDownload = DriveBackupSecurity.resolveSafeStagingFile(context, "enc_$safeEncName")
                decryptedPlain = DriveBackupSecurity.resolveSafeStagingFile(context, safePlainName)

                runWithDriveToken(context, email) { token ->
                    driveRestClient.downloadBackupFile(token, file.id, encryptedDownload!!)
                }

                withContext(Dispatchers.Default) {
                    TajerBackupCrypto.decryptFile(encryptedDownload!!, decryptedPlain!!, cleanPwd.toCharArray())
                }

                JsonBackupEngine.restoreBackupFromFile(db, decryptedPlain!!) { count ->
                    _backupProgress.update {
                        it.copy(
                            processedCount = count,
                            label = "تمت استعادة $count سجل مشفر..."
                        )
                    }
                }
            }

            DriveBackupSecurity.cleanupStagingFile(encryptedDownload)
            DriveBackupSecurity.cleanupStagingFile(decryptedPlain)
            _backupProgress.value = BackupProgressState()
            _driveUiState.update { it.copy(isRestoring = false) }

            result.onSuccess { count ->
                resetPosDraft()
                _driveUiState.update {
                    it.copy(
                        pendingEncryptedRestoreFile = null,
                        decryptError = null,
                        showBackupsDialog = false
                    )
                }
                emitToast("تم فك التشفير واستعادة $count سجل بنجاح")
            }.onFailure { err ->
                when (err) {
                    is DriveConsentRequiredException, is DriveAuthorizationResolutionRequiredException -> {
                        pendingDriveRetryAction = { confirmEncryptedRestoreFromDrive(context, file, cleanPwd) }
                        handleDriveAuthFailure(err, "تعذر استعادة النسخة المشفرة")
                    }
                    is SecurityException -> {
                        _driveUiState.update {
                            it.copy(decryptError = err.message ?: "كلمة المرور غير صحيحة")
                        }
                    }
                    else -> handleDriveAuthFailure(err, "تعذر استعادة النسخة المشفرة")
                }
            }
        }
    }

    fun dismissEncryptedRestorePrompt() {
        _driveUiState.update { it.copy(pendingEncryptedRestoreFile = null, decryptError = null) }
    }

    fun deleteDriveBackup(context: Context, file: DriveBackupFile) {
        if (!DriveBackupSecurity.isValidDriveFileId(file.id)) {
            emitToast("معرّف ملف Drive غير صالح")
            return
        }
        val email = settings.value?.driveAccountEmail.orEmpty().trim()
        if (!DriveBackupSecurity.isValidAccountEmail(email)) return

        viewModelScope.launch {
            _driveUiState.update { it.copy(deletingFileId = file.id) }
            val result = runCatching {
                runWithDriveToken(context, email) { token ->
                    driveRestClient.deleteBackupFile(token, file.id)
                }
            }
            _driveUiState.update { it.copy(deletingFileId = null) }
            result.onSuccess {
                _driveUiState.update { st -> st.copy(backups = st.backups.filterNot { b -> b.id == file.id }) }
                emitToast("تم حذف النسخة (${file.name}) من Google Drive")
            }.onFailure { err ->
                if (err is DriveConsentRequiredException || err is DriveAuthorizationResolutionRequiredException) {
                    pendingDriveRetryAction = { deleteDriveBackup(context, file) }
                }
                handleDriveAuthFailure(err, "فشل حذف النسخة من Drive")
            }
        }
    }

    // --- Granular & Full Reset Controls ---
    fun resetSettingsOnly(scope: SettingsResetScope) {
        val actId = activeActivity.value?.id ?: return
        viewModelScope.launch {
            if (isReadOnly.value) return@launch
            runCatching { repo.resetSettingsOnly(actId, scope) }
                .onSuccess {
                    emitToast("تمت إعادة ضبط (${scope.titleAr}) مع الاحتفاظ بكامل البيانات")
                }
                .onFailure { emitToast("تعذر إعادة الضبط: ${it.message}") }
        }
    }

    fun clearDataScope(scope: DataClearScope) {
        val actId = activeActivity.value?.id ?: return
        val emailToRevoke = settings.value?.driveAccountEmail.orEmpty()
        viewModelScope.launch {
            if (isReadOnly.value) return@launch
            runCatching {
                if (scope == DataClearScope.FACTORY_WIPE) {
                    GoogleDriveAuthManager.revokeAndDisconnect(getApplication(), emailToRevoke)
                    DriveBackupScheduler.syncDailyWork(getApplication(), enabled = false, accountEmail = "")
                    DriveBackupSecurity.cleanupAllStagingFiles(getApplication())
                    _driveUiState.value = DriveUiState()
                }
                repo.clearDataScope(actId, scope)
            }
                .onSuccess {
                    resetPosDraft()
                    if (scope == DataClearScope.FACTORY_WIPE) {
                        _isSessionLocked.value = false
                    }
                    emitToast("تم تنفيذ (${scope.titleAr}) بنجاح")
                }
                .onFailure { emitToast("تعذر تنفيذ العملية: ${it.message}") }
        }
    }

    // --- Smart Messaging ---
    fun saveTemplate(template: MessageTemplateEntity) {
        val actId = activeActivity.value?.id ?: return
        viewModelScope.launch {
            if (isReadOnly.value) return@launch
            repo.upsertTemplate(template.copy(activityId = actId))
            emitToast("تم حفظ قالب الرسالة")
        }
    }

    fun sendSingleMessage(
        context: Context,
        account: AccountEntity,
        channel: String,
        templateBody: String,
        templateMode: String,
        includeOrgSignature: Boolean = true
    ) {
        val act = activeActivity.value ?: return
        val threshold = settings.value?.schoolPaymentThresholdPercent ?: 50.0
        val progress = accountProgressMap.value[account.id]
        val finalMsg = MessagingHelper.renderMessage(
            templateBody = templateBody,
            mode = templateMode,
            account = account,
            activity = act,
            channel = channel,
            progress = progress,
            thresholdPercent = threshold,
            includeOrgSignature = includeOrgSignature
        )
        val launched = if (channel == "WHATSAPP") {
            MessagingHelper.launchWhatsApp(context, account.phone, finalMsg)
        } else {
            MessagingHelper.launchSms(context, account.phone, finalMsg)
        }
        if (launched) {
            viewModelScope.launch {
                repo.logMessageSent(
                    MessageLogEntity(
                        activityId = act.id,
                        accountId = account.id,
                        recipientName = account.name,
                        recipientPhone = account.phone,
                        channel = channel,
                        messageBody = finalMsg
                    )
                )
            }
        } else {
            emitToast("تعذر فتح تطبيق المراسلة")
        }
    }

    fun sendDueReminderWhatsApp(
        context: Context,
        account: AccountEntity,
        status: CustomerBehaviorStatus
    ) {
        val act = activeActivity.value ?: return
        val sender = act.senderName.ifBlank { act.businessName }
        val duePart = status.dueReminderLabelAr.ifBlank {
            account.dueDate?.let { "تاريخ الاستحقاق: ${MoneyMath.formatDate(it)}" } ?: "مستحق السداد"
        }
        val msg = buildString {
            append("*$sender*\n")
            append("تذكير لطيف بموعد الاستحقاق\n")
            append("──────────────\n")
            append("عزيزي/عزيزتي ${account.name}،\n")
            append("نذكّركم بأن الرصيد المتبقي على حسابكم هو: *${MoneyMath.formatMoney(account.balance, act.currencySymbol)}*\n")
            append("الحالة: $duePart\n")
            if (act.phoneNumbers.isNotBlank()) {
                append("للتواصل: ${act.phoneNumbers}\n")
            }
            append(act.footerNote.ifBlank { "شاكرين ومقدرين حسن تعاونكم." })
        }
        val launched = MessagingHelper.launchWhatsApp(context, account.phone, msg)
        if (launched) {
            viewModelScope.launch {
                repo.logMessageSent(
                    MessageLogEntity(
                        activityId = act.id,
                        accountId = account.id,
                        recipientName = account.name,
                        recipientPhone = account.phone,
                        channel = MessageChannel.WHATSAPP,
                        messageBody = msg
                    )
                )
            }
        } else {
            emitToast("تعذر فتح واتساب لإرسال التذكير")
        }
    }

    fun startBulkQueue(
        partyFilter: String,
        balanceStatus: String,
        minDebt: Double,
        templateBody: String,
        templateMode: String,
        includeOrgSignature: Boolean = true
    ) {
        val progress = accountProgressMap.value
        val filtered = allAccountsForPicker.value.filter { acc ->
            val matchParty = partyFilter == "ALL" || acc.partyType == partyFilter
            val matchBal = when (balanceStatus) {
                "DEBTORS" -> acc.balance > 0.005 && acc.balance >= minDebt
                "CREDIT" -> acc.balance < -0.005
                "BELOW_THRESHOLD" -> acc.partyType == PartyType.CUSTOMER && (progress[acc.id]?.isBelowThreshold == true)
                else -> true
            }
            matchParty && matchBal
        }
        if (filtered.isEmpty()) {
            emitToast("لا يوجد مستلمون مطابقون لمعايير التصفية")
            return
        }
        _bulkQueue.value = BulkQueueState(
            recipients = filtered,
            currentIndex = 0,
            templateBody = templateBody,
            templateMode = templateMode,
            includeOrgSignature = includeOrgSignature
        )
    }

    fun startBulkQueueBelowThreshold(
        templateBody: String,
        templateMode: String,
        includeOrgSignature: Boolean = true
    ) {
        val recipients = belowThresholdCustomers.value
        if (recipients.isEmpty()) {
            emitToast("ممتاز! جميع الطلاب/العملاء سددوا الحد المحدد أو أكثر")
            return
        }
        _bulkQueue.value = BulkQueueState(
            recipients = recipients,
            currentIndex = 0,
            templateBody = templateBody,
            templateMode = templateMode,
            includeOrgSignature = includeOrgSignature
        )
    }

    fun sendCurrentBulkAndAdvance(context: Context, channel: String) {
        val q = _bulkQueue.value ?: return
        val acc = q.currentAccount ?: return
        sendSingleMessage(context, acc, channel, q.templateBody, q.templateMode, q.includeOrgSignature)
        advanceBulkQueue()
    }

    fun advanceBulkQueue() {
        _bulkQueue.update { q ->
            q?.let {
                val next = it.currentIndex + 1
                if (next >= it.recipients.size) null else it.copy(currentIndex = next)
            }
        }
    }

    fun dismissBulkQueue() { _bulkQueue.value = null }

    fun sendOneClickGroupBroadcast(
        context: Context,
        partyFilter: String,
        balanceStatus: String,
        minDebt: Double,
        channel: String,
        templateBody: String,
        templateMode: String,
        includeOrgSignature: Boolean = true
    ) {
        val act = activeActivity.value ?: return
        val progress = accountProgressMap.value
        val threshold = settings.value?.schoolPaymentThresholdPercent ?: 50.0
        val targets = allAccountsForPicker.value.filter { acc ->
            val matchParty = partyFilter == "ALL" || acc.partyType == partyFilter
            val matchBal = when (balanceStatus) {
                "DEBTORS" -> acc.balance > 0.005 && acc.balance >= minDebt
                "CREDIT" -> acc.balance < -0.005
                "BELOW_THRESHOLD" -> acc.partyType == PartyType.CUSTOMER && (progress[acc.id]?.isBelowThreshold == true)
                else -> true
            }
            matchParty && matchBal
        }
        if (targets.isEmpty()) {
            emitToast("لا يوجد مستلمون مطابقون لهذا الإرسال الجماعي")
            return
        }

        val phones = MessagingHelper.buildGroupPhonesList(targets)
        val batchMessage = MessagingHelper.renderGroupBroadcastMessage(
            templateBody = templateBody,
            mode = templateMode,
            recipients = targets,
            activity = act,
            channel = channel,
            thresholdPercent = threshold,
            includeOrgSignature = includeOrgSignature
        )

        val launched = if (channel == MessageChannel.SMS) {
            if (phones.isEmpty()) {
                emitToast("لا توجد أرقام جوال مسجلة لدى المستلمين المختارين")
                return
            }
            MessagingHelper.launchGroupSms(context, phones, batchMessage)
        } else {
            MessagingHelper.launchGroupWhatsAppBroadcast(context, batchMessage)
        }

        if (launched) {
            viewModelScope.launch {
                repo.logMessageSent(
                    MessageLogEntity(
                        activityId = act.id,
                        accountId = null,
                        recipientName = "إرسال جماعي (${targets.size} حساب)",
                        recipientPhone = phones.take(3).joinToString(", "),
                        channel = channel,
                        messageBody = batchMessage
                    )
                )
            }
            emitToast("تم تجهيز الرسالة الجماعية لـ ${targets.size} مستلم بضغطة زر")
        } else {
            emitToast("تعذر فتح تطبيق المراسلة الجماعية")
        }
    }
}
