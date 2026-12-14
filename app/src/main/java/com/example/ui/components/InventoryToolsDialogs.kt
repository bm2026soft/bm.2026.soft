package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingCartCheckout
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.AccountEntity
import com.example.data.local.ActivityProfileEntity
import com.example.data.local.ItemEntity
import com.example.data.local.PartyType
import com.example.domain.MoneyMath
import com.example.ui.theme.LocalTajerColors
import com.example.ui.theme.tabularNumbers
import com.example.util.MessagingHelper

@Composable
fun StocktakingDialog(
    items: List<ItemEntity>,
    onSubmitStocktaking: (adjustments: List<Pair<Long, Double>>, notes: String) -> Unit,
    onDismiss: () -> Unit
) {
    val stockItems = remember(items) { items.filter { !it.isService } }
    val countedMap = remember(stockItems) {
        mutableStateMapOf<Long, String>().apply {
            stockItems.forEach { put(it.id, MoneyMath.formatQty(it.stockQuantity).replace(",", "")) }
        }
    }
    var notes by remember { mutableStateOf("") }
    val semantic = LocalTajerColors.current

    val diffCount = stockItems.count { item ->
        val entered = countedMap[item.id]?.toDoubleOrNull() ?: item.stockQuantity
        !MoneyMath.isZero(entered - item.stockQuantity)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.FactCheck, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
        title = { Text("جرد المخزون السريع") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "أدخل الكمية الفعلية على الرف لكل صنف. سيتم تسجيل التسوية في سجل التدقيق.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (stockItems.isEmpty()) {
                    Text("لا توجد أصناف مخزنية للجرد حالياً.")
                } else {
                    LazyColumn(
                        modifier = Modifier.heightIn(max = 320.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(stockItems, key = { it.id }) { item ->
                            val actual = countedMap[item.id]?.toDoubleOrNull() ?: item.stockQuantity
                            val diff = MoneyMath.round3(actual - item.stockQuantity)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.name, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "دفتري: ${MoneyMath.formatQty(item.stockQuantity)} ${item.unit}" +
                                            if (!MoneyMath.isZero(diff)) " | فرق: ${if (diff > 0) "+" else ""}${MoneyMath.formatQty(diff)}" else "",
                                        style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                                        color = when {
                                            diff < -0.005 -> semantic.debtRed
                                            diff > 0.005 -> semantic.profitGreen
                                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                }
                                OutlinedTextField(
                                    value = countedMap[item.id] ?: "",
                                    onValueChange = { countedMap[item.id] = it },
                                    label = { Text("الفعلي") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = Modifier.width(105.dp)
                                )
                            }
                            HorizontalDivider(modifier = Modifier.padding(top = 6.dp))
                        }
                    }
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("ملاحظة الجرد") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val adjustments = stockItems.mapNotNull { item ->
                        val v = countedMap[item.id]?.toDoubleOrNull() ?: return@mapNotNull null
                        item.id to v
                    }
                    onSubmitStocktaking(adjustments, notes)
                    onDismiss()
                },
                enabled = stockItems.isNotEmpty(),
                modifier = Modifier.heightIn(min = 48.dp)
            ) { Text(if (diffCount > 0) "اعتماد التسوية ($diffCount)" else "تأكيد المطابقة") }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) { Text("إلغاء") }
        }
    )
}

@Composable
fun AutoReorderDialog(
    activity: ActivityProfileEntity,
    lowStockItems: List<ItemEntity>,
    onExportPdf: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val currency = activity.currencySymbol
    val semantic = LocalTajerColors.current
    val totalEst = remember(lowStockItems) {
        lowStockItems.sumOf { item ->
            val sug = ((item.minStockAlert * 2.0) - item.stockQuantity).coerceAtLeast(5.0)
            MoneyMath.multiply(sug, item.purchasePrice)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.ShoppingCartCheckout, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
        title = { Text("قائمة طلبات الشراء (${lowStockItems.size})") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (lowStockItems.isEmpty()) {
                    Text("ممتاز! جميع الأصناف متوفرة فوق حد التنبيه.", color = semantic.profitGreen)
                } else {
                    LazyColumn(
                        modifier = Modifier.heightIn(max = 310.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(lowStockItems, key = { it.id }) { item ->
                            val sug = ((item.minStockAlert * 2.0) - item.stockQuantity).coerceAtLeast(5.0)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.name, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "متوفر: ${MoneyMath.formatQty(item.stockQuantity)} ${item.unit} • مقترح: ${MoneyMath.formatQty(sug)}",
                                        style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                                        color = semantic.debtRed
                                    )
                                }
                                Text(
                                    MoneyMath.formatMoney(MoneyMath.multiply(sug, item.purchasePrice), currency),
                                    style = MaterialTheme.typography.labelMedium.tabularNumbers(),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            HorizontalDivider(modifier = Modifier.padding(top = 4.dp))
                        }
                    }
                    Text(
                        "التكلفة التقديرية للإعادة: ${MoneyMath.formatMoney(totalEst, currency)}",
                        style = MaterialTheme.typography.titleSmall.tabularNumbers(),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        },
        confirmButton = {
            if (lowStockItems.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onExportPdf, modifier = Modifier.heightIn(min = 48.dp)) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("PDF")
                    }
                    Button(
                        onClick = {
                            val txt = MessagingHelper.buildReorderWhatsAppText(activity, lowStockItems)
                            MessagingHelper.launchWhatsApp(context, "", txt)
                        },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("واتساب للمورد")
                    }
                }
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) { Text("إغلاق") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BatchSchoolBillingDialog(
    activity: ActivityProfileEntity,
    accounts: List<AccountEntity>,
    items: List<ItemEntity>,
    onSubmitBatchFee: (groupTag: String, feeItem: ItemEntity, notes: String) -> Unit,
    onDismiss: () -> Unit
) {
    val customers = remember(accounts) { accounts.filter { it.partyType == PartyType.CUSTOMER } }
    val groups = remember(customers) {
        listOf("ALL") + customers.mapNotNull { it.groupTag.trim().takeIf { g -> g.isNotEmpty() } }.distinct()
    }
    var selectedGroup by remember { mutableStateOf("ALL") }
    var selectedItem by remember(items) { mutableStateOf(items.firstOrNull()) }
    var notes by remember { mutableStateOf("") }

    val matchingCount = remember(customers, selectedGroup) {
        if (selectedGroup == "ALL") customers.size
        else customers.count { it.groupTag.trim().equals(selectedGroup, ignoreCase = true) }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.Groups, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
        title = { Text("قيد رسوم / فاتورة جماعية") },
        text = {
            LazyColumn(
                modifier = Modifier.heightIn(max = 380.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text("1. اختر الصف / المجموعة ($matchingCount حساب مطابق):", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        groups.forEach { g ->
                            FilterChip(
                                selected = selectedGroup == g,
                                onClick = { selectedGroup = g },
                                label = { Text(if (g == "ALL") "جميع العملاء/الطلاب" else g) }
                            )
                        }
                    }
                }
                item {
                    Text("2. اختر البند أو الرسم:", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items.take(15).forEach { itItem ->
                            FilterChip(
                                selected = selectedItem?.id == itItem.id,
                                onClick = { selectedItem = itItem },
                                label = {
                                    Text("${itItem.name} (${MoneyMath.formatPlainNumber(itItem.sellingPrice)} ${activity.currencySymbol})")
                                }
                            )
                        }
                    }
                }
                item {
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("البيان / وصف القسط") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    selectedItem?.let {
                        onSubmitBatchFee(selectedGroup, it, notes)
                        onDismiss()
                    }
                },
                enabled = selectedItem != null && matchingCount > 0,
                modifier = Modifier.heightIn(min = 48.dp)
            ) { Text("قيد لـ $matchingCount حساب") }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) { Text("إلغاء") }
        }
    )
}
