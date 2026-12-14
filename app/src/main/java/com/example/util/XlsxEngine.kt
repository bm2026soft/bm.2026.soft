package com.example.util

import android.content.Context
import android.net.Uri
import android.util.Xml
import com.example.data.local.AccountEntity
import com.example.data.local.ExpenseEntity
import com.example.data.local.ItemEntity
import com.example.data.local.PartyType
import com.example.domain.ActivityType
import com.example.domain.MoneyMath
import com.example.domain.labels
import org.xmlpull.v1.XmlPullParser
import java.io.BufferedReader
import java.io.ByteArrayOutputStream
import java.io.InputStreamReader
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

enum class ExcelSection(val titleAr: String, val fileSlug: String) {
    INVENTORY("الأصناف والرسوم", "inventory"),
    ACCOUNTS("الحسابات والعملاء", "accounts"),
    EXPENSES("المصروفات", "expenses"),
    REPORTS("التقارير المالية", "reports")
}

data class ExcelImportPreview(
    val section: ExcelSection,
    val totalRows: Int,
    val validCount: Int,
    val duplicateCount: Int,
    val warningMessages: List<String>,
    val parsedItems: List<ItemEntity> = emptyList(),
    val parsedAccounts: List<AccountEntity> = emptyList(),
    val parsedExpenses: List<ExpenseEntity> = emptyList()
)

object XlsxEngine {

    fun headersFor(section: ExcelSection, activityType: ActivityType): List<String> {
        val labels = activityType.labels()
        return when (section) {
            ExcelSection.INVENTORY -> when (activityType) {
                ActivityType.PHARMACY -> listOf(
                    "اسم الدواء / الصنف", "الباركود / الكود", "الوحدة", "سعر الشراء",
                    "سعر البيع", "الكمية المتوفرة", "حد التنبيه", "رقم التشغيلة", "تاريخ الانتهاء (YYYY-MM-DD)"
                )
                ActivityType.SCHOOL -> listOf(
                    "اسم البند / الرسم / الكتاب", "الكود", "الوحدة", "التكلفة",
                    "القيمة / السعر", "الكمية", "حد التنبيه", "بند خدمة/رسم (نعم/لا)"
                )
                ActivityType.BOOKSTORE -> listOf(
                    "اسم الصنف / الخدمة", "الباركود / الكود", "الوحدة", "سعر التكلفة",
                    "سعر البيع", "الكمية المتوفرة", "حد التنبيه", "خدمة بدون مخزون (نعم/لا)"
                )
                else -> listOf(
                    "اسم الصنف", "الباركود / الكود", "الوحدة", "سعر الشراء",
                    "سعر البيع", "الكمية المتوفرة", "حد التنبيه"
                )
            }
            ExcelSection.ACCOUNTS -> listOf(
                "الاسم (${labels.customerSingular} / ${labels.supplierSingular})",
                "النوع (عميل/مورد)",
                "رقم الجوال",
                "الرصيد الافتتاحي",
                "ملاحظات"
            )
            ExcelSection.EXPENSES -> listOf(
                "التصنيف",
                "الوصف / البيان",
                "المبلغ",
                "التاريخ (YYYY-MM-DD)"
            )
            ExcelSection.REPORTS -> listOf(
                "البند",
                "القيمة",
                "التفاصيل"
            )
        }
    }

    fun writeXlsxToUri(
        context: Context,
        uri: Uri,
        sheetTitle: String,
        headers: List<String>,
        rows: List<List<String>>
    ) {
        context.contentResolver.openOutputStream(uri)?.use { out ->
            val bytes = buildXlsxBytes(sheetTitle, headers, rows)
            out.write(bytes)
            out.flush()
        } ?: error("تعذر فتح ملف التصدير للكتابة")
    }

    fun buildXlsxBytes(
        sheetTitle: String,
        headers: List<String>,
        rows: List<List<String>>
    ): ByteArray {
        val baos = ByteArrayOutputStream()
        ZipOutputStream(baos).use { zip ->
            zip.putNextEntry(ZipEntry("[Content_Types].xml"))
            zip.write(
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  <Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
  <Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
  <Override PartName="/xl/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/>
</Types>""".toByteArray(Charsets.UTF_8)
            )
            zip.closeEntry()

            zip.putNextEntry(ZipEntry("_rels/.rels"))
            zip.write(
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
</Relationships>""".toByteArray(Charsets.UTF_8)
            )
            zip.closeEntry()

            zip.putNextEntry(ZipEntry("xl/_rels/workbook.xml.rels"))
            zip.write(
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/>
  <Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>
</Relationships>""".toByteArray(Charsets.UTF_8)
            )
            zip.closeEntry()

            val safeSheetName = escapeXml(sheetTitle.take(30).ifBlank { "تاجر برو" })
            zip.putNextEntry(ZipEntry("xl/workbook.xml"))
            zip.write(
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
  <sheets>
    <sheet name="$safeSheetName" sheetId="1" r:id="rId1"/>
  </sheets>
</workbook>""".toByteArray(Charsets.UTF_8)
            )
            zip.closeEntry()

            zip.putNextEntry(ZipEntry("xl/styles.xml"))
            zip.write(
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
  <fonts count="2">
    <font><sz val="11"/><name val="Cairo"/></font>
    <font><b/><sz val="11"/><color rgb="FFFFFFFF"/><name val="Cairo"/></font>
  </fonts>
  <fills count="3">
    <fill><patternFill patternType="none"/></fill>
    <fill><patternFill patternType="gray125"/></fill>
    <fill><patternFill patternType="solid"><fgColor rgb="FF065F46"/></patternFill></fill>
  </fills>
  <borders count="1">
    <border><left/><right/><top/><bottom/><diagonal/></border>
  </borders>
  <cellStyleXfs count="1">
    <xf numFmtId="0" fontId="0" fillId="0" borderId="0"/>
  </cellStyleXfs>
  <cellXfs count="2">
    <xf numFmtId="0" fontId="0" fillId="0" borderId="0" xfId="0"/>
    <xf numFmtId="0" fontId="1" fillId="2" borderId="0" xfId="0" applyFont="1" applyFill="1"/>
  </cellXfs>
</styleSheet>""".toByteArray(Charsets.UTF_8)
            )
            zip.closeEntry()

            zip.putNextEntry(ZipEntry("xl/worksheets/sheet1.xml"))
            val sb = StringBuilder()
            sb.append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
            sb.append("""<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">""")
            sb.append("""<sheetViews><sheetView rightToLeft="1" tabSelected="1" workbookViewId="0"/></sheetViews>""")
            sb.append("""<sheetFormatPr defaultRowHeight="20"/>""")
            sb.append("""<cols>""")
            for (colIdx in headers.indices) {
                val cNum = colIdx + 1
                sb.append("""<col min="$cNum" max="$cNum" width="22" customWidth="1"/>""")
            }
            sb.append("""</cols>""")
            sb.append("""<sheetData>""")

            // Header row (style s="1")
            sb.append("""<row r="1">""")
            headers.forEachIndexed { colIdx, text ->
                val cellRef = "${colLetter(colIdx)}1"
                sb.append("""<c r="$cellRef" t="inlineStr" s="1"><is><t>${escapeXml(text)}</t></is></c>""")
            }
            sb.append("""</row>""")

            rows.forEachIndexed { rowIdx, row ->
                val rNum = rowIdx + 2
                sb.append("""<row r="$rNum">""")
                row.forEachIndexed { colIdx, rawVal ->
                    val cellRef = "${colLetter(colIdx)}$rNum"
                    val asDouble = rawVal.toDoubleOrNull()
                    if (asDouble != null && !rawVal.startsWith("0") && !rawVal.contains("+")) {
                        sb.append("""<c r="$cellRef"><v>$rawVal</v></c>""")
                    } else {
                        sb.append("""<c r="$cellRef" t="inlineStr"><is><t>${escapeXml(rawVal)}</t></is></c>""")
                    }
                }
                sb.append("""</row>""")
            }

            sb.append("""</sheetData></worksheet>""")
            zip.write(sb.toString().toByteArray(Charsets.UTF_8))
            zip.closeEntry()
        }
        return baos.toByteArray()
    }

    fun readRowsFromUri(context: Context, uri: Uri): List<List<String>> {
        val rawBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: error("تعذر قراءة الملف المختار")
        // Detect ZIP/XLSX magic signature PK
        return if (rawBytes.size >= 2 && rawBytes[0] == 0x50.toByte() && rawBytes[1] == 0x4B.toByte()) {
            parseXlsxBytes(rawBytes)
        } else {
            parseCsvBytes(rawBytes)
        }
    }

    private fun parseCsvBytes(bytes: ByteArray): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        BufferedReader(InputStreamReader(bytes.inputStream(), Charsets.UTF_8)).use { reader ->
            reader.lineSequence().forEach { rawLine ->
                val line = rawLine.removePrefix("\uFEFF")
                if (line.isNotBlank()) {
                    rows.add(splitCsvLine(line))
                }
            }
        }
        return rows
    }

    private fun splitCsvLine(line: String): List<String> {
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        for (ch in line) {
            when {
                ch == '"' -> inQuotes = !inQuotes
                (ch == ',' || ch == ';') && !inQuotes -> {
                    result.add(current.toString().trim())
                    current.clear()
                }
                else -> current.append(ch)
            }
        }
        result.add(current.toString().trim())
        return result
    }

    private fun parseXlsxBytes(bytes: ByteArray): List<List<String>> {
        val entries = mutableMapOf<String, ByteArray>()
        ZipInputStream(bytes.inputStream()).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                if (!entry.isDirectory) {
                    entries[entry.name] = zis.readBytes()
                }
                entry = zis.nextEntry
            }
        }

        val sharedStrings = entries["xl/sharedStrings.xml"]?.let { parseSharedStrings(it) } ?: emptyList()
        val sheetBytes = entries["xl/worksheets/sheet1.xml"]
            ?: entries.entries.firstOrNull { it.key.startsWith("xl/worksheets/sheet") && it.key.endsWith(".xml") }?.value
            ?: error("لم يتم العثور على ورقة بيانات داخل ملف Excel")

        return parseWorksheetXml(sheetBytes, sharedStrings)
    }

    private fun parseSharedStrings(bytes: ByteArray): List<String> {
        val list = mutableListOf<String>()
        val parser = Xml.newPullParser()
        parser.setInput(bytes.inputStream(), "UTF-8")
        var inSi = false
        val current = StringBuilder()
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            when (event) {
                XmlPullParser.START_TAG -> {
                    if (parser.name == "si") {
                        inSi = true
                        current.clear()
                    } else if (inSi && parser.name == "t") {
                        current.append(parser.nextText())
                    }
                }
                XmlPullParser.END_TAG -> {
                    if (parser.name == "si" && inSi) {
                        list.add(current.toString())
                        inSi = false
                    }
                }
            }
            event = parser.next()
        }
        return list
    }

    private fun parseWorksheetXml(bytes: ByteArray, sharedStrings: List<String>): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        val parser = Xml.newPullParser()
        parser.setInput(bytes.inputStream(), "UTF-8")

        var currentRow = mutableMapOf<Int, String>()
        var inRow = false
        var currentColIdx = 0
        var currentCellType = ""
        var inInlineStr = false

        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            when (event) {
                XmlPullParser.START_TAG -> {
                    when (parser.name) {
                        "row" -> {
                            inRow = true
                            currentRow = mutableMapOf()
                        }
                        "c" -> if (inRow) {
                            val ref = parser.getAttributeValue(null, "r") ?: ""
                            currentColIdx = colIndexFromRef(ref)
                            currentCellType = parser.getAttributeValue(null, "t") ?: ""
                        }
                        "is" -> inInlineStr = true
                        "t" -> if (inRow && inInlineStr) {
                            currentRow[currentColIdx] = parser.nextText()
                        }
                        "v" -> if (inRow) {
                            val raw = parser.nextText()
                            val value = when (currentCellType) {
                                "s" -> raw.toIntOrNull()?.let { sharedStrings.getOrNull(it) } ?: raw
                                else -> raw
                            }
                            currentRow[currentColIdx] = value
                        }
                    }
                }
                XmlPullParser.END_TAG -> {
                    when (parser.name) {
                        "is" -> inInlineStr = false
                        "row" -> {
                            if (currentRow.isNotEmpty()) {
                                val maxCol = currentRow.keys.maxOrNull() ?: 0
                                val ordered = (0..maxCol).map { idx -> currentRow[idx]?.trim() ?: "" }
                                if (ordered.any { it.isNotBlank() }) {
                                    rows.add(ordered)
                                }
                            }
                            inRow = false
                        }
                    }
                }
            }
            event = parser.next()
        }
        return rows
    }

    private fun colLetter(index: Int): String {
        var n = index
        val sb = StringBuilder()
        while (n >= 0) {
            sb.insert(0, ('A' + (n % 26)))
            n = (n / 26) - 1
        }
        return sb.toString()
    }

    private fun colIndexFromRef(ref: String): Int {
        var col = 0
        for (ch in ref) {
            if (ch.isLetter()) {
                col = col * 26 + (ch.uppercaseChar() - 'A' + 1)
            } else break
        }
        return (col - 1).coerceAtLeast(0)
    }

    private fun escapeXml(input: String): String = input
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&apos;")

    fun analyzeImport(
        section: ExcelSection,
        activityId: Long,
        activityType: ActivityType,
        rawRows: List<List<String>>,
        existingItems: List<ItemEntity>,
        existingAccounts: List<AccountEntity>
    ): ExcelImportPreview {
        if (rawRows.size <= 1) {
            return ExcelImportPreview(
                section = section,
                totalRows = 0,
                validCount = 0,
                duplicateCount = 0,
                warningMessages = listOf("الملف فارغ أو يحتوي على صف العناوين فقط.")
            )
        }
        val dataRows = rawRows.drop(1)
        val warnings = mutableListOf<String>()
        var duplicates = 0

        return when (section) {
            ExcelSection.INVENTORY -> {
                val existingBarcodes = existingItems.mapNotNull { it.barcode.trim().lowercase().takeIf { b -> b.isNotEmpty() } }.toSet()
                val existingNames = existingItems.map { it.name.trim().lowercase() }.toSet()
                val parsed = mutableListOf<ItemEntity>()

                dataRows.forEachIndexed { idx, cols ->
                    val name = cols.getOrNull(0)?.trim().orEmpty()
                    if (name.isEmpty()) {
                        warnings.add("صف ${idx + 2}: اسم الصنف فارغ وتم تجاهله.")
                        return@forEachIndexed
                    }
                    val barcode = cols.getOrNull(1)?.trim().orEmpty()
                    val unit = cols.getOrNull(2)?.trim().orEmpty().ifEmpty { activityType.labels().defaultUnit }
                    val buy = cols.getOrNull(3)?.toDoubleOrNull() ?: 0.0
                    val sell = cols.getOrNull(4)?.toDoubleOrNull() ?: 0.0
                    val qty = cols.getOrNull(5)?.toDoubleOrNull() ?: 0.0
                    val minAlert = cols.getOrNull(6)?.toDoubleOrNull() ?: 5.0
                    val col7 = cols.getOrNull(7)?.trim().orEmpty()
                    val col8 = cols.getOrNull(8)?.trim().orEmpty()

                    val isService = if (activityType == ActivityType.SCHOOL || activityType == ActivityType.BOOKSTORE) {
                        col7.contains("نعم") || col7.equals("true", true) || col7 == "1"
                    } else false

                    val batch = if (activityType == ActivityType.PHARMACY) col7 else ""
                    val expiry = if (activityType == ActivityType.PHARMACY) MoneyMath.parseDateOrNull(col8) else null

                    val isDup = (barcode.isNotEmpty() && barcode.lowercase() in existingBarcodes) ||
                        name.lowercase() in existingNames
                    if (isDup) duplicates++

                    parsed.add(
                        ItemEntity(
                            activityId = activityId,
                            name = name,
                            barcode = barcode,
                            unit = unit,
                            purchasePrice = MoneyMath.round2(buy),
                            sellingPrice = MoneyMath.round2(sell),
                            stockQuantity = MoneyMath.round3(qty),
                            minStockAlert = MoneyMath.round3(minAlert),
                            isService = isService,
                            batchNumber = batch,
                            expiryDate = expiry
                        )
                    )
                }
                ExcelImportPreview(
                    section = section,
                    totalRows = dataRows.size,
                    validCount = parsed.size,
                    duplicateCount = duplicates,
                    warningMessages = warnings.take(5),
                    parsedItems = parsed
                )
            }
            ExcelSection.ACCOUNTS -> {
                val existingPhones = existingAccounts.mapNotNull { it.phone.trim().takeIf { p -> p.isNotEmpty() } }.toSet()
                val existingNames = existingAccounts.map { it.name.trim().lowercase() }.toSet()
                val parsed = mutableListOf<AccountEntity>()

                dataRows.forEachIndexed { idx, cols ->
                    val name = cols.getOrNull(0)?.trim().orEmpty()
                    if (name.isEmpty()) {
                        warnings.add("صف ${idx + 2}: الاسم فارغ وتم تجاهله.")
                        return@forEachIndexed
                    }
                    val typeRaw = cols.getOrNull(1)?.trim().orEmpty()
                    val partyType = if (typeRaw.contains("مورد") || typeRaw.equals("SUPPLIER", true)) {
                        PartyType.SUPPLIER
                    } else PartyType.CUSTOMER
                    val phone = cols.getOrNull(2)?.trim().orEmpty()
                    val balance = cols.getOrNull(3)?.toDoubleOrNull() ?: 0.0
                    val notes = cols.getOrNull(4)?.trim().orEmpty()

                    val isDup = (phone.isNotEmpty() && phone in existingPhones) || name.lowercase() in existingNames
                    if (isDup) duplicates++

                    parsed.add(
                        AccountEntity(
                            activityId = activityId,
                            partyType = partyType,
                            name = name,
                            phone = phone,
                            balance = MoneyMath.round2(balance),
                            notes = notes
                        )
                    )
                }
                ExcelImportPreview(
                    section = section,
                    totalRows = dataRows.size,
                    validCount = parsed.size,
                    duplicateCount = duplicates,
                    warningMessages = warnings.take(5),
                    parsedAccounts = parsed
                )
            }
            ExcelSection.EXPENSES -> {
                val parsed = mutableListOf<ExpenseEntity>()
                dataRows.forEachIndexed { idx, cols ->
                    val category = cols.getOrNull(0)?.trim().orEmpty().ifEmpty { "مصروفات عامة" }
                    val desc = cols.getOrNull(1)?.trim().orEmpty().ifEmpty { category }
                    val amount = cols.getOrNull(2)?.toDoubleOrNull()
                    if (amount == null || amount <= 0.0) {
                        warnings.add("صف ${idx + 2}: مبلغ غير صالح وتم تجاهله.")
                        return@forEachIndexed
                    }
                    val dateMillis = cols.getOrNull(3)?.let { MoneyMath.parseDateOrNull(it) } ?: System.currentTimeMillis()
                    parsed.add(
                        ExpenseEntity(
                            activityId = activityId,
                            category = category,
                            description = desc,
                            amount = MoneyMath.round2(amount),
                            incurredAt = dateMillis
                        )
                    )
                }
                ExcelImportPreview(
                    section = section,
                    totalRows = dataRows.size,
                    validCount = parsed.size,
                    duplicateCount = 0,
                    warningMessages = warnings.take(5),
                    parsedExpenses = parsed
                )
            }
            ExcelSection.REPORTS -> ExcelImportPreview(
                section = section,
                totalRows = 0,
                validCount = 0,
                duplicateCount = 0,
                warningMessages = listOf("قسم التقارير للتصدير فقط.")
            )
        }
    }
}
