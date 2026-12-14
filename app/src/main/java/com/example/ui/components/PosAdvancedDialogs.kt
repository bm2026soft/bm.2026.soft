package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AssignmentReturn
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PauseCircle
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.ActivityProfileEntity
import com.example.data.local.DocumentStatus
import com.example.data.local.HeldCartEntity
import com.example.data.local.InvoiceEntity
import com.example.data.local.InvoiceLineEntity
import com.example.data.local.InvoiceType
import com.example.data.local.PaymentMethod
import com.example.domain.ActivityType
import com.example.domain.LocalTajerStrings
import com.example.domain.MoneyMath
import com.example.domain.branding
import com.example.ui.InvoiceReceiptDialogState
import com.example.ui.ReturnInvoiceDialogState
import com.example.ui.theme.LocalTajerColors
import com.example.ui.theme.tabularNumbers
import com.example.ui.theme.visualSet
import com.example.util.MessagingHelper

@Composable
fun HoldCartLabelDialog(
    defaultLabel: String,
    onConfirmHold: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var label by remember { mutableStateOf(defaultLabel) }
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.PauseCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
        title = { Text("تعليق الفاتورة مؤقتاً") },
        text = {
            OutlinedTextField(
                value = label,
                onValueChange = { label = it },
                label = { Text("اسم أو رقم الطاولة / العميل") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirmHold(label)
                    onDismiss()
                },
                modifier = Modifier.heightIn(min = 48.dp)
            ) { Text("تعليق") }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) { Text("إلغاء") }
        }
    )
}

@Composable
fun HeldCartsDialog(
    heldCarts: List<HeldCartEntity>,
    onResume: (HeldCartEntity) -> Unit,
    onDelete: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("الفواتير المعلقة (${heldCarts.size})") },
        text = {
            if (heldCarts.isEmpty()) {
                Text("لا توجد فواتير معلقة حالياً.")
            } else {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 320.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(heldCarts, key = { it.id }) { h ->
                        TajerCard(onClick = {
                            onResume(h)
                            onDismiss()
                        }) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(h.label, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "${h.accountName} • ${MoneyMath.formatDateTime(h.createdAt)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = { onDelete(h.id) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "حذف", tint = LocalTajerColors.current.debtRed)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            OutlinedButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) { Text("إغلاق") }
        }
    )
}

@Composable
fun WeightCalculatorDialog(
    itemName: String,
    unitPrice: Double,
    currency: String,
    onApplyWeight: (Double) -> Unit,
    onDismiss: () -> Unit
) {
    var desiredAmountStr by remember { mutableStateOf("") }
    val amount = desiredAmountStr.toDoubleOrNull() ?: 0.0
    val computedWeight = if (unitPrice > 0.0) MoneyMath.round3(amount / unitPrice) else 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.Scale, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
        title = { Text("حاسبة الوزن بالمبلغ: $itemName") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("سعر الكيلو: ${MoneyMath.formatMoney(unitPrice, currency)}", style = MaterialTheme.typography.bodySmall)
                OutlinedTextField(
                    value = desiredAmountStr,
                    onValueChange = { desiredAmountStr = it },
                    label = { Text("المبلغ المطلوب بيعه ($currency)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "الوزن المحسوب: ${MoneyMath.formatQty(computedWeight)} كجم",
                    style = MaterialTheme.typography.titleMedium.tabularNumbers(),
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (computedWeight > 0.0) {
                        onApplyWeight(computedWeight)
                        onDismiss()
                    }
                },
                enabled = computedWeight > 0.0,
                modifier = Modifier.heightIn(min = 48.dp)
            ) { Text("اعتماد الوزن") }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) { Text("إلغاء") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PartialReturnDialog(
    activity: ActivityProfileEntity,
    state: ReturnInvoiceDialogState,
    onConfirmReturn: (parentInvoice: InvoiceEntity, lines: List<Pair<InvoiceLineEntity, Double>>, paymentMethod: String, notes: String) -> Unit,
    onDismiss: () -> Unit
) {
    val currency = activity.currencySymbol
    val qtyMap = remember(state.parentInvoice.id) {
        mutableStateMapOf<Long, String>().apply {
            state.originalLines.forEach { put(it.id, MoneyMath.formatQty(it.quantity).replace(",", "")) }
        }
    }
    var refundMethod by remember {
        mutableStateOf(
            if (state.parentInvoice.accountId != null && state.parentInvoice.remainingAmount > 0) PaymentMethod.CREDIT
            else PaymentMethod.CASH
        )
    }
    var notes by remember { mutableStateOf("") }

    val refundTotal = state.originalLines.sumOf { line ->
        val q = (qtyMap[line.id]?.toDoubleOrNull() ?: 0.0).coerceIn(0.0, line.quantity)
        MoneyMath.multiply(q, line.unitPrice)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.AssignmentReturn, contentDescription = null, tint = LocalTajerColors.current.debtRed) },
        title = { Text("مرتجع من الفاتورة ${state.parentInvoice.invoiceNumber}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 260.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(state.originalLines, key = { it.id }) { l ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(l.itemNameSnapshot, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "الأصل: ${MoneyMath.formatQty(l.quantity)} ${l.unitSnapshot} × ${MoneyMath.formatPlainNumber(l.unitPrice)}",
                                    style = MaterialTheme.typography.labelSmall.tabularNumbers()
                                )
                            }
                            OutlinedTextField(
                                value = qtyMap[l.id] ?: "0",
                                onValueChange = { qtyMap[l.id] = it },
                                label = { Text("مرتجع") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.width(96.dp)
                            )
                        }
                    }
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = refundMethod == PaymentMethod.CASH,
                        onClick = { refundMethod = PaymentMethod.CASH },
                        label = { Text("استرداد نقدي") }
                    )
                    FilterChip(
                        selected = refundMethod == PaymentMethod.CARD_BANK,
                        onClick = { refundMethod = PaymentMethod.CARD_BANK },
                        label = { Text("شبكة / بنكي") }
                    )
                    if (state.parentInvoice.accountId != null) {
                        FilterChip(
                            selected = refundMethod == PaymentMethod.CREDIT,
                            onClick = { refundMethod = PaymentMethod.CREDIT },
                            label = { Text("خصم من رصيد العميل") }
                        )
                    }
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("سبب المرتجع") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "قيمة المرتجع: ${MoneyMath.formatMoney(refundTotal, currency)}",
                    style = MaterialTheme.typography.titleSmall.tabularNumbers(),
                    color = LocalTajerColors.current.debtRed,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val pairs = state.originalLines.map { l ->
                        val q = (qtyMap[l.id]?.toDoubleOrNull() ?: 0.0).coerceIn(0.0, l.quantity)
                        l to q
                    }
                    onConfirmReturn(state.parentInvoice, pairs, refundMethod, notes)
                },
                enabled = refundTotal > 0.005,
                modifier = Modifier.heightIn(min = 48.dp)
            ) { Text("اعتماد المرتجع") }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) { Text("إلغاء") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InvoiceReceiptDialog(
    state: InvoiceReceiptDialogState,
    activity: ActivityProfileEntity,
    defaultWidthMm: Int = 80,
    onExportPdf: (Long) -> Unit = {},
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val s = LocalTajerStrings.current
    val semantic = LocalTajerColors.current
    val actType = ActivityType.fromCode(activity.activityType)
    val branding = remember(actType) { actType.branding() }
    val visuals = actType.visualSet()
    val inv = state.invoice
    val currency = activity.currencySymbol
    var printWidthMm by remember(defaultWidthMm) { mutableStateOf(defaultWidthMm) }

    val docTitle = when {
        inv.status == DocumentStatus.QUOTATION -> "${branding.quotationTitle} • ${inv.invoiceNumber}"
        inv.isReturn -> "${branding.returnReceiptTitle} • ${inv.invoiceNumber}"
        inv.invoiceType == InvoiceType.PURCHASE -> "${branding.purchaseReceiptTitle} • ${inv.invoiceNumber}"
        inv.invoiceType == InvoiceType.SPOILAGE -> "إشعار تالف وهالك • ${inv.invoiceNumber}"
        else -> "${branding.receiptTitle} • ${inv.invoiceNumber}"
    }
    val isOutflow = inv.invoiceType == InvoiceType.PURCHASE || inv.invoiceType == InvoiceType.SPOILAGE || inv.isReturn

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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    RealisticIconBadge(
                        icon = visuals.receiptIcon,
                        iconTint = visuals.accentColor,
                        containerColor = Color.White,
                        size = 42.dp,
                        iconSize = 22.dp
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            activity.senderName.ifBlank { activity.businessName },
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            docTitle,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                        if (activity.phoneNumbers.isNotBlank()) {
                            Text(
                                activity.phoneNumbers,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Counterparty & Date Metadata Box
                Surface(
                    color = visuals.softContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "${branding.counterpartyLabel}: ${inv.accountNameSnapshot}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                color = visuals.accentColor.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    MessagingHelper.paymentMethodLabel(inv.paymentMethod),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = visuals.accentColor,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Text(
                            "التاريخ: ${MoneyMath.formatDateTime(inv.createdAt)} • ${branding.badgeTag}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Itemized Lines
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    state.lines.forEachIndexed { idx, l ->
                        Surface(
                            color = if (idx % 2 == 0) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f) else Color.Transparent,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(l.itemNameSnapshot, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                    Text(
                                        "${MoneyMath.formatQty(l.quantity)} ${l.unitSnapshot} × ${MoneyMath.formatPlainNumber(l.unitPrice)}",
                                        style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    MoneyMath.formatMoney(l.lineTotal, currency),
                                    style = MaterialTheme.typography.bodyMedium.tabularNumbers(),
                                    fontWeight = FontWeight.Bold,
                                    color = if (isOutflow) semantic.debtRed else semantic.profitGreen
                                )
                            }
                        }
                    }
                }

                HorizontalDivider()

                // Summary KPI Surface
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (inv.vatAmount > 0) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("الضريبة (VAT)", style = MaterialTheme.typography.bodySmall)
                                Text(MoneyMath.formatMoney(inv.vatAmount, currency), style = MaterialTheme.typography.bodySmall.tabularNumbers())
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                if (isOutflow) "الإجمالي (خرج)" else "الإجمالي الصافي (دخل)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                MoneyMath.formatMoney(inv.totalAmount, currency),
                                style = MaterialTheme.typography.titleMedium.tabularNumbers(),
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isOutflow) semantic.debtRed else semantic.profitGreen
                            )
                        }
                        if (inv.status != DocumentStatus.QUOTATION) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("المدفوع", style = MaterialTheme.typography.bodySmall)
                                Text(
                                    MoneyMath.formatMoney(inv.paidAmount, currency),
                                    style = MaterialTheme.typography.bodySmall.tabularNumbers(),
                                    fontWeight = FontWeight.SemiBold,
                                    color = semantic.profitGreen
                                )
                            }
                            if (inv.remainingAmount > 0.005) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("المتبقي بالذمة", style = MaterialTheme.typography.bodySmall, color = semantic.debtRed)
                                    Text(
                                        MoneyMath.formatMoney(inv.remainingAmount, currency),
                                        style = MaterialTheme.typography.bodySmall.tabularNumbers(),
                                        color = semantic.debtRed,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            if (inv.cashReceived > inv.paidAmount && inv.cashReceived > 0.0) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("الباقي للعميل", style = MaterialTheme.typography.bodySmall, color = semantic.profitGreen)
                                    Text(
                                        MoneyMath.formatMoney(MoneyMath.subtract(inv.cashReceived, inv.paidAmount), currency),
                                        style = MaterialTheme.typography.bodySmall.tabularNumbers(),
                                        color = semantic.profitGreen,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            if (inv.paymentCurrency.isNotBlank() &&
                                !inv.paymentCurrency.equals(currency, ignoreCase = true) &&
                                inv.foreignPaidAmount > 0.0
                            ) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(s.collectionCurrency, style = MaterialTheme.typography.bodySmall, color = visuals.accentColor)
                                    Text(
                                        "${MoneyMath.formatMoney(inv.foreignPaidAmount, inv.paymentCurrency)} @ ${MoneyMath.formatRate(inv.exchangeRateToBase)}",
                                        style = MaterialTheme.typography.bodySmall.tabularNumbers(),
                                        color = visuals.accentColor,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = printWidthMm == 58,
                        onClick = { printWidthMm = 58 },
                        label = { Text("حراري 58mm") },
                        modifier = Modifier.heightIn(min = 44.dp)
                    )
                    FilterChip(
                        selected = printWidthMm == 80,
                        onClick = { printWidthMm = 80 },
                        label = { Text("حراري 80mm") },
                        modifier = Modifier.heightIn(min = 44.dp)
                    )
                }
            }
        },
        confirmButton = {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedButton(onClick = { onExportPdf(inv.id) }, modifier = Modifier.heightIn(min = 48.dp)) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("PDF")
                }
                OutlinedButton(
                    onClick = {
                        val txt = MessagingHelper.buildWhatsAppReceiptText(activity, inv, state.lines)
                        MessagingHelper.launchWhatsApp(context, "", txt)
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("واتساب")
                }
                Button(
                    onClick = { MessagingHelper.printThermalReceipt(context, activity, inv, state.lines, printWidthMm) },
                    colors = ButtonDefaults.buttonColors(containerColor = visuals.accentColor),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("طباعة")
                }
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) { Text(s.close) }
        }
    )
}

