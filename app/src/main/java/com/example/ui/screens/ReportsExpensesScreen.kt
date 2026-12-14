package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.LockClock
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.AccountEntity
import com.example.data.local.ActivityProfileEntity
import com.example.data.local.AuditLogEntity
import com.example.data.local.CurrencyEntity
import com.example.data.local.ExpenseCategoryStat
import com.example.data.local.ExpenseEntity
import com.example.data.local.ItemEntity
import com.example.data.local.MessageChannel
import com.example.data.local.MessageTemplateEntity
import com.example.data.local.OwnerDrawingEntity
import com.example.data.local.PartyType
import com.example.data.local.RecurringExpenseEntity
import com.example.data.local.ShiftClosingEntity
import com.example.data.local.TemplateMode
import com.example.data.local.TopSellingItemStat
import com.example.data.repository.ActivitySummaryRow
import com.example.data.repository.FinancialStatementsBundle
import com.example.data.repository.InventoryValuationSummary
import com.example.data.repository.ProfitLossSummary
import com.example.domain.ActivityType
import com.example.domain.ActivityUiConfig
import com.example.domain.AppFeatureKey
import com.example.domain.LocalTajerStrings
import com.example.domain.MoneyMath
import com.example.domain.TajerStrings
import com.example.domain.branding
import com.example.domain.labels
import androidx.compose.foundation.lazy.itemsIndexed
import com.example.ui.ReportPeriod
import com.example.ui.components.CompactDateSearchPanel
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LoadMoreFooter
import com.example.ui.components.OverflowMenuAction
import com.example.ui.components.OverflowMenuButton
import com.example.ui.components.StatementLedgerHeader
import com.example.ui.components.StatementLedgerRow
import com.example.ui.components.TajerCard
import com.example.ui.theme.LocalTajerColors
import com.example.ui.theme.tabularNumbers
import com.example.ui.theme.visualSet
import com.example.util.MessagingHelper

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExpensesScreen(
    activity: ActivityProfileEntity,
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
    activeCurrencies: List<CurrencyEntity> = emptyList(),
    searchQuery: String,
    selectedCategory: String,
    expenses: List<ExpenseEntity>,
    recurringExpenses: List<RecurringExpenseEntity>,
    ownerDrawings: List<OwnerDrawingEntity>,
    onSearchChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onLoadMore: () -> Unit,
    onAddExpense: (String, String, Double, String, String, Double) -> Unit,
    onDeleteExpense: (Long) -> Unit,
    onAddRecurring: (String, String, Double) -> Unit,
    onLogRecurringNow: (RecurringExpenseEntity) -> Unit,
    onDeleteRecurring: (Long) -> Unit,
    onAddOwnerDrawing: (String, Double, String, String, Double) -> Unit,
    isReadOnly: Boolean = false,
    onShowSubscriptionExpired: () -> Unit = {}
) {
    val context = LocalContext.current
    val currency = activity.currencySymbol
    val semantic = LocalTajerColors.current
    val s = LocalTajerStrings.current
    val categories = listOf("ALL", "إيجار", "رواتب", "كهرباء ومياه", "نقل وتوصيل", "صيانة", "أخرى")

    val guardMutation: (() -> Unit) -> Unit = { action ->
        if (isReadOnly) onShowSubscriptionExpired() else action()
    }

    var subTab by remember { mutableStateOf(0) } // 0 = Expenses + Recurring, 1 = Owner Drawings
    var showAddDialog by remember { mutableStateOf(false) }
    var showAddRecurringDialog by remember { mutableStateOf(false) }
    var showAddDrawingDialog by remember { mutableStateOf(false) }

    androidx.compose.runtime.LaunchedEffect(pendingSectionAction) {
        when (pendingSectionAction) {
            "EXP_OPEN_ADD" -> {
                subTab = 0
                guardMutation { showAddDialog = true }
                onConsumeSectionAction()
            }
            "EXP_LIST_TAB" -> {
                subTab = 0
                onConsumeSectionAction()
            }
        }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    guardMutation {
                        if (subTab == 0) showAddDialog = true else showAddDrawingDialog = true
                    }
                },
                containerColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag("add_expense_fab")
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = if (subTab == 0) "إضافة مصروف" else "تسجيل سحب شخصي"
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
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
                ) { Text("المصروفات التشغيلية", maxLines = 2) }
                SegmentedButton(
                    selected = subTab == 1,
                    onClick = { subTab = 1 },
                    shape = SegmentedButtonDefaults.itemShape(1, 2),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("مسحوبات المالك (${ownerDrawings.size})", maxLines = 2) }
            }

            if (subTab == 0) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 88.dp),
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
                            searchPlaceholder = "بحث في المصروفات...",
                            showDateFilters = true,
                            testTagPrefix = "expenses"
                        )

                        TajerCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("المصروفات المتكررة (نقرة واحدة)", style = MaterialTheme.typography.titleSmall)
                                AssistChip(
                                    onClick = { guardMutation { showAddRecurringDialog = true } },
                                    label = { Text("+ قالب") }
                                )
                            }
                            if (recurringExpenses.isEmpty()) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "أضف قوالب للإيجار أو الرواتب لتسجيلها كل شهر بنقرة واحدة.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                Spacer(Modifier.height(8.dp))
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(recurringExpenses, key = { it.id }) { rec ->
                                        TajerCard(modifier = Modifier.width(210.dp)) {
                                            Text(rec.description, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                                            Text(
                                                "${rec.category} • ${MoneyMath.formatMoney(rec.amount, currency)}",
                                                style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                                                color = semantic.debtRed
                                            )
                                            Spacer(Modifier.height(6.dp))
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Button(
                                                    onClick = { guardMutation { onLogRecurringNow(rec) } },
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                    modifier = Modifier.heightIn(min = 40.dp)
                                                ) {
                                                    Text("تسجيل الآن", style = MaterialTheme.typography.labelSmall)
                                                }
                                                OutlinedButton(
                                                    onClick = { guardMutation { onDeleteRecurring(rec.id) } },
                                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                    modifier = Modifier.heightIn(min = 40.dp)
                                                ) {
                                                    Text("حذف", style = MaterialTheme.typography.labelSmall, color = semantic.debtRed)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(categories, key = { it }) { cat ->
                                FilterChip(
                                    selected = selectedCategory == cat,
                                    onClick = { onCategoryChange(cat) },
                                    label = { Text(if (cat == "ALL") "الكل" else cat, maxLines = 1) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }
                    }

                    if (expenses.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Default.Payments,
                                title = "لا توجد مصروفات مسجلة",
                                subtitle = "اضغط + لتسجيل مصروف تشغيلي جديد",
                                showIcon = false
                            )
                        }
                    } else {
                        item {
                            StatementLedgerHeader(
                                col1Date = "التاريخ",
                                col2Statement = "البيان",
                                col3Movement = "التصنيف",
                                col4Balance = "المبلغ"
                            )
                        }
                        itemsIndexed(expenses, key = { _, exp -> exp.id }) { index, exp ->
                            val subTxt = buildList {
                                if (exp.currencySymbol.isNotBlank() &&
                                    !exp.currencySymbol.equals(currency, ignoreCase = true) &&
                                    exp.foreignAmount > 0.0
                                ) {
                                    add("${MoneyMath.formatMoney(exp.foreignAmount, exp.currencySymbol)} @ ${MoneyMath.formatRate(exp.exchangeRateToBase)}")
                                }
                                if (exp.attachmentUri.isNotBlank()) add("مرفق إيصال")
                            }.joinToString(" • ")

                            StatementLedgerRow(
                                dateText = MoneyMath.formatDate(exp.incurredAt),
                                statementTitle = exp.description,
                                statementSubtitle = subTxt.ifBlank { null },
                                movementText = exp.category,
                                movementColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                balanceText = "-${MoneyMath.formatMoney(exp.amount, currency)}",
                                balanceColor = semantic.debtRed,
                                rowBackground = if (index % 2 == 1) semantic.subtleSurface.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surface,
                                testTag = "expense_row_${exp.id}",
                                actions = buildList {
                                    if (exp.attachmentUri.isNotBlank()) {
                                        add(
                                            OverflowMenuAction("عرض صورة الإيصال", Icons.Default.AttachFile) {
                                                runCatching {
                                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(exp.attachmentUri)).apply {
                                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                                    }
                                                    context.startActivity(intent)
                                                }
                                            }
                                        )
                                    }
                                    add(
                                        OverflowMenuAction("حذف المصروف", Icons.Default.Delete, isDestructive = true) {
                                            guardMutation { onDeleteExpense(exp.id) }
                                        }
                                    )
                                }
                            )
                        }
                        item { LoadMoreFooter(expenses.size, onLoadMore) }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (ownerDrawings.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Default.AccountBalanceWallet,
                                title = "لا توجد مسحوبات شخصية مسجلة",
                                subtitle = "فصل مسحوبات المالك والشركاء عن مصروفات النشاط يحافظ على دقة صافي الربح.",
                                showIcon = false
                            )
                        }
                    } else {
                        item {
                            StatementLedgerHeader(
                                col1Date = "التاريخ",
                                col2Statement = "البيان / الشريك",
                                col3Movement = "النوع",
                                col4Balance = "المبلغ"
                            )
                        }
                        itemsIndexed(ownerDrawings, key = { _, draw -> draw.id }) { index, draw ->
                            val subTxt = buildList {
                                if (draw.notes.isNotBlank()) add(draw.notes)
                                if (draw.currencySymbol.isNotBlank() &&
                                    !draw.currencySymbol.equals(currency, ignoreCase = true) &&
                                    draw.foreignAmount > 0.0
                                ) {
                                    add("${MoneyMath.formatMoney(draw.foreignAmount, draw.currencySymbol)} @ ${MoneyMath.formatRate(draw.exchangeRateToBase)}")
                                }
                            }.joinToString(" • ")

                            StatementLedgerRow(
                                dateText = MoneyMath.formatDate(draw.drawnAt),
                                statementTitle = draw.partnerName,
                                statementSubtitle = subTxt.ifBlank { null },
                                movementText = "مسحوبات",
                                movementColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                balanceText = "-${MoneyMath.formatMoney(draw.amount, currency)}",
                                balanceColor = semantic.debtRed,
                                rowBackground = if (index % 2 == 1) semantic.subtleSurface.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surface,
                                testTag = "drawing_row_${draw.id}"
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var category by remember { mutableStateOf("كهرباء ومياه") }
        var desc by remember { mutableStateOf("") }
        var amountStr by remember { mutableStateOf("") }
        var attachmentUri by remember { mutableStateOf("") }
        val selectableCurrencies = remember(activeCurrencies, currency) {
            val active = activeCurrencies.filter { it.isActive }
            if (active.isEmpty()) listOf(
                CurrencyEntity(activityId = activity.id, code = "BASE", symbol = currency, nameAr = currency, nameEn = currency, rateToBase = 1.0, isBase = true)
            ) else active
        }
        var selectedCurrency by remember { mutableStateOf(currency) }
        var rateStr by remember { mutableStateOf("1") }
        val isForeign = !selectedCurrency.equals(currency, ignoreCase = true)
        val parsedRate = (rateStr.toDoubleOrNull() ?: 1.0).coerceAtLeast(0.0001)
        val parsedAmt = amountStr.toDoubleOrNull() ?: 0.0
        val baseEquiv = if (isForeign) MoneyMath.convertForeignToBase(parsedAmt, parsedRate) else MoneyMath.round2(parsedAmt)

        val pickReceiptLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.PickVisualMedia()
        ) { uri ->
            if (uri != null) {
                runCatching {
                    context.contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                }
                attachmentUri = uri.toString()
            }
        }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("تسجيل مصروف جديد") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        categories.drop(1).forEach { cat ->
                            FilterChip(
                                selected = category == cat,
                                onClick = { category = cat },
                                label = { Text(cat) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it },
                        label = { Text("البيان / الوصف") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (selectableCurrencies.size > 1) {
                        Text(s.collectionCurrency, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            selectableCurrencies.forEach { c ->
                                FilterChip(
                                    selected = selectedCurrency.equals(c.symbol, ignoreCase = true),
                                    onClick = {
                                        selectedCurrency = c.symbol
                                        rateStr = MoneyMath.formatRate(if (c.isBase) 1.0 else c.rateToBase).replace(",", "")
                                    },
                                    label = { Text(c.symbol) },
                                    modifier = Modifier.heightIn(min = 44.dp).testTag("expense_currency_${c.symbol}")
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
                            label = { Text("${s.exchangeRateLabel} ? $currency)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (parsedAmt > 0.0) {
                            Text(
                                "${s.baseEquivalent}: ${MoneyMath.formatMoney(baseEquiv, currency)}",
                                style = MaterialTheme.typography.labelMedium.tabularNumbers(),
                                color = semantic.infoBlue,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            pickReceiptLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.AttachFile, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(if (attachmentUri.isBlank()) "إرفاق صورة فاتورة (اختياري)" else "تم إرفاق صورة ✓ (اضغط للتغيير)")
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddExpense(
                            category,
                            desc,
                            parsedAmt,
                            attachmentUri,
                            selectedCurrency,
                            if (isForeign) parsedRate else 1.0
                        )
                        showAddDialog = false
                    },
                    enabled = parsedAmt > 0.0 && (!isForeign || parsedRate > 0.0),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text(s.save) }
            },
            dismissButton = {
                OutlinedButton(onClick = { showAddDialog = false }) { Text(s.cancel) }
            }
        )
    }

    if (showAddRecurringDialog) {
        var category by remember { mutableStateOf("إيجار") }
        var desc by remember { mutableStateOf("") }
        var amountStr by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddRecurringDialog = false },
            title = { Text("إضافة قالب مصروف متكرر") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        categories.drop(1).forEach { cat ->
                            FilterChip(
                                selected = category == cat,
                                onClick = { category = cat },
                                label = { Text(cat) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it },
                        label = { Text("البيان (مثلاً: إيجار المحل)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = amountStr,
                        onValueChange = { amountStr = it },
                        label = { Text("المبلغ ($currency) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddRecurring(category, desc, amountStr.toDoubleOrNull() ?: 0.0)
                        showAddRecurringDialog = false
                    },
                    enabled = (amountStr.toDoubleOrNull() ?: 0.0) > 0.0,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("حفظ القالب") }
            },
            dismissButton = {
                OutlinedButton(onClick = { showAddRecurringDialog = false }) { Text("إلغاء") }
            }
        )
    }

    if (showAddDrawingDialog) {
        var partnerName by remember { mutableStateOf("المالك") }
        var amountStr by remember { mutableStateOf("") }
        var notes by remember { mutableStateOf("") }
        val selectableCurrencies = remember(activeCurrencies, currency) {
            val active = activeCurrencies.filter { it.isActive }
            if (active.isEmpty()) listOf(
                CurrencyEntity(activityId = activity.id, code = "BASE", symbol = currency, nameAr = currency, nameEn = currency, rateToBase = 1.0, isBase = true)
            ) else active
        }
        var selectedCurrency by remember { mutableStateOf(currency) }
        var rateStr by remember { mutableStateOf("1") }
        val isForeign = !selectedCurrency.equals(currency, ignoreCase = true)
        val parsedRate = (rateStr.toDoubleOrNull() ?: 1.0).coerceAtLeast(0.0001)
        val parsedAmt = amountStr.toDoubleOrNull() ?: 0.0
        val baseEquiv = if (isForeign) MoneyMath.convertForeignToBase(parsedAmt, parsedRate) else MoneyMath.round2(parsedAmt)

        AlertDialog(
            onDismissRequest = { showAddDrawingDialog = false },
            title = { Text("تسجيل مسحوبات المالك / الشركاء") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "تُخصم من رصيد الصندوق النقدي ولا تؤثر على صافي الربح التشغيلي.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = partnerName,
                        onValueChange = { partnerName = it },
                        label = { Text("اسم المالك / الشريك *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (selectableCurrencies.size > 1) {
                        Text(s.collectionCurrency, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            selectableCurrencies.forEach { c ->
                                FilterChip(
                                    selected = selectedCurrency.equals(c.symbol, ignoreCase = true),
                                    onClick = {
                                        selectedCurrency = c.symbol
                                        rateStr = MoneyMath.formatRate(if (c.isBase) 1.0 else c.rateToBase).replace(",", "")
                                    },
                                    label = { Text(c.symbol) },
                                    modifier = Modifier.heightIn(min = 44.dp).testTag("drawing_currency_${c.symbol}")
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
                            label = { Text("${s.exchangeRateLabel} ? $currency)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (parsedAmt > 0.0) {
                            Text(
                                "${s.baseEquivalent}: ${MoneyMath.formatMoney(baseEquiv, currency)}",
                                style = MaterialTheme.typography.labelMedium.tabularNumbers(),
                                color = semantic.infoBlue,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("ملاحظات") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddOwnerDrawing(
                            partnerName,
                            parsedAmt,
                            notes,
                            selectedCurrency,
                            if (isForeign) parsedRate else 1.0
                        )
                        showAddDrawingDialog = false
                    },
                    enabled = partnerName.trim().isNotEmpty() && parsedAmt > 0.0 && (!isForeign || parsedRate > 0.0),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text(s.save) }
            },
            dismissButton = {
                OutlinedButton(onClick = { showAddDrawingDialog = false }) { Text(s.cancel) }
            }
        )
    }
}

private enum class ReportFocus(val labelAr: String) {
    ALL("كل التقارير"),
    STATEMENTS("القوائم والميزان"),
    PROFIT("الأرباح والمصروفات"),
    ACCOUNTS("العملاء والموردون"),
    INVENTORY("البضاعة والصلاحية"),
    CASH_AUDIT("الصندوق والعملات");

    fun localizedLabel(s: TajerStrings): String = when (this) {
        ALL -> s.modeAll
        STATEMENTS -> s.financialStatements
        PROFIT -> s.reportMainSummary
        ACCOUNTS -> s.reportBalancesInstallments
        INVENTORY -> s.reportInventoryExpiry
        CASH_AUDIT -> s.reportCashAudit
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReportsScreen(
    activity: ActivityProfileEntity,
    uiConfig: ActivityUiConfig = ActivityUiConfig(),
    multiActivityEnabled: Boolean,
    showSearchBar: Boolean = false,
    period: ReportPeriod,
    customDateMillis: Long = MoneyMath.startOfTodayMillis(),
    customFromMillis: Long = MoneyMath.startOfMonthMillis(),
    customToMillis: Long = MoneyMath.startOfTodayMillis(),
    onCustomDateSelect: (Long) -> Unit = {},
    onCustomRangeSelect: (Long, Long) -> Unit = { _, _ -> },
    profitLoss: ProfitLossSummary,
    lastMonthSummary: ProfitLossSummary,
    expensesByCategory: List<ExpenseCategoryStat> = emptyList(),
    inventoryValuation: InventoryValuationSummary = InventoryValuationSummary(),
    financialStatements: FinancialStatementsBundle = FinancialStatementsBundle(),
    topItems: List<TopSellingItemStat>,
    expiringItems: List<ItemEntity>,
    expiringSubscriptions: List<AccountEntity> = emptyList(),
    accounts: List<AccountEntity>,
    shiftClosings: List<ShiftClosingEntity>,
    auditLogs: List<AuditLogEntity>,
    allActivitiesSummary: List<ActivitySummaryRow>,
    accountProgressMap: Map<Long, MoneyMath.AccountPaymentProgress> = emptyMap(),
    thresholdPercent: Double = 50.0,
    expiryAlertDays: Int = 90,
    defaultTemplate: MessageTemplateEntity? = null,
    onSendDirectMessage: (AccountEntity, String, String, String) -> Unit = { _, _, _, _ -> },
    onExportBalancesPdf: (String) -> Unit = {},
    onExportExpiringPdf: () -> Unit = {},
    onExportComprehensivePdf: () -> Unit = {},
    onExportFinancialStatementsPdf: () -> Unit = {},
    onRemindBelowThreshold: () -> Unit = {},
    onUpdateOrgProfile: (String, String, String, String, String, String) -> Unit = { _, _, _, _, _, _ -> },
    isReadOnly: Boolean = false,
    onShowSubscriptionExpired: () -> Unit = {},
    onPeriodChange: (ReportPeriod) -> Unit
) {
    val context = LocalContext.current
    val actType = ActivityType.fromCode(activity.activityType)
    val labels = actType.labels()
    val branding = remember(actType) { actType.branding() }
    val visuals = actType.visualSet()
    val currency = activity.currencySymbol
    val semantic = LocalTajerColors.current
    val s = LocalTajerStrings.current
    val tplBody = defaultTemplate?.body ?: labels.defaultTemplateBody
    val tplMode = defaultTemplate?.mode ?: TemplateMode.VARIABLE

    val showPl = uiConfig.isVisibleOnScreen(AppFeatureKey.REP_PROFIT_LOSS, actType)
    val showBalancesAndInstallments = uiConfig.isVisibleOnScreen(AppFeatureKey.REP_BALANCES_INSTALLMENTS, actType)
    val showCashAndShifts = uiConfig.isVisibleOnScreen(AppFeatureKey.REP_CASH_SHIFTS, actType)
    val showAuditLog = uiConfig.isVisibleOnScreen(AppFeatureKey.REP_AUDIT_LOG, actType)
    val showExpirySection = uiConfig.isEnabledAnywhere(AppFeatureKey.DASH_EXPIRY_RADAR, actType)

    var focus by remember { mutableStateOf(ReportFocus.ALL) }
    var showEditOrgDialog by remember { mutableStateOf(false) }

    var expandPl by remember { mutableStateOf(true) }
    var expandTrialBalance by remember { mutableStateOf(true) }
    var expandIncomeStmt by remember { mutableStateOf(true) }
    var expandBalanceSheet by remember { mutableStateOf(true) }
    var expandCashFlow by remember { mutableStateOf(false) }
    var expandEquityChanges by remember { mutableStateOf(false) }
    var expandJournalLedger by remember { mutableStateOf(false) }
    var expandExpensesCat by remember { mutableStateOf(true) }
    var expandBalances by remember { mutableStateOf(true) }
    var expandInstallments by remember { mutableStateOf(true) }
    var expandDrawer by remember { mutableStateOf(true) }
    var expandInventoryVal by remember { mutableStateOf(true) }
    var expandSmart by remember { mutableStateOf(true) }
    var expandShifts by remember { mutableStateOf(false) }
    var expandMulti by remember { mutableStateOf(false) }
    var expandAudit by remember { mutableStateOf(false) }

    val customerDebtors = remember(accounts) {
        accounts.filter { it.partyType == PartyType.CUSTOMER && it.balance > 0.005 }.sortedByDescending { it.balance }
    }
    val supplierCreditors = remember(accounts) {
        accounts.filter { it.partyType == PartyType.SUPPLIER && it.balance > 0.005 }.sortedByDescending { it.balance }
    }
    val totalReceivables = MoneyMath.round2(customerDebtors.sumOf { it.balance })
    val totalPayables = MoneyMath.round2(supplierCreditors.sumOf { it.balance })
    val belowStudents = remember(accounts, accountProgressMap) {
        accounts.filter { it.partyType == PartyType.CUSTOMER && (accountProgressMap[it.id]?.isBelowThreshold == true) }
            .sortedByDescending { it.balance }
    }

    val totalOutflow = MoneyMath.round2(profitLoss.cogsTotal + profitLoss.expensesTotal + profitLoss.spoilageTotal)
    val totalLiquidity = MoneyMath.round2(profitLoss.cashDrawerBalance + profitLoss.cardBankBalance)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Top toggleable Date Filter bar (controlled by 🔍 icon in TopAppBar)
        item {
            CompactDateSearchPanel(
                visible = showSearchBar,
                period = period,
                customDateMillis = customDateMillis,
                customFromMillis = customFromMillis,
                customToMillis = customToMillis,
                onPeriodChange = onPeriodChange,
                onCustomDateSelect = onCustomDateSelect,
                onCustomRangeSelect = onCustomRangeSelect,
                searchQuery = null,
                onSearchChange = null,
                showDateFilters = true,
                testTagPrefix = "reports"
            )
        }

        // 0. Organization Identity & Quick 1-Tap Comprehensive Report Export
        item {
            val activePeriodBadge = when (period) {
                ReportPeriod.SPECIFIC_DATE -> MoneyMath.formatDate(customDateMillis)
                ReportPeriod.CUSTOM_RANGE ->
                    "${MoneyMath.formatDate(minOf(customFromMillis, customToMillis))} - ${MoneyMath.formatDate(maxOf(customFromMillis, customToMillis))}"
                else -> period.localizedLabel(s)
            }
            TajerCard {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.linearGradient(listOf(visuals.gradientStart, visuals.gradientEnd)))
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "${branding.comprehensiveReportTitle} ($activePeriodBadge)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                "${activity.businessName} • ${branding.badgeTag}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.88f)
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                if (isReadOnly) onShowSubscriptionExpired() else showEditOrgDialog = true
                            },
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Color.White.copy(alpha = 0.16f),
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.heightIn(min = 44.dp)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = "تعديل اسم وأرقام المنشأة", modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("البيانات", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                if (activity.phoneNumbers.isNotBlank() || activity.businessAddress.isNotBlank()) {
                    Surface(
                        color = visuals.softContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (activity.phoneNumbers.isNotBlank()) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(16.dp), tint = visuals.accentColor)
                                    Text(
                                        "أرقام المنشأة: ${activity.phoneNumbers}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                            if (activity.businessAddress.isNotBlank()) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp), tint = visuals.accentColor)
                                    Text(
                                        activity.businessAddress,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                } else {
                    AssistChip(
                        onClick = {
                            if (isReadOnly) onShowSubscriptionExpired() else showEditOrgDialog = true
                        },
                        leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("أضف أرقام المنشأة لتظهر في ترويسة PDF والرسائل") },
                        modifier = Modifier.heightIn(min = 44.dp)
                    )
                }

                Spacer(Modifier.height(10.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onExportComprehensivePdf,
                        colors = ButtonDefaults.buttonColors(containerColor = visuals.accentColor),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("export_comprehensive_pdf_btn")
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(s.previewPdf)
                    }
                    OutlinedButton(
                        onClick = {
                            val summaryMsg = MessagingHelper.buildPeriodReportWhatsAppText(
                                activity = activity,
                                periodLabel = period.localizedLabel(s),
                                profitLoss = profitLoss,
                                receivables = totalReceivables,
                                payables = totalPayables,
                                inventoryValuation = inventoryValuation,
                                belowThresholdCount = belowStudents.size,
                                thresholdPercent = thresholdPercent,
                                expiringCount = expiringItems.size,
                                expiryAlertDays = expiryAlertDays
                            )
                            MessagingHelper.launchWhatsApp(context, "", summaryMsg)
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("share_period_report_wa_btn")
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(s.sharePrint)
                    }
                }
            }
        }

        // 1. Report Focus Filter (Period filter is toggled cleanly via top search/filter button)
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(ReportFocus.entries, key = { it.name }) { f ->
                    FilterChip(
                        selected = focus == f,
                        onClick = { focus = f },
                        label = { Text(f.localizedLabel(s), maxLines = 1) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }
        }

        // 2. Simple Executive 2x2 Summary KPI Cards
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ReportKpiTile(
                        title = "${s.moneyIn} (${period.localizedLabel(s)})",
                        subtitle = s.salesToday,
                        amount = profitLoss.salesTotal,
                        currency = currency,
                        icon = Icons.Default.TrendingUp,
                        color = semantic.profitGreen,
                        container = semantic.profitGreenContainer.copy(alpha = 0.45f),
                        modifier = Modifier.weight(1f)
                    )
                    ReportKpiTile(
                        title = s.moneyOut,
                        subtitle = s.navExpenses,
                        amount = -totalOutflow,
                        currency = currency,
                        icon = Icons.Default.Payments,
                        color = semantic.debtRed,
                        container = semantic.debtRedContainer.copy(alpha = 0.45f),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val profitColor = if (profitLoss.netProfit >= 0) semantic.profitGreen else semantic.debtRed
                    val profitBg = if (profitLoss.netProfit >= 0) semantic.profitGreenContainer.copy(alpha = 0.55f) else semantic.debtRedContainer.copy(alpha = 0.45f)
                    ReportKpiTile(
                        title = s.netProfitTitle,
                        subtitle = period.localizedLabel(s),
                        amount = profitLoss.netProfit,
                        currency = currency,
                        icon = Icons.Default.Assessment,
                        color = profitColor,
                        container = profitBg,
                        modifier = Modifier.weight(1f)
                    )
                    val treasuryBase = if (profitLoss.currencyVaults.isNotEmpty()) profitLoss.totalTreasuryInBase else totalLiquidity
                    val liqColor = if (treasuryBase >= 0) semantic.infoBlue else semantic.debtRed
                    ReportKpiTile(
                        title = s.cashAndBankBox,
                        subtitle = if (profitLoss.currencyVaults.size > 1) s.totalTreasuryInBase else currency,
                        amount = treasuryBase,
                        currency = currency,
                        icon = Icons.Default.AccountBalance,
                        color = liqColor,
                        container = semantic.infoBlueContainer.copy(alpha = 0.45f),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 3. Period Comparison vs Last Month
        if ((focus == ReportFocus.ALL || focus == ReportFocus.PROFIT) &&
            showPl && (lastMonthSummary.salesTotal > 0 || profitLoss.salesTotal > 0)
        ) {
            item {
                val salesDiff = MoneyMath.subtract(profitLoss.salesTotal, lastMonthSummary.salesTotal)
                val profitDiff = MoneyMath.subtract(profitLoss.netProfit, lastMonthSummary.netProfit)
                TajerCard {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text("مقارنة بالشهر الماضي", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                        Text(
                            "هل مبيعاتك ومكسبك في تحسن مقارنة بالشهر السابق؟",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    ReportRow(
                        "فرق المبيعات عن الشهر الماضي",
                        salesDiff,
                        currency,
                        if (salesDiff >= 0) semantic.profitGreen else semantic.debtRed
                    )
                    Spacer(Modifier.height(6.dp))
                    ReportRow(
                        "فرق صافي المكسب عن الشهر الماضي",
                        profitDiff,
                        currency,
                        if (profitDiff >= 0) semantic.profitGreen else semantic.debtRed
                    )
                }
            }
        }

        // 4. Simplified Profit & Loss Card (Strict Green = In / Red = Out)
        if ((focus == ReportFocus.ALL || focus == ReportFocus.PROFIT) && showPl) {
            item {
                CollapsibleReportCard(
                    title = "${s.reportMainSummary} (${period.localizedLabel(s)})",
                    subtitle = s.netProfitTitle,
                    icon = Icons.Default.Assessment,
                    iconTint = semantic.profitGreen,
                    iconBg = semantic.profitGreenContainer,
                    expanded = expandPl,
                    onToggle = { expandPl = !expandPl }
                ) {
                    ReportRow("(+) ${s.moneyIn}", profitLoss.salesTotal, currency, semantic.profitGreen)
                    if (profitLoss.vatCollected > 0) {
                        ReportRow("VAT", profitLoss.vatCollected, currency, MaterialTheme.colorScheme.secondary)
                    }
                    ReportRow("(-) سعر شراء البضاعة المباعة (خرج)", -profitLoss.cogsTotal, currency, semantic.debtRed)
                    ReportRow(
                        "مكسب البيع قبل المصاريف",
                        profitLoss.grossProfit,
                        currency,
                        if (profitLoss.grossProfit >= 0) semantic.profitGreen else semantic.debtRed
                    )
                    ReportRow("(-) ${s.navExpenses} (${s.moneyOut})", -profitLoss.expensesTotal, currency, semantic.debtRed)
                    if (profitLoss.spoilageTotal > 0) {
                        ReportRow("(-) بضاعة تالفة أو منتهية (خرج)", -profitLoss.spoilageTotal, currency, semantic.debtRed)
                    }
                    if (!MoneyMath.isZero(profitLoss.fxGainLossTotal)) {
                        ReportRow(
                            s.fxGainLossLabel,
                            profitLoss.fxGainLossTotal,
                            currency,
                            if (profitLoss.fxGainLossTotal >= 0) semantic.profitGreen else semantic.debtRed
                        )
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                    ReportRow(
                        s.netProfitTitle,
                        profitLoss.netProfit,
                        currency,
                        if (profitLoss.netProfit >= 0) semantic.profitGreen else semantic.debtRed,
                        isBold = true
                    )
                }
            }

            // 4b. Expense Breakdown by Category
            if (expensesByCategory.isNotEmpty()) {
                item {
                    val totalExpCats = expensesByCategory.sumOf { it.totalAmount }.coerceAtLeast(0.01)
                    CollapsibleReportCard(
                        title = "أين ذهبت مصروفاتك؟ (${period.labelAr})",
                        subtitle = "توزيع كل مصروفاتك حسب البند",
                        icon = Icons.Default.Payments,
                        iconTint = semantic.debtRed,
                        iconBg = semantic.debtRedContainer,
                        expanded = expandExpensesCat,
                        onToggle = { expandExpensesCat = !expandExpensesCat }
                    ) {
                        expensesByCategory.forEach { cat ->
                            val ratio = (cat.totalAmount / totalExpCats).toFloat().coerceIn(0f, 1f)
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "${cat.category} (${cat.txCount} عملية)",
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        MoneyMath.formatMoney(-cat.totalAmount, currency),
                                        style = MaterialTheme.typography.bodyMedium.tabularNumbers(),
                                        color = semantic.debtRed,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { ratio },
                                    color = semantic.debtRed,
                                    trackColor = semantic.debtRedContainer.copy(alpha = 0.45f),
                                    modifier = Modifier.fillMaxWidth().height(7.dp)
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                        }
                    }
                }
            }
        }

        // 5. Customers & Suppliers Balances Report (Plain Arabic + PDF Preview + 1-tap WhatsApp)
        if ((focus == ReportFocus.ALL || focus == ReportFocus.ACCOUNTS) && showBalancesAndInstallments) {
            item {
                CollapsibleReportCard(
                    title = "فلوس لك عند الناس وفلوس عليك للموردين",
                    subtitle = "${labels.customersTabTitle} و${labels.suppliersTabTitle}",
                    icon = Icons.Default.People,
                    iconTint = semantic.infoBlue,
                    iconBg = semantic.infoBlueContainer,
                    expanded = expandBalances,
                    onToggle = { expandBalances = !expandBalances }
                ) {
                    ReportRow("فلوس لك عند ${labels.customersTabTitle} (دخل قادم)", totalReceivables, currency, semantic.profitGreen, isBold = true)
                    ReportRow("فلوس عليك لـ${labels.suppliersTabTitle} (خرج قادم)", -totalPayables, currency, semantic.debtRed, isBold = true)
                    Spacer(Modifier.height(6.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onExportBalancesPdf("ALL") },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("استعراض الأرصدة PDF")
                        }
                        if (actType == ActivityType.SCHOOL) {
                            OutlinedButton(
                                onClick = { onExportBalancesPdf("BELOW_THRESHOLD") },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("استعراض غير المسددين PDF")
                            }
                        }
                    }
                    if (customerDebtors.isNotEmpty()) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                        Text("${labels.customersTabTitle} عليهم مبالغ لك (${customerDebtors.size}):", style = MaterialTheme.typography.titleSmall, color = semantic.profitGreen)
                        customerDebtors.take(6).forEach { acc ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(acc.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                    if (acc.phone.isNotBlank()) {
                                        Text(acc.phone, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                Text(
                                    MoneyMath.formatMoney(acc.balance, currency),
                                    style = MaterialTheme.typography.bodyMedium.tabularNumbers(),
                                    color = semantic.profitGreen,
                                    fontWeight = FontWeight.Bold
                                )
                                IconButton(
                                    onClick = { onSendDirectMessage(acc, MessageChannel.WHATSAPP, tplBody, tplMode) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Default.Message, contentDescription = "إرسال الرصيد واتساب", tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                    if (supplierCreditors.isNotEmpty()) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                        Text("${labels.suppliersTabTitle} لهم مبالغ عليك (${supplierCreditors.size}):", style = MaterialTheme.typography.titleSmall, color = semantic.debtRed)
                        supplierCreditors.take(5).forEach { acc ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(acc.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                    if (acc.phone.isNotBlank()) {
                                        Text(acc.phone, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                Text(
                                    MoneyMath.formatMoney(-acc.balance, currency),
                                    style = MaterialTheme.typography.bodyMedium.tabularNumbers(),
                                    color = semantic.debtRed,
                                    fontWeight = FontWeight.Bold
                                )
                                IconButton(
                                    onClick = { onSendDirectMessage(acc, MessageChannel.WHATSAPP, tplBody, tplMode) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Default.Message, contentDescription = "مراسلة المورد بالرصيد", tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
            }

            // 5b. School Installments & Fixed Threshold Report
            if (actType == ActivityType.SCHOOL) {
                item {
                    val students = accounts.filter { it.partyType == PartyType.CUSTOMER }
                    val totalBilled = MoneyMath.round2(students.sumOf { accountProgressMap[it.id]?.totalCharged ?: it.balance })
                    val totalCollected = MoneyMath.round2(students.sumOf { accountProgressMap[it.id]?.totalPaid ?: 0.0 })
                    val overallPct = if (totalBilled > 0.005) MoneyMath.round2((totalCollected / totalBilled) * 100.0) else 100.0

                    CollapsibleReportCard(
                        title = "تقرير أقساط الطلاب (حد المتابعة ${thresholdPercent.toInt()}%)",
                        subtitle = "المسددون مقابل الطلاب المتأخرين عن الحد",
                        icon = Icons.Default.School,
                        iconTint = semantic.accentPurple,
                        iconBg = semantic.accentPurpleContainer,
                        expanded = expandInstallments,
                        onToggle = { expandInstallments = !expandInstallments }
                    ) {
                        ReportRow("إجمالي الرسوم والأقساط المقررة", totalBilled, currency, MaterialTheme.colorScheme.primary)
                        ReportRow("إجمالي المحصل فعلياً (${MoneyMath.formatPlainNumber(overallPct).removeSuffix(".00")}%)", totalCollected, currency, semantic.profitGreen, isBold = true)
                        ReportRow("متبقي عند الطلاب تحت الحد (${belowStudents.size} طالب)", belowStudents.sumOf { it.balance }, currency, semantic.debtRed, isBold = true)

                        if (belowStudents.isNotEmpty()) {
                            Spacer(Modifier.height(6.dp))
                            Button(
                                onClick = onRemindBelowThreshold,
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Default.Campaign, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("بدء إرسال تذكير لـ ${belowStudents.size} طالب تحت الحد")
                            }
                            Spacer(Modifier.height(6.dp))
                            belowStudents.take(8).forEach { stu ->
                                val pct = accountProgressMap[stu.id]?.paidPercent ?: 0.0
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        "• ${stu.name} (سدد ${MoneyMath.formatPlainNumber(pct).removeSuffix(".00")}%)",
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        MoneyMath.formatMoney(stu.balance, currency),
                                        style = MaterialTheme.typography.bodyMedium.tabularNumbers(),
                                        color = semantic.debtRed,
                                        fontWeight = FontWeight.Bold
                                    )
                                    IconButton(
                                        onClick = { onSendDirectMessage(stu, MessageChannel.WHATSAPP, tplBody, tplMode) },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(Icons.Default.Message, contentDescription = "تذكير ولي الأمر", tint = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 5c. Expiring Subscriptions
            if (expiringSubscriptions.isNotEmpty()) {
                item {
                    TajerCard {
                        Text(
                            "اشتراكات تنتهي خلال 14 يوماً (${expiringSubscriptions.size})",
                            style = MaterialTheme.typography.titleSmall,
                            color = semantic.warningAmber,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(6.dp))
                        expiringSubscriptions.take(6).forEach { acc ->
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    "• ${acc.name} — ينتهي ${acc.subscriptionEndDate?.let { MoneyMath.formatDate(it) } ?: ""}",
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { onSendDirectMessage(acc, MessageChannel.WHATSAPP, tplBody, tplMode) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Default.Message, contentDescription = "تذكير بالاشتراك", tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 6. Inventory Valuation & Activity Smart Reports
        if (focus == ReportFocus.ALL || focus == ReportFocus.INVENTORY) {
            item {
                CollapsibleReportCard(
                    title = "كم قيمة بضاعتك في المخزون؟",
                    subtitle = "${inventoryValuation.totalItemsCount} صنف وخدمة (${MoneyMath.formatQty(inventoryValuation.totalUnitsInStock)} وحدة)",
                    icon = Icons.Default.Inventory2,
                    iconTint = MaterialTheme.colorScheme.primary,
                    iconBg = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                    expanded = expandInventoryVal,
                    onToggle = { expandInventoryVal = !expandInventoryVal }
                ) {
                    ReportRow("قيمة البضاعة بسعر الشراء (رأس المال)", inventoryValuation.totalCostValue, currency, MaterialTheme.colorScheme.onSurface)
                    ReportRow("قيمة البضاعة إذا بيعت بالكامل", inventoryValuation.totalRetailValue, currency, semantic.profitGreen)
                    ReportRow(
                        "المكسب المتوقع من البضاعة الحالية",
                        inventoryValuation.expectedGrossMargin,
                        currency,
                        if (inventoryValuation.expectedGrossMargin >= 0) semantic.profitGreen else semantic.debtRed,
                        isBold = true
                    )
                    if (inventoryValuation.lowStockCount > 0) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        Text(
                            "تنبيه: لديك ${inventoryValuation.lowStockCount} صنف كميته منخفضة ويحتاج إعادة طلب شراء.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = semantic.debtRed,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            item {
                CollapsibleReportCard(
                    title = "رادار الصلاحية والأكثر مبيعاً",
                    subtitle = "المنتجات القريبة من الانتهاء والأصناف الأعلى ربحاً",
                    icon = Icons.Default.TrendingUp,
                    iconTint = semantic.tealMedical,
                    iconBg = semantic.tealMedicalContainer,
                    expanded = expandSmart,
                    onToggle = { expandSmart = !expandSmart }
                ) {
                    if (showExpirySection && (actType == ActivityType.PHARMACY || actType == ActivityType.GROCERY || expiringItems.isNotEmpty())) {
                        Text("تنبيه الصلاحية خلال $expiryAlertDays يوم:", style = MaterialTheme.typography.titleSmall, color = semantic.debtRed)
                        val today = MoneyMath.startOfTodayMillis()
                        val expired = expiringItems.filter { (it.expiryDate ?: Long.MAX_VALUE) < today }
                        val d30 = expiringItems.filter { val e = it.expiryDate ?: Long.MAX_VALUE; e in today..MoneyMath.daysFromNowMillis(30) }
                        val dBeyond = expiringItems.filter { val e = it.expiryDate ?: Long.MAX_VALUE; e > MoneyMath.daysFromNowMillis(30) }
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(color = semantic.debtRedContainer, shape = MaterialTheme.shapes.small) {
                                Text("منتهي: ${expired.size}", style = MaterialTheme.typography.labelMedium, color = semantic.debtRed, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                            }
                            Surface(color = semantic.warningAmberContainer, shape = MaterialTheme.shapes.small) {
                                Text("خلال 30 يوم: ${d30.size}", style = MaterialTheme.typography.labelMedium, color = semantic.warningAmber, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                            }
                            Surface(color = semantic.infoBlueContainer, shape = MaterialTheme.shapes.small) {
                                Text("خلال $expiryAlertDays يوم: ${dBeyond.size}", style = MaterialTheme.typography.labelMedium, color = semantic.infoBlue, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                            }
                        }
                        if (expiringItems.isNotEmpty()) {
                            Spacer(Modifier.height(6.dp))
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = onExportExpiringPdf,
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("استعراض الصلاحية PDF")
                                }
                                OutlinedButton(
                                    onClick = {
                                        val txt = MessagingHelper.buildExpiryWhatsAppText(activity, expiringItems, expiryAlertDays)
                                        MessagingHelper.launchWhatsApp(context, "", txt)
                                    },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("مشاركة واتساب")
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                    }

                    Text("الأصناف الأكثر مبيعاً ومكسباً:", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    if (topItems.isEmpty()) {
                        Text("لا توجد مبيعات مسجلة بعد لعرض الأكثر مبيعاً.", style = MaterialTheme.typography.bodyMedium)
                    } else {
                        topItems.take(8).forEach { t ->
                            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "• ${t.itemNameSnapshot} (الكمية: ${MoneyMath.formatQty(t.totalQty)})",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        MoneyMath.formatMoney(t.totalProfit, currency),
                                        style = MaterialTheme.typography.bodyMedium.tabularNumbers(),
                                        color = if (t.totalProfit >= 0) semantic.profitGreen else semantic.debtRed,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    "إجمالي المبيعات: ${MoneyMath.formatMoney(t.totalRevenue, currency)}",
                                    style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            HorizontalDivider()
                        }
                    }
                }
            }
        }

        // 7. Cash Drawer, Bank, Z-Report, Multi-Activity & Audit Log
        if (focus == ReportFocus.ALL || focus == ReportFocus.CASH_AUDIT) {
            if (showCashAndShifts) {
                item {
                    CollapsibleReportCard(
                        title = "حركة الكاش والصندوق والبنك",
                        subtitle = "من أين دخل المال وأين تم صرفه؟",
                        icon = Icons.Default.AccountBalance,
                        iconTint = semantic.profitGreen,
                        iconBg = semantic.profitGreenContainer,
                        expanded = expandDrawer,
                        onToggle = { expandDrawer = !expandDrawer }
                    ) {
                        ReportRow("(+) كاش دخل من المبيعات (دخل)", profitLoss.cashInSales, currency, semantic.profitGreen)
                        ReportRow("(+) كاش دخل من سندات القبض (دخل)", profitLoss.cashInReceipts, currency, semantic.profitGreen)
                        ReportRow("(-) كاش خرج للمشتريات (خرج)", -profitLoss.cashOutPurchases, currency, semantic.debtRed)
                        ReportRow("(-) كاش خرج بسندات الصرف (خرج)", -profitLoss.cashOutPayments, currency, semantic.debtRed)
                        ReportRow("(-) كاش خرج للمصروفات (خرج)", -profitLoss.cashOutExpenses, currency, semantic.debtRed)
                        if (profitLoss.ownerDrawingsTotal > 0) {
                            ReportRow("(-) مسحوبات المالك الشخصية (خرج)", -profitLoss.ownerDrawingsTotal, currency, semantic.debtRed)
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                        ReportRow(
                            "المبلغ المتبقي فعلياً في الدرج",
                            profitLoss.cashDrawerBalance,
                            currency,
                            if (profitLoss.cashDrawerBalance >= 0) semantic.profitGreen else semantic.debtRed,
                            isBold = true
                        )
                        ReportRow(
                            s.cardBankLabel,
                            profitLoss.cardBankBalance,
                            currency,
                            if (profitLoss.cardBankBalance >= 0) semantic.infoBlue else semantic.debtRed,
                            isBold = true
                        )
                    }
                }

                // Multi-Currency Treasury Vaults & Total Treasury in Base Currency
                if (profitLoss.currencyVaults.isNotEmpty()) {
                    item {
                        var expandVaults by remember { mutableStateOf(true) }
                        CollapsibleReportCard(
                            title = s.treasuryByCurrency,
                            subtitle = s.totalTreasuryInBase,
                            icon = Icons.Default.AccountBalanceWallet,
                            iconTint = semantic.infoBlue,
                            iconBg = semantic.infoBlueContainer,
                            expanded = expandVaults,
                            onToggle = { expandVaults = !expandVaults }
                        ) {
                            profitLoss.currencyVaults.forEach { vault ->
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.38f),
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                "${vault.name} (${vault.symbol})" + if (vault.isBase) " ★" else " • @ ${MoneyMath.formatRate(vault.currentRateToBase)}",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text(
                                                MoneyMath.formatMoney(vault.totalForeign, vault.symbol),
                                                style = MaterialTheme.typography.titleSmall.tabularNumbers(),
                                                fontWeight = FontWeight.Bold,
                                                color = if (vault.totalForeign >= 0) semantic.profitGreen else semantic.debtRed
                                            )
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                "${s.cashLabel}: ${MoneyMath.formatMoney(vault.cashBalance, vault.symbol)}  |  ${s.cardBankLabel}: ${MoneyMath.formatMoney(vault.cardBankBalance, vault.symbol)}",
                                                style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        if (!vault.isBase) {
                                            Text(
                                                "${s.baseEquivalent}: ${MoneyMath.formatMoney(vault.equivalentInBase, currency)}",
                                                style = MaterialTheme.typography.labelMedium.tabularNumbers(),
                                                color = semantic.infoBlue,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                            }
                            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                            ReportRow(
                                s.totalTreasuryInBase,
                                profitLoss.totalTreasuryInBase,
                                currency,
                                if (profitLoss.totalTreasuryInBase >= 0) semantic.profitGreen else semantic.debtRed,
                                isBold = true
                            )
                        }
                    }
                }

                item {
                    CollapsibleReportCard(
                        title = "سجل إقفال الورديات (${shiftClosings.size})",
                        subtitle = "مطابقة الكاش اليومي عند تسليم الوردية",
                        icon = Icons.Default.LockClock,
                        iconTint = semantic.accentPurple,
                        iconBg = semantic.accentPurpleContainer,
                        expanded = expandShifts,
                        onToggle = { expandShifts = !expandShifts }
                    ) {
                        if (shiftClosings.isEmpty()) {
                            Text("لم يتم إقفال أي وردية بعد.", style = MaterialTheme.typography.bodyMedium)
                        } else {
                            shiftClosings.take(15).forEach { s ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(MoneyMath.formatDateTime(s.closedAt), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                        Text(
                                            "المتوقع: ${MoneyMath.formatPlainNumber(s.expectedCash)} | الفعلي: ${MoneyMath.formatPlainNumber(s.actualCash)}" +
                                                if (s.notes.isNotBlank()) " • ${s.notes}" else "",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        "فارق: ${MoneyMath.formatMoney(s.variance, currency)}",
                                        style = MaterialTheme.typography.labelMedium.tabularNumbers(),
                                        color = if (s.variance < -0.005) semantic.debtRed else semantic.profitGreen,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                            }
                        }
                    }
                }
            }

            if (multiActivityEnabled && allActivitiesSummary.isNotEmpty()) {
                item {
                    CollapsibleReportCard(
                        title = "ملخص جميع الأنشطة (${allActivitiesSummary.size})",
                        subtitle = "مقارنة مبيعات وأرباح كل فروعك وأنشطتك",
                        icon = Icons.Default.AccountBalanceWallet,
                        iconTint = semantic.infoBlue,
                        iconBg = semantic.infoBlueContainer,
                        expanded = expandMulti,
                        onToggle = { expandMulti = !expandMulti }
                    ) {
                        allActivitiesSummary.forEach { row ->
                            val cur = row.activity.currencySymbol
                            Text(row.activity.businessName, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                            Text(
                                "مبيعات: ${MoneyMath.formatMoney(row.totalSales, cur)} | صافي المكسب: ${MoneyMath.formatMoney(row.netProfit, cur)} | الصندوق: ${MoneyMath.formatMoney(row.cashDrawer, cur)}",
                                style = MaterialTheme.typography.bodyMedium.tabularNumbers(),
                                color = if (row.netProfit >= 0) semantic.profitGreen else semantic.debtRed
                            )
                            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                        }
                    }
                }
            }

            if (showAuditLog) {
                item {
                    CollapsibleReportCard(
                        title = "سجل العمليات والمراجعة (${auditLogs.size})",
                        subtitle = "متابعة الإلغاء والتعديلات لحفظ الحقوق",
                        icon = Icons.Default.FactCheck,
                        iconTint = MaterialTheme.colorScheme.secondary,
                        iconBg = semantic.subtleSurface,
                        expanded = expandAudit,
                        onToggle = { expandAudit = !expandAudit }
                    ) {
                        if (auditLogs.isEmpty()) {
                            Text("لا توجد قيود مراجعة مسجلة بعد.", style = MaterialTheme.typography.bodyMedium)
                        } else {
                            auditLogs.take(25).forEach { log ->
                                Text(
                                    "${MoneyMath.formatDateTime(log.createdAt)} • ${log.summary}" +
                                        if (log.reason.isNotBlank()) " (السبب: ${log.reason})" else "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (log.action == "CANCEL") semantic.debtRed else MaterialTheme.colorScheme.onSurface
                                )
                                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                            }
                        }
                    }
                }
            }
        }

        // 8. Trial Balance, 4 Financial Statements & Double-Entry Journal (CPA Double-Entry Standard)
        if (focus == ReportFocus.ALL || focus == ReportFocus.STATEMENTS) {
            val tb = financialStatements.trialBalance
            val inc = financialStatements.incomeStatement
            val bs = financialStatements.balanceSheet
            val cf = financialStatements.cashFlow
            val eq = financialStatements.equityChanges

            item {
                TajerCard(containerColor = visuals.softContainer) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                s.financialStatements,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = visuals.accentColor
                            )
                            Text(
                                "مطابقة محاسبية تلقائية (المدين = الدائن) • ${s.journalLedger}: ${financialStatements.journalEntryCount}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            color = if (tb.isBalanced && bs.isBalanced) semantic.profitGreenContainer else semantic.debtRedContainer,
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text(
                                if (tb.isBalanced && bs.isBalanced) s.balancedLabel else s.unbalancedLabel,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (tb.isBalanced && bs.isBalanced) semantic.profitGreen else semantic.debtRed,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = onExportFinancialStatementsPdf,
                        colors = ButtonDefaults.buttonColors(containerColor = visuals.accentColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("btn_preview_financial_statements_pdf")
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("${s.previewPdf} — ${s.financialStatements}")
                    }
                }
            }

            // 8a. Trial Balance
            item {
                CollapsibleReportCard(
                    title = "${s.trialBalance} (${if (tb.isBalanced) s.balancedLabel else s.unbalancedLabel})",
                    subtitle = "ملخص حركة وأرصدة كل الحسابات • ${s.debitLabel} = ${s.creditEntryLabel}",
                    icon = Icons.Default.FactCheck,
                    iconTint = if (tb.isBalanced) semantic.profitGreen else semantic.debtRed,
                    iconBg = if (tb.isBalanced) semantic.profitGreenContainer else semantic.debtRedContainer,
                    expanded = expandTrialBalance,
                    onToggle = { expandTrialBalance = !expandTrialBalance }
                ) {
                    if (tb.lines.isEmpty()) {
                        Text("لا توجد حركات محاسبية بعد في هذه الفترة.", style = MaterialTheme.typography.bodyMedium)
                    } else {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("الحساب", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.4f))
                                Text("رصيد ${s.debitLabel}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.8f))
                                Text("رصيد ${s.creditEntryLabel}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.8f))
                            }
                        }
                        tb.lines.forEach { line ->
                            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "${line.accountCode} • ${line.accountNameAr}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.weight(1.4f)
                                    )
                                    Text(
                                        MoneyMath.formatPlainNumber(line.closingDebit),
                                        style = MaterialTheme.typography.bodySmall.tabularNumbers(),
                                        color = if (line.closingDebit > 0.005) semantic.profitGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = if (line.closingDebit > 0.005) FontWeight.Bold else FontWeight.Normal,
                                        modifier = Modifier.weight(0.8f)
                                    )
                                    Text(
                                        MoneyMath.formatPlainNumber(line.closingCredit),
                                        style = MaterialTheme.typography.bodySmall.tabularNumbers(),
                                        color = if (line.closingCredit > 0.005) semantic.debtRed else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = if (line.closingCredit > 0.005) FontWeight.Bold else FontWeight.Normal,
                                        modifier = Modifier.weight(0.8f)
                                    )
                                }
                                if (line.periodDebit > 0.005 || line.periodCredit > 0.005) {
                                    Text(
                                        "حركة الفترة: ${s.debitLabel} ${MoneyMath.formatPlainNumber(line.periodDebit)} | ${s.creditEntryLabel} ${MoneyMath.formatPlainNumber(line.periodCredit)}",
                                        style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                HorizontalDivider(modifier = Modifier.padding(top = 4.dp))
                            }
                        }
                        ReportRow("إجمالي حركة ${s.debitLabel}", tb.totalPeriodDebit, currency, semantic.profitGreen)
                        ReportRow("إجمالي حركة ${s.creditEntryLabel}", tb.totalPeriodCredit, currency, semantic.debtRed)
                        ReportRow("إجمالي أرصدة ${s.debitLabel}", tb.totalClosingDebit, currency, semantic.profitGreen, isBold = true)
                        ReportRow("إجمالي أرصدة ${s.creditEntryLabel}", tb.totalClosingCredit, currency, semantic.debtRed, isBold = true)
                    }
                }
            }

            // 8b. Formal Income Statement
            item {
                CollapsibleReportCard(
                    title = "${s.incomeStatement} (${period.localizedLabel(s)})",
                    subtitle = MoneyMath.formatMoney(inc.netProfit, currency),
                    icon = Icons.Default.TrendingUp,
                    iconTint = if (inc.netProfit >= 0) semantic.profitGreen else semantic.debtRed,
                    iconBg = if (inc.netProfit >= 0) semantic.profitGreenContainer else semantic.debtRedContainer,
                    expanded = expandIncomeStmt,
                    onToggle = { expandIncomeStmt = !expandIncomeStmt }
                ) {
                    ReportRow("إجمالي المبيعات (قبل الضريبة)", inc.grossSales, currency, semantic.profitGreen)
                    if (inc.salesReturns > 0.0) {
                        ReportRow("(-) مردودات المبيعات", -inc.salesReturns, currency, semantic.debtRed)
                    }
                    ReportRow("صافي المبيعات", inc.netSales, currency, MaterialTheme.colorScheme.primary, isBold = true)
                    ReportRow("(-) تكلفة البضاعة المباعة", -inc.cogs, currency, semantic.debtRed)
                    ReportRow("مجمل الربح", inc.grossProfit, currency, if (inc.grossProfit >= 0) semantic.profitGreen else semantic.debtRed, isBold = true)
                    ReportRow("(-) المصروفات التشغيلية", -inc.operatingExpenses, currency, semantic.debtRed)
                    if (inc.spoilageLoss > 0.0) {
                        ReportRow("(-) خسائر التالف والهالك", -inc.spoilageLoss, currency, semantic.debtRed)
                    }
                    if (!MoneyMath.isZero(inc.fxNetGainLoss)) {
                        ReportRow(s.fxGainLossLabel, inc.fxNetGainLoss, currency, if (inc.fxNetGainLoss >= 0) semantic.profitGreen else semantic.debtRed)
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    ReportRow("صافي الربح / الخسارة", inc.netProfit, currency, if (inc.netProfit >= 0) semantic.profitGreen else semantic.debtRed, isBold = true)
                }
            }

            // 8c. Balance Sheet (Statement of Financial Position)
            item {
                CollapsibleReportCard(
                    title = "${s.balanceSheet} (${if (bs.isBalanced) s.balancedLabel else s.unbalancedLabel})",
                    subtitle = "${s.assetsLabel}: ${MoneyMath.formatMoney(bs.totalAssets, currency)}",
                    icon = Icons.Default.AccountBalance,
                    iconTint = if (bs.isBalanced) semantic.infoBlue else semantic.debtRed,
                    iconBg = if (bs.isBalanced) semantic.infoBlueContainer else semantic.debtRedContainer,
                    expanded = expandBalanceSheet,
                    onToggle = { expandBalanceSheet = !expandBalanceSheet }
                ) {
                    Text(s.assetsLabel, style = MaterialTheme.typography.titleSmall, color = semantic.profitGreen)
                    ReportRow("النقدية بالصندوق", bs.cashOnHand, currency, semantic.profitGreen)
                    ReportRow("البنك والشبكة", bs.bankBalance, currency, semantic.infoBlue)
                    ReportRow("ذمم العملاء (المدينون)", bs.accountsReceivable, currency, semantic.profitGreen)
                    if (bs.supplierAdvances > 0.0) {
                        ReportRow("دفعات مقدمة للموردين", bs.supplierAdvances, currency, semantic.profitGreen)
                    }
                    ReportRow("المخزون بسعر التكلفة", bs.inventoryAtCost, currency, MaterialTheme.colorScheme.onSurface)
                    ReportRow("إجمالي ${s.assetsLabel}", bs.totalAssets, currency, semantic.profitGreen, isBold = true)

                    HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                    Text("${s.liabilitiesLabel} و${s.equityLabel}", style = MaterialTheme.typography.titleSmall, color = semantic.debtRed)
                    ReportRow("ذمم الموردين (الدائنون)", bs.accountsPayable, currency, semantic.debtRed)
                    if (bs.customerAdvances > 0.0) {
                        ReportRow("دفعات مقدمة من العملاء", bs.customerAdvances, currency, semantic.debtRed)
                    }
                    if (!MoneyMath.isZero(bs.netVatPayable)) {
                        ReportRow("صافي ضريبة القيمة المضافة", bs.netVatPayable, currency, MaterialTheme.colorScheme.secondary)
                    }
                    ReportRow("إجمالي ${s.liabilitiesLabel}", bs.totalLiabilities, currency, semantic.debtRed, isBold = true)
                    ReportRow("رأس المال الافتتاحي والمحتسب", bs.ownerCapital, currency, MaterialTheme.colorScheme.primary)
                    ReportRow("الأرباح التراكمية", bs.cumulativeNetProfit, currency, if (bs.cumulativeNetProfit >= 0) semantic.profitGreen else semantic.debtRed)
                    if (bs.ownerDrawings > 0.0) {
                        ReportRow("(-) مسحوبات المالك", -bs.ownerDrawings, currency, semantic.debtRed)
                    }
                    ReportRow("إجمالي ${s.equityLabel}", bs.totalEquity, currency, MaterialTheme.colorScheme.primary, isBold = true)
                    ReportRow("إجمالي ${s.liabilitiesLabel} + ${s.equityLabel}", bs.totalLiabilitiesAndEquity, currency, if (bs.isBalanced) semantic.profitGreen else semantic.debtRed, isBold = true)
                }
            }

            // 8d. Cash Flow Statement
            item {
                CollapsibleReportCard(
                    title = s.cashFlowStatement,
                    subtitle = "صافي التشغيل: ${MoneyMath.formatMoney(cf.netOperatingCashFlow, currency)}",
                    icon = Icons.Default.AccountBalanceWallet,
                    iconTint = semantic.tealMedical,
                    iconBg = semantic.tealMedicalContainer,
                    expanded = expandCashFlow,
                    onToggle = { expandCashFlow = !expandCashFlow }
                ) {
                    ReportRow("(+) متحصلات المبيعات النقدية/البنكية", cf.operatingCashInSales, currency, semantic.profitGreen)
                    ReportRow("(+) متحصلات سندات القبض", cf.operatingCashInReceipts, currency, semantic.profitGreen)
                    ReportRow("(-) مدفوعات المشتريات", -cf.operatingCashOutPurchases, currency, semantic.debtRed)
                    ReportRow("(-) مدفوعات سندات الصرف", -cf.operatingCashOutPayments, currency, semantic.debtRed)
                    ReportRow("(-) المصروفات التشغيلية", -cf.operatingCashOutExpenses, currency, semantic.debtRed)
                    ReportRow("صافي التدفق النقدي التشغيلي", cf.netOperatingCashFlow, currency, if (cf.netOperatingCashFlow >= 0) semantic.profitGreen else semantic.debtRed, isBold = true)
                    ReportRow("صافي التدفق التمويلي (المسحوبات)", cf.netFinancingCashFlow, currency, semantic.debtRed)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    ReportRow("نقد وبنك أول الفترة", cf.openingCashAndBank, currency, MaterialTheme.colorScheme.onSurface)
                    ReportRow("نقد وبنك آخر الفترة", cf.closingCashAndBank, currency, semantic.infoBlue, isBold = true)
                }
            }

            // 8e. Statement of Changes in Owner's Equity
            item {
                CollapsibleReportCard(
                    title = s.equityChangesStatement,
                    subtitle = MoneyMath.formatMoney(eq.endingEquity, currency),
                    icon = Icons.Default.Storefront,
                    iconTint = semantic.accentPurple,
                    iconBg = semantic.accentPurpleContainer,
                    expanded = expandEquityChanges,
                    onToggle = { expandEquityChanges = !expandEquityChanges }
                ) {
                    ReportRow("حقوق الملكية أول الفترة", eq.openingAndImpliedCapital, currency, MaterialTheme.colorScheme.primary)
                    ReportRow("(+) صافي ربح الفترة", eq.netProfitForPeriod, currency, if (eq.netProfitForPeriod >= 0) semantic.profitGreen else semantic.debtRed)
                    ReportRow("(-) المسحوبات الشخصية خلال الفترة", -eq.ownerDrawingsForPeriod, currency, semantic.debtRed)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    ReportRow("حقوق الملكية في نهاية الفترة", eq.endingEquity, currency, MaterialTheme.colorScheme.primary, isBold = true)
                }
            }

            // 8f. Double-Entry Journal Ledger
            item {
                CollapsibleReportCard(
                    title = "${s.journalLedger} (${financialStatements.journalEntryCount})",
                    subtitle = "القيود المحاسبية المتوازنة تلقائياً لكل عملية",
                    icon = Icons.Default.FactCheck,
                    iconTint = MaterialTheme.colorScheme.primary,
                    iconBg = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                    expanded = expandJournalLedger,
                    onToggle = { expandJournalLedger = !expandJournalLedger }
                ) {
                    if (financialStatements.journalEntries.isEmpty()) {
                        Text("لا توجد قيود يومية مسجلة بعد.", style = MaterialTheme.typography.bodyMedium)
                    } else {
                        financialStatements.journalEntries.take(20).forEach { jwl ->
                            val e = jwl.entry
                            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "${e.entryNumber} • ${e.referenceNumber}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (e.isReversed) semantic.debtRed else MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        MoneyMath.formatDateTime(e.entryDate),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    e.description + if (e.isReversed) " (تم عكس القيد)" else "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (e.isReversed) semantic.debtRed else MaterialTheme.colorScheme.onSurface
                                )
                                jwl.lines.forEach { jl ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(start = 8.dp, top = 2.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            "${jl.accountCode} ${jl.accountNameAr}",
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (jl.debit > 0.005) {
                                            Text(
                                                "${s.debitLabel}: ${MoneyMath.formatPlainNumber(jl.debit)}",
                                                style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                                                color = semantic.profitGreen
                                            )
                                        }
                                        if (jl.credit > 0.005) {
                                            Text(
                                                "${s.creditEntryLabel}: ${MoneyMath.formatPlainNumber(jl.credit)}",
                                                style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                                                color = semantic.debtRed
                                            )
                                        }
                                    }
                                }
                                HorizontalDivider(modifier = Modifier.padding(top = 6.dp))
                            }
                        }
                    }
                }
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
private fun ReportKpiTile(
    title: String,
    subtitle: String,
    amount: Double,
    currency: String,
    icon: ImageVector,
    color: Color,
    container: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = container,
        shape = MaterialTheme.shapes.medium,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                MoneyMath.formatMoney(amount, currency),
                style = MaterialTheme.typography.titleMedium.tabularNumbers(),
                fontWeight = FontWeight.ExtraBold,
                color = color
            )
            Text(
                subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun EditOrganizationBrandDialog(
    activity: ActivityProfileEntity,
    onDismiss: () -> Unit,
    onSave: (
        businessName: String,
        senderName: String,
        phoneNumbers: String,
        businessAddress: String,
        footerNote: String,
        currency: String
    ) -> Unit
) {
    var businessName by remember(activity.id) { mutableStateOf(activity.businessName) }
    var senderName by remember(activity.id) { mutableStateOf(activity.senderName) }
    var phoneNumbers by remember(activity.id) { mutableStateOf(activity.phoneNumbers) }
    var businessAddress by remember(activity.id) { mutableStateOf(activity.businessAddress) }
    var footerNote by remember(activity.id) { mutableStateOf(activity.footerNote) }
    var currency by remember(activity.id) { mutableStateOf(activity.currencySymbol) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تعديل اسم وأرقام المنشأة") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "تظهر هذه البيانات في ترويسة التقارير PDF والرسائل والإيصالات الحرارية.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = businessName,
                    onValueChange = { businessName = it },
                    label = { Text("اسم المنشأة / النشاط *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = senderName,
                    onValueChange = { senderName = it },
                    label = { Text("اسم المرسل في الرسائل والتقارير") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phoneNumbers,
                    onValueChange = { phoneNumbers = it },
                    label = { Text("أرقام التواصل (مثال: 0501234567 - 0112223344)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = businessAddress,
                    onValueChange = { businessAddress = it },
                    label = { Text("العنوان / الفرع (اختياري)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = footerNote,
                    onValueChange = { footerNote = it },
                    label = { Text("عبارة ختامية أسفل التقارير والرسائل") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = currency,
                    onValueChange = { currency = it },
                    label = { Text("رمز العملة") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(businessName, senderName, phoneNumbers, businessAddress, footerNote, currency) },
                enabled = businessName.trim().isNotEmpty(),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("حفظ التعديلات")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("إلغاء")
            }
        }
    )
}

@Composable
private fun CollapsibleReportCard(
    title: String,
    subtitle: String = "",
    icon: ImageVector = Icons.Default.Assessment,
    iconTint: Color = MaterialTheme.colorScheme.primary,
    iconBg: Color = LocalTajerColors.current.infoBlueContainer,
    expanded: Boolean,
    onToggle: () -> Unit,
    content: @Composable () -> Unit
) {
    TajerCard(onClick = onToggle) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                if (subtitle.isNotBlank()) {
                    Text(
                        subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Icon(
                imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = if (expanded) "طي" else "توسيع"
            )
        }
        AnimatedVisibility(visible = expanded) {
            Column(modifier = Modifier.padding(top = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                content()
            }
        }
    }
}

@Composable
private fun ReportRow(
    label: String,
    amount: Double,
    currency: String,
    color: Color,
    isBold: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            label,
            style = if (isBold) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier.weight(1f)
        )
        Text(
            MoneyMath.formatMoney(amount, currency),
            style = (if (isBold) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium).tabularNumbers(),
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}
