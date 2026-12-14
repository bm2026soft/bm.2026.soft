package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.ActivityType
import com.example.domain.ActivityUiConfig
import com.example.domain.AppFeatureKey
import com.example.domain.AppSectionKey
import com.example.domain.FeatureCategory
import com.example.domain.FeaturePlacement
import com.example.domain.HiddenMenuShortcut
import com.example.domain.LocalTajerStrings
import com.example.domain.MoneyMath
import com.example.ui.ReportPeriod
import com.example.ui.theme.LocalTajerColors
import com.example.ui.theme.tabularNumbers

data class OverflowMenuAction(
    val label: String,
    val icon: ImageVector? = null,
    val iconTint: Color? = null,
    val isDestructive: Boolean = false,
    val onClick: () -> Unit
)

@Composable
fun TajerCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    content: @Composable ColumnScope.() -> Unit
) {
    val border = BorderStroke(1.dp, LocalTajerColors.current.cardBorder)
    if (onClick != null) {
        Card(
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = containerColor),
            border = border,
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), content = content)
        }
    } else {
        Card(
            modifier = modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = containerColor),
            border = border,
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), content = content)
        }
    }
}

@Composable
fun RealisticIconBadge(
    icon: ImageVector,
    iconTint: Color,
    containerColor: Color,
    size: Dp = 44.dp,
    iconSize: Dp = 23.dp,
    contentDescription: String? = null
) {
    val cornerRadius = (size.value * 0.32f).dp
    val innerRadius = ((size.value * 0.32f) - 1.5f).coerceAtLeast(6f).dp
    Box(
        modifier = Modifier.size(size + 2.dp),
        contentAlignment = Alignment.Center
    ) {
        // 3D Bottom extrusion lip / deep base shadow
        Box(
            modifier = Modifier
                .size(size)
                .padding(top = 3.dp)
                .shadow(5.dp, RoundedCornerShape(cornerRadius), clip = false)
                .clip(RoundedCornerShape(cornerRadius))
                .background(
                    Brush.verticalGradient(
                        listOf(
                            iconTint.copy(alpha = 0.42f),
                            iconTint.copy(alpha = 0.65f)
                        )
                    )
                )
        )
        // Main 3D glossy face
        Surface(
            modifier = Modifier
                .size(size)
                .padding(bottom = 2.dp),
            shape = RoundedCornerShape(cornerRadius),
            color = Color.Transparent,
            border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.65f))
        ) {
            Box(
                modifier = Modifier
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                containerColor,
                                containerColor.copy(alpha = 0.88f),
                                iconTint.copy(alpha = 0.22f)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Top glossy specular highlight
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .height(size * 0.46f)
                        .padding(horizontal = 2.dp, vertical = 1.dp)
                        .clip(RoundedCornerShape(topStart = innerRadius, topEnd = innerRadius, bottomStart = 6.dp, bottomEnd = 6.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.48f),
                                    Color.White.copy(alpha = 0.02f)
                                )
                            )
                        )
                )
                // Soft inner icon shadow for 3D embossed depth
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.Black.copy(alpha = 0.16f),
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(iconSize)
                )
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = iconTint,
                    modifier = Modifier.size(iconSize)
                )
            }
        }
    }
}

@Composable
fun MoneyFlowBadge(
    amount: Double,
    currency: String,
    isIncoming: Boolean,
    labelPrefix: String? = null
) {
    val semantic = LocalTajerColors.current
    val bg = if (isIncoming) semantic.profitGreenContainer else semantic.debtRedContainer
    val fg = if (isIncoming) semantic.profitGreen else semantic.debtRed
    val arrow = if (isIncoming) Icons.Default.ArrowDownward else Icons.Default.ArrowUpward
    val sign = if (isIncoming) "+" else "-"
    val text = buildString {
        if (!labelPrefix.isNullOrBlank()) append("$labelPrefix ")
        append(sign)
        append(MoneyMath.formatMoney(kotlin.math.abs(amount), currency))
    }

    Surface(
        color = bg,
        shape = RoundedCornerShape(10.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = arrow,
                contentDescription = if (isIncoming) "مبلغ داخل" else "مبلغ خارج",
                tint = fg,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.tabularNumbers().copy(fontWeight = FontWeight.Bold),
                color = fg,
                maxLines = 1
            )
        }
    }
}

@Composable
fun OverflowMenuButton(
    actions: List<OverflowMenuAction>,
    testTag: String = "overflow_menu_btn",
    contentDescription: String = "القائمة المخفية والخيارات"
) {
    if (actions.isEmpty()) return
    var expanded by remember { mutableStateOf(false) }
    Box {
        IconButton(
            onClick = { expanded = true },
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag(testTag)
        ) {
            Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            actions.forEach { action ->
                DropdownMenuItem(
                    modifier = Modifier.heightIn(min = 48.dp),
                    text = {
                        Text(
                            text = action.label,
                            color = if (action.isDestructive) LocalTajerColors.current.debtRed else MaterialTheme.colorScheme.onSurface
                        )
                    },
                    leadingIcon = action.icon?.let { ic ->
                        {
                            Icon(
                                imageVector = ic,
                                contentDescription = null,
                                tint = action.iconTint
                                    ?: if (action.isDestructive) LocalTajerColors.current.debtRed else MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    onClick = {
                        expanded = false
                        action.onClick()
                    }
                )
            }
        }
    }
}

@Composable
fun TajerSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    testTag: String = "search_input",
    modifier: Modifier = Modifier,
    onSubmitAction: (() -> Unit)? = null
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier
            .fillMaxWidth()
            .testTag(testTag),
        placeholder = { Text(placeholder, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "بحث") },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Default.Close, contentDescription = "مسح البحث")
                }
            }
        },
        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
            imeAction = if (onSubmitAction != null) androidx.compose.ui.text.input.ImeAction.Search else androidx.compose.ui.text.input.ImeAction.Done
        ),
        keyboardActions = androidx.compose.foundation.text.KeyboardActions(
            onSearch = { onSubmitAction?.invoke() },
            onDone = { onSubmitAction?.invoke() }
        ),
        singleLine = true,
        shape = MaterialTheme.shapes.medium
    )
}

@Composable
fun BalanceBadge(
    amount: Double,
    currency: String,
    positiveMeansDebt: Boolean = true
) {
    val semantic = LocalTajerColors.current
    val (bg, fg) = when {
        MoneyMath.isZero(amount) -> semantic.subtleSurface to MaterialTheme.colorScheme.onSurfaceVariant
        (amount > 0 && positiveMeansDebt) || (amount < 0 && !positiveMeansDebt) ->
            semantic.debtRedContainer to semantic.debtRed
        else -> semantic.profitGreenContainer to semantic.profitGreen
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(10.dp)
    ) {
        Text(
            text = MoneyMath.formatMoney(amount, currency),
            style = MaterialTheme.typography.labelLarge.tabularNumbers().copy(fontWeight = FontWeight.Bold),
            color = fg,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            maxLines = 1
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompactDateSearchPanel(
    visible: Boolean,
    period: ReportPeriod,
    customDateMillis: Long,
    onPeriodChange: (ReportPeriod) -> Unit,
    onCustomDateSelect: (Long) -> Unit,
    customFromMillis: Long = MoneyMath.startOfMonthMillis(),
    customToMillis: Long = MoneyMath.startOfTodayMillis(),
    onCustomRangeSelect: (Long, Long) -> Unit = { _, _ -> },
    searchQuery: String? = null,
    onSearchChange: ((String) -> Unit)? = null,
    searchPlaceholder: String = "ابحث هنا...",
    showDateFilters: Boolean = true,
    testTagPrefix: String = "section"
) {
    val s = LocalTajerStrings.current
    var showDatePicker by remember { mutableStateOf(false) }
    var showRangeDialog by remember { mutableStateOf(false) }
    var pickingRangeField by remember { mutableStateOf<String?>(null) } // "FROM" or "TO"
    var draftFromMillis by remember(customFromMillis) { mutableStateOf(customFromMillis) }
    var draftToMillis by remember(customToMillis) { mutableStateOf(customToMillis) }

    AnimatedVisibility(visible = visible) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp,
            border = BorderStroke(1.dp, LocalTajerColors.current.cardBorder),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (searchQuery != null && onSearchChange != null) {
                    TajerSearchBar(
                        query = searchQuery,
                        onQueryChange = onSearchChange,
                        placeholder = searchPlaceholder,
                        testTag = "${testTagPrefix}_search_input"
                    )
                }
                if (showDateFilters) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val periodsOrder = listOf(
                            ReportPeriod.TODAY,
                            ReportPeriod.WEEK,
                            ReportPeriod.MONTH,
                            ReportPeriod.YEAR,
                            ReportPeriod.SPECIFIC_DATE,
                            ReportPeriod.CUSTOM_RANGE,
                            ReportPeriod.ALL
                        )
                        periodsOrder.forEach { p ->
                            val isSelected = period == p
                            val chipLabel = when {
                                p == ReportPeriod.SPECIFIC_DATE && isSelected ->
                                    "${p.localizedLabel(s)} (${MoneyMath.formatDate(customDateMillis)})"
                                p == ReportPeriod.CUSTOM_RANGE && isSelected ->
                                    "${MoneyMath.formatDate(minOf(customFromMillis, customToMillis))} - ${MoneyMath.formatDate(maxOf(customFromMillis, customToMillis))}"
                                else -> p.localizedLabel(s)
                            }
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    when (p) {
                                        ReportPeriod.SPECIFIC_DATE -> showDatePicker = true
                                        ReportPeriod.CUSTOM_RANGE -> {
                                            draftFromMillis = customFromMillis
                                            draftToMillis = customToMillis
                                            showRangeDialog = true
                                        }
                                        else -> onPeriodChange(p)
                                    }
                                },
                                label = { Text(chipLabel, maxLines = 1) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("${testTagPrefix}_period_${p.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = customDateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { onCustomDateSelect(it) }
                        showDatePicker = false
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("اختيار")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDatePicker = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(s.cancel)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showRangeDialog) {
        val normFrom = minOf(draftFromMillis, draftToMillis)
        val normTo = maxOf(draftFromMillis, draftToMillis)
        AlertDialog(
            onDismissRequest = { showRangeDialog = false },
            title = { Text("تحديد فترة البحث (${s.periodCustomRange})") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "اختر تاريخ البداية والنهاية لتصفية السجلات والتقارير بدقة:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        onClick = { pickingRangeField = "FROM" },
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("${testTagPrefix}_range_from_btn")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("من تاريخ:", style = MaterialTheme.typography.labelLarge)
                            Text(
                                MoneyMath.formatDate(normFrom),
                                style = MaterialTheme.typography.titleSmall.tabularNumbers(),
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Surface(
                        onClick = { pickingRangeField = "TO" },
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("${testTagPrefix}_range_to_btn")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("إلى تاريخ:", style = MaterialTheme.typography.labelLarge)
                            Text(
                                MoneyMath.formatDate(normTo),
                                style = MaterialTheme.typography.titleSmall.tabularNumbers(),
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCustomRangeSelect(normFrom, normTo)
                        showRangeDialog = false
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("${testTagPrefix}_range_apply_btn")
                ) {
                    Text("تطبيق الفترة")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showRangeDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(s.cancel)
                }
            }
        )
    }

    if (pickingRangeField != null) {
        val isFrom = pickingRangeField == "FROM"
        val rangeDateState = rememberDatePickerState(
            initialSelectedDateMillis = if (isFrom) draftFromMillis else draftToMillis
        )
        DatePickerDialog(
            onDismissRequest = { pickingRangeField = null },
            confirmButton = {
                TextButton(
                    onClick = {
                        rangeDateState.selectedDateMillis?.let { chosen ->
                            if (isFrom) draftFromMillis = chosen else draftToMillis = chosen
                        }
                        pickingRangeField = null
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("تأكيد")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { pickingRangeField = null },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(s.cancel)
                }
            }
        ) {
            DatePicker(state = rangeDateState)
        }
    }
}

@Composable
fun StatementLedgerHeader(
    col1Date: String = "التاريخ",
    col2Statement: String = "البيان",
    col3Movement: String = "الحركة",
    col4Balance: String = "الرصيد",
    modifier: Modifier = Modifier
) {
    val semantic = LocalTajerColors.current
    Surface(
        color = semantic.subtleSurface,
        border = BorderStroke(1.dp, semantic.cardBorder),
        shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, end = 6.dp, top = 9.dp, bottom = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = col1Date,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.width(66.dp),
                maxLines = 1
            )
            Text(
                text = col2Statement,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1.35f),
                maxLines = 1
            )
            Text(
                text = col3Movement,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(0.9f),
                maxLines = 1
            )
            Text(
                text = col4Balance,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(0.95f),
                maxLines = 1
            )
            Spacer(modifier = Modifier.width(40.dp))
        }
    }
}

@Composable
fun StatementLedgerRow(
    dateText: String,
    statementTitle: String,
    movementText: String,
    balanceText: String,
    modifier: Modifier = Modifier,
    docTag: String? = null,
    statementSubtitle: String? = null,
    movementColor: Color = MaterialTheme.colorScheme.onSurface,
    balanceColor: Color = MaterialTheme.colorScheme.onSurface,
    rowBackground: Color = MaterialTheme.colorScheme.surface,
    actions: List<OverflowMenuAction> = emptyList(),
    testTag: String = "statement_row",
    onRowClick: (() -> Unit)? = null
) {
    val semantic = LocalTajerColors.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(rowBackground)
            .let { base ->
                if (onRowClick != null) base.clickable(onClick = onRowClick) else base
            }
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .padding(start = 10.dp, end = 2.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Column(modifier = Modifier.width(66.dp)) {
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
                if (!docTag.isNullOrBlank()) {
                    Text(
                        text = docTag,
                        style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Column(modifier = Modifier.weight(1.35f)) {
                Text(
                    text = statementTitle,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (!statementSubtitle.isNullOrBlank()) {
                    Text(
                        text = statementSubtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Text(
                text = movementText,
                style = MaterialTheme.typography.labelMedium.tabularNumbers(),
                fontWeight = FontWeight.SemiBold,
                color = movementColor,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(0.9f),
                maxLines = 2
            )
            Text(
                text = balanceText,
                style = MaterialTheme.typography.labelMedium.tabularNumbers(),
                fontWeight = FontWeight.Bold,
                color = balanceColor,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(0.95f),
                maxLines = 2
            )
            if (actions.isNotEmpty()) {
                OverflowMenuButton(
                    actions = actions,
                    testTag = "${testTag}_menu",
                    contentDescription = "خيارات السجل"
                )
            } else {
                Spacer(modifier = Modifier.width(40.dp))
            }
        }
        HorizontalDivider(color = semantic.cardBorder.copy(alpha = 0.7f))
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    showIcon: Boolean = true
) {
    val semantic = LocalTajerColors.current
    TajerCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (showIcon) {
                RealisticIconBadge(
                    icon = icon,
                    iconTint = MaterialTheme.colorScheme.primary,
                    containerColor = semantic.infoBlueContainer,
                    size = 60.dp,
                    iconSize = 32.dp
                )
                Spacer(modifier = Modifier.height(14.dp))
            }
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun LoadMoreFooter(
    itemCount: Int,
    onLoadMore: () -> Unit
) {
    if (itemCount >= 30) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            OutlinedButton(
                onClick = onLoadMore,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("عرض المزيد ($itemCount)")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomizeSectionHiddenMenuDialog(
    section: AppSectionKey,
    activityType: ActivityType,
    uiConfig: ActivityUiConfig,
    onSaveConfig: (ActivityUiConfig) -> Unit,
    onDismiss: () -> Unit
) {
    var draft by remember(uiConfig, section) { mutableStateOf(uiConfig) }

    val sectionCategory = when (section) {
        AppSectionKey.DASHBOARD -> FeatureCategory.DASHBOARD
        AppSectionKey.POS -> FeatureCategory.POS
        AppSectionKey.ACCOUNTS -> FeatureCategory.ACCOUNTS
        AppSectionKey.INVENTORY -> FeatureCategory.INVENTORY
        else -> FeatureCategory.REPORTS_MESSAGING
    }
    val sectionFeatures = remember(sectionCategory) {
        AppFeatureKey.entries.filter { it.category == sectionCategory }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.Tune, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
        title = { Text("تخصيص القائمة المخفية ⋮ (${section.titleAr})") },
        text = {
            LazyColumn(
                modifier = Modifier.heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text(
                        "أضف أي اختصار أو ميزة من التطبيق إلى القائمة المخفية ⋮ لهذا القسم، أو تحكم في ظهور عناصره:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                item {
                    Text(
                        "اختصارات إضافية في القائمة المخفية لهذا القسم:",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                items(HiddenMenuShortcut.entries, key = { it.code }) { sc ->
                    val checked = draft.hasShortcutInSection(section, sc)
                    Surface(
                        onClick = { draft = draft.toggleShortcutInSection(section, sc) },
                        color = if (checked) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { draft = draft.toggleShortcutInSection(section, sc) }
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(sc.titleAr, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }

                if (sectionFeatures.isNotEmpty()) {
                    item {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        Text(
                            "عناصر قسم ${section.titleAr}:",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    items(sectionFeatures, key = { it.code }) { f ->
                        val currentPlacement = draft.placementOf(f, activityType)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(f.titleAr, style = MaterialTheme.typography.labelLarge)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                FeaturePlacement.entries.filter {
                                    it != FeaturePlacement.HIDDEN_MENU || f.supportsHiddenMenuOption
                                }.forEach { pl ->
                                    FilterChip(
                                        selected = currentPlacement == pl,
                                        onClick = { draft = draft.withPlacement(f, pl) },
                                        label = { Text(pl.titleAr) },
                                        modifier = Modifier.heightIn(min = 42.dp)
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
                onClick = {
                    onSaveConfig(draft)
                    onDismiss()
                },
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("حفظ التخصيص")
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("إلغاء")
            }
        }
    )
}
