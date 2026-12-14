package com.example.ui

import android.accounts.AccountManager
import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.painterResource
import com.example.R
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockClock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MoneyOff
import androidx.compose.material.icons.filled.PauseCircle
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RequestQuote
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCartCheckout
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.InvoiceType
import com.example.data.local.PartyType
import com.example.data.local.UserRole
import com.example.domain.ActivityType
import com.example.domain.ActivityUiConfig
import com.example.domain.AppFeatureKey
import com.example.domain.AppLanguage
import com.example.domain.AppSectionKey
import com.example.domain.HomeTileGroup
import com.example.domain.HomeTileKey
import com.example.domain.LocalTajerStrings
import com.example.domain.UiConfigPreset
import com.example.domain.labels
import com.example.ui.components.CustomizeSectionHiddenMenuDialog
import com.example.ui.components.DriveBackupsManagerDialog
import com.example.ui.components.DriveDecryptPasswordDialog
import com.example.ui.components.ExcelImportPreviewDialog
import com.example.ui.components.InvoiceReceiptDialog
import com.example.ui.components.LocalEncryptedRestorePasswordDialog
import com.example.ui.components.OverflowMenuAction
import com.example.ui.components.OverflowMenuButton
import com.example.ui.components.PdfPreviewDialog
import com.example.ui.components.PinLockScreen
import com.example.ui.components.RealisticIconBadge
import com.example.ui.screens.AboutGuideScreen
import com.example.ui.screens.AccountsScreen
import com.example.ui.screens.ActivationScreen
import com.example.ui.screens.BackupScreen
import com.example.ui.screens.BulkSendQueueDialog
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DisclaimerScreen
import com.example.ui.screens.EmailBackupScreen
import com.example.ui.screens.ExpensesScreen
import com.example.ui.screens.GoogleDriveBackupScreen
import com.example.ui.screens.GuideScreen
import com.example.ui.screens.InventoryScreen
import com.example.ui.screens.LocalBackupScreen
import com.example.ui.screens.MessagingScreen
import com.example.ui.screens.PosInvoicesScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SetupWizardScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StatementOfAccountDialog
import com.example.ui.screens.SubscriptionExpiredDialog
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.LocalTajerColors
import com.example.ui.theme.TajerDeepBlue
import com.example.ui.theme.TajerDeepBlueSoft
import com.example.ui.theme.TajerGoldSoft
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.visualSet
import com.example.util.ExcelSection
import com.example.util.GoogleDriveAuthManager
import com.example.util.OnboardingPrefs
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TajerProApp(viewModel: MainViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val isLoading by viewModel.isLoadingInitial.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val allActivities by viewModel.allActivities.collectAsStateWithLifecycle()
    val activeActivity by viewModel.activeActivity.collectAsStateWithLifecycle()
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val appLanguage by viewModel.appLanguage.collectAsStateWithLifecycle()
    val showDecimals by viewModel.showDecimals.collectAsStateWithLifecycle()
    val activeCurrencies by viewModel.activeCurrencies.collectAsStateWithLifecycle()
    val uiConfig by viewModel.activeUiConfig.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val isSessionLocked by viewModel.isSessionLocked.collectAsStateWithLifecycle()
    val backupProgress by viewModel.backupProgress.collectAsStateWithLifecycle()
    val driveUiState by viewModel.driveUiState.collectAsStateWithLifecycle()
    val localEncryptedRestore by viewModel.localEncryptedRestore.collectAsStateWithLifecycle()
    val isSendingEmailBackup by viewModel.isSendingEmailBackup.collectAsStateWithLifecycle()
    val activeDbCounts by viewModel.activeDbCounts.collectAsStateWithLifecycle()
    val isReadOnly by viewModel.isReadOnly.collectAsStateWithLifecycle()
    val licenseStatus by viewModel.licenseStatus.collectAsStateWithLifecycle()
    val showSubscriptionExpiredDialog by viewModel.showSubscriptionExpiredDialog.collectAsStateWithLifecycle()
    val semantic = LocalTajerColors.current
    val s = LocalTajerStrings.current

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshLicenseStatus()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    var splashCompleted by remember { mutableStateOf(OnboardingPrefs.isSplashCompleted(context)) }
    var welcomeShown by remember { mutableStateOf(OnboardingPrefs.isWelcomeSeen(context)) }
    var disclaimerAccepted by remember { mutableStateOf(OnboardingPrefs.isDisclaimerAccepted(context)) }

    var currentDest by remember { mutableStateOf(MainDestination.DASHBOARD) }
    var lastOpenedHomeTile by remember { mutableStateOf<HomeTileKey?>(null) }
    var showCustomizeBottomBarDialog by remember { mutableStateOf(false) }
    var sectionSearchVisible by remember { mutableStateOf(false) }
    var showAddActivityWizard by remember { mutableStateOf(false) }
    var pendingSectionAction by remember { mutableStateOf<String?>(null) }
    var triggerDashboardShiftDialog by remember { mutableStateOf(false) }
    var showCustomizeHiddenMenuForSection by remember { mutableStateOf<AppSectionKey?>(null) }

    LaunchedEffect(currentDest) {
        sectionSearchVisible = false
        if (currentDest == MainDestination.DASHBOARD) {
            lastOpenedHomeTile = null
        }
    }

    // Pending SAF action state
    var pendingExcelSection by remember { mutableStateOf(ExcelSection.INVENTORY) }

    val googleAccountPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { res ->
        if (res.resultCode == Activity.RESULT_OK) {
            val email = res.data?.getStringExtra(AccountManager.KEY_ACCOUNT_NAME).orEmpty()
            if (email.isNotBlank()) {
                viewModel.connectGoogleAccount(context, email)
            }
        }
    }

    val googleDriveConsentLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { res ->
        viewModel.handleDriveConsentResult(context, res.resultCode == Activity.RESULT_OK)
    }

    val googleDriveResolutionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { res ->
        viewModel.handleDriveIntentSenderResult(context, res.resultCode, res.data)
    }

    LaunchedEffect(driveUiState.pendingConsentIntent) {
        val intent = driveUiState.pendingConsentIntent ?: return@LaunchedEffect
        googleDriveConsentLauncher.launch(intent)
    }

    LaunchedEffect(driveUiState.pendingResolutionSender) {
        val sender = driveUiState.pendingResolutionSender ?: return@LaunchedEffect
        googleDriveResolutionLauncher.launch(IntentSenderRequest.Builder(sender).build())
    }

    val createExcelExportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    ) { uri ->
        if (uri != null) viewModel.exportExcelSection(context, pendingExcelSection, uri)
    }

    val createExcelTemplateLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    ) { uri ->
        if (uri != null) viewModel.downloadBlankTemplate(context, pendingExcelSection, uri)
    }

    val openExcelImportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) viewModel.prepareExcelImport(context, pendingExcelSection, uri)
    }

    val createJsonBackupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) viewModel.exportJsonBackup(context, uri)
    }

    val openJsonRestoreLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) viewModel.restoreJsonBackup(context, uri)
    }

    val savePreviewPdfLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null) viewModel.savePreviewPdfToUri(context, uri)
    }

    LaunchedEffect(Unit) {
        viewModel.toastEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    LaunchedEffect(isAdmin) {
        if (!isAdmin && currentDest in listOf(
                MainDestination.REPORTS,
                MainDestination.EXPENSES,
                MainDestination.BACKUP,
                MainDestination.BACKUP_DRIVE,
                MainDestination.BACKUP_EMAIL,
                MainDestination.BACKUP_LOCAL,
                MainDestination.SETTINGS
            )
        ) {
            currentDest = MainDestination.DASHBOARD
        }
    }

    LaunchedEffect(currentDest, activeActivity?.id, settings?.multiActivityEnabled) {
        if (currentDest == MainDestination.REPORTS && (settings?.multiActivityEnabled == true)) {
            viewModel.refreshAllActivitiesSummary()
        }
    }

    if (isLoading) {
        Surface(modifier = Modifier.fillMaxSize()) {}
        return
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (!splashCompleted) {
            SplashScreen(
                onStartUsingClick = {
                    splashCompleted = true
                }
            )
        } else if (!welcomeShown) {
            WelcomeScreen(
                isFullScreen = true,
                onStartNow = {
                    welcomeShown = true
                }
            )
        } else if (!disclaimerAccepted) {
            DisclaimerScreen(
                isFullScreen = true,
                onAcceptAndContinue = {
                    disclaimerAccepted = true
                }
            )
        } else if (activeActivity == null || showAddActivityWizard) {
            SetupWizardScreen(
                isAddingAdditionalActivity = showAddActivityWizard,
                selectedLanguage = appLanguage,
                onLanguageChange = viewModel::setAppLanguage,
                onCancelAdd = if (showAddActivityWizard) { { showAddActivityWizard = false } } else null,
                onComplete = { bName, sName, phones, addr, curr, type, sample ->
                    viewModel.createActivity(
                        businessName = bName,
                        senderName = sName,
                        phoneNumbers = phones,
                        businessAddress = addr,
                        currencySymbol = curr,
                        activityType = type,
                        loadSampleData = sample
                    )
                    showAddActivityWizard = false
                    currentDest = MainDestination.DASHBOARD
                }
            )
        } else if (isSessionLocked && (settings?.rbacEnabled == true)) {
            val act = activeActivity!!
            PinLockScreen(
                businessName = act.businessName,
                initialRole = settings?.activeRole ?: UserRole.ADMIN,
                onUnlock = { role, pin -> viewModel.unlockWithRole(role, pin) }
            )
        } else {
            val act = activeActivity!!

    val actType = ActivityType.fromCode(act.activityType)
    val labels = actType.labels()
    val multiEnabled = settings?.multiActivityEnabled ?: false
    val rbacEnabled = settings?.rbacEnabled ?: false
    val defaultThermalWidth = settings?.thermalWidthMm ?: 80

    val posTabEnabled = uiConfig.isEnabledAnywhere(AppFeatureKey.TAB_POS, actType)
    val accountsTabEnabled = uiConfig.isEnabledAnywhere(AppFeatureKey.TAB_ACCOUNTS, actType)
    val inventoryTabEnabled = uiConfig.isEnabledAnywhere(AppFeatureKey.TAB_INVENTORY, actType)
    val reportsTabEnabled = uiConfig.isEnabledAnywhere(AppFeatureKey.TAB_REPORTS, actType)
    val expensesTabEnabled = uiConfig.isEnabledAnywhere(AppFeatureKey.TAB_EXPENSES, actType)
    val messagingTabEnabled = uiConfig.isEnabledAnywhere(AppFeatureKey.TAB_MESSAGING, actType)
    val aboutTabEnabled = uiConfig.isEnabledAnywhere(AppFeatureKey.TAB_ABOUT, actType)

    LaunchedEffect(currentDest, uiConfig, act.id) {
        val allowed = when (currentDest) {
            MainDestination.POS -> posTabEnabled
            MainDestination.ACCOUNTS -> accountsTabEnabled
            MainDestination.INVENTORY -> inventoryTabEnabled
            MainDestination.REPORTS -> reportsTabEnabled && isAdmin
            MainDestination.EXPENSES -> expensesTabEnabled && isAdmin
            MainDestination.MESSAGING -> messagingTabEnabled
            MainDestination.ABOUT -> aboutTabEnabled
            MainDestination.BACKUP,
            MainDestination.BACKUP_DRIVE,
            MainDestination.BACKUP_EMAIL,
            MainDestination.BACKUP_LOCAL -> isAdmin
            MainDestination.WELCOME,
            MainDestination.GUIDE,
            MainDestination.DISCLAIMER,
            MainDestination.ACTIVATION -> true
            MainDestination.SETTINGS -> isAdmin
            MainDestination.DASHBOARD -> true
        }
        if (!allowed) currentDest = MainDestination.DASHBOARD
    }

    val currentSectionKey: AppSectionKey? = when (currentDest) {
        MainDestination.DASHBOARD -> AppSectionKey.DASHBOARD
        MainDestination.POS -> AppSectionKey.POS
        MainDestination.ACCOUNTS -> AppSectionKey.ACCOUNTS
        MainDestination.INVENTORY -> AppSectionKey.INVENTORY
        MainDestination.EXPENSES -> AppSectionKey.EXPENSES
        MainDestination.REPORTS -> AppSectionKey.REPORTS
        MainDestination.MESSAGING -> AppSectionKey.MESSAGING
        MainDestination.ABOUT -> AppSectionKey.ABOUT
        MainDestination.BACKUP,
        MainDestination.BACKUP_DRIVE,
        MainDestination.BACKUP_EMAIL,
        MainDestination.BACKUP_LOCAL,
        MainDestination.WELCOME,
        MainDestination.GUIDE,
        MainDestination.DISCLAIMER,
        MainDestination.ACTIVATION,
        MainDestination.SETTINGS -> null
    }

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    var showActivitySwitcherMenu by remember { mutableStateOf(false) }

    val navigateBackStep: () -> Unit = {
        when (currentDest) {
            MainDestination.BACKUP_DRIVE,
            MainDestination.BACKUP_EMAIL,
            MainDestination.BACKUP_LOCAL -> currentDest = MainDestination.BACKUP
            else -> currentDest = MainDestination.DASHBOARD
        }
    }

    BackHandler(enabled = currentDest != MainDestination.DASHBOARD || drawerState.isOpen) {
        if (drawerState.isOpen) {
            scope.launch { drawerState.close() }
        } else {
            navigateBackStep()
        }
    }

    val destinationColors: @Composable (MainDestination) -> Pair<Color, Color> = { dest ->
        when (dest) {
            MainDestination.DASHBOARD -> MaterialTheme.colorScheme.primary to semantic.infoBlueContainer
            MainDestination.POS -> semantic.profitGreen to semantic.profitGreenContainer
            MainDestination.ACCOUNTS -> semantic.infoBlue to semantic.infoBlueContainer
            MainDestination.INVENTORY -> semantic.tealMedical to semantic.tealMedicalContainer
            MainDestination.EXPENSES -> semantic.debtRed to semantic.debtRedContainer
            MainDestination.REPORTS -> semantic.accentPurple to semantic.accentPurpleContainer
            MainDestination.MESSAGING -> semantic.profitGreen to semantic.profitGreenContainer
            MainDestination.BACKUP,
            MainDestination.BACKUP_DRIVE -> semantic.infoBlue to semantic.infoBlueContainer
            MainDestination.BACKUP_EMAIL -> semantic.accentPurple to semantic.accentPurpleContainer
            MainDestination.BACKUP_LOCAL -> semantic.profitGreen to semantic.profitGreenContainer
            MainDestination.WELCOME -> TajerDeepBlue to TajerGoldSoft
            MainDestination.GUIDE -> TajerDeepBlue to TajerDeepBlueSoft
            MainDestination.DISCLAIMER -> semantic.warningAmber to semantic.warningAmberContainer
            MainDestination.SETTINGS -> semantic.warningAmber to semantic.warningAmberContainer
            MainDestination.ACTIVATION -> semantic.profitGreen to semantic.profitGreenContainer
            MainDestination.ABOUT -> MaterialTheme.colorScheme.secondary to semantic.subtleSurface
        }
    }

    val visuals = actType.visualSet()
    val openHomeTile: (HomeTileKey) -> Unit = { key ->
        lastOpenedHomeTile = key
        when (key) {
            HomeTileKey.NEW_SALE -> {
                viewModel.setPosInvoiceType(InvoiceType.SALE)
                pendingSectionAction = "POS_ENTRY_TAB"
                currentDest = MainDestination.POS
            }
            HomeTileKey.NEW_PURCHASE -> {
                viewModel.setPosInvoiceType(InvoiceType.PURCHASE)
                pendingSectionAction = "POS_ENTRY_TAB"
                currentDest = MainDestination.POS
            }
            HomeTileKey.DEBT_SETTLEMENT -> {
                viewModel.setAccountPartyTab(PartyType.CUSTOMER)
                viewModel.setAccountBalanceFilter("DEBTORS")
                pendingSectionAction = "ACC_PARTIES_TAB"
                currentDest = MainDestination.ACCOUNTS
            }
            HomeTileKey.CASH_EXPENSE -> {
                pendingSectionAction = "EXP_OPEN_ADD"
                currentDest = MainDestination.EXPENSES
            }
            HomeTileKey.RECEIVABLES_DUE -> {
                viewModel.setAccountPartyTab(PartyType.CUSTOMER)
                viewModel.setAccountBalanceFilter("DEBTORS")
                pendingSectionAction = "ACC_PARTIES_TAB"
                currentDest = MainDestination.ACCOUNTS
            }
            HomeTileKey.PAYABLES_DUE -> {
                viewModel.setAccountPartyTab(PartyType.SUPPLIER)
                viewModel.setAccountBalanceFilter("DEBTORS")
                pendingSectionAction = "ACC_PARTIES_TAB"
                currentDest = MainDestination.ACCOUNTS
            }
            HomeTileKey.SUPPLIERS_STORES -> {
                viewModel.setAccountPartyTab(PartyType.SUPPLIER)
                viewModel.setAccountBalanceFilter("ALL")
                pendingSectionAction = "ACC_PARTIES_TAB"
                currentDest = MainDestination.ACCOUNTS
            }
            HomeTileKey.OPERATIONS_LOG -> {
                viewModel.setInvoiceFilter("ALL")
                pendingSectionAction = "POS_ARCHIVE_TAB"
                currentDest = MainDestination.POS
            }
            HomeTileKey.CREDIT_PURCHASES_LOG -> {
                viewModel.setInvoiceFilter("CREDIT_PURCHASE")
                pendingSectionAction = "POS_ARCHIVE_TAB"
                currentDest = MainDestination.POS
            }
            HomeTileKey.PAYMENTS_LOG -> {
                pendingSectionAction = "ACC_VOUCHERS_TAB"
                currentDest = MainDestination.ACCOUNTS
            }
            HomeTileKey.CASH_EXPENSES_LOG -> {
                pendingSectionAction = "EXP_LIST_TAB"
                currentDest = MainDestination.EXPENSES
            }
            HomeTileKey.INVENTORY -> {
                viewModel.setItemFilter("ALL")
                currentDest = MainDestination.INVENTORY
            }
            HomeTileKey.REPORTS -> currentDest = MainDestination.REPORTS
            HomeTileKey.MESSAGING -> currentDest = MainDestination.MESSAGING
            HomeTileKey.BACKUP -> currentDest = MainDestination.BACKUP
            HomeTileKey.SETTINGS -> currentDest = MainDestination.SETTINGS
        }
    }

    val isDarkTheme = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val bottomBarBg = if (isDarkTheme) {
        lerp(MaterialTheme.colorScheme.surface, Color.Black, 0.36f)
    } else {
        lerp(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurface, 0.08f)
    }

    val allowedBottomBarTiles = remember(uiConfig, isAdmin) {
        uiConfig.resolvedBottomBarTiles().filter { key ->
            when (key) {
                HomeTileKey.NEW_PURCHASE,
                HomeTileKey.CASH_EXPENSE,
                HomeTileKey.PAYABLES_DUE,
                HomeTileKey.SUPPLIERS_STORES,
                HomeTileKey.CREDIT_PURCHASES_LOG,
                HomeTileKey.CASH_EXPENSES_LOG,
                HomeTileKey.REPORTS,
                HomeTileKey.BACKUP,
                HomeTileKey.SETTINGS -> isAdmin
                else -> true
            }
        }
    }

    fun tileVisualSpec(key: HomeTileKey): Triple<ImageVector, Color, Color> = when (key) {
        HomeTileKey.NEW_SALE -> Triple(visuals.posIcon, semantic.profitGreen, semantic.profitGreenContainer)
        HomeTileKey.NEW_PURCHASE -> Triple(Icons.Default.AddShoppingCart, semantic.warningAmber, semantic.warningAmberContainer)
        HomeTileKey.DEBT_SETTLEMENT -> Triple(Icons.Default.Payments, semantic.infoBlue, semantic.infoBlueContainer)
        HomeTileKey.CASH_EXPENSE -> Triple(Icons.Default.AccountBalanceWallet, semantic.debtRed, semantic.debtRedContainer)
        HomeTileKey.RECEIVABLES_DUE -> Triple(Icons.Default.ArrowDownward, semantic.profitGreen, semantic.profitGreenContainer)
        HomeTileKey.PAYABLES_DUE -> Triple(Icons.Default.ArrowUpward, semantic.debtRed, semantic.debtRedContainer)
        HomeTileKey.SUPPLIERS_STORES -> Triple(Icons.Default.Store, semantic.accentPurple, semantic.accentPurpleContainer)
        HomeTileKey.OPERATIONS_LOG -> Triple(Icons.AutoMirrored.Filled.ReceiptLong, semantic.infoBlue, semantic.infoBlueContainer)
        HomeTileKey.CREDIT_PURCHASES_LOG -> Triple(Icons.Default.ShoppingBag, semantic.warningAmber, semantic.warningAmberContainer)
        HomeTileKey.PAYMENTS_LOG -> Triple(Icons.Default.Receipt, semantic.tealMedical, semantic.tealMedicalContainer)
        HomeTileKey.CASH_EXPENSES_LOG -> Triple(Icons.Default.MoneyOff, semantic.debtRed, semantic.debtRedContainer)
        HomeTileKey.INVENTORY -> Triple(visuals.itemIcon, semantic.tealMedical, semantic.tealMedicalContainer)
        HomeTileKey.REPORTS -> Triple(visuals.reportIcon, semantic.accentPurple, semantic.accentPurpleContainer)
        HomeTileKey.MESSAGING -> Triple(visuals.broadcastIcon, semantic.profitGreen, semantic.profitGreenContainer)
        HomeTileKey.BACKUP -> Triple(Icons.Default.Backup, semantic.infoBlue, semantic.infoBlueContainer)
        HomeTileKey.SETTINGS -> Triple(Icons.Default.Settings, visuals.accentColor, visuals.softContainer)
    }

    fun isBottomTileSelected(key: HomeTileKey): Boolean {
        if (currentDest == MainDestination.DASHBOARD) return false
        if (lastOpenedHomeTile != null) return lastOpenedHomeTile == key
        return when (key) {
            HomeTileKey.NEW_SALE -> currentDest == MainDestination.POS
            HomeTileKey.DEBT_SETTLEMENT -> currentDest == MainDestination.ACCOUNTS
            HomeTileKey.CASH_EXPENSE -> currentDest == MainDestination.EXPENSES
            HomeTileKey.INVENTORY -> currentDest == MainDestination.INVENTORY
            HomeTileKey.REPORTS -> currentDest == MainDestination.REPORTS
            HomeTileKey.MESSAGING -> currentDest == MainDestination.MESSAGING
            HomeTileKey.BACKUP -> currentDest in setOf(
                MainDestination.BACKUP,
                MainDestination.BACKUP_DRIVE,
                MainDestination.BACKUP_EMAIL,
                MainDestination.BACKUP_LOCAL
            )
            HomeTileKey.SETTINGS -> currentDest == MainDestination.SETTINGS
            else -> false
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier
                    .width(304.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_tajer_pro_logo),
                        contentDescription = "شعار تاجر برو",
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = s.appName,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${act.businessName} • ${act.currencySymbol}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (rbacEnabled) {
                            Text(
                                text = "المستخدم: ${if (isAdmin) "المدير / المالك" else "الكاشير / الموظف"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }

                // Quick Language Switcher in Drawer
                Surface(
                    color = semantic.infoBlueContainer.copy(alpha = 0.35f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.Default.Language,
                                contentDescription = null,
                                tint = semantic.infoBlue,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                s.languageLabel,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = semantic.infoBlue
                            )
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            AppLanguage.entries.forEach { lang ->
                                val selectedLang = appLanguage == lang
                                FilterChip(
                                    selected = selectedLang,
                                    onClick = {
                                        if (isReadOnly) viewModel.openSubscriptionExpiredDialog()
                                        else viewModel.setAppLanguage(lang)
                                    },
                                    label = {
                                        Text(
                                            lang.nativeName,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    modifier = Modifier
                                        .heightIn(min = 40.dp)
                                        .testTag("drawer_lang_${lang.code}")
                                )
                            }
                        }
                    }
                }

                if (isAdmin) {
                    val activePreset = uiConfig.detectActivePreset(actType)
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                s.quickModeTitle,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                UiConfigPreset.entries.forEach { preset ->
                                    val isSelected = activePreset == preset
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = {
                                            if (isReadOnly) {
                                                viewModel.openSubscriptionExpiredDialog()
                                            } else {
                                                viewModel.updateActivityUiConfig(act.id, ActivityUiConfig.forPreset(preset, actType))
                                                viewModel.emitToast(
                                                    when (preset) {
                                                        UiConfigPreset.SIMPLE_EASY -> s.modeSimple
                                                        UiConfigPreset.PRO_BALANCED -> s.modeBalanced
                                                        UiConfigPreset.SHOW_ALL -> s.modeAll
                                                    }
                                                )
                                            }
                                        },
                                        leadingIcon = if (isSelected) {
                                            { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                        } else null,
                                        label = {
                                            Text(
                                                when (preset) {
                                                    UiConfigPreset.SIMPLE_EASY -> s.modeSimple
                                                    UiConfigPreset.PRO_BALANCED -> s.modeBalanced
                                                    UiConfigPreset.SHOW_ALL -> s.modeAll
                                                },
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        },
                                        modifier = Modifier.heightIn(min = 40.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                val drawerItems = buildList {
                    add(Triple(MainDestination.DASHBOARD, Icons.Default.Dashboard, MainDestination.DASHBOARD.localizedTitle(s)))
                    if (posTabEnabled) add(Triple(MainDestination.POS, Icons.Default.PointOfSale, MainDestination.POS.localizedTitle(s)))
                    if (accountsTabEnabled) add(Triple(MainDestination.ACCOUNTS, Icons.Default.People, MainDestination.ACCOUNTS.localizedTitle(s)))
                    if (inventoryTabEnabled) add(Triple(MainDestination.INVENTORY, Icons.Default.Inventory2, MainDestination.INVENTORY.localizedTitle(s)))
                    if (isAdmin && expensesTabEnabled) {
                        add(Triple(MainDestination.EXPENSES, Icons.Default.Payments, MainDestination.EXPENSES.localizedTitle(s)))
                    }
                    if (isAdmin && reportsTabEnabled) {
                        add(Triple(MainDestination.REPORTS, Icons.Default.Assessment, MainDestination.REPORTS.localizedTitle(s)))
                    }
                    if (messagingTabEnabled) {
                        add(Triple(MainDestination.MESSAGING, Icons.Default.Campaign, MainDestination.MESSAGING.localizedTitle(s)))
                    }
                    if (isAdmin) {
                        add(Triple(MainDestination.BACKUP, Icons.Default.CloudUpload, MainDestination.BACKUP.localizedTitle(s)))
                        add(Triple(MainDestination.SETTINGS, Icons.Default.Settings, MainDestination.SETTINGS.localizedTitle(s)))
                    }
                    add(Triple(MainDestination.ACTIVATION, Icons.Default.Key, MainDestination.ACTIVATION.localizedTitle(s)))
                    add(Triple(MainDestination.GUIDE, Icons.Default.MenuBook, MainDestination.GUIDE.localizedTitle(s)))
                    add(Triple(MainDestination.DISCLAIMER, Icons.Default.Gavel, MainDestination.DISCLAIMER.localizedTitle(s)))
                    add(Triple(MainDestination.WELCOME, Icons.Default.Verified, MainDestination.WELCOME.localizedTitle(s)))
                    if (aboutTabEnabled) {
                        add(Triple(MainDestination.ABOUT, Icons.Default.Info, MainDestination.ABOUT.localizedTitle(s)))
                    }
                }

                drawerItems.forEach { (dest, icon, title) ->
                    val (tint, bg) = destinationColors(dest)
                    val isDrawerSelected = currentDest == dest || (
                        dest == MainDestination.BACKUP && currentDest in setOf(
                            MainDestination.BACKUP_DRIVE,
                            MainDestination.BACKUP_EMAIL,
                            MainDestination.BACKUP_LOCAL
                        )
                    )
                    NavigationDrawerItem(
                        label = { Text(title, maxLines = 2) },
                        selected = isDrawerSelected,
                        icon = {
                            RealisticIconBadge(
                                icon = icon,
                                iconTint = tint,
                                containerColor = bg,
                                size = 34.dp,
                                iconSize = 18.dp
                            )
                        },
                        onClick = {
                            currentDest = dest
                            scope.launch { drawerState.close() }
                        },
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
                    )
                }

                if (isAdmin && currentSectionKey != null) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                    NavigationDrawerItem(
                        label = { Text("تخصيص القائمة المخفية ⋮ لهذا القسم", maxLines = 2) },
                        selected = false,
                        icon = {
                            RealisticIconBadge(
                                icon = Icons.Default.Tune,
                                iconTint = semantic.accentPurple,
                                containerColor = semantic.accentPurpleContainer,
                                size = 34.dp,
                                iconSize = 18.dp
                            )
                        },
                        onClick = {
                            scope.launch { drawerState.close() }
                            if (isReadOnly) viewModel.openSubscriptionExpiredDialog()
                            else showCustomizeHiddenMenuForSection = currentSectionKey
                        },
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
                    )
                }

                if (rbacEnabled) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                    NavigationDrawerItem(
                        label = { Text("تبديل المستخدم / قفل الشاشة", maxLines = 2) },
                        selected = false,
                        icon = {
                            RealisticIconBadge(
                                icon = Icons.Default.Lock,
                                iconTint = semantic.debtRed,
                                containerColor = semantic.debtRedContainer,
                                size = 34.dp,
                                iconSize = 18.dp
                            )
                        },
                        onClick = {
                            scope.launch { drawerState.close() }
                            viewModel.lockScreen()
                        },
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
                    )
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    ) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                Surface(
                    color = bottomBarBg,
                    tonalElevation = 6.dp,
                    shadowElevation = 10.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("app_bottom_bar")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                    ) {
                        HorizontalDivider(
                            thickness = 1.dp,
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.85f)
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .horizontalScroll(rememberScrollState()),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val homeSelected = currentDest == MainDestination.DASHBOARD
                                Surface(
                                    onClick = { currentDest = MainDestination.DASHBOARD },
                                    color = if (homeSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.9f)
                                    else Color.Transparent,
                                    shape = RoundedCornerShape(14.dp),
                                    border = if (homeSelected) BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)) else null,
                                    modifier = Modifier
                                        .widthIn(min = 66.dp, max = 92.dp)
                                        .heightIn(min = 50.dp)
                                        .testTag("bottom_bar_dashboard")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        RealisticIconBadge(
                                            icon = Icons.Default.Dashboard,
                                            iconTint = MaterialTheme.colorScheme.primary,
                                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                                            size = 30.dp,
                                            iconSize = 16.dp
                                        )
                                        Text(
                                            text = s.navDashboard,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (homeSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (homeSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                allowedBottomBarTiles.forEach { key ->
                                    val (icon, tint, container) = tileVisualSpec(key)
                                    val selected = isBottomTileSelected(key)
                                    Surface(
                                        onClick = { openHomeTile(key) },
                                        color = if (selected) container.copy(alpha = 0.78f) else Color.Transparent,
                                        shape = RoundedCornerShape(14.dp),
                                        border = if (selected) BorderStroke(1.2.dp, tint.copy(alpha = 0.7f)) else null,
                                        modifier = Modifier
                                            .widthIn(min = 66.dp, max = 96.dp)
                                            .heightIn(min = 50.dp)
                                            .testTag("bottom_bar_tile_${key.code.lowercase()}")
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            RealisticIconBadge(
                                                icon = icon,
                                                iconTint = tint,
                                                containerColor = container,
                                                size = 30.dp,
                                                iconSize = 16.dp
                                            )
                                            Text(
                                                text = key.defaultTitleAr,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (selected) tint else MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }

                            Surface(
                                onClick = {
                                    if (isReadOnly) viewModel.openSubscriptionExpiredDialog()
                                    else showCustomizeBottomBarDialog = true
                                },
                                color = MaterialTheme.colorScheme.primary,
                                shape = RoundedCornerShape(14.dp),
                                shadowElevation = 4.dp,
                                modifier = Modifier
                                    .heightIn(min = 50.dp)
                                    .minimumInteractiveComponentSize()
                                    .testTag("customize_bottom_bar_button")
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "إضافة أو تخصيص أيقونات الشريط السفلي",
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "تخصيص",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    navigationIcon = {
                        if (currentDest == MainDestination.DASHBOARD) {
                            IconButton(
                                onClick = { scope.launch { drawerState.open() } },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("drawer_menu_button")
                            ) {
                                Icon(Icons.Default.Menu, contentDescription = "فتح القائمة")
                            }
                        } else {
                            IconButton(
                                onClick = navigateBackStep,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("top_back_to_home_button")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                            }
                        }
                    },
                    title = {
                        Column {
                            Text(
                                text = currentDest.localizedTitle(s),
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${act.businessName} • ${act.currencySymbol}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1
                            )
                        }
                    },
                    actions = {
                        val supportsTopSearch = currentDest in setOf(
                            MainDestination.POS,
                            MainDestination.ACCOUNTS,
                            MainDestination.INVENTORY,
                            MainDestination.EXPENSES,
                            MainDestination.REPORTS
                        )
                        if (supportsTopSearch) {
                            IconButton(
                                onClick = { sectionSearchVisible = !sectionSearchVisible },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("top_search_toggle_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "البحث والفلترة بالتاريخ",
                                    tint = if (sectionSearchVisible) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (currentDest == MainDestination.DASHBOARD && multiEnabled && allActivities.size > 1 && isAdmin) {
                            IconButton(
                                onClick = { showActivitySwitcherMenu = true },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Default.SwapHoriz, contentDescription = "تبديل النشاط")
                            }
                            DropdownMenu(
                                expanded = showActivitySwitcherMenu,
                                onDismissRequest = { showActivitySwitcherMenu = false }
                            ) {
                                allActivities.forEach { a ->
                                    DropdownMenuItem(
                                        modifier = Modifier.heightIn(min = 48.dp),
                                        text = { Text("${a.businessName} (${ActivityType.fromCode(a.activityType).titleAr})") },
                                        onClick = {
                                            showActivitySwitcherMenu = false
                                            viewModel.switchActivity(a.id)
                                        }
                                    )
                                }
                            }
                        }

                        val sectionForExcel = when (currentDest) {
                            MainDestination.ACCOUNTS -> ExcelSection.ACCOUNTS
                            MainDestination.EXPENSES -> ExcelSection.EXPENSES
                            MainDestination.REPORTS -> ExcelSection.REPORTS
                            else -> ExcelSection.INVENTORY
                        }
                        val heldCountTop by viewModel.heldCarts.collectAsStateWithLifecycle()
                        val lowStockTop by viewModel.lowStockItems.collectAsStateWithLifecycle()
                        val expiringTop by viewModel.expiringItems.collectAsStateWithLifecycle()
                        val topMenuActions = buildList {
                            when (currentDest) {
                                MainDestination.DASHBOARD -> {
                                    if (isAdmin && uiConfig.isInHiddenMenu(AppFeatureKey.DASH_SHIFT_CLOSING, actType)) {
                                        add(
                                            OverflowMenuAction("إقفال الوردية اليومي", Icons.Default.LockClock, semantic.accentPurple) {
                                                if (isReadOnly) viewModel.openSubscriptionExpiredDialog()
                                                else triggerDashboardShiftDialog = true
                                            }
                                        )
                                    }
                                    if (uiConfig.isInHiddenMenu(AppFeatureKey.DASH_EXPIRY_RADAR, actType)) {
                                        add(
                                            OverflowMenuAction("استعراض تقرير الصلاحية PDF (${expiringTop.size})", Icons.Default.PictureAsPdf, semantic.debtRed) {
                                                viewModel.previewExpiringItemsPdf(context)
                                            }
                                        )
                                    }
                                }
                                MainDestination.POS -> {
                                    if (uiConfig.isInHiddenMenu(AppFeatureKey.POS_BARCODE_SCAN, actType)) {
                                        add(
                                            OverflowMenuAction("مسح الباركود بالكاميرا", Icons.Default.QrCodeScanner, semantic.infoBlue) {
                                                pendingSectionAction = "POS_SCAN"
                                            }
                                        )
                                    }
                                    if (uiConfig.isInHiddenMenu(AppFeatureKey.POS_HOLD_CART, actType)) {
                                        add(
                                            OverflowMenuAction("تعليق الفاتورة الحالية", Icons.Default.PauseCircle, semantic.warningAmber) {
                                                pendingSectionAction = "POS_HOLD_CURRENT"
                                            }
                                        )
                                        add(
                                            OverflowMenuAction("الفواتير المعلقة (${heldCountTop.size})", Icons.Default.PlayCircle, semantic.infoBlue) {
                                                pendingSectionAction = "POS_HELD_LIST"
                                            }
                                        )
                                    }
                                    if (uiConfig.isInHiddenMenu(AppFeatureKey.POS_INVOICE_MODES, actType)) {
                                        add(
                                            OverflowMenuAction("وضع فاتورة بيع", Icons.Default.PointOfSale, semantic.profitGreen) {
                                                pendingSectionAction = "POS_MODE_SALE"
                                            }
                                        )
                                        if (isAdmin) {
                                            add(
                                                OverflowMenuAction("وضع فاتورة مشتريات", Icons.Default.ShoppingCartCheckout, semantic.debtRed) {
                                                    pendingSectionAction = "POS_MODE_PURCHASE"
                                                }
                                            )
                                            add(
                                                OverflowMenuAction("وضع التالف والهالك", Icons.Default.Cancel, semantic.debtRed) {
                                                    pendingSectionAction = "POS_MODE_SPOILAGE"
                                                }
                                            )
                                        }
                                        add(
                                            OverflowMenuAction("تبديل عرض سعر / فاتورة", Icons.Default.RequestQuote, semantic.accentPurple) {
                                                pendingSectionAction = "POS_MODE_QUOTE"
                                            }
                                        )
                                    }
                                }
                                MainDestination.ACCOUNTS -> {
                                    if (uiConfig.isInHiddenMenu(AppFeatureKey.ACC_BATCH_BILLING, actType) && isAdmin) {
                                        add(
                                            OverflowMenuAction("قيد رسوم / اشتراك جماعي", Icons.Default.Groups, semantic.accentPurple) {
                                                pendingSectionAction = "ACC_BATCH_BILLING"
                                            }
                                        )
                                    }
                                    if (uiConfig.isInHiddenMenu(AppFeatureKey.ACC_SUMMARY_CARD, actType)) {
                                        add(
                                            OverflowMenuAction("استعراض أرصدة الحسابات PDF", Icons.Default.PictureAsPdf, semantic.infoBlue) {
                                                viewModel.previewBalancesPdf(context, "ALL")
                                            }
                                        )
                                    }
                                }
                                MainDestination.INVENTORY -> {
                                    if (isAdmin && uiConfig.isInHiddenMenu(AppFeatureKey.INV_QUICK_TOOLS, actType)) {
                                        add(
                                            OverflowMenuAction("جرد سريع للمخزون", null, semantic.infoBlue) {
                                                pendingSectionAction = "INV_STOCKTAKING"
                                            }
                                        )
                                        add(
                                            OverflowMenuAction("طلبات الشراء (${lowStockTop.size})", Icons.Default.ShoppingCartCheckout, semantic.debtRed) {
                                                pendingSectionAction = "INV_REORDER"
                                            }
                                        )
                                    }
                                    if (uiConfig.isInHiddenMenu(AppFeatureKey.INV_PDF_TOOLS, actType)) {
                                        add(
                                            OverflowMenuAction("ملصقات الباركود PDF", Icons.Default.PictureAsPdf, semantic.accentPurple) {
                                                viewModel.previewBarcodeLabelsPdf(context)
                                            }
                                        )
                                        add(
                                            OverflowMenuAction("استعراض تقرير الصلاحية PDF (${expiringTop.size})", Icons.Default.PictureAsPdf, semantic.debtRed) {
                                                viewModel.previewExpiringItemsPdf(context)
                                            }
                                        )
                                    }
                                }
                                else -> Unit
                            }

                            if (isAdmin && currentDest in setOf(MainDestination.ACCOUNTS, MainDestination.INVENTORY, MainDestination.EXPENSES, MainDestination.REPORTS)) {
                                if (sectionForExcel != ExcelSection.REPORTS) {
                                    add(
                                        OverflowMenuAction("استيراد ${sectionForExcel.titleAr} (Excel)", Icons.Default.UploadFile) {
                                            if (isReadOnly) {
                                                viewModel.openSubscriptionExpiredDialog()
                                            } else {
                                                pendingExcelSection = sectionForExcel
                                                openExcelImportLauncher.launch(
                                                    arrayOf(
                                                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                                                        "text/csv",
                                                        "text/comma-separated-values",
                                                        "*/*"
                                                    )
                                                )
                                            }
                                        }
                                    )
                                    add(
                                        OverflowMenuAction("تنزيل نموذج Excel فارغ", Icons.Default.Download) {
                                            pendingExcelSection = sectionForExcel
                                            createExcelTemplateLauncher.launch("tajer_pro_template_${sectionForExcel.fileSlug}.xlsx")
                                        }
                                    )
                                }
                                add(
                                    OverflowMenuAction("تصدير ${sectionForExcel.titleAr} إلى Excel", Icons.Default.Download) {
                                        pendingExcelSection = sectionForExcel
                                        createExcelExportLauncher.launch("tajer_pro_${sectionForExcel.fileSlug}.xlsx")
                                    }
                                )
                            }
                            if (isAdmin && currentSectionKey != null) {
                                add(
                                    OverflowMenuAction(
                                        label = "تخصيص عناصر هذا القسم",
                                        icon = Icons.Default.Tune,
                                        iconTint = semantic.accentPurple
                                    ) {
                                        if (isReadOnly) viewModel.openSubscriptionExpiredDialog()
                                        else showCustomizeHiddenMenuForSection = currentSectionKey
                                    }
                                )
                            }
                        }
                        OverflowMenuButton(actions = topMenuActions, testTag = "top_overflow_menu")
                    }
                )
            }
        ) { innerPadding ->
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    if (isReadOnly && currentDest != MainDestination.ACTIVATION) {
                        Surface(
                            color = semantic.debtRedContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("global_readonly_banner")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.WarningAmber,
                                    contentDescription = "وضع القراءة فقط",
                                    tint = semantic.debtRed,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "وضع القراءة فقط — الاشتراك منتهي (الطباعة والنسخ الاحتياطي متاحة)",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = semantic.debtRed,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Button(
                                    onClick = { currentDest = MainDestination.ACTIVATION },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = semantic.debtRed,
                                        contentColor = Color.White
                                    ),
                                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier
                                        .heightIn(min = 36.dp)
                                        .testTag("readonly_banner_activate_btn")
                                ) {
                                    Text("تفعيل", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {

                    val metrics by viewModel.dashboardMetrics.collectAsStateWithLifecycle()
                    val lowStock by viewModel.lowStockItems.collectAsStateWithLifecycle()
                    val expiring by viewModel.expiringItems.collectAsStateWithLifecycle()
                    val expiringSubscriptions by viewModel.expiringSubscriptions.collectAsStateWithLifecycle()
                    val favoriteItems by viewModel.favoriteItems.collectAsStateWithLifecycle()
                    val pagedItems by viewModel.pagedItems.collectAsStateWithLifecycle()
                    val itemSearch by viewModel.itemSearch.collectAsStateWithLifecycle()
                    val itemFilter by viewModel.itemFilter.collectAsStateWithLifecycle()
                    val pagedAccounts by viewModel.pagedAccounts.collectAsStateWithLifecycle()
                    val allAccounts by viewModel.allAccountsForPicker.collectAsStateWithLifecycle()
                    val accountPartyTab by viewModel.accountPartyTab.collectAsStateWithLifecycle()
                    val accountSearch by viewModel.accountSearch.collectAsStateWithLifecycle()
                    val accountBalanceFilter by viewModel.accountBalanceFilter.collectAsStateWithLifecycle()
                    val posDraft by viewModel.posDraft.collectAsStateWithLifecycle()
                    val heldCarts by viewModel.heldCarts.collectAsStateWithLifecycle()
                    val pagedInvoices by viewModel.pagedInvoices.collectAsStateWithLifecycle()
                    val invoiceSearch by viewModel.invoiceSearch.collectAsStateWithLifecycle()
                    val invoiceFilter by viewModel.invoiceFilter.collectAsStateWithLifecycle()
                    val returnDialog by viewModel.returnDialog.collectAsStateWithLifecycle()
                    val posGuardAlert by viewModel.posGuardAlert.collectAsStateWithLifecycle()
                    val voucherSearch by viewModel.voucherSearch.collectAsStateWithLifecycle()
                    val pagedVouchers by viewModel.pagedVouchers.collectAsStateWithLifecycle()
                    val pagedExpenses by viewModel.pagedExpenses.collectAsStateWithLifecycle()
                    val recurringExpenses by viewModel.recurringExpenses.collectAsStateWithLifecycle()
                    val ownerDrawings by viewModel.ownerDrawings.collectAsStateWithLifecycle()
                    val shiftClosings by viewModel.shiftClosings.collectAsStateWithLifecycle()
                    val expenseSearch by viewModel.expenseSearch.collectAsStateWithLifecycle()
                    val expenseCategory by viewModel.expenseCategory.collectAsStateWithLifecycle()
                    val sectionDatePeriod by viewModel.sectionDatePeriod.collectAsStateWithLifecycle()
                    val sectionCustomDateMillis by viewModel.sectionCustomDateMillis.collectAsStateWithLifecycle()
                    val sectionCustomFromMillis by viewModel.sectionCustomFromMillis.collectAsStateWithLifecycle()
                    val sectionCustomToMillis by viewModel.sectionCustomToMillis.collectAsStateWithLifecycle()
                    val reportPeriod by viewModel.reportPeriod.collectAsStateWithLifecycle()
                    val reportCustomDateMillis by viewModel.reportCustomDateMillis.collectAsStateWithLifecycle()
                    val reportCustomFromMillis by viewModel.reportCustomFromMillis.collectAsStateWithLifecycle()
                    val reportCustomToMillis by viewModel.reportCustomToMillis.collectAsStateWithLifecycle()
                    val plSummary by viewModel.profitLossSummary.collectAsStateWithLifecycle()
                    val lastMonthSummary by viewModel.lastMonthSummary.collectAsStateWithLifecycle()
                    val expensesByCategory by viewModel.expensesByCategory.collectAsStateWithLifecycle()
                    val inventoryValuation by viewModel.inventoryValuation.collectAsStateWithLifecycle()
                    val financialStatements by viewModel.financialStatements.collectAsStateWithLifecycle()
                    val topItems by viewModel.topSellingItems.collectAsStateWithLifecycle()
                    val auditLogs by viewModel.auditLogs.collectAsStateWithLifecycle()
                    val templates by viewModel.templates.collectAsStateWithLifecycle()
                    val messageLogs by viewModel.messageLogs.collectAsStateWithLifecycle()
                    val allActSummary by viewModel.allActivitiesSummary.collectAsStateWithLifecycle()
                    val accountProgressMap by viewModel.accountProgressMap.collectAsStateWithLifecycle()
                    val customerBehaviorMap by viewModel.customerBehaviorMap.collectAsStateWithLifecycle()
                    val dueSoonCustomers by viewModel.dueSoonCustomers.collectAsStateWithLifecycle()
                    val belowThresholdCustomers by viewModel.belowThresholdCustomers.collectAsStateWithLifecycle()
                    val thresholdPercent = (settings?.schoolPaymentThresholdPercent ?: 50.0).coerceIn(0.0, 100.0)
                    val expiryAlertDays = (settings?.expiryAlertDays ?: 90).coerceIn(7, 365)
                    val defaultTplBody = templates.firstOrNull()?.body ?: labels.defaultTemplateBody
                    val defaultTplMode = templates.firstOrNull()?.mode ?: com.example.data.local.TemplateMode.VARIABLE

                    when (currentDest) {
                        MainDestination.DASHBOARD -> DashboardScreen(
                            activity = act,
                            settings = settings,
                            uiConfig = uiConfig,
                            metrics = metrics,
                            lowStockItems = lowStock,
                            expiringItems = expiring,
                            expiringSubscriptions = expiringSubscriptions,
                            shiftClosings = shiftClosings,
                            belowThresholdCustomers = belowThresholdCustomers,
                            isAdmin = isAdmin,
                            externalShiftDialogRequest = triggerDashboardShiftDialog,
                            onDismissExternalShiftDialog = { triggerDashboardShiftDialog = false },
                            onCloseShift = viewModel::closeShift,
                            onExportBackupClick = { createJsonBackupLauncher.launch("tajer_pro_backup.json") },
                            onUpdateThresholdPercent = viewModel::updateSchoolThresholdPercent,
                            onRemindBelowThreshold = {
                                viewModel.startBulkQueueBelowThreshold(defaultTplBody, defaultTplMode)
                            },
                            onOpenBelowThresholdInAccounts = {
                                viewModel.setAccountPartyTab(PartyType.CUSTOMER)
                                viewModel.setAccountBalanceFilter("BELOW_THRESHOLD")
                                currentDest = MainDestination.ACCOUNTS
                            },
                            onOpenExpiringInInventory = {
                                viewModel.setItemFilter("EXPIRING")
                                currentDest = MainDestination.INVENTORY
                            },
                            onExportExpiringPdf = {
                                viewModel.previewExpiringItemsPdf(context)
                            },
                            onOpenHomeTile = openHomeTile,
                            onPreviewTileReport = { key -> viewModel.previewHomeTileReportPdf(context, key) },
                            isReadOnly = isReadOnly,
                            onShowSubscriptionExpired = viewModel::openSubscriptionExpiredDialog,
                            onNavigate = {
                                lastOpenedHomeTile = null
                                currentDest = it
                            }
                        )
                        MainDestination.POS -> PosInvoicesScreen(
                            activity = act,
                            settings = settings,
                            uiConfig = uiConfig,
                            pendingSectionAction = pendingSectionAction,
                            onConsumeSectionAction = { pendingSectionAction = null },
                            showSearchBar = sectionSearchVisible,
                            datePeriod = sectionDatePeriod,
                            customDateMillis = sectionCustomDateMillis,
                            customFromMillis = sectionCustomFromMillis,
                            customToMillis = sectionCustomToMillis,
                            onDatePeriodChange = viewModel::setSectionDatePeriod,
                            onCustomDateSelect = viewModel::setSectionCustomDate,
                            onCustomRangeSelect = viewModel::setSectionCustomRange,
                            posDraft = posDraft,
                            activeCurrencies = activeCurrencies,
                            favoriteItems = favoriteItems,
                            searchableItems = pagedItems,
                            heldCarts = heldCarts,
                            itemSearch = itemSearch,
                            onItemSearchChange = viewModel::setItemSearch,
                            accounts = allAccounts,
                            invoices = pagedInvoices,
                            invoiceSearch = invoiceSearch,
                            invoiceFilter = invoiceFilter,
                            onInvoiceSearchChange = viewModel::setInvoiceSearch,
                            onInvoiceFilterChange = viewModel::setInvoiceFilter,
                            onLoadMoreInvoices = viewModel::loadMoreInvoices,
                            onInvoiceTypeChange = viewModel::setPosInvoiceType,
                            onQuotationToggle = viewModel::setPosQuotation,
                            onAddItemToCart = viewModel::addItemToCart,
                            onToggleLineUnit = viewModel::toggleCartLineUnit,
                            onUpdateCartLine = viewModel::updateCartLine,
                            onRemoveCartLine = viewModel::removeCartLine,
                            onSelectAccount = viewModel::setPosAccount,
                            onPaymentMethodChange = viewModel::setPosPaymentMethod,
                            onPaymentCurrencyChange = viewModel::setPosPaymentCurrency,
                            onDiscountChange = viewModel::setPosDiscount,
                            onPaidInputChange = viewModel::setPosPaidInput,
                            onCashReceivedInputChange = viewModel::setPosCashReceivedInput,
                            onSubmitInvoice = viewModel::submitPosInvoice,
                            onHoldCurrentCart = viewModel::holdCurrentCart,
                            onResumeHeldCart = viewModel::resumeHeldCart,
                            onDeleteHeldCart = viewModel::deleteHeldCart,
                            onConvertQuotation = viewModel::convertQuotation,
                            onOpenReturnDialog = viewModel::openReturnDialogForInvoice,
                            returnDialogState = returnDialog,
                            onDismissReturnDialog = viewModel::dismissReturnDialog,
                            onConfirmPartialReturn = viewModel::submitPartialReturn,
                            guardAlert = posGuardAlert,
                            onDismissGuardAlert = viewModel::dismissGuardAlert,
                            onOpenReceipt = viewModel::openInvoiceReceipt,
                            onCancelInvoice = viewModel::cancelInvoice,
                            isAdmin = isAdmin,
                            onVerifyAdminPin = viewModel::verifyAdminPin,
                            onBarcodeScanned = viewModel::onBarcodeScannedInPos,
                            onExportInvoicePdf = { invId ->
                                 viewModel.previewInvoicePdf(context, invId)
                            },
                            onEditInvoiceRequest = { invId ->
                                viewModel.loadInvoiceForEdit(invId)
                            },
                            onCancelEditInvoice = viewModel::cancelEditInvoice,
                            onOpenSettings = { currentDest = MainDestination.SETTINGS },
                            isReadOnly = isReadOnly,
                            onShowSubscriptionExpired = viewModel::openSubscriptionExpiredDialog
                        )
                        MainDestination.ACCOUNTS -> AccountsScreen(
                            activity = act,
                            uiConfig = uiConfig,
                            pendingSectionAction = pendingSectionAction,
                            onConsumeSectionAction = { pendingSectionAction = null },
                            showSearchBar = sectionSearchVisible,
                            voucherSearchQuery = voucherSearch,
                            onVoucherSearchChange = viewModel::setVoucherSearch,
                            datePeriod = sectionDatePeriod,
                            customDateMillis = sectionCustomDateMillis,
                            customFromMillis = sectionCustomFromMillis,
                            customToMillis = sectionCustomToMillis,
                            onDatePeriodChange = viewModel::setSectionDatePeriod,
                            onCustomDateSelect = viewModel::setSectionCustomDate,
                            onCustomRangeSelect = viewModel::setSectionCustomRange,
                            partyTab = accountPartyTab,
                            searchQuery = accountSearch,
                            balanceFilter = accountBalanceFilter,
                            accounts = pagedAccounts,
                            allAccountsForBatch = allAccounts,
                            itemsForBatchFee = pagedItems,
                            vouchers = pagedVouchers,
                            defaultTemplate = templates.firstOrNull(),
                            accountProgressMap = accountProgressMap,
                            customerBehaviorMap = customerBehaviorMap,
                            dueSoonCount = dueSoonCustomers.size,
                            belowThresholdCount = belowThresholdCustomers.size,
                            thresholdPercent = thresholdPercent,
                            onPartyTabChange = viewModel::setAccountPartyTab,
                            onSearchChange = viewModel::setAccountSearch,
                            onBalanceFilterChange = viewModel::setAccountBalanceFilter,
                            onLoadMoreAccounts = viewModel::loadMoreAccounts,
                            onLoadMoreVouchers = viewModel::loadMoreVouchers,
                            onSaveAccount = viewModel::saveAccount,
                            onPostBatchSchoolFee = viewModel::postBatchSchoolFee,
                            activeCurrencies = activeCurrencies,
                            onCreateVoucher = viewModel::createVoucher,
                            onCancelVoucher = viewModel::cancelVoucher,
                            onOpenStatement = viewModel::openStatementOfAccount,
                            onSendDirectMessage = { acc, ch, body, mode ->
                                viewModel.sendSingleMessage(context, acc, ch, body, mode)
                            },
                            onSendDueReminderWhatsApp = { acc, status ->
                                viewModel.sendDueReminderWhatsApp(context, acc, status)
                            },
                            onUpdateThresholdPercent = viewModel::updateSchoolThresholdPercent,
                            onRemindBelowThreshold = {
                                viewModel.startBulkQueueBelowThreshold(defaultTplBody, defaultTplMode)
                            },
                            onExportBalancesPdf = { partyFilter ->
                                viewModel.previewBalancesPdf(context, partyFilter)
                            },
                            onQuickNavigateMessaging = { currentDest = MainDestination.MESSAGING },
                            isAdmin = isAdmin,
                            onVerifyAdminPin = viewModel::verifyAdminPin,
                            onExportAccountStatementPdf = { acc ->
                                viewModel.previewAccountStatementPdfDirect(context, acc)
                            },
                            onOneClickGroupBroadcast = { pf, bf, ch ->
                                viewModel.sendOneClickGroupBroadcast(
                                    context = context,
                                    partyFilter = pf,
                                    balanceStatus = bf,
                                    minDebt = 0.0,
                                    channel = ch,
                                    templateBody = defaultTplBody,
                                    templateMode = defaultTplMode,
                                    includeOrgSignature = true
                                )
                            },
                            isReadOnly = isReadOnly,
                            onShowSubscriptionExpired = viewModel::openSubscriptionExpiredDialog
                        )
                        MainDestination.INVENTORY -> InventoryScreen(
                            activity = act,
                            uiConfig = uiConfig,
                            pendingSectionAction = pendingSectionAction,
                            onConsumeSectionAction = { pendingSectionAction = null },
                            showSearchBar = sectionSearchVisible,
                            searchQuery = itemSearch,
                            filterMode = itemFilter,
                            itemsList = pagedItems,
                            lowStockItems = lowStock,
                            expiringItems = expiring,
                            expiryAlertDays = expiryAlertDays,
                            onSearchChange = viewModel::setItemSearch,
                            onFilterChange = viewModel::setItemFilter,
                            onLoadMore = viewModel::loadMoreItems,
                            onSaveItem = viewModel::saveItem,
                            onToggleFavorite = viewModel::toggleItemFavorite,
                            onSubmitStocktaking = viewModel::submitStocktaking,
                            onExportBarcodeLabelsPdf = {
                                viewModel.previewBarcodeLabelsPdf(context)
                            },
                            onExportReorderPdf = {
                                viewModel.previewReorderListPdf(context)
                            },
                            onExportExpiringPdf = {
                                viewModel.previewExpiringItemsPdf(context)
                            },
                            onQuickAddToPos = { item ->
                                if (isReadOnly) {
                                    viewModel.openSubscriptionExpiredDialog()
                                } else {
                                    viewModel.addItemToCart(item)
                                    currentDest = MainDestination.POS
                                    viewModel.emitToast("تمت إضافة ${item.name} إلى الفاتورة")
                                }
                            },
                            isAdmin = isAdmin,
                            isReadOnly = isReadOnly,
                            onShowSubscriptionExpired = viewModel::openSubscriptionExpiredDialog
                        )
                        MainDestination.EXPENSES -> ExpensesScreen(
                            activity = act,
                            pendingSectionAction = pendingSectionAction,
                            onConsumeSectionAction = { pendingSectionAction = null },
                            showSearchBar = sectionSearchVisible,
                            datePeriod = sectionDatePeriod,
                            customDateMillis = sectionCustomDateMillis,
                            customFromMillis = sectionCustomFromMillis,
                            customToMillis = sectionCustomToMillis,
                            onDatePeriodChange = viewModel::setSectionDatePeriod,
                            onCustomDateSelect = viewModel::setSectionCustomDate,
                            onCustomRangeSelect = viewModel::setSectionCustomRange,
                            activeCurrencies = activeCurrencies,
                            searchQuery = expenseSearch,
                            selectedCategory = expenseCategory,
                            expenses = pagedExpenses,
                            recurringExpenses = recurringExpenses,
                            ownerDrawings = ownerDrawings,
                            onSearchChange = viewModel::setExpenseSearch,
                            onCategoryChange = viewModel::setExpenseCategory,
                            onLoadMore = viewModel::loadMoreExpenses,
                            onAddExpense = viewModel::addExpense,
                            onDeleteExpense = viewModel::deleteExpense,
                            onAddRecurring = viewModel::addRecurringExpense,
                            onLogRecurringNow = viewModel::logRecurringExpenseNow,
                            onDeleteRecurring = viewModel::deleteRecurringExpense,
                            onAddOwnerDrawing = viewModel::addOwnerDrawing,
                            isReadOnly = isReadOnly,
                            onShowSubscriptionExpired = viewModel::openSubscriptionExpiredDialog
                        )
                        MainDestination.REPORTS -> ReportsScreen(
                            activity = act,
                            uiConfig = uiConfig,
                            multiActivityEnabled = multiEnabled,
                            showSearchBar = sectionSearchVisible,
                            period = reportPeriod,
                            customDateMillis = reportCustomDateMillis,
                            customFromMillis = reportCustomFromMillis,
                            customToMillis = reportCustomToMillis,
                            onCustomDateSelect = viewModel::setReportCustomDate,
                            onCustomRangeSelect = viewModel::setReportCustomRange,
                            profitLoss = plSummary,
                            lastMonthSummary = lastMonthSummary,
                            expensesByCategory = expensesByCategory,
                            inventoryValuation = inventoryValuation,
                            financialStatements = financialStatements,
                            topItems = topItems,
                            expiringItems = expiring,
                            expiringSubscriptions = expiringSubscriptions,
                            accounts = allAccounts,
                            shiftClosings = shiftClosings,
                            auditLogs = auditLogs,
                            allActivitiesSummary = allActSummary,
                            accountProgressMap = accountProgressMap,
                            thresholdPercent = thresholdPercent,
                            expiryAlertDays = expiryAlertDays,
                            defaultTemplate = templates.firstOrNull(),
                            onSendDirectMessage = { acc, ch, body, mode ->
                                viewModel.sendSingleMessage(context, acc, ch, body, mode)
                            },
                            onExportBalancesPdf = { partyFilter ->
                                viewModel.previewBalancesPdf(context, partyFilter)
                            },
                            onExportExpiringPdf = {
                                viewModel.previewExpiringItemsPdf(context)
                            },
                            onExportComprehensivePdf = {
                                viewModel.previewComprehensiveReportPdf(context)
                            },
                            onExportFinancialStatementsPdf = {
                                viewModel.previewFinancialStatementsPdf(context)
                            },
                            onRemindBelowThreshold = {
                                viewModel.startBulkQueueBelowThreshold(defaultTplBody, defaultTplMode)
                            },
                            onUpdateOrgProfile = viewModel::updateActiveActivityProfile,
                            isReadOnly = isReadOnly,
                            onShowSubscriptionExpired = viewModel::openSubscriptionExpiredDialog,
                            onPeriodChange = viewModel::setReportPeriod
                        )
                        MainDestination.MESSAGING -> MessagingScreen(
                            activity = act,
                            uiConfig = uiConfig,
                            templates = templates,
                            messageLogs = messageLogs,
                            allAccounts = allAccounts,
                            sampleAccount = allAccounts.firstOrNull(),
                            accountProgressMap = accountProgressMap,
                            thresholdPercent = thresholdPercent,
                            onSaveTemplate = viewModel::saveTemplate,
                            onUpdateOrgProfile = viewModel::updateActiveActivityProfile,
                            onSendDirectMessage = { acc, ch, body, mode, includeSig ->
                                viewModel.sendSingleMessage(context, acc, ch, body, mode, includeSig)
                            },
                            onOneClickGroupBroadcast = { pf, bf, minD, ch, body, mode, sig ->
                                viewModel.sendOneClickGroupBroadcast(context, pf, bf, minD, ch, body, mode, sig)
                            },
                            onStartBulkQueue = viewModel::startBulkQueue,
                            isReadOnly = isReadOnly,
                            onShowSubscriptionExpired = viewModel::openSubscriptionExpiredDialog
                        )
                        MainDestination.BACKUP -> BackupScreen(
                            settings = settings,
                            dbCounts = activeDbCounts,
                            driveState = driveUiState,
                            isSendingEmailBackup = isSendingEmailBackup,
                            onOpenDriveScreen = { currentDest = MainDestination.BACKUP_DRIVE },
                            onOpenEmailScreen = { currentDest = MainDestination.BACKUP_EMAIL },
                            onOpenLocalScreen = { currentDest = MainDestination.BACKUP_LOCAL },
                            onLinkOrSwitchGoogleAccount = { viewModel.startGoogleDriveConnect(context) },
                            onUploadToDriveNow = { pwd -> viewModel.uploadToGoogleDriveNow(context, pwd) },
                            onOpenDriveRestoreBrowser = { viewModel.openDriveBackupsBrowser(context) },
                            onSendEncryptedEmailBackup = { email, pwd ->
                                viewModel.sendEncryptedBackupByEmail(context, email, pwd)
                            },
                            onSaveLocalJsonBackup = { createJsonBackupLauncher.launch("tajer_pro_backup.json") },
                            onRestoreExternalLocalFile = { openJsonRestoreLauncher.launch(arrayOf("application/json", "*/*")) },
                            onFallbackSystemAccountPicker = {
                                googleAccountPickerLauncher.launch(GoogleDriveAuthManager.buildSystemAccountPickerIntent())
                            },
                            onDismissAuthError = viewModel::clearDriveAuthError
                        )
                        MainDestination.BACKUP_DRIVE -> GoogleDriveBackupScreen(
                            settings = settings,
                            driveState = driveUiState,
                            onLinkOrSwitchAccount = { viewModel.startGoogleDriveConnect(context) },
                            onDisconnectAccount = { viewModel.disconnectGoogleDrive(context) },
                            onUploadNow = { pwd -> viewModel.uploadToGoogleDriveNow(context, pwd) },
                            onOpenBackupsBrowser = { viewModel.openDriveBackupsBrowser(context) },
                            onRefreshBackups = { viewModel.refreshDriveBackups(context) },
                            onRestoreBackup = { file -> viewModel.requestRestoreFromDrive(context, file) },
                            onDeleteBackup = { file -> viewModel.deleteDriveBackup(context, file) },
                            onToggleDailyAutoUpload = { enabled -> viewModel.setDriveAutoBackupDaily(context, enabled) },
                            onToggleDeleteOldAfterUpload = viewModel::setDriveDeleteOldAfterUpload,
                            onFallbackSystemAccountPicker = {
                                googleAccountPickerLauncher.launch(GoogleDriveAuthManager.buildSystemAccountPickerIntent())
                            },
                            onDismissAuthError = viewModel::clearDriveAuthError
                        )
                        MainDestination.BACKUP_EMAIL -> EmailBackupScreen(
                            settings = settings,
                            isSendingEmailBackup = isSendingEmailBackup,
                            onSendEncryptedEmailBackup = { email, pwd ->
                                viewModel.sendEncryptedBackupByEmail(context, email, pwd)
                            }
                        )
                        MainDestination.BACKUP_LOCAL -> LocalBackupScreen(
                            settings = settings,
                            dbCounts = activeDbCounts,
                            onSaveLocalJsonBackup = { createJsonBackupLauncher.launch("tajer_pro_backup.json") },
                            onRestoreExternalFile = { openJsonRestoreLauncher.launch(arrayOf("application/json", "*/*")) },
                            onToggleSevenDayReminder = viewModel::setCloudBackupEnabled
                        )
                        MainDestination.WELCOME -> WelcomeScreen(
                            isFullScreen = false,
                            onStartNow = { currentDest = MainDestination.DASHBOARD }
                        )
                        MainDestination.GUIDE -> GuideScreen()
                        MainDestination.DISCLAIMER -> DisclaimerScreen(
                            isFullScreen = false,
                            onAcceptAndContinue = { currentDest = MainDestination.DASHBOARD }
                        )
                        MainDestination.SETTINGS -> SettingsScreen(
                            activity = act,
                            allActivities = allActivities,
                            settings = settings,
                            themeMode = themeMode,
                            appLanguage = appLanguage,
                            showDecimals = showDecimals,
                            activeCurrencies = activeCurrencies,
                            dbCounts = activeDbCounts,
                            onUpdateProfile = viewModel::updateActiveActivityProfile,
                            onToggleMultiActivity = viewModel::setMultiActivityEnabled,
                            onSwitchActivity = viewModel::switchActivity,
                            onAddActivityClick = { showAddActivityWizard = true },
                            onToggleCloudBackup = viewModel::setCloudBackupEnabled,
                            onExportBackupClick = { createJsonBackupLauncher.launch("tajer_pro_backup.json") },
                            onRestoreBackupClick = { openJsonRestoreLauncher.launch(arrayOf("application/json", "*/*")) },
                            onThemeModeChange = viewModel::setThemeMode,
                            onAppLanguageChange = viewModel::setAppLanguage,
                            onShowDecimalsChange = viewModel::setShowDecimals,
                            onUpsertCurrency = viewModel::upsertCurrency,
                            onDeleteCurrency = viewModel::deleteCurrency,
                            onChangeBaseCurrency = viewModel::changeBaseCurrency,
                            onUpdateAppearanceSettings = viewModel::updateAppearanceSettings,
                            onUpdateActivityUiConfig = viewModel::updateActivityUiConfig,
                            uiConfig = uiConfig,
                            onSetPdfColorTheme = viewModel::setPdfColorTheme,
                            onToggleBottomBarTile = viewModel::toggleBottomBarTile,
                            onResetBottomBarTiles = viewModel::resetBottomBarTiles,
                            onThermalWidthChange = viewModel::setThermalWidthMm,
                            onConfigureRbac = viewModel::configureRbac,
                            onUpdateVatCurrency = viewModel::updateVatAndCurrencySettings,
                            onUpdateGuards = viewModel::updateAccountingGuards,
                            onUpdateCostingAndPricing = viewModel::updateCostingAndPricingSettings,
                            onUpdateBehaviorSettings = viewModel::updateBehaviorSettings,
                            onLockPeriod = viewModel::lockFinancialPeriod,
                            onUpdateSchoolThreshold = viewModel::updateSchoolThresholdPercent,
                            onUpdateExpiryAlertDays = viewModel::updateExpiryAlertDays,
                            onResetSettingsOnly = viewModel::resetSettingsOnly,
                            onClearDataScope = viewModel::clearDataScope,
                            onVerifyAdminPin = viewModel::verifyAdminPin,
                            onPresetAppliedToast = { preset -> viewModel.emitToast("تم تفعيل: ${preset.titleAr}") },
                            driveUiState = driveUiState,
                            onLinkOrSwitchDriveAccount = { viewModel.startGoogleDriveConnect(context) },
                            onDisconnectDriveAccount = { viewModel.disconnectGoogleDrive(context) },
                            onToggleDriveDailyAuto = { enabled -> viewModel.setDriveAutoBackupDaily(context, enabled) },
                            onToggleDriveDeleteOld = viewModel::setDriveDeleteOldAfterUpload,
                            onUploadToDriveNow = { pwd -> viewModel.uploadToGoogleDriveNow(context, pwd) },
                            onOpenDriveBackupsBrowser = { viewModel.openDriveBackupsBrowser(context) },
                            onFallbackDrivePicker = {
                                googleAccountPickerLauncher.launch(GoogleDriveAuthManager.buildSystemAccountPickerIntent())
                            },
                            onDismissDriveAuthError = viewModel::clearDriveAuthError,
                            licenseStatus = licenseStatus,
                            isReadOnly = isReadOnly,
                            onShowSubscriptionExpired = viewModel::openSubscriptionExpiredDialog,
                            onOpenActivationScreen = { currentDest = MainDestination.ACTIVATION }
                        )
                        MainDestination.ACTIVATION -> ActivationScreen(
                            licenseStatus = licenseStatus,
                            onVerifyCode = viewModel::verifyLicenseCode,
                            onNotify = viewModel::emitToast,
                            onActivationSuccess = { currentDest = MainDestination.DASHBOARD }
                        )
                        MainDestination.ABOUT -> AboutGuideScreen(
                            isAdmin = isAdmin,
                            onOpenSettings = { currentDest = MainDestination.SETTINGS },
                            onCopiedToast = viewModel::emitToast
                        )
                    }
                    }
                }
            }
        }
    }

    // Global Modals
    if (showSubscriptionExpiredDialog) {
        SubscriptionExpiredDialog(
            onOpenActivation = { currentDest = MainDestination.ACTIVATION },
            onDismiss = viewModel::dismissSubscriptionExpiredDialog
        )
    }
    if (driveUiState.showBackupsDialog) {
        DriveBackupsManagerDialog(
            driveState = driveUiState,
            onRefresh = { viewModel.refreshDriveBackups(context) },
            onRestore = { file -> viewModel.requestRestoreFromDrive(context, file) },
            onDelete = { file -> viewModel.deleteDriveBackup(context, file) },
            onDismiss = viewModel::dismissDriveBackupsBrowser
        )
    }

    driveUiState.pendingEncryptedRestoreFile?.let { encFile ->
        DriveDecryptPasswordDialog(
            file = encFile,
            errorMessage = driveUiState.decryptError,
            isBusy = driveUiState.isRestoring,
            onConfirmDecryptRestore = { pwd ->
                viewModel.confirmEncryptedRestoreFromDrive(context, encFile, pwd)
            },
            onDismiss = viewModel::dismissEncryptedRestorePrompt
        )
    }

    if (localEncryptedRestore.uri != null) {
        LocalEncryptedRestorePasswordDialog(
            fileName = localEncryptedRestore.fileName,
            errorMessage = localEncryptedRestore.errorMessage,
            isBusy = localEncryptedRestore.isRestoring,
            onConfirmDecryptRestore = { pwd ->
                viewModel.confirmEncryptedLocalRestore(context, pwd)
            },
            onDismiss = viewModel::dismissEncryptedLocalRestore
        )
    }
    val receiptState by viewModel.receiptDialog.collectAsStateWithLifecycle()
    receiptState?.let {
        InvoiceReceiptDialog(
            state = it,
            activity = act,
            defaultWidthMm = defaultThermalWidth,
            onExportPdf = { invId ->
                viewModel.previewInvoicePdf(context, invId)
            },
            onDismiss = viewModel::dismissInvoiceReceipt
        )
    }

    val statementState by viewModel.statementDialog.collectAsStateWithLifecycle()
    statementState?.let { st ->
        StatementOfAccountDialog(
            state = st,
            currency = act.currencySymbol,
            activity = act,
            onFilterPeriod = { from, to ->
                viewModel.openStatementOfAccount(st.account, from, to)
            },
            onExportPdf = {
                viewModel.previewStatementPdf(context, st)
            },
            onDismiss = viewModel::dismissStatementDialog
        )
    }

    val pdfPreviewState by viewModel.pdfPreview.collectAsStateWithLifecycle()
    pdfPreviewState?.let { preview ->
        PdfPreviewDialog(
            title = preview.title,
            pdfFile = preview.file,
            selectedPdfTheme = uiConfig.pdfColorTheme(),
            onSelectPdfTheme = viewModel::setPdfColorTheme,
            onSaveToDevice = { savePreviewPdfLauncher.launch(preview.suggestedFileName) },
            onShareError = { err -> viewModel.emitToast(err) },
            onDismiss = viewModel::dismissPdfPreview
        )
    }

    if (backupProgress.isRunning) {
        AlertDialog(
            onDismissRequest = {},
            title = {
                Text(if (backupProgress.isExport) "تصدير النسخة الاحتياطية" else "استعادة النسخة الاحتياطية")
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    Text(
                        backupProgress.label.ifBlank { "جاري المعالجة..." },
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        "يرجى عدم إغلاق التطبيق حتى تكتمل العملية بأمان.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {}
        )
    }

    val excelPreview by viewModel.excelPreview.collectAsStateWithLifecycle()
    excelPreview?.let { preview ->
        ExcelImportPreviewDialog(
            preview = preview,
            onDismiss = viewModel::dismissExcelPreview,
            onConfirm = viewModel::confirmExcelImport
        )
    }

    val bulkQueue by viewModel.bulkQueue.collectAsStateWithLifecycle()
    val accountProgressMapGlobal by viewModel.accountProgressMap.collectAsStateWithLifecycle()
    val thresholdPercentGlobal = (settings?.schoolPaymentThresholdPercent ?: 50.0).coerceIn(0.0, 100.0)
    bulkQueue?.let { queue ->
        BulkSendQueueDialog(
            queue = queue,
            activity = act,
            accountProgressMap = accountProgressMapGlobal,
            thresholdPercent = thresholdPercentGlobal,
            onSendAndNext = { ch -> viewModel.sendCurrentBulkAndAdvance(context, ch) },
            onSkip = viewModel::advanceBulkQueue,
            onDismiss = viewModel::dismissBulkQueue
        )
    }

    showCustomizeHiddenMenuForSection?.let { sec ->
        CustomizeSectionHiddenMenuDialog(
            section = sec,
            activityType = actType,
            uiConfig = uiConfig,
            onSaveConfig = { updated ->
                viewModel.updateActivityUiConfig(act.id, updated)
                viewModel.emitToast("تم حفظ تخصيص قسم ${sec.titleAr}")
            },
            onDismiss = { showCustomizeHiddenMenuForSection = null }
        )
    }

    if (showCustomizeBottomBarDialog) {
        val visibleTilesForRole = HomeTileKey.orderedEntries.filter { key ->
            when (key) {
                HomeTileKey.NEW_PURCHASE,
                HomeTileKey.CASH_EXPENSE,
                HomeTileKey.PAYABLES_DUE,
                HomeTileKey.SUPPLIERS_STORES,
                HomeTileKey.CREDIT_PURCHASES_LOG,
                HomeTileKey.CASH_EXPENSES_LOG,
                HomeTileKey.REPORTS,
                HomeTileKey.BACKUP,
                HomeTileKey.SETTINGS -> isAdmin
                else -> true
            }
        }
        AlertDialog(
            onDismissRequest = { showCustomizeBottomBarDialog = false },
            title = {
                Text(
                    "تخصيص أيقونات الشريط السفلي",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "اختر الأيقونات التي تريد إظهارها أو إزالتها من الشريط السفلي السريع (${allowedBottomBarTiles.size} محدد):",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    HomeTileGroup.orderedEntries.forEach { group ->
                        val groupKeys = visibleTilesForRole.filter { it.group == group }
                        if (groupKeys.isNotEmpty()) {
                            Text(
                                text = group.titleAr,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                            groupKeys.forEach { key ->
                                val (icon, tint, container) = tileVisualSpec(key)
                                val checked = uiConfig.hasBottomBarTile(key)
                                Surface(
                                    onClick = { viewModel.toggleBottomBarTile(key) },
                                    color = if (checked) container.copy(alpha = 0.45f)
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("bottom_bar_pick_${key.code.lowercase()}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        RealisticIconBadge(
                                            icon = icon,
                                            iconTint = tint,
                                            containerColor = container,
                                            size = 32.dp,
                                            iconSize = 17.dp
                                        )
                                        Text(
                                            text = key.defaultTitleAr,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (checked) FontWeight.Bold else FontWeight.Normal,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Checkbox(
                                            checked = checked,
                                            onCheckedChange = null
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showCustomizeBottomBarDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("تم")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { viewModel.resetBottomBarTiles() },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("استعادة الافتراضي")
                }
            }
        )
    }
        }
    }
}
