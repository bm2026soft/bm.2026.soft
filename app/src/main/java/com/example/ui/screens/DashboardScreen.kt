package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.LockClock
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.MoneyOff
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.AccountEntity
import com.example.data.local.ActivityProfileEntity
import com.example.data.local.AppSettingsEntity
import com.example.data.local.ItemEntity
import com.example.data.local.ShiftClosingEntity
import com.example.data.repository.DashboardMetrics
import com.example.domain.ActivityType
import com.example.domain.ActivityUiConfig
import com.example.domain.AppFeatureKey
import com.example.domain.HomeTileGroup
import com.example.domain.HomeTileKey
import com.example.domain.LocalTajerStrings
import com.example.domain.MoneyMath
import com.example.domain.branding
import com.example.domain.labels
import com.example.ui.MainDestination
import com.example.ui.components.RealisticIconBadge
import com.example.ui.components.ShiftClosingDialog
import com.example.ui.components.TajerCard
import com.example.ui.components.WeeklySalesExpensesBarChart
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.LocalTajerColors
import com.example.ui.theme.tabularNumbers
import com.example.ui.theme.visualSet

private data class HomeTileModel(
    val key: HomeTileKey,
    val title: String,
    val bottomTotal: String,
    val icon: ImageVector,
    val accentColor: Color,
    val containerColor: Color
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    activity: ActivityProfileEntity,
    settings: AppSettingsEntity?,
    uiConfig: ActivityUiConfig = ActivityUiConfig(),
    metrics: DashboardMetrics,
    lowStockItems: List<ItemEntity>,
    expiringItems: List<ItemEntity>,
    expiringSubscriptions: List<AccountEntity>,
    shiftClosings: List<ShiftClosingEntity>,
    belowThresholdCustomers: List<AccountEntity> = emptyList(),
    isAdmin: Boolean = true,
    externalShiftDialogRequest: Boolean = false,
    onDismissExternalShiftDialog: () -> Unit = {},
    onCloseShift: (actualCash: Double, notes: String) -> Unit = { _, _ -> },
    onExportBackupClick: () -> Unit = {},
    onUpdateThresholdPercent: (Double) -> Unit = {},
    onRemindBelowThreshold: () -> Unit = {},
    onOpenBelowThresholdInAccounts: () -> Unit = {},
    onOpenExpiringInInventory: () -> Unit = {},
    onExportExpiringPdf: () -> Unit = {},
    onOpenHomeTile: (HomeTileKey) -> Unit = {},
    onPreviewTileReport: (HomeTileKey) -> Unit = {},
    isReadOnly: Boolean = false,
    onShowSubscriptionExpired: () -> Unit = {},
    onNavigate: (MainDestination) -> Unit
) {
    val actType = ActivityType.fromCode(activity.activityType)
    val labels = actType.labels()
    val branding = remember(actType) { actType.branding() }
    val visuals = actType.visualSet()
    val semantic = LocalTajerColors.current
    val s = LocalTajerStrings.current
    val currency = activity.currencySymbol
    val expiryAlertDays = (settings?.expiryAlertDays ?: 90).coerceIn(7, 365)
    val thresholdPercent = (settings?.schoolPaymentThresholdPercent ?: 50.0).coerceIn(0.0, 100.0)

    var showShiftDialog by remember { mutableStateOf(false) }

    val backupNeeded = remember(settings?.cloudBackupEnabled, settings?.lastBackupAt) {
        val last = settings?.lastBackupAt
        val sevenDaysMs = 7L * 24L * 60L * 60L * 1000L
        (settings?.cloudBackupEnabled == true) && (last == null || (System.currentTimeMillis() - last) > sevenDaysMs)
    }

    val homeTiles = remember(metrics, uiConfig, isAdmin, actType, currency, labels, visuals, semantic) {
        HomeTileKey.orderedEntries.mapNotNull { key ->
            if (!uiConfig.isHomeTileVisible(key)) return@mapNotNull null
            val allowedByRole = when (key) {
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
            if (!allowedByRole) return@mapNotNull null

            val totalAccountsCount = metrics.customersCount + metrics.suppliersCount
            when (key) {
                HomeTileKey.NEW_SALE -> HomeTileModel(
                    key = key,
                    title = if (actType == ActivityType.SCHOOL) "قيد رسوم / بيع" else "فاتورة بيع",
                    bottomTotal = MoneyMath.formatMoney(metrics.todaySales, currency),
                    icon = visuals.posIcon,
                    accentColor = semantic.profitGreen,
                    containerColor = semantic.profitGreenContainer
                )
                HomeTileKey.NEW_PURCHASE -> HomeTileModel(
                    key = key,
                    title = "فاتورة شراء",
                    bottomTotal = MoneyMath.formatMoney(metrics.todayPurchases, currency),
                    icon = Icons.Default.AddShoppingCart,
                    accentColor = semantic.warningAmber,
                    containerColor = semantic.warningAmberContainer
                )
                HomeTileKey.DEBT_SETTLEMENT -> HomeTileModel(
                    key = key,
                    title = "تسديد / سند",
                    bottomTotal = MoneyMath.formatMoney(metrics.vouchersTotal, currency),
                    icon = Icons.Default.Payments,
                    accentColor = semantic.infoBlue,
                    containerColor = semantic.infoBlueContainer
                )
                HomeTileKey.CASH_EXPENSE -> HomeTileModel(
                    key = key,
                    title = "مصروف نقدي",
                    bottomTotal = MoneyMath.formatMoney(metrics.todayExpenses, currency),
                    icon = Icons.Default.AccountBalanceWallet,
                    accentColor = semantic.debtRed,
                    containerColor = semantic.debtRedContainer
                )
                HomeTileKey.RECEIVABLES_DUE -> HomeTileModel(
                    key = key,
                    title = "دين لك (${labels.customersTabTitle})",
                    bottomTotal = MoneyMath.formatMoney(metrics.totalReceivables, currency),
                    icon = Icons.Default.ArrowDownward,
                    accentColor = semantic.profitGreen,
                    containerColor = semantic.profitGreenContainer
                )
                HomeTileKey.PAYABLES_DUE -> HomeTileModel(
                    key = key,
                    title = "دين عليك (${labels.suppliersTabTitle})",
                    bottomTotal = MoneyMath.formatMoney(metrics.totalPayables, currency),
                    icon = Icons.Default.ArrowUpward,
                    accentColor = semantic.debtRed,
                    containerColor = semantic.debtRedContainer
                )
                HomeTileKey.SUPPLIERS_STORES -> HomeTileModel(
                    key = key,
                    title = "المحلات والموردون",
                    bottomTotal = "${metrics.suppliersCount} • ${MoneyMath.formatMoney(metrics.totalPayables, currency)}",
                    icon = Icons.Default.Store,
                    accentColor = semantic.accentPurple,
                    containerColor = semantic.accentPurpleContainer
                )
                HomeTileKey.OPERATIONS_LOG -> HomeTileModel(
                    key = key,
                    title = "سجل العمليات",
                    bottomTotal = "${metrics.allInvoicesCount} عملية",
                    icon = Icons.AutoMirrored.Filled.ReceiptLong,
                    accentColor = semantic.infoBlue,
                    containerColor = semantic.infoBlueContainer
                )
                HomeTileKey.CREDIT_PURCHASES_LOG -> HomeTileModel(
                    key = key,
                    title = "سجل المشتريات الآجلة",
                    bottomTotal = MoneyMath.formatMoney(metrics.creditPurchasesTotal, currency),
                    icon = Icons.Default.ShoppingBag,
                    accentColor = semantic.warningAmber,
                    containerColor = semantic.warningAmberContainer
                )
                HomeTileKey.PAYMENTS_LOG -> HomeTileModel(
                    key = key,
                    title = "سجل التسديدات",
                    bottomTotal = "${metrics.vouchersCount} • ${MoneyMath.formatMoney(metrics.vouchersTotal, currency)}",
                    icon = Icons.Default.Receipt,
                    accentColor = semantic.tealMedical,
                    containerColor = semantic.tealMedicalContainer
                )
                HomeTileKey.CASH_EXPENSES_LOG -> HomeTileModel(
                    key = key,
                    title = "سجل المصاريف النقدية",
                    bottomTotal = MoneyMath.formatMoney(metrics.allExpensesTotal, currency),
                    icon = Icons.Default.MoneyOff,
                    accentColor = semantic.debtRed,
                    containerColor = semantic.debtRedContainer
                )
                HomeTileKey.INVENTORY -> HomeTileModel(
                    key = key,
                    title = labels.itemsTitle,
                    bottomTotal = "${metrics.itemsCount} • ${MoneyMath.formatMoney(metrics.inventoryCostValue, currency)}",
                    icon = visuals.itemIcon,
                    accentColor = semantic.tealMedical,
                    containerColor = semantic.tealMedicalContainer
                )
                HomeTileKey.REPORTS -> HomeTileModel(
                    key = key,
                    title = "التقارير والميزان",
                    bottomTotal = MoneyMath.formatMoney(metrics.monthNetProfit, currency),
                    icon = visuals.reportIcon,
                    accentColor = semantic.accentPurple,
                    containerColor = semantic.accentPurpleContainer
                )
                HomeTileKey.MESSAGING -> HomeTileModel(
                    key = key,
                    title = "المراسلات",
                    bottomTotal = "${metrics.debtorCount} متابعة",
                    icon = visuals.broadcastIcon,
                    accentColor = semantic.profitGreen,
                    containerColor = semantic.profitGreenContainer
                )
                HomeTileKey.BACKUP -> HomeTileModel(
                    key = key,
                    title = "النسخ الاحتياطي",
                    bottomTotal = "${metrics.allInvoicesCount + metrics.itemsCount + totalAccountsCount} سجل",
                    icon = Icons.Default.Backup,
                    accentColor = semantic.infoBlue,
                    containerColor = semantic.infoBlueContainer
                )
                HomeTileKey.SETTINGS -> HomeTileModel(
                    key = key,
                    title = "الإعدادات",
                    bottomTotal = "${actType.titleAr} • $currency",
                    icon = Icons.Default.Settings,
                    accentColor = visuals.accentColor,
                    containerColor = visuals.softContainer
                )
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Sleek Treasury & Profit Summary Card
        if (uiConfig.isVisibleOnScreen(AppFeatureKey.DASH_HERO_BALANCE, actType)) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Brush.linearGradient(listOf(visuals.gradientStart, visuals.gradientEnd)))
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RealisticIconBadge(
                                icon = visuals.heroIcon,
                                iconTint = Color.White,
                                containerColor = Color.White.copy(alpha = 0.2f),
                                size = 44.dp,
                                iconSize = 24.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = activity.businessName,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${actType.titleAr} • ${branding.welcomeTagline}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.88f)
                                )
                            }
                            Surface(color = GoldAccent, shape = RoundedCornerShape(10.dp)) {
                                Text(
                                    text = branding.badgeTag,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "${s.cashAndBankBox} (${s.cashLabel})",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                                Text(
                                    MoneyMath.formatMoney(metrics.cashDrawerBalance, currency),
                                    style = MaterialTheme.typography.headlineSmall.tabularNumbers(),
                                    color = if (metrics.cashDrawerBalance >= 0) Color(0xFFA7F3D0) else Color(0xFFFCA5A5),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.End
                            ) {
                                Text(
                                    s.cardBankLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                                Text(
                                    MoneyMath.formatMoney(metrics.cardBankBalance, currency),
                                    style = MaterialTheme.typography.titleMedium.tabularNumbers(),
                                    color = Color(0xFFA7F3D0),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        if (metrics.currencyVaults.size > 1) {
                            Surface(
                                color = Color.White.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        "${s.totalTreasuryInBase}: ${MoneyMath.formatMoney(metrics.totalTreasuryInBase, currency)}",
                                        style = MaterialTheme.typography.labelMedium.tabularNumbers(),
                                        color = Color(0xFFA7F3D0),
                                        fontWeight = FontWeight.Bold
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        metrics.currencyVaults.forEach { v ->
                                            Surface(
                                                color = Color.Black.copy(alpha = 0.2f),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text(
                                                    text = "${v.symbol}: ${MoneyMath.formatPlainNumber(v.totalForeign)}",
                                                    style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                                                    color = if (v.totalForeign >= 0) Color(0xFFA7F3D0) else Color(0xFFFCA5A5),
                                                    fontWeight = FontWeight.SemiBold,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isAdmin) {
                                Column {
                                    Text(
                                        s.netProfitTitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                    Text(
                                        MoneyMath.formatMoney(metrics.monthNetProfit, currency),
                                        style = MaterialTheme.typography.titleMedium.tabularNumbers(),
                                        color = if (metrics.monthNetProfit >= 0) Color(0xFF6EE7B7) else Color(0xFFFCA5A5),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            } else {
                                Surface(
                                    color = Color.White.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = "وضع الكاشير",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                            if (uiConfig.isVisibleOnScreen(AppFeatureKey.DASH_SHIFT_CLOSING, actType)) {
                                Surface(
                                    onClick = {
                                        if (isReadOnly) onShowSubscriptionExpired() else showShiftDialog = true
                                    },
                                    color = Color.White.copy(alpha = 0.18f),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.LockClock, contentDescription = "إقفال الوردية", tint = Color.White, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("إقفال الوردية", style = MaterialTheme.typography.labelMedium, color = Color.White)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Backup reminder banner if stale
        if (backupNeeded && isAdmin) {
            item {
                TajerCard(
                    onClick = onExportBackupClick,
                    containerColor = semantic.warningAmberContainer.copy(alpha = 0.55f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        RealisticIconBadge(
                            icon = Icons.Default.Backup,
                            iconTint = semantic.warningAmber,
                            containerColor = Color.White.copy(alpha = 0.7f)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text("تذكير النسخ الاحتياطي", style = MaterialTheme.typography.titleSmall)
                            Text("اضغط لحفظ نسخة احتياطية آمنة من بياناتك الآن.", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        // 2. Main Ordered & Grouped Home 3D Icon Hub (single clear entry + PDF report per tile)
        if (homeTiles.isNotEmpty()) {
            val groupedTiles = HomeTileGroup.orderedEntries.mapNotNull { group ->
                val list = homeTiles.filter { it.key.group == group }
                if (list.isEmpty()) null else group to list
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "الأقسام والعمليات الرئيسية",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "اضغط PDF على أي أيقونة لمعاينة وطباعة تقريرها",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            groupedTiles.forEach { (group, groupItems) ->
                item(key = "group_${group.code}") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_group_${group.code.lowercase()}"),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, semantic.cardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = group.titleAr,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = group.subtitleAr,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = "${groupItems.size}",
                                        style = MaterialTheme.typography.labelMedium.tabularNumbers(),
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }

                        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                            val columns = when {
                                maxWidth >= 900.dp -> 4
                                maxWidth >= 600.dp -> 3
                                else -> 2
                            }
                            val rows = groupItems.chunked(columns)
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                rows.forEach { rowTiles ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        rowTiles.forEach { tile ->
                                            HomeIconHubTile(
                                                tile = tile,
                                                modifier = Modifier.weight(1f),
                                                onClick = { onOpenHomeTile(tile.key) },
                                                onPreviewPdf = { onPreviewTileReport(tile.key) }
                                            )
                                        }
                                        repeat(columns - rowTiles.size) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Activity-Critical Alerts & Weekly Chart
        if (uiConfig.isVisibleOnScreen(AppFeatureKey.DASH_SCHOOL_THRESHOLD, actType)) {
            item {
                val unpaidBelowTotal = remember(belowThresholdCustomers) {
                    MoneyMath.round2(belowThresholdCustomers.sumOf { it.balance })
                }
                TajerCard(
                    containerColor = if (belowThresholdCustomers.isNotEmpty()) semantic.debtRedContainer.copy(alpha = 0.28f)
                    else semantic.profitGreenContainer.copy(alpha = 0.3f)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        RealisticIconBadge(
                            icon = Icons.Default.School,
                            iconTint = if (belowThresholdCustomers.isNotEmpty()) semantic.debtRed else semantic.profitGreen,
                            containerColor = Color.White.copy(alpha = 0.8f)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("متابعة الأقساط (الحد الثابت ${thresholdPercent.toInt()}%)", style = MaterialTheme.typography.titleSmall)
                            Text(
                                if (belowThresholdCustomers.isEmpty()) "جميع الطلاب أتمّوا الحد المطلوب للسداد."
                                else "${belowThresholdCustomers.size} طالب/ة تحت الحد • المتبقي: ${MoneyMath.formatMoney(unpaidBelowTotal, currency)}",
                                style = MaterialTheme.typography.bodySmall.tabularNumbers(),
                                color = if (belowThresholdCustomers.isNotEmpty()) semantic.debtRed else semantic.profitGreen
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(25.0, 50.0, 75.0, 100.0).forEach { pct ->
                            FilterChip(
                                selected = kotlin.math.abs(thresholdPercent - pct) < 0.5,
                                onClick = {
                                    if (isReadOnly) onShowSubscriptionExpired() else onUpdateThresholdPercent(pct)
                                },
                                leadingIcon = { Icon(Icons.Default.Percent, contentDescription = null, modifier = Modifier.size(14.dp)) },
                                label = { Text("${pct.toInt()}%") },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                    if (belowThresholdCustomers.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        belowThresholdCustomers.take(3).forEach { stu ->
                            Text("• ${stu.name} — المتبقي: ${MoneyMath.formatMoney(stu.balance, currency)}", style = MaterialTheme.typography.bodySmall.tabularNumbers())
                        }
                        Spacer(Modifier.height(10.dp))
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(onClick = onOpenBelowThresholdInAccounts, modifier = Modifier.heightIn(min = 48.dp)) {
                                Text("عرض غير المسددين")
                            }
                            Button(
                                onClick = onRemindBelowThreshold,
                                colors = ButtonDefaults.buttonColors(containerColor = semantic.debtRed),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Default.Campaign, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("تذكير جماعي")
                            }
                        }
                    }
                }
            }
        }

        if (isAdmin && uiConfig.isVisibleOnScreen(AppFeatureKey.DASH_WEEKLY_CHART, actType)) {
            item {
                WeeklySalesExpensesBarChart(points = metrics.weeklyChartPoints, currency = currency)
            }
        }

        val showSubAlert = expiringSubscriptions.isNotEmpty() && uiConfig.isVisibleOnScreen(AppFeatureKey.DASH_OVERDUE_ALERTS, actType)
        val showExpiryAlert = uiConfig.isVisibleOnScreen(AppFeatureKey.DASH_EXPIRY_RADAR, actType)
        val showLowStockAlert = lowStockItems.isNotEmpty() && uiConfig.isVisibleOnScreen(AppFeatureKey.DASH_LOW_STOCK, actType)

        if (showSubAlert) {
            item {
                TajerCard(
                    onClick = { onNavigate(MainDestination.ACCOUNTS) },
                    containerColor = semantic.warningAmberContainer.copy(alpha = 0.45f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RealisticIconBadge(
                            icon = Icons.Default.EventBusy,
                            iconTint = semantic.warningAmber,
                            containerColor = Color.White.copy(alpha = 0.8f)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text("اشتراكات تنتهي قريباً (${expiringSubscriptions.size})", style = MaterialTheme.typography.titleSmall, color = semantic.warningAmber)
                    }
                    Spacer(Modifier.height(8.dp))
                    expiringSubscriptions.take(4).forEach { acc ->
                        Text("• ${acc.name} — ينتهي: ${acc.subscriptionEndDate?.let { MoneyMath.formatDate(it) } ?: "-"}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        if (showExpiryAlert) {
            item {
                val todayMs = MoneyMath.startOfTodayMillis()
                val expiredCount = expiringItems.count { (it.expiryDate ?: Long.MAX_VALUE) < todayMs }
                val urgent30Count = expiringItems.count {
                    val e = it.expiryDate ?: Long.MAX_VALUE
                    e in todayMs..MoneyMath.daysFromNowMillis(30)
                }
                TajerCard(
                    containerColor = if (expiringItems.isNotEmpty()) semantic.debtRedContainer.copy(alpha = 0.42f)
                    else MaterialTheme.colorScheme.surface
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        RealisticIconBadge(
                            icon = Icons.Default.MedicalServices,
                            iconTint = if (expiringItems.isNotEmpty()) semantic.debtRed else semantic.profitGreen,
                            containerColor = if (expiringItems.isNotEmpty()) Color.White.copy(alpha = 0.85f) else semantic.profitGreenContainer
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("رادار الصلاحية (خلال $expiryAlertDays يوم): ${expiringItems.size} منتج", style = MaterialTheme.typography.titleSmall)
                            if (expiringItems.isNotEmpty()) {
                                Text("منتهي: $expiredCount • خلال 30 يوم: $urgent30Count", style = MaterialTheme.typography.labelSmall.tabularNumbers(), color = semantic.debtRed)
                            }
                        }
                    }
                    if (expiringItems.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        expiringItems.take(4).forEach { item ->
                            val exp = item.expiryDate
                            val daysLeft = if (exp != null) ((exp - todayMs) / 86_400_000L).toInt() else 999
                            val statusTag = when {
                                daysLeft < 0 -> "منتهي"
                                daysLeft == 0 -> "ينتهي اليوم"
                                else -> "باقي $daysLeft يوم"
                            }
                            Text(
                                "• ${item.name} (${item.batchNumber.ifBlank { "بدون تشغيلة" }}) — ${exp?.let { MoneyMath.formatDate(it) } ?: "-"} ($statusTag)",
                                style = MaterialTheme.typography.bodySmall.tabularNumbers(),
                                color = if (daysLeft <= 30) semantic.debtRed else semantic.warningAmber
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = onOpenExpiringInInventory, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                                Text("عرض بالمخزون")
                            }
                            Button(onClick = onExportExpiringPdf, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                                Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("تقرير PDF")
                            }
                        }
                    } else {
                        Spacer(Modifier.height(6.dp))
                        Text("جميع الأصناف ضمن الصلاحية الآمنة (خلال $expiryAlertDays يوم).", style = MaterialTheme.typography.bodySmall, color = semantic.profitGreen)
                    }
                }
            }
        }

        if (showLowStockAlert) {
            item {
                TajerCard(
                    onClick = { onNavigate(MainDestination.INVENTORY) },
                    containerColor = semantic.warningAmberContainer.copy(alpha = 0.45f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RealisticIconBadge(
                            icon = Icons.Default.Warning,
                            iconTint = semantic.warningAmber,
                            containerColor = Color.White.copy(alpha = 0.8f)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text("تنبيه انخفاض المخزون (${lowStockItems.size} صنف)", style = MaterialTheme.typography.titleSmall, color = semantic.warningAmber)
                    }
                    Spacer(Modifier.height(8.dp))
                    lowStockItems.take(5).forEach { item ->
                        Text("• ${item.name}: المتبقي ${MoneyMath.formatQty(item.stockQuantity)} ${item.unit}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }

    if ((showShiftDialog || externalShiftDialogRequest) && !isReadOnly) {
        ShiftClosingDialog(
            activity = activity,
            metrics = metrics,
            shiftClosings = shiftClosings,
            onCloseShift = onCloseShift,
            onDismiss = {
                showShiftDialog = false
                onDismissExternalShiftDialog()
            }
        )
    }
}

@Composable
private fun HomeIconHubTile(
    tile: HomeTileModel,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onPreviewPdf: () -> Unit
) {
    val semantic = LocalTajerColors.current
    Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 134.dp)
            .shadow(4.dp, RoundedCornerShape(20.dp), clip = false)
            .minimumInteractiveComponentSize()
            .testTag("home_tile_${tile.key.code.lowercase()}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.2.dp, tile.accentColor.copy(alpha = 0.28f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            MaterialTheme.colorScheme.surface,
                            tile.containerColor.copy(alpha = 0.22f)
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    RealisticIconBadge(
                        icon = tile.icon,
                        iconTint = tile.accentColor,
                        containerColor = tile.containerColor,
                        size = 48.dp,
                        iconSize = 25.dp,
                        contentDescription = tile.title
                    )
                    Surface(
                        onClick = onPreviewPdf,
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, tile.accentColor.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .heightIn(min = 34.dp)
                            .testTag("home_tile_pdf_${tile.key.code.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PictureAsPdf,
                                contentDescription = "تقرير PDF ${tile.title}",
                                tint = tile.accentColor,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "PDF",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = tile.accentColor,
                                maxLines = 1
                            )
                        }
                    }
                }

                Text(
                    text = tile.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Surface(
                    color = tile.containerColor.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(0.9.dp, semantic.cardBorder.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = tile.bottomTotal,
                        style = MaterialTheme.typography.labelMedium.tabularNumbers(),
                        fontWeight = FontWeight.Bold,
                        color = tile.accentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}
