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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.ShoppingCartCheckout
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.data.local.ActivityProfileEntity
import com.example.data.local.ItemEntity
import com.example.domain.ActivityType
import com.example.domain.ActivityUiConfig
import com.example.domain.AppFeatureKey
import com.example.domain.LocalTajerStrings
import com.example.domain.MoneyMath
import com.example.domain.labels
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import com.example.ui.ReportPeriod
import com.example.ui.components.AutoReorderDialog
import com.example.ui.components.BarcodeScannerDialog
import com.example.ui.components.CompactDateSearchPanel
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LoadMoreFooter
import com.example.ui.components.OverflowMenuAction
import com.example.ui.components.OverflowMenuButton
import com.example.ui.components.StatementLedgerHeader
import com.example.ui.components.StatementLedgerRow
import com.example.ui.components.StocktakingDialog
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.LocalTajerColors
import com.example.ui.theme.tabularNumbers

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InventoryScreen(
    activity: ActivityProfileEntity,
    uiConfig: ActivityUiConfig = ActivityUiConfig(),
    pendingSectionAction: String? = null,
    onConsumeSectionAction: () -> Unit = {},
    showSearchBar: Boolean = false,
    searchQuery: String,
    filterMode: String,
    itemsList: List<ItemEntity>,
    lowStockItems: List<ItemEntity>,
    expiringItems: List<ItemEntity> = emptyList(),
    expiryAlertDays: Int = 90,
    onSearchChange: (String) -> Unit,
    onFilterChange: (String) -> Unit,
    onLoadMore: () -> Unit,
    onSaveItem: (ItemEntity) -> Unit,
    onToggleFavorite: (ItemEntity) -> Unit,
    onSubmitStocktaking: (List<Pair<Long, Double>>, String) -> Unit,
    onExportBarcodeLabelsPdf: () -> Unit,
    onExportReorderPdf: () -> Unit,
    onExportExpiringPdf: () -> Unit = {},
    onQuickAddToPos: (ItemEntity) -> Unit,
    isAdmin: Boolean = true,
    isReadOnly: Boolean = false,
    onShowSubscriptionExpired: () -> Unit = {}
) {
    val actType = ActivityType.fromCode(activity.activityType)
    val labels = actType.labels()
    val currency = activity.currencySymbol
    val semantic = LocalTajerColors.current
    val s = LocalTajerStrings.current
    val todayMillis = MoneyMath.startOfTodayMillis()

    val showQuickTools = uiConfig.isVisibleOnScreen(AppFeatureKey.INV_QUICK_TOOLS, actType)
    val showPdfTools = uiConfig.isVisibleOnScreen(AppFeatureKey.INV_PDF_TOOLS, actType)
    val showCostWholesale = uiConfig.isVisibleOnScreen(AppFeatureKey.INV_COST_WHOLESALE, actType)
    val showExpiryFields = uiConfig.isVisibleOnScreen(AppFeatureKey.INV_EXPIRY_FIELDS, actType)
    val showSecondaryUnits = uiConfig.isVisibleOnScreen(AppFeatureKey.INV_SECONDARY_UNITS, actType)

    var editingItem by remember { mutableStateOf<ItemEntity?>(null) }
    var showSearchScanner by remember { mutableStateOf(false) }
    var showEditBarcodeScanner by remember { mutableStateOf(false) }
    var showStocktakingDialog by remember { mutableStateOf(false) }
    var showReorderDialog by remember { mutableStateOf(false) }

    val guardMutation: (() -> Unit) -> Unit = { action ->
        if (isReadOnly) onShowSubscriptionExpired() else action()
    }

    LaunchedEffect(pendingSectionAction) {
        when (pendingSectionAction) {
            "INV_STOCKTAKING" -> {
                guardMutation { showStocktakingDialog = true }
                onConsumeSectionAction()
            }
            "INV_REORDER" -> {
                showReorderDialog = true
                onConsumeSectionAction()
            }
            "INV_SCAN_SEARCH" -> {
                showSearchScanner = true
                onConsumeSectionAction()
            }
        }
    }

    Scaffold(
        floatingActionButton = {
            if (isAdmin) {
                FloatingActionButton(
                    onClick = {
                        guardMutation {
                            editingItem = ItemEntity(
                                activityId = activity.id,
                                name = "",
                                unit = labels.defaultUnit
                            )
                        }
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("add_item_fab")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "إضافة ${labels.itemSingular}")
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                CompactDateSearchPanel(
                    visible = showSearchBar,
                    period = ReportPeriod.ALL,
                    customDateMillis = todayMillis,
                    onPeriodChange = {},
                    onCustomDateSelect = {},
                    searchQuery = searchQuery,
                    onSearchChange = onSearchChange,
                    searchPlaceholder = if (actType == ActivityType.PHARMACY) "بحث بالاسم، المادة الفعالة، أو الباركود..." else "بحث بالاسم أو الباركود...",
                    showDateFilters = false,
                    testTagPrefix = "inventory"
                )
                if (showSearchBar) {
                    OutlinedButton(
                        onClick = { showSearchScanner = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .heightIn(min = 48.dp)
                    ) {
                        Text("مسح الباركود بالكاميرا للبحث")
                    }
                }

                if (isAdmin && (showQuickTools || showPdfTools)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (showQuickTools) {
                            AssistChip(
                                onClick = { guardMutation { showStocktakingDialog = true } },
                                label = { Text("جرد سريع") },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                            AssistChip(
                                onClick = { showReorderDialog = true },
                                label = { Text("طلبات الشراء (${lowStockItems.size})") },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                        if (showPdfTools) {
                            AssistChip(
                                onClick = onExportBarcodeLabelsPdf,
                                label = { Text("ملصقات الباركود PDF") },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                            if (showExpiryFields || expiringItems.isNotEmpty()) {
                                AssistChip(
                                    onClick = onExportExpiringPdf,
                                    label = { Text("تقرير الصلاحية PDF (${expiringItems.size})") },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                }

                val filterChips = buildList {
                    add("ALL" to s.modeAll)
                    add("FAVORITE" to "المفضلة")
                    add("LOW_STOCK" to "مخزون منخفض")
                    if (showExpiryFields || expiringItems.isNotEmpty() || filterMode == "EXPIRING") {
                        add("EXPIRING" to "قارب على الانتهاء (${expiringItems.size})")
                    }
                    if (labels.supportsServices) {
                        add("SERVICE" to "الخدمات / الرسوم")
                    }
                }
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(filterChips, key = { it.first }) { (key, title) ->
                        FilterChip(
                            selected = filterMode == key,
                            onClick = { onFilterChange(key) },
                            label = { Text(title, maxLines = 1) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
            }

            if (itemsList.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Default.Inventory2,
                        title = "لا توجد أصناف مطابقة",
                        subtitle = "اضغط + لإضافة ${labels.itemSingular} أو استورد ملف Excel من القائمة ⋮",
                        showIcon = false
                    )
                }
            } else {
                item {
                    StatementLedgerHeader(
                        col1Date = "الكود",
                        col2Statement = "الصنف والبيان",
                        col3Movement = "السعر",
                        col4Balance = "المخزون"
                    )
                }
                itemsIndexed(itemsList, key = { _, item -> item.id }) { index, item ->
                    val isLow = !item.isService && item.stockQuantity <= item.minStockAlert
                    val subtitleParts = buildList {
                        if (actType == ActivityType.PHARMACY && item.scientificName.isNotBlank()) {
                            add("المادة: ${item.scientificName}")
                        }
                        if (showCostWholesale && item.wholesalePrice > 0) {
                            add("جملة: ${MoneyMath.formatPlainNumber(item.wholesalePrice)}")
                        }
                        if (isAdmin && showCostWholesale && item.purchasePrice > 0) {
                            add("تكلفة: ${MoneyMath.formatPlainNumber(item.purchasePrice)}")
                        }
                        if (showSecondaryUnits && item.secondaryUnit.isNotBlank() && item.unitConversionFactor > 1.0) {
                            add("1 ${item.secondaryUnit}=${MoneyMath.formatQty(item.unitConversionFactor)} ${item.unit}")
                        }
                        if (showExpiryFields && (item.batchNumber.isNotBlank() || item.expiryDate != null)) {
                            val exp = item.expiryDate
                            val daysLeft = if (exp != null) ((exp - todayMillis) / 86_400_000L).toInt() else Int.MAX_VALUE
                            val expTxt = when {
                                exp == null -> "تشغيلة ${item.batchNumber}"
                                daysLeft < 0 -> "منتهي (${-daysLeft} يوم)"
                                daysLeft == 0 -> "ينتهي اليوم"
                                daysLeft <= expiryAlertDays -> "صلاحية: $daysLeft يوم"
                                else -> "انتهاء: ${MoneyMath.formatDate(exp)}"
                            }
                            add(expTxt)
                        }
                    }.joinToString(" • ")

                    val rowBg = when {
                        isLow -> semantic.debtRedContainer.copy(alpha = 0.14f)
                        index % 2 == 1 -> semantic.subtleSurface.copy(alpha = 0.55f)
                        else -> MaterialTheme.colorScheme.surface
                    }

                    StatementLedgerRow(
                        dateText = item.barcode.ifBlank { "#${item.id}" },
                        docTag = if (item.isFavorite) "مفضلة" else null,
                        statementTitle = item.name,
                        statementSubtitle = subtitleParts.ifBlank { null },
                        movementText = MoneyMath.formatMoney(item.sellingPrice, currency),
                        movementColor = MaterialTheme.colorScheme.primary,
                        balanceText = if (item.isService) "خدمة" else "${MoneyMath.formatQty(item.stockQuantity)} ${item.unit}",
                        balanceColor = when {
                            item.isService -> MaterialTheme.colorScheme.secondary
                            isLow -> semantic.debtRed
                            else -> semantic.profitGreen
                        },
                        rowBackground = rowBg,
                        testTag = "inventory_row_${item.id}",
                        onRowClick = if (isAdmin) ({ guardMutation { editingItem = item } }) else ({ guardMutation { onQuickAddToPos(item) } }),
                        actions = buildList {
                            add(
                                OverflowMenuAction("إضافة لنقطة البيع", Icons.Default.AddShoppingCart) {
                                    guardMutation { onQuickAddToPos(item) }
                                }
                            )
                            add(
                                OverflowMenuAction(
                                    if (item.isFavorite) "إزالة من المفضلة" else "تثبيت في المفضلة",
                                    if (item.isFavorite) Icons.Default.Star else Icons.Default.StarBorder
                                ) {
                                    guardMutation { onToggleFavorite(item) }
                                }
                            )
                            if (isAdmin) {
                                add(
                                    OverflowMenuAction("تعديل الصنف", Icons.Default.Edit) {
                                        guardMutation { editingItem = item }
                                    }
                                )
                            }
                        }
                    )
                }
                item { LoadMoreFooter(itemsList.size, onLoadMore) }
            }
        }
    }

    editingItem?.let { item ->
        var name by remember { mutableStateOf(item.name) }
        var scientificName by remember { mutableStateOf(item.scientificName) }
        var barcode by remember { mutableStateOf(item.barcode) }
        var unit by remember { mutableStateOf(item.unit) }
        var buyStr by remember { mutableStateOf(MoneyMath.formatPlainNumber(item.purchasePrice).replace(",", "")) }
        var sellStr by remember { mutableStateOf(MoneyMath.formatPlainNumber(item.sellingPrice).replace(",", "")) }
        var wholesaleStr by remember { mutableStateOf(if (item.wholesalePrice > 0) MoneyMath.formatPlainNumber(item.wholesalePrice).replace(",", "") else "") }
        var secondaryUnit by remember { mutableStateOf(item.secondaryUnit) }
        var factorStr by remember { mutableStateOf(if (item.unitConversionFactor > 1.0) MoneyMath.formatQty(item.unitConversionFactor).replace(",", "") else "") }
        var qtyStr by remember { mutableStateOf(MoneyMath.formatQty(item.stockQuantity).replace(",", "")) }
        var minStr by remember { mutableStateOf(MoneyMath.formatQty(item.minStockAlert).replace(",", "")) }
        var isService by remember { mutableStateOf(item.isService) }
        var isFavorite by remember { mutableStateOf(item.isFavorite) }
        var trackExpiry by remember { mutableStateOf(labels.supportsExpiry || item.expiryDate != null || item.batchNumber.isNotBlank()) }
        var batch by remember { mutableStateOf(item.batchNumber) }
        var expiryStr by remember { mutableStateOf(item.expiryDate?.let { MoneyMath.formatDate(it) } ?: "") }

        AlertDialog(
            onDismissRequest = { editingItem = null },
            title = { Text(if (item.id == 0L) "إضافة ${labels.itemSingular}" else "تعديل ${item.name}") },
            text = {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 430.dp),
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
                    if (actType == ActivityType.PHARMACY) {
                        item {
                            OutlinedTextField(
                                value = scientificName,
                                onValueChange = { scientificName = it },
                                label = { Text("الاسم العلمي / المادة الفعالة") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedTextField(
                                value = barcode,
                                onValueChange = { barcode = it },
                                label = { Text("الباركود / الكود") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { showEditBarcodeScanner = true },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Default.QrCodeScanner, contentDescription = "مسح الباركود")
                            }
                        }
                        if (showEditBarcodeScanner) {
                            BarcodeScannerDialog(
                                title = "تعبئة باركود الصنف",
                                onBarcodeDetected = { code ->
                                    barcode = code
                                    showEditBarcodeScanner = false
                                },
                                onDismiss = { showEditBarcodeScanner = false }
                            )
                        }
                    }
                    item {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            labels.unitOptions.forEach { u ->
                                FilterChip(
                                    selected = unit == u,
                                    onClick = { unit = u },
                                    label = { Text(u) }
                                )
                            }
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = buyStr,
                                onValueChange = { buyStr = it },
                                label = { Text("سعر الشراء") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = sellStr,
                                onValueChange = { sellStr = it },
                                label = { Text("سعر البيع") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    if (showCostWholesale) {
                        item {
                            OutlinedTextField(
                                value = wholesaleStr,
                                onValueChange = { wholesaleStr = it },
                                label = { Text("سعر الجملة (اختياري)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    if (!isService) {
                        if (showSecondaryUnits) {
                            item {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = secondaryUnit,
                                        onValueChange = { secondaryUnit = it },
                                        label = { Text("وحدة كبرى (كرتون)") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = factorStr,
                                        onValueChange = { factorStr = it },
                                        label = { Text("عدد الوحدات") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = qtyStr,
                                    onValueChange = { qtyStr = it },
                                    label = { Text("الكمية") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = minStr,
                                    onValueChange = { minStr = it },
                                    label = { Text("حد التنبيه") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = isFavorite, onCheckedChange = { isFavorite = it })
                            Text("تثبيت في مفضلة نقطة البيع")
                        }
                    }
                    if (labels.supportsServices) {
                        item {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = isService, onCheckedChange = { isService = it })
                                Text("بند خدمة / رسوم (بدون خصم مخزون)")
                            }
                        }
                    }
                    if (!isService && !labels.supportsExpiry && showExpiryFields) {
                        item {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = trackExpiry, onCheckedChange = { trackExpiry = it })
                                Text("تتبع تاريخ الصلاحية ورقم التشغيلة")
                            }
                        }
                    }
                    if (!isService && showExpiryFields && (labels.supportsExpiry || trackExpiry)) {
                        item {
                            OutlinedTextField(
                                value = batch,
                                onValueChange = { batch = it },
                                label = { Text("رقم التشغيلة") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        item {
                            OutlinedTextField(
                                value = expiryStr,
                                onValueChange = { expiryStr = it },
                                label = { Text("تاريخ الانتهاء (YYYY-MM-DD)") },
                                placeholder = { Text("2027-06-30") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsedFactor = (factorStr.toDoubleOrNull() ?: 1.0).coerceAtLeast(1.0)
                        onSaveItem(
                            item.copy(
                                name = name.trim(),
                                scientificName = scientificName.trim(),
                                barcode = barcode.trim(),
                                unit = unit.ifBlank { labels.defaultUnit },
                                purchasePrice = MoneyMath.round2(kotlin.math.abs(buyStr.toDoubleOrNull() ?: 0.0)),
                                sellingPrice = MoneyMath.round2(kotlin.math.abs(sellStr.toDoubleOrNull() ?: 0.0)),
                                wholesalePrice = MoneyMath.round2(kotlin.math.abs(wholesaleStr.toDoubleOrNull() ?: 0.0)),
                                secondaryUnit = secondaryUnit.trim(),
                                unitConversionFactor = if (secondaryUnit.trim().isNotEmpty()) parsedFactor else 1.0,
                                stockQuantity = if (isService) 0.0 else MoneyMath.round3((qtyStr.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)),
                                minStockAlert = if (isService) 0.0 else MoneyMath.round3((minStr.toDoubleOrNull() ?: 5.0).coerceAtLeast(0.0)),
                                isService = isService,
                                isFavorite = isFavorite,
                                batchNumber = if (isService) "" else batch.trim(),
                                expiryDate = if (isService) null else MoneyMath.parseDateOrNull(expiryStr)
                            )
                        )
                        editingItem = null
                    },
                    enabled = name.trim().isNotEmpty(),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text(s.save) }
            },
            dismissButton = {
                OutlinedButton(onClick = { editingItem = null }, modifier = Modifier.heightIn(min = 48.dp)) { Text(s.cancel) }
            }
        )
    }

    if (showSearchScanner) {
        BarcodeScannerDialog(
            title = "البحث عن صنف بالباركود",
            onBarcodeDetected = { code ->
                showSearchScanner = false
                onSearchChange(code)
            },
            onDismiss = { showSearchScanner = false }
        )
    }

    if (showStocktakingDialog) {
        StocktakingDialog(
            items = itemsList,
            onSubmitStocktaking = onSubmitStocktaking,
            onDismiss = { showStocktakingDialog = false }
        )
    }

    if (showReorderDialog) {
        AutoReorderDialog(
            activity = activity,
            lowStockItems = lowStockItems,
            onExportPdf = {
                showReorderDialog = false
                onExportReorderPdf()
            },
            onDismiss = { showReorderDialog = false }
        )
    }
}
