package com.example.util

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.local.AccountEntity
import com.example.data.local.ActivityProfileEntity
import com.example.data.local.DocumentStatus
import com.example.data.local.ExpenseCategoryStat
import com.example.data.local.InvoiceEntity
import com.example.data.local.InvoiceLineEntity
import com.example.data.local.InvoiceType
import com.example.data.local.ItemEntity
import com.example.data.local.PartyType
import com.example.data.local.PaymentMethod
import com.example.data.local.TopSellingItemStat
import com.example.data.repository.FinancialStatementsBundle
import com.example.data.repository.InventoryValuationSummary
import com.example.data.repository.ProfitLossSummary
import com.example.data.repository.StatementEntry
import com.example.domain.ActivityType
import com.example.domain.AppLanguage
import com.example.domain.L10n
import com.example.domain.MoneyMath
import com.example.domain.PdfColorTheme
import com.example.domain.branding
import com.example.domain.labels
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object PdfExportEngine {
    private const val PAGE_WIDTH = 595 // A4 points
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 36f
    private const val CONTENT_WIDTH = PAGE_WIDTH - 72 // 523

    private fun resolvePdfThemeColors(
        activity: ActivityProfileEntity,
        pdfTheme: PdfColorTheme
    ): Pair<Int, Int> {
        val branding = ActivityType.fromCode(activity.activityType).branding()
        return if (pdfTheme == PdfColorTheme.ACTIVITY_DEFAULT) {
            Color.parseColor(branding.primaryHex) to Color.parseColor(branding.softTintHex)
        } else {
            pdfTheme.headerArgb.toInt() to pdfTheme.tintArgb.toInt()
        }
    }

    private fun loadCairoTypeface(context: Context): Typeface =
        runCatching { ResourcesCompat.getFont(context, R.font.cairo) }.getOrNull() ?: Typeface.DEFAULT

    private fun openPdfOutputStream(context: Context, uri: Uri): java.io.OutputStream? {
        return if (uri.scheme == "file" && !uri.path.isNullOrBlank()) {
            val file = java.io.File(uri.path!!)
            file.parentFile?.mkdirs()
            java.io.FileOutputStream(file)
        } else {
            context.contentResolver.openOutputStream(uri)
        }
    }

    private fun drawRtlText(
        canvas: android.graphics.Canvas,
        text: String,
        paint: TextPaint,
        left: Float,
        top: Float,
        width: Int,
        align: Layout.Alignment = Layout.Alignment.ALIGN_NORMAL,
        isRtl: Boolean = L10n.currentLanguage.isRtl
    ): Float {
        val dir = if (isRtl) TextDirectionHeuristics.RTL else TextDirectionHeuristics.LTR
        val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, width.coerceAtLeast(20))
            .setAlignment(align)
            .setTextDirection(dir)
            .setLineSpacing(0f, 1.22f)
            .setIncludePad(false)
            .build()
        canvas.save()
        canvas.translate(left, top)
        layout.draw(canvas)
        canvas.restore()
        return layout.height.toFloat()
    }

    private fun drawBrandHeader(
        canvas: android.graphics.Canvas,
        activity: ActivityProfileEntity,
        subtitle: String,
        titlePaint: TextPaint,
        subtitlePaint: TextPaint,
        headerBgPaint: Paint,
        reportLanguage: AppLanguage = L10n.currentLanguage
    ): Float {
        val actType = ActivityType.fromCode(activity.activityType)
        val branding = actType.branding()
        val isAr = reportLanguage == AppLanguage.AR || reportLanguage == AppLanguage.UR
        val appBrand = if (isAr) "تاجر برو" else "Tajer Pro"
        val sender = activity.senderName.ifBlank { activity.businessName }
        val dateStr = MoneyMath.formatDate(System.currentTimeMillis())
        val officialLine = "$appBrand | BM-SOFT® | $sender | $dateStr"
        val contactParts = buildList {
            if (activity.phoneNumbers.isNotBlank()) {
                add(if (isAr) "للتواصل: ${activity.phoneNumbers.trim()}" else "Tel: ${activity.phoneNumbers.trim()}")
            }
            if (activity.businessAddress.isNotBlank()) add(activity.businessAddress.trim())
        }
        val contactLine = contactParts.joinToString("  |  ")
        val subLine = "$subtitle  •  ${if (isAr) branding.badgeTag else actType.code}"

        val boxHeight = if (contactLine.isNotEmpty()) 104f else 86f
        canvas.drawRoundRect(
            RectF(MARGIN, MARGIN, PAGE_WIDTH - MARGIN, MARGIN + boxHeight),
            12f,
            12f,
            headerBgPaint
        )
        // Top decorative accent pill inside header
        val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFFFFF"); alpha = 38 }
        canvas.drawRoundRect(
            RectF(MARGIN + 12f, MARGIN + 10f, PAGE_WIDTH - MARGIN - 12f, MARGIN + 34f),
            8f,
            8f,
            pillPaint
        )
        drawRtlText(
            canvas,
            officialLine,
            titlePaint.apply { textSize = 13.5f },
            MARGIN + 18f,
            MARGIN + 13f,
            CONTENT_WIDTH - 36,
            isRtl = reportLanguage.isRtl
        )
        drawRtlText(
            canvas,
            subLine,
            subtitlePaint,
            MARGIN + 16f,
            MARGIN + 44f,
            CONTENT_WIDTH - 32,
            isRtl = reportLanguage.isRtl
        )
        if (contactLine.isNotEmpty()) {
            drawRtlText(
                canvas,
                contactLine,
                subtitlePaint,
                MARGIN + 16f,
                MARGIN + 70f,
                CONTENT_WIDTH - 32,
                isRtl = reportLanguage.isRtl
            )
        }
        return MARGIN + boxHeight + 14f
    }

    private fun drawBrandedFooter(
        canvas: android.graphics.Canvas,
        activity: ActivityProfileEntity,
        pageNum: Int,
        mutedPaint: TextPaint,
        reportLanguage: AppLanguage = L10n.currentLanguage
    ) {
        val isAr = reportLanguage == AppLanguage.AR || reportLanguage == AppLanguage.UR
        val defaultBrand = if (isAr) "تاجر برو — BM-SOFT®" else "Tajer Pro — BM-SOFT®"
        val base = activity.footerNote.ifBlank { defaultBrand }
        val pageLabel = if (isAr) "صفحة $pageNum" else "Page $pageNum"
        drawRtlText(
            canvas,
            "$base • $pageLabel",
            mutedPaint,
            MARGIN,
            PAGE_HEIGHT - 28f,
            CONTENT_WIDTH,
            isRtl = reportLanguage.isRtl
        )
    }

    suspend fun exportStatementPdfToUri(
        context: Context,
        uri: Uri,
        activity: ActivityProfileEntity,
        account: AccountEntity,
        fromMillis: Long,
        toMillis: Long,
        entries: List<StatementEntry>,
        openingBalance: Double = 0.0,
        pdfTheme: PdfColorTheme = PdfColorTheme.ACTIVITY_DEFAULT
    ) = withContext(Dispatchers.IO) {
        val cairo = loadCairoTypeface(context)
        val actType = ActivityType.fromCode(activity.activityType)
        val branding = actType.branding()
        val labels = actType.labels()
        val currency = activity.currencySymbol

        val doc = PdfDocument()
        var pageNum = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
        var canvas = page.canvas

        val (brandPrimary, brandTint) = resolvePdfThemeColors(activity, pdfTheme)
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(cairo, Typeface.BOLD)
            textSize = 16f
            color = Color.WHITE
        }
        val subtitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = cairo
            textSize = 10.5f
            color = Color.parseColor("#F1F5F9")
        }
        val headingPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(cairo, Typeface.BOLD)
            textSize = 11f
            color = brandPrimary
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = cairo
            textSize = 10f
            color = Color.parseColor("#0F172A")
        }
        val mutedPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = cairo
            textSize = 9.5f
            color = Color.parseColor("#475569")
        }
        val headerBgPaint = Paint().apply { color = brandPrimary }
        val tableHeaderBgPaint = Paint().apply { color = brandTint }
        val zebraPaint = Paint().apply { color = Color.parseColor("#F8FAFC") }
        val summaryCardPaint = Paint().apply { color = brandTint }
        val linePaint = Paint().apply {
            color = Color.parseColor("#CBD5E1")
            strokeWidth = 0.8f
        }

        val partyRoleLabel = if (account.partyType == PartyType.SUPPLIER) labels.supplierSingular else labels.customerSingular
        var y = drawBrandHeader(
            canvas,
            activity,
            "${branding.statementTitle} ($partyRoleLabel)",
            titlePaint,
            subtitlePaint,
            headerBgPaint
        )

        val rangeText = if (fromMillis == 0L) {
            "الفترة: جميع الحركات حتى ${MoneyMath.formatDate(toMillis)}"
        } else {
            "الفترة: من ${MoneyMath.formatDate(fromMillis)} إلى ${MoneyMath.formatDate(toMillis)}"
        }

        val cleanOpening = MoneyMath.round2(openingBalance)
        val closingBalance = entries.lastOrNull { !it.isCancelled }?.runningBalance
            ?: if (cleanOpening != 0.0) cleanOpening else account.balance

        canvas.drawRoundRect(RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + 66f), 8f, 8f, summaryCardPaint)
        drawRtlText(canvas, "$partyRoleLabel: ${account.name}   |   الجوال: ${account.phone.ifBlank { "-" }}", headingPaint, MARGIN + 12f, y + 8f, CONTENT_WIDTH - 24)
        drawRtlText(canvas, rangeText, bodyPaint, MARGIN + 12f, y + 28f, CONTENT_WIDTH - 24)
        drawRtlText(
            canvas,
            "الرصيد الافتتاحي: ${MoneyMath.formatMoney(cleanOpening, currency)}    |    الرصيد الختامي: ${MoneyMath.formatMoney(closingBalance, currency)}",
            headingPaint,
            MARGIN + 12f,
            y + 46f,
            CONTENT_WIDTH - 24
        )
        y += 78f

        fun drawTableHeader(atY: Float): Float {
            canvas.drawRoundRect(RectF(MARGIN, atY, PAGE_WIDTH - MARGIN, atY + 28f), 6f, 6f, tableHeaderBgPaint)
            drawRtlText(canvas, "التاريخ", headingPaint, PAGE_WIDTH - MARGIN - 75f, atY + 6f, 70)
            drawRtlText(canvas, "المستند", headingPaint, PAGE_WIDTH - MARGIN - 145f, atY + 6f, 65)
            drawRtlText(canvas, "البيان", headingPaint, PAGE_WIDTH - MARGIN - 315f, atY + 6f, 165)
            drawRtlText(canvas, "مدين", headingPaint, PAGE_WIDTH - MARGIN - 385f, atY + 6f, 65)
            drawRtlText(canvas, "دائن", headingPaint, PAGE_WIDTH - MARGIN - 455f, atY + 6f, 65)
            drawRtlText(canvas, "الرصيد", headingPaint, MARGIN + 4f, atY + 6f, 65)
            canvas.drawLine(MARGIN, atY + 28f, PAGE_WIDTH - MARGIN, atY + 28f, linePaint)
            return atY + 32f
        }

        y = drawTableHeader(y)

        if (entries.isEmpty()) {
            drawRtlText(canvas, "لا توجد حركات مالية مسجلة في هذه الفترة.", mutedPaint, MARGIN, y + 8f, CONTENT_WIDTH)
        } else {
            entries.forEachIndexed { idx, e ->
                if (y > PAGE_HEIGHT - 74f) {
                    drawBrandedFooter(canvas, activity, pageNum, mutedPaint)
                    doc.finishPage(page)
                    pageNum++
                    page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
                    canvas = page.canvas
                    y = MARGIN
                    y = drawTableHeader(y)
                }
                val rowColor = if (e.isCancelled) Color.parseColor("#DC2626") else Color.parseColor("#0F172A")
                bodyPaint.color = rowColor
                val h1 = drawRtlText(canvas, MoneyMath.formatDate(e.dateMillis), bodyPaint, PAGE_WIDTH - MARGIN - 75f, y + 2f, 70)
                val h2 = drawRtlText(canvas, e.docNumber, bodyPaint, PAGE_WIDTH - MARGIN - 145f, y + 2f, 65)
                val h3 = drawRtlText(canvas, e.description, bodyPaint, PAGE_WIDTH - MARGIN - 315f, y + 2f, 165)
                val debitPaint = TextPaint(bodyPaint).apply { color = if (!e.isCancelled && e.debit > 0.0) Color.parseColor("#16A34A") else rowColor }
                val creditPaint = TextPaint(bodyPaint).apply { color = if (!e.isCancelled && e.credit > 0.0) Color.parseColor("#DC2626") else rowColor }
                val h4 = drawRtlText(canvas, MoneyMath.formatPlainNumber(e.debit), debitPaint, PAGE_WIDTH - MARGIN - 385f, y + 2f, 65)
                val h5 = drawRtlText(canvas, MoneyMath.formatPlainNumber(e.credit), creditPaint, PAGE_WIDTH - MARGIN - 455f, y + 2f, 65)
                val h6 = drawRtlText(canvas, MoneyMath.formatPlainNumber(e.runningBalance), headingPaint, MARGIN + 4f, y + 2f, 65)
                val rowH = maxOf(h1, h2, h3, h4, h5, h6, 18f)
                if (idx % 2 == 1) {
                    canvas.drawRect(MARGIN, y - 1f, PAGE_WIDTH - MARGIN, y + rowH + 3f, zebraPaint.apply { alpha = 100 })
                }
                y += rowH + 6f
                canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, linePaint)
                y += 5f
            }
        }

        drawBrandedFooter(canvas, activity, pageNum, mutedPaint)
        doc.finishPage(page)

        openPdfOutputStream(context, uri)?.use { out ->
            doc.writeTo(out)
            out.flush()
        } ?: error("تعذر فتح ملف PDF للكتابة")
        doc.close()
    }

    suspend fun exportInvoicePdfToUri(
        context: Context,
        uri: Uri,
        activity: ActivityProfileEntity,
        invoice: InvoiceEntity,
        lines: List<InvoiceLineEntity>,
        pdfTheme: PdfColorTheme = PdfColorTheme.ACTIVITY_DEFAULT
    ) = withContext(Dispatchers.IO) {
        val cairo = loadCairoTypeface(context)
        val actType = ActivityType.fromCode(activity.activityType)
        val branding = actType.branding()
        val currency = activity.currencySymbol

        val doc = PdfDocument()
        var pageNum = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
        var canvas = page.canvas

        val (brandPrimary, brandTint) = resolvePdfThemeColors(activity, pdfTheme)
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(cairo, Typeface.BOLD)
            textSize = 16f
            color = Color.WHITE
        }
        val subtitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = cairo
            textSize = 10.5f
            color = Color.parseColor("#F1F5F9")
        }
        val headingPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(cairo, Typeface.BOLD)
            textSize = 11f
            color = brandPrimary
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = cairo
            textSize = 10.5f
            color = Color.parseColor("#0F172A")
        }
        val mutedPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = cairo
            textSize = 9.5f
            color = Color.parseColor("#475569")
        }
        val headerBgPaint = Paint().apply {
            color = when {
                invoice.isReturn -> Color.parseColor("#991B1B")
                invoice.status == DocumentStatus.QUOTATION -> Color.parseColor("#B45309")
                else -> brandPrimary
            }
        }
        val tableHeaderBgPaint = Paint().apply { color = brandTint }
        val linePaint = Paint().apply {
            color = Color.parseColor("#CBD5E1")
            strokeWidth = 0.8f
        }

        val typeLabel = when {
            invoice.status == DocumentStatus.QUOTATION -> branding.quotationTitle
            invoice.isReturn -> branding.returnReceiptTitle
            invoice.invoiceType == InvoiceType.PURCHASE -> branding.purchaseReceiptTitle
            invoice.invoiceType == InvoiceType.SPOILAGE -> "سند تالف / هالك"
            else -> branding.receiptTitle
        }
        val paymentLabel = when (invoice.paymentMethod) {
            PaymentMethod.CARD_BANK -> "شبكة / تحويل بنكي"
            PaymentMethod.CREDIT -> "آجل"
            PaymentMethod.PARTIAL -> "دفع جزئي"
            else -> "نقدي"
        }

        var y = drawBrandHeader(
            canvas,
            activity,
            "$typeLabel • رقم: ${invoice.invoiceNumber}",
            titlePaint,
            subtitlePaint,
            headerBgPaint
        )
        canvas.drawRoundRect(RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + 48f), 8f, 8f, tableHeaderBgPaint)
        drawRtlText(canvas, "${branding.counterpartyLabel}: ${invoice.accountNameSnapshot}    |    الدفع: $paymentLabel", headingPaint, MARGIN + 12f, y + 8f, CONTENT_WIDTH - 24)
        drawRtlText(canvas, "التاريخ والوقت: ${MoneyMath.formatDateTime(invoice.createdAt)}", bodyPaint, MARGIN + 12f, y + 28f, CONTENT_WIDTH - 24)
        y += 56f
        if (invoice.status == DocumentStatus.CANCELLED) {
            val redPaint = TextPaint(headingPaint).apply { color = Color.parseColor("#DC2626") }
            y += drawRtlText(canvas, "الحالة: مستند ملغى — السبب: ${invoice.cancelReason.orEmpty()}", redPaint, MARGIN, y, CONTENT_WIDTH) + 6f
        }
        y += 6f

        fun drawLinesHeader(atY: Float): Float {
            canvas.drawRoundRect(RectF(MARGIN, atY, PAGE_WIDTH - MARGIN, atY + 28f), 6f, 6f, tableHeaderBgPaint)
            drawRtlText(canvas, "الصنف / البند", headingPaint, PAGE_WIDTH - MARGIN - 230f, atY + 6f, 225)
            drawRtlText(canvas, "الكمية", headingPaint, PAGE_WIDTH - MARGIN - 310f, atY + 6f, 75)
            drawRtlText(canvas, "السعر", headingPaint, PAGE_WIDTH - MARGIN - 400f, atY + 6f, 85)
            drawRtlText(canvas, "الإجمالي", headingPaint, MARGIN + 4f, atY + 6f, 110)
            canvas.drawLine(MARGIN, atY + 28f, PAGE_WIDTH - MARGIN, atY + 28f, linePaint)
            return atY + 32f
        }

        y = drawLinesHeader(y)

        for (l in lines) {
            if (y > PAGE_HEIGHT - 145f) {
                drawBrandedFooter(canvas, activity, pageNum, mutedPaint)
                doc.finishPage(page)
                pageNum++
                page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
                canvas = page.canvas
                y = MARGIN
                y = drawLinesHeader(y)
            }
            val h1 = drawRtlText(canvas, l.itemNameSnapshot, bodyPaint, PAGE_WIDTH - MARGIN - 230f, y + 2f, 225)
            val h2 = drawRtlText(canvas, "${MoneyMath.formatQty(l.quantity)} ${l.unitSnapshot}", bodyPaint, PAGE_WIDTH - MARGIN - 310f, y + 2f, 75)
            val h3 = drawRtlText(canvas, MoneyMath.formatPlainNumber(l.unitPrice), bodyPaint, PAGE_WIDTH - MARGIN - 400f, y + 2f, 85)
            val h4 = drawRtlText(canvas, MoneyMath.formatMoney(l.lineTotal, currency), headingPaint, MARGIN + 4f, y + 2f, 110)
            y += maxOf(h1, h2, h3, h4, 18f) + 6f
            canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, linePaint)
            y += 5f
        }

        y += 12f
        val totalsBoxPaint = Paint().apply { color = Color.parseColor("#F8FAFC") }
        val boxTop = y
        val extraLines = (if (invoice.discount > 0.0) 1 else 0) + (if (invoice.vatAmount > 0.0) 1 else 0) +
            (if (invoice.cashReceived > invoice.paidAmount && invoice.cashReceived > 0.0) 1 else 0) +
            (if (invoice.paymentCurrency.isNotBlank() && !invoice.paymentCurrency.equals(currency, true) && invoice.foreignPaidAmount > 0.0) 1 else 0)
        canvas.drawRoundRect(RectF(MARGIN, boxTop, PAGE_WIDTH - MARGIN, boxTop + 72f + extraLines * 22f), 10f, 10f, totalsBoxPaint)
        y += 10f
        y += drawRtlText(canvas, "المجموع الفرعي: ${MoneyMath.formatMoney(invoice.subtotal, currency)}", bodyPaint, MARGIN + 12f, y, CONTENT_WIDTH - 24) + 5f
        if (invoice.discount > 0.0) {
            y += drawRtlText(canvas, "الخصم: ${MoneyMath.formatMoney(invoice.discount, currency)}", bodyPaint, MARGIN + 12f, y, CONTENT_WIDTH - 24) + 5f
        }
        if (invoice.vatAmount > 0.0) {
            y += drawRtlText(canvas, "ضريبة القيمة المضافة: ${MoneyMath.formatMoney(invoice.vatAmount, currency)}", bodyPaint, MARGIN + 12f, y, CONTENT_WIDTH - 24) + 5f
        }
        y += drawRtlText(canvas, "الإجمالي النهائي: ${MoneyMath.formatMoney(invoice.totalAmount, currency)}", headingPaint, MARGIN + 12f, y, CONTENT_WIDTH - 24) + 6f
        if (invoice.status != DocumentStatus.QUOTATION) {
            y += drawRtlText(canvas, "المدفوع: ${MoneyMath.formatMoney(invoice.paidAmount, currency)}   |   المتبقي: ${MoneyMath.formatMoney(invoice.remainingAmount, currency)}", bodyPaint, MARGIN + 12f, y, CONTENT_WIDTH - 24) + 5f
            if (invoice.cashReceived > invoice.paidAmount && invoice.cashReceived > 0.0) {
                val change = MoneyMath.subtract(invoice.cashReceived, invoice.paidAmount)
                y += drawRtlText(canvas, "المبلغ المستلم: ${MoneyMath.formatMoney(invoice.cashReceived, currency)}   |   الباقي للعميل: ${MoneyMath.formatMoney(change, currency)}", bodyPaint, MARGIN + 12f, y, CONTENT_WIDTH - 24) + 5f
            }
            if (invoice.paymentCurrency.isNotBlank() &&
                !invoice.paymentCurrency.equals(currency, ignoreCase = true) &&
                invoice.foreignPaidAmount > 0.0
            ) {
                val s = L10n.strings()
                y += drawRtlText(
                    canvas,
                    "${s.collectionCurrency}: ${MoneyMath.formatMoney(invoice.foreignPaidAmount, invoice.paymentCurrency)} @ ${MoneyMath.formatRate(invoice.exchangeRateToBase)}",
                    headingPaint,
                    MARGIN + 12f,
                    y,
                    CONTENT_WIDTH - 24
                ) + 5f
            }
        }
        y += 14f
        drawRtlText(canvas, activity.footerNote.ifBlank { "شكراً لتعاملكم معنا • ${L10n.strings().appName}" }, mutedPaint, MARGIN, y, CONTENT_WIDTH)

        drawBrandedFooter(canvas, activity, pageNum, mutedPaint)
        doc.finishPage(page)

        openPdfOutputStream(context, uri)?.use { out ->
            doc.writeTo(out)
            out.flush()
        } ?: error("تعذر فتح ملف PDF للكتابة")
        doc.close()
    }

    suspend fun exportBarcodeLabelsPdfToUri(
        context: Context,
        uri: Uri,
        activity: ActivityProfileEntity,
        items: List<ItemEntity>
    ) = withContext(Dispatchers.IO) {
        val cairo = loadCairoTypeface(context)
        val currency = activity.currencySymbol
        val doc = PdfDocument()

        val cols = 3
        val rowsPerPage = 7
        val labelsPerPage = cols * rowsPerPage
        val cellGap = 10f
        val cellWidth = (CONTENT_WIDTH - cellGap * (cols - 1)) / cols
        val cellHeight = 96f

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = Color.parseColor("#94A3B8")
            strokeWidth = 1f
        }
        val barPaint = Paint().apply { color = Color.parseColor("#0F172A") }
        val storePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = cairo
            textSize = 8.5f
            color = Color.parseColor("#065F46")
        }
        val namePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(cairo, Typeface.BOLD)
            textSize = 10f
            color = Color.parseColor("#0F172A")
        }
        val pricePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(cairo, Typeface.BOLD)
            textSize = 12f
            color = Color.parseColor("#065F46")
        }
        val codePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.MONOSPACE
            textSize = 8.5f
            color = Color.parseColor("#334155")
            textAlign = Paint.Align.CENTER
        }

        val chunks = if (items.isEmpty()) listOf(emptyList()) else items.chunked(labelsPerPage)
        chunks.forEachIndexed { pageIdx, pageItems ->
            val page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageIdx + 1).create())
            val canvas = page.canvas

            drawRtlText(
                canvas,
                "تاجر برو — ملصقات الأسعار والباركود (${activity.businessName})",
                namePaint,
                MARGIN,
                16f,
                CONTENT_WIDTH
            )

            pageItems.forEachIndexed { idx, item ->
                val r = idx / cols
                val c = idx % cols
                val left = MARGIN + c * (cellWidth + cellGap)
                val top = 44f + r * (cellHeight + 10f)
                val rect = RectF(left, top, left + cellWidth, top + cellHeight)
                canvas.drawRoundRect(rect, 6f, 6f, borderPaint)

                drawRtlText(
                    canvas,
                    activity.businessName,
                    storePaint,
                    left + 6f,
                    top + 6f,
                    (cellWidth - 12f).toInt(),
                    Layout.Alignment.ALIGN_CENTER
                )
                drawRtlText(
                    canvas,
                    item.name.take(32),
                    namePaint,
                    left + 6f,
                    top + 20f,
                    (cellWidth - 12f).toInt(),
                    Layout.Alignment.ALIGN_CENTER
                )

                val barcodeStr = item.barcode.ifBlank { "TP-${item.id.toString().padStart(5, '0')}" }
                val barStartX = left + 18f
                val barWidthArea = cellWidth - 36f
                val barYTop = top + 48f
                val barYBot = top + 64f
                val step = (barWidthArea / (barcodeStr.length * 4).coerceAtLeast(24))
                var curX = barStartX
                barcodeStr.forEachIndexed { chIdx, ch ->
                    val bits = ch.code
                    for (b in 0..3) {
                        if (((bits shr b) and 1) == 1 || (chIdx + b) % 3 == 0) {
                            canvas.drawRect(curX, barYTop, curX + (step * 0.65f), barYBot, barPaint)
                        }
                        curX += step
                    }
                }
                canvas.drawText(barcodeStr, left + cellWidth / 2f, top + 74f, codePaint)
                drawRtlText(
                    canvas,
                    MoneyMath.formatMoney(item.sellingPrice, currency),
                    pricePaint,
                    left + 6f,
                    top + 77f,
                    (cellWidth - 12f).toInt(),
                    Layout.Alignment.ALIGN_CENTER
                )
            }
            doc.finishPage(page)
        }

        openPdfOutputStream(context, uri)?.use { out ->
            doc.writeTo(out)
            out.flush()
        } ?: error("تعذر فتح ملف PDF للكتابة")
        doc.close()
    }

    suspend fun exportReorderListPdfToUri(
        context: Context,
        uri: Uri,
        activity: ActivityProfileEntity,
        lowStockItems: List<ItemEntity>,
        pdfTheme: PdfColorTheme = PdfColorTheme.ACTIVITY_DEFAULT
    ) = withContext(Dispatchers.IO) {
        val cairo = loadCairoTypeface(context)
        val currency = activity.currencySymbol
        val (themePrimary, themeTint) = resolvePdfThemeColors(activity, pdfTheme)
        val doc = PdfDocument()
        var pageNum = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
        var canvas = page.canvas

        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(cairo, Typeface.BOLD)
            textSize = 17f
            color = Color.WHITE
        }
        val subtitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = cairo
            textSize = 10.5f
            color = Color.parseColor("#E2E8F0")
        }
        val headingPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(cairo, Typeface.BOLD)
            textSize = 11.5f
            color = themePrimary
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = cairo
            textSize = 10.5f
            color = Color.parseColor("#0F172A")
        }
        val mutedPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = cairo
            textSize = 9.5f
            color = Color.parseColor("#475569")
        }
        val headerBgPaint = Paint().apply { color = themePrimary }
        val tableHeaderBgPaint = Paint().apply { color = themeTint }
        val linePaint = Paint().apply { color = Color.parseColor("#CBD5E1"); strokeWidth = 0.8f }

        var y = drawBrandHeader(
            canvas,
            activity,
            "طلب شراء وإعادة تموين (${lowStockItems.size} صنف)",
            titlePaint,
            subtitlePaint,
            headerBgPaint
        )
        y += drawRtlText(canvas, "تاريخ الطلب: ${MoneyMath.formatDateTime(System.currentTimeMillis())} • عدد الأصناف الناقصة: ${lowStockItems.size}", bodyPaint, MARGIN, y, CONTENT_WIDTH) + 10f

        canvas.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + 24f, tableHeaderBgPaint)
        drawRtlText(canvas, "الصنف", headingPaint, PAGE_WIDTH - MARGIN - 220f, y + 4f, 215)
        drawRtlText(canvas, "الرصيد الحالي", headingPaint, PAGE_WIDTH - MARGIN - 315f, y + 4f, 90)
        drawRtlText(canvas, "الكمية المقترحة", headingPaint, PAGE_WIDTH - MARGIN - 415f, y + 4f, 95)
        drawRtlText(canvas, "التكلفة التقديرية", headingPaint, MARGIN + 4f, y + 4f, 100)
        y += 28f

        var grandEst = 0.0
        for (item in lowStockItems) {
            if (y > PAGE_HEIGHT - 80f) {
                drawBrandedFooter(canvas, activity, pageNum, mutedPaint)
                doc.finishPage(page)
                pageNum++
                page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
                canvas = page.canvas
                y = MARGIN
            }
            val suggestedQty = ((item.minStockAlert * 2.0) - item.stockQuantity).coerceAtLeast(5.0)
            val estCost = MoneyMath.multiply(suggestedQty, item.purchasePrice)
            grandEst = MoneyMath.add(grandEst, estCost)
            val h1 = drawRtlText(canvas, item.name, bodyPaint, PAGE_WIDTH - MARGIN - 220f, y, 215)
            val h2 = drawRtlText(canvas, "${MoneyMath.formatQty(item.stockQuantity)} ${item.unit}", bodyPaint, PAGE_WIDTH - MARGIN - 315f, y, 90)
            val h3 = drawRtlText(canvas, "${MoneyMath.formatQty(suggestedQty)} ${item.unit}", bodyPaint, PAGE_WIDTH - MARGIN - 415f, y, 95)
            val h4 = drawRtlText(canvas, MoneyMath.formatMoney(estCost, currency), bodyPaint, MARGIN + 4f, y, 100)
            y += maxOf(h1, h2, h3, h4, 16f) + 4f
            canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, linePaint)
            y += 4f
        }
        y += 10f
        drawRtlText(canvas, "إجمالي التكلفة التقديرية للطلب: ${MoneyMath.formatMoney(grandEst, currency)}", headingPaint, MARGIN, y, CONTENT_WIDTH)
        drawBrandedFooter(canvas, activity, pageNum, mutedPaint)
        doc.finishPage(page)

        openPdfOutputStream(context, uri)?.use { out ->
            doc.writeTo(out)
            out.flush()
        } ?: error("تعذر فتح ملف PDF للكتابة")
        doc.close()
    }

    suspend fun exportAccountsBalancesPdfToUri(
        context: Context,
        uri: Uri,
        activity: ActivityProfileEntity,
        accounts: List<AccountEntity>,
        progressMap: Map<Long, MoneyMath.AccountPaymentProgress>,
        thresholdPercent: Double,
        partyFilter: String = "ALL",
        pdfTheme: PdfColorTheme = PdfColorTheme.ACTIVITY_DEFAULT
    ) = withContext(Dispatchers.IO) {
        val cairo = loadCairoTypeface(context)
        val actType = ActivityType.fromCode(activity.activityType)
        val branding = actType.branding()
        val labels = actType.labels()
        val currency = activity.currencySymbol

        val scoped = accounts.filter {
            when (partyFilter) {
                PartyType.CUSTOMER -> it.partyType == PartyType.CUSTOMER
                PartyType.SUPPLIER -> it.partyType == PartyType.SUPPLIER
                "BELOW_THRESHOLD" -> it.partyType == PartyType.CUSTOMER && (progressMap[it.id]?.isBelowThreshold == true)
                else -> true
            }
        }.sortedByDescending { it.balance }

        val doc = PdfDocument()
        var pageNum = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
        var canvas = page.canvas

        val (brandPrimary, brandTint) = resolvePdfThemeColors(activity, pdfTheme)
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(cairo, Typeface.BOLD)
            textSize = 16f
            color = Color.WHITE
        }
        val subtitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = cairo
            textSize = 10.5f
            color = Color.parseColor("#F1F5F9")
        }
        val headingPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(cairo, Typeface.BOLD)
            textSize = 11f
            color = brandPrimary
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = cairo
            textSize = 10f
            color = Color.parseColor("#0F172A")
        }
        val mutedPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = cairo
            textSize = 9.5f
            color = Color.parseColor("#475569")
        }
        val headerBgPaint = Paint().apply { color = brandPrimary }
        val tableHeaderBgPaint = Paint().apply { color = brandTint }
        val linePaint = Paint().apply { color = Color.parseColor("#CBD5E1"); strokeWidth = 0.8f }

        val reportTitle = when {
            actType == ActivityType.SCHOOL && (partyFilter == PartyType.CUSTOMER || partyFilter == "BELOW_THRESHOLD") ->
                "${branding.balancesReportTitle} (الحد ${thresholdPercent.toInt()}%)"
            partyFilter == PartyType.CUSTOMER -> "تقرير أرصدة ${labels.customersTabTitle}"
            partyFilter == PartyType.SUPPLIER -> "تقرير أرصدة ${labels.suppliersTabTitle}"
            else -> branding.balancesReportTitle
        }

        var y = drawBrandHeader(
            canvas,
            activity,
            reportTitle,
            titlePaint,
            subtitlePaint,
            headerBgPaint
        )

        val totalCustomersDebt = scoped.filter { it.partyType == PartyType.CUSTOMER && it.balance > 0.0 }
            .sumOf { it.balance }
        val totalSuppliersDebt = scoped.filter { it.partyType == PartyType.SUPPLIER && it.balance > 0.0 }
            .sumOf { it.balance }
        val belowCount = scoped.count { it.partyType == PartyType.CUSTOMER && (progressMap[it.id]?.isBelowThreshold == true) }

        y += drawRtlText(
            canvas,
            "التاريخ: ${MoneyMath.formatDateTime(System.currentTimeMillis())}   |   عدد الحسابات: ${scoped.size}",
            bodyPaint,
            MARGIN,
            y,
            CONTENT_WIDTH
        ) + 4f
        val summaryLine = buildString {
            append("مستحقات لنا (${labels.customersTabTitle}): ${MoneyMath.formatMoney(totalCustomersDebt, currency)}")
            if (partyFilter == "ALL" || partyFilter == PartyType.SUPPLIER) {
                append("   |   مستحق للموردين: ${MoneyMath.formatMoney(totalSuppliersDebt, currency)}")
            }
            if (actType == ActivityType.SCHOOL || belowCount > 0) {
                append("   |   تحت حد السداد (${thresholdPercent.toInt()}%): $belowCount")
            }
        }
        y += drawRtlText(canvas, summaryLine, headingPaint, MARGIN, y, CONTENT_WIDTH) + 10f

        fun drawHeader(atY: Float): Float {
            canvas.drawRect(MARGIN, atY, PAGE_WIDTH - MARGIN, atY + 24f, tableHeaderBgPaint)
            drawRtlText(canvas, "الاسم", headingPaint, PAGE_WIDTH - MARGIN - 155f, atY + 4f, 150)
            drawRtlText(canvas, "النوع / الصف", headingPaint, PAGE_WIDTH - MARGIN - 250f, atY + 4f, 90)
            drawRtlText(canvas, "الجوال", headingPaint, PAGE_WIDTH - MARGIN - 345f, atY + 4f, 90)
            drawRtlText(canvas, "نسبة السداد", headingPaint, PAGE_WIDTH - MARGIN - 425f, atY + 4f, 75)
            drawRtlText(canvas, "الرصيد الحالي", headingPaint, MARGIN + 4f, atY + 4f, 90)
            canvas.drawLine(MARGIN, atY + 24f, PAGE_WIDTH - MARGIN, atY + 24f, linePaint)
            return atY + 28f
        }

        y = drawHeader(y)

        if (scoped.isEmpty()) {
            drawRtlText(canvas, "لا توجد حسابات مطابقة لعرضها في التقرير.", mutedPaint, MARGIN, y + 6f, CONTENT_WIDTH)
        } else {
            for (acc in scoped) {
                if (y > PAGE_HEIGHT - 70f) {
                    drawBrandedFooter(canvas, activity, pageNum, mutedPaint)
                    doc.finishPage(page)
                    pageNum++
                    page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
                    canvas = page.canvas
                    y = MARGIN
                    y = drawHeader(y)
                }
                val prog = progressMap[acc.id]
                val isSupplier = acc.partyType == PartyType.SUPPLIER
                val roleText = if (isSupplier) {
                    labels.supplierSingular
                } else {
                    if (acc.groupTag.isNotBlank()) acc.groupTag else labels.customerSingular
                }
                val pctText = if (!isSupplier && (prog?.totalCharged ?: 0.0) > 0.005) {
                    "${MoneyMath.formatPlainNumber(prog!!.paidPercent).removeSuffix(".00")}%"
                } else "-"

                bodyPaint.color = when {
                    prog?.isBelowThreshold == true -> Color.parseColor("#DC2626")
                    acc.balance > 0.005 -> Color.parseColor("#16A34A")
                    else -> Color.parseColor("#0F172A")
                }

                val h1 = drawRtlText(canvas, acc.name, bodyPaint, PAGE_WIDTH - MARGIN - 155f, y, 150)
                val h2 = drawRtlText(canvas, roleText, bodyPaint, PAGE_WIDTH - MARGIN - 250f, y, 90)
                val h3 = drawRtlText(canvas, acc.phone.ifBlank { "-" }, bodyPaint, PAGE_WIDTH - MARGIN - 345f, y, 90)
                val h4 = drawRtlText(canvas, pctText, bodyPaint, PAGE_WIDTH - MARGIN - 425f, y, 75)
                val h5 = drawRtlText(canvas, MoneyMath.formatMoney(acc.balance, currency), bodyPaint, MARGIN + 4f, y, 90)
                y += maxOf(h1, h2, h3, h4, h5, 16f) + 4f
                canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, linePaint)
                y += 4f
            }
        }

        drawBrandedFooter(canvas, activity, pageNum, mutedPaint)
        doc.finishPage(page)

        openPdfOutputStream(context, uri)?.use { out ->
            doc.writeTo(out)
            out.flush()
        } ?: error("تعذر فتح ملف PDF للكتابة")
        doc.close()
    }

    suspend fun exportExpiringItemsPdfToUri(
        context: Context,
        uri: Uri,
        activity: ActivityProfileEntity,
        expiringItems: List<ItemEntity>,
        alertDays: Int,
        pdfTheme: PdfColorTheme = PdfColorTheme.ACTIVITY_DEFAULT
    ) = withContext(Dispatchers.IO) {
        val cairo = loadCairoTypeface(context)
        val today = MoneyMath.startOfTodayMillis()
        val (themePrimary, themeTint) = resolvePdfThemeColors(activity, pdfTheme)
        val effectiveHeader = if (pdfTheme == PdfColorTheme.ACTIVITY_DEFAULT) Color.parseColor("#991B1B") else themePrimary
        val effectiveTint = if (pdfTheme == PdfColorTheme.ACTIVITY_DEFAULT) Color.parseColor("#FEE2E2") else themeTint
        val doc = PdfDocument()
        var pageNum = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
        var canvas = page.canvas

        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(cairo, Typeface.BOLD)
            textSize = 17f
            color = Color.WHITE
        }
        val subtitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = cairo
            textSize = 10.5f
            color = Color.parseColor("#E2E8F0")
        }
        val headingPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(cairo, Typeface.BOLD)
            textSize = 11f
            color = effectiveHeader
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = cairo
            textSize = 10f
            color = Color.parseColor("#0F172A")
        }
        val mutedPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = cairo
            textSize = 9.5f
            color = Color.parseColor("#475569")
        }
        val headerBgPaint = Paint().apply { color = effectiveHeader }
        val tableHeaderBgPaint = Paint().apply { color = effectiveTint }
        val linePaint = Paint().apply { color = Color.parseColor("#CBD5E1"); strokeWidth = 0.8f }

        var y = drawBrandHeader(
            canvas,
            activity,
            "تقرير صلاحية المنتجات (تنبيه خلال $alertDays يوم)",
            titlePaint,
            subtitlePaint,
            headerBgPaint
        )

        val expiredCount = expiringItems.count { (it.expiryDate ?: Long.MAX_VALUE) < today }
        y += drawRtlText(
            canvas,
            "التاريخ: ${MoneyMath.formatDateTime(System.currentTimeMillis())}   |   الإجمالي: ${expiringItems.size} صنف   |   منتهي الصلاحية فعلياً: $expiredCount",
            headingPaint,
            MARGIN,
            y,
            CONTENT_WIDTH
        ) + 10f

        fun drawHeader(atY: Float): Float {
            canvas.drawRect(MARGIN, atY, PAGE_WIDTH - MARGIN, atY + 24f, tableHeaderBgPaint)
            drawRtlText(canvas, "الصنف", headingPaint, PAGE_WIDTH - MARGIN - 180f, atY + 4f, 175)
            drawRtlText(canvas, "التشغيلة", headingPaint, PAGE_WIDTH - MARGIN - 265f, atY + 4f, 80)
            drawRtlText(canvas, "الكمية", headingPaint, PAGE_WIDTH - MARGIN - 345f, atY + 4f, 75)
            drawRtlText(canvas, "تاريخ الانتهاء", headingPaint, PAGE_WIDTH - MARGIN - 435f, atY + 4f, 85)
            drawRtlText(canvas, "الحالة", headingPaint, MARGIN + 4f, atY + 4f, 80)
            canvas.drawLine(MARGIN, atY + 24f, PAGE_WIDTH - MARGIN, atY + 24f, linePaint)
            return atY + 28f
        }

        y = drawHeader(y)

        if (expiringItems.isEmpty()) {
            drawRtlText(canvas, "لا توجد أصناف قريبة من انتهاء الصلاحية ضمن النطاق المحدد.", mutedPaint, MARGIN, y + 6f, CONTENT_WIDTH)
        } else {
            for (item in expiringItems) {
                if (y > PAGE_HEIGHT - 70f) {
                    drawBrandedFooter(canvas, activity, pageNum, mutedPaint)
                    doc.finishPage(page)
                    pageNum++
                    page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
                    canvas = page.canvas
                    y = MARGIN
                    y = drawHeader(y)
                }
                val exp = item.expiryDate ?: 0L
                val daysLeft = ((exp - today) / 86_400_000L).toInt()
                val statusText = when {
                    daysLeft < 0 -> "منتهي (${-daysLeft}ي)"
                    daysLeft == 0 -> "ينتهي اليوم"
                    else -> "باقي ${daysLeft} يوم"
                }
                bodyPaint.color = when {
                    daysLeft <= 0 -> Color.parseColor("#DC2626")
                    daysLeft <= 30 -> Color.parseColor("#D97706")
                    else -> Color.parseColor("#0F172A")
                }

                val h1 = drawRtlText(canvas, item.name, bodyPaint, PAGE_WIDTH - MARGIN - 180f, y, 175)
                val h2 = drawRtlText(canvas, item.batchNumber.ifBlank { "-" }, bodyPaint, PAGE_WIDTH - MARGIN - 265f, y, 80)
                val h3 = drawRtlText(canvas, "${MoneyMath.formatQty(item.stockQuantity)} ${item.unit}", bodyPaint, PAGE_WIDTH - MARGIN - 345f, y, 75)
                val h4 = drawRtlText(canvas, if (exp > 0L) MoneyMath.formatDate(exp) else "-", bodyPaint, PAGE_WIDTH - MARGIN - 435f, y, 85)
                val h5 = drawRtlText(canvas, statusText, bodyPaint, MARGIN + 4f, y, 80)
                y += maxOf(h1, h2, h3, h4, h5, 16f) + 4f
                canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, linePaint)
                y += 4f
            }
        }

        drawBrandedFooter(canvas, activity, pageNum, mutedPaint)
        doc.finishPage(page)

        openPdfOutputStream(context, uri)?.use { out ->
            doc.writeTo(out)
            out.flush()
        } ?: error("تعذر فتح ملف PDF للكتابة")
        doc.close()
    }

    suspend fun exportComprehensiveReportPdfToUri(
        context: Context,
        uri: Uri,
        activity: ActivityProfileEntity,
        periodLabel: String,
        profitLoss: ProfitLossSummary,
        expensesByCategory: List<ExpenseCategoryStat>,
        inventoryValuation: InventoryValuationSummary,
        accounts: List<AccountEntity>,
        progressMap: Map<Long, MoneyMath.AccountPaymentProgress>,
        thresholdPercent: Double,
        topItems: List<TopSellingItemStat>,
        expiringItems: List<ItemEntity>,
        expiryAlertDays: Int,
        financialStatements: FinancialStatementsBundle? = null,
        pdfTheme: PdfColorTheme = PdfColorTheme.ACTIVITY_DEFAULT
    ) = withContext(Dispatchers.IO) {
        val cairo = loadCairoTypeface(context)
        val actType = ActivityType.fromCode(activity.activityType)
        val branding = actType.branding()
        val labels = actType.labels()
        val currency = activity.currencySymbol

        val doc = PdfDocument()
        var pageNum = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
        var canvas = page.canvas

        val (brandPrimary, brandTint) = resolvePdfThemeColors(activity, pdfTheme)
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(cairo, Typeface.BOLD)
            textSize = 16f
            color = Color.WHITE
        }
        val subtitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = cairo
            textSize = 10.5f
            color = Color.parseColor("#F1F5F9")
        }
        val sectionTitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(cairo, Typeface.BOLD)
            textSize = 12f
            color = brandPrimary
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = cairo
            textSize = 10f
            color = Color.parseColor("#0F172A")
        }
        val boldBodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(cairo, Typeface.BOLD)
            textSize = 10.5f
            color = Color.parseColor("#0F172A")
        }
        val kpiLabelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = cairo
            textSize = 9.5f
            color = Color.parseColor("#334155")
        }
        val kpiValuePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(cairo, Typeface.BOLD)
            textSize = 12f
            color = brandPrimary
        }
        val mutedPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = cairo
            textSize = 9f
            color = Color.parseColor("#475569")
        }
        val headerBgPaint = Paint().apply { color = brandPrimary }
        val sectionBgPaint = Paint().apply { color = brandTint }
        val linePaint = Paint().apply { color = Color.parseColor("#CBD5E1"); strokeWidth = 0.8f }

        var y = drawBrandHeader(
            canvas,
            activity,
            "${branding.comprehensiveReportTitle} • الفترة: $periodLabel",
            titlePaint,
            subtitlePaint,
            headerBgPaint
        )

        fun ensureSpace(neededHeight: Float) {
            if (y + neededHeight > PAGE_HEIGHT - 54f) {
                drawBrandedFooter(canvas, activity, pageNum, mutedPaint)
                doc.finishPage(page)
                pageNum++
                page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
                canvas = page.canvas
                y = MARGIN
            }
        }

        fun drawSectionTitle(title: String) {
            ensureSpace(34f)
            canvas.drawRoundRect(RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + 24f), 6f, 6f, sectionBgPaint)
            drawRtlText(canvas, title, sectionTitlePaint, MARGIN + 8f, y + 4f, CONTENT_WIDTH - 16)
            y += 30f
        }

        fun drawKeyValueRow(label: String, value: String, valueColor: Int = Color.parseColor("#0F172A"), bold: Boolean = false) {
            ensureSpace(22f)
            val lPaint = if (bold) boldBodyPaint else bodyPaint
            val vPaint = TextPaint(boldBodyPaint).apply { color = valueColor }
            val h1 = drawRtlText(canvas, label, lPaint, PAGE_WIDTH - MARGIN - 310f, y, 305)
            val h2 = drawRtlText(canvas, value, vPaint, MARGIN + 4f, y, 195, Layout.Alignment.ALIGN_OPPOSITE)
            y += maxOf(h1, h2, 16f) + 4f
            canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, linePaint)
            y += 5f
        }

        y += drawRtlText(
            canvas,
            "تاريخ الإصدار: ${MoneyMath.formatDateTime(System.currentTimeMillis())}",
            mutedPaint,
            MARGIN,
            y,
            CONTENT_WIDTH
        ) + 10f

        val s = L10n.strings()
        // Executive 4 KPI Cards Row (RTL right-to-left when Arabic/Urdu, LTR otherwise)
        ensureSpace(70f)
        val totalOutflow = MoneyMath.round2(profitLoss.cogsTotal + profitLoss.expensesTotal + profitLoss.spoilageTotal)
        val totalLiquidity = if (profitLoss.currencyVaults.isNotEmpty()) {
            profitLoss.totalTreasuryInBase
        } else {
            MoneyMath.round2(profitLoss.cashDrawerBalance + profitLoss.cardBankBalance)
        }
        val boxGap = 8f
        val boxW = (CONTENT_WIDTH - boxGap * 3) / 4f
        val boxH = 56f
        val kpiBoxes = listOf(
            Triple(s.moneyIn, MoneyMath.formatMoney(profitLoss.salesTotal, currency), Color.parseColor("#DCFCE7") to Color.parseColor("#16A34A")),
            Triple(s.moneyOut, MoneyMath.formatMoney(-totalOutflow, currency), Color.parseColor("#FEE2E2") to Color.parseColor("#DC2626")),
            Triple(s.netProfitTitle, MoneyMath.formatMoney(profitLoss.netProfit, currency), (if (profitLoss.netProfit >= 0) Color.parseColor("#ECFDF5") else Color.parseColor("#FEE2E2")) to (if (profitLoss.netProfit >= 0) Color.parseColor("#065F46") else Color.parseColor("#DC2626"))),
            Triple(s.cashAndBankBox, MoneyMath.formatMoney(totalLiquidity, currency), Color.parseColor("#E0F2FE") to Color.parseColor("#0284C7"))
        )
        kpiBoxes.forEachIndexed { idx, (lbl, valStr, colors) ->
            val colIdx = if (s.language.isRtl) 3 - idx else idx
            val left = MARGIN + colIdx * (boxW + boxGap)
            val bgPaint = Paint().apply { color = colors.first }
            canvas.drawRoundRect(RectF(left, y, left + boxW, y + boxH), 8f, 8f, bgPaint)
            drawRtlText(canvas, lbl, kpiLabelPaint, left + 6f, y + 8f, (boxW - 12f).toInt(), Layout.Alignment.ALIGN_CENTER)
            kpiValuePaint.color = colors.second
            drawRtlText(canvas, valStr, kpiValuePaint, left + 6f, y + 28f, (boxW - 12f).toInt(), Layout.Alignment.ALIGN_CENTER)
        }
        y += boxH + 14f

        // 1. Profit & Loss & Cash Reconciliation
        drawSectionTitle("1. قائمة الأرباح والخسائر ومطابقة الصندوق ($periodLabel)")
        drawKeyValueRow("(+) إجمالي المبيعات / الإيرادات (دخل)", MoneyMath.formatMoney(profitLoss.salesTotal, currency), Color.parseColor("#16A34A"))
        if (profitLoss.vatCollected > 0.0) {
            drawKeyValueRow("ضريبة القيمة المضافة المحصلة (VAT)", MoneyMath.formatMoney(profitLoss.vatCollected, currency), Color.parseColor("#475569"))
        }
        drawKeyValueRow("(-) تكلفة البضاعة المباعة (خرج)", MoneyMath.formatMoney(-profitLoss.cogsTotal, currency), Color.parseColor("#DC2626"))
        drawKeyValueRow("مجمل الربح", MoneyMath.formatMoney(profitLoss.grossProfit, currency), if (profitLoss.grossProfit >= 0) Color.parseColor("#16A34A") else Color.parseColor("#DC2626"), bold = true)
        drawKeyValueRow("(-) المصروفات التشغيلية (خرج)", MoneyMath.formatMoney(-profitLoss.expensesTotal, currency), Color.parseColor("#DC2626"))
        if (profitLoss.spoilageTotal > 0.0) {
            drawKeyValueRow("(-) التالف والهالك (خرج)", MoneyMath.formatMoney(-profitLoss.spoilageTotal, currency), Color.parseColor("#DC2626"))
        }
        if (!MoneyMath.isZero(profitLoss.fxGainLossTotal)) {
            drawKeyValueRow(
                s.fxGainLossLabel,
                MoneyMath.formatMoney(profitLoss.fxGainLossTotal, currency),
                if (profitLoss.fxGainLossTotal >= 0) Color.parseColor("#16A34A") else Color.parseColor("#DC2626")
            )
        }
        drawKeyValueRow(s.netProfitTitle, MoneyMath.formatMoney(profitLoss.netProfit, currency), if (profitLoss.netProfit >= 0) Color.parseColor("#065F46") else Color.parseColor("#DC2626"), bold = true)
        drawKeyValueRow("الرصيد النقدي الفعلي بالصندوق (${currency})", MoneyMath.formatMoney(profitLoss.cashDrawerBalance, currency), Color.parseColor("#065F46"))
        drawKeyValueRow("رصيد الشبكة / التحويل البنكي (${currency})", MoneyMath.formatMoney(profitLoss.cardBankBalance, currency), Color.parseColor("#0284C7"))
        if (profitLoss.ownerDrawingsTotal > 0.0) {
            drawKeyValueRow("مسحوبات المالك والشركاء (تُخصم من الصندوق)", MoneyMath.formatMoney(-profitLoss.ownerDrawingsTotal, currency), Color.parseColor("#DC2626"))
        }
        if (profitLoss.currencyVaults.size > 1 || profitLoss.currencyVaults.any { !it.isBase }) {
            y += 6f
            drawSectionTitle(s.treasuryByCurrency)
            profitLoss.currencyVaults.forEach { vault ->
                drawKeyValueRow(
                    "${vault.symbol} (1 = ${MoneyMath.formatRate(vault.currentRateToBase)} $currency) | ${s.cashLabel}: ${MoneyMath.formatMoney(vault.cashBalance, vault.symbol)} • ${s.cardBankLabel}: ${MoneyMath.formatMoney(vault.cardBankBalance, vault.symbol)}",
                    "${MoneyMath.formatMoney(vault.totalForeign, vault.symbol)} ≈ ${MoneyMath.formatMoney(vault.equivalentInBase, currency)}",
                    if (vault.equivalentInBase >= 0) Color.parseColor("#065F46") else Color.parseColor("#DC2626")
                )
            }
            drawKeyValueRow(
                s.totalTreasuryInBase,
                MoneyMath.formatMoney(profitLoss.totalTreasuryInBase, currency),
                if (profitLoss.totalTreasuryInBase >= 0) Color.parseColor("#065F46") else Color.parseColor("#DC2626"),
                bold = true
            )
        }
        y += 8f

        // 2. Expenses Breakdown by Category
        if (expensesByCategory.isNotEmpty()) {
            drawSectionTitle("2. تحليل المصروفات حسب التصنيف ($periodLabel)")
            expensesByCategory.forEach { cat ->
                drawKeyValueRow("${cat.category} (${cat.txCount} عملية)", MoneyMath.formatMoney(-cat.totalAmount, currency), Color.parseColor("#DC2626"))
            }
            y += 8f
        }

        // 3. Customers, Suppliers & School Installments
        val customerDebtors = accounts.filter { it.partyType == PartyType.CUSTOMER && it.balance > 0.005 }.sortedByDescending { it.balance }
        val supplierCreditors = accounts.filter { it.partyType == PartyType.SUPPLIER && it.balance > 0.005 }.sortedByDescending { it.balance }
        val totalReceivables = MoneyMath.round2(customerDebtors.sumOf { it.balance })
        val totalPayables = MoneyMath.round2(supplierCreditors.sumOf { it.balance })

        drawSectionTitle("3. الذمم وأرصدة ${labels.customersTabTitle} و${labels.suppliersTabTitle}")
        drawKeyValueRow("إجمالي المستحق لنا (${customerDebtors.size} حساب)", MoneyMath.formatMoney(totalReceivables, currency), Color.parseColor("#16A34A"), bold = true)
        drawKeyValueRow("إجمالي المستحق علينا (${supplierCreditors.size} مورد)", MoneyMath.formatMoney(-totalPayables, currency), Color.parseColor("#DC2626"), bold = true)

        if (actType == ActivityType.SCHOOL) {
            val students = accounts.filter { it.partyType == PartyType.CUSTOMER }
            val totalBilled = MoneyMath.round2(students.sumOf { progressMap[it.id]?.totalCharged ?: it.balance })
            val totalCollected = MoneyMath.round2(students.sumOf { progressMap[it.id]?.totalPaid ?: 0.0 })
            val belowStudents = students.filter { progressMap[it.id]?.isBelowThreshold == true }.sortedByDescending { it.balance }
            drawKeyValueRow("إجمالي الرسوم الدراسية المقررة", MoneyMath.formatMoney(totalBilled, currency))
            drawKeyValueRow("إجمالي المحصل فعلياً من الرسوم", MoneyMath.formatMoney(totalCollected, currency), Color.parseColor("#16A34A"))
            drawKeyValueRow("الطلاب دون حد السداد (${thresholdPercent.toInt()}%): ${belowStudents.size} طالب", MoneyMath.formatMoney(belowStudents.sumOf { it.balance }, currency), Color.parseColor("#DC2626"), bold = true)
        }
        customerDebtors.take(5).forEach { acc ->
            drawKeyValueRow("• ${acc.name} (${acc.phone.ifBlank { "-" }})", MoneyMath.formatMoney(acc.balance, currency), Color.parseColor("#16A34A"))
        }
        supplierCreditors.take(5).forEach { acc ->
            drawKeyValueRow("• مورد: ${acc.name} (${acc.phone.ifBlank { "-" }})", MoneyMath.formatMoney(-acc.balance, currency), Color.parseColor("#DC2626"))
        }
        y += 8f

        // 4. Inventory Valuation & Activity Alerts
        drawSectionTitle("4. تقييم المخزون والتنبيهات (${actType.titleAr})")
        drawKeyValueRow("عدد الأصناف والخدمات المسجلة", "${inventoryValuation.totalItemsCount} (${inventoryValuation.serviceItemsCount} خدمة)")
        drawKeyValueRow("قيمة المخزون الحالية بسعر التكلفة", MoneyMath.formatMoney(inventoryValuation.totalCostValue, currency), Color.parseColor("#0F172A"))
        drawKeyValueRow("القيمة البيعية المتوقعة للمخزون", MoneyMath.formatMoney(inventoryValuation.totalRetailValue, currency), Color.parseColor("#16A34A"))
        drawKeyValueRow("هامش الربح المتوقع في المخزون", MoneyMath.formatMoney(inventoryValuation.expectedGrossMargin, currency), Color.parseColor("#065F46"), bold = true)
        drawKeyValueRow("أصناف منخفضة المخزون تحتاج طلب شراء", "${inventoryValuation.lowStockCount} صنف", if (inventoryValuation.lowStockCount > 0) Color.parseColor("#DC2626") else Color.parseColor("#16A34A"))
        if (actType == ActivityType.PHARMACY || actType == ActivityType.GROCERY || expiringItems.isNotEmpty()) {
            drawKeyValueRow("أصناف قريبة من انتهاء الصلاحية ($expiryAlertDays يوم)", "${expiringItems.size} صنف", if (expiringItems.isNotEmpty()) Color.parseColor("#DC2626") else Color.parseColor("#16A34A"))
        }
        y += 8f

        // 5. Top Selling Items
        if (topItems.isNotEmpty()) {
            drawSectionTitle("5. الأصناف والبنود الأكثر مبيعاً وربحية")
            topItems.take(8).forEach { item ->
                drawKeyValueRow(
                    "${item.itemNameSnapshot} (الكمية: ${MoneyMath.formatQty(item.totalQty)})",
                    "مبيعات ${MoneyMath.formatPlainNumber(item.totalRevenue)} | ربح ${MoneyMath.formatMoney(item.totalProfit, currency)}",
                    if (item.totalProfit >= 0) Color.parseColor("#16A34A") else Color.parseColor("#DC2626")
                )
            }
            y += 8f
        }

        // 6. Balance Sheet & Trial Balance Summary (when provided)
        if (financialStatements != null) {
            val bs = financialStatements.balanceSheet
            val tb = financialStatements.trialBalance
            drawSectionTitle("6. ملخص المركز المالي وميزان المراجعة (القيد المزدوج)")
            drawKeyValueRow(
                "إجمالي الأصول (النقدية + البنك + الذمم + المخزون)",
                MoneyMath.formatMoney(bs.totalAssets, currency),
                Color.parseColor("#16A34A"),
                bold = true
            )
            drawKeyValueRow(
                "إجمالي الالتزامات (الموردون + الضريبة + الدفعات المقدمة)",
                MoneyMath.formatMoney(bs.totalLiabilities, currency),
                Color.parseColor("#DC2626")
            )
            drawKeyValueRow(
                "إجمالي حقوق الملكية (رأس المال + الأرباح - المسحوبات)",
                MoneyMath.formatMoney(bs.totalEquity, currency),
                Color.parseColor("#065F46"),
                bold = true
            )
            drawKeyValueRow(
                "توازن الميزانية وميزان المراجعة (${tb.lines.size} حساب)",
                if (bs.isBalanced && tb.isBalanced) "متوازن 100% (مدين ${MoneyMath.formatPlainNumber(tb.totalClosingDebit)} = دائن ${MoneyMath.formatPlainNumber(tb.totalClosingCredit)})" else "تحت المراجعة",
                if (bs.isBalanced && tb.isBalanced) Color.parseColor("#16A34A") else Color.parseColor("#DC2626"),
                bold = true
            )
        }

        drawBrandedFooter(canvas, activity, pageNum, mutedPaint)
        doc.finishPage(page)

        openPdfOutputStream(context, uri)?.use { out ->
            doc.writeTo(out)
            out.flush()
        } ?: error("تعذر فتح ملف PDF للكتابة")
        doc.close()
    }

    suspend fun exportFinancialStatementsPdfToUri(
        context: Context,
        uri: Uri,
        activity: ActivityProfileEntity,
        periodLabel: String,
        statements: FinancialStatementsBundle,
        pdfTheme: PdfColorTheme = PdfColorTheme.ACTIVITY_DEFAULT
    ) = withContext(Dispatchers.IO) {
        val cairo = loadCairoTypeface(context)
        val actType = ActivityType.fromCode(activity.activityType)
        val branding = actType.branding()
        val currency = activity.currencySymbol
        val s = L10n.strings()

        val doc = PdfDocument()
        var pageNum = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
        var canvas = page.canvas

        val (brandPrimary, brandTint) = resolvePdfThemeColors(activity, pdfTheme)
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(cairo, Typeface.BOLD)
            textSize = 16f
            color = Color.WHITE
        }
        val subtitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = cairo
            textSize = 10.5f
            color = Color.parseColor("#F1F5F9")
        }
        val sectionTitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(cairo, Typeface.BOLD)
            textSize = 12f
            color = brandPrimary
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = cairo
            textSize = 9.8f
            color = Color.parseColor("#0F172A")
        }
        val boldPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(cairo, Typeface.BOLD)
            textSize = 10.2f
            color = Color.parseColor("#0F172A")
        }
        val mutedPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = cairo
            textSize = 9f
            color = Color.parseColor("#475569")
        }
        val headerBgPaint = Paint().apply { color = brandPrimary }
        val sectionBgPaint = Paint().apply { color = brandTint }
        val tableHeaderBgPaint = Paint().apply { color = Color.parseColor("#E2E8F0") }
        val linePaint = Paint().apply { color = Color.parseColor("#CBD5E1"); strokeWidth = 0.8f }

        var y = drawBrandHeader(
            canvas,
            activity,
            "${s.financialStatements} (${actType.titleAr}) • $periodLabel",
            titlePaint,
            subtitlePaint,
            headerBgPaint
        )

        fun ensureSpace(neededHeight: Float) {
            if (y + neededHeight > PAGE_HEIGHT - 54f) {
                drawBrandedFooter(canvas, activity, pageNum, mutedPaint)
                doc.finishPage(page)
                pageNum++
                page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
                canvas = page.canvas
                y = MARGIN
            }
        }

        fun drawSectionTitle(title: String) {
            ensureSpace(34f)
            canvas.drawRoundRect(RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + 24f), 6f, 6f, sectionBgPaint)
            drawRtlText(canvas, title, sectionTitlePaint, MARGIN + 8f, y + 4f, CONTENT_WIDTH - 16)
            y += 30f
        }

        fun drawKeyValueRow(label: String, value: String, valueColor: Int = Color.parseColor("#0F172A"), bold: Boolean = false) {
            ensureSpace(22f)
            val lPaint = if (bold) boldPaint else bodyPaint
            val vPaint = TextPaint(boldPaint).apply { color = valueColor }
            val h1 = drawRtlText(canvas, label, lPaint, PAGE_WIDTH - MARGIN - 315f, y, 310)
            val h2 = drawRtlText(canvas, value, vPaint, MARGIN + 4f, y, 195, Layout.Alignment.ALIGN_OPPOSITE)
            y += maxOf(h1, h2, 16f) + 4f
            canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, linePaint)
            y += 4f
        }

        y += drawRtlText(
            canvas,
            "تاريخ التقرير: ${MoneyMath.formatDateTime(System.currentTimeMillis())}  |  عدد قيود اليومية المزدوجة: ${statements.journalEntryCount}",
            mutedPaint,
            MARGIN,
            y,
            CONTENT_WIDTH
        ) + 8f

        // 1. Trial Balance Table
        val tb = statements.trialBalance
        val tbBadge = if (tb.isBalanced) s.balancedLabel else s.unbalancedLabel
        drawSectionTitle("1. ${s.trialBalance} ($tbBadge)")
        ensureSpace(26f)
        canvas.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + 22f, tableHeaderBgPaint)
        drawRtlText(canvas, "الحساب", boldPaint, PAGE_WIDTH - MARGIN - 205f, y + 3f, 200)
        drawRtlText(canvas, "حركة ${s.debitLabel}", boldPaint, PAGE_WIDTH - MARGIN - 285f, y + 3f, 75)
        drawRtlText(canvas, "حركة ${s.creditEntryLabel}", boldPaint, PAGE_WIDTH - MARGIN - 365f, y + 3f, 75)
        drawRtlText(canvas, "رصيد ${s.debitLabel}", boldPaint, PAGE_WIDTH - MARGIN - 445f, y + 3f, 75)
        drawRtlText(canvas, "رصيد ${s.creditEntryLabel}", boldPaint, MARGIN + 4f, y + 3f, 75)
        y += 26f

        if (tb.lines.isEmpty()) {
            drawRtlText(canvas, "لا توجد أرصدة أو حركات بعد.", mutedPaint, MARGIN, y, CONTENT_WIDTH)
            y += 20f
        } else {
            for (line in tb.lines) {
                ensureSpace(24f)
                val h1 = drawRtlText(canvas, "${line.accountCode} - ${line.accountNameAr}", bodyPaint, PAGE_WIDTH - MARGIN - 205f, y, 200)
                val h2 = drawRtlText(canvas, MoneyMath.formatPlainNumber(line.periodDebit), bodyPaint, PAGE_WIDTH - MARGIN - 285f, y, 75)
                val h3 = drawRtlText(canvas, MoneyMath.formatPlainNumber(line.periodCredit), bodyPaint, PAGE_WIDTH - MARGIN - 365f, y, 75)
                val h4 = drawRtlText(canvas, MoneyMath.formatPlainNumber(line.closingDebit), bodyPaint, PAGE_WIDTH - MARGIN - 445f, y, 75)
                val h5 = drawRtlText(canvas, MoneyMath.formatPlainNumber(line.closingCredit), bodyPaint, MARGIN + 4f, y, 75)
                y += maxOf(h1, h2, h3, h4, h5, 16f) + 3f
                canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, linePaint)
                y += 3f
            }
            ensureSpace(26f)
            canvas.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + 22f, sectionBgPaint)
            drawRtlText(canvas, "الإجمالي المتوازن", boldPaint, PAGE_WIDTH - MARGIN - 205f, y + 3f, 200)
            drawRtlText(canvas, MoneyMath.formatPlainNumber(tb.totalPeriodDebit), boldPaint, PAGE_WIDTH - MARGIN - 285f, y + 3f, 75)
            drawRtlText(canvas, MoneyMath.formatPlainNumber(tb.totalPeriodCredit), boldPaint, PAGE_WIDTH - MARGIN - 365f, y + 3f, 75)
            drawRtlText(canvas, MoneyMath.formatPlainNumber(tb.totalClosingDebit), boldPaint, PAGE_WIDTH - MARGIN - 445f, y + 3f, 75)
            drawRtlText(canvas, MoneyMath.formatPlainNumber(tb.totalClosingCredit), boldPaint, MARGIN + 4f, y + 3f, 75)
            y += 30f
        }

        // 2. Income Statement
        val inc = statements.incomeStatement
        drawSectionTitle("2. ${s.incomeStatement} ($periodLabel)")
        drawKeyValueRow("إجمالي المبيعات (قبل الضريبة)", MoneyMath.formatMoney(inc.grossSales, currency), Color.parseColor("#16A34A"))
        if (inc.salesReturns > 0.0) {
            drawKeyValueRow("(-) مردودات المبيعات", MoneyMath.formatMoney(-inc.salesReturns, currency), Color.parseColor("#DC2626"))
        }
        drawKeyValueRow("صافي المبيعات", MoneyMath.formatMoney(inc.netSales, currency), Color.parseColor("#065F46"), bold = true)
        drawKeyValueRow("(-) تكلفة البضاعة المباعة (COGS)", MoneyMath.formatMoney(-inc.cogs, currency), Color.parseColor("#DC2626"))
        drawKeyValueRow("مجمل الربح", MoneyMath.formatMoney(inc.grossProfit, currency), if (inc.grossProfit >= 0) Color.parseColor("#16A34A") else Color.parseColor("#DC2626"), bold = true)
        drawKeyValueRow("(-) المصروفات التشغيلية", MoneyMath.formatMoney(-inc.operatingExpenses, currency), Color.parseColor("#DC2626"))
        if (inc.spoilageLoss > 0.0) {
            drawKeyValueRow("(-) خسائر التالف والهالك", MoneyMath.formatMoney(-inc.spoilageLoss, currency), Color.parseColor("#DC2626"))
        }
        if (!MoneyMath.isZero(inc.fxNetGainLoss)) {
            drawKeyValueRow(s.fxGainLossLabel, MoneyMath.formatMoney(inc.fxNetGainLoss, currency), if (inc.fxNetGainLoss >= 0) Color.parseColor("#16A34A") else Color.parseColor("#DC2626"))
        }
        drawKeyValueRow("صافي الربح / الخسارة", MoneyMath.formatMoney(inc.netProfit, currency), if (inc.netProfit >= 0) Color.parseColor("#065F46") else Color.parseColor("#DC2626"), bold = true)
        y += 8f

        // 3. Balance Sheet
        val bs = statements.balanceSheet
        drawSectionTitle("3. ${s.balanceSheet} (${if (bs.isBalanced) s.balancedLabel else s.unbalancedLabel})")
        drawKeyValueRow("النقدية بالصندوق", MoneyMath.formatMoney(bs.cashOnHand, currency), Color.parseColor("#16A34A"))
        drawKeyValueRow("البنك والشبكة", MoneyMath.formatMoney(bs.bankBalance, currency), Color.parseColor("#0284C7"))
        drawKeyValueRow("ذمم العملاء (المدينون)", MoneyMath.formatMoney(bs.accountsReceivable, currency), Color.parseColor("#16A34A"))
        if (bs.supplierAdvances > 0.0) {
            drawKeyValueRow("دفعات مقدمة للموردين", MoneyMath.formatMoney(bs.supplierAdvances, currency))
        }
        drawKeyValueRow("المخزون بسعر التكلفة", MoneyMath.formatMoney(bs.inventoryAtCost, currency))
        drawKeyValueRow("إجمالي ${s.assetsLabel}", MoneyMath.formatMoney(bs.totalAssets, currency), Color.parseColor("#065F46"), bold = true)
        drawKeyValueRow("ذمم الموردين (الدائنون)", MoneyMath.formatMoney(bs.accountsPayable, currency), Color.parseColor("#DC2626"))
        if (bs.customerAdvances > 0.0) {
            drawKeyValueRow("دفعات مقدمة من العملاء", MoneyMath.formatMoney(bs.customerAdvances, currency), Color.parseColor("#DC2626"))
        }
        if (!MoneyMath.isZero(bs.netVatPayable)) {
            drawKeyValueRow("صافي ضريبة القيمة المضافة المستحقة", MoneyMath.formatMoney(bs.netVatPayable, currency))
        }
        drawKeyValueRow("إجمالي ${s.liabilitiesLabel}", MoneyMath.formatMoney(bs.totalLiabilities, currency), Color.parseColor("#DC2626"), bold = true)
        drawKeyValueRow("رأس المال الافتتاحي والمحتسب", MoneyMath.formatMoney(bs.ownerCapital, currency))
        drawKeyValueRow("الأرباح التراكمية", MoneyMath.formatMoney(bs.cumulativeNetProfit, currency), if (bs.cumulativeNetProfit >= 0) Color.parseColor("#16A34A") else Color.parseColor("#DC2626"))
        if (bs.ownerDrawings > 0.0) {
            drawKeyValueRow("(-) المسحوبات الشخصية", MoneyMath.formatMoney(-bs.ownerDrawings, currency), Color.parseColor("#DC2626"))
        }
        drawKeyValueRow("إجمالي ${s.equityLabel}", MoneyMath.formatMoney(bs.totalEquity, currency), Color.parseColor("#065F46"), bold = true)
        drawKeyValueRow("إجمالي ${s.liabilitiesLabel} + ${s.equityLabel}", MoneyMath.formatMoney(bs.totalLiabilitiesAndEquity, currency), Color.parseColor("#065F46"), bold = true)
        y += 8f

        // 4. Cash Flow Statement
        val cf = statements.cashFlow
        drawSectionTitle("4. ${s.cashFlowStatement}")
        drawKeyValueRow("(+) متحصلات المبيعات النقدية والبنكية", MoneyMath.formatMoney(cf.operatingCashInSales, currency), Color.parseColor("#16A34A"))
        drawKeyValueRow("(+) متحصلات سندات القبض", MoneyMath.formatMoney(cf.operatingCashInReceipts, currency), Color.parseColor("#16A34A"))
        drawKeyValueRow("(-) مدفوعات المشتريات", MoneyMath.formatMoney(-cf.operatingCashOutPurchases, currency), Color.parseColor("#DC2626"))
        drawKeyValueRow("(-) مدفوعات سندات الصرف", MoneyMath.formatMoney(-cf.operatingCashOutPayments, currency), Color.parseColor("#DC2626"))
        drawKeyValueRow("(-) المصروفات التشغيلية المدفوعة", MoneyMath.formatMoney(-cf.operatingCashOutExpenses, currency), Color.parseColor("#DC2626"))
        drawKeyValueRow("صافي التدفق النقدي من الأنشطة التشغيلية", MoneyMath.formatMoney(cf.netOperatingCashFlow, currency), if (cf.netOperatingCashFlow >= 0) Color.parseColor("#16A34A") else Color.parseColor("#DC2626"), bold = true)
        drawKeyValueRow("صافي التدفق النقدي التمويلي (المسحوبات)", MoneyMath.formatMoney(cf.netFinancingCashFlow, currency), Color.parseColor("#DC2626"))
        drawKeyValueRow("رصيد النقد والبنك في بداية الفترة", MoneyMath.formatMoney(cf.openingCashAndBank, currency))
        drawKeyValueRow("رصيد النقد والبنك في نهاية الفترة", MoneyMath.formatMoney(cf.closingCashAndBank, currency), Color.parseColor("#065F46"), bold = true)
        y += 8f

        // 5. Statement of Changes in Owner's Equity
        val eq = statements.equityChanges
        drawSectionTitle("5. ${s.equityChangesStatement}")
        drawKeyValueRow("حقوق الملكية في بداية الفترة", MoneyMath.formatMoney(eq.openingAndImpliedCapital, currency))
        drawKeyValueRow("(+) صافي ربح الفترة", MoneyMath.formatMoney(eq.netProfitForPeriod, currency), if (eq.netProfitForPeriod >= 0) Color.parseColor("#16A34A") else Color.parseColor("#DC2626"))
        drawKeyValueRow("(-) مسحوبات المالك خلال الفترة", MoneyMath.formatMoney(-eq.ownerDrawingsForPeriod, currency), Color.parseColor("#DC2626"))
        drawKeyValueRow("حقوق الملكية في نهاية الفترة", MoneyMath.formatMoney(eq.endingEquity, currency), Color.parseColor("#065F46"), bold = true)

        drawBrandedFooter(canvas, activity, pageNum, mutedPaint)
        doc.finishPage(page)

        openPdfOutputStream(context, uri)?.use { out ->
            doc.writeTo(out)
            out.flush()
        } ?: error("تعذر فتح ملف PDF للكتابة")
        doc.close()
    }

    /**
     * Unified structured table report exporter used across all 16 Home hub icons so every section
     * supports instant PDF preview, direct system printing, device saving, and sharing.
     */
    suspend fun exportStructuredTablePdfToUri(
        context: Context,
        uri: Uri,
        activity: ActivityProfileEntity,
        reportTitle: String,
        reportSubtitle: String,
        summaryLine: String,
        headers: List<String>,
        columnWeights: List<Float>,
        rows: List<List<String>>,
        emptyMessage: String = "لا توجد بيانات مسجلة لهذا التقرير حالياً.",
        pdfTheme: PdfColorTheme = PdfColorTheme.ACTIVITY_DEFAULT
    ) = withContext(Dispatchers.IO) {
        val cairo = loadCairoTypeface(context)
        val (themePrimary, themeTint) = resolvePdfThemeColors(activity, pdfTheme)

        val doc = PdfDocument()
        var pageNum = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
        var canvas = page.canvas

        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(cairo, Typeface.BOLD)
            textSize = 15.5f
            color = Color.WHITE
        }
        val subtitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = cairo
            textSize = 10f
            color = Color.parseColor("#F1F5F9")
        }
        val headingPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(cairo, Typeface.BOLD)
            textSize = 10.5f
            color = themePrimary
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = cairo
            textSize = 9.5f
            color = Color.parseColor("#0F172A")
        }
        val mutedPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = cairo
            textSize = 9f
            color = Color.parseColor("#475569")
        }
        val headerBgPaint = Paint().apply { color = themePrimary }
        val tableHeaderBgPaint = Paint().apply { color = themeTint }
        val zebraPaint = Paint().apply { color = Color.parseColor("#F8FAFC") }
        val linePaint = Paint().apply { color = Color.parseColor("#CBD5E1"); strokeWidth = 0.8f }

        var y = drawBrandHeader(
            canvas = canvas,
            activity = activity,
            subtitle = "$reportTitle • $reportSubtitle",
            titlePaint = titlePaint,
            subtitlePaint = subtitlePaint,
            headerBgPaint = headerBgPaint
        )

        canvas.drawRoundRect(RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + 42f), 8f, 8f, tableHeaderBgPaint)
        drawRtlText(canvas, summaryLine, headingPaint, MARGIN + 10f, y + 6f, CONTENT_WIDTH - 20)
        drawRtlText(
            canvas,
            "تاريخ التقرير: ${MoneyMath.formatDateTime(System.currentTimeMillis())}  |  عدد السجلات: ${rows.size}",
            mutedPaint,
            MARGIN + 10f,
            y + 24f,
            CONTENT_WIDTH - 20
        )
        y += 52f

        val colCount = headers.size.coerceAtLeast(1)
        val rawWeights = if (columnWeights.size == colCount) columnWeights else List(colCount) { 1f }
        val sumWeights = rawWeights.sum().coerceAtLeast(0.1f)
        val usableWidth = CONTENT_WIDTH - 8f
        val colWidths = rawWeights.map { (it / sumWeights) * usableWidth }

        fun drawTableHeader(atY: Float): Float {
            canvas.drawRoundRect(RectF(MARGIN, atY, PAGE_WIDTH - MARGIN, atY + 26f), 6f, 6f, tableHeaderBgPaint)
            var cursorRight = PAGE_WIDTH - MARGIN - 4f
            for (i in 0 until colCount) {
                val w = colWidths[i]
                val left = cursorRight - w
                drawRtlText(canvas, headers[i], headingPaint, left + 2f, atY + 5f, (w - 4f).toInt().coerceAtLeast(24))
                cursorRight = left
            }
            canvas.drawLine(MARGIN, atY + 26f, PAGE_WIDTH - MARGIN, atY + 26f, linePaint)
            return atY + 30f
        }

        y = drawTableHeader(y)

        if (rows.isEmpty()) {
            drawRtlText(canvas, emptyMessage, mutedPaint, MARGIN, y + 8f, CONTENT_WIDTH)
        } else {
            rows.forEachIndexed { rowIdx, cells ->
                if (y > PAGE_HEIGHT - 76f) {
                    drawBrandedFooter(canvas, activity, pageNum, mutedPaint)
                    doc.finishPage(page)
                    pageNum++
                    page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
                    canvas = page.canvas
                    y = MARGIN
                    y = drawTableHeader(y)
                }

                var maxRowH = 16f
                var cursorRight = PAGE_WIDTH - MARGIN - 4f
                for (i in 0 until colCount) {
                    val w = colWidths[i]
                    val left = cursorRight - w
                    val cellText = cells.getOrNull(i).orEmpty()
                    val h = drawRtlText(canvas, cellText, bodyPaint, left + 2f, y + 2f, (w - 4f).toInt().coerceAtLeast(24))
                    if (h > maxRowH) maxRowH = h
                    cursorRight = left
                }
                if (rowIdx % 2 == 1) {
                    canvas.drawRect(MARGIN, y - 1f, PAGE_WIDTH - MARGIN, y + maxRowH + 3f, zebraPaint.apply { alpha = 85 })
                }
                y += maxRowH + 6f
                canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, linePaint)
                y += 4f
            }
        }

        drawBrandedFooter(canvas, activity, pageNum, mutedPaint)
        doc.finishPage(page)

        openPdfOutputStream(context, uri)?.use { out ->
            doc.writeTo(out)
            out.flush()
        } ?: error("تعذر فتح ملف PDF للكتابة")
        doc.close()
    }
}
