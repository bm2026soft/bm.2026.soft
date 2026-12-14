package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LockClock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.ActivityProfileEntity
import com.example.data.local.ShiftClosingEntity
import com.example.data.repository.DailyChartStat
import com.example.data.repository.DashboardMetrics
import com.example.domain.MoneyMath
import com.example.ui.theme.LocalTajerColors
import com.example.ui.theme.tabularNumbers

@Composable
fun WeeklySalesExpensesBarChart(
    points: List<DailyChartStat>,
    currency: String,
    modifier: Modifier = Modifier
) {
    val semantic = LocalTajerColors.current
    val maxVal = remember(points) {
        points.maxOfOrNull { maxOf(it.salesTotal, it.expensesTotal) }?.coerceAtLeast(10.0) ?: 10.0
    }
    val salesColor = semantic.profitGreen
    val expColor = semantic.debtRed
    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)

    TajerCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "أداء آخر 7 أيام",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendDot(color = salesColor, label = "مبيعات")
                LegendDot(color = expColor, label = "مصروفات")
            }
        }
        Spacer(Modifier.height(12.dp))

        if (points.isEmpty()) {
            Text(
                "لا توجد حركات كافية لعرض الرسم البياني.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
            ) {
                val count = points.size.coerceAtLeast(1)
                val groupWidth = size.width / count
                val barWidth = (groupWidth * 0.28f).coerceIn(6f, 26f)
                val gap = 4f
                val bottomPad = 6f
                val chartHeight = (size.height - bottomPad).coerceAtLeast(10f)

                // Horizontal baseline & mid grid line
                drawLine(
                    color = gridColor,
                    start = Offset(0f, chartHeight),
                    end = Offset(size.width, chartHeight),
                    strokeWidth = 1.5f
                )
                drawLine(
                    color = gridColor,
                    start = Offset(0f, chartHeight * 0.5f),
                    end = Offset(size.width, chartHeight * 0.5f),
                    strokeWidth = 1f
                )

                points.forEachIndexed { idx, pt ->
                    val centerX = idx * groupWidth + groupWidth / 2f
                    val salesH = ((pt.salesTotal / maxVal).toFloat() * (chartHeight - 6f)).coerceAtLeast(if (pt.salesTotal > 0) 4f else 0f)
                    val expH = ((pt.expensesTotal / maxVal).toFloat() * (chartHeight - 6f)).coerceAtLeast(if (pt.expensesTotal > 0) 4f else 0f)

                    if (salesH > 0f) {
                        drawRoundRect(
                            color = salesColor,
                            topLeft = Offset(centerX - barWidth - gap / 2f, chartHeight - salesH),
                            size = Size(barWidth, salesH),
                            cornerRadius = CornerRadius(6f, 6f)
                        )
                    }
                    if (expH > 0f) {
                        drawRoundRect(
                            color = expColor,
                            topLeft = Offset(centerX + gap / 2f, chartHeight - expH),
                            size = Size(barWidth, expH),
                            cornerRadius = CornerRadius(6f, 6f)
                        )
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                points.forEach { pt ->
                    Text(
                        text = pt.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            val weekSales = points.sumOf { it.salesTotal }
            val weekExp = points.sumOf { it.expensesTotal }
            Spacer(Modifier.height(6.dp))
            Text(
                "إجمالي 7 أيام: مبيعات ${MoneyMath.formatMoney(weekSales, currency)} • مصروفات ${MoneyMath.formatMoney(weekExp, currency)}",
                style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
fun ShiftClosingDialog(
    activity: ActivityProfileEntity,
    metrics: DashboardMetrics,
    shiftClosings: List<ShiftClosingEntity>,
    onCloseShift: (actualCash: Double, notes: String) -> Unit,
    onDismiss: () -> Unit
) {
    val currency = activity.currencySymbol
    val semantic = LocalTajerColors.current
    var actualCashStr by remember {
        mutableStateOf(MoneyMath.formatPlainNumber(metrics.cashDrawerBalance).replace(",", ""))
    }
    var notes by remember { mutableStateOf("") }
    val actualCash = actualCashStr.toDoubleOrNull() ?: 0.0
    val variance = MoneyMath.subtract(actualCash, metrics.cashDrawerBalance)

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.LockClock, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
        title = { Text("إقفال الوردية (Z-Report)") },
        text = {
            LazyColumn(
                modifier = Modifier.heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    SummaryPairRow("مبيعات اليوم:", MoneyMath.formatMoney(metrics.todaySales, currency), semantic.profitGreen)
                    SummaryPairRow("متحصلات الشبكة / البنك:", MoneyMath.formatMoney(metrics.cardBankBalance, currency), MaterialTheme.colorScheme.primary)
                    SummaryPairRow("النقد المتوقع بالدرج:", MoneyMath.formatMoney(metrics.cashDrawerBalance, currency), MaterialTheme.colorScheme.onSurface)
                }
                item {
                    HorizontalDivider()
                    Spacer(Modifier.height(4.dp))
                    OutlinedTextField(
                        value = actualCashStr,
                        onValueChange = { actualCashStr = it },
                        label = { Text("النقد المعدود فعلياً بالدرج ($currency)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(6.dp))
                    val varLabel = when {
                        MoneyMath.isZero(variance) -> "مطابق تماماً (0.00)"
                        variance > 0 -> "زيادة (+${MoneyMath.formatMoney(variance, currency)})"
                        else -> "عجز (${MoneyMath.formatMoney(variance, currency)})"
                    }
                    Text(
                        text = "فارق الجرد: $varLabel",
                        style = MaterialTheme.typography.titleSmall.tabularNumbers(),
                        color = if (variance < -0.005) semantic.debtRed else semantic.profitGreen
                    )
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("ملاحظات التسليم") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (shiftClosings.isNotEmpty()) {
                    item {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        Text("سجل الإقفالات السابقة:", style = MaterialTheme.typography.labelLarge)
                    }
                    items(shiftClosings.take(5), key = { it.id }) { s ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(MoneyMath.formatDateTime(s.closedAt), style = MaterialTheme.typography.labelSmall)
                            Text(
                                "فعلي: ${MoneyMath.formatPlainNumber(s.actualCash)} (فارق ${MoneyMath.formatPlainNumber(s.variance)})",
                                style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                                color = if (s.variance < -0.005) semantic.debtRed else semantic.profitGreen
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onCloseShift(actualCash, notes)
                    onDismiss()
                },
                modifier = Modifier.heightIn(min = 48.dp)
            ) { Text("اعتماد الإقفال") }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("إغلاق")
            }
        }
    )
}

@Composable
private fun SummaryPairRow(label: String, value: String, color: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall)
        Text(
            value,
            style = MaterialTheme.typography.bodySmall.tabularNumbers(),
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}
