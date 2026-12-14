package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AssignmentReturn
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PauseCircle
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import com.example.data.local.AccountEntity
import com.example.data.local.AccountTier
import com.example.data.local.ActivityProfileEntity
import com.example.data.local.AppSettingsEntity
import com.example.data.local.CurrencyEntity
import com.example.data.local.DocumentStatus
import com.example.data.local.HeldCartEntity
import com.example.data.local.InvoiceEntity
import com.example.data.local.InvoiceLineEntity
import com.example.data.local.InvoiceType
import com.example.data.local.ItemEntity
import com.example.data.local.PartyType
import com.example.data.local.PaymentMethod
import com.example.domain.ActivityType
import com.example.domain.ActivityUiConfig
import com.example.domain.AppFeatureKey
import com.example.domain.LocalTajerStrings
import com.example.domain.MoneyMath
import com.example.domain.labels
import com.example.ui.CartLine
import com.example.ui.PosDraftState
import com.example.ui.PosGuardAlert
import com.example.ui.ReturnInvoiceDialogState
import com.example.ui.ReportPeriod
import com.example.ui.components.AdminPinApprovalDialog
import com.example.ui.components.BarcodeScannerDialog
import com.example.ui.components.CompactDateSearchPanel
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.HeldCartsDialog
import com.example.ui.components.HoldCartLabelDialog
import com.example.ui.components.LoadMoreFooter
import com.example.ui.components.OverflowMenuAction
import com.example.ui.components.OverflowMenuButton
import com.example.ui.components.PartialReturnDialog
import com.example.ui.components.StatementLedgerHeader
import com.example.ui.components.StatementLedgerRow
import com.example.ui.components.TajerCard
import com.example.ui.components.TajerSearchBar
import com.example.ui.components.WeightCalculatorDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.ui.graphics.Color
import com.example.domain.branding
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.LocalTajerColors
import com.example.ui.theme.tabularNumbers
import com.example.ui.theme.visualSet

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PosInvoicesScreen(
    activity: ActivityProfileEntity,
    settings: AppSettingsEntity?,
    uiConfig: ActivityUiConfig = ActivityUiConfig(),
    pendingSectionAction: String? = null,
    onConsumeSectionAction: () -> Unit = {},
    showSearchBar: Boolean = false,
    datePeriod: ReportPeriod = ReportPeriod.ALL,
    customDateMillis: Long = MoneyMath.startOfTodayMillis(),
    customFromMillis: Long = MoneyMath.startOfMonthMillis(),
    customToMillis: Long = MoneyMath.startOfTodayMillis(),
    onDatePeriodChange: (ReportPeriod) -> Unit = {},
    onCustomDateSelect: (Long) -> Unit = {},
    onCustomRangeSelect: (Long, Long) -> Unit = { _, _ -> },
    posDraft: PosDraftState,
    favoriteItems: List<ItemEntity>,
    searchableItems: List<ItemEntity>,
    heldCarts: List<HeldCartEntity>,
    itemSearch: String,
    onItemSearchChange: (String) -> Unit,
    accounts: List<AccountEntity>,
    invoices: List<InvoiceEntity>,
    invoiceSearch: String,
    invoiceFilter: String,
    onInvoiceSearchChange: (String) -> Unit,
    onInvoiceFilterChange: (String) -> Unit,
    onLoadMoreInvoices: () -> Unit,
    onInvoiceTypeChange: (String) -> Unit,
    onQuotationToggle: (Boolean) -> Unit,
    onAddItemToCart: (ItemEntity) -> Unit,
    onToggleLineUnit: (Int) -> Unit,
    onUpdateCartLine: (Int, Double, Double, Double) -> Unit,
    onRemoveCartLine: (Int) -> Unit,
    onSelectAccount: (AccountEntity?) -> Unit,
    onPaymentMethodChange: (String) -> Unit,
    activeCurrencies: List<CurrencyEntity> = emptyList(),
    onPaymentCurrencyChange: (String, Double?) -> Unit = { _, _ -> },
    onDiscountChange: (Double) -> Unit,
    onPaidInputChange: (String) -> Unit,
    onCashReceivedInputChange: (String) -> Unit,
    onSubmitInvoice: (bypassGuards: Boolean) -> Unit,
    onHoldCurrentCart: (String) -> Unit,
    onResumeHeldCart: (HeldCartEntity) -> Unit,
    onDeleteHeldCart: (Long) -> Unit,
    onConvertQuotation: (Long) -> Unit,
    onOpenReturnDialog: (Long) -> Unit,
    returnDialogState: ReturnInvoiceDialogState?,
    onDismissReturnDialog: () -> Unit,
    onConfirmPartialReturn: (InvoiceEntity, List<Pair<InvoiceLineEntity, Double>>, String, String) -> Unit,
    guardAlert: PosGuardAlert?,
    onDismissGuardAlert: () -> Unit,
    onOpenReceipt: (Long) -> Unit,
    onCancelInvoice: (Long, String) -> Unit,
    isAdmin: Boolean = true,
    onVerifyAdminPin: (String) -> Boolean = { true },
    onBarcodeScanned: (String) -> Unit = {},
    onExportInvoicePdf: (Long) -> Unit = {},
    onEditInvoiceRequest: (Long) -> Unit = {},
    onCancelEditInvoice: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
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

    var subTab by remember { mutableStateOf(0) } // 0 = POS, 1 = Archive
    var editingLinePair by remember { mutableStateOf<Pair<Int, CartLine>?>(null) }
    var weightCalcTarget by remember { mutableStateOf<Pair<Int, CartLine>?>(null) }
    var pickingAccount by remember { mutableStateOf(false) }
    var cancellingInvoice by remember { mutableStateOf<InvoiceEntity?>(null) }
    var showBarcodeScanner by remember { mutableStateOf(false) }
    var showHoldLabelDialog by remember { mutableStateOf(false) }
    var showHeldCartsDialog by remember { mutableStateOf(false) }
    var pendingAdminAction by remember { mutableStateOf<Pair<String, () -> Unit>?>(null) }

    androidx.compose.runtime.LaunchedEffect(pendingSectionAction) {
        when (pendingSectionAction) {
            "POS_ENTRY_TAB" -> { subTab = 0; onConsumeSectionAction() }
            "POS_ARCHIVE_TAB" -> { subTab = 1; onConsumeSectionAction() }
            "POS_SCAN" -> { guardMutation { showBarcodeScanner = true }; onConsumeSectionAction() }
            "POS_HOLD_CURRENT" -> { guardMutation { showHoldLabelDialog = true }; onConsumeSectionAction() }
            "POS_HELD_LIST" -> { showHeldCartsDialog = true; onConsumeSectionAction() }
            "POS_MODE_SALE" -> { subTab = 0; onInvoiceTypeChange(InvoiceType.SALE); onQuotationToggle(false); onConsumeSectionAction() }
            "POS_MODE_QUOTATION" -> { subTab = 0; onInvoiceTypeChange(InvoiceType.SALE); onQuotationToggle(true); onConsumeSectionAction() }
            "POS_MODE_PURCHASE" -> { subTab = 0; onInvoiceTypeChange(InvoiceType.PURCHASE); onConsumeSectionAction() }
            "POS_MODE_SPOILAGE" -> { subTab = 0; onInvoiceTypeChange(InvoiceType.SPOILAGE); onConsumeSectionAction() }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            SegmentedButton(
                selected = subTab == 0,
                onClick = { subTab = 0 },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                modifier = Modifier.heightIn(min = 48.dp)
            ) { Text(s.posTitle) }
            SegmentedButton(
                selected = subTab == 1,
                onClick = { subTab = 1 },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                modifier = Modifier.heightIn(min = 48.dp)
            ) { Text(s.invoicesArchive) }
        }

        if (subTab == 0) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isTabletSplit = maxWidth >= 720.dp

                val catalogHeader: @Composable () -> Unit = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (posDraft.editingInvoiceId != null) {
                            Surface(
                                color = semantic.warningAmberContainer,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, semantic.warningAmber.copy(alpha = 0.6f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("pos_edit_mode_banner")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.Edit, contentDescription = null, tint = semantic.warningAmber)
                                        Column {
                                            Text(
                                                "وضع تعديل الفاتورة #${posDraft.editingInvoiceNumber}",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = semantic.warningAmber
                                            )
                                            Text(
                                                "يمكنك إضافة أصناف جديدة أو تعديل الكميات ثم حفظ التعديل",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    OutlinedButton(
                                        onClick = onCancelEditInvoice,
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Text("إلغاء التعديل")
                                    }
                                }
                            }
                        }
                        Surface(
                            color = visuals.softContainer,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = when {
                                        posDraft.isQuotation -> branding.quotationTitle
                                        posDraft.invoiceType == InvoiceType.PURCHASE -> branding.purchaseReceiptTitle
                                        posDraft.invoiceType == InvoiceType.SPOILAGE -> "تسجيل تالف وهالك"
                                        else -> branding.receiptTitle
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = visuals.accentColor,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${branding.badgeTag} • ${activity.businessName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (uiConfig.isVisibleOnScreen(AppFeatureKey.POS_INVOICE_MODES, actType)) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                FilterChip(
                                    selected = posDraft.invoiceType == InvoiceType.SALE && !posDraft.isQuotation,
                                    onClick = {
                                        onInvoiceTypeChange(InvoiceType.SALE)
                                        onQuotationToggle(false)
                                    },
                                    label = { Text(labels.saleTitle) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                                FilterChip(
                                    selected = posDraft.invoiceType == InvoiceType.SALE && posDraft.isQuotation,
                                    onClick = {
                                        onInvoiceTypeChange(InvoiceType.SALE)
                                        onQuotationToggle(true)
                                    },
                                    label = { Text("عرض سعر") },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                                FilterChip(
                                    selected = posDraft.invoiceType == InvoiceType.PURCHASE,
                                    onClick = { onInvoiceTypeChange(InvoiceType.PURCHASE) },
                                    label = { Text(labels.purchaseTitle) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                                if (labels.supportsSpoilage) {
                                    FilterChip(
                                        selected = posDraft.invoiceType == InvoiceType.SPOILAGE,
                                        onClick = { onInvoiceTypeChange(InvoiceType.SPOILAGE) },
                                        label = { Text("تالف") },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    )
                                }
                                if (heldCarts.isNotEmpty() && uiConfig.isVisibleOnScreen(AppFeatureKey.POS_HOLD_CART, actType)) {
                                    AssistChip(
                                        onClick = { showHeldCartsDialog = true },
                                        leadingIcon = { Icon(Icons.Default.PlayCircle, contentDescription = null) },
                                        label = { Text("معلقة (${heldCarts.size})") },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    )
                                }
                            }
                        } else if (posDraft.invoiceType != InvoiceType.SALE || posDraft.isQuotation) {
                            // Clear pill when an alternative invoice mode was activated via Hidden Menu ⋮
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val modeName = when {
                                    posDraft.isQuotation -> "وضع: عرض سعر"
                                    posDraft.invoiceType == InvoiceType.PURCHASE -> "وضع: ${labels.purchaseTitle} (فلوس خارجة)"
                                    posDraft.invoiceType == InvoiceType.SPOILAGE -> "وضع: تالف وهالك"
                                    else -> labels.saleTitle
                                }
                                Text(modeName, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.secondary)
                                AssistChip(
                                    onClick = {
                                        onInvoiceTypeChange(InvoiceType.SALE)
                                        onQuotationToggle(false)
                                    },
                                    label = { Text("العودة للبيع") }
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TajerSearchBar(
                                query = itemSearch,
                                onQueryChange = onItemSearchChange,
                                placeholder = "اسم الصنف أو الباركود...",
                                testTag = "pos_item_search",
                                modifier = Modifier.weight(1f),
                                onSubmitAction = {
                                    if (itemSearch.trim().isNotEmpty()) {
                                        onBarcodeScanned(itemSearch.trim())
                                        onItemSearchChange("")
                                    }
                                }
                            )
                            if (uiConfig.isVisibleOnScreen(AppFeatureKey.POS_BARCODE_SCAN, actType)) {
                                Surface(
                                    onClick = { guardMutation { showBarcodeScanner = true } },
                                    shape = MaterialTheme.shapes.medium,
                                    color = semantic.infoBlueContainer,
                                    modifier = Modifier
                                        .heightIn(min = 54.dp)
                                        .testTag("pos_barcode_scan_btn")
                                ) {
                                    IconButton(
                                        onClick = { guardMutation { showBarcodeScanner = true } },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(
                                            Icons.Default.QrCodeScanner,
                                            contentDescription = "مسح الباركود بالكاميرا",
                                            tint = semantic.infoBlue
                                        )
                                    }
                                }
                            }
                        }

                        if (favoriteItems.isNotEmpty() && uiConfig.isVisibleOnScreen(AppFeatureKey.POS_FAVORITES, actType)) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(favoriteItems, key = { "fav_${it.id}" }) { fav ->
                                    AssistChip(
                                        onClick = { guardMutation { onAddItemToCart(fav) } },
                                        leadingIcon = {
                                            Icon(Icons.Default.Star, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(16.dp))
                                        },
                                        label = { Text(fav.name) },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    )
                                }
                            }
                        }

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(searchableItems.take(20), key = { it.id }) { item ->
                                val showPrice = when {
                                    posDraft.invoiceType != InvoiceType.SALE -> item.purchasePrice
                                    posDraft.selectedAccount?.tier == AccountTier.WHOLESALE && item.wholesalePrice > 0.0 -> item.wholesalePrice
                                    else -> item.sellingPrice
                                }
                                val isOutOfStock = !item.isService && item.stockQuantity <= 0.0001
                                Surface(
                                    onClick = { guardMutation { onAddItemToCart(item) } },
                                    shape = MaterialTheme.shapes.small,
                                    color = if (isOutOfStock) semantic.debtRedContainer.copy(alpha = 0.65f)
                                    else visuals.softContainer,
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(item.name, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                                            if (isOutOfStock) {
                                                Surface(
                                                    color = semantic.debtRed,
                                                    shape = RoundedCornerShape(6.dp)
                                                ) {
                                                    Text(
                                                        "نفذت الكمية",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = Color.White,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            "${MoneyMath.formatMoney(showPrice, currency)} • ${if (item.isService) "خدمة" else "${MoneyMath.formatQty(item.stockQuantity)} ${item.unit}"}",
                                            style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                                            color = if (isOutOfStock) semantic.debtRed else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                val cartCheckoutList: @Composable (Modifier) -> Unit = { listModifier ->
                    LazyColumn(
                        modifier = listModifier,
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (!isTabletSplit) {
                            item { catalogHeader() }
                        }

                        if (posDraft.cart.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    icon = Icons.AutoMirrored.Filled.ReceiptLong,
                                    title = "السلة فارغة",
                                    subtitle = "اختر صنفاً من المفضلة أو الشريط أعلاه لبدء الفاتورة",
                                    showIcon = false
                                )
                            }
                        } else {
                            itemsIndexed(posDraft.cart, key = { idx, c -> "${c.item.id}_${c.useSecondaryUnit}_$idx" }) { idx, line ->
                                TajerCard {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(line.item.name, style = MaterialTheme.typography.titleSmall)
                                                Text(
                                                    "${MoneyMath.formatQty(line.quantity)} ${line.unit} × ${MoneyMath.formatPlainNumber(line.unitPrice)}" +
                                                        if (line.discount > 0) " (خصم ${MoneyMath.formatPlainNumber(line.discount)})" else "",
                                                    style = MaterialTheme.typography.bodySmall.tabularNumbers(),
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                val neededBase = line.quantity * line.conversionFactor
                                                if (posDraft.invoiceType == InvoiceType.SALE &&
                                                    !posDraft.isQuotation &&
                                                    !line.item.isService &&
                                                    (line.item.stockQuantity <= 0.0001 || neededBase > line.item.stockQuantity + 0.0001)
                                                ) {
                                                    Spacer(Modifier.height(4.dp))
                                                    Surface(
                                                        color = semantic.debtRedContainer,
                                                        shape = RoundedCornerShape(6.dp)
                                                    ) {
                                                        Text(
                                                            "تنبيه: المتاح بالمخزن ${MoneyMath.formatQty(line.item.stockQuantity.coerceAtLeast(0.0))} ${line.item.unit}",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = semantic.debtRed,
                                                            fontWeight = FontWeight.Bold,
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                        )
                                                    }
                                                }
                                            }
                                            Text(
                                                MoneyMath.formatMoney(line.lineTotal, currency),
                                                style = MaterialTheme.typography.titleSmall.tabularNumbers(),
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            OverflowMenuButton(
                                                actions = listOf(
                                                    OverflowMenuAction("تعديل السعر / الكمية / الخصم", Icons.Default.Edit) {
                                                        guardMutation { editingLinePair = idx to line }
                                                    },
                                                    OverflowMenuAction("حذف من السلة", Icons.Default.Delete, isDestructive = true) {
                                                        guardMutation { onRemoveCartLine(idx) }
                                                    }
                                                )
                                            )
                                        }

                                        // Inline Stepper + Unit Switcher + Grocery Quick Weight Chips
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                IconButton(
                                                    onClick = { guardMutation { onUpdateCartLine(idx, (line.quantity - 1.0), line.unitPrice, line.discount) } },
                                                    modifier = Modifier.minimumInteractiveComponentSize()
                                                ) {
                                                    Icon(Icons.Default.Remove, contentDescription = "إنقاص")
                                                }
                                                Text(
                                                    MoneyMath.formatQty(line.quantity),
                                                    style = MaterialTheme.typography.titleSmall.tabularNumbers(),
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 4.dp)
                                                )
                                                IconButton(
                                                    onClick = { guardMutation { onUpdateCartLine(idx, (line.quantity + 1.0), line.unitPrice, line.discount) } },
                                                    modifier = Modifier.minimumInteractiveComponentSize()
                                                ) {
                                                    Icon(Icons.Default.Add, contentDescription = "زيادة")
                                                }
                                            }

                                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                if (line.item.secondaryUnit.isNotBlank() && line.item.unitConversionFactor > 1.0) {
                                                    AssistChip(
                                                        onClick = { guardMutation { onToggleLineUnit(idx) } },
                                                        leadingIcon = { Icon(Icons.Default.SwapHoriz, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                                        label = { Text(if (line.useSecondaryUnit) line.item.unit else line.item.secondaryUnit) }
                                                    )
                                                }
                                                if (labels.supportsFractionalQty && !line.item.isService && uiConfig.isVisibleOnScreen(AppFeatureKey.POS_WEIGHT_TOOLS, actType)) {
                                                    IconButton(
                                                        onClick = { guardMutation { weightCalcTarget = idx to line } },
                                                        modifier = Modifier.minimumInteractiveComponentSize()
                                                    ) {
                                                        Icon(Icons.Default.Scale, contentDescription = "حاسبة الوزن بالمبلغ", tint = MaterialTheme.colorScheme.primary)
                                                    }
                                                }
                                            }
                                        }

                                        if (labels.supportsFractionalQty && !line.item.isService && (line.unit == "كجم" || line.unit == "جم") && uiConfig.isVisibleOnScreen(AppFeatureKey.POS_WEIGHT_TOOLS, actType)) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                listOf(0.25, 0.5, 1.0, 2.0).forEach { preset ->
                                                    AssistChip(
                                                        onClick = { guardMutation { onUpdateCartLine(idx, preset, line.unitPrice, line.discount) } },
                                                        label = { Text("${MoneyMath.formatQty(preset)} كجم") }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Checkout Card
                            item {
                                TajerCard {
                                    if (posDraft.invoiceType != InvoiceType.SPOILAGE) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(
                                                    text = posDraft.selectedAccount?.name ?: if (posDraft.invoiceType == InvoiceType.PURCHASE) "مورد نقدي" else "عميل نقدي",
                                                    style = MaterialTheme.typography.titleSmall
                                                )
                                                posDraft.selectedAccount?.let { acc ->
                                                    if (acc.tier != AccountTier.RETAIL) {
                                                        Text(
                                                            "تسعيرة: ${AccountTier.labelAr(acc.tier)}",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.secondary
                                                        )
                                                    }
                                                }
                                            }
                                            OutlinedButton(
                                                onClick = { pickingAccount = true },
                                                modifier = Modifier.heightIn(min = 48.dp)
                                            ) {
                                                Text("تحديد ${if (posDraft.invoiceType == InvoiceType.PURCHASE) labels.supplierSingular else labels.customerSingular}")
                                            }
                                        }

                                        val activePayCurrency = posDraft.paymentCurrency.ifBlank { currency }
                                        val isForeignCurrency = !activePayCurrency.equals(currency, ignoreCase = true) &&
                                            posDraft.exchangeRateToBase > 0.0

                                        if (!posDraft.isQuotation) {
                                            Spacer(Modifier.height(8.dp))
                                            FlowRow(
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                FilterChip(
                                                    selected = posDraft.paymentMethod == PaymentMethod.CASH,
                                                    onClick = { onPaymentMethodChange(PaymentMethod.CASH) },
                                                    label = { Text(s.cashLabel) },
                                                    modifier = Modifier.heightIn(min = 48.dp)
                                                )
                                                FilterChip(
                                                    selected = posDraft.paymentMethod == PaymentMethod.CARD_BANK,
                                                    onClick = { onPaymentMethodChange(PaymentMethod.CARD_BANK) },
                                                    label = { Text(s.cardBankLabel) },
                                                    modifier = Modifier.heightIn(min = 48.dp)
                                                )
                                                FilterChip(
                                                    selected = posDraft.paymentMethod == PaymentMethod.CREDIT,
                                                    onClick = { onPaymentMethodChange(PaymentMethod.CREDIT) },
                                                    label = { Text(s.creditLabel) },
                                                    modifier = Modifier.heightIn(min = 48.dp)
                                                )
                                                FilterChip(
                                                    selected = posDraft.paymentMethod == PaymentMethod.PARTIAL,
                                                    onClick = { onPaymentMethodChange(PaymentMethod.PARTIAL) },
                                                    label = { Text(s.partialLabel) },
                                                    modifier = Modifier.heightIn(min = 48.dp)
                                                )
                                            }

                                            // Multi-Currency Collection Selector & Live Exchange Rate Override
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
                                            if (currencyChoices.size > 1) {
                                                Spacer(Modifier.height(10.dp))
                                                Text(
                                                    s.collectionCurrency,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Spacer(Modifier.height(4.dp))
                                                FlowRow(
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    currencyChoices.forEach { c ->
                                                        val selected = activePayCurrency.equals(c.symbol, ignoreCase = true)
                                                        FilterChip(
                                                            selected = selected,
                                                            onClick = { onPaymentCurrencyChange(c.symbol, c.rateToBase) },
                                                            label = {
                                                                val chipText = if (c.symbol.equals(currency, ignoreCase = true)) {
                                                                    c.symbol
                                                                } else {
                                                                    "${c.symbol} (${MoneyMath.formatRate(c.rateToBase)})"
                                                                }
                                                                Text(chipText, maxLines = 1)
                                                            },
                                                            modifier = Modifier
                                                                .heightIn(min = 48.dp)
                                                                .testTag("pos_currency_${c.symbol}")
                                                        )
                                                    }
                                                }
                                                if (isForeignCurrency) {
                                                    var rateInput by remember(activePayCurrency, posDraft.exchangeRateToBase) {
                                                        mutableStateOf(MoneyMath.formatRate(posDraft.exchangeRateToBase).replace(",", ""))
                                                    }
                                                    Spacer(Modifier.height(6.dp))
                                                    OutlinedTextField(
                                                        value = rateInput,
                                                        onValueChange = { raw ->
                                                            rateInput = raw
                                                            val parsed = raw.toDoubleOrNull()
                                                            if (parsed != null && parsed > 0.0) {
                                                                onPaymentCurrencyChange(activePayCurrency, parsed)
                                                            }
                                                        },
                                                        label = { Text("${s.exchangeRateLabel} $currency)") },
                                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                                        singleLine = true,
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .testTag("pos_fx_rate_input")
                                                    )
                                                }
                                            }

                                            if (posDraft.paymentMethod == PaymentMethod.CASH) {
                                                Spacer(Modifier.height(8.dp))
                                                val expectedInPayCur = if (isForeignCurrency) posDraft.totalInSelectedCurrency else posDraft.total
                                                OutlinedTextField(
                                                    value = posDraft.cashReceivedInput,
                                                    onValueChange = onCashReceivedInputChange,
                                                    label = { Text("المبلغ المستلم ($activePayCurrency)") },
                                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                                    singleLine = true,
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                                val cashIn = posDraft.cashReceivedInput.toDoubleOrNull() ?: 0.0
                                                if (cashIn > expectedInPayCur) {
                                                    Text(
                                                        "الباقي للعميل: ${MoneyMath.formatMoney(MoneyMath.subtract(cashIn, expectedInPayCur), activePayCurrency)}",
                                                        style = MaterialTheme.typography.titleSmall.tabularNumbers(),
                                                        color = semantic.profitGreen,
                                                        modifier = Modifier.padding(top = 4.dp)
                                                    )
                                                }
                                            } else if (posDraft.paymentMethod == PaymentMethod.PARTIAL) {
                                                Spacer(Modifier.height(8.dp))
                                                OutlinedTextField(
                                                    value = posDraft.paidAmountInput,
                                                    onValueChange = onPaidInputChange,
                                                    label = { Text("المبلغ المدفوع الآن ($activePayCurrency)") },
                                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                                    singleLine = true,
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                                val paidVal = posDraft.paidAmountInput.toDoubleOrNull() ?: 0.0
                                                val paidBase = if (isForeignCurrency) {
                                                    MoneyMath.convertForeignToBase(paidVal, posDraft.exchangeRateToBase)
                                                } else paidVal
                                                val rem = (posDraft.total - paidBase).coerceAtLeast(0.0)
                                                if (isForeignCurrency && paidVal > 0.0) {
                                                    Text(
                                                        "${s.baseEquivalent}: ${MoneyMath.formatMoney(paidBase, currency)}",
                                                        style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                                                        color = semantic.profitGreen,
                                                        modifier = Modifier.padding(top = 4.dp)
                                                    )
                                                }
                                                Text(
                                                    "المتبقي المرحّل للحساب: ${MoneyMath.formatMoney(rem, currency)}",
                                                    style = MaterialTheme.typography.bodySmall.tabularNumbers(),
                                                    color = semantic.debtRed,
                                                    modifier = Modifier.padding(top = 4.dp)
                                                )
                                            }
                                        }
                                    }

                                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                                    if (posDraft.vatAmount > 0.0 && uiConfig.isVisibleOnScreen(AppFeatureKey.POS_DISCOUNT_VAT, actType)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("ضريبة القيمة المضافة (${MoneyMath.formatQty(posDraft.vatRatePercent)}%)", style = MaterialTheme.typography.bodySmall)
                                            Text(MoneyMath.formatMoney(posDraft.vatAmount, currency), style = MaterialTheme.typography.bodySmall.tabularNumbers())
                                        }
                                        Spacer(Modifier.height(4.dp))
                                    }
                                    val isOutflow = posDraft.invoiceType == InvoiceType.PURCHASE || posDraft.invoiceType == InvoiceType.SPOILAGE
                                    val activeTotalCurrency = posDraft.paymentCurrency.ifBlank { currency }
                                    val showForeignTotal = !posDraft.isQuotation &&
                                        !activeTotalCurrency.equals(currency, ignoreCase = true) &&
                                        posDraft.exchangeRateToBase > 0.0
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            if (isOutflow) "${s.totalLabel} (${s.moneyOut})" else s.totalLabel,
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                MoneyMath.formatMoney(posDraft.total, currency),
                                                style = MaterialTheme.typography.titleLarge.tabularNumbers(),
                                                fontWeight = FontWeight.Bold,
                                                color = if (isOutflow) semantic.debtRed else semantic.profitGreen
                                            )
                                            if (showForeignTotal) {
                                                Text(
                                                    "≈ ${MoneyMath.formatMoney(posDraft.totalInSelectedCurrency, activeTotalCurrency)} (@ ${MoneyMath.formatRate(posDraft.exchangeRateToBase)})",
                                                    style = MaterialTheme.typography.labelMedium.tabularNumbers(),
                                                    color = MaterialTheme.colorScheme.primary,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            } else {
                                                val secCur = settings?.secondaryCurrency.orEmpty()
                                                val rate = settings?.exchangeRate ?: 1.0
                                                if (secCur.isNotBlank() && rate > 0.0 && uiConfig.isVisibleOnScreen(AppFeatureKey.POS_DISCOUNT_VAT, actType)) {
                                                    Text(
                                                        "≈ ${MoneyMath.formatMoney(posDraft.total * rate, secCur)}",
                                                        style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(12.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        if (uiConfig.isVisibleOnScreen(AppFeatureKey.POS_HOLD_CART, actType)) {
                                            OutlinedButton(
                                                onClick = { guardMutation { showHoldLabelDialog = true } },
                                                modifier = Modifier.heightIn(min = 52.dp)
                                            ) {
                                                Icon(Icons.Default.PauseCircle, contentDescription = null)
                                                Spacer(Modifier.width(4.dp))
                                                Text("تعليق")
                                            }
                                        }
                                        Button(
                                            onClick = { guardMutation { onSubmitInvoice(false) } },
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 52.dp)
                                                .testTag("pos_submit_button")
                                        ) {
                                            Text(
                                                when {
                                                    posDraft.editingInvoiceId != null -> "حفظ تعديل الفاتورة"
                                                    posDraft.isQuotation -> "حفظ عرض السعر"
                                                    else -> s.approveAndIssueReceipt
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (isTabletSplit) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        LazyColumn(
                            modifier = Modifier.weight(1.05f),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            item { catalogHeader() }
                            items(searchableItems.take(30), key = { "grid_${it.id}" }) { item ->
                                val isOutOfStock = !item.isService && item.stockQuantity <= 0.0001
                                TajerCard(
                                    onClick = { guardMutation { onAddItemToCart(item) } },
                                    containerColor = if (isOutOfStock) semantic.debtRedContainer.copy(alpha = 0.28f) else MaterialTheme.colorScheme.surface
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(item.name, style = MaterialTheme.typography.titleSmall)
                                            Text(
                                                when {
                                                    item.isService -> "خدمة"
                                                    isOutOfStock -> "نفذت الكمية (0 ${item.unit})"
                                                    else -> "متوفر: ${MoneyMath.formatQty(item.stockQuantity)} ${item.unit}"
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isOutOfStock) semantic.debtRed else MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontWeight = if (isOutOfStock) FontWeight.Bold else FontWeight.Normal
                                            )
                                        }
                                        Text(
                                            MoneyMath.formatMoney(item.sellingPrice, currency),
                                            style = MaterialTheme.typography.titleSmall.tabularNumbers(),
                                            color = visuals.accentColor,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                        cartCheckoutList(Modifier.weight(0.95f))
                    }
                } else {
                    cartCheckoutList(Modifier.fillMaxSize())
                }
            }
        } else {
            // Invoice Archive Tab (Clean Statement Ledger Table)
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
                        searchQuery = invoiceSearch,
                        onSearchChange = onInvoiceSearchChange,
                        searchPlaceholder = "بحث برقم الفاتورة أو اسم العميل...",
                        showDateFilters = true,
                        testTagPrefix = "pos_archive"
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val filters = listOf(
                            "ALL" to "الكل",
                            InvoiceType.SALE to "المبيعات",
                            InvoiceType.PURCHASE to "المشتريات",
                            "CREDIT_PURCHASE" to "مشتريات آجلة",
                            "QUOTATION" to "عروض الأسعار",
                            "RETURN" to "المرتجعات",
                            "CANCELLED" to "الملغاة"
                        )
                        items(filters, key = { it.first }) { (key, title) ->
                            FilterChip(
                                selected = invoiceFilter == key,
                                onClick = { onInvoiceFilterChange(key) },
                                label = { Text(title, maxLines = 1) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                }

                if (invoices.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.AutoMirrored.Filled.ReceiptLong,
                            title = "لا توجد مستندات",
                            subtitle = "ستظهر الفواتير وعروض الأسعار والمرتجعات هنا",
                            showIcon = false
                        )
                    }
                } else {
                    item {
                        StatementLedgerHeader(
                            col1Date = "التاريخ",
                            col2Statement = "البيان",
                            col3Movement = "الحالة / الدفع",
                            col4Balance = "الإجمالي"
                        )
                    }
                    itemsIndexed(invoices, key = { _, inv -> inv.id }) { index, inv ->
                        val isCancelled = inv.status == DocumentStatus.CANCELLED
                        val isQuotation = inv.status == DocumentStatus.QUOTATION
                        val isMoneyOut = inv.invoiceType == InvoiceType.PURCHASE || inv.invoiceType == InvoiceType.SPOILAGE || inv.isReturn
                        val kind = when {
                            isQuotation -> "عرض سعر"
                            inv.isReturn -> "مرتجع"
                            inv.invoiceType == InvoiceType.PURCHASE -> "مشتريات"
                            inv.invoiceType == InvoiceType.SPOILAGE -> "تالف"
                            else -> "مبيعات"
                        }
                        val payStatus = when {
                            isCancelled -> "ملغاة"
                            isQuotation -> "عرض سعر"
                            inv.remainingAmount > 0.005 -> "متبقي ${MoneyMath.formatPlainNumber(inv.remainingAmount)}"
                            inv.paymentMethod == PaymentMethod.CARD_BANK -> s.cardBankLabel
                            else -> s.cashLabel
                        }
                        val subDetails = buildList {
                            add(kind)
                            if (inv.paymentCurrency.isNotBlank() &&
                                !inv.paymentCurrency.equals(currency, ignoreCase = true) &&
                                inv.foreignPaidAmount > 0.0
                            ) {
                                add("${MoneyMath.formatMoney(inv.foreignPaidAmount, inv.paymentCurrency)} @ ${MoneyMath.formatRate(inv.exchangeRateToBase)}")
                            }
                            if (isCancelled && !inv.cancelReason.isNullOrBlank()) {
                                add(inv.cancelReason)
                            }
                        }.joinToString(" • ")

                        val rowBg = when {
                            isCancelled -> semantic.debtRedContainer.copy(alpha = 0.16f)
                            index % 2 == 1 -> semantic.subtleSurface.copy(alpha = 0.55f)
                            else -> MaterialTheme.colorScheme.surface
                        }

                        StatementLedgerRow(
                            dateText = MoneyMath.formatDate(inv.createdAt),
                            docTag = inv.invoiceNumber,
                            statementTitle = inv.accountNameSnapshot,
                            statementSubtitle = subDetails,
                            movementText = payStatus,
                            movementColor = when {
                                isCancelled || inv.remainingAmount > 0.005 -> semantic.debtRed
                                isQuotation -> GoldAccent
                                else -> semantic.infoBlue
                            },
                            balanceText = (if (isMoneyOut && !isCancelled && !isQuotation) "-" else "") +
                                MoneyMath.formatMoney(inv.totalAmount, currency),
                            balanceColor = when {
                                isCancelled || isMoneyOut -> semantic.debtRed
                                isQuotation -> GoldAccent
                                else -> semantic.profitGreen
                            },
                            rowBackground = rowBg,
                            testTag = "invoice_row_${inv.id}",
                            onRowClick = { onOpenReceipt(inv.id) },
                            actions = buildList {
                                add(OverflowMenuAction("عرض / طباعة / مشاركة", Icons.Default.Print) { onOpenReceipt(inv.id) })
                                add(OverflowMenuAction("تصدير PDF", Icons.Default.PictureAsPdf) { onExportInvoicePdf(inv.id) })
                                if (isQuotation) {
                                    add(OverflowMenuAction("تحويل إلى فاتورة بيع معتمدة", Icons.Default.CheckCircle) { guardMutation { onConvertQuotation(inv.id) } })
                                }
                                if (!isCancelled && !inv.isReturn) {
                                    add(
                                        OverflowMenuAction("تعديل الفاتورة / إضافة أصناف", Icons.Default.Edit) {
                                            guardMutation {
                                                if (isAdmin) {
                                                    onEditInvoiceRequest(inv.id)
                                                    subTab = 0
                                                } else {
                                                    pendingAdminAction = "تعديل الفاتورة ${inv.invoiceNumber}" to {
                                                        onEditInvoiceRequest(inv.id)
                                                        subTab = 0
                                                    }
                                                }
                                            }
                                        }
                                    )
                                }
                                if (!isCancelled && !isQuotation && !inv.isReturn && inv.invoiceType != InvoiceType.SPOILAGE) {
                                    add(OverflowMenuAction("إرجاع جزئي أو كلي", Icons.Default.AssignmentReturn) { guardMutation { onOpenReturnDialog(inv.id) } })
                                }
                                if (!isCancelled) {
                                    add(
                                        OverflowMenuAction("إلغاء المستند بسبب", Icons.Default.Cancel, isDestructive = true) {
                                            guardMutation {
                                                if (isAdmin) cancellingInvoice = inv
                                                else pendingAdminAction = "إلغاء ${inv.invoiceNumber}" to { cancellingInvoice = inv }
                                            }
                                        }
                                    )
                                }
                            }
                        )
                    }
                    item { LoadMoreFooter(invoices.size, onLoadMoreInvoices) }
                }
            }
        }
    }

    // Dialogs
    editingLinePair?.let { (idx, line) ->
        var qtyStr by remember { mutableStateOf(MoneyMath.formatQty(line.quantity)) }
        var priceStr by remember { mutableStateOf(MoneyMath.formatPlainNumber(line.unitPrice).replace(",", "")) }
        var discStr by remember { mutableStateOf(MoneyMath.formatPlainNumber(line.discount).replace(",", "")) }
        val isPriceLocked = posDraft.invoiceType == InvoiceType.SALE && (settings?.enforceSystemPrice == true)
        AlertDialog(
            onDismissRequest = { editingLinePair = null },
            title = { Text("تعديل: ${line.item.name}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = qtyStr, onValueChange = { qtyStr = it }, label = { Text("الكمية (${line.unit})") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                    OutlinedTextField(
                        value = priceStr,
                        onValueChange = { if (!isPriceLocked) priceStr = it },
                        label = { Text(if (isPriceLocked) "سعر الوحدة ($currency) — مقفول من الإعدادات" else "سعر الوحدة ($currency)") },
                        readOnly = isPriceLocked,
                        enabled = !isPriceLocked,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.testTag("pos_line_price_input")
                    )
                    if (isPriceLocked) {
                        Text(
                            "تم قفل تعديل الأسعار في نقطة البيع من الإعدادات.",
                            style = MaterialTheme.typography.labelSmall,
                            color = semantic.warningAmber
                        )
                    }
                    OutlinedTextField(value = discStr, onValueChange = { discStr = it }, label = { Text("الخصم ($currency)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val newQty = (qtyStr.toDoubleOrNull() ?: line.quantity).coerceAtLeast(0.0)
                        val newPrice = if (isPriceLocked) line.unitPrice else kotlin.math.abs(priceStr.toDoubleOrNull() ?: line.unitPrice)
                        val newDisc = kotlin.math.abs(discStr.toDoubleOrNull() ?: 0.0)
                        val priceChanged = (!isPriceLocked && !MoneyMath.isZero(newPrice - line.unitPrice)) || newDisc > 0.005
                        if (!isAdmin && priceChanged) {
                            pendingAdminAction = "تعديل السعر أو الخصم للصنف ${line.item.name}" to {
                                onUpdateCartLine(idx, newQty, newPrice, newDisc)
                                editingLinePair = null
                            }
                        } else {
                            onUpdateCartLine(idx, newQty, newPrice, newDisc)
                            editingLinePair = null
                        }
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("حفظ") }
            },
            dismissButton = { OutlinedButton(onClick = { editingLinePair = null }) { Text("إلغاء") } }
        )
    }

    weightCalcTarget?.let { (idx, line) ->
        WeightCalculatorDialog(
            itemName = line.item.name,
            unitPrice = line.unitPrice,
            currency = currency,
            onApplyWeight = { w -> onUpdateCartLine(idx, w, line.unitPrice, line.discount) },
            onDismiss = { weightCalcTarget = null }
        )
    }

    if (pickingAccount) {
        val targetParty = if (posDraft.invoiceType == InvoiceType.PURCHASE) PartyType.SUPPLIER else PartyType.CUSTOMER
        val filtered = accounts.filter { it.partyType == targetParty }
        AlertDialog(
            onDismissRequest = { pickingAccount = false },
            title = { Text("اختر الحساب") },
            text = {
                LazyColumn(modifier = Modifier.heightIn(max = 320.dp)) {
                    item {
                        Surface(
                            onClick = {
                                onSelectAccount(null)
                                pickingAccount = false
                            },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        ) { Text("حساب نقدي مباشر", modifier = Modifier.padding(12.dp)) }
                    }
                    items(filtered, key = { it.id }) { acc ->
                        Surface(
                            onClick = {
                                onSelectAccount(acc)
                                pickingAccount = false
                            },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("${acc.name}${if (acc.tier != AccountTier.RETAIL) " (${AccountTier.labelAr(acc.tier)})" else ""}")
                                Text(MoneyMath.formatMoney(acc.balance, currency), style = MaterialTheme.typography.bodySmall.tabularNumbers())
                            }
                        }
                    }
                }
            },
            confirmButton = { OutlinedButton(onClick = { pickingAccount = false }) { Text("إغلاق") } }
        )
    }

    cancellingInvoice?.let { inv ->
        var reason by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { cancellingInvoice = null },
            title = { Text("إلغاء ${inv.invoiceNumber}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("سيتم عكس المخزون والرصيد تلقائياً ما لم يكن المستند ضمن فترة مالية مقفلة.", style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(value = reason, onValueChange = { reason = it }, label = { Text("سبب الإلغاء (إجباري) *") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCancelInvoice(inv.id, reason)
                        cancellingInvoice = null
                    },
                    enabled = reason.trim().isNotEmpty(),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("تأكيد الإلغاء") }
            },
            dismissButton = { OutlinedButton(onClick = { cancellingInvoice = null }) { Text("تراجع") } }
        )
    }

    if (showHoldLabelDialog) {
        HoldCartLabelDialog(
            defaultLabel = posDraft.selectedAccount?.name ?: "فاتورة معلقة",
            onConfirmHold = onHoldCurrentCart,
            onDismiss = { showHoldLabelDialog = false }
        )
    }

    if (showHeldCartsDialog) {
        HeldCartsDialog(
            heldCarts = heldCarts,
            onResume = { hc -> guardMutation { onResumeHeldCart(hc) } },
            onDelete = { id -> guardMutation { onDeleteHeldCart(id) } },
            onDismiss = { showHeldCartsDialog = false }
        )
    }

    returnDialogState?.let { retState ->
        PartialReturnDialog(
            activity = activity,
            state = retState,
            onConfirmReturn = onConfirmPartialReturn,
            onDismiss = onDismissReturnDialog
        )
    }

    guardAlert?.let { alert ->
        if (alert.requiresPin) {
            AdminPinApprovalDialog(
                actionTitle = "${alert.title}: ${alert.message}",
                onVerifyPin = onVerifyAdminPin,
                onApproved = {
                    onDismissGuardAlert()
                    onSubmitInvoice(true)
                },
                onDismiss = onDismissGuardAlert
            )
        } else {
            AlertDialog(
                onDismissRequest = onDismissGuardAlert,
                icon = {
                    Icon(
                        Icons.Default.Warning,
                        contentDescription = null,
                        tint = if (!alert.allowBypass) semantic.debtRed else semantic.warningAmber
                    )
                },
                title = {
                    Text(
                        alert.title,
                        color = if (!alert.allowBypass) semantic.debtRed else MaterialTheme.colorScheme.onSurface
                    )
                },
                text = { Text(alert.message, style = MaterialTheme.typography.bodyMedium) },
                confirmButton = {
                    if (alert.allowBypass) {
                        Button(
                            onClick = {
                                onDismissGuardAlert()
                                onSubmitInvoice(true)
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("pos_guard_bypass_btn")
                        ) { Text("متابعة وإصدار الفاتورة") }
                    } else {
                        Button(
                            onClick = onDismissGuardAlert,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("pos_guard_adjust_btn")
                        ) { Text("حسناً — تعديل الفاتورة") }
                    }
                },
                dismissButton = {
                    if (!alert.allowBypass && alert.isOutOfStockBlock && isAdmin) {
                        OutlinedButton(
                            onClick = {
                                onDismissGuardAlert()
                                onOpenSettings()
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("pos_guard_open_settings_btn")
                        ) {
                            Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("فتح الإعدادات")
                        }
                    } else if (alert.allowBypass) {
                        OutlinedButton(
                            onClick = onDismissGuardAlert,
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) { Text("تراجع") }
                    }
                }
            )
        }
    }

    if (showBarcodeScanner) {
        BarcodeScannerDialog(
            title = "مسح باركود الصنف (نقطة البيع)",
            onBarcodeDetected = { code ->
                showBarcodeScanner = false
                onBarcodeScanned(code)
            },
            onDismiss = { showBarcodeScanner = false }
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
