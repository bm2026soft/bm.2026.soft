package com.example.util

import android.content.Context
import android.net.Uri
import android.util.JsonReader
import android.util.JsonToken
import android.util.JsonWriter
import androidx.room.withTransaction
import com.example.data.local.AccountEntity
import com.example.data.local.AccountTier
import com.example.data.local.ActivityProfileEntity
import com.example.data.local.AppSettingsEntity
import com.example.data.local.AuditLogEntity
import com.example.data.local.CurrencyEntity
import com.example.data.local.ExpenseEntity
import com.example.data.local.HeldCartEntity
import com.example.data.local.InvoiceEntity
import com.example.data.local.InvoiceLineEntity
import com.example.data.local.ItemBatchEntity
import com.example.data.local.ItemEntity
import com.example.data.local.JournalEntryEntity
import com.example.data.local.JournalLineEntity
import com.example.data.local.MessageLogEntity
import com.example.data.local.MessageTemplateEntity
import com.example.data.local.OwnerDrawingEntity
import com.example.data.local.RecurringExpenseEntity
import com.example.data.local.ShiftClosingEntity
import com.example.data.local.TajerDatabase
import com.example.data.local.VoucherEntity
import com.example.data.local.CostingMethod
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStream
import java.io.InputStreamReader
import java.io.OutputStream
import java.io.OutputStreamWriter

/**
 * Streaming JSON Backup Engine capable of exporting and restoring unlimited database records
 * in constant O(1) memory using JsonWriter / JsonReader and Room batched keyset paging.
 */
object JsonBackupEngine {

    private const val EXPORT_BATCH_SIZE = 1000
    private const val IMPORT_BATCH_SIZE = 500

    suspend fun exportBackupToUri(
        context: Context,
        db: TajerDatabase,
        uri: Uri,
        onProgress: (processedCount: Int) -> Unit = {}
    ): Int = withContext(Dispatchers.IO) {
        context.contentResolver.openOutputStream(uri)?.use { out ->
            exportBackupToStream(db, out, onProgress)
        } ?: error("تعذر حفظ ملف النسخة الاحتياطية")
    }

    suspend fun exportBackupToFile(
        db: TajerDatabase,
        destFile: File,
        onProgress: (processedCount: Int) -> Unit = {}
    ): Int = withContext(Dispatchers.IO) {
        destFile.parentFile?.mkdirs()
        FileOutputStream(destFile).use { out ->
            exportBackupToStream(db, out, onProgress)
        }
    }

    suspend fun exportBackupToStream(
        db: TajerDatabase,
        out: OutputStream,
        onProgress: (processedCount: Int) -> Unit = {}
    ): Int = withContext(Dispatchers.IO) {
        val activities = db.settingsDao().getAllActivitiesOnce()
        val settings = db.settingsDao().getSettingsOnce() ?: AppSettingsEntity()
        var totalRecords = 0

        val writer = JsonWriter(BufferedWriter(OutputStreamWriter(out, Charsets.UTF_8), 64 * 1024))
        writer.setIndent("  ")
        writer.beginObject()
        writer.name("app").value("تاجر برو")
        writer.name("version").value(6)
        writer.name("exportedAt").value(System.currentTimeMillis())

            // Settings
            writer.name("settings").beginObject()
            writer.name("activeActivityId").value(settings.activeActivityId)
            writer.name("multiActivityEnabled").value(settings.multiActivityEnabled)
            writer.name("cloudBackupEnabled").value(settings.cloudBackupEnabled)
            writer.name("themeMode").value(settings.themeMode)
            writer.name("thermalWidthMm").value(settings.thermalWidthMm)
            writer.name("rbacEnabled").value(settings.rbacEnabled)
            writer.name("adminPin").value(settings.adminPin)
            writer.name("cashierPin").value(settings.cashierPin)
            writer.name("activeRole").value(settings.activeRole)
            writer.name("vatEnabled").value(settings.vatEnabled)
            writer.name("vatRatePercent").value(settings.vatRatePercent)
            writer.name("vatInclusive").value(settings.vatInclusive)
            writer.name("secondaryCurrency").value(settings.secondaryCurrency)
            writer.name("exchangeRate").value(settings.exchangeRate)
            writer.name("closedBeforeMillis").value(settings.closedBeforeMillis)
            writer.name("preventBelowCostSale").value(settings.preventBelowCostSale)
            writer.name("enforceCreditLimit").value(settings.enforceCreditLimit)
            writer.name("allowOutOfStockSale").value(settings.allowOutOfStockSale)
            writer.name("schoolPaymentThresholdPercent").value(settings.schoolPaymentThresholdPercent)
            writer.name("expiryAlertDays").value(settings.expiryAlertDays)
            writer.name("fontFamily").value(settings.fontFamily)
            writer.name("fontScale").value(settings.fontScale.toDouble())
            writer.name("boldTextMode").value(settings.boldTextMode)
            writer.name("colorPalette").value(settings.colorPalette)
            writer.name("appLanguage").value(settings.appLanguage)
            writer.name("showDecimals").value(settings.showDecimals)
            writer.name("costingMethod").value(settings.costingMethod)
            writer.name("enforceSystemPrice").value(settings.enforceSystemPrice)
            writer.name("enableProfitMarginCheck").value(settings.enableProfitMarginCheck)
            writer.name("minProfitMarginPercent").value(settings.minProfitMarginPercent)
            writer.name("goldenMaxDelayDays").value(settings.goldenMaxDelayDays)
            writer.name("delinquentMinDelayDays").value(settings.delinquentMinDelayDays)
            writer.name("stoppedInactiveDays").value(settings.stoppedInactiveDays)
            writer.name("dueReminderDaysBefore").value(settings.dueReminderDaysBefore)
            writer.endObject()

            // Activities & all child records streamed in keyset batches
            writer.name("activities").beginArray()
            for (act in activities) {
                writer.beginObject()
                writer.name("id").value(act.id)
                writer.name("businessName").value(act.businessName)
                writer.name("senderName").value(act.senderName)
                writer.name("currencySymbol").value(act.currencySymbol)
                writer.name("activityType").value(act.activityType)
                writer.name("uiConfigJson").value(act.uiConfigJson)
                writer.name("phoneNumbers").value(act.phoneNumbers)
                writer.name("businessAddress").value(act.businessAddress)
                writer.name("footerNote").value(act.footerNote)
                writer.name("createdAt").value(act.createdAt)

                // Currencies
                writer.name("currencies").beginArray()
                streamKeysetBatches(
                    fetch = { lastId -> db.settingsDao().getCurrenciesBatch(act.id, lastId, EXPORT_BATCH_SIZE) },
                    idOf = { it.id }
                ) { cur ->
                    writer.beginObject()
                    writer.name("id").value(cur.id)
                    writer.name("code").value(cur.code)
                    writer.name("symbol").value(cur.symbol)
                    writer.name("nameAr").value(cur.nameAr)
                    writer.name("nameEn").value(cur.nameEn)
                    writer.name("rateToBase").value(cur.rateToBase)
                    writer.name("isBase").value(cur.isBase)
                    writer.name("isActive").value(cur.isActive)
                    writer.name("updatedAt").value(cur.updatedAt)
                    writer.endObject()
                    totalRecords++
                }
                writer.endArray()

                // Items
                writer.name("items").beginArray()
                streamKeysetBatches(
                    fetch = { lastId -> db.itemDao().getItemsBatch(act.id, lastId, EXPORT_BATCH_SIZE) },
                    idOf = { it.id }
                ) { item ->
                    writer.beginObject()
                    writer.name("id").value(item.id)
                    writer.name("name").value(item.name)
                    writer.name("barcode").value(item.barcode)
                    writer.name("unit").value(item.unit)
                    writer.name("purchasePrice").value(item.purchasePrice)
                    writer.name("sellingPrice").value(item.sellingPrice)
                    writer.name("wholesalePrice").value(item.wholesalePrice)
                    writer.name("secondaryUnit").value(item.secondaryUnit)
                    writer.name("unitConversionFactor").value(item.unitConversionFactor)
                    writer.name("scientificName").value(item.scientificName)
                    writer.name("isFavorite").value(item.isFavorite)
                    writer.name("stockQuantity").value(item.stockQuantity)
                    writer.name("minStockAlert").value(item.minStockAlert)
                    writer.name("isService").value(item.isService)
                    writer.name("batchNumber").value(item.batchNumber)
                    if (item.expiryDate == null) writer.name("expiryDate").nullValue() else writer.name("expiryDate").value(item.expiryDate)
                    writer.name("updatedAt").value(item.updatedAt)
                    writer.endObject()
                    totalRecords++
                    if (totalRecords % 250 == 0) onProgress(totalRecords)
                }
                writer.endArray()

                // Item Batches
                writer.name("itemBatches").beginArray()
                streamKeysetBatches(
                    fetch = { lastId -> db.itemBatchDao().getBatchesBatch(act.id, lastId, EXPORT_BATCH_SIZE) },
                    idOf = { it.id }
                ) { batch ->
                    writer.beginObject()
                    writer.name("id").value(batch.id)
                    writer.name("itemId").value(batch.itemId)
                    writer.name("batchNumber").value(batch.batchNumber)
                    if (batch.expiryDate == null) writer.name("expiryDate").nullValue() else writer.name("expiryDate").value(batch.expiryDate)
                    writer.name("unitCostBase").value(batch.unitCostBase)
                    writer.name("initialQtyBase").value(batch.initialQtyBase)
                    writer.name("remainingQtyBase").value(batch.remainingQtyBase)
                    writer.name("receivedAt").value(batch.receivedAt)
                    if (batch.purchaseInvoiceId == null) writer.name("purchaseInvoiceId").nullValue() else writer.name("purchaseInvoiceId").value(batch.purchaseInvoiceId)
                    writer.name("notes").value(batch.notes)
                    writer.endObject()
                    totalRecords++
                    if (totalRecords % 250 == 0) onProgress(totalRecords)
                }
                writer.endArray()

                // Accounts
                writer.name("accounts").beginArray()
                streamKeysetBatches(
                    fetch = { lastId -> db.accountDao().getAccountsBatch(act.id, lastId, EXPORT_BATCH_SIZE) },
                    idOf = { it.id }
                ) { acc ->
                    writer.beginObject()
                    writer.name("id").value(acc.id)
                    writer.name("partyType").value(acc.partyType)
                    writer.name("name").value(acc.name)
                    writer.name("phone").value(acc.phone)
                    writer.name("notes").value(acc.notes)
                    writer.name("balance").value(acc.balance)
                    writer.name("creditLimit").value(acc.creditLimit)
                    if (acc.dueDate == null) writer.name("dueDate").nullValue() else writer.name("dueDate").value(acc.dueDate)
                    writer.name("tier").value(acc.tier)
                    writer.name("groupTag").value(acc.groupTag)
                    if (acc.subscriptionEndDate == null) writer.name("subscriptionEndDate").nullValue() else writer.name("subscriptionEndDate").value(acc.subscriptionEndDate)
                    writer.name("loyaltyPoints").value(acc.loyaltyPoints)
                    writer.name("createdAt").value(acc.createdAt)
                    writer.name("updatedAt").value(acc.updatedAt)
                    writer.name("manualBehaviorTier").value(acc.manualBehaviorTier)
                    writer.endObject()
                    totalRecords++
                    if (totalRecords % 250 == 0) onProgress(totalRecords)
                }
                writer.endArray()

                // Invoices
                writer.name("invoices").beginArray()
                streamKeysetBatches(
                    fetch = { lastId -> db.invoiceDao().getInvoicesBatch(act.id, lastId, EXPORT_BATCH_SIZE) },
                    idOf = { it.id }
                ) { inv ->
                    writer.beginObject()
                    writer.name("id").value(inv.id)
                    writer.name("invoiceNumber").value(inv.invoiceNumber)
                    writer.name("invoiceType").value(inv.invoiceType)
                    if (inv.accountId == null) writer.name("accountId").nullValue() else writer.name("accountId").value(inv.accountId)
                    writer.name("accountNameSnapshot").value(inv.accountNameSnapshot)
                    writer.name("paymentMethod").value(inv.paymentMethod)
                    writer.name("subtotal").value(inv.subtotal)
                    writer.name("discount").value(inv.discount)
                    writer.name("vatAmount").value(inv.vatAmount)
                    writer.name("totalAmount").value(inv.totalAmount)
                    writer.name("paidAmount").value(inv.paidAmount)
                    writer.name("remainingAmount").value(inv.remainingAmount)
                    writer.name("cashReceived").value(inv.cashReceived)
                    writer.name("status").value(inv.status)
                    writer.name("isReturn").value(inv.isReturn)
                    if (inv.parentInvoiceId == null) writer.name("parentInvoiceId").nullValue() else writer.name("parentInvoiceId").value(inv.parentInvoiceId)
                    if (inv.cancelReason == null) writer.name("cancelReason").nullValue() else writer.name("cancelReason").value(inv.cancelReason)
                    if (inv.cancelledAt == null) writer.name("cancelledAt").nullValue() else writer.name("cancelledAt").value(inv.cancelledAt)
                    writer.name("notes").value(inv.notes)
                    writer.name("createdAt").value(inv.createdAt)
                    writer.name("paymentCurrency").value(inv.paymentCurrency)
                    writer.name("exchangeRateToBase").value(inv.exchangeRateToBase)
                    writer.name("foreignTotalAmount").value(inv.foreignTotalAmount)
                    writer.name("foreignPaidAmount").value(inv.foreignPaidAmount)
                    writer.name("fxGainLossBase").value(inv.fxGainLossBase)
                    writer.endObject()
                    totalRecords++
                    if (totalRecords % 250 == 0) onProgress(totalRecords)
                }
                writer.endArray()

                // Invoice Lines
                writer.name("invoiceLines").beginArray()
                streamKeysetBatches(
                    fetch = { lastId -> db.invoiceDao().getInvoiceLinesBatch(act.id, lastId, EXPORT_BATCH_SIZE) },
                    idOf = { it.id }
                ) { l ->
                    writer.beginObject()
                    writer.name("id").value(l.id)
                    writer.name("invoiceId").value(l.invoiceId)
                    writer.name("itemId").value(l.itemId)
                    writer.name("itemNameSnapshot").value(l.itemNameSnapshot)
                    writer.name("unitSnapshot").value(l.unitSnapshot)
                    writer.name("conversionFactor").value(l.conversionFactor)
                    writer.name("quantity").value(l.quantity)
                    writer.name("unitPrice").value(l.unitPrice)
                    writer.name("costAtSale").value(l.costAtSale)
                    writer.name("discount").value(l.discount)
                    writer.name("lineTotal").value(l.lineTotal)
                    writer.name("isServiceSnapshot").value(l.isServiceSnapshot)
                    writer.name("belowCostLoss").value(l.belowCostLoss)
                    writer.name("batchDeductions").value(l.batchDeductions)
                    writer.name("batchNumberSnapshot").value(l.batchNumberSnapshot)
                    if (l.expiryDateSnapshot == null) writer.name("expiryDateSnapshot").nullValue() else writer.name("expiryDateSnapshot").value(l.expiryDateSnapshot)
                    writer.endObject()
                    totalRecords++
                    if (totalRecords % 500 == 0) onProgress(totalRecords)
                }
                writer.endArray()

                // Vouchers
                writer.name("vouchers").beginArray()
                streamKeysetBatches(
                    fetch = { lastId -> db.invoiceDao().getVouchersBatch(act.id, lastId, EXPORT_BATCH_SIZE) },
                    idOf = { it.id }
                ) { v ->
                    writer.beginObject()
                    writer.name("id").value(v.id)
                    writer.name("voucherNumber").value(v.voucherNumber)
                    writer.name("voucherType").value(v.voucherType)
                    writer.name("accountId").value(v.accountId)
                    writer.name("accountNameSnapshot").value(v.accountNameSnapshot)
                    writer.name("amount").value(v.amount)
                    writer.name("paymentChannel").value(v.paymentChannel)
                    writer.name("notes").value(v.notes)
                    writer.name("status").value(v.status)
                    if (v.cancelReason == null) writer.name("cancelReason").nullValue() else writer.name("cancelReason").value(v.cancelReason)
                    if (v.cancelledAt == null) writer.name("cancelledAt").nullValue() else writer.name("cancelledAt").value(v.cancelledAt)
                    writer.name("createdAt").value(v.createdAt)
                    writer.name("paymentCurrency").value(v.paymentCurrency)
                    writer.name("exchangeRateToBase").value(v.exchangeRateToBase)
                    writer.name("foreignAmount").value(v.foreignAmount)
                    writer.name("fxGainLossBase").value(v.fxGainLossBase)
                    writer.endObject()
                    totalRecords++
                    if (totalRecords % 250 == 0) onProgress(totalRecords)
                }
                writer.endArray()

                // Expenses
                writer.name("expenses").beginArray()
                streamKeysetBatches(
                    fetch = { lastId -> db.expenseMessagingDao().getExpensesBatch(act.id, lastId, EXPORT_BATCH_SIZE) },
                    idOf = { it.id }
                ) { e ->
                    writer.beginObject()
                    writer.name("id").value(e.id)
                    writer.name("category").value(e.category)
                    writer.name("description").value(e.description)
                    writer.name("amount").value(e.amount)
                    writer.name("attachmentUri").value(e.attachmentUri)
                    writer.name("incurredAt").value(e.incurredAt)
                    writer.name("currencySymbol").value(e.currencySymbol)
                    writer.name("exchangeRateToBase").value(e.exchangeRateToBase)
                    writer.name("foreignAmount").value(e.foreignAmount)
                    writer.endObject()
                    totalRecords++
                }
                writer.endArray()

                // Recurring Expenses
                writer.name("recurringExpenses").beginArray()
                streamKeysetBatches(
                    fetch = { lastId -> db.expenseMessagingDao().getRecurringExpensesBatch(act.id, lastId, EXPORT_BATCH_SIZE) },
                    idOf = { it.id }
                ) { r ->
                    writer.beginObject()
                    writer.name("id").value(r.id)
                    writer.name("category").value(r.category)
                    writer.name("description").value(r.description)
                    writer.name("amount").value(r.amount)
                    if (r.lastLoggedAt == null) writer.name("lastLoggedAt").nullValue() else writer.name("lastLoggedAt").value(r.lastLoggedAt)
                    writer.endObject()
                    totalRecords++
                }
                writer.endArray()

                // Owner Drawings
                writer.name("drawings").beginArray()
                streamKeysetBatches(
                    fetch = { lastId -> db.expenseMessagingDao().getDrawingsBatch(act.id, lastId, EXPORT_BATCH_SIZE) },
                    idOf = { it.id }
                ) { d ->
                    writer.beginObject()
                    writer.name("id").value(d.id)
                    writer.name("partnerName").value(d.partnerName)
                    writer.name("amount").value(d.amount)
                    writer.name("notes").value(d.notes)
                    writer.name("drawnAt").value(d.drawnAt)
                    writer.name("currencySymbol").value(d.currencySymbol)
                    writer.name("exchangeRateToBase").value(d.exchangeRateToBase)
                    writer.name("foreignAmount").value(d.foreignAmount)
                    writer.endObject()
                    totalRecords++
                }
                writer.endArray()

                // Held Carts
                writer.name("heldCarts").beginArray()
                streamKeysetBatches(
                    fetch = { lastId -> db.invoiceDao().getHeldCartsBatch(act.id, lastId, EXPORT_BATCH_SIZE) },
                    idOf = { it.id }
                ) { c ->
                    writer.beginObject()
                    writer.name("id").value(c.id)
                    writer.name("label").value(c.label)
                    if (c.accountId == null) writer.name("accountId").nullValue() else writer.name("accountId").value(c.accountId)
                    writer.name("accountName").value(c.accountName)
                    writer.name("cartJson").value(c.cartJson)
                    writer.name("createdAt").value(c.createdAt)
                    writer.endObject()
                    totalRecords++
                }
                writer.endArray()

                // Shift Closings
                writer.name("shifts").beginArray()
                streamKeysetBatches(
                    fetch = { lastId -> db.expenseMessagingDao().getShiftClosingsBatch(act.id, lastId, EXPORT_BATCH_SIZE) },
                    idOf = { it.id }
                ) { s ->
                    writer.beginObject()
                    writer.name("id").value(s.id)
                    writer.name("openedAt").value(s.openedAt)
                    writer.name("closedAt").value(s.closedAt)
                    writer.name("expectedCash").value(s.expectedCash)
                    writer.name("actualCash").value(s.actualCash)
                    writer.name("variance").value(s.variance)
                    writer.name("cardBankTotal").value(s.cardBankTotal)
                    writer.name("salesTotal").value(s.salesTotal)
                    writer.name("notes").value(s.notes)
                    writer.endObject()
                    totalRecords++
                }
                writer.endArray()

                // Message Templates
                writer.name("messageTemplates").beginArray()
                streamKeysetBatches(
                    fetch = { lastId -> db.expenseMessagingDao().getTemplatesBatch(act.id, lastId, EXPORT_BATCH_SIZE) },
                    idOf = { it.id }
                ) { t ->
                    writer.beginObject()
                    writer.name("id").value(t.id)
                    writer.name("title").value(t.title)
                    writer.name("mode").value(t.mode)
                    writer.name("body").value(t.body)
                    writer.name("isDefault").value(t.isDefault)
                    writer.endObject()
                    totalRecords++
                }
                writer.endArray()

                // Message Logs
                writer.name("messageLogs").beginArray()
                streamKeysetBatches(
                    fetch = { lastId -> db.expenseMessagingDao().getMessageLogsBatch(act.id, lastId, EXPORT_BATCH_SIZE) },
                    idOf = { it.id }
                ) { m ->
                    writer.beginObject()
                    writer.name("id").value(m.id)
                    if (m.accountId == null) writer.name("accountId").nullValue() else writer.name("accountId").value(m.accountId)
                    writer.name("recipientName").value(m.recipientName)
                    writer.name("recipientPhone").value(m.recipientPhone)
                    writer.name("channel").value(m.channel)
                    writer.name("messageBody").value(m.messageBody)
                    writer.name("sentAt").value(m.sentAt)
                    writer.endObject()
                    totalRecords++
                    if (totalRecords % 250 == 0) onProgress(totalRecords)
                }
                writer.endArray()

                // Audit Logs
                writer.name("auditLogs").beginArray()
                streamKeysetBatches(
                    fetch = { lastId -> db.expenseMessagingDao().getAuditLogsBatch(act.id, lastId, EXPORT_BATCH_SIZE) },
                    idOf = { it.id }
                ) { a ->
                    writer.beginObject()
                    writer.name("id").value(a.id)
                    writer.name("entityType").value(a.entityType)
                    writer.name("entityId").value(a.entityId)
                    writer.name("action").value(a.action)
                    writer.name("summary").value(a.summary)
                    writer.name("reason").value(a.reason)
                    writer.name("createdAt").value(a.createdAt)
                    writer.endObject()
                    totalRecords++
                    if (totalRecords % 500 == 0) onProgress(totalRecords)
                }
                writer.endArray()

                // Journal Entries
                writer.name("journalEntries").beginArray()
                streamKeysetBatches(
                    fetch = { lastId -> db.journalDao().getJournalEntriesBatch(act.id, lastId, EXPORT_BATCH_SIZE) },
                    idOf = { it.id }
                ) { je ->
                    writer.beginObject()
                    writer.name("id").value(je.id)
                    writer.name("entryNumber").value(je.entryNumber)
                    writer.name("sourceType").value(je.sourceType)
                    writer.name("sourceId").value(je.sourceId)
                    writer.name("referenceNumber").value(je.referenceNumber)
                    writer.name("description").value(je.description)
                    writer.name("entryDate").value(je.entryDate)
                    writer.name("totalDebit").value(je.totalDebit)
                    writer.name("totalCredit").value(je.totalCredit)
                    writer.name("isReversed").value(je.isReversed)
                    writer.name("createdAt").value(je.createdAt)
                    writer.endObject()
                    totalRecords++
                    if (totalRecords % 500 == 0) onProgress(totalRecords)
                }
                writer.endArray()

                // Journal Lines
                writer.name("journalLines").beginArray()
                streamKeysetBatches(
                    fetch = { lastId -> db.journalDao().getJournalLinesBatch(act.id, lastId, EXPORT_BATCH_SIZE) },
                    idOf = { it.id }
                ) { jl ->
                    writer.beginObject()
                    writer.name("id").value(jl.id)
                    writer.name("entryId").value(jl.entryId)
                    writer.name("accountCode").value(jl.accountCode)
                    writer.name("accountNameAr").value(jl.accountNameAr)
                    writer.name("debit").value(jl.debit)
                    writer.name("credit").value(jl.credit)
                    writer.name("lineMemo").value(jl.lineMemo)
                    writer.endObject()
                    totalRecords++
                    if (totalRecords % 500 == 0) onProgress(totalRecords)
                }
                writer.endArray()

                writer.endObject()
            }
        writer.endArray()
        writer.endObject()
        writer.flush()

        db.settingsDao().upsertSettings(settings.copy(lastBackupAt = System.currentTimeMillis()))
        onProgress(totalRecords)
        totalRecords
    }

    private suspend inline fun <T> streamKeysetBatches(
        crossinline fetch: suspend (lastId: Long) -> List<T>,
        crossinline idOf: (T) -> Long,
        onItem: (T) -> Unit
    ) {
        var lastId = 0L
        while (true) {
            val batch = fetch(lastId)
            if (batch.isEmpty()) break
            for (row in batch) {
                onItem(row)
                val rowId = idOf(row)
                if (rowId > lastId) lastId = rowId
            }
            if (batch.size < EXPORT_BATCH_SIZE) break
        }
    }

    suspend fun restoreBackupFromUri(
        context: Context,
        db: TajerDatabase,
        uri: Uri,
        onProgress: (processedCount: Int) -> Unit = {}
    ): Int = withContext(Dispatchers.IO) {
        context.contentResolver.openInputStream(uri)?.use { input ->
            restoreBackupFromStream(db, input, onProgress)
        } ?: error("تعذر قراءة ملف النسخة الاحتياطية")
    }

    suspend fun restoreBackupFromFile(
        db: TajerDatabase,
        srcFile: File,
        onProgress: (processedCount: Int) -> Unit = {}
    ): Int = withContext(Dispatchers.IO) {
        require(srcFile.exists() && srcFile.isFile) { "ملف النسخة الاحتياطية غير موجود" }
        FileInputStream(srcFile).use { input ->
            restoreBackupFromStream(db, input, onProgress)
        }
    }

    suspend fun restoreBackupFromStream(
        db: TajerDatabase,
        input: InputStream,
        onProgress: (processedCount: Int) -> Unit = {}
    ): Int = withContext(Dispatchers.IO) {
        var restoredCount = 0
        val currentLocalSettings = db.settingsDao().getSettingsOnce()
        val reader = JsonReader(BufferedReader(InputStreamReader(input, Charsets.UTF_8), 64 * 1024))

        db.withTransaction {
            db.clearAllTables()
            var parsedSettings: AppSettingsEntity? = null
            var hasActivitiesArray = false
            var firstActId = 0L

            reader.beginObject()
            while (reader.hasNext()) {
                when (reader.nextName()) {
                    "settings" -> parsedSettings = readSettings(reader)
                    "activities" -> {
                        hasActivitiesArray = true
                        reader.beginArray()
                        while (reader.hasNext()) {
                            val (actId, _) = readAndInsertActivity(
                                reader = reader,
                                db = db,
                                onBatchProgress = { delta ->
                                    restoredCount += delta
                                    onProgress(restoredCount)
                                }
                            )
                            if (firstActId == 0L) firstActId = actId
                        }
                        reader.endArray()
                    }
                    else -> reader.skipValue()
                }
            }
            reader.endObject()

            if (!hasActivitiesArray && parsedSettings == null) {
                error("صيغة ملف النسخة الاحتياطية غير صالحة")
            }

            val baseSettings = parsedSettings ?: AppSettingsEntity()
            val validActiveId = if (baseSettings.activeActivityId > 0L) baseSettings.activeActivityId else firstActId
            db.settingsDao().upsertSettings(
                baseSettings.copy(
                    id = 1,
                    activeActivityId = validActiveId,
                    lastBackupAt = System.currentTimeMillis(),
                    driveAccountEmail = currentLocalSettings?.driveAccountEmail ?: "",
                    driveAutoBackupDaily = currentLocalSettings?.driveAutoBackupDaily ?: false,
                    driveDeleteOldAfterUpload = currentLocalSettings?.driveDeleteOldAfterUpload ?: false,
                    driveFolderId = currentLocalSettings?.driveFolderId ?: "",
                    lastDriveBackupAt = currentLocalSettings?.lastDriveBackupAt,
                    lastDriveBackupStatus = currentLocalSettings?.lastDriveBackupStatus ?: ""
                )
            )
        }

        onProgress(restoredCount)
        restoredCount
    }

    private fun readSettings(reader: JsonReader): AppSettingsEntity {
        if (reader.peek() == JsonToken.NULL) {
            reader.nextNull()
            return AppSettingsEntity()
        }
        var activeActivityId = 0L
        var multiActivityEnabled = false
        var cloudBackupEnabled = false
        var themeMode = "SYSTEM"
        var thermalWidthMm = 80
        var rbacEnabled = false
        var adminPin = "1234"
        var cashierPin = "0000"
        var activeRole = "ADMIN"
        var vatEnabled = false
        var vatRatePercent = 15.0
        var vatInclusive = true
        var secondaryCurrency = ""
        var exchangeRate = 1.0
        var closedBeforeMillis = 0L
        var preventBelowCostSale = false
        var enforceCreditLimit = false
        var allowOutOfStockSale = false
        var schoolPaymentThresholdPercent = 50.0
        var expiryAlertDays = 90
        var fontFamily = "CAIRO"
        var fontScale = 1.0f
        var boldTextMode = false
        var colorPalette = "EMERALD"
        var appLanguage = "ar"
        var showDecimals = false
        var costingMethod = CostingMethod.WAC
        var enforceSystemPrice = false
        var enableProfitMarginCheck = false
        var minProfitMarginPercent = 10.0
        var goldenMaxDelayDays = 7
        var delinquentMinDelayDays = 15
        var stoppedInactiveDays = 60
        var dueReminderDaysBefore = 3

        reader.beginObject()
        while (reader.hasNext()) {
            when (reader.nextName()) {
                "activeActivityId" -> activeActivityId = readLong(reader, 0L)
                "multiActivityEnabled" -> multiActivityEnabled = readBool(reader, false)
                "cloudBackupEnabled" -> cloudBackupEnabled = readBool(reader, false)
                "themeMode" -> themeMode = readString(reader, "SYSTEM")
                "thermalWidthMm" -> thermalWidthMm = readInt(reader, 80)
                "rbacEnabled" -> rbacEnabled = readBool(reader, false)
                "adminPin" -> adminPin = readString(reader, "1234")
                "cashierPin" -> cashierPin = readString(reader, "0000")
                "activeRole" -> activeRole = readString(reader, "ADMIN")
                "vatEnabled" -> vatEnabled = readBool(reader, false)
                "vatRatePercent" -> vatRatePercent = readDouble(reader, 15.0)
                "vatInclusive" -> vatInclusive = readBool(reader, true)
                "secondaryCurrency" -> secondaryCurrency = readString(reader, "")
                "exchangeRate" -> exchangeRate = readDouble(reader, 1.0)
                "closedBeforeMillis" -> closedBeforeMillis = readLong(reader, 0L)
                "preventBelowCostSale" -> preventBelowCostSale = readBool(reader, false)
                "enforceCreditLimit" -> enforceCreditLimit = readBool(reader, false)
                "allowOutOfStockSale" -> allowOutOfStockSale = readBool(reader, false)
                "schoolPaymentThresholdPercent" -> schoolPaymentThresholdPercent = readDouble(reader, 50.0)
                "expiryAlertDays" -> expiryAlertDays = readInt(reader, 90)
                "fontFamily" -> fontFamily = readString(reader, "CAIRO")
                "fontScale" -> fontScale = readDouble(reader, 1.0).toFloat()
                "boldTextMode" -> boldTextMode = readBool(reader, false)
                "colorPalette" -> colorPalette = readString(reader, "EMERALD")
                "appLanguage" -> appLanguage = readString(reader, "ar")
                "showDecimals" -> showDecimals = readBool(reader, false)
                "costingMethod" -> costingMethod = readString(reader, CostingMethod.WAC)
                "enforceSystemPrice" -> enforceSystemPrice = readBool(reader, false)
                "enableProfitMarginCheck" -> enableProfitMarginCheck = readBool(reader, false)
                "minProfitMarginPercent" -> minProfitMarginPercent = readDouble(reader, 10.0)
                "goldenMaxDelayDays" -> goldenMaxDelayDays = readInt(reader, 7)
                "delinquentMinDelayDays" -> delinquentMinDelayDays = readInt(reader, 15)
                "stoppedInactiveDays" -> stoppedInactiveDays = readInt(reader, 60)
                "dueReminderDaysBefore" -> dueReminderDaysBefore = readInt(reader, 3)
                else -> reader.skipValue()
            }
        }
        reader.endObject()
        return AppSettingsEntity(
            id = 1,
            activeActivityId = activeActivityId,
            multiActivityEnabled = multiActivityEnabled,
            cloudBackupEnabled = cloudBackupEnabled,
            lastBackupAt = System.currentTimeMillis(),
            themeMode = themeMode,
            thermalWidthMm = thermalWidthMm,
            rbacEnabled = rbacEnabled,
            adminPin = adminPin,
            cashierPin = cashierPin,
            activeRole = activeRole,
            vatEnabled = vatEnabled,
            vatRatePercent = vatRatePercent,
            vatInclusive = vatInclusive,
            secondaryCurrency = secondaryCurrency,
            exchangeRate = exchangeRate,
            closedBeforeMillis = closedBeforeMillis,
            preventBelowCostSale = preventBelowCostSale,
            enforceCreditLimit = enforceCreditLimit,
            allowOutOfStockSale = allowOutOfStockSale,
            schoolPaymentThresholdPercent = schoolPaymentThresholdPercent,
            expiryAlertDays = expiryAlertDays,
            fontFamily = fontFamily,
            fontScale = fontScale,
            boldTextMode = boldTextMode,
            colorPalette = colorPalette,
            appLanguage = appLanguage,
            showDecimals = showDecimals,
            costingMethod = costingMethod,
            enforceSystemPrice = enforceSystemPrice,
            enableProfitMarginCheck = enableProfitMarginCheck,
            minProfitMarginPercent = minProfitMarginPercent,
            goldenMaxDelayDays = goldenMaxDelayDays,
            delinquentMinDelayDays = delinquentMinDelayDays,
            stoppedInactiveDays = stoppedInactiveDays,
            dueReminderDaysBefore = dueReminderDaysBefore
        )
    }

    private suspend fun readAndInsertActivity(
        reader: JsonReader,
        db: TajerDatabase,
        onBatchProgress: (Int) -> Unit
    ): Pair<Long, Int> {
        // An activity JSON object can list child arrays before or after scalar fields.
        // Scalar fields come first in our writer, and for safety we read all fields cleanly.
        var actId = 0L
        var businessName = "متجري"
        var senderName = ""
        var currencySymbol = "ر.س"
        var activityType = "GENERAL"
        var uiConfigJson = ""
        var phoneNumbers = ""
        var businessAddress = ""
        var footerNote = ""
        var createdAt = System.currentTimeMillis()
        var insertedActId: Long? = null
        var count = 0

        suspend fun ensureActInserted(): Long {
            insertedActId?.let { return it }
            val profile = ActivityProfileEntity(
                id = actId,
                businessName = businessName,
                senderName = senderName.ifBlank { businessName },
                currencySymbol = currencySymbol,
                activityType = activityType,
                uiConfigJson = uiConfigJson,
                phoneNumbers = phoneNumbers,
                businessAddress = businessAddress,
                footerNote = footerNote,
                createdAt = createdAt
            )
            val id = db.settingsDao().insertActivity(profile)
            insertedActId = id
            return id
        }

        reader.beginObject()
        while (reader.hasNext()) {
            when (reader.nextName()) {
                "id" -> actId = readLong(reader, 0L)
                "businessName" -> businessName = readString(reader, "متجري")
                "senderName" -> senderName = readString(reader, "")
                "currencySymbol" -> currencySymbol = readString(reader, com.example.domain.CurrencyCatalog.DEFAULT_BASE_CURRENCY)
                "activityType" -> activityType = readString(reader, "GENERAL")
                "uiConfigJson" -> uiConfigJson = readString(reader, "")
                "phoneNumbers" -> phoneNumbers = readString(reader, "")
                "businessAddress" -> businessAddress = readString(reader, "")
                "footerNote" -> footerNote = readString(reader, "")
                "createdAt" -> createdAt = readLong(reader, System.currentTimeMillis())

                "currencies" -> {
                    val targetActId = ensureActInserted()
                    count += readBatchedArray(reader, { readCurrency(reader, targetActId) }) { batch ->
                        db.settingsDao().upsertCurrencies(batch)
                        onBatchProgress(batch.size)
                    }
                }
                "items" -> {
                    val targetActId = ensureActInserted()
                    count += readBatchedArray(reader, { readItem(reader, targetActId) }) { batch ->
                        db.itemDao().upsertItems(batch)
                        onBatchProgress(batch.size)
                    }
                }
                "itemBatches" -> {
                    val targetActId = ensureActInserted()
                    count += readBatchedArray(reader, { readItemBatch(reader, targetActId) }) { batch ->
                        db.itemBatchDao().insertBatches(batch)
                        onBatchProgress(batch.size)
                    }
                }
                "accounts" -> {
                    val targetActId = ensureActInserted()
                    count += readBatchedArray(reader, { readAccount(reader, targetActId) }) { batch ->
                        db.accountDao().upsertAccounts(batch)
                        onBatchProgress(batch.size)
                    }
                }
                "invoices" -> {
                    val targetActId = ensureActInserted()
                    count += readBatchedArray(reader, { readInvoice(reader, targetActId) }) { batch ->
                        db.invoiceDao().insertInvoices(batch)
                        onBatchProgress(batch.size)
                    }
                }
                "invoiceLines" -> {
                    val targetActId = ensureActInserted()
                    readBatchedArray(reader, { readInvoiceLine(reader, targetActId) }) { batch ->
                        db.invoiceDao().insertInvoiceLines(batch)
                    }
                }
                "vouchers" -> {
                    val targetActId = ensureActInserted()
                    count += readBatchedArray(reader, { readVoucher(reader, targetActId) }) { batch ->
                        db.invoiceDao().insertVouchers(batch)
                        onBatchProgress(batch.size)
                    }
                }
                "expenses" -> {
                    val targetActId = ensureActInserted()
                    count += readBatchedArray(reader, { readExpense(reader, targetActId) }) { batch ->
                        db.expenseMessagingDao().insertExpenses(batch)
                        onBatchProgress(batch.size)
                    }
                }
                "recurringExpenses" -> {
                    val targetActId = ensureActInserted()
                    count += readBatchedArray(reader, { readRecurringExpense(reader, targetActId) }) { batch ->
                        db.expenseMessagingDao().insertRecurringExpenses(batch)
                        onBatchProgress(batch.size)
                    }
                }
                "drawings" -> {
                    val targetActId = ensureActInserted()
                    count += readBatchedArray(reader, { readOwnerDrawing(reader, targetActId) }) { batch ->
                        db.expenseMessagingDao().insertOwnerDrawings(batch)
                        onBatchProgress(batch.size)
                    }
                }
                "heldCarts" -> {
                    val targetActId = ensureActInserted()
                    count += readBatchedArray(reader, { readHeldCart(reader, targetActId) }) { batch ->
                        db.invoiceDao().insertHeldCarts(batch)
                        onBatchProgress(batch.size)
                    }
                }
                "shifts" -> {
                    val targetActId = ensureActInserted()
                    count += readBatchedArray(reader, { readShiftClosing(reader, targetActId) }) { batch ->
                        db.expenseMessagingDao().insertShiftClosings(batch)
                        onBatchProgress(batch.size)
                    }
                }
                "messageTemplates" -> {
                    val targetActId = ensureActInserted()
                    count += readBatchedArray(reader, { readTemplate(reader, targetActId) }) { batch ->
                        db.expenseMessagingDao().insertTemplates(batch)
                        onBatchProgress(batch.size)
                    }
                }
                "messageLogs" -> {
                    val targetActId = ensureActInserted()
                    count += readBatchedArray(reader, { readMessageLog(reader, targetActId) }) { batch ->
                        db.expenseMessagingDao().insertMessageLogs(batch)
                        onBatchProgress(batch.size)
                    }
                }
                "auditLogs" -> {
                    val targetActId = ensureActInserted()
                    count += readBatchedArray(reader, { readAuditLog(reader, targetActId) }) { batch ->
                        db.expenseMessagingDao().insertAuditLogs(batch)
                        onBatchProgress(batch.size)
                    }
                }
                "journalEntries" -> {
                    val targetActId = ensureActInserted()
                    count += readBatchedArray(reader, { readJournalEntry(reader, targetActId) }) { batch ->
                        db.journalDao().insertJournalEntries(batch)
                        onBatchProgress(batch.size)
                    }
                }
                "journalLines" -> {
                    val targetActId = ensureActInserted()
                    count += readBatchedArray(reader, { readJournalLine(reader, targetActId) }) { batch ->
                        db.journalDao().insertJournalLines(batch)
                        onBatchProgress(batch.size)
                    }
                }
                else -> reader.skipValue()
            }
        }
        reader.endObject()

        val finalActId = ensureActInserted()
        db.expenseMessagingDao().insertAuditLog(
            AuditLogEntity(
                activityId = finalActId,
                entityType = "BACKUP",
                entityId = 0L,
                action = "IMPORT",
                summary = "استعادة نسخة احتياطية كاملة ($count سجل)"
            )
        )
        return finalActId to count
    }

    private suspend inline fun <T> readBatchedArray(
        reader: JsonReader,
        readOne: () -> T,
        flush: suspend (List<T>) -> Unit
    ): Int {
        if (reader.peek() == JsonToken.NULL) {
            reader.nextNull()
            return 0
        }
        var total = 0
        val buffer = ArrayList<T>(IMPORT_BATCH_SIZE)
        reader.beginArray()
        while (reader.hasNext()) {
            buffer.add(readOne())
            total++
            if (buffer.size >= IMPORT_BATCH_SIZE) {
                flush(buffer.toList())
                buffer.clear()
            }
        }
        reader.endArray()
        if (buffer.isNotEmpty()) {
            flush(buffer)
        }
        return total
    }

    private fun readItem(reader: JsonReader, actId: Long): ItemEntity {
        var id = 0L
        var name = ""
        var barcode = ""
        var unit = "قطعة"
        var purchasePrice = 0.0
        var sellingPrice = 0.0
        var wholesalePrice = 0.0
        var secondaryUnit = ""
        var unitConversionFactor = 1.0
        var scientificName = ""
        var isFavorite = false
        var stockQuantity = 0.0
        var minStockAlert = 5.0
        var isService = false
        var batchNumber = ""
        var expiryDate: Long? = null
        var updatedAt = System.currentTimeMillis()
        reader.beginObject()
        while (reader.hasNext()) {
            when (reader.nextName()) {
                "id" -> id = readLong(reader, 0L)
                "name" -> name = readString(reader, "")
                "barcode" -> barcode = readString(reader, "")
                "unit" -> unit = readString(reader, "قطعة")
                "purchasePrice" -> purchasePrice = readDouble(reader, 0.0)
                "sellingPrice" -> sellingPrice = readDouble(reader, 0.0)
                "wholesalePrice" -> wholesalePrice = readDouble(reader, 0.0)
                "secondaryUnit" -> secondaryUnit = readString(reader, "")
                "unitConversionFactor" -> unitConversionFactor = readDouble(reader, 1.0)
                "scientificName" -> scientificName = readString(reader, "")
                "isFavorite" -> isFavorite = readBool(reader, false)
                "stockQuantity" -> stockQuantity = readDouble(reader, 0.0)
                "minStockAlert" -> minStockAlert = readDouble(reader, 5.0)
                "isService" -> isService = readBool(reader, false)
                "batchNumber" -> batchNumber = readString(reader, "")
                "expiryDate" -> expiryDate = readNullableLong(reader)
                "updatedAt" -> updatedAt = readLong(reader, System.currentTimeMillis())
                else -> reader.skipValue()
            }
        }
        reader.endObject()
        return ItemEntity(
            id = id,
            activityId = actId,
            name = name,
            barcode = barcode,
            unit = unit,
            purchasePrice = purchasePrice,
            sellingPrice = sellingPrice,
            wholesalePrice = wholesalePrice,
            secondaryUnit = secondaryUnit,
            unitConversionFactor = unitConversionFactor,
            scientificName = scientificName,
            isFavorite = isFavorite,
            stockQuantity = stockQuantity,
            minStockAlert = minStockAlert,
            isService = isService,
            batchNumber = batchNumber,
            expiryDate = expiryDate,
            updatedAt = updatedAt
        )
    }

    private fun readAccount(reader: JsonReader, actId: Long): AccountEntity {
        var id = 0L
        var partyType = "CUSTOMER"
        var name = ""
        var phone = ""
        var notes = ""
        var balance = 0.0
        var creditLimit = 0.0
        var dueDate: Long? = null
        var tier = AccountTier.RETAIL
        var groupTag = ""
        var subscriptionEndDate: Long? = null
        var loyaltyPoints = 0
        var createdAt = System.currentTimeMillis()
        var updatedAt = createdAt
        var manualBehaviorTier = ""
        reader.beginObject()
        while (reader.hasNext()) {
            when (reader.nextName()) {
                "id" -> id = readLong(reader, 0L)
                "partyType" -> partyType = readString(reader, "CUSTOMER")
                "name" -> name = readString(reader, "")
                "phone" -> phone = readString(reader, "")
                "notes" -> notes = readString(reader, "")
                "balance" -> balance = readDouble(reader, 0.0)
                "creditLimit" -> creditLimit = readDouble(reader, 0.0)
                "dueDate" -> dueDate = readNullableLong(reader)
                "tier" -> tier = readString(reader, AccountTier.RETAIL)
                "groupTag" -> groupTag = readString(reader, "")
                "subscriptionEndDate" -> subscriptionEndDate = readNullableLong(reader)
                "loyaltyPoints" -> loyaltyPoints = readInt(reader, 0)
                "createdAt" -> createdAt = readLong(reader, System.currentTimeMillis())
                "updatedAt" -> updatedAt = readLong(reader, System.currentTimeMillis())
                "manualBehaviorTier" -> manualBehaviorTier = readString(reader, "")
                else -> reader.skipValue()
            }
        }
        reader.endObject()
        return AccountEntity(
            id = id,
            activityId = actId,
            partyType = partyType,
            name = name,
            phone = phone,
            notes = notes,
            balance = balance,
            creditLimit = creditLimit,
            dueDate = dueDate,
            tier = tier,
            groupTag = groupTag,
            subscriptionEndDate = subscriptionEndDate,
            loyaltyPoints = loyaltyPoints,
            createdAt = createdAt,
            updatedAt = updatedAt,
            manualBehaviorTier = manualBehaviorTier
        )
    }

    private fun readInvoice(reader: JsonReader, actId: Long): InvoiceEntity {
        var id = 0L
        var invoiceNumber = ""
        var invoiceType = "SALE"
        var accountId: Long? = null
        var accountNameSnapshot = "عميل نقدي"
        var paymentMethod = "CASH"
        var subtotal = 0.0
        var discount = 0.0
        var vatAmount = 0.0
        var totalAmount = 0.0
        var paidAmount = 0.0
        var remainingAmount = 0.0
        var cashReceived = 0.0
        var status = "APPROVED"
        var isReturn = false
        var parentInvoiceId: Long? = null
        var cancelReason: String? = null
        var cancelledAt: Long? = null
        var notes = ""
        var createdAt = System.currentTimeMillis()
        var paymentCurrency = ""
        var exchangeRateToBase = 1.0
        var foreignTotalAmount = 0.0
        var foreignPaidAmount = 0.0
        var fxGainLossBase = 0.0
        reader.beginObject()
        while (reader.hasNext()) {
            when (reader.nextName()) {
                "id" -> id = readLong(reader, 0L)
                "invoiceNumber" -> invoiceNumber = readString(reader, "")
                "invoiceType" -> invoiceType = readString(reader, "SALE")
                "accountId" -> accountId = readNullableLong(reader)
                "accountNameSnapshot" -> accountNameSnapshot = readString(reader, "عميل نقدي")
                "paymentMethod" -> paymentMethod = readString(reader, "CASH")
                "subtotal" -> subtotal = readDouble(reader, 0.0)
                "discount" -> discount = readDouble(reader, 0.0)
                "vatAmount" -> vatAmount = readDouble(reader, 0.0)
                "totalAmount" -> totalAmount = readDouble(reader, 0.0)
                "paidAmount" -> paidAmount = readDouble(reader, 0.0)
                "remainingAmount" -> remainingAmount = readDouble(reader, 0.0)
                "cashReceived" -> cashReceived = readDouble(reader, 0.0)
                "status" -> status = readString(reader, "APPROVED")
                "isReturn" -> isReturn = readBool(reader, false)
                "parentInvoiceId" -> parentInvoiceId = readNullableLong(reader)
                "cancelReason" -> cancelReason = readNullableString(reader)
                "cancelledAt" -> cancelledAt = readNullableLong(reader)
                "notes" -> notes = readString(reader, "")
                "createdAt" -> createdAt = readLong(reader, System.currentTimeMillis())
                "paymentCurrency" -> paymentCurrency = readString(reader, "")
                "exchangeRateToBase" -> exchangeRateToBase = readDouble(reader, 1.0)
                "foreignTotalAmount" -> foreignTotalAmount = readDouble(reader, 0.0)
                "foreignPaidAmount" -> foreignPaidAmount = readDouble(reader, 0.0)
                "fxGainLossBase" -> fxGainLossBase = readDouble(reader, 0.0)
                else -> reader.skipValue()
            }
        }
        reader.endObject()
        return InvoiceEntity(
            id = id,
            activityId = actId,
            invoiceNumber = invoiceNumber,
            invoiceType = invoiceType,
            accountId = accountId,
            accountNameSnapshot = accountNameSnapshot,
            paymentMethod = paymentMethod,
            subtotal = subtotal,
            discount = discount,
            vatAmount = vatAmount,
            totalAmount = totalAmount,
            paidAmount = paidAmount,
            remainingAmount = remainingAmount,
            cashReceived = cashReceived,
            status = status,
            isReturn = isReturn,
            parentInvoiceId = parentInvoiceId,
            cancelReason = cancelReason,
            cancelledAt = cancelledAt,
            notes = notes,
            createdAt = createdAt,
            paymentCurrency = paymentCurrency,
            exchangeRateToBase = exchangeRateToBase,
            foreignTotalAmount = foreignTotalAmount,
            foreignPaidAmount = foreignPaidAmount,
            fxGainLossBase = fxGainLossBase
        )
    }

    private fun readInvoiceLine(reader: JsonReader, actId: Long): InvoiceLineEntity {
        var id = 0L
        var invoiceId = 0L
        var itemId = 0L
        var itemNameSnapshot = ""
        var unitSnapshot = "قطعة"
        var conversionFactor = 1.0
        var quantity = 1.0
        var unitPrice = 0.0
        var costAtSale = 0.0
        var discount = 0.0
        var lineTotal = 0.0
        var isServiceSnapshot = false
        var belowCostLoss = 0.0
        var batchDeductions = ""
        var batchNumberSnapshot = ""
        var expiryDateSnapshot: Long? = null
        reader.beginObject()
        while (reader.hasNext()) {
            when (reader.nextName()) {
                "id" -> id = readLong(reader, 0L)
                "invoiceId" -> invoiceId = readLong(reader, 0L)
                "itemId" -> itemId = readLong(reader, 0L)
                "itemNameSnapshot" -> itemNameSnapshot = readString(reader, "")
                "unitSnapshot" -> unitSnapshot = readString(reader, "قطعة")
                "conversionFactor" -> conversionFactor = readDouble(reader, 1.0)
                "quantity" -> quantity = readDouble(reader, 1.0)
                "unitPrice" -> unitPrice = readDouble(reader, 0.0)
                "costAtSale" -> costAtSale = readDouble(reader, 0.0)
                "discount" -> discount = readDouble(reader, 0.0)
                "lineTotal" -> lineTotal = readDouble(reader, 0.0)
                "isServiceSnapshot" -> isServiceSnapshot = readBool(reader, false)
                "belowCostLoss" -> belowCostLoss = readDouble(reader, 0.0).coerceAtLeast(0.0)
                "batchDeductions" -> batchDeductions = readString(reader, "")
                "batchNumberSnapshot" -> batchNumberSnapshot = readString(reader, "")
                "expiryDateSnapshot" -> expiryDateSnapshot = readNullableLong(reader)
                else -> reader.skipValue()
            }
        }
        reader.endObject()
        return InvoiceLineEntity(
            id = id,
            activityId = actId,
            invoiceId = invoiceId,
            itemId = itemId,
            itemNameSnapshot = itemNameSnapshot,
            unitSnapshot = unitSnapshot,
            conversionFactor = conversionFactor,
            quantity = quantity,
            unitPrice = unitPrice,
            costAtSale = costAtSale,
            discount = discount,
            lineTotal = lineTotal,
            isServiceSnapshot = isServiceSnapshot,
            belowCostLoss = belowCostLoss,
            batchDeductions = batchDeductions,
            batchNumberSnapshot = batchNumberSnapshot,
            expiryDateSnapshot = expiryDateSnapshot
        )
    }

    private fun readItemBatch(reader: JsonReader, actId: Long): ItemBatchEntity {
        var id = 0L
        var itemId = 0L
        var batchNumber = ""
        var expiryDate: Long? = null
        var unitCostBase = 0.0
        var initialQtyBase = 0.0
        var remainingQtyBase = 0.0
        var receivedAt = System.currentTimeMillis()
        var purchaseInvoiceId: Long? = null
        var notes = ""
        reader.beginObject()
        while (reader.hasNext()) {
            when (reader.nextName()) {
                "id" -> id = readLong(reader, 0L)
                "itemId" -> itemId = readLong(reader, 0L)
                "batchNumber" -> batchNumber = readString(reader, "")
                "expiryDate" -> expiryDate = readNullableLong(reader)
                "unitCostBase" -> unitCostBase = readDouble(reader, 0.0)
                "initialQtyBase" -> initialQtyBase = readDouble(reader, 0.0)
                "remainingQtyBase" -> remainingQtyBase = readDouble(reader, 0.0)
                "receivedAt" -> receivedAt = readLong(reader, System.currentTimeMillis())
                "purchaseInvoiceId" -> purchaseInvoiceId = readNullableLong(reader)
                "notes" -> notes = readString(reader, "")
                else -> reader.skipValue()
            }
        }
        reader.endObject()
        return ItemBatchEntity(
            id = id,
            activityId = actId,
            itemId = itemId,
            batchNumber = batchNumber,
            expiryDate = expiryDate,
            unitCostBase = unitCostBase,
            initialQtyBase = initialQtyBase,
            remainingQtyBase = remainingQtyBase,
            receivedAt = receivedAt,
            purchaseInvoiceId = purchaseInvoiceId,
            notes = notes
        )
    }

    private fun readCurrency(reader: JsonReader, actId: Long): CurrencyEntity {
        var id = 0L
        var code = "YER"
        var symbol = "ر.ي"
        var nameAr = "ريال يمني"
        var nameEn = "Yemeni Rial"
        var rateToBase = 1.0
        var isBase = false
        var isActive = true
        var updatedAt = System.currentTimeMillis()
        reader.beginObject()
        while (reader.hasNext()) {
            when (reader.nextName()) {
                "id" -> id = readLong(reader, 0L)
                "code" -> code = readString(reader, "YER")
                "symbol" -> symbol = readString(reader, "ر.ي")
                "nameAr" -> nameAr = readString(reader, "ريال يمني")
                "nameEn" -> nameEn = readString(reader, "Yemeni Rial")
                "rateToBase" -> rateToBase = readDouble(reader, 1.0)
                "isBase" -> isBase = readBool(reader, false)
                "isActive" -> isActive = readBool(reader, true)
                "updatedAt" -> updatedAt = readLong(reader, System.currentTimeMillis())
                else -> reader.skipValue()
            }
        }
        reader.endObject()
        return CurrencyEntity(
            id = id,
            activityId = actId,
            code = code,
            symbol = symbol,
            nameAr = nameAr,
            nameEn = nameEn,
            rateToBase = rateToBase,
            isBase = isBase,
            isActive = isActive,
            updatedAt = updatedAt
        )
    }

    private fun readVoucher(reader: JsonReader, actId: Long): VoucherEntity {
        var id = 0L
        var voucherNumber = ""
        var voucherType = "RECEIPT"
        var accountId = 0L
        var accountNameSnapshot = ""
        var amount = 0.0
        var paymentChannel = "CASH"
        var notes = ""
        var status = "APPROVED"
        var cancelReason: String? = null
        var cancelledAt: Long? = null
        var createdAt = System.currentTimeMillis()
        var paymentCurrency = ""
        var exchangeRateToBase = 1.0
        var foreignAmount = 0.0
        var fxGainLossBase = 0.0
        reader.beginObject()
        while (reader.hasNext()) {
            when (reader.nextName()) {
                "id" -> id = readLong(reader, 0L)
                "voucherNumber" -> voucherNumber = readString(reader, "")
                "voucherType" -> voucherType = readString(reader, "RECEIPT")
                "accountId" -> accountId = readLong(reader, 0L)
                "accountNameSnapshot" -> accountNameSnapshot = readString(reader, "")
                "amount" -> amount = readDouble(reader, 0.0)
                "paymentChannel" -> paymentChannel = readString(reader, "CASH")
                "notes" -> notes = readString(reader, "")
                "status" -> status = readString(reader, "APPROVED")
                "cancelReason" -> cancelReason = readNullableString(reader)
                "cancelledAt" -> cancelledAt = readNullableLong(reader)
                "createdAt" -> createdAt = readLong(reader, System.currentTimeMillis())
                "paymentCurrency" -> paymentCurrency = readString(reader, "")
                "exchangeRateToBase" -> exchangeRateToBase = readDouble(reader, 1.0)
                "foreignAmount" -> foreignAmount = readDouble(reader, 0.0)
                "fxGainLossBase" -> fxGainLossBase = readDouble(reader, 0.0)
                else -> reader.skipValue()
            }
        }
        reader.endObject()
        return VoucherEntity(
            id = id,
            activityId = actId,
            voucherNumber = voucherNumber,
            voucherType = voucherType,
            accountId = accountId,
            accountNameSnapshot = accountNameSnapshot,
            amount = amount,
            paymentChannel = paymentChannel,
            notes = notes,
            status = status,
            cancelReason = cancelReason,
            cancelledAt = cancelledAt,
            createdAt = createdAt,
            paymentCurrency = paymentCurrency,
            exchangeRateToBase = exchangeRateToBase,
            foreignAmount = foreignAmount,
            fxGainLossBase = fxGainLossBase
        )
    }

    private fun readExpense(reader: JsonReader, actId: Long): ExpenseEntity {
        var id = 0L
        var category = "أخرى"
        var description = ""
        var amount = 0.0
        var attachmentUri = ""
        var incurredAt = System.currentTimeMillis()
        var currencySymbol = ""
        var exchangeRateToBase = 1.0
        var foreignAmount = 0.0
        reader.beginObject()
        while (reader.hasNext()) {
            when (reader.nextName()) {
                "id" -> id = readLong(reader, 0L)
                "category" -> category = readString(reader, "أخرى")
                "description" -> description = readString(reader, "")
                "amount" -> amount = readDouble(reader, 0.0)
                "attachmentUri" -> attachmentUri = readString(reader, "")
                "incurredAt" -> incurredAt = readLong(reader, System.currentTimeMillis())
                "currencySymbol" -> currencySymbol = readString(reader, "")
                "exchangeRateToBase" -> exchangeRateToBase = readDouble(reader, 1.0)
                "foreignAmount" -> foreignAmount = readDouble(reader, 0.0)
                else -> reader.skipValue()
            }
        }
        reader.endObject()
        return ExpenseEntity(
            id = id,
            activityId = actId,
            category = category,
            description = description,
            amount = amount,
            attachmentUri = attachmentUri,
            incurredAt = incurredAt,
            currencySymbol = currencySymbol,
            exchangeRateToBase = exchangeRateToBase,
            foreignAmount = foreignAmount
        )
    }

    private fun readRecurringExpense(reader: JsonReader, actId: Long): RecurringExpenseEntity {
        var id = 0L
        var category = "أخرى"
        var description = ""
        var amount = 0.0
        var lastLoggedAt: Long? = null
        reader.beginObject()
        while (reader.hasNext()) {
            when (reader.nextName()) {
                "id" -> id = readLong(reader, 0L)
                "category" -> category = readString(reader, "أخرى")
                "description" -> description = readString(reader, "")
                "amount" -> amount = readDouble(reader, 0.0)
                "lastLoggedAt" -> lastLoggedAt = readNullableLong(reader)
                else -> reader.skipValue()
            }
        }
        reader.endObject()
        return RecurringExpenseEntity(id = id, activityId = actId, category = category, description = description, amount = amount, lastLoggedAt = lastLoggedAt)
    }

    private fun readOwnerDrawing(reader: JsonReader, actId: Long): OwnerDrawingEntity {
        var id = 0L
        var partnerName = "الشريك"
        var amount = 0.0
        var notes = ""
        var drawnAt = System.currentTimeMillis()
        var currencySymbol = ""
        var exchangeRateToBase = 1.0
        var foreignAmount = 0.0
        reader.beginObject()
        while (reader.hasNext()) {
            when (reader.nextName()) {
                "id" -> id = readLong(reader, 0L)
                "partnerName" -> partnerName = readString(reader, "الشريك")
                "amount" -> amount = readDouble(reader, 0.0)
                "notes" -> notes = readString(reader, "")
                "drawnAt" -> drawnAt = readLong(reader, System.currentTimeMillis())
                "currencySymbol" -> currencySymbol = readString(reader, "")
                "exchangeRateToBase" -> exchangeRateToBase = readDouble(reader, 1.0)
                "foreignAmount" -> foreignAmount = readDouble(reader, 0.0)
                else -> reader.skipValue()
            }
        }
        reader.endObject()
        return OwnerDrawingEntity(
            id = id,
            activityId = actId,
            partnerName = partnerName,
            amount = amount,
            notes = notes,
            drawnAt = drawnAt,
            currencySymbol = currencySymbol,
            exchangeRateToBase = exchangeRateToBase,
            foreignAmount = foreignAmount
        )
    }

    private fun readHeldCart(reader: JsonReader, actId: Long): HeldCartEntity {
        var id = 0L
        var label = ""
        var accountId: Long? = null
        var accountName = "عميل نقدي"
        var cartJson = "[]"
        var createdAt = System.currentTimeMillis()
        reader.beginObject()
        while (reader.hasNext()) {
            when (reader.nextName()) {
                "id" -> id = readLong(reader, 0L)
                "label" -> label = readString(reader, "")
                "accountId" -> accountId = readNullableLong(reader)
                "accountName" -> accountName = readString(reader, "عميل نقدي")
                "cartJson" -> cartJson = readString(reader, "[]")
                "createdAt" -> createdAt = readLong(reader, System.currentTimeMillis())
                else -> reader.skipValue()
            }
        }
        reader.endObject()
        return HeldCartEntity(id = id, activityId = actId, label = label, accountId = accountId, accountName = accountName, cartJson = cartJson, createdAt = createdAt)
    }

    private fun readShiftClosing(reader: JsonReader, actId: Long): ShiftClosingEntity {
        var id = 0L
        var openedAt = System.currentTimeMillis()
        var closedAt = openedAt
        var expectedCash = 0.0
        var actualCash = 0.0
        var variance = 0.0
        var cardBankTotal = 0.0
        var salesTotal = 0.0
        var notes = ""
        reader.beginObject()
        while (reader.hasNext()) {
            when (reader.nextName()) {
                "id" -> id = readLong(reader, 0L)
                "openedAt" -> openedAt = readLong(reader, System.currentTimeMillis())
                "closedAt" -> closedAt = readLong(reader, System.currentTimeMillis())
                "expectedCash" -> expectedCash = readDouble(reader, 0.0)
                "actualCash" -> actualCash = readDouble(reader, 0.0)
                "variance" -> variance = readDouble(reader, 0.0)
                "cardBankTotal" -> cardBankTotal = readDouble(reader, 0.0)
                "salesTotal" -> salesTotal = readDouble(reader, 0.0)
                "notes" -> notes = readString(reader, "")
                else -> reader.skipValue()
            }
        }
        reader.endObject()
        return ShiftClosingEntity(
            id = id,
            activityId = actId,
            openedAt = openedAt,
            closedAt = closedAt,
            expectedCash = expectedCash,
            actualCash = actualCash,
            variance = variance,
            cardBankTotal = cardBankTotal,
            salesTotal = salesTotal,
            notes = notes
        )
    }

    private fun readTemplate(reader: JsonReader, actId: Long): MessageTemplateEntity {
        var id = 0L
        var title = ""
        var mode = "VARIABLE"
        var body = ""
        var isDefault = false
        reader.beginObject()
        while (reader.hasNext()) {
            when (reader.nextName()) {
                "id" -> id = readLong(reader, 0L)
                "title" -> title = readString(reader, "")
                "mode" -> mode = readString(reader, "VARIABLE")
                "body" -> body = readString(reader, "")
                "isDefault" -> isDefault = readBool(reader, false)
                else -> reader.skipValue()
            }
        }
        reader.endObject()
        return MessageTemplateEntity(id = id, activityId = actId, title = title, mode = mode, body = body, isDefault = isDefault)
    }

    private fun readMessageLog(reader: JsonReader, actId: Long): MessageLogEntity {
        var id = 0L
        var accountId: Long? = null
        var recipientName = ""
        var recipientPhone = ""
        var channel = "WHATSAPP"
        var messageBody = ""
        var sentAt = System.currentTimeMillis()
        reader.beginObject()
        while (reader.hasNext()) {
            when (reader.nextName()) {
                "id" -> id = readLong(reader, 0L)
                "accountId" -> accountId = readNullableLong(reader)
                "recipientName" -> recipientName = readString(reader, "")
                "recipientPhone" -> recipientPhone = readString(reader, "")
                "channel" -> channel = readString(reader, "WHATSAPP")
                "messageBody" -> messageBody = readString(reader, "")
                "sentAt" -> sentAt = readLong(reader, System.currentTimeMillis())
                else -> reader.skipValue()
            }
        }
        reader.endObject()
        return MessageLogEntity(
            id = id,
            activityId = actId,
            accountId = accountId,
            recipientName = recipientName,
            recipientPhone = recipientPhone,
            channel = channel,
            messageBody = messageBody,
            sentAt = sentAt
        )
    }

    private fun readAuditLog(reader: JsonReader, actId: Long): AuditLogEntity {
        var id = 0L
        var entityType = ""
        var entityId = 0L
        var action = ""
        var summary = ""
        var reason = ""
        var createdAt = System.currentTimeMillis()
        reader.beginObject()
        while (reader.hasNext()) {
            when (reader.nextName()) {
                "id" -> id = readLong(reader, 0L)
                "entityType" -> entityType = readString(reader, "")
                "entityId" -> entityId = readLong(reader, 0L)
                "action" -> action = readString(reader, "")
                "summary" -> summary = readString(reader, "")
                "reason" -> reason = readString(reader, "")
                "createdAt" -> createdAt = readLong(reader, System.currentTimeMillis())
                else -> reader.skipValue()
            }
        }
        reader.endObject()
        return AuditLogEntity(
            id = id,
            activityId = actId,
            entityType = entityType,
            entityId = entityId,
            action = action,
            summary = summary,
            reason = reason,
            createdAt = createdAt
        )
    }

    private fun readJournalEntry(reader: JsonReader, actId: Long): JournalEntryEntity {
        var id = 0L
        var entryNumber = ""
        var sourceType = ""
        var sourceId = 0L
        var referenceNumber = ""
        var description = ""
        var entryDate = System.currentTimeMillis()
        var totalDebit = 0.0
        var totalCredit = 0.0
        var isReversed = false
        var createdAt = System.currentTimeMillis()
        reader.beginObject()
        while (reader.hasNext()) {
            when (reader.nextName()) {
                "id" -> id = readLong(reader, 0L)
                "entryNumber" -> entryNumber = readString(reader, "")
                "sourceType" -> sourceType = readString(reader, "")
                "sourceId" -> sourceId = readLong(reader, 0L)
                "referenceNumber" -> referenceNumber = readString(reader, "")
                "description" -> description = readString(reader, "")
                "entryDate" -> entryDate = readLong(reader, System.currentTimeMillis())
                "totalDebit" -> totalDebit = readDouble(reader, 0.0)
                "totalCredit" -> totalCredit = readDouble(reader, 0.0)
                "isReversed" -> isReversed = readBool(reader, false)
                "createdAt" -> createdAt = readLong(reader, System.currentTimeMillis())
                else -> reader.skipValue()
            }
        }
        reader.endObject()
        return JournalEntryEntity(
            id = id,
            activityId = actId,
            entryNumber = entryNumber,
            sourceType = sourceType,
            sourceId = sourceId,
            referenceNumber = referenceNumber,
            description = description,
            entryDate = entryDate,
            totalDebit = totalDebit,
            totalCredit = totalCredit,
            isReversed = isReversed,
            createdAt = createdAt
        )
    }

    private fun readJournalLine(reader: JsonReader, actId: Long): JournalLineEntity {
        var id = 0L
        var entryId = 0L
        var accountCode = ""
        var accountNameAr = ""
        var debit = 0.0
        var credit = 0.0
        var lineMemo = ""
        reader.beginObject()
        while (reader.hasNext()) {
            when (reader.nextName()) {
                "id" -> id = readLong(reader, 0L)
                "entryId" -> entryId = readLong(reader, 0L)
                "accountCode" -> accountCode = readString(reader, "")
                "accountNameAr" -> accountNameAr = readString(reader, "")
                "debit" -> debit = readDouble(reader, 0.0)
                "credit" -> credit = readDouble(reader, 0.0)
                "lineMemo" -> lineMemo = readString(reader, "")
                else -> reader.skipValue()
            }
        }
        reader.endObject()
        return JournalLineEntity(
            id = id,
            activityId = actId,
            entryId = entryId,
            accountCode = accountCode,
            accountNameAr = accountNameAr,
            debit = debit,
            credit = credit,
            lineMemo = lineMemo
        )
    }

    private fun readString(reader: JsonReader, default: String): String =
        if (reader.peek() == JsonToken.NULL) {
            reader.nextNull(); default
        } else reader.nextString()

    private fun readNullableString(reader: JsonReader): String? =
        if (reader.peek() == JsonToken.NULL) {
            reader.nextNull(); null
        } else reader.nextString()

    private fun readLong(reader: JsonReader, default: Long): Long =
        if (reader.peek() == JsonToken.NULL) {
            reader.nextNull(); default
        } else reader.nextLong()

    private fun readNullableLong(reader: JsonReader): Long? =
        if (reader.peek() == JsonToken.NULL) {
            reader.nextNull(); null
        } else reader.nextLong()

    private fun readInt(reader: JsonReader, default: Int): Int =
        if (reader.peek() == JsonToken.NULL) {
            reader.nextNull(); default
        } else reader.nextInt()

    private fun readDouble(reader: JsonReader, default: Double): Double =
        if (reader.peek() == JsonToken.NULL) {
            reader.nextNull(); default
        } else reader.nextDouble()

    private fun readBool(reader: JsonReader, default: Boolean): Boolean =
        if (reader.peek() == JsonToken.NULL) {
            reader.nextNull(); default
        } else reader.nextBoolean()
}
