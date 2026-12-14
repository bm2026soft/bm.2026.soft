package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.data.local.AccountEntity
import com.example.data.local.ActivityProfileEntity
import com.example.data.local.DocumentStatus
import com.example.data.local.InvoiceEntity
import com.example.data.local.InvoiceLineEntity
import com.example.data.local.ItemEntity
import com.example.data.local.MessageChannel
import com.example.data.local.PartyType
import com.example.data.local.PaymentMethod
import com.example.data.local.TemplateMode
import com.example.data.repository.InventoryValuationSummary
import com.example.data.repository.ProfitLossSummary
import com.example.domain.ActivityType
import com.example.domain.MoneyMath
import com.example.domain.branding
import com.example.domain.labels
import java.net.URLEncoder

object MessagingHelper {

    fun buildOrgContactFooter(activity: ActivityProfileEntity): String {
        val parts = mutableListOf<String>()
        if (activity.phoneNumbers.isNotBlank()) {
            parts.add("للتواصل: ${activity.phoneNumbers.trim()}")
        }
        if (activity.businessAddress.isNotBlank()) {
            parts.add("العنوان: ${activity.businessAddress.trim()}")
        }
        if (activity.footerNote.isNotBlank()) {
            parts.add(activity.footerNote.trim())
        }
        return if (parts.isEmpty()) "" else "\n──────────────\n" + parts.joinToString("\n")
    }

    fun renderMessage(
        templateBody: String,
        mode: String,
        account: AccountEntity,
        activity: ActivityProfileEntity,
        channel: String,
        progress: MoneyMath.AccountPaymentProgress? = null,
        thresholdPercent: Double = 50.0,
        includeOrgSignature: Boolean = true
    ): String {
        val sender = activity.senderName.ifBlank { activity.businessName }
        val actType = ActivityType.fromCode(activity.activityType)
        val actLabels = actType.labels()
        val accountTypeLabel = if (account.partyType == PartyType.SUPPLIER) {
            actLabels.supplierSingular
        } else {
            actLabels.customerSingular
        }
        val computed = progress ?: MoneyMath.computeAccountPaymentProgress(
            balance = account.balance,
            netBilledFromInvoices = account.balance,
            thresholdPercent = thresholdPercent
        )
        val rawBody = if (mode == TemplateMode.UNIFIED) {
            templateBody
                .replace("{businessName}", sender)
                .replace("{orgPhone}", activity.phoneNumbers.ifBlank { "-" })
                .replace("{orgAddress}", activity.businessAddress.ifBlank { "-" })
                .replace("{date}", MoneyMath.formatDate(System.currentTimeMillis()))
                .trim()
        } else {
            templateBody
                .replace("{name}", account.name)
                .replace("{balance}", MoneyMath.formatPlainNumber(account.balance))
                .replace("{currency}", activity.currencySymbol)
                .replace("{businessName}", sender)
                .replace("{orgPhone}", activity.phoneNumbers.ifBlank { "-" })
                .replace("{orgAddress}", activity.businessAddress.ifBlank { "-" })
                .replace("{date}", MoneyMath.formatDate(System.currentTimeMillis()))
                .replace("{totalFees}", MoneyMath.formatPlainNumber(computed.totalCharged))
                .replace("{paid}", MoneyMath.formatPlainNumber(computed.totalPaid))
                .replace("{paidPercent}", "${MoneyMath.formatPlainNumber(computed.paidPercent).removeSuffix(".00")}%")
                .replace("{remainingPercent}", "${MoneyMath.formatPlainNumber(computed.unpaidPercent).removeSuffix(".00")}%")
                .replace("{threshold}", "${thresholdPercent.toInt()}%")
                .replace("{accountType}", accountTypeLabel)
                .trim()
        }

        val trimmedTemplate = templateBody.trimStart()
        val startsWithBusinessPlaceholder = trimmedTemplate.startsWith("{businessName}") ||
            trimmedTemplate.startsWith("*{businessName}*")
        val alreadyStartsWithSender = rawBody.startsWith(sender) || rawBody.startsWith("*$sender*")

        val withHeader = if (startsWithBusinessPlaceholder || alreadyStartsWithSender) {
            rawBody
        } else {
            val header = if (channel == MessageChannel.WHATSAPP) "*$sender*\n" else "$sender\n"
            "$header$rawBody"
        }

        val hasPhoneInline = templateBody.contains("{orgPhone}")
        val footer = if (includeOrgSignature && !hasPhoneInline) buildOrgContactFooter(activity) else ""
        return withHeader + footer
    }

    fun buildGroupPhonesList(accounts: List<AccountEntity>): List<String> =
        accounts.mapNotNull { acc ->
            val raw = acc.phone.trim()
            if (raw.isEmpty()) null
            else raw.filter { it.isDigit() || it == '+' }.takeIf { it.length >= 6 }
        }.distinct()

    fun renderGroupBroadcastMessage(
        templateBody: String,
        mode: String,
        recipients: List<AccountEntity>,
        activity: ActivityProfileEntity,
        channel: String,
        thresholdPercent: Double = 50.0,
        includeOrgSignature: Boolean = true
    ): String {
        val sender = activity.senderName.ifBlank { activity.businessName }
        val actType = ActivityType.fromCode(activity.activityType)
        val branding = actType.branding()
        val hasPersonalTags = mode == TemplateMode.VARIABLE &&
            (templateBody.contains("{name}") || templateBody.contains("{balance}"))
        val body = if (!hasPersonalTags) {
            val sample = recipients.firstOrNull() ?: AccountEntity(activityId = activity.id, name = branding.counterpartyLabel)
            renderMessage(
                templateBody = templateBody,
                mode = TemplateMode.UNIFIED,
                account = sample,
                activity = activity,
                channel = channel,
                thresholdPercent = thresholdPercent,
                includeOrgSignature = includeOrgSignature
            )
        } else {
            val genericTitle = when (actType) {
                ActivityType.SCHOOL -> "أولياء الأمور الكرام"
                ActivityType.PHARMACY -> "مراجعينا الكرام"
                ActivityType.BOOKSTORE -> "عملاء المكتبة الكرام"
                else -> "عملاءنا الكرام"
            }
            val cleaned = templateBody
                .replace("{name}", genericTitle)
                .replace("{balance}", "الرصيد المستحق بحسابكم")
                .replace("{currency}", activity.currencySymbol)
                .replace("{businessName}", sender)
                .replace("{orgPhone}", activity.phoneNumbers.ifBlank { "-" })
                .replace("{orgAddress}", activity.businessAddress.ifBlank { "-" })
                .replace("{date}", MoneyMath.formatDate(System.currentTimeMillis()))
                .replace("{paidPercent}", "النسبة المسددة")
                .replace("{paid}", "المدفوع")
                .replace("{totalFees}", "إجمالي الرسوم")
                .replace("{threshold}", "${thresholdPercent.toInt()}%")
                .replace("{accountType}", actType.labels().customerSingular)
                .trim()
            val header = if (channel == MessageChannel.WHATSAPP) "*$sender — ${branding.badgeTag}*\n" else "$sender\n"
            val footer = if (includeOrgSignature) buildOrgContactFooter(activity) else ""
            (if (cleaned.startsWith(sender)) cleaned else "$header$cleaned") + footer
        }
        return body
    }

    fun launchGroupSms(context: Context, phones: List<String>, message: String): Boolean {
        if (phones.isEmpty()) return false
        return try {
            val joined = phones.joinToString(",")
            val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$joined")).apply {
                putExtra("sms_body", message)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun launchGroupWhatsAppBroadcast(context: Context, message: String): Boolean {
        return try {
            val share = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, message)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(Intent.createChooser(share, "إرسال جماعي عبر واتساب أو التطبيقات"))
            true
        } catch (_: Exception) {
            false
        }
    }

    fun launchWhatsApp(context: Context, phone: String, message: String): Boolean {
        val cleanPhone = MoneyMath.normalizePhoneForWhatsApp(phone)
        return try {
            if (cleanPhone.isNotEmpty()) {
                val encoded = URLEncoder.encode(message, "UTF-8")
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$cleanPhone?text=$encoded"))
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
                true
            } else {
                val share = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, message)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(Intent.createChooser(share, "مشاركة عبر واتساب"))
                true
            }
        } catch (_: Exception) {
            val share = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, message)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(Intent.createChooser(share, "مشاركة الرسالة")) }.isSuccess
        }
    }

    fun launchSms(context: Context, phone: String, message: String): Boolean {
        return try {
            val uri = Uri.parse("smsto:${phone.trim()}")
            val intent = Intent(Intent.ACTION_SENDTO, uri).apply {
                putExtra("sms_body", message)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun launchEmail(context: Context, email: String, subject: String = "تواصل بخصوص تاجر برو"): Boolean {
        return runCatching {
            val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$email")).apply {
                putExtra(Intent.EXTRA_SUBJECT, subject)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.isSuccess
    }

    fun launchUrl(context: Context, url: String): Boolean {
        return runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.isSuccess
    }

    fun paymentMethodLabel(method: String): String = when (method) {
        PaymentMethod.CARD_BANK -> "شبكة / تحويل بنكي"
        PaymentMethod.CREDIT -> "آجل"
        PaymentMethod.PARTIAL -> "دفع جزئي"
        else -> "نقدي"
    }

    fun buildReorderWhatsAppText(
        activity: ActivityProfileEntity,
        lowStockItems: List<ItemEntity>
    ): String {
        val sender = activity.senderName.ifBlank { activity.businessName }
        val actType = ActivityType.fromCode(activity.activityType)
        val branding = actType.branding()
        val sb = StringBuilder()
        sb.append("*$sender — طلب توريد (${branding.badgeTag})*\n")
        if (activity.phoneNumbers.isNotBlank()) {
            sb.append("للتواصل: ${activity.phoneNumbers}\n")
        }
        if (activity.businessAddress.isNotBlank()) {
            sb.append("العنوان: ${activity.businessAddress}\n")
        }
        sb.append("التاريخ: ${MoneyMath.formatDate(System.currentTimeMillis())}\n")
        sb.append("──────────────\n")
        lowStockItems.forEachIndexed { index, item ->
            val suggested = ((item.minStockAlert * 2.0) - item.stockQuantity).coerceAtLeast(5.0)
            sb.append("${index + 1}. ${item.name} — المطلوب: ${MoneyMath.formatQty(suggested)} ${item.unit}\n")
        }
        sb.append("──────────────\n")
        sb.append(activity.footerNote.ifBlank { "يرجى تأكيد التوفر والأسعار. شكراً لكم." })
        return sb.toString()
    }

    fun buildExpiryWhatsAppText(
        activity: ActivityProfileEntity,
        expiringItems: List<ItemEntity>,
        alertDays: Int
    ): String {
        val sender = activity.senderName.ifBlank { activity.businessName }
        val actType = ActivityType.fromCode(activity.activityType)
        val today = MoneyMath.startOfTodayMillis()
        val sb = StringBuilder()
        sb.append("*$sender — تنبيه الصلاحية (${actType.titleAr})*\n")
        if (activity.phoneNumbers.isNotBlank()) {
            sb.append("أرقام التواصل: ${activity.phoneNumbers}\n")
        }
        sb.append("نطاق التنبيه: خلال $alertDays يوم | التاريخ: ${MoneyMath.formatDate(System.currentTimeMillis())}\n")
        sb.append("──────────────\n")
        expiringItems.forEachIndexed { index, item ->
            val exp = item.expiryDate
            val daysLeft = if (exp != null) ((exp - today) / 86_400_000L).toInt() else 999
            val status = when {
                daysLeft < 0 -> "منتهي الصلاحية (${-daysLeft} يوم)"
                daysLeft == 0 -> "ينتهي اليوم"
                else -> "باقي $daysLeft يوم"
            }
            val expStr = exp?.let { MoneyMath.formatDate(it) } ?: "-"
            val batchStr = if (item.batchNumber.isNotBlank()) " | تشغيلة: ${item.batchNumber}" else ""
            sb.append("${index + 1}. ${item.name} — الرصيد: ${MoneyMath.formatQty(item.stockQuantity)} ${item.unit} | انتهاء: $expStr ($status)$batchStr\n")
        }
        sb.append("──────────────\n")
        sb.append(activity.footerNote.ifBlank { "يرجى المراجعة السريعة أو إجراء خصم ترويجي قبل الانتهاء." })
        return sb.toString()
    }

    fun buildWhatsAppReceiptText(
        activity: ActivityProfileEntity,
        invoice: InvoiceEntity,
        lines: List<InvoiceLineEntity>
    ): String {
        val sender = activity.senderName.ifBlank { activity.businessName }
        val actType = ActivityType.fromCode(activity.activityType)
        val branding = actType.branding()
        val docTitle = when {
            invoice.status == DocumentStatus.QUOTATION -> branding.quotationTitle
            invoice.isReturn -> branding.returnReceiptTitle
            invoice.invoiceType == com.example.data.local.InvoiceType.PURCHASE -> branding.purchaseReceiptTitle
            else -> branding.receiptTitle
        }
        val sb = StringBuilder()
        sb.append("*$sender*\n")
        sb.append("${branding.badgeTag}\n")
        if (activity.phoneNumbers.isNotBlank()) {
            sb.append("للتواصل: ${activity.phoneNumbers}\n")
        }
        if (activity.businessAddress.isNotBlank()) {
            sb.append("العنوان: ${activity.businessAddress}\n")
        }
        sb.append("──────────────\n")
        sb.append("*$docTitle* • رقم: ${invoice.invoiceNumber}\n")
        sb.append("التاريخ: ${MoneyMath.formatDateTime(invoice.createdAt)}\n")
        sb.append("${branding.counterpartyLabel}: ${invoice.accountNameSnapshot}\n")
        if (invoice.status != DocumentStatus.QUOTATION) {
            sb.append("طريقة الدفع: ${paymentMethodLabel(invoice.paymentMethod)}\n")
        }
        sb.append("──────────────\n")
        for (l in lines) {
            sb.append("• ${l.itemNameSnapshot}\n  ${MoneyMath.formatQty(l.quantity)} ${l.unitSnapshot} × ${MoneyMath.formatPlainNumber(l.unitPrice)} = ${MoneyMath.formatMoney(l.lineTotal, activity.currencySymbol)}\n")
        }
        sb.append("──────────────\n")
        sb.append("المجموع الفرعي: ${MoneyMath.formatMoney(invoice.subtotal, activity.currencySymbol)}\n")
        if (invoice.discount > 0.0) {
            sb.append("الخصم: ${MoneyMath.formatMoney(invoice.discount, activity.currencySymbol)}\n")
        }
        if (invoice.vatAmount > 0.0) {
            sb.append("الضريبة (VAT): ${MoneyMath.formatMoney(invoice.vatAmount, activity.currencySymbol)}\n")
        }
        sb.append("*الإجمالي النهائي: ${MoneyMath.formatMoney(invoice.totalAmount, activity.currencySymbol)}*\n")
        if (invoice.status != DocumentStatus.QUOTATION) {
            sb.append("المدفوع: ${MoneyMath.formatMoney(invoice.paidAmount, activity.currencySymbol)}\n")
            if (invoice.remainingAmount > 0.0) {
                sb.append("المتبقي (آجل): ${MoneyMath.formatMoney(invoice.remainingAmount, activity.currencySymbol)}\n")
            }
            if (invoice.cashReceived > invoice.paidAmount && invoice.cashReceived > 0.0) {
                val change = MoneyMath.subtract(invoice.cashReceived, invoice.paidAmount)
                sb.append("المستلم: ${MoneyMath.formatMoney(invoice.cashReceived, activity.currencySymbol)} | الباقي: ${MoneyMath.formatMoney(change, activity.currencySymbol)}\n")
            }
        }
        sb.append("\n${activity.footerNote.ifBlank { "شكراً لتعاملكم معنا • أهلاً بكم دائماً." }}")
        return sb.toString()
    }

    fun buildPeriodReportWhatsAppText(
        activity: ActivityProfileEntity,
        periodLabel: String,
        profitLoss: ProfitLossSummary,
        receivables: Double,
        payables: Double,
        inventoryValuation: InventoryValuationSummary,
        belowThresholdCount: Int,
        thresholdPercent: Double,
        expiringCount: Int,
        expiryAlertDays: Int
    ): String {
        val sender = activity.senderName.ifBlank { activity.businessName }
        val actType = ActivityType.fromCode(activity.activityType)
        val branding = actType.branding()
        val labels = actType.labels()
        val cur = activity.currencySymbol
        val sb = StringBuilder()
        sb.append("*$sender*\n")
        sb.append("${branding.comprehensiveReportTitle}\n")
        if (activity.phoneNumbers.isNotBlank()) {
            sb.append("للتواصل: ${activity.phoneNumbers}\n")
        }
        if (activity.businessAddress.isNotBlank()) {
            sb.append("العنوان: ${activity.businessAddress}\n")
        }
        sb.append("الفترة: $periodLabel | التاريخ: ${MoneyMath.formatDate(System.currentTimeMillis())}\n")
        sb.append("──────────────\n")
        sb.append("*1) خلاصة الأرباح:*\n")
        sb.append("• المبيعات / الإيرادات (دخل): ${MoneyMath.formatMoney(profitLoss.salesTotal, cur)}\n")
        sb.append("• تكلفة المباع (خرج): ${MoneyMath.formatMoney(profitLoss.cogsTotal, cur)}\n")
        sb.append("• المصروفات التشغيلية (خرج): ${MoneyMath.formatMoney(profitLoss.expensesTotal, cur)}\n")
        if (profitLoss.spoilageTotal > 0.0) {
            sb.append("• التالف والهالك: ${MoneyMath.formatMoney(profitLoss.spoilageTotal, cur)}\n")
        }
        sb.append("• *صافي المكسب:* ${MoneyMath.formatMoney(profitLoss.netProfit, cur)}\n")
        sb.append("──────────────\n")
        sb.append("*2) السيولة والحسابات:*\n")
        sb.append("• الصندوق النقدي: ${MoneyMath.formatMoney(profitLoss.cashDrawerBalance, cur)}\n")
        sb.append("• البنك / الشبكة: ${MoneyMath.formatMoney(profitLoss.cardBankBalance, cur)}\n")
        sb.append("• مستحقات لنا (${labels.customersTabTitle}): ${MoneyMath.formatMoney(receivables, cur)}\n")
        sb.append("• مستحقات علينا (${labels.suppliersTabTitle}): ${MoneyMath.formatMoney(payables, cur)}\n")
        if (actType == ActivityType.SCHOOL || belowThresholdCount > 0) {
            sb.append("• تحت حد السداد (${thresholdPercent.toInt()}%): $belowThresholdCount\n")
        }
        if (inventoryValuation.totalItemsCount > 0) {
            sb.append("──────────────\n")
            sb.append("*3) ${branding.inventorySectionTitle}:*\n")
            sb.append("• قيمة المخزون (بالتكلفة): ${MoneyMath.formatMoney(inventoryValuation.totalCostValue, cur)}\n")
            sb.append("• قيمة المخزون (بسعر البيع): ${MoneyMath.formatMoney(inventoryValuation.totalRetailValue, cur)}\n")
            sb.append("• أصناف قاربت النفاد: ${inventoryValuation.lowStockCount}\n")
            if (expiringCount > 0) {
                sb.append("• قرب انتهاء الصلاحية ($expiryAlertDays يوم): $expiringCount\n")
            }
        }
        sb.append("──────────────\n")
        sb.append(activity.footerNote.ifBlank { "تم الإصدار من تاجر برو • BM-SOFT®" })
        return sb.toString()
    }

    fun printThermalReceipt(
        context: Context,
        activity: ActivityProfileEntity,
        invoice: InvoiceEntity,
        lines: List<InvoiceLineEntity>,
        widthMm: Int
    ) {
        val widthCss = if (widthMm == 58) "58mm" else "80mm"
        val sender = activity.senderName.ifBlank { activity.businessName }
        val actType = ActivityType.fromCode(activity.activityType)
        val branding = actType.branding()
        val accentHex = branding.primaryHex
        val softBgHex = branding.softTintHex
        val docKind = when {
            invoice.status == DocumentStatus.QUOTATION -> branding.quotationTitle
            invoice.isReturn -> branding.returnReceiptTitle
            invoice.invoiceType == com.example.data.local.InvoiceType.PURCHASE -> branding.purchaseReceiptTitle
            else -> branding.receiptTitle
        }
        val rowsHtml = lines.joinToString("") { l ->
            """
            <tr>
              <td style="text-align:right;padding:5px 2px;">${l.itemNameSnapshot}<br/><span style="color:#64748b;font-size:9px;">${MoneyMath.formatQty(l.quantity)} ${l.unitSnapshot} × ${MoneyMath.formatPlainNumber(l.unitPrice)}</span></td>
              <td style="text-align:center;font-weight:bold;">${MoneyMath.formatQty(l.quantity)}</td>
              <td style="text-align:left;font-weight:bold;">${MoneyMath.formatPlainNumber(l.lineTotal)}</td>
            </tr>
            """.trimIndent()
        }
        val phoneRow = if (activity.phoneNumbers.isNotBlank()) {
            """<div class="sub">هاتف: ${activity.phoneNumbers}</div>"""
        } else ""
        val addrRow = if (activity.businessAddress.isNotBlank()) {
            """<div class="sub">${activity.businessAddress}</div>"""
        } else ""
        val vatRow = if (invoice.vatAmount > 0.0) {
            """<div class="tot"><span>الضريبة (VAT):</span><span>${MoneyMath.formatMoney(invoice.vatAmount, activity.currencySymbol)}</span></div>"""
        } else ""
        val discRow = if (invoice.discount > 0.0) {
            """<div class="tot"><span>الخصم:</span><span>-${MoneyMath.formatMoney(invoice.discount, activity.currencySymbol)}</span></div>"""
        } else ""
        val changeRow = if (invoice.cashReceived > invoice.paidAmount && invoice.cashReceived > 0.0) {
            val change = MoneyMath.subtract(invoice.cashReceived, invoice.paidAmount)
            """<div class="tot green"><span>المستلم / الباقي:</span><span>${MoneyMath.formatPlainNumber(invoice.cashReceived)} / ${MoneyMath.formatPlainNumber(change)}</span></div>"""
        } else ""
        val remRow = if (invoice.remainingAmount > 0.0) {
            """<div class="tot red"><span>المتبقي (آجل):</span><span>${MoneyMath.formatMoney(invoice.remainingAmount, activity.currencySymbol)}</span></div>"""
        } else ""
        val footerText = activity.footerNote.ifBlank { "شكراً لتعاملكم معنا • تاجر برو" }

        val html = """
            <!DOCTYPE html>
            <html dir="rtl" lang="ar">
            <head>
              <meta charset="UTF-8"/>
              <style>
                @page { size: $widthCss auto; margin: 2mm; }
                body { font-family: sans-serif; width: $widthCss; margin: 0 auto; font-size: 11px; color: #0f172a; line-height: 1.45; }
                .hero { background: $accentHex; color: #ffffff; border-radius: 8px; padding: 8px 6px; text-align: center; margin-bottom: 6px; }
                .tag { font-size: 9px; opacity: 0.9; letter-spacing: 0.3px; }
                h2 { margin: 2px 0; font-size: 14px; color: #ffffff; }
                .sub { text-align: center; font-size: 10px; color: #475569; margin-bottom: 2px; }
                .meta { background: $softBgHex; border: 1px solid ${accentHex}33; border-radius: 6px; padding: 5px 7px; margin: 6px 0; font-size: 10px; }
                .docTitle { text-align: center; font-weight: bold; color: $accentHex; font-size: 11px; margin-bottom: 3px; }
                table { width: 100%; border-collapse: collapse; margin: 6px 0; }
                th { font-size: 10px; background: $softBgHex; color: $accentHex; border-top: 1px solid $accentHex; border-bottom: 1px solid $accentHex; padding: 4px 2px; }
                td { border-bottom: 1px dashed #cbd5e1; }
                .summary { background: #f8fafc; border: 1px solid #cbd5e1; border-radius: 6px; padding: 6px 7px; margin-top: 6px; }
                .tot { display: flex; justify-content: space-between; font-size: 11px; margin: 3px 0; }
                .tot.net { font-weight: bold; font-size: 13px; color: $accentHex; border-top: 1px dashed #94a3b8; border-bottom: 1px dashed #94a3b8; padding: 4px 0; margin: 4px 0; }
                .tot.green { color: #059669; font-weight: bold; }
                .tot.red { color: #dc2626; font-weight: bold; }
                .foot { text-align: center; margin-top: 10px; font-size: 10px; color: #475569; border-top: 1px dashed #94a3b8; padding-top: 6px; }
              </style>
            </head>
            <body>
              <div class="hero">
                <div class="tag">${branding.badgeTag}</div>
                <h2>$sender</h2>
              </div>
              $phoneRow
              $addrRow
              <div class="meta">
                <div class="docTitle">$docKind</div>
                <div>رقم المستند: <b>${invoice.invoiceNumber}</b></div>
                <div>التاريخ: ${MoneyMath.formatDateTime(invoice.createdAt)}</div>
                <div>${branding.counterpartyLabel}: <b>${invoice.accountNameSnapshot}</b></div>
                <div>طريقة الدفع: ${paymentMethodLabel(invoice.paymentMethod)}</div>
              </div>
              <table>
                <thead><tr><th style="text-align:right">الصنف</th><th>الكمية</th><th style="text-align:left">القيمة</th></tr></thead>
                <tbody>$rowsHtml</tbody>
              </table>
              <div class="summary">
                <div class="tot"><span>المجموع الفرعي:</span><span>${MoneyMath.formatMoney(invoice.subtotal, activity.currencySymbol)}</span></div>
                $discRow
                $vatRow
                <div class="tot net"><span>الإجمالي النهائي:</span><span>${MoneyMath.formatMoney(invoice.totalAmount, activity.currencySymbol)}</span></div>
                <div class="tot green"><span>المدفوع:</span><span>${MoneyMath.formatMoney(invoice.paidAmount, activity.currencySymbol)}</span></div>
                $remRow
                $changeRow
              </div>
              <div class="foot">$footerText</div>
            </body>
            </html>
        """.trimIndent()

        val webView = WebView(context)
        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
                val adapter = webView.createPrintDocumentAdapter("Receipt_${invoice.invoiceNumber}")
                printManager?.print(
                    "$sender - ${invoice.invoiceNumber}",
                    adapter,
                    PrintAttributes.Builder().build()
                )
            }
        }
        webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
    }
}
