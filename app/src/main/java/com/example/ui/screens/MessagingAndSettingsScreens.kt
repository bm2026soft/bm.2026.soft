package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.AccountEntity
import com.example.data.local.ActivityProfileEntity
import com.example.data.local.AppSettingsEntity
import com.example.data.local.CostingMethod
import com.example.data.local.CurrencyEntity
import com.example.data.local.MessageChannel
import com.example.data.local.MessageLogEntity
import com.example.data.local.MessageTemplateEntity
import com.example.data.local.PartyType
import com.example.data.local.TemplateMode
import com.example.data.repository.ActivityDbCounts
import com.example.data.repository.DataClearScope
import com.example.data.repository.SettingsResetScope
import com.example.domain.ActivityType
import com.example.domain.ActivityUiConfig
import com.example.domain.AppFeatureKey
import com.example.domain.AppFontChoice
import com.example.domain.AppFontScale
import com.example.domain.AppLanguage
import com.example.domain.AppPaletteTheme
import com.example.domain.AppSectionKey
import com.example.domain.CurrencyCatalog
import com.example.domain.FeatureCategory
import com.example.domain.FeaturePlacement
import com.example.domain.HiddenMenuShortcut
import com.example.domain.HomeTileGroup
import com.example.domain.HomeTileKey
import com.example.domain.LocalTajerStrings
import com.example.domain.MoneyMath
import com.example.domain.PdfColorTheme
import com.example.domain.UiConfigPreset
import com.example.domain.branding
import com.example.domain.groupBroadcastOptions
import com.example.domain.labels
import com.example.domain.messagePresets
import com.example.ui.BulkQueueState
import com.example.ui.DriveUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GoogleDriveBackupCard
import com.example.ui.components.MoneyFlowBadge
import com.example.ui.components.StatementLedgerHeader
import com.example.ui.components.StatementLedgerRow
import com.example.ui.components.TajerCard
import com.example.ui.theme.LocalTajerColors
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.fontFamilyForChoice
import com.example.ui.theme.tabularNumbers
import com.example.ui.theme.visualSet
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.ui.platform.LocalContext
import com.example.util.DeviceIdentifier
import com.example.util.LicenseStatusInfo
import com.example.util.LicenseStatusType
import com.example.util.MessagingHelper

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MessagingScreen(
    activity: ActivityProfileEntity,
    uiConfig: ActivityUiConfig = ActivityUiConfig(),
    templates: List<MessageTemplateEntity>,
    messageLogs: List<MessageLogEntity>,
    allAccounts: List<AccountEntity> = emptyList(),
    sampleAccount: AccountEntity? = allAccounts.firstOrNull(),
    accountProgressMap: Map<Long, MoneyMath.AccountPaymentProgress> = emptyMap(),
    thresholdPercent: Double = 50.0,
    onSaveTemplate: (MessageTemplateEntity) -> Unit,
    onUpdateOrgProfile: (String, String, String, String, String, String) -> Unit = { _, _, _, _, _, _ -> },
    onSendDirectMessage: (AccountEntity, String, String, String, Boolean) -> Unit = { _, _, _, _, _ -> },
    onOneClickGroupBroadcast: (partyFilter: String, balanceStatus: String, minDebt: Double, channel: String, templateBody: String, templateMode: String, includeOrgSignature: Boolean) -> Unit = { _, _, _, _, _, _, _ -> },
    onStartBulkQueue: (partyFilter: String, balanceStatus: String, minDebt: Double, body: String, mode: String, includeOrgSignature: Boolean) -> Unit,
    isReadOnly: Boolean = false,
    onShowSubscriptionExpired: () -> Unit = {}
) {
    val actType = ActivityType.fromCode(activity.activityType)
    val labels = actType.labels()
    val branding = remember(actType) { actType.branding() }
    val visuals = actType.visualSet()
    val presets = remember(actType, thresholdPercent) { actType.messagePresets(thresholdPercent) }
    val broadcastOptions = remember(actType, thresholdPercent) { actType.groupBroadcastOptions(thresholdPercent) }
    val semantic = LocalTajerColors.current
    val defaultTpl = templates.firstOrNull()

    val showBulkSend = uiConfig.isVisibleOnScreen(AppFeatureKey.MSG_BULK_SEND, actType)
    val showHistory = uiConfig.isVisibleOnScreen(AppFeatureKey.MSG_HISTORY, actType)

    var subTab by remember(showBulkSend, showHistory) {
        mutableStateOf(if (showBulkSend) 0 else if (showHistory) 1 else 0)
    } // 0 = Send & Templates, 1 = History
    var sendTargetMode by remember { mutableStateOf(0) } // 0 = Bulk filtered queue, 1 = Single person
    var msgMode by remember(defaultTpl?.id) { mutableStateOf(defaultTpl?.mode ?: TemplateMode.VARIABLE) }
    var bodyText by remember(defaultTpl?.id) { mutableStateOf(defaultTpl?.body ?: labels.defaultTemplateBody) }
    var selectedPresetTitle by remember { mutableStateOf<String?>(null) }
    var includeOrgSignature by remember { mutableStateOf(true) }
    var partyFilter by remember { mutableStateOf(PartyType.CUSTOMER) }
    var balanceFilter by remember { mutableStateOf("DEBTORS") }
    var minDebtStr by remember { mutableStateOf("0") }
    var singleSearch by remember { mutableStateOf("") }
    var selectedSingleAccountId by remember(activity.id) { mutableStateOf<Long?>(sampleAccount?.id) }
    var showEditOrgDialog by remember { mutableStateOf(false) }

    val selectedSingleAccount = remember(allAccounts, selectedSingleAccountId, sampleAccount) {
        allAccounts.firstOrNull { it.id == selectedSingleAccountId }
            ?: sampleAccount
            ?: allAccounts.firstOrNull()
    }

    val minDebtVal = minDebtStr.toDoubleOrNull() ?: 0.0
    val matchingBulkRecipients = remember(allAccounts, accountProgressMap, partyFilter, balanceFilter, minDebtVal) {
        allAccounts.filter { acc ->
            val matchParty = partyFilter == "ALL" || acc.partyType == partyFilter
            val matchBal = when (balanceFilter) {
                "DEBTORS" -> acc.balance > 0.005 && acc.balance >= minDebtVal
                "CREDIT" -> acc.balance < -0.005
                "BELOW_THRESHOLD" -> acc.partyType == PartyType.CUSTOMER && (accountProgressMap[acc.id]?.isBelowThreshold == true)
                else -> true
            }
            matchParty && matchBal
        }
    }

    val filteredSingleAccounts = remember(allAccounts, singleSearch) {
        val q = singleSearch.trim()
        if (q.isEmpty()) allAccounts.take(6)
        else allAccounts.filter {
            it.name.contains(q, ignoreCase = true) ||
                it.phone.contains(q, ignoreCase = true) ||
                it.groupTag.contains(q, ignoreCase = true)
        }.take(8)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        if (showBulkSend && showHistory) {
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                SegmentedButton(
                    selected = subTab == 0,
                    onClick = { subTab = 0 },
                    shape = SegmentedButtonDefaults.itemShape(0, 2),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("القوالب والإرسال", maxLines = 2, overflow = TextOverflow.Ellipsis) }
                SegmentedButton(
                    selected = subTab == 1,
                    onClick = { subTab = 1 },
                    shape = SegmentedButtonDefaults.itemShape(1, 2),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("سجل الرسائل (${messageLogs.size})", maxLines = 2, overflow = TextOverflow.Ellipsis) }
            }
        }

        if (subTab == 0 && showBulkSend) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. Organization Sender Identity & Phones Header Card
                item {
                    TajerCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "مرسل الرسائل: ${activity.senderName.ifBlank { activity.businessName }}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    if (activity.phoneNumbers.isNotBlank()) "أرقام التواصل: ${activity.phoneNumbers}"
                                    else "لم تُضف أرقام المنشأة بعد (تظهر أسفل الرسائل)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (activity.phoneNumbers.isNotBlank()) MaterialTheme.colorScheme.onSurfaceVariant else semantic.warningAmber
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    if (isReadOnly) onShowSubscriptionExpired() else showEditOrgDialog = true
                                },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("تعديل", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "تضمين أرقام المنشأة والعبارة الختامية أسفل الرسالة",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f)
                            )
                            Switch(
                                checked = includeOrgSignature,
                                onCheckedChange = { includeOrgSignature = it }
                            )
                        }
                    }
                }

                // 1b. One-Click Group Broadcast Hub Tailored to This Activity
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(Brush.linearGradient(listOf(visuals.gradientStart, visuals.gradientEnd)))
                            .padding(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    "رسائل جماعية بضغطة زر واحدة (${actType.titleAr})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "أرسل بثاً جماعياً فورياً عبر واتساب أو SMS لفئات ${labels.customersTabTitle} و${labels.suppliersTabTitle}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.88f)
                                )
                            }

                            broadcastOptions.forEach { opt ->
                                val optCount = allAccounts.count { acc ->
                                    val matchParty = opt.partyFilter == "ALL" || acc.partyType == opt.partyFilter
                                    val matchBal = when (opt.balanceFilter) {
                                        "DEBTORS" -> acc.balance > 0.005
                                        "CREDIT" -> acc.balance < -0.005
                                        "BELOW_THRESHOLD" -> acc.partyType == PartyType.CUSTOMER && (accountProgressMap[acc.id]?.isBelowThreshold == true)
                                        else -> true
                                    }
                                    matchParty && matchBal
                                }
                                Surface(
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    opt.title,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = visuals.accentColor
                                                )
                                                Text(
                                                    opt.subtitle,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Surface(
                                                color = visuals.softContainer,
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text(
                                                    "$optCount مستلم",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = visuals.accentColor,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Button(
                                                onClick = {
                                                    onOneClickGroupBroadcast(
                                                        opt.partyFilter,
                                                        opt.balanceFilter,
                                                        0.0,
                                                        MessageChannel.WHATSAPP,
                                                        opt.body,
                                                        opt.mode,
                                                        includeOrgSignature
                                                    )
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = semantic.profitGreen),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 48.dp)
                                            ) {
                                                Icon(Icons.Default.Message, contentDescription = null, modifier = Modifier.size(18.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("بث واتساب")
                                            }
                                            OutlinedButton(
                                                onClick = {
                                                    onOneClickGroupBroadcast(
                                                        opt.partyFilter,
                                                        opt.balanceFilter,
                                                        0.0,
                                                        MessageChannel.SMS,
                                                        opt.body,
                                                        opt.mode,
                                                        includeOrgSignature
                                                    )
                                                },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 48.dp)
                                            ) {
                                                Icon(Icons.Default.Sms, contentDescription = null, modifier = Modifier.size(18.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("SMS جماعي")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 2. Activity-Tailored Ready-Made Templates
                item {
                    TajerCard {
                        Text(
                            "قوالب جاهزة لنشاط (${actType.titleAr}) — اضغط للاختيار:",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            presets.forEach { preset ->
                                FilterChip(
                                    selected = selectedPresetTitle == preset.title,
                                    onClick = {
                                        selectedPresetTitle = preset.title
                                        bodyText = preset.body
                                        msgMode = preset.mode
                                        partyFilter = preset.partyHint
                                        balanceFilter = preset.balanceHint
                                    },
                                    label = { Text(preset.title) },
                                    modifier = Modifier.heightIn(min = 44.dp)
                                )
                            }
                        }
                    }
                }

                // 3. Message Editor & Friendly Variable Chips
                item {
                    TajerCard {
                        Text("صياغة الرسالة", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(6.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = msgMode == TemplateMode.VARIABLE,
                                onClick = { msgMode = TemplateMode.VARIABLE },
                                label = { Text("رسالة مخصصة بالاسم والرصيد") },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                            FilterChip(
                                selected = msgMode == TemplateMode.UNIFIED,
                                onClick = { msgMode = TemplateMode.UNIFIED },
                                label = { Text("رسالة موحدة للجميع") },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }

                        if (msgMode == TemplateMode.VARIABLE) {
                            Spacer(Modifier.height(8.dp))
                            Text("إدراج بيانات تلقائية بضغطة زر:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(4.dp))
                            val quickTags = buildList {
                                add("الاسم" to "{name}")
                                add("الرصيد" to "{balance}")
                                add("العملة" to "{currency}")
                                add("اسم المنشأة" to "{businessName}")
                                add("أرقام المنشأة" to "{orgPhone}")
                                add("العنوان" to "{orgAddress}")
                                add("التاريخ" to "{date}")
                                if (actType == ActivityType.SCHOOL) {
                                    add("نسبة السداد" to "{paidPercent}")
                                    add("المسدد" to "{paid}")
                                    add("الرسوم" to "{totalFees}")
                                    add("الحد المطلوب" to "{threshold}")
                                }
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                quickTags.forEach { (labelAr, tag) ->
                                    AssistChip(
                                        onClick = { bodyText = "$bodyText $tag".trimStart() },
                                        label = { Text("$labelAr $tag") },
                                        modifier = Modifier.heightIn(min = 40.dp)
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = bodyText,
                            onValueChange = {
                                bodyText = it
                                selectedPresetTitle = null
                            },
                            label = { Text("نص الرسالة") },
                            minLines = 3,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = {
                                if (isReadOnly) {
                                    onShowSubscriptionExpired()
                                } else {
                                    onSaveTemplate(
                                        MessageTemplateEntity(
                                            id = defaultTpl?.id ?: 0L,
                                            activityId = activity.id,
                                            title = labels.defaultTemplateTitle,
                                            mode = msgMode,
                                            body = bodyText,
                                            isDefault = true
                                        )
                                    )
                                }
                            },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("حفظ النص كقالب افتراضي للنشاط")
                        }
                    }
                }

                // 4. WhatsApp-style Live Preview Bubble
                item {
                    val previewAcc = selectedSingleAccount ?: AccountEntity(
                        activityId = activity.id,
                        name = if (actType == ActivityType.SCHOOL) "أحمد العتيبي" else "عبدالله المنصور",
                        balance = 450.0
                    )
                    val previewProgress = accountProgressMap[previewAcc.id]
                        ?: MoneyMath.computeAccountPaymentProgress(previewAcc.balance, previewAcc.balance, thresholdPercent)
                    val previewMsg = MessagingHelper.renderMessage(
                        templateBody = bodyText,
                        mode = msgMode,
                        account = previewAcc,
                        activity = activity,
                        channel = MessageChannel.WHATSAPP,
                        progress = previewProgress,
                        thresholdPercent = thresholdPercent,
                        includeOrgSignature = includeOrgSignature
                    )
                    TajerCard(containerColor = semantic.profitGreenContainer.copy(alpha = 0.45f)) {
                        Text(
                            "معاينة الرسالة النهائية (كما تصل لـ ${previewAcc.name}):",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(6.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                previewMsg,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }

                // 5. Send Mode Selector & Dispatch Card (Single Person vs Bulk Queue)
                item {
                    TajerCard {
                        Text("طريقة الإرسال", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(8.dp))
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            SegmentedButton(
                                selected = sendTargetMode == 0,
                                onClick = { sendTargetMode = 0 },
                                shape = SegmentedButtonDefaults.itemShape(0, 2),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) { Text("إرسال جماعي متسلسل") }
                            SegmentedButton(
                                selected = sendTargetMode == 1,
                                onClick = { sendTargetMode = 1 },
                                shape = SegmentedButtonDefaults.itemShape(1, 2),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) { Text("إرسال لشخص محدد") }
                        }

                        Spacer(Modifier.height(10.dp))
                        if (sendTargetMode == 1) {
                            OutlinedTextField(
                                value = singleSearch,
                                onValueChange = { singleSearch = it },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                label = { Text("ابحث باسم ${labels.customerSingular} أو الجوال...") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(8.dp))
                            if (filteredSingleAccounts.isEmpty()) {
                                Text(
                                    "لا يوجد حسابات مطابقة.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    filteredSingleAccounts.forEach { acc ->
                                        val isSelected = selectedSingleAccount?.id == acc.id
                                        val isDebtPositive = acc.balance > 0.005
                                        Surface(
                                            onClick = { selectedSingleAccountId = acc.id },
                                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                            shape = MaterialTheme.shapes.small,
                                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (isSelected) Icons.Default.CheckCircle else Icons.Default.Person,
                                                    contentDescription = null,
                                                    tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(acc.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                                    Text(
                                                        acc.phone.ifBlank { "بدون رقم جوال" },
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                Text(
                                                    MoneyMath.formatMoney(acc.balance, activity.currencySymbol),
                                                    style = MaterialTheme.typography.bodySmall.tabularNumbers(),
                                                    color = if (isDebtPositive) semantic.profitGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        selectedSingleAccount?.let { acc ->
                                            onSendDirectMessage(acc, MessageChannel.WHATSAPP, bodyText, msgMode, includeOrgSignature)
                                        }
                                    },
                                    enabled = selectedSingleAccount != null,
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Default.Message, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("إرسال واتساب")
                                }
                                OutlinedButton(
                                    onClick = {
                                        selectedSingleAccount?.let { acc ->
                                            onSendDirectMessage(acc, MessageChannel.SMS, bodyText, msgMode, includeOrgSignature)
                                        }
                                    },
                                    enabled = selectedSingleAccount != null,
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Default.Sms, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("إرسال SMS")
                                }
                            }
                        } else {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(
                                    selected = partyFilter == PartyType.CUSTOMER,
                                    onClick = { partyFilter = PartyType.CUSTOMER },
                                    label = { Text(labels.customersTabTitle) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                                FilterChip(
                                    selected = partyFilter == PartyType.SUPPLIER,
                                    onClick = { partyFilter = PartyType.SUPPLIER },
                                    label = { Text(labels.suppliersTabTitle) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                                FilterChip(
                                    selected = partyFilter == "ALL",
                                    onClick = { partyFilter = "ALL" },
                                    label = { Text("الكل") },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(
                                    selected = balanceFilter == "DEBTORS",
                                    onClick = { balanceFilter = "DEBTORS" },
                                    label = { Text("المدينون / المتأخرون فقط") },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                                if (partyFilter == PartyType.CUSTOMER || partyFilter == "ALL") {
                                    FilterChip(
                                        selected = balanceFilter == "BELOW_THRESHOLD",
                                        onClick = {
                                            partyFilter = PartyType.CUSTOMER
                                            balanceFilter = "BELOW_THRESHOLD"
                                        },
                                        label = { Text("تحت حد السداد (< ${thresholdPercent.toInt()}%)") },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    )
                                }
                                FilterChip(
                                    selected = balanceFilter == "CREDIT",
                                    onClick = { balanceFilter = "CREDIT" },
                                    label = { Text("رصيد دائن") },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                                FilterChip(
                                    selected = balanceFilter == "ALL",
                                    onClick = { balanceFilter = "ALL" },
                                    label = { Text("الجميع") },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                            if (balanceFilter == "DEBTORS") {
                                Spacer(Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = minDebtStr,
                                    onValueChange = { minDebtStr = it },
                                    label = { Text("الحد الأدنى للدين (${activity.currencySymbol})") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                "المستلمون المطابقون للتصفية الآن: ${matchingBulkRecipients.size} حساب",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (matchingBulkRecipients.isNotEmpty()) semantic.profitGreen else semantic.debtRed,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        onOneClickGroupBroadcast(
                                            partyFilter,
                                            balanceFilter,
                                            minDebtVal,
                                            MessageChannel.WHATSAPP,
                                            bodyText,
                                            msgMode,
                                            includeOrgSignature
                                        )
                                    },
                                    enabled = matchingBulkRecipients.isNotEmpty(),
                                    colors = ButtonDefaults.buttonColors(containerColor = semantic.profitGreen),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("one_click_group_wa_btn")
                                ) {
                                    Icon(Icons.Default.Message, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("واتساب جماعي (${matchingBulkRecipients.size})")
                                }
                                OutlinedButton(
                                    onClick = {
                                        onOneClickGroupBroadcast(
                                            partyFilter,
                                            balanceFilter,
                                            minDebtVal,
                                            MessageChannel.SMS,
                                            bodyText,
                                            msgMode,
                                            includeOrgSignature
                                        )
                                    },
                                    enabled = matchingBulkRecipients.isNotEmpty(),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("one_click_group_sms_btn")
                                ) {
                                    Icon(Icons.Default.Sms, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("SMS جماعي (${matchingBulkRecipients.size})")
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = {
                                    onStartBulkQueue(
                                        partyFilter,
                                        balanceFilter,
                                        minDebtVal,
                                        bodyText,
                                        msgMode,
                                        includeOrgSignature
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 50.dp)
                                    .testTag("start_bulk_queue_btn")
                            ) {
                                Icon(Icons.Default.Campaign, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("بدء قائمة الإرسال خطوة بخطوة (${matchingBulkRecipients.size})")
                            }
                        }
                    }
                }
            }
        } else if (showHistory) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                if (messageLogs.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Default.Message,
                            title = "سجل الرسائل فارغ",
                            subtitle = "جميع رسائل واتساب و SMS المرسلة تُحفظ هنا محلياً",
                            showIcon = false
                        )
                    }
                } else {
                    item {
                        StatementLedgerHeader(
                            col1Date = "التاريخ",
                            col2Statement = "المستلم والرسالة",
                            col3Movement = "القناة",
                            col4Balance = "الهاتف"
                        )
                    }
                    items(messageLogs, key = { it.id }) { log ->
                        val isWa = log.channel == MessageChannel.WHATSAPP
                        StatementLedgerRow(
                            dateText = MoneyMath.formatDate(log.sentAt),
                            docTag = MoneyMath.formatDateTime(log.sentAt).substringAfter(" ", "").ifBlank { null },
                            statementTitle = log.recipientName,
                            statementSubtitle = log.messageBody,
                            movementText = if (isWa) "واتساب" else "SMS",
                            movementColor = if (isWa) semantic.profitGreen else semantic.infoBlue,
                            balanceText = log.recipientPhone.ifBlank { "بدون رقم" },
                            balanceColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            testTag = "msg_log_row_${log.id}"
                        )
                    }
                }
            }
        } else {
            Column(modifier = Modifier.padding(16.dp)) {
                EmptyStateCard(
                    icon = Icons.Default.Campaign,
                    title = "تم إخفاء عناصر المراسلات لهذا النشاط",
                    subtitle = "يمكنك إظهارها في أي وقت من الإعدادات أو من القائمة المخفية ⋮",
                    showIcon = false
                )
            }
        }
    }

    if (showEditOrgDialog) {
        EditOrganizationBrandDialog(
            activity = activity,
            onDismiss = { showEditOrgDialog = false },
            onSave = { bName, sName, phones, address, footer, cur ->
                onUpdateOrgProfile(bName, sName, phones, address, footer, cur)
                showEditOrgDialog = false
            }
        )
    }
}

@Composable
fun BulkSendQueueDialog(
    queue: BulkQueueState,
    activity: ActivityProfileEntity,
    accountProgressMap: Map<Long, MoneyMath.AccountPaymentProgress> = emptyMap(),
    thresholdPercent: Double = 50.0,
    onSendAndNext: (channel: String) -> Unit,
    onSkip: () -> Unit,
    onDismiss: () -> Unit
) {
    val account = queue.currentAccount ?: return
    val accProgress = accountProgressMap[account.id]
    val preview = MessagingHelper.renderMessage(
        templateBody = queue.templateBody,
        mode = queue.templateMode,
        account = account,
        activity = activity,
        channel = MessageChannel.WHATSAPP,
        progress = accProgress,
        thresholdPercent = thresholdPercent,
        includeOrgSignature = queue.includeOrgSignature
    )
    val progress = (queue.currentIndex + 1).toFloat() / queue.totalCount.coerceAtLeast(1).toFloat()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("إرسال متسلسل (${queue.currentIndex + 1} / ${queue.totalCount})")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
                Text(
                    "${account.name} (${account.phone.ifBlank { "بدون رقم" }})",
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    buildString {
                        append("الرصيد: ${MoneyMath.formatMoney(account.balance, activity.currencySymbol)}")
                        if (accProgress != null && accProgress.totalCharged > 0.005) {
                            append(" • نسبة السداد: ${MoneyMath.formatPlainNumber(accProgress.paidPercent).removeSuffix(".00")}%")
                        }
                    },
                    style = MaterialTheme.typography.bodySmall.tabularNumbers(),
                    color = LocalTajerColors.current.debtRed
                )
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(preview, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(10.dp))
                }
            }
        },
        confirmButton = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { onSendAndNext(MessageChannel.WHATSAPP) },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.Message, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("واتساب والتالي")
                    }
                    OutlinedButton(
                        onClick = { onSendAndNext(MessageChannel.SMS) },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.Sms, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("SMS والتالي")
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedButton(onClick = onSkip, modifier = Modifier.heightIn(min = 48.dp)) {
                        Text("تخطي")
                    }
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                        Text("إيقاف")
                    }
                }
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    activity: ActivityProfileEntity,
    allActivities: List<ActivityProfileEntity>,
    settings: AppSettingsEntity?,
    themeMode: ThemeMode,
    appLanguage: AppLanguage = AppLanguage.AR,
    showDecimals: Boolean = false,
    activeCurrencies: List<CurrencyEntity> = emptyList(),
    dbCounts: ActivityDbCounts = ActivityDbCounts(),
    onAppLanguageChange: (AppLanguage) -> Unit = {},
    onShowDecimalsChange: (Boolean) -> Unit = {},
    onUpsertCurrency: (CurrencyEntity) -> Unit = {},
    onDeleteCurrency: (Long) -> Unit = {},
    onChangeBaseCurrency: (String, String, String) -> Unit = { _, _, _ -> },
    onUpdateProfile: (String, String, String, String, String, String) -> Unit,
    onToggleMultiActivity: (Boolean) -> Unit,
    onSwitchActivity: (Long) -> Unit,
    onAddActivityClick: () -> Unit,
    onToggleCloudBackup: (Boolean) -> Unit,
    onExportBackupClick: () -> Unit,
    onRestoreBackupClick: () -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onUpdateAppearanceSettings: (AppFontChoice, Float, Boolean, AppPaletteTheme) -> Unit = { _, _, _, _ -> },
    onUpdateActivityUiConfig: (Long, ActivityUiConfig) -> Unit = { _, _ -> },
    uiConfig: ActivityUiConfig = ActivityUiConfig(),
    onSetPdfColorTheme: (PdfColorTheme) -> Unit = {},
    onToggleBottomBarTile: (HomeTileKey) -> Unit = {},
    onResetBottomBarTiles: () -> Unit = {},
    onThermalWidthChange: (Int) -> Unit = {},
    onConfigureRbac: (Boolean, String, String) -> Unit = { _, _, _ -> },
    onUpdateVatCurrency: (Boolean, Double, Boolean, String, Double) -> Unit = { _, _, _, _, _ -> },
    onUpdateGuards: (Boolean, Boolean, Boolean) -> Unit = { _, _, _ -> },
    onUpdateCostingAndPricing: (String, Boolean, Boolean, Double) -> Unit = { _, _, _, _ -> },
    onUpdateBehaviorSettings: (Int, Int, Int, Int) -> Unit = { _, _, _, _ -> },
    onLockPeriod: (Long) -> Unit = {},
    onUpdateSchoolThreshold: (Double) -> Unit = {},
    onUpdateExpiryAlertDays: (Int) -> Unit = {},
    onResetSettingsOnly: (SettingsResetScope) -> Unit = {},
    onClearDataScope: (DataClearScope) -> Unit = {},
    onVerifyAdminPin: (String) -> Boolean = { true },
    onPresetAppliedToast: (UiConfigPreset) -> Unit = {},
    driveUiState: DriveUiState = DriveUiState(),
    onLinkOrSwitchDriveAccount: () -> Unit = {},
    onDisconnectDriveAccount: () -> Unit = {},
    onToggleDriveDailyAuto: (Boolean) -> Unit = {},
    onToggleDriveDeleteOld: (Boolean) -> Unit = {},
    onUploadToDriveNow: (String?) -> Unit = {},
    onOpenDriveBackupsBrowser: () -> Unit = {},
    onFallbackDrivePicker: (() -> Unit)? = null,
    onDismissDriveAuthError: (() -> Unit)? = null,
    licenseStatus: LicenseStatusInfo = LicenseStatusInfo(),
    isReadOnly: Boolean = false,
    onShowSubscriptionExpired: () -> Unit = {},
    onOpenActivationScreen: () -> Unit = {}
) {
    val context = LocalContext.current
    val semantic = LocalTajerColors.current
    val s = LocalTajerStrings.current
    val deviceId = remember(context) { DeviceIdentifier.getDeviceId(context) }

    val guardMutation: (() -> Unit) -> Unit = { action ->
        if (isReadOnly) onShowSubscriptionExpired() else action()
    }
    val guardedAppLanguageChange: (AppLanguage) -> Unit = { lang -> guardMutation { onAppLanguageChange(lang) } }
    val guardedShowDecimalsChange: (Boolean) -> Unit = { enabled -> guardMutation { onShowDecimalsChange(enabled) } }
    val guardedUpsertCurrency: (CurrencyEntity) -> Unit = { cur -> guardMutation { onUpsertCurrency(cur) } }
    val guardedDeleteCurrency: (Long) -> Unit = { id -> guardMutation { onDeleteCurrency(id) } }
    val guardedChangeBaseCurrency: (String, String, String) -> Unit = { code, sym, name -> guardMutation { onChangeBaseCurrency(code, sym, name) } }
    val guardedUpdateProfile: (String, String, String, String, String, String) -> Unit = { a, b, c, d, e, f -> guardMutation { onUpdateProfile(a, b, c, d, e, f) } }
    val guardedToggleMultiActivity: (Boolean) -> Unit = { enabled -> guardMutation { onToggleMultiActivity(enabled) } }
    val guardedAddActivityClick: () -> Unit = { guardMutation { onAddActivityClick() } }
    val guardedThemeModeChange: (ThemeMode) -> Unit = { mode -> guardMutation { onThemeModeChange(mode) } }
    val guardedUpdateAppearanceSettings: (AppFontChoice, Float, Boolean, AppPaletteTheme) -> Unit = { f, sc, b, p -> guardMutation { onUpdateAppearanceSettings(f, sc, b, p) } }
    val guardedUpdateActivityUiConfig: (Long, ActivityUiConfig) -> Unit = { id, cfg -> guardMutation { onUpdateActivityUiConfig(id, cfg) } }
    val guardedSetPdfColorTheme: (PdfColorTheme) -> Unit = { th -> guardMutation { onSetPdfColorTheme(th) } }
    val guardedToggleBottomBarTile: (HomeTileKey) -> Unit = { k -> guardMutation { onToggleBottomBarTile(k) } }
    val guardedResetBottomBarTiles: () -> Unit = { guardMutation { onResetBottomBarTiles() } }
    val guardedThermalWidthChange: (Int) -> Unit = { mm -> guardMutation { onThermalWidthChange(mm) } }
    val guardedConfigureRbac: (Boolean, String, String) -> Unit = { en, ad, ca -> guardMutation { onConfigureRbac(en, ad, ca) } }
    val guardedUpdateVatCurrency: (Boolean, Double, Boolean, String, Double) -> Unit = { ve, vr, vi, sc, er -> guardMutation { onUpdateVatCurrency(ve, vr, vi, sc, er) } }
    val guardedUpdateGuards: (Boolean, Boolean, Boolean) -> Unit = { g1, g2, g3 -> guardMutation { onUpdateGuards(g1, g2, g3) } }
    val guardedUpdateCostingAndPricing: (String, Boolean, Boolean, Double) -> Unit = { cm, esp, epm, mm -> guardMutation { onUpdateCostingAndPricing(cm, esp, epm, mm) } }
    val guardedUpdateBehaviorSettings: (Int, Int, Int, Int) -> Unit = { g, d, st, r -> guardMutation { onUpdateBehaviorSettings(g, d, st, r) } }
    val guardedLockPeriod: (Long) -> Unit = { ts -> guardMutation { onLockPeriod(ts) } }
    val guardedUpdateSchoolThreshold: (Double) -> Unit = { pct -> guardMutation { onUpdateSchoolThreshold(pct) } }
    val guardedUpdateExpiryAlertDays: (Int) -> Unit = { days -> guardMutation { onUpdateExpiryAlertDays(days) } }
    val guardedResetSettingsOnly: (SettingsResetScope) -> Unit = { sc -> guardMutation { onResetSettingsOnly(sc) } }
    val guardedClearDataScope: (DataClearScope) -> Unit = { sc -> guardMutation { onClearDataScope(sc) } }

    var businessName by remember(activity.id) { mutableStateOf(activity.businessName) }
    var senderName by remember(activity.id) { mutableStateOf(activity.senderName) }
    var phoneNumbers by remember(activity.id) { mutableStateOf(activity.phoneNumbers) }
    var businessAddress by remember(activity.id) { mutableStateOf(activity.businessAddress) }
    var footerNote by remember(activity.id) { mutableStateOf(activity.footerNote) }
    var currency by remember(activity.id, activity.currencySymbol) { mutableStateOf(activity.currencySymbol) }

    val multiEnabled = settings?.multiActivityEnabled ?: false
    val backupEnabled = settings?.cloudBackupEnabled ?: false
    val thermalWidth = settings?.thermalWidthMm ?: 80
    val expiryAlertDays = (settings?.expiryAlertDays ?: 90).coerceIn(7, 365)
    val schoolThresholdPercent = (settings?.schoolPaymentThresholdPercent ?: 50.0).coerceIn(0.0, 100.0)
    var customThresholdStr by remember(settings?.schoolPaymentThresholdPercent) {
        mutableStateOf(schoolThresholdPercent.toInt().toString())
    }
    var rbacEnabled by remember(settings?.rbacEnabled) { mutableStateOf(settings?.rbacEnabled ?: false) }
    var adminPin by remember(settings?.adminPin) { mutableStateOf(settings?.adminPin ?: "1234") }
    var cashierPin by remember(settings?.cashierPin) { mutableStateOf(settings?.cashierPin ?: "0000") }

    var vatEnabled by remember(settings?.vatEnabled) { mutableStateOf(settings?.vatEnabled ?: false) }
    var vatRateStr by remember(settings?.vatRatePercent) { mutableStateOf(MoneyMath.formatQty(settings?.vatRatePercent ?: 15.0).replace(",", "")) }
    var vatInclusive by remember(settings?.vatInclusive) { mutableStateOf(settings?.vatInclusive ?: true) }
    var secondaryCur by remember(settings?.secondaryCurrency) { mutableStateOf(settings?.secondaryCurrency ?: "") }
    var exchangeRateStr by remember(settings?.exchangeRate) { mutableStateOf(MoneyMath.formatPlainNumber(settings?.exchangeRate ?: 1.0).replace(",", "")) }

    val preventBelowCost = settings?.preventBelowCostSale ?: false
    val enforceCreditLimit = settings?.enforceCreditLimit ?: false
    val allowOutOfStockSale = settings?.allowOutOfStockSale ?: false
    val closedBeforeMillis = settings?.closedBeforeMillis ?: 0L

    val currentFontChoice = AppFontChoice.fromCode(settings?.fontFamily)
    val currentFontScale = AppFontScale.fromScale(settings?.fontScale ?: 1.0f)
    val boldTextMode = settings?.boldTextMode ?: false
    val currentPalette = AppPaletteTheme.fromCode(settings?.colorPalette)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Subscription Status Card (Active / Trial / Expired + Expiry Date + WhatsApp Renewal)
        item {
            val statusColor = when (licenseStatus.status) {
                LicenseStatusType.ACTIVE -> semantic.profitGreen
                LicenseStatusType.TRIAL -> semantic.infoBlue
                LicenseStatusType.EXPIRED, LicenseStatusType.REVOKED, LicenseStatusType.TAMPERED -> semantic.debtRed
            }
            val statusContainer = when (licenseStatus.status) {
                LicenseStatusType.ACTIVE -> semantic.profitGreenContainer
                LicenseStatusType.TRIAL -> semantic.infoBlueContainer
                LicenseStatusType.EXPIRED, LicenseStatusType.REVOKED, LicenseStatusType.TAMPERED -> semantic.debtRedContainer
            }
            val statusShortLabel = when (licenseStatus.status) {
                LicenseStatusType.ACTIVE -> "نشط"
                LicenseStatusType.TRIAL -> "تجربة"
                LicenseStatusType.EXPIRED -> "منتهي"
                LicenseStatusType.REVOKED -> "منتهي (ملغى)"
                LicenseStatusType.TAMPERED -> "منتهي (تلاعب بالتاريخ)"
            }
            val statusIcon = when (licenseStatus.status) {
                LicenseStatusType.ACTIVE -> Icons.Default.VerifiedUser
                LicenseStatusType.TRIAL -> Icons.Default.Schedule
                LicenseStatusType.EXPIRED, LicenseStatusType.REVOKED, LicenseStatusType.TAMPERED -> Icons.Default.WarningAmber
            }
            TajerCard(containerColor = statusContainer.copy(alpha = 0.36f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = statusColor.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(
                            imageVector = statusIcon,
                            contentDescription = statusShortLabel,
                            tint = statusColor,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "حالة الاشتراك",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = statusColor,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = statusShortLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                        .testTag("settings_subscription_status_badge")
                                )
                            }
                            if (licenseStatus.expiryFormatted.isNotBlank() && licenseStatus.expiryFormatted != "--") {
                                Text(
                                    text = "ينتهي: ${licenseStatus.expiryFormatted} (${licenseStatus.remainingDays} يوم)",
                                    style = MaterialTheme.typography.bodySmall.tabularNumbers(),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
                if (licenseStatus.isReadOnly) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (licenseStatus.message.isNotBlank()) licenseStatus.message
                        else "التطبيق في وضع القراءة فقط. الطباعة وتصدير PDF والنسخ الاحتياطي متاحة.",
                        style = MaterialTheme.typography.bodySmall,
                        color = semantic.debtRed,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(Modifier.height(10.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { openSubscriptionWhatsApp(context, deviceId) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = semantic.profitGreen,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("settings_renew_whatsapp_btn")
                    ) {
                        Icon(Icons.Default.Message, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("تجديد الاشتراك عبر واتساب")
                    }
                    OutlinedButton(
                        onClick = onOpenActivationScreen,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("settings_open_activation_btn")
                    ) {
                        Icon(Icons.Default.Key, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("إدخال كود التفعيل")
                    }
                }
            }
        }

        // 0a. Global Language Selector Card
        item {
            LanguageSettingsCard(
                currentLanguage = appLanguage,
                onLanguageSelected = guardedAppLanguageChange
            )
        }

        // 0b. Decimal Fractions Toggle Card
        item {
            DecimalsSettingsCard(
                showDecimals = showDecimals,
                currency = activity.currencySymbol,
                onShowDecimalsChange = guardedShowDecimalsChange
            )
        }

        // 0c. Base Currency & Multi-Currency FX Exchange Rates Card
        item {
            MultiCurrencySettingsCard(
                activityId = activity.id,
                baseCurrency = activity.currencySymbol,
                appLanguage = appLanguage,
                currencies = activeCurrencies,
                onUpsertCurrency = guardedUpsertCurrency,
                onDeleteCurrency = guardedDeleteCurrency,
                onChangeBaseCurrency = guardedChangeBaseCurrency
            )
        }

        // 1. Typography, Fonts (including System Font), Modern Palettes & PDF Report Colors Card
        item {
            AppearanceAndFontSettingsCard(
                fontChoice = currentFontChoice,
                fontScale = currentFontScale,
                boldTextMode = boldTextMode,
                paletteTheme = currentPalette,
                themeMode = themeMode,
                pdfTheme = uiConfig.pdfColorTheme(),
                currency = activity.currencySymbol,
                onUpdateAppearanceSettings = guardedUpdateAppearanceSettings,
                onThemeModeChange = guardedThemeModeChange,
                onSelectPdfTheme = guardedSetPdfColorTheme
            )
        }

        // 2. Per-Activity 1-Tap Presets, Show/Hide, Bottom Bar & Custom Hidden Menu Builder Card
        item {
            ActivityVisibilitySettingsCard(
                activeActivity = activity,
                allActivities = allActivities,
                onUpdateActivityUiConfig = guardedUpdateActivityUiConfig,
                onToggleBottomBarTile = guardedToggleBottomBarTile,
                onResetBottomBarTiles = guardedResetBottomBarTiles,
                onPresetAppliedToast = onPresetAppliedToast
            )
        }

        // 3. Business Brand & Contact Numbers
        item {
            TajerCard {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "بيانات المنشأة وأرقام التواصل",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        "تظهر في ترويسة التقارير PDF والفواتير والرسائل",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = businessName,
                    onValueChange = { businessName = it },
                    label = { Text("اسم المنشأة / النشاط التجاري") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = senderName,
                    onValueChange = { senderName = it },
                    label = { Text("اسم المرسل في الرسائل والتقارير (واتساب / SMS)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = phoneNumbers,
                    onValueChange = { phoneNumbers = it },
                    label = { Text("أرقام المنشأة للتواصل (مثال: 0501234567 - 0112223344)") },
                    leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = businessAddress,
                    onValueChange = { businessAddress = it },
                    label = { Text("العنوان / الفرع (اختياري)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = footerNote,
                    onValueChange = { footerNote = it },
                    label = { Text("عبارة ختامية أسفل الفواتير والتقارير والرسائل") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = currency,
                    onValueChange = { currency = it },
                    label = { Text("رمز العملة") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = { guardedUpdateProfile(businessName, senderName, phoneNumbers, businessAddress, footerNote, currency) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Text("حفظ بيانات المنشأة والتواصل", maxLines = 2)
                }
            }
        }

        // 4. Expiry Alert Window & School Installment Threshold Card
        item {
            TajerCard {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("تنبيه الصلاحية وحد متابعة أقساط المدارس", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    Text(
                        "إعدادات التنبيه المبكر للمنتجات ونسبة التحصيل المطلوبة",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text("نطاق تنبيه قرب انتهاء صلاحية المنتجات:", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(4.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(30, 60, 90, 180).forEach { days ->
                        FilterChip(
                            selected = expiryAlertDays == days,
                            onClick = { guardedUpdateExpiryAlertDays(days) },
                            label = { Text("$days يوم") },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                Text("الحد الثابت لنسبة السداد المطلوبة (للمدارس والأقساط):", style = MaterialTheme.typography.titleSmall)
                Text(
                    "يتم تمييز كل طالب/عميل سدد أقل من هذه النسبة وإتاحة إرسال تذكير جماعي له.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(25.0, 50.0, 75.0, 100.0).forEach { pct ->
                        FilterChip(
                            selected = kotlin.math.abs(schoolThresholdPercent - pct) < 0.5,
                            onClick = { guardedUpdateSchoolThreshold(pct) },
                            label = { Text("${pct.toInt()}%") },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = customThresholdStr,
                        onValueChange = { customThresholdStr = it },
                        label = { Text("نسبة مخصصة (%)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.widthIn(min = 160.dp, max = 260.dp)
                    )
                    Button(
                        onClick = {
                            if (isReadOnly) {
                                onShowSubscriptionExpired()
                            } else {
                                customThresholdStr.toDoubleOrNull()?.let { guardedUpdateSchoolThreshold(it) }
                            }
                        },
                        modifier = Modifier.heightIn(min = 52.dp)
                    ) {
                        Text("حفظ الحد")
                    }
                }
            }
        }

        // 5. Unlimited Database & Streaming JSON Backup Card (Always Accessible)
        item {
            TajerCard {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        s.backupUnlimitedTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        "يدعم قاعدة بيانات وأصناف وحركات لا محدودة مع تصدير واستيراد متدفق سريع",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(10.dp))

                // Live Database Records Summary
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            "سجلات النشاط الحالي (${dbCounts.total} سجل محفوظ محلياً):",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            DbCountBadge(label = "الأصناف", count = dbCounts.items, color = semantic.infoBlue)
                            DbCountBadge(label = "الحسابات", count = dbCounts.accounts, color = semantic.profitGreen)
                            DbCountBadge(label = "الفواتير", count = dbCounts.invoices, color = semantic.accentPurple)
                            DbCountBadge(label = "السندات", count = dbCounts.vouchers, color = semantic.warningAmber)
                            DbCountBadge(label = "المصروفات", count = dbCounts.expenses, color = semantic.debtRed)
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                settings?.lastBackupAt?.let { ts ->
                    Text(
                        "آخر نسخة احتياطية محفوظة: ${MoneyMath.formatDateTime(ts)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = semantic.profitGreen
                    )
                    Spacer(Modifier.height(6.dp))
                }

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onExportBackupClick,
                        modifier = Modifier
                            .widthIn(min = 150.dp)
                            .heightIn(min = 48.dp)
                            .testTag("export_json_btn")
                    ) {
                        Icon(Icons.Default.Backup, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(s.exportJson, maxLines = 2)
                    }
                    OutlinedButton(
                        onClick = onRestoreBackupClick,
                        modifier = Modifier
                            .widthIn(min = 150.dp)
                            .heightIn(min = 48.dp)
                            .testTag("restore_json_btn")
                    ) {
                        Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(s.restoreJson, maxLines = 2)
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("تذكير النسخ الاحتياطي الدوري", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "يعرض تنبيهاً في الرئيسية إذا مرّ أكثر من 7 أيام دون نسخة احتياطية",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = backupEnabled,
                        onCheckedChange = onToggleCloudBackup,
                        modifier = Modifier.testTag("toggle_cloud_backup")
                    )
                }
            }
        }

        // 5b. Personal Google Drive Cloud Backup Card
        item {
            GoogleDriveBackupCard(
                settings = settings,
                driveState = driveUiState,
                onLinkOrSwitchAccount = onLinkOrSwitchDriveAccount,
                onDisconnectAccount = onDisconnectDriveAccount,
                onToggleDailyAutoUpload = onToggleDriveDailyAuto,
                onToggleDeleteOldAfterUpload = onToggleDriveDeleteOld,
                onUploadNow = onUploadToDriveNow,
                onOpenBackupsBrowser = onOpenDriveBackupsBrowser,
                onFallbackSystemAccountPicker = onFallbackDrivePicker,
                onDismissAuthError = onDismissDriveAuthError
            )
        }

        // 6. Granular & Full Reset Card (Settings-only vs Section/Factory Wipe)
        item {
            ResetAndDataManagementCard(
                rbacEnabled = rbacEnabled,
                onVerifyAdminPin = onVerifyAdminPin,
                onResetSettingsOnly = guardedResetSettingsOnly,
                onClearDataScope = guardedClearDataScope
            )
        }

        // 7. VAT & Secondary Currency Card
        item {
            TajerCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("ضريبة القيمة المضافة والعملة الموازية", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Text(
                            "حساب الضريبة تلقائياً بالفواتير وعرض مقابل العملة الأخرى",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = vatEnabled,
                        onCheckedChange = { vatEnabled = it }
                    )
                }

                if (vatEnabled) {
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = vatRateStr,
                        onValueChange = { vatRateStr = it },
                        label = { Text("نسبة الضريبة (%)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = vatInclusive,
                            onClick = { vatInclusive = true },
                            label = { Text("الأسعار شاملة للضريبة") },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                        FilterChip(
                            selected = !vatInclusive,
                            onClick = { vatInclusive = false },
                            label = { Text("تُضاف الضريبة فوق السعر") },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = secondaryCur,
                        onValueChange = { secondaryCur = it },
                        label = { Text("عملة موازية ($ مثلاً)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = exchangeRateStr,
                        onValueChange = { exchangeRateStr = it },
                        label = { Text("معامل التحويل") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = {
                        guardedUpdateVatCurrency(
                            vatEnabled,
                            vatRateStr.toDoubleOrNull() ?: 15.0,
                            vatInclusive,
                            secondaryCur,
                            exchangeRateStr.toDoubleOrNull() ?: 1.0
                        )
                    },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Text("حفظ إعدادات الضريبة والعملة", maxLines = 2)
                }
            }
        }

        // 8. Accounting Guards & Period Lock Card
        item {
            TajerCard {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("ضوابط الحماية المحاسبية وإقفال الفترة", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    Text(
                        "حماية هامش الربح وسقوف الائتمان ومراجعة الفترة",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("التحذير عند البيع بأقل من التكلفة", style = MaterialTheme.typography.titleSmall)
                        Text("يطلب تأكيداً أو رمز المدير قبل اعتماد الفاتورة", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = preventBelowCost,
                        onCheckedChange = { guardedUpdateGuards(it, enforceCreditLimit, allowOutOfStockSale) }
                    )
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("مراقبة الحد الائتماني للعملاء", style = MaterialTheme.typography.titleSmall)
                        Text("التنبيه عند تجاوز سقف الدين المحدد للحساب", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = enforceCreditLimit,
                        onCheckedChange = { guardedUpdateGuards(preventBelowCost, it, allowOutOfStockSale) }
                    )
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("السماح ببيع الأصناف عند نفاد الكمية", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "عند الإيقاف يمنع البيع مع تنبيه قبل الفاتورة؛ وعند التفعيل ينبهك ويسألك للتأكيد",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = allowOutOfStockSale,
                        onCheckedChange = { guardedUpdateGuards(preventBelowCost, enforceCreditLimit, it) },
                        modifier = Modifier.testTag("toggle_allow_out_of_stock")
                    )
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                Text(
                    if (closedBeforeMillis > 0L) "الفترة المالية مقفلة حتى: ${MoneyMath.formatDate(closedBeforeMillis)}"
                    else "الفترة المالية مفتوحة حالياً (لا يوجد قفل مراجعة).",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (closedBeforeMillis > 0L) semantic.warningAmber else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { guardedLockPeriod(System.currentTimeMillis()) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("إقفال حتى اليوم")
                    }
                    if (closedBeforeMillis > 0L) {
                        OutlinedButton(
                            onClick = { guardedLockPeriod(0L) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Default.LockOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("فتح الفترة")
                        }
                    }
                }
            }
        }

        // 8b. Inventory Costing (WAC/FIFO/FEFO) & POS Price Lock / Profit Margin Guard
        item {
            var costingMethod by remember(settings?.costingMethod) {
                mutableStateOf(settings?.costingMethod ?: CostingMethod.WAC)
            }
            var enforceSystemPrice by remember(settings?.enforceSystemPrice) {
                mutableStateOf(settings?.enforceSystemPrice ?: false)
            }
            var enableProfitMarginCheck by remember(settings?.enableProfitMarginCheck) {
                mutableStateOf(settings?.enableProfitMarginCheck ?: false)
            }
            var minMarginStr by remember(settings?.minProfitMarginPercent) {
                mutableStateOf(MoneyMath.formatQty(settings?.minProfitMarginPercent ?: 0.0).replace(",", ""))
            }
            TajerCard {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "نظام تقييم المخزون وضوابط التسعير",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        "اختر طريقة احتساب تكلفة البضاعة المباعة (WAC / FIFO / FEFO) وحماية أسعار البيع",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text("طريقة احتساب التكلفة (COGS) وتقييم التشغيلات:", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        CostingMethod.WAC to "المتوسط المرجح (WAC)",
                        CostingMethod.FIFO to "الوارد أولاً صادر أولاً (FIFO)",
                        CostingMethod.FEFO to "الأقرب انتهاءً صادر أولاً (FEFO)"
                    ).forEach { (code, label) ->
                        FilterChip(
                            selected = costingMethod == code,
                            onClick = {
                                if (isReadOnly) {
                                    onShowSubscriptionExpired()
                                } else {
                                    costingMethod = code
                                    guardedUpdateCostingAndPricing(
                                        code,
                                        enforceSystemPrice,
                                        enableProfitMarginCheck,
                                        minMarginStr.toDoubleOrNull() ?: 0.0
                                    )
                                }
                            },
                            label = { Text(label) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("costing_method_${code.lowercase()}")
                        )
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("قفل أسعار البيع في نقطة البيع", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "يمنع الكاشير من تعديل سعر الصنف يدوياً أثناء البيع ويلتزم بسعر النظام",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = enforceSystemPrice,
                        onCheckedChange = { locked ->
                            if (isReadOnly) {
                                onShowSubscriptionExpired()
                            } else {
                                enforceSystemPrice = locked
                                guardedUpdateCostingAndPricing(
                                    costingMethod,
                                    locked,
                                    enableProfitMarginCheck,
                                    minMarginStr.toDoubleOrNull() ?: 0.0
                                )
                            }
                        },
                        modifier = Modifier.testTag("toggle_enforce_system_price")
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("فحص الحد الأدنى لهامش الربح", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "ينبهك عند البيع بهامش ربح أقل من النسبة المحددة أدناه",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = enableProfitMarginCheck,
                        onCheckedChange = { enabled ->
                            if (isReadOnly) {
                                onShowSubscriptionExpired()
                            } else {
                                enableProfitMarginCheck = enabled
                                guardedUpdateCostingAndPricing(
                                    costingMethod,
                                    enforceSystemPrice,
                                    enabled,
                                    minMarginStr.toDoubleOrNull() ?: 0.0
                                )
                            }
                        },
                        modifier = Modifier.testTag("toggle_profit_margin_check")
                    )
                }
                if (enableProfitMarginCheck) {
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = minMarginStr,
                            onValueChange = { minMarginStr = it },
                            label = { Text("الحد الأدنى لهامش الربح (%)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier
                                .widthIn(min = 180.dp, max = 260.dp)
                                .testTag("min_profit_margin_input")
                        )
                        Button(
                            onClick = {
                                guardedUpdateCostingAndPricing(
                                    costingMethod,
                                    enforceSystemPrice,
                                    enableProfitMarginCheck,
                                    minMarginStr.toDoubleOrNull() ?: 0.0
                                )
                            },
                            modifier = Modifier.heightIn(min = 52.dp)
                        ) { Text("حفظ الهامش") }
                    }
                }
            }
        }

        // 8c. Customer 5-Tier Behavioral Classification & Due Reminders Card
        item {
            var goldenDaysStr by remember(settings?.goldenMaxDelayDays) {
                mutableStateOf((settings?.goldenMaxDelayDays ?: 3).toString())
            }
            var delinquentDaysStr by remember(settings?.delinquentMinDelayDays) {
                mutableStateOf((settings?.delinquentMinDelayDays ?: 14).toString())
            }
            var stoppedDaysStr by remember(settings?.stoppedInactiveDays) {
                mutableStateOf((settings?.stoppedInactiveDays ?: 45).toString())
            }
            var reminderDaysBefore by remember(settings?.dueReminderDaysBefore) {
                mutableStateOf((settings?.dueReminderDaysBefore ?: 3).coerceIn(1, 14))
            }
            TajerCard {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "التصنيف الخماسي للعملاء وتنبيهات الاستحقاق",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        "تقييم التزام العملاء تلقائياً (ذهبي 5★، عادي 4★، متوقف 3★، مماطل 2★، محظور آجل 1★)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text("التذكير قبل موعد الاستحقاق بـ:", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(4.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(1, 2, 3, 5, 7).forEach { d ->
                        FilterChip(
                            selected = reminderDaysBefore == d,
                            onClick = {
                                if (isReadOnly) {
                                    onShowSubscriptionExpired()
                                } else {
                                    reminderDaysBefore = d
                                    guardedUpdateBehaviorSettings(
                                        goldenDaysStr.toIntOrNull() ?: 3,
                                        delinquentDaysStr.toIntOrNull() ?: 14,
                                        stoppedDaysStr.toIntOrNull() ?: 45,
                                        d
                                    )
                                }
                            },
                            label = { Text("$d يوم") },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = goldenDaysStr,
                        onValueChange = { goldenDaysStr = it },
                        label = { Text("تأخير الذهبي (يوم)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = delinquentDaysStr,
                        onValueChange = { delinquentDaysStr = it },
                        label = { Text("تأخير المماطل (يوم)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = stoppedDaysStr,
                    onValueChange = { stoppedDaysStr = it },
                    label = { Text("أيام التوقف عن الشراء") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = {
                        guardedUpdateBehaviorSettings(
                            goldenDaysStr.toIntOrNull() ?: 3,
                            delinquentDaysStr.toIntOrNull() ?: 14,
                            stoppedDaysStr.toIntOrNull() ?: 45,
                            reminderDaysBefore
                        )
                    },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) { Text("حفظ حدود التصنيف والتذكير") }
            }
        }

        // 9. Multi-Activity Mode Toggle
        item {
            TajerCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("تفعيل تعدد الأنشطة", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "إدارة أكثر من نشاط منفصل تماماً (مثلاً صيدلية + بقالة + مدرسة)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = multiEnabled,
                        onCheckedChange = guardedToggleMultiActivity,
                        modifier = Modifier.testTag("toggle_multi_activity")
                    )
                }

                if (multiEnabled) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                    Text("الأنشطة المسجلة (${allActivities.size}):", style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(6.dp))
                    allActivities.forEach { act ->
                        val isCurrent = act.id == activity.id
                        Surface(
                            onClick = { onSwitchActivity(act.id) },
                            color = if (isCurrent) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .heightIn(min = 48.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(act.businessName, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        ActivityType.fromCode(act.activityType).titleAr,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                if (isCurrent) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = "النشاط الحالي", tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = guardedAddActivityClick,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("إضافة نشاط جديد")
                    }
                }
            }
        }

        // 10. Thermal Receipt Width Settings
        item {
            TajerCard {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("عرض ورق الطباعة الحرارية", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    Text(
                        "يُستخدم كعرض افتراضي عند طباعة إيصالات نقطة البيع",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = thermalWidth == 58,
                        onClick = { guardedThermalWidthChange(58) },
                        label = { Text("حراري 58mm") },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                    FilterChip(
                        selected = thermalWidth == 80,
                        onClick = { guardedThermalWidthChange(80) },
                        label = { Text("حراري 80mm") },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }
        }

        // 11. Users & Role-Based Access Control (PIN Protected)
        item {
            TajerCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("المستخدمون والصلاحيات (PIN)", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "فصل صلاحيات المدير عن الكاشير وإخفاء التكاليف والأرباح عن الموظفين",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = rbacEnabled,
                        onCheckedChange = { enabled ->
                            if (isReadOnly) {
                                onShowSubscriptionExpired()
                            } else {
                                rbacEnabled = enabled
                                guardedConfigureRbac(enabled, adminPin, cashierPin)
                            }
                        },
                        modifier = Modifier.testTag("toggle_rbac")
                    )
                }

                if (rbacEnabled) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = adminPin,
                            onValueChange = { if (it.length <= 6 && it.all { c -> c.isDigit() }) adminPin = it },
                            label = { Text("رمز المدير (4+ أرقام)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = cashierPin,
                            onValueChange = { if (it.length <= 6 && it.all { c -> c.isDigit() }) cashierPin = it },
                            label = { Text("رمز الكاشير") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = { guardedConfigureRbac(true, adminPin, cashierPin) },
                        enabled = adminPin.length >= 4 && cashierPin.length >= 4,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Text("حفظ رموز المرور والصلاحيات")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LanguageSettingsCard(
    currentLanguage: AppLanguage,
    onLanguageSelected: (AppLanguage) -> Unit
) {
    val semantic = LocalTajerColors.current
    val s = LocalTajerStrings.current
    TajerCard {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(s.languageLabel, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            Text(
                AppLanguage.entries.joinToString(" • ") { it.nativeName },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(10.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            AppLanguage.entries.forEach { lang ->
                val selected = currentLanguage == lang
                FilterChip(
                    selected = selected,
                    onClick = { onLanguageSelected(lang) },
                    leadingIcon = if (selected) {
                        { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    } else null,
                    label = { Text(lang.nativeName, maxLines = 1) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("setting_lang_${lang.code}")
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DecimalsSettingsCard(
    showDecimals: Boolean,
    currency: String,
    onShowDecimalsChange: (Boolean) -> Unit
) {
    val semantic = LocalTajerColors.current
    val s = LocalTajerStrings.current
    TajerCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(s.decimalsSettingTitle, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Text(
                    s.decimalsSettingSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = showDecimals,
                onCheckedChange = onShowDecimalsChange,
                modifier = Modifier.testTag("toggle_show_decimals")
            )
        }
        Spacer(Modifier.height(10.dp))
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxWidth()
        ) {
            FlowRow(
                modifier = Modifier.padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    color = if (showDecimals) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        "${s.withDecimals}: ${MoneyMath.formatMoney(15500.5, currency, showDecimals = true)}",
                        style = MaterialTheme.typography.labelLarge.tabularNumbers(),
                        fontWeight = if (showDecimals) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Surface(
                    color = if (!showDecimals) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        "${s.withoutDecimals}: ${MoneyMath.formatMoney(15500.5, currency, showDecimals = false)}",
                        style = MaterialTheme.typography.labelLarge.tabularNumbers(),
                        fontWeight = if (!showDecimals) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MultiCurrencySettingsCard(
    activityId: Long,
    baseCurrency: String,
    appLanguage: AppLanguage,
    currencies: List<CurrencyEntity>,
    onUpsertCurrency: (CurrencyEntity) -> Unit,
    onDeleteCurrency: (Long) -> Unit,
    onChangeBaseCurrency: (String, String, String) -> Unit
) {
    val semantic = LocalTajerColors.current
    val s = LocalTajerStrings.current
    var showChangeBaseDialog by remember { mutableStateOf(false) }
    var showAddCurrencyDialog by remember { mutableStateOf(false) }
    var editingCurrency by remember { mutableStateOf<CurrencyEntity?>(null) }

    TajerCard {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(s.currenciesRatesTitle, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            Text(
                s.currenciesRatesSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(Modifier.height(10.dp))
        Surface(
            color = semantic.profitGreenContainer.copy(alpha = 0.45f),
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(s.baseCurrencyTitle, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        "${CurrencyCatalog.displayName(baseCurrency, appLanguage)} ($baseCurrency)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = semantic.profitGreen
                    )
                }
                OutlinedButton(
                    onClick = { showChangeBaseDialog = true },
                    modifier = Modifier.heightIn(min = 48.dp).testTag("change_base_currency_btn")
                ) {
                    Icon(Icons.Default.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(s.baseCurrencyTitle.take(16))
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            currencies.forEach { c ->
                val isBaseRow = c.isBase || c.symbol.equals(baseCurrency, ignoreCase = true)
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "${c.nameAr.ifBlank { c.nameEn }} (${c.symbol})" + if (isBaseRow) " ★" else "",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                if (isBaseRow) "1 ${c.symbol} = 1 $baseCurrency"
                                else "1 ${c.symbol} = ${MoneyMath.formatRate(c.rateToBase)} $baseCurrency",
                                style = MaterialTheme.typography.bodySmall.tabularNumbers(),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (!isBaseRow) {
                            Switch(
                                checked = c.isActive,
                                onCheckedChange = { active -> onUpsertCurrency(c.copy(isActive = active)) }
                            )
                            IconButton(
                                onClick = { editingCurrency = c },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit FX Rate", tint = MaterialTheme.colorScheme.primary)
                            }
                            IconButton(
                                onClick = { onDeleteCurrency(c.id) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete Currency", tint = semantic.debtRed)
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Button(
            onClick = { showAddCurrencyDialog = true },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("add_currency_btn")
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text(s.addCurrency)
        }
    }

    if (showChangeBaseDialog) {
        var customSym by remember { mutableStateOf(baseCurrency) }
        var customNameAr by remember { mutableStateOf(CurrencyCatalog.displayName(baseCurrency, AppLanguage.AR)) }
        var customNameEn by remember { mutableStateOf(CurrencyCatalog.displayName(baseCurrency, AppLanguage.EN)) }

        AlertDialog(
            onDismissRequest = { showChangeBaseDialog = false },
            title = { Text(s.baseCurrencyTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        CurrencyCatalog.presets.forEach { preset ->
                            FilterChip(
                                selected = customSym.equals(preset.symbol, ignoreCase = true),
                                onClick = {
                                    customSym = preset.symbol
                                    customNameAr = preset.nameAr
                                    customNameEn = preset.nameEn
                                },
                                label = { Text("${preset.symbol} (${if (appLanguage == AppLanguage.AR || appLanguage == AppLanguage.UR) preset.nameAr else preset.nameEn})") },
                                modifier = Modifier.heightIn(min = 44.dp)
                            )
                        }
                    }
                    OutlinedTextField(
                        value = customSym,
                        onValueChange = { customSym = it },
                        label = { Text("${s.baseCurrencyTitle} (Symbol)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onChangeBaseCurrency(customSym.trim(), customNameAr.trim(), customNameEn.trim())
                        showChangeBaseDialog = false
                    },
                    enabled = customSym.trim().isNotEmpty(),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text(s.save) }
            },
            dismissButton = {
                OutlinedButton(onClick = { showChangeBaseDialog = false }, modifier = Modifier.heightIn(min = 48.dp)) { Text(s.cancel) }
            }
        )
    }

    if (showAddCurrencyDialog) {
        var code by remember { mutableStateOf("USD") }
        var symbol by remember { mutableStateOf("$") }
        var nameAr by remember { mutableStateOf("دولار أمريكي") }
        var nameEn by remember { mutableStateOf("US Dollar") }
        var rateStr by remember { mutableStateOf("530") }

        AlertDialog(
            onDismissRequest = { showAddCurrencyDialog = false },
            title = { Text(s.addCurrency) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        CurrencyCatalog.presets.filter { !it.symbol.equals(baseCurrency, ignoreCase = true) }.forEach { p ->
                            FilterChip(
                                selected = symbol.equals(p.symbol, ignoreCase = true),
                                onClick = {
                                    code = p.code
                                    symbol = p.symbol
                                    nameAr = p.nameAr
                                    nameEn = p.nameEn
                                    val basePreset = CurrencyCatalog.findPresetBySymbol(baseCurrency)
                                    val suggestedRate = if (basePreset != null && basePreset.defaultRateToYemeniRial > 0.0) {
                                        MoneyMath.round4(p.defaultRateToYemeniRial / basePreset.defaultRateToYemeniRial)
                                    } else p.defaultRateToYemeniRial
                                    rateStr = MoneyMath.formatRate(suggestedRate).replace(",", "")
                                },
                                label = { Text("${p.symbol} (${p.code})") },
                                modifier = Modifier.heightIn(min = 44.dp)
                            )
                        }
                    }
                    OutlinedTextField(
                        value = symbol,
                        onValueChange = { symbol = it },
                        label = { Text("الرمز / Symbol (e.g. $, €, ر.س) *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = nameAr,
                        onValueChange = { nameAr = it },
                        label = { Text("الاسم") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = rateStr,
                        onValueChange = { rateStr = it },
                        label = { Text("${s.exchangeRateLabel} ? $baseCurrency) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                val parsedRate = rateStr.toDoubleOrNull() ?: 0.0
                Button(
                    onClick = {
                        onUpsertCurrency(
                            CurrencyEntity(
                                activityId = activityId,
                                code = code.trim().ifBlank { symbol.trim().uppercase() },
                                symbol = symbol.trim(),
                                nameAr = nameAr.trim().ifBlank { symbol.trim() },
                                nameEn = nameEn.trim().ifBlank { symbol.trim() },
                                rateToBase = MoneyMath.round4(parsedRate),
                                isBase = false,
                                isActive = true
                            )
                        )
                        showAddCurrencyDialog = false
                    },
                    enabled = symbol.trim().isNotEmpty() && parsedRate > 0.0,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text(s.save) }
            },
            dismissButton = {
                OutlinedButton(onClick = { showAddCurrencyDialog = false }, modifier = Modifier.heightIn(min = 48.dp)) { Text(s.cancel) }
            }
        )
    }

    editingCurrency?.let { cur ->
        var rateStr by remember(cur.id) { mutableStateOf(MoneyMath.formatRate(cur.rateToBase).replace(",", "")) }
        var nameAr by remember(cur.id) { mutableStateOf(cur.nameAr) }
        AlertDialog(
            onDismissRequest = { editingCurrency = null },
            title = { Text("${cur.nameAr.ifBlank { cur.symbol }} (${cur.symbol})") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = nameAr,
                        onValueChange = { nameAr = it },
                        label = { Text("الاسم") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = rateStr,
                        onValueChange = { rateStr = it },
                        label = { Text("${s.exchangeRateLabel} ? $baseCurrency) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                val parsedRate = rateStr.toDoubleOrNull() ?: 0.0
                Button(
                    onClick = {
                        onUpsertCurrency(
                            cur.copy(
                                nameAr = nameAr.trim().ifBlank { cur.nameAr },
                                rateToBase = MoneyMath.round4(parsedRate),
                                updatedAt = System.currentTimeMillis()
                            )
                        )
                        editingCurrency = null
                    },
                    enabled = parsedRate > 0.0,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text(s.save) }
            },
            dismissButton = {
                OutlinedButton(onClick = { editingCurrency = null }, modifier = Modifier.heightIn(min = 48.dp)) { Text(s.cancel) }
            }
        )
    }
}

@Composable
private fun DbCountBadge(
    label: String,
    count: Int,
    color: Color
) {
    Surface(
        color = color.copy(alpha = 0.12f),
        shape = MaterialTheme.shapes.small
    ) {
        Text(
            text = "$label: $count",
            style = MaterialTheme.typography.labelMedium.tabularNumbers(),
            color = color,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AppearanceAndFontSettingsCard(
    fontChoice: AppFontChoice,
    fontScale: AppFontScale,
    boldTextMode: Boolean,
    paletteTheme: AppPaletteTheme,
    themeMode: ThemeMode,
    pdfTheme: PdfColorTheme,
    currency: String,
    onUpdateAppearanceSettings: (AppFontChoice, Float, Boolean, AppPaletteTheme) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onSelectPdfTheme: (PdfColorTheme) -> Unit
) {
    val semantic = LocalTajerColors.current
    TajerCard {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text("الخط والثيمات العصرية وألوان PDF", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            Text(
                "اختر خط النظام أو الخطوط العربية الهادئة، وثيم التطبيق وألوان تصميم تقارير PDF",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(10.dp))

        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "معاينة: ${fontChoice.titleAr} — تاجر برو ١٢٣٤",
                    fontFamily = fontFamilyForChoice(fontChoice),
                    fontWeight = if (boldTextMode) FontWeight.Bold else FontWeight.SemiBold,
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    text = fontChoice.subtitleAr,
                    fontFamily = fontFamilyForChoice(fontChoice),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    MoneyFlowBadge(amount = 850.0, currency = currency, isIncoming = true, labelPrefix = "فلوس دخلت")
                    MoneyFlowBadge(amount = 240.0, currency = currency, isIncoming = false, labelPrefix = "فلوس خرجت")
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Text("اختر نوع الخط:", style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(4.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            AppFontChoice.entries.forEach { fc ->
                FilterChip(
                    selected = fontChoice == fc,
                    onClick = { onUpdateAppearanceSettings(fc, fontScale.scale, boldTextMode, paletteTheme) },
                    label = { Text(fc.titleAr, fontFamily = fontFamilyForChoice(fc), maxLines = 2) },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        Text("حجم الخط (مريح للجميع):", style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(4.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            AppFontScale.entries.forEach { fs ->
                FilterChip(
                    selected = fontScale == fs,
                    onClick = { onUpdateAppearanceSettings(fontChoice, fs.scale, boldTextMode, paletteTheme) },
                    leadingIcon = { Icon(Icons.Default.FormatSize, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text(fs.titleAr, maxLines = 2) },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }
        }

        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("خط عريض واضح", style = MaterialTheme.typography.titleSmall)
                Text("يزيد وضوح النصوص والأرقام لكبار السن وضعف النظر", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(
                checked = boldTextMode,
                onCheckedChange = { onUpdateAppearanceSettings(fontChoice, fontScale.scale, it, paletteTheme) }
            )
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
        Text("ثيمات وألوان التطبيق العصرية (${AppPaletteTheme.entries.size} ثيم):", style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(4.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            AppPaletteTheme.entries.forEach { pal ->
                FilterChip(
                    selected = paletteTheme == pal,
                    onClick = { onUpdateAppearanceSettings(fontChoice, fontScale.scale, boldTextMode, pal) },
                    leadingIcon = {
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(Color(pal.primaryHex))
                            )
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(Color(pal.secondaryHex))
                            )
                        }
                    },
                    label = { Text(pal.titleAr, maxLines = 2) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("setting_palette_${pal.code.lowercase()}")
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        Text("وضع الإضاءة (النهاري / الليلي):", style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(4.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            ThemeMode.entries.forEach { mode ->
                FilterChip(
                    selected = themeMode == mode,
                    onClick = { onThemeModeChange(mode) },
                    label = { Text(mode.labelAr, maxLines = 2) },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Default.PictureAsPdf,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "تصميم وألوان تقارير PDF (${PdfColorTheme.entries.size} أنماط):",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Text(
            "تُطبّق هذه الألوان فوراً على ترويسة وجداول جميع تقارير وكشوف حساب PDF (ويمكنك تبديلها أثناء المعاينة أيضاً)",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(6.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            PdfColorTheme.entries.forEach { pt ->
                FilterChip(
                    selected = pdfTheme == pt,
                    onClick = { onSelectPdfTheme(pt) },
                    leadingIcon = {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(Color(pt.headerArgb))
                        )
                    },
                    label = { Text(pt.titleAr, maxLines = 2) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("setting_pdf_theme_${pt.code.lowercase()}")
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ActivityVisibilitySettingsCard(
    activeActivity: ActivityProfileEntity,
    allActivities: List<ActivityProfileEntity>,
    onUpdateActivityUiConfig: (Long, ActivityUiConfig) -> Unit,
    onToggleBottomBarTile: (HomeTileKey) -> Unit = {},
    onResetBottomBarTiles: () -> Unit = {},
    onPresetAppliedToast: (UiConfigPreset) -> Unit = {}
) {
    val semantic = LocalTajerColors.current
    var targetActivityId by remember(activeActivity.id, allActivities.size) { mutableStateOf(activeActivity.id) }
    val targetActivity = allActivities.firstOrNull { it.id == targetActivityId } ?: activeActivity
    val targetType = ActivityType.fromCode(targetActivity.activityType)
    val config = remember(targetActivity.id, targetActivity.uiConfigJson) {
        ActivityUiConfig.fromJson(targetActivity.uiConfigJson, targetType)
    }
    val activePreset = remember(config, targetType) { config.detectActivePreset(targetType) }

    var selectedCategory by remember { mutableStateOf(FeatureCategory.TABS) }
    var selectedShortcutSection by remember { mutableStateOf(AppSectionKey.DASHBOARD) }

    TajerCard {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                "إخفاء وإظهار أجزاء التطبيق (حسب النشاط)",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                "أوضاع جاهزة بضغطة واحدة + إظهار وإخفاء أيقونات الشاشة الرئيسية + تحكم بكل شاشة",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(Modifier.height(10.dp))
        Text("اختر النشاط المراد تخصيص واجهته:", style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(4.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            allActivities.forEach { act ->
                val actT = ActivityType.fromCode(act.activityType)
                FilterChip(
                    selected = targetActivity.id == act.id,
                    onClick = { targetActivityId = act.id },
                    label = { Text("${act.businessName} (${actT.titleAr})", maxLines = 2) },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "الأوضاع الجاهزة بضغطة زر:",
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.weight(1f)
            )
            if (activePreset == null) {
                Surface(
                    color = semantic.accentPurpleContainer,
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        "تخصيص يدوي",
                        style = MaterialTheme.typography.labelSmall,
                        color = semantic.accentPurple,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            UiConfigPreset.entries.forEach { preset ->
                val isSelected = activePreset == preset
                Surface(
                    onClick = {
                        onUpdateActivityUiConfig(
                            targetActivity.id,
                            ActivityUiConfig.forPreset(preset, targetType)
                        )
                        onPresetAppliedToast(preset)
                    },
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                    border = if (isSelected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .testTag("preset_${preset.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                preset.titleAr,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                preset.subtitleAr,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (isSelected) {
                            Surface(
                                color = MaterialTheme.colorScheme.primary,
                                shape = MaterialTheme.shapes.small
                            ) {
                                Text(
                                    "مفعّل",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "إظهار وإخفاء أيقونات الشاشة الرئيسية",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "الظاهر حالياً: ${HomeTileKey.orderedEntries.count { config.isHomeTileVisible(it) }} من ${HomeTileKey.orderedEntries.size}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (config.hiddenHomeTiles.isNotEmpty()) {
                OutlinedButton(
                    onClick = {
                        onUpdateActivityUiConfig(
                            targetActivity.id,
                            config.copy(hiddenHomeTiles = emptySet())
                        )
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("show_all_home_tiles_btn")
                ) {
                    Text("إظهار الكل")
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            HomeTileGroup.orderedEntries.forEach { group ->
                val groupTiles = HomeTileKey.orderedEntries.filter { it.group == group }
                if (groupTiles.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "${group.titleAr} — ${group.subtitleAr}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        groupTiles.forEach { tile ->
                            val isVisible = config.isHomeTileVisible(tile)
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${tile.order}. ${tile.defaultTitleAr}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (isVisible) FontWeight.SemiBold else FontWeight.Normal,
                                        color = if (isVisible) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Switch(
                                        checked = isVisible,
                                        onCheckedChange = { checked ->
                                            onUpdateActivityUiConfig(
                                                targetActivity.id,
                                                config.withHomeTileVisible(tile, checked)
                                            )
                                        },
                                        modifier = Modifier.testTag("toggle_home_tile_${tile.code.lowercase()}")
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "أيقونات الشريط السفلي (إضافة / إزالة)",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "المضاف حالياً للشريط السفلي السريع: ${config.resolvedBottomBarTiles().size} أيقونة",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            OutlinedButton(
                onClick = {
                    if (targetActivity.id == activeActivity.id) {
                        onResetBottomBarTiles()
                    } else {
                        onUpdateActivityUiConfig(targetActivity.id, config.withDefaultBottomBar())
                    }
                },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("reset_bottom_bar_tiles_btn")
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("الافتراضي")
            }
        }
        Spacer(Modifier.height(6.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            HomeTileKey.orderedEntries.forEach { tile ->
                val inBottomBar = config.hasBottomBarTile(tile)
                FilterChip(
                    selected = inBottomBar,
                    onClick = {
                        if (targetActivity.id == activeActivity.id) {
                            onToggleBottomBarTile(tile)
                        } else {
                            onUpdateActivityUiConfig(targetActivity.id, config.toggleBottomBarTile(tile))
                        }
                    },
                    leadingIcon = {
                        Checkbox(
                            checked = inBottomBar,
                            onCheckedChange = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    label = { Text(tile.defaultTitleAr, maxLines = 1) },
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .testTag("settings_bottom_bar_${tile.code.lowercase()}")
                )
            }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
        Text("أو خصّص كل عنصر يدوياً حسب القسم:", style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(4.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            FeatureCategory.entries.forEach { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat.titleAr, maxLines = 2) },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        val categoryFeatures = remember(selectedCategory) {
            AppFeatureKey.entries.filter { it.category == selectedCategory }
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            categoryFeatures.forEach { feature ->
                val currentPlacement = config.placementOf(feature, targetType)
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(
                                imageVector = if (currentPlacement == FeaturePlacement.HIDDEN) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = null,
                                tint = when (currentPlacement) {
                                    FeaturePlacement.VISIBLE -> semantic.profitGreen
                                    FeaturePlacement.HIDDEN_MENU -> semantic.infoBlue
                                    FeaturePlacement.HIDDEN -> semantic.debtRed
                                },
                                modifier = Modifier.size(18.dp)
                            )
                            Text(feature.titleAr, style = MaterialTheme.typography.titleSmall)
                        }
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            FeaturePlacement.entries
                                .filter { it != FeaturePlacement.HIDDEN_MENU || feature.supportsHiddenMenuOption }
                                .forEach { placement ->
                                    FilterChip(
                                        selected = currentPlacement == placement,
                                        onClick = {
                                            onUpdateActivityUiConfig(
                                                targetActivity.id,
                                                config.withPlacement(feature, placement)
                                            )
                                        },
                                        label = { Text(placement.titleAr, maxLines = 2) },
                                        modifier = Modifier.heightIn(min = 44.dp)
                                    )
                                }
                        }
                    }
                }
            }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
        Text(
            "إضافة أي أداة أو قسم إلى القائمة المخفية ⋮ لأي شاشة:",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            "اختر القسم المستهدف ثم حدد الاختصارات التي تريد إضافتها في قائمة ⋮ الخاصة به:",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(6.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            AppSectionKey.entries.forEach { sec ->
                val count = config.shortcutsForSection(sec).size
                FilterChip(
                    selected = selectedShortcutSection == sec,
                    onClick = { selectedShortcutSection = sec },
                    label = { Text(if (count > 0) "${sec.titleAr} ($count)" else sec.titleAr, maxLines = 2) },
                    modifier = Modifier.heightIn(min = 44.dp)
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            HiddenMenuShortcut.entries.forEach { sc ->
                val active = config.hasShortcutInSection(selectedShortcutSection, sc)
                FilterChip(
                    selected = active,
                    onClick = {
                        onUpdateActivityUiConfig(
                            targetActivity.id,
                            config.toggleShortcutInSection(selectedShortcutSection, sc)
                        )
                    },
                    leadingIcon = {
                        Checkbox(
                            checked = active,
                            onCheckedChange = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    label = { Text(sc.titleAr, maxLines = 2) },
                    modifier = Modifier.heightIn(min = 44.dp)
                )
            }
        }
    }
}

@Composable
private fun ResetAndDataManagementCard(
    rbacEnabled: Boolean,
    onVerifyAdminPin: (String) -> Boolean,
    onResetSettingsOnly: (SettingsResetScope) -> Unit,
    onClearDataScope: (DataClearScope) -> Unit
) {
    val semantic = LocalTajerColors.current
    val s = LocalTajerStrings.current
    var resetTab by remember { mutableStateOf(0) } // 0 = Settings Only, 1 = Clear Data
    var pendingSettingsReset by remember { mutableStateOf<SettingsResetScope?>(null) }
    var pendingDataClear by remember { mutableStateOf<DataClearScope?>(null) }

    TajerCard {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                s.resetSettingsSectionTitle,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                "اختر إرجاع الإعدادات فقط مع بقاء كل بياناتك، أو مسح بيانات قسم محدد أو الكل",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(Modifier.height(10.dp))
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(
                selected = resetTab == 0,
                onClick = { resetTab = 0 },
                shape = SegmentedButtonDefaults.itemShape(0, 2),
                modifier = Modifier.heightIn(min = 52.dp).testTag("reset_tab_settings_only")
            ) {
                Text("إعادة ضبط الإعدادات\n(بياناتك محفوظة)", maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            SegmentedButton(
                selected = resetTab == 1,
                onClick = { resetTab = 1 },
                shape = SegmentedButtonDefaults.itemShape(1, 2),
                modifier = Modifier.heightIn(min = 52.dp).testTag("reset_tab_clear_data")
            ) {
                Text("مسح بيانات قسم\nأو مسح الكل", maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }

        Spacer(Modifier.height(10.dp))
        if (resetTab == 0) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SettingsResetScope.entries.forEach { scope ->
                    val isAll = scope == SettingsResetScope.ALL_SETTINGS
                    Surface(
                        onClick = { pendingSettingsReset = scope },
                        color = if (isAll) semantic.infoBlueContainer.copy(alpha = 0.55f)
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.38f),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                            .testTag("reset_settings_${scope.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                Icons.Default.RestartAlt,
                                contentDescription = null,
                                tint = if (isAll) semantic.infoBlue else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(scope.titleAr, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(scope.subtitleAr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                DataClearScope.entries.forEach { scope ->
                    val isFactory = scope == DataClearScope.FACTORY_WIPE
                    Surface(
                        onClick = { pendingDataClear = scope },
                        color = if (isFactory) semantic.debtRedContainer.copy(alpha = 0.7f)
                        else semantic.warningAmberContainer.copy(alpha = 0.45f),
                        border = if (isFactory) BorderStroke(1.dp, semantic.debtRed.copy(alpha = 0.5f)) else null,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                            .testTag("clear_data_${scope.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (isFactory) Icons.Default.DeleteForever else Icons.Default.Warning,
                                contentDescription = null,
                                tint = if (isFactory) semantic.debtRed else semantic.warningAmber,
                                modifier = Modifier.size(22.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    scope.titleAr,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isFactory) semantic.debtRed else MaterialTheme.colorScheme.onSurface
                                )
                                Text(scope.subtitleAr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }

    pendingSettingsReset?.let { scope ->
        AlertDialog(
            onDismissRequest = { pendingSettingsReset = null },
            title = { Text("تأكيد إعادة ضبط الإعدادات") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(scope.titleAr, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    Text(scope.subtitleAr, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        "ملاحظة مطمئنة: تبقى جميع الفواتير والعملاء والأصناف والأرصدة محفوظة كما هي تماماً.",
                        style = MaterialTheme.typography.bodySmall,
                        color = semantic.profitGreen,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onResetSettingsOnly(scope)
                        pendingSettingsReset = null
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("إرجاع الضبط الافتراضي") }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { pendingSettingsReset = null },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("إلغاء") }
            }
        )
    }

    pendingDataClear?.let { scope ->
        var acknowledged by remember(scope) { mutableStateOf(false) }
        var pinInput by remember(scope) { mutableStateOf("") }
        var pinError by remember(scope) { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { pendingDataClear = null },
            title = {
                Text(
                    "تحذير: تأكيد مسح البيانات",
                    color = semantic.debtRed
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(scope.titleAr, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(scope.subtitleAr, style = MaterialTheme.typography.bodySmall)
                    Text(
                        "يُنصح بشدة بتصدير نسخة احتياطية JSON قبل المتابعة لأن الحذف نهائي.",
                        style = MaterialTheme.typography.labelMedium,
                        color = semantic.warningAmber
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = acknowledged, onCheckedChange = { acknowledged = it })
                        Text(
                            "أفهم أن الحذف نهائي لا يمكن التراجع عنه",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    if (rbacEnabled) {
                        OutlinedTextField(
                            value = pinInput,
                            onValueChange = {
                                if (it.length <= 6 && it.all { c -> c.isDigit() }) {
                                    pinInput = it
                                    pinError = false
                                }
                            },
                            label = { Text("أدخل رمز المدير PIN للتأكيد") },
                            isError = pinError,
                            supportingText = if (pinError) {
                                { Text("رمز المدير غير صحيح", color = semantic.debtRed) }
                            } else null,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (rbacEnabled && !onVerifyAdminPin(pinInput)) {
                            pinError = true
                            return@Button
                        }
                        onClearDataScope(scope)
                        pendingDataClear = null
                    },
                    enabled = acknowledged && (!rbacEnabled || pinInput.isNotEmpty()),
                    colors = ButtonDefaults.buttonColors(containerColor = semantic.debtRed),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("تنفيذ المسح الآن") }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { pendingDataClear = null },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("إلغاء") }
            }
        )
    }
}
