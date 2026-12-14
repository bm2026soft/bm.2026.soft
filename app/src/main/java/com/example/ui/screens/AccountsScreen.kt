package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.example.data.local.AccountEntity
import com.example.data.local.AccountTier
import com.example.data.local.ActivityProfileEntity
import com.example.data.local.CurrencyEntity
import com.example.data.local.DocumentStatus
import com.example.data.local.ItemEntity
import com.example.data.local.MessageChannel
import com.example.data.local.MessageTemplateEntity
import com.example.data.local.PartyType
import com.example.data.local.TemplateMode
import com.example.data.local.VoucherEntity
import com.example.data.local.VoucherType
import com.example.domain.ActivityType
import com.example.domain.ActivityUiConfig
import com.example.domain.AppFeatureKey
import com.example.domain.CustomerBehaviorStatus
import com.example.domain.CustomerBehaviorTier
import com.example.domain.LocalTajerStrings
import com.example.domain.MoneyMath
import com.example.domain.labels
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.filled.NotificationsActive
import com.example.ui.ReportPeriod
import com.example.ui.StatementDialogState
import com.example.ui.components.AdminPinApprovalDialog
import com.example.ui.components.BatchSchoolBillingDialog
import com.example.ui.components.CompactDateSearchPanel
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LoadMoreFooter
import com.example.ui.components.OverflowMenuAction
import com.example.ui.components.OverflowMenuButton
import com.example.ui.components.StatementLedgerHeader
import com.example.ui.components.StatementLedgerRow
import com.example.ui.components.TajerCard
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.domain.branding
import com.example.ui.theme.LocalTajerColors
import com.example.ui.theme.tabularNumbers
import com.example.ui.theme.visualSet

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AccountsScreen(
    activity: ActivityProfileEntity,
    uiConfig: ActivityUiConfig = ActivityUiConfig(),
    pendingSectionAction: String? = null,
    onConsumeSectionAction: () -> Unit = {},
    showSearchBar: Boolean = false,
    voucherSearchQuery: String = "",
    onVoucherSearchChange: (String) -> Unit = {},
    datePeriod: ReportPeriod = ReportPeriod.ALL,
    customDateMillis: Long = MoneyMath.startOfTodayMillis(),
    customFromMillis: Long = MoneyMath.startOfMonthMillis(),
    customToMillis: Long = MoneyMath.startOfTodayMillis(),
    onDatePeriodChange: (ReportPeriod) -> Unit = {},
    onCustomDateSelect: (Long) -> Unit = {},
    onCustomRangeSelect: (Long, Long) -> Unit = { _, _ -> },
    partyTab: String,
    searchQuery: String,
    balanceFilter: String,
    accounts: List<AccountEntity>,
    allAccountsForBatch: List<AccountEntity>,
    itemsForBatchFee: List<ItemEntity>,
    vouchers: List<VoucherEntity>,
    defaultTemplate: MessageTemplateEntity?,
    accountProgressMap: Map<Long, MoneyMath.AccountPaymentProgress> = emptyMap(),
    customerBehaviorMap: Map<Long, CustomerBehaviorStatus> = emptyMap(),
    dueSoonCount: Int = 0,
    belowThresholdCount: Int = 0,
    thresholdPercent: Double = 50.0,
    onPartyTabChange: (String) -> Unit,
    onSearchChange: (String) -> Unit,
    onBalanceFilterChange: (String) -> Unit,
    onLoadMoreAccounts: () -> Unit,
    onLoadMoreVouchers: () -> Unit,
    onSaveAccount: (AccountEntity) -> Unit,
    onPostBatchSchoolFee: (String, ItemEntity, String) -> Unit,
    activeCurrencies: List<CurrencyEntity> = emptyList(),
    onCreateVoucher: (
        voucherType: String,
        account: AccountEntity,
        amount: Double,
        paymentChannel: String,
        notes: String,
        paymentCurrency: String,
        exchangeRateToBase: Double,
        foreignAmountInput: Double?,
        settledBaseAmount: Double?
    ) -> Unit,
    onCancelVoucher: (Long, String) -> Unit,
    onOpenStatement: (AccountEntity, Long, Long) -> Unit,
    onSendDirectMessage: (AccountEntity, String, String, String) -> Unit,
    onSendDueReminderWhatsApp: (AccountEntity, CustomerBehaviorStatus) -> Unit = { _, _ -> },
    onUpdateThresholdPercent: (Double) -> Unit = {},
    onRemindBelowThreshold: () -> Unit = {},
    onExportBalancesPdf: (String) -> Unit = {},
    onQuickNavigateMessaging: () -> Unit = {},
    onOneClickGroupBroadcast: (partyFilter: String, balanceFilter: String, channel: String) -> Unit = { _, _, _ -> },
    isAdmin: Boolean = true,
    onVerifyAdminPin: (String) -> Boolean = { true },
    onExportAccountStatementPdf: (AccountEntity) -> Unit = {},
    isReadOnly: Boolean = false,
    onShowSubscriptionExpired: () -> Unit = {}
) {
    val actType = ActivityType.fromCode(activity.activityType)
    val labels = actType.labels()
    val branding = remember(actType) { actType.branding() }
    val visuals = actType.visualSet()
    val currency = activity.currencySymbol
    val semantic = LocalTajerColors.current
    val s = LocalTajerStrings.current

    val guardMutation: (() -> Unit) -> Unit = { action ->
        if (isReadOnly) onShowSubscriptionExpired() else action()
    }

    var showVouchersTab by remember { mutableStateOf(false) }
    var editingAccount by remember { mutableStateOf<AccountEntity?>(null) }
    var voucherDraft by remember { mutableStateOf<Pair<AccountEntity, String>?>(null) }
    var cancellingVoucher by remember { mutableStateOf<VoucherEntity?>(null) }
    var showBatchBillingDialog by remember { mutableStateOf(false) }
    var showCustomThresholdDialog by remember { mutableStateOf(false) }
    var pendingAdminAction by remember { mutableStateOf<Pair<String, () -> Unit>?>(null) }

    val showSuppliersTab = uiConfig.isEnabledAnywhere(AppFeatureKey.ACC_SUPPLIERS_TAB, actType)
    val showVouchersSection = uiConfig.isEnabledAnywhere(AppFeatureKey.ACC_VOUCHERS_TAB, actType)

    androidx.compose.runtime.LaunchedEffect(pendingSectionAction) {
        when (pendingSectionAction) {
            "ACC_PARTIES_TAB" -> { showVouchersTab = false; onConsumeSectionAction() }
            "ACC_VOUCHERS_TAB" -> { showVouchersTab = true; onConsumeSectionAction() }
            "ACC_BATCH_BILLING" -> { guardMutation { showBatchBillingDialog = true }; onConsumeSectionAction() }
            "ACC_VOUCHERS" -> { showVouchersTab = true; onConsumeSectionAction() }
            "ACC_CUSTOM_THRESHOLD" -> { guardMutation { showCustomThresholdDialog = true }; onConsumeSectionAction() }
        }
    }

    val templateBody = defaultTemplate?.body ?: labels.defaultTemplateBody
    val templateMode = defaultTemplate?.mode ?: TemplateMode.VARIABLE

    val totalReceivables = remember(allAccountsForBatch) {
        MoneyMath.round2(allAccountsForBatch.filter { it.partyType == PartyType.CUSTOMER && it.balance > 0.0 }.sumOf { it.balance })
    }
    val totalPayables = remember(allAccountsForBatch) {
        MoneyMath.round2(allAccountsForBatch.filter { it.partyType == PartyType.SUPPLIER && it.balance > 0.0 }.sumOf { it.balance })
    }

    Scaffold(
        floatingActionButton = {
            if (!showVouchersTab) {
                FloatingActionButton(
                    onClick = {
                        guardMutation {
                            editingAccount = AccountEntity(
                                activityId = activity.id,
                                partyType = partyTab,
                                name = ""
                            )
                        }
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("add_account_fab")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "إضافة حساب")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val tabCount = 1 + (if (showSuppliersTab) 1 else 0) + (if (showVouchersSection) 1 else 0)
            if (tabCount > 1) {
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    var idxCounter = 0
                    SegmentedButton(
                        selected = !showVouchersTab && partyTab == PartyType.CUSTOMER,
                        onClick = {
                            showVouchersTab = false
                            onPartyTabChange(PartyType.CUSTOMER)
                        },
                        shape = SegmentedButtonDefaults.itemShape(idxCounter++, tabCount),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) { Text(labels.customersTabTitle, maxLines = 2) }
                    if (showSuppliersTab) {
                        SegmentedButton(
                            selected = !showVouchersTab && partyTab == PartyType.SUPPLIER,
                            onClick = {
                                showVouchersTab = false
                                onPartyTabChange(PartyType.SUPPLIER)
                            },
                            shape = SegmentedButtonDefaults.itemShape(idxCounter++, tabCount),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) { Text(labels.suppliersTabTitle, maxLines = 2) }
                    }
                    if (showVouchersSection) {
                        SegmentedButton(
                            selected = showVouchersTab,
                            onClick = { showVouchersTab = true },
                            shape = SegmentedButtonDefaults.itemShape(idxCounter, tabCount),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) { Text(s.vouchersTab, maxLines = 2) }
                    }
                }
            }

            if (!showVouchersTab) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp, top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        CompactDateSearchPanel(
                            visible = showSearchBar,
                            period = datePeriod,
                            customDateMillis = customDateMillis,
                            customFromMillis = customFromMillis,
                            customToMillis = customToMillis,
                            onPeriodChange = onDatePeriodChange,
                            onCustomDateSelect = onCustomDateSelect,
                            onCustomRangeSelect = onCustomRangeSelect,
                            searchQuery = searchQuery,
                            onSearchChange = onSearchChange,
                            searchPlaceholder = "بحث بالاسم، المجموعة، أو رقم الجوال...",
                            showDateFilters = false,
                            testTagPrefix = "accounts"
                        )

                        if (uiConfig.isVisibleOnScreen(AppFeatureKey.ACC_SUMMARY_CARD, actType)) {
                            TajerCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("مستحقات لنا (${labels.customersTabTitle})", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(
                                            MoneyMath.formatMoney(totalReceivables, currency),
                                            style = MaterialTheme.typography.titleMedium.tabularNumbers(),
                                            fontWeight = FontWeight.Bold,
                                            color = if (totalReceivables > 0) semantic.profitGreen else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    if (showSuppliersTab) {
                                        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                                            Text("مستحقات علينا للموردين", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text(
                                                MoneyMath.formatMoney(totalPayables, currency),
                                                style = MaterialTheme.typography.titleMedium.tabularNumbers(),
                                                fontWeight = FontWeight.Bold,
                                                color = if (totalPayables > 0) semantic.debtRed else semantic.profitGreen
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    AssistChip(
                                        onClick = {
                                            onExportBalancesPdf(if (balanceFilter == "BELOW_THRESHOLD") "BELOW_THRESHOLD" else partyTab)
                                        },
                                        label = { Text("تقرير الأرصدة PDF") },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    )
                                    AssistChip(
                                        onClick = {
                                            val bf = when (balanceFilter) {
                                                "BELOW_THRESHOLD", "DEBTORS", "CREDIT" -> balanceFilter
                                                else -> "DEBTORS"
                                            }
                                            onOneClickGroupBroadcast(partyTab, bf, MessageChannel.WHATSAPP)
                                        },
                                        label = { Text("بث جماعي واتساب") },
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("accounts_one_click_wa_broadcast")
                                    )
                                    AssistChip(
                                        onClick = {
                                            val bf = when (balanceFilter) {
                                                "BELOW_THRESHOLD", "DEBTORS", "CREDIT" -> balanceFilter
                                                else -> "DEBTORS"
                                            }
                                            onOneClickGroupBroadcast(partyTab, bf, MessageChannel.SMS)
                                        },
                                        label = { Text("إرسال جماعي SMS") },
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("accounts_one_click_sms_broadcast")
                                    )
                                    AssistChip(
                                        onClick = onQuickNavigateMessaging,
                                        label = { Text("مركز الرسائل") },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    )
                                    if (isAdmin && partyTab == PartyType.CUSTOMER && itemsForBatchFee.isNotEmpty() && uiConfig.isVisibleOnScreen(AppFeatureKey.ACC_BATCH_BILLING, actType)) {
                                        AssistChip(
                                            onClick = { guardMutation { showBatchBillingDialog = true } },
                                            label = { Text("قيد رسوم جماعي") },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (partyTab == PartyType.CUSTOMER && uiConfig.isVisibleOnScreen(AppFeatureKey.ACC_PAYMENT_PROGRESS, actType) && (actType == ActivityType.SCHOOL || balanceFilter == "BELOW_THRESHOLD")) {
                            Spacer(Modifier.height(8.dp))
                            TajerCard(
                                containerColor = if (belowThresholdCount > 0) semantic.debtRedContainer.copy(alpha = 0.25f)
                                else semantic.profitGreenContainer.copy(alpha = 0.28f)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("الحد الثابت لنسبة السداد: ${thresholdPercent.toInt()}%", style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            if (belowThresholdCount > 0) "$belowThresholdCount تحت الحد المطلوب (< ${thresholdPercent.toInt()}%)"
                                            else "جميع الحسابات مستوفية للحد المحدد.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (belowThresholdCount > 0) semantic.debtRed else semantic.profitGreen
                                        )
                                    }
                                    AssistChip(
                                        onClick = { guardMutation { showCustomThresholdDialog = true } },
                                        label = { Text("تخصيص") }
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf(25.0, 50.0, 75.0, 100.0).forEach { pct ->
                                        FilterChip(
                                            selected = kotlin.math.abs(thresholdPercent - pct) < 0.5,
                                            onClick = { guardMutation { onUpdateThresholdPercent(pct) } },
                                            label = { Text("${pct.toInt()}%") },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        )
                                    }
                                }
                                if (belowThresholdCount > 0) {
                                    Spacer(Modifier.height(6.dp))
                                    Button(
                                        onClick = onRemindBelowThreshold,
                                        colors = ButtonDefaults.buttonColors(containerColor = semantic.debtRed),
                                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                                    ) {
                                        Text("تذكير غير المسددين ($belowThresholdCount)")
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(6.dp))
                        val filterOptions = buildList {
                            add("ALL" to "الكل")
                            add("DEBTORS" to "المدينون")
                            if (partyTab == PartyType.CUSTOMER) {
                                add("DUE_SOON" to if (dueSoonCount > 0) "تستحق قريباً ($dueSoonCount)" else "تستحق قريباً")
                            }
                            if (partyTab == PartyType.CUSTOMER && uiConfig.isEnabledAnywhere(AppFeatureKey.ACC_PAYMENT_PROGRESS, actType)) {
                                add("BELOW_THRESHOLD" to "تحت الحد (< ${thresholdPercent.toInt()}%)")
                            }
                            add("CREDIT" to "رصيد دائن")
                            add("OVERDUE" to "متأخر السداد")
                            if (partyTab == PartyType.CUSTOMER) {
                                add("TIER_GOLDEN" to CustomerBehaviorTier.GOLDEN.badgeAr)
                                add("TIER_REGULAR" to CustomerBehaviorTier.REGULAR.badgeAr)
                                add("TIER_STOPPED" to CustomerBehaviorTier.STOPPED.badgeAr)
                                add("TIER_DELINQUENT" to CustomerBehaviorTier.DELINQUENT.badgeAr)
                                add("TIER_BLOCKED_CREDIT" to CustomerBehaviorTier.BLOCKED_CREDIT.badgeAr)
                            }
                            add("SUB_EXPIRING" to "اشتراك ينتهي قريباً")
                        }
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(filterOptions, key = { it.first }) { (key, title) ->
                                FilterChip(
                                    selected = balanceFilter == key,
                                    onClick = { onBalanceFilterChange(key) },
                                    label = { Text(title, maxLines = 1) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("accounts_filter_${key.lowercase()}")
                                )
                            }
                        }
                    }

                    if (accounts.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Default.People,
                                title = "لا توجد حسابات مطابقة",
                                subtitle = "اضغط + لإضافة ${if (partyTab == PartyType.CUSTOMER) labels.customerSingular else labels.supplierSingular} جديد",
                                showIcon = false
                            )
                        }
                    } else {
                        item {
                            StatementLedgerHeader(
                                col1Date = "المجموعة / التصنيف",
                                col2Statement = "البيان / الحساب",
                                col3Movement = "الالتزام / التواصل",
                                col4Balance = "الرصيد"
                            )
                        }
                        itemsIndexed(accounts, key = { _, acc -> acc.id }) { index, acc ->
                            val prog = accountProgressMap[acc.id]
                            val behavior = customerBehaviorMap[acc.id]
                            val isCustomer = acc.partyType == PartyType.CUSTOMER
                            val groupOrTier = acc.groupTag.ifBlank {
                                if (acc.tier != AccountTier.RETAIL) AccountTier.labelAr(acc.tier)
                                else if (isCustomer) labels.customerSingular else labels.supplierSingular
                            }
                            val subInfo = buildList {
                                if (isCustomer && behavior != null) add(behavior.tier.badgeAr)
                                if (behavior != null && behavior.dueReminderLabelAr.isNotBlank()) add(behavior.dueReminderLabelAr)
                                if (acc.phone.isNotBlank()) add(acc.phone)
                                if (acc.creditLimit > 0) add("سقف ${MoneyMath.formatPlainNumber(acc.creditLimit)}")
                                acc.subscriptionEndDate?.let { add("انتهاء ${MoneyMath.formatDate(it)}") }
                                if (acc.notes.isNotBlank()) add(acc.notes)
                            }.joinToString(" • ")
                            val movementLabel = when {
                                behavior?.tier == CustomerBehaviorTier.BLOCKED_CREDIT -> "★ محظور آجل"
                                behavior != null && (behavior.isDueSoon || behavior.isOverdue) -> behavior.dueReminderLabelAr
                                isCustomer && prog != null && prog.totalCharged > 0.005 &&
                                    uiConfig.isVisibleOnScreen(AppFeatureKey.ACC_PAYMENT_PROGRESS, actType) ->
                                    "سداد ${MoneyMath.formatPlainNumber(prog.paidPercent).removeSuffix(".00")}%"
                                isCustomer && prog?.isBelowThreshold == true -> "تحت الحد"
                                acc.balance > 0.005 -> if (isCustomer) "عليه لك" else "لك عليه"
                                acc.balance < -0.005 -> "له عندك"
                                else -> "مسدد"
                            }
                            val moveColor = when {
                                behavior?.tier == CustomerBehaviorTier.BLOCKED_CREDIT ||
                                    behavior?.tier == CustomerBehaviorTier.DELINQUENT ||
                                    behavior?.isOverdue == true ||
                                    (isCustomer && prog?.isBelowThreshold == true) -> semantic.debtRed
                                behavior?.isDueSoon == true -> semantic.warningAmber
                                behavior?.tier == CustomerBehaviorTier.GOLDEN -> semantic.profitGreen
                                else -> semantic.infoBlue
                            }
                            val balColor = when {
                                MoneyMath.isZero(acc.balance) -> MaterialTheme.colorScheme.onSurfaceVariant
                                acc.balance > 0 -> semantic.debtRed
                                else -> semantic.profitGreen
                            }
                            val rowBg = when {
                                behavior?.tier == CustomerBehaviorTier.BLOCKED_CREDIT ||
                                    behavior?.isOverdue == true ||
                                    (isCustomer && prog?.isBelowThreshold == true) -> semantic.debtRedContainer.copy(alpha = 0.14f)
                                behavior?.isDueSoon == true -> semantic.warningAmberContainer.copy(alpha = 0.22f)
                                index % 2 == 1 -> semantic.subtleSurface.copy(alpha = 0.55f)
                                else -> MaterialTheme.colorScheme.surface
                            }
                            val docBadge = when {
                                isCustomer && behavior != null -> behavior.tier.starsLabel
                                acc.loyaltyPoints > 0 -> "${acc.loyaltyPoints} ن"
                                else -> null
                            }

                            StatementLedgerRow(
                                dateText = groupOrTier,
                                docTag = docBadge,
                                statementTitle = acc.name,
                                statementSubtitle = subInfo.ifBlank { null },
                                movementText = movementLabel,
                                movementColor = moveColor,
                                balanceText = MoneyMath.formatMoney(acc.balance, currency),
                                balanceColor = balColor,
                                rowBackground = rowBg,
                                testTag = "account_row_${acc.id}",
                                onRowClick = {
                                    onOpenStatement(acc, 0L, System.currentTimeMillis() + 86_400_000L)
                                },
                                actions = buildList {
                                    add(
                                        OverflowMenuAction(s.receiptVoucher, Icons.Default.Payments) {
                                            guardMutation { voucherDraft = acc to VoucherType.RECEIPT }
                                        }
                                    )
                                    if (isAdmin) {
                                        add(
                                            OverflowMenuAction(s.paymentVoucher, Icons.Default.Payments) {
                                                guardMutation { voucherDraft = acc to VoucherType.PAYMENT }
                                            }
                                        )
                                    }
                                    if (behavior != null && acc.balance > 0.005 && (behavior.isDueSoon || behavior.isOverdue)) {
                                        add(
                                            OverflowMenuAction("تذكير استحقاق سريع واتساب", Icons.Default.NotificationsActive, semantic.warningAmber) {
                                                onSendDueReminderWhatsApp(acc, behavior)
                                            }
                                        )
                                    }
                                    add(
                                        OverflowMenuAction(s.statementOfAccount, Icons.AutoMirrored.Filled.ListAlt) {
                                            onOpenStatement(acc, 0L, System.currentTimeMillis() + 86_400_000L)
                                        }
                                    )
                                    add(
                                        OverflowMenuAction("تصدير كشف الحساب PDF", Icons.Default.PictureAsPdf) {
                                            onExportAccountStatementPdf(acc)
                                        }
                                    )
                                    add(
                                        OverflowMenuAction("تذكير واتساب", Icons.Default.Message) {
                                            onSendDirectMessage(acc, MessageChannel.WHATSAPP, templateBody, templateMode)
                                        }
                                    )
                                    add(
                                        OverflowMenuAction("تذكير SMS", Icons.Default.Sms) {
                                            onSendDirectMessage(acc, MessageChannel.SMS, templateBody, templateMode)
                                        }
                                    )
                                    add(
                                        OverflowMenuAction("تعديل البيانات", Icons.Default.Edit) {
                                            guardMutation { editingAccount = acc }
                                        }
                                    )
                                }
                            )
                        }
                        item { LoadMoreFooter(accounts.size, onLoadMoreAccounts) }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        CompactDateSearchPanel(
                            visible = showSearchBar,
                            period = datePeriod,
                            customDateMillis = customDateMillis,
                            customFromMillis = customFromMillis,
                            customToMillis = customToMillis,
                            onPeriodChange = onDatePeriodChange,
                            onCustomDateSelect = onCustomDateSelect,
                            onCustomRangeSelect = onCustomRangeSelect,
                            searchQuery = voucherSearchQuery,
                            onSearchChange = onVoucherSearchChange,
                            searchPlaceholder = "بحث برقم السند أو اسم العميل...",
                            showDateFilters = true,
                            testTagPrefix = "vouchers"
                        )
                    }
                    if (vouchers.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Default.Payments,
                                title = "لا توجد سندات مسجلة",
                                subtitle = "أنشئ سند قبض أو صرف من قائمة ⋮ بجانب أي حساب",
                                showIcon = false
                            )
                        }
                    } else {
                        item {
                            StatementLedgerHeader(
                                col1Date = "التاريخ",
                                col2Statement = "البيان",
                                col3Movement = "النوع / القناة",
                                col4Balance = "المبلغ"
                            )
                        }
                        itemsIndexed(vouchers, key = { _, v -> v.id }) { index, v ->
                            val isCancelled = v.status == DocumentStatus.CANCELLED
                            val isReceipt = v.voucherType == VoucherType.RECEIPT
                            val channelLabel = if (v.paymentChannel == "BANK") s.cardBankLabel else s.cashLabel
                            val fxSub = buildList {
                                if (v.notes.isNotBlank()) add(v.notes)
                                if (v.paymentCurrency.isNotBlank() && !v.paymentCurrency.equals(currency, ignoreCase = true) && v.foreignAmount > 0.0) {
                                    add("${MoneyMath.formatMoney(v.foreignAmount, v.paymentCurrency)} @ ${MoneyMath.formatRate(v.exchangeRateToBase)}")
                                }
                                if (!MoneyMath.isZero(v.fxGainLossBase)) {
                                    add("${s.fxGainLossLabel}: ${MoneyMath.formatMoney(v.fxGainLossBase, currency)}")
                                }
                                if (isCancelled && !v.cancelReason.isNullOrBlank()) add("ملغى: ${v.cancelReason}")
                            }.joinToString(" • ")

                            val rowBg = when {
                                isCancelled -> semantic.debtRedContainer.copy(alpha = 0.16f)
                                index % 2 == 1 -> semantic.subtleSurface.copy(alpha = 0.55f)
                                else -> MaterialTheme.colorScheme.surface
                            }

                            StatementLedgerRow(
                                dateText = MoneyMath.formatDate(v.createdAt),
                                docTag = v.voucherNumber,
                                statementTitle = v.accountNameSnapshot,
                                statementSubtitle = fxSub.ifBlank { null },
                                movementText = "${if (isReceipt) s.receiptVoucher else s.paymentVoucher}\n$channelLabel",
                                movementColor = if (isCancelled || !isReceipt) semantic.debtRed else semantic.infoBlue,
                                balanceText = (if (isCancelled) "" else if (isReceipt) "+" else "-") + MoneyMath.formatMoney(v.amount, currency),
                                balanceColor = if (isCancelled || !isReceipt) semantic.debtRed else semantic.profitGreen,
                                rowBackground = rowBg,
                                testTag = "voucher_row_${v.id}",
                                actions = if (isCancelled) emptyList() else listOf(
                                    OverflowMenuAction("إلغاء السند بسبب", Icons.Default.Cancel, isDestructive = true) {
                                        guardMutation {
                                            if (isAdmin) {
                                                cancellingVoucher = v
                                            } else {
                                                pendingAdminAction = "إلغاء السند ${v.voucherNumber}" to {
                                                    cancellingVoucher = v
                                                }
                                            }
                                        }
                                    }
                                )
                            )
                        }
                        item { LoadMoreFooter(vouchers.size, onLoadMoreVouchers) }
                    }
                }
            }
        }
    }

    // Add / Edit Account Dialog
    editingAccount?.let { acc ->
        var name by remember { mutableStateOf(acc.name) }
        var phone by remember { mutableStateOf(acc.phone) }
        var tier by remember { mutableStateOf(acc.tier) }
        var groupTag by remember { mutableStateOf(acc.groupTag) }
        var creditLimitStr by remember { mutableStateOf(if (acc.creditLimit > 0) MoneyMath.formatPlainNumber(acc.creditLimit).replace(",", "") else "") }
        var dueDateStr by remember { mutableStateOf(acc.dueDate?.let { MoneyMath.formatDate(it) } ?: "") }
        var manualBehaviorTier by remember { mutableStateOf(acc.manualBehaviorTier) }
        var subEndStr by remember { mutableStateOf(acc.subscriptionEndDate?.let { MoneyMath.formatDate(it) } ?: "") }
        var notes by remember { mutableStateOf(acc.notes) }
        var balStr by remember { mutableStateOf(if (acc.id == 0L) "0" else MoneyMath.formatPlainNumber(acc.balance).replace(",", "")) }

        AlertDialog(
            onDismissRequest = { editingAccount = null },
            title = { Text(if (acc.id == 0L) "إضافة حساب جديد" else "تعديل بيانات الحساب") },
            text = {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 440.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("الاسم *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("رقم الجوال (مع رمز الدولة للواتساب)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (acc.partyType == PartyType.CUSTOMER) {
                        item {
                            Text("فئة التسعير:", style = MaterialTheme.typography.labelLarge)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(AccountTier.RETAIL, AccountTier.WHOLESALE, AccountTier.VIP).forEach { t ->
                                    FilterChip(
                                        selected = tier == t,
                                        onClick = { tier = t },
                                        label = { Text(AccountTier.labelAr(t)) }
                                    )
                                }
                            }
                        }
                        item {
                            Text("تصنيف الالتزام السلوكي:", style = MaterialTheme.typography.labelLarge)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                FilterChip(
                                    selected = manualBehaviorTier.isBlank(),
                                    onClick = { manualBehaviorTier = "" },
                                    label = { Text("تقييم تلقائي") },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                                CustomerBehaviorTier.entries.forEach { bTier ->
                                    FilterChip(
                                        selected = manualBehaviorTier == bTier.code,
                                        onClick = { manualBehaviorTier = bTier.code },
                                        label = { Text(bTier.badgeAr) },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    )
                                }
                            }
                        }
                    }
                    item {
                        OutlinedTextField(
                            value = groupTag,
                            onValueChange = { groupTag = it },
                            label = { Text("الصف / المجموعة / المنطقة (اختياري)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = creditLimitStr,
                                onValueChange = { creditLimitStr = it },
                                label = { Text("الحد الائتماني") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            if (acc.id == 0L) {
                                OutlinedTextField(
                                    value = balStr,
                                    onValueChange = { balStr = it },
                                    label = { Text("رصيد افتتاحي") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                    item {
                        OutlinedTextField(
                            value = dueDateStr,
                            onValueChange = { dueDateStr = it },
                            label = { Text("تاريخ استحقاق السداد (YYYY-MM-DD)") },
                            placeholder = { Text("2026-12-30") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("account_due_date_input")
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = subEndStr,
                            onValueChange = { subEndStr = it },
                            label = { Text("تاريخ انتهاء الاشتراك (YYYY-MM-DD)") },
                            placeholder = { Text("2027-06-30") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            label = { Text("ملاحظات / ولي الأمر") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveAccount(
                            acc.copy(
                                name = name.trim(),
                                phone = phone.trim(),
                                tier = tier,
                                manualBehaviorTier = manualBehaviorTier,
                                groupTag = groupTag.trim(),
                                creditLimit = MoneyMath.round2(kotlin.math.abs(creditLimitStr.toDoubleOrNull() ?: 0.0)),
                                dueDate = MoneyMath.parseDateOrNull(dueDateStr),
                                subscriptionEndDate = MoneyMath.parseDateOrNull(subEndStr),
                                notes = notes.trim(),
                                balance = if (acc.id == 0L) kotlin.math.abs(balStr.toDoubleOrNull() ?: 0.0) else acc.balance
                            )
                        )
                        editingAccount = null
                    },
                    enabled = name.trim().isNotEmpty(),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("حفظ") }
            },
            dismissButton = {
                OutlinedButton(onClick = { editingAccount = null }) { Text("إلغاء") }
            }
        )
    }

    // Create Voucher Dialog with Multi-Currency FX & Cash / Bank channel
    voucherDraft?.let { (acc, vType) ->
        val currencyChoices = remember(activeCurrencies, currency, activity.id) {
            activeCurrencies.filter { it.isActive }.ifEmpty {
                listOf(
                    CurrencyEntity(
                        activityId = activity.id,
                        code = "BASE",
                        symbol = currency,
                        nameAr = currency,
                        nameEn = currency,
                        rateToBase = 1.0,
                        isBase = true,
                        isActive = true
                    )
                )
            }
        }
        var selectedCurrency by remember(acc.id, vType) { mutableStateOf(currency) }
        var rateStr by remember(acc.id, vType) { mutableStateOf("1") }
        var amountStr by remember(acc.id, vType) { mutableStateOf("") }
        var settledBaseStr by remember(acc.id, vType) { mutableStateOf("") }
        var paymentChannel by remember(acc.id, vType) { mutableStateOf("CASH") }
        var notes by remember(acc.id, vType) { mutableStateOf("") }

        val isForeign = !selectedCurrency.equals(currency, ignoreCase = true)
        val parsedAmount = amountStr.toDoubleOrNull() ?: 0.0
        val parsedRate = (rateStr.toDoubleOrNull() ?: 1.0).coerceAtLeast(0.0001)
        val baseEquivalent = if (isForeign) {
            MoneyMath.convertForeignToBase(parsedAmount, parsedRate)
        } else {
            MoneyMath.round2(parsedAmount)
        }
        val customSettled = settledBaseStr.toDoubleOrNull()?.takeIf { it > 0.0 }
        val previewFxDiff = if (isForeign && customSettled != null && parsedAmount > 0.0) {
            if (vType == VoucherType.RECEIPT) {
                MoneyMath.computeReceiptFxGainLoss(baseEquivalent, customSettled)
            } else {
                MoneyMath.computePaymentFxGainLoss(baseEquivalent, customSettled)
            }
        } else 0.0
        val title = if (vType == VoucherType.RECEIPT) "${s.receiptVoucher} — ${acc.name}" else "${s.paymentVoucher} — ${acc.name}"

        AlertDialog(
            onDismissRequest = { voucherDraft = null },
            title = { Text(title) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "الرصيد الحالي: ${MoneyMath.formatMoney(acc.balance, currency)}",
                        style = MaterialTheme.typography.bodyMedium.tabularNumbers()
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = paymentChannel == "CASH",
                            onClick = { paymentChannel = "CASH" },
                            label = { Text(s.cashLabel) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                        FilterChip(
                            selected = paymentChannel == "BANK",
                            onClick = { paymentChannel = "BANK" },
                            label = { Text(s.cardBankLabel) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                    if (currencyChoices.size > 1) {
                        Text(
                            s.collectionCurrency,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            currencyChoices.forEach { c ->
                                FilterChip(
                                    selected = selectedCurrency.equals(c.symbol, ignoreCase = true),
                                    onClick = {
                                        selectedCurrency = c.symbol
                                        rateStr = MoneyMath.formatRate(c.rateToBase).replace(",", "")
                                    },
                                    label = { Text(c.symbol) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = amountStr,
                        onValueChange = { amountStr = it },
                        label = { Text("المبلغ ($selectedCurrency) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (isForeign) {
                        OutlinedTextField(
                            value = rateStr,
                            onValueChange = { rateStr = it },
                            label = { Text("${s.exchangeRateLabel} $currency)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (parsedAmount > 0.0) {
                            Text(
                                "${s.baseEquivalent}: ${MoneyMath.formatMoney(baseEquivalent, currency)}",
                                style = MaterialTheme.typography.labelLarge.tabularNumbers(),
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        OutlinedTextField(
                            value = settledBaseStr,
                            onValueChange = { settledBaseStr = it },
                            label = { Text("تسوية من رصيد الحساب ($currency) - اختياري") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (!MoneyMath.isZero(previewFxDiff)) {
                            Text(
                                "${s.fxGainLossLabel}: ${MoneyMath.formatMoney(previewFxDiff, currency)}",
                                style = MaterialTheme.typography.labelMedium.tabularNumbers(),
                                color = if (previewFxDiff >= 0.0) semantic.profitGreen else semantic.debtRed,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("البيان / الملاحظات") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCreateVoucher(
                            vType,
                            acc,
                            baseEquivalent,
                            paymentChannel,
                            notes,
                            selectedCurrency,
                            if (isForeign) parsedRate else 1.0,
                            if (isForeign) MoneyMath.round2(parsedAmount) else null,
                            if (isForeign) customSettled else null
                        )
                        voucherDraft = null
                    },
                    enabled = parsedAmount > 0.0 && (!isForeign || parsedRate > 0.0),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text(s.save) }
            },
            dismissButton = {
                OutlinedButton(onClick = { voucherDraft = null }, modifier = Modifier.heightIn(min = 48.dp)) { Text(s.cancel) }
            }
        )
    }

    // Cancel Voucher Reason Dialog
    cancellingVoucher?.let { v ->
        var reason by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { cancellingVoucher = null },
            title = { Text("إلغاء السند ${v.voucherNumber}") },
            text = {
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("سبب الإلغاء (إجباري) *") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCancelVoucher(v.id, reason)
                        cancellingVoucher = null
                    },
                    enabled = reason.trim().isNotEmpty(),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("تأكيد الإلغاء") }
            },
            dismissButton = {
                OutlinedButton(onClick = { cancellingVoucher = null }) { Text("تراجع") }
            }
        )
    }

    if (showBatchBillingDialog) {
        BatchSchoolBillingDialog(
            activity = activity,
            accounts = allAccountsForBatch,
            items = itemsForBatchFee,
            onSubmitBatchFee = onPostBatchSchoolFee,
            onDismiss = { showBatchBillingDialog = false }
        )
    }

    if (showCustomThresholdDialog) {
        var customStr by remember { mutableStateOf(thresholdPercent.toInt().toString()) }
        AlertDialog(
            onDismissRequest = { showCustomThresholdDialog = false },
            title = { Text("تحديد حد نسبة السداد الثابت") },
            text = {
                OutlinedTextField(
                    value = customStr,
                    onValueChange = { customStr = it },
                    label = { Text("النسبة المئوية المطلوبة (0 - 100%)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val valPct = customStr.toDoubleOrNull()
                        if (valPct != null) {
                            onUpdateThresholdPercent(valPct)
                        }
                        showCustomThresholdDialog = false
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("حفظ الحد") }
            },
            dismissButton = {
                OutlinedButton(onClick = { showCustomThresholdDialog = false }) { Text("إلغاء") }
            }
        )
    }

    pendingAdminAction?.let { (title, action) ->
        AdminPinApprovalDialog(
            actionTitle = title,
            onVerifyPin = onVerifyAdminPin,
            onApproved = {
                pendingAdminAction = null
                action()
            },
            onDismiss = { pendingAdminAction = null }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StatementOfAccountDialog(
    state: StatementDialogState,
    currency: String,
    activity: ActivityProfileEntity? = null,
    onFilterPeriod: (Long, Long) -> Unit,
    onExportPdf: () -> Unit = {},
    onDismiss: () -> Unit
) {
    val semantic = LocalTajerColors.current
    val s = LocalTajerStrings.current
    val actType = remember(activity?.activityType) { ActivityType.fromCode(activity?.activityType ?: ActivityType.GENERAL.code) }
    val branding = remember(actType) { actType.branding() }
    val visuals = actType.visualSet()
    val now = System.currentTimeMillis() + 86_400_000L
    val closingBal = state.entries.lastOrNull { !it.isCancelled }?.runningBalance ?: state.account.balance
    val headerTitle = if (activity != null) branding.statementTitle else s.statementOfAccount

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.linearGradient(listOf(visuals.gradientStart, visuals.gradientEnd)))
                    .padding(14.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        headerTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "${branding.counterpartyLabel}: ${state.account.name}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.92f)
                    )
                    if (activity != null) {
                        Text(
                            "${activity.businessName} • ${branding.badgeTag}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                    }
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = state.fromMillis == 0L,
                        onClick = { onFilterPeriod(0L, now) },
                        label = { Text(s.periodAll) },
                        modifier = Modifier.heightIn(min = 44.dp)
                    )
                    FilterChip(
                        selected = state.fromMillis == MoneyMath.startOfMonthMillis(),
                        onClick = { onFilterPeriod(MoneyMath.startOfMonthMillis(), now) },
                        label = { Text(s.periodMonth) },
                        modifier = Modifier.heightIn(min = 44.dp)
                    )
                    FilterChip(
                        selected = state.fromMillis == MoneyMath.startOfTodayMillis(),
                        onClick = { onFilterPeriod(MoneyMath.startOfTodayMillis(), now) },
                        label = { Text(s.periodToday) },
                        modifier = Modifier.heightIn(min = 44.dp)
                    )
                }

                // Opening & Closing KPI Summary Box
                Surface(
                    color = visuals.softContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(s.openingBalanceLabel, style = MaterialTheme.typography.labelMedium)
                            Text(
                                MoneyMath.formatMoney(state.openingBalance, currency),
                                style = MaterialTheme.typography.labelMedium.tabularNumbers(),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("الرصيد الختامي", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            Text(
                                MoneyMath.formatMoney(closingBal, currency),
                                style = MaterialTheme.typography.titleSmall.tabularNumbers(),
                                fontWeight = FontWeight.ExtraBold,
                                color = if (closingBal > 0.005) semantic.profitGreen else if (closingBal < -0.005) semantic.debtRed else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                HorizontalDivider()

                if (state.entries.isEmpty()) {
                    Text("لا توجد حركات في الفترة المحددة.", style = MaterialTheme.typography.bodyMedium)
                } else {
                    LazyColumn(
                        modifier = Modifier.heightIn(max = 310.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(state.entries.size) { index ->
                            val e = state.entries[index]
                            Surface(
                                color = if (e.isCancelled) semantic.debtRedContainer.copy(alpha = 0.25f)
                                else if (index % 2 == 0) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                                else Color.Transparent,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            "${e.docNumber} • ${MoneyMath.formatDate(e.dateMillis)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (e.isCancelled) semantic.debtRed else visuals.accentColor,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            "الرصيد: ${MoneyMath.formatMoney(e.runningBalance, currency)}",
                                            style = MaterialTheme.typography.labelMedium.tabularNumbers(),
                                            fontWeight = FontWeight.Bold,
                                            color = if (e.runningBalance > 0.005) semantic.profitGreen else if (e.runningBalance < -0.005) semantic.debtRed else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Text(
                                        e.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (e.isCancelled) semantic.debtRed else MaterialTheme.colorScheme.onSurface
                                    )
                                    if (e.debit > 0.005 || e.credit > 0.005) {
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            if (e.debit > 0.005) {
                                                Surface(
                                                    color = semantic.profitGreenContainer.copy(alpha = 0.7f),
                                                    shape = RoundedCornerShape(6.dp)
                                                ) {
                                                    Text(
                                                        "+ ${s.debitLabel}: ${MoneyMath.formatMoney(e.debit, currency)}",
                                                        style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                                                        color = semantic.profitGreen,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                    )
                                                }
                                            }
                                            if (e.credit > 0.005) {
                                                Surface(
                                                    color = semantic.debtRedContainer.copy(alpha = 0.7f),
                                                    shape = RoundedCornerShape(6.dp)
                                                ) {
                                                    Text(
                                                        "- ${s.creditEntryLabel}: ${MoneyMath.formatMoney(e.credit, currency)}",
                                                        style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                                                        color = semantic.debtRed,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onExportPdf,
                colors = ButtonDefaults.buttonColors(containerColor = visuals.accentColor),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text(s.savePdf)
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) { Text(s.close) }
        }
    )
}

