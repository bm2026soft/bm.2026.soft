package com.example

import android.content.Context
import android.graphics.Canvas
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AccountEntity
import com.example.data.local.ExpenseEntity
import com.example.data.local.InvoiceEntity
import com.example.data.local.InvoiceLineEntity
import com.example.data.local.InvoiceType
import com.example.data.local.ItemEntity
import com.example.data.local.OwnerDrawingEntity
import com.example.data.local.PartyType
import com.example.data.local.PaymentMethod
import com.example.data.local.TajerDatabase
import com.example.data.local.UserRole
import com.example.data.local.VoucherType
import com.example.data.repository.DataClearScope
import com.example.data.repository.SettingsResetScope
import com.example.data.repository.TajerRepository
import com.example.domain.ActivityType
import com.example.domain.ActivityUiConfig
import com.example.domain.AppFontChoice
import com.example.domain.AppLanguage
import com.example.domain.CurrencyCatalog
import com.example.domain.UiConfigPreset
import com.example.util.JsonBackupEngine
import com.example.util.PdfExportEngine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements
import org.robolectric.shadow.api.Shadow
import java.io.File
import java.io.OutputStream

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class TajerRepositoryBackupTest {

    private lateinit var context: Context
    private lateinit var db: TajerDatabase
    private lateinit var repo: TajerRepository

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, TajerDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repo = TajerRepository(db)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun resetSettingsOnly_preservesAllBusinessDataWhileRestoringDefaults() = runTest {
        val actId = repo.createActivityAndActivate(
            businessName = "متجر البركة",
            senderName = "البركة",
            currencySymbol = "ر.س",
            activityType = ActivityType.GROCERY,
            loadSampleData = false
        )
        repo.upsertItem(
            ItemEntity(activityId = actId, name = "أرز بسمتي", sellingPrice = 55.0, stockQuantity = 10.0)
        )
        repo.upsertAccount(
            AccountEntity(activityId = actId, partyType = PartyType.CUSTOMER, name = "سالم", balance = 320.0)
        )
        repo.updateSettings {
            it.copy(
                fontFamily = AppFontChoice.SYSTEM.code,
                fontScale = 1.26f,
                boldTextMode = true,
                vatEnabled = true,
                vatRatePercent = 15.0,
                allowOutOfStockSale = true,
                rbacEnabled = true,
                adminPin = "9999",
                activeRole = UserRole.CASHIER
            )
        }
        assertTrue(db.settingsDao().getSettingsOnce()!!.allowOutOfStockSale)
        val act = db.settingsDao().getActivityById(actId)!!
        repo.updateActivityProfile(
            act.copy(uiConfigJson = ActivityUiConfig.forPreset(UiConfigPreset.SHOW_ALL, ActivityType.GROCERY).toJson())
        )

        repo.resetSettingsOnly(actId, SettingsResetScope.ALL_SETTINGS)

        val settingsAfter = db.settingsDao().getSettingsOnce()!!
        val actAfter = db.settingsDao().getActivityById(actId)!!
        assertEquals("CAIRO", settingsAfter.fontFamily)
        assertEquals(1.0f, settingsAfter.fontScale, 0.001f)
        assertFalse(settingsAfter.boldTextMode)
        assertFalse(settingsAfter.vatEnabled)
        assertFalse(settingsAfter.allowOutOfStockSale)
        assertFalse(settingsAfter.rbacEnabled)
        assertEquals("1234", settingsAfter.adminPin)
        assertEquals("", actAfter.uiConfigJson)

        // Business data remains completely untouched
        assertEquals(1, db.itemDao().getAllItemsForActivity(actId).size)
        assertEquals(1, db.accountDao().getAllAccountsForActivity(actId).size)
    }

    @Test
    fun clearDataScope_handlesTransactionsBalancesInventoryAndFactoryWipe() = runTest {
        val actId = repo.createActivityAndActivate(
            businessName = "صيدلية الشفاء",
            senderName = "الشفاء",
            currencySymbol = "ر.س",
            activityType = ActivityType.PHARMACY,
            loadSampleData = false
        )
        val itemId = repo.upsertItem(
            ItemEntity(activityId = actId, name = "فيتامين د", sellingPrice = 40.0, stockQuantity = 20.0)
        )
        val accId = repo.upsertAccount(
            AccountEntity(activityId = actId, partyType = PartyType.CUSTOMER, name = "نواف", balance = 100.0)
        )
        val invId = db.invoiceDao().insertInvoice(
            InvoiceEntity(
                activityId = actId,
                invoiceNumber = "INV-1",
                invoiceType = InvoiceType.SALE,
                accountId = accId,
                accountNameSnapshot = "نواف",
                paymentMethod = PaymentMethod.CREDIT,
                subtotal = 40.0,
                totalAmount = 40.0,
                paidAmount = 0.0,
                remainingAmount = 40.0
            )
        )
        db.invoiceDao().insertInvoiceLines(
            listOf(
                InvoiceLineEntity(
                    invoiceId = invId,
                    activityId = actId,
                    itemId = itemId,
                    itemNameSnapshot = "فيتامين د",
                    unitSnapshot = "علبة",
                    quantity = 1.0,
                    unitPrice = 40.0,
                    costAtSale = 25.0,
                    lineTotal = 40.0
                )
            )
        )
        db.expenseMessagingDao().insertExpense(
            ExpenseEntity(activityId = actId, category = "كهرباء", description = "فاتورة كهرباء", amount = 150.0)
        )

        // 1. Clear transactions & zero balances -> keeps accounts, items, expenses
        repo.clearDataScope(actId, DataClearScope.TRANSACTIONS_AND_BALANCES)
        assertEquals(0, db.invoiceDao().getInvoicesBatch(actId, 0L, 50).size)
        val accAfterZero = db.accountDao().getAccountById(accId)!!
        assertEquals(0.0, accAfterZero.balance, 0.001)
        assertEquals(1, db.itemDao().getAllItemsForActivity(actId).size)
        assertEquals(1, db.expenseMessagingDao().getExpensesBatch(actId, 0L, 50).size)

        // 2. Clear inventory -> clears items only
        repo.clearDataScope(actId, DataClearScope.INVENTORY)
        assertEquals(0, db.itemDao().getAllItemsForActivity(actId).size)
        assertEquals(1, db.accountDao().getAllAccountsForActivity(actId).size)

        // 3. Factory wipe -> clears everything including activities
        repo.clearDataScope(actId, DataClearScope.FACTORY_WIPE)
        assertEquals(0, db.settingsDao().getAllActivitiesOnce().size)
    }

    @Test
    fun streamingJsonBackup_exportsAndRestoresUnlimitedBatchesAccurately() = runTest {
        val actId = repo.createActivityAndActivate(
            businessName = "مستودع الجملة الكبير",
            senderName = "الجملة",
            currencySymbol = "ر.س",
            activityType = ActivityType.GENERAL,
            loadSampleData = false
        )
        repo.updateSettings { it.copy(fontFamily = AppFontChoice.SYSTEM.code, fontScale = 1.14f, allowOutOfStockSale = true) }

        // Insert 1,250 items (> 1,000 batch size) to exercise multi-batch keyset paging export & import
        val manyItems = (1..1250).map { idx ->
            ItemEntity(
                activityId = actId,
                name = "صنف جملة رقم $idx",
                barcode = "628100$idx",
                unit = "كرتون",
                purchasePrice = 10.0,
                sellingPrice = 15.0 + (idx % 5),
                stockQuantity = 100.0
            )
        }
        db.itemDao().upsertItems(manyItems)
        val accId = repo.upsertAccount(
            AccountEntity(activityId = actId, partyType = PartyType.CUSTOMER, name = "عميل كبير", balance = 5000.0)
        )
        val invId = db.invoiceDao().insertInvoice(
            InvoiceEntity(
                activityId = actId,
                invoiceNumber = "W-9001",
                invoiceType = InvoiceType.SALE,
                accountId = accId,
                accountNameSnapshot = "عميل كبير",
                subtotal = 500.0,
                totalAmount = 500.0,
                paidAmount = 500.0,
                remainingAmount = 0.0
            )
        )
        db.invoiceDao().insertInvoiceLines(
            listOf(
                InvoiceLineEntity(
                    invoiceId = invId,
                    activityId = actId,
                    itemId = 1L,
                    itemNameSnapshot = "صنف جملة رقم 1",
                    unitSnapshot = "كرتون",
                    quantity = 10.0,
                    unitPrice = 50.0,
                    costAtSale = 30.0,
                    lineTotal = 500.0
                )
            )
        )

        val backupFile = File(context.cacheDir, "tajer_streaming_test.json")
        if (backupFile.exists()) backupFile.delete()
        val uri = Uri.fromFile(backupFile)

        val progressUpdates = mutableListOf<Int>()
        val exportedCount = JsonBackupEngine.exportBackupToUri(context, db, uri) { processed ->
            progressUpdates.add(processed)
        }
        assertTrue(exportedCount >= 1252)
        assertTrue(backupFile.length() > 10_000)
        assertTrue(progressUpdates.isNotEmpty())

        // Wipe DB completely then restore from streaming JSON
        db.clearAllTables()
        assertEquals(0, db.settingsDao().getAllActivitiesOnce().size)

        val restoreProgress = mutableListOf<Int>()
        val restoredCount = JsonBackupEngine.restoreBackupFromUri(context, db, uri) { processed ->
            restoreProgress.add(processed)
        }
        assertTrue(restoredCount >= 1252)
        assertTrue(restoreProgress.isNotEmpty())

        val restoredSettings = db.settingsDao().getSettingsOnce()
        assertNotNull(restoredSettings)
        assertEquals(AppFontChoice.SYSTEM.code, restoredSettings?.fontFamily)
        assertTrue(restoredSettings?.allowOutOfStockSale == true)
        assertEquals(1250, db.itemDao().getAllItemsForActivity(actId).size)
        assertEquals(1, db.accountDao().getAllAccountsForActivity(actId).size)
        assertEquals(1, db.invoiceDao().getInvoicesBatch(actId, 0L, 50).size)

        backupFile.delete()
    }

    @Test
    fun yemeniRialDefault_andMultiCurrencyFxAccounting_workEndToEnd() = runTest {
        val actId = repo.createActivityAndActivate(
            businessName = "محلات صنعاء التجارية",
            senderName = "صنعاء التجارية",
            currencySymbol = CurrencyCatalog.DEFAULT_BASE_CURRENCY,
            activityType = ActivityType.GROCERY,
            loadSampleData = false
        )

        // 1. Default settings use Yemeni Rial, showDecimals = false, appLanguage = "ar"
        val settings = db.settingsDao().getSettingsOnce()!!
        assertEquals("ar", settings.appLanguage)
        assertFalse(settings.showDecimals)
        val currencies = db.settingsDao().getCurrenciesOnce(actId)
        val yer = currencies.first { it.symbol == "ر.ي" }
        val sar = currencies.first { it.symbol == "ر.س" }
        val usd = currencies.first { it.symbol == "$" }
        assertTrue(yer.isBase)
        assertEquals(1.0, yer.rateToBase, 0.0001)
        assertEquals(140.0, sar.rateToBase, 0.0001)
        assertEquals(530.0, usd.rateToBase, 0.0001)

        // Preserve chosen language across settings reset
        repo.updateSettings { it.copy(appLanguage = AppLanguage.FR.code) }
        repo.resetSettingsOnly(actId, SettingsResetScope.ALL_SETTINGS)
        assertEquals(AppLanguage.FR.code, db.settingsDao().getSettingsOnce()!!.appLanguage)

        // 2. Multi-currency POS sale & customer FX receipt voucher
        val itemId = repo.upsertItem(
            ItemEntity(activityId = actId, name = "بن يمني فاخر", unit = "كجم", purchasePrice = 4000.0, sellingPrice = 5300.0, stockQuantity = 20.0)
        )
        val custId = repo.upsertAccount(
            AccountEntity(activityId = actId, partyType = PartyType.CUSTOMER, name = "شركة الخليج", balance = 0.0)
        )
        // Sale of 10 kg @ 5,300 = 53,000 YER on credit
        repo.postInvoice(
            activityId = actId,
            invoiceType = InvoiceType.SALE,
            accountId = custId,
            accountNameSnapshot = "شركة الخليج",
            paymentMethod = PaymentMethod.CREDIT,
            discount = 0.0,
            vatAmount = 0.0,
            vatInclusive = true,
            paidAmount = 0.0,
            cashReceived = 0.0,
            isQuotation = false,
            isReturn = false,
            parentInvoiceId = null,
            notes = "بيع آجل",
            lines = listOf(
                InvoiceLineEntity(
                    activityId = actId,
                    invoiceId = 0L,
                    itemId = itemId,
                    itemNameSnapshot = "بن يمني فاخر",
                    unitSnapshot = "كجم",
                    quantity = 10.0,
                    unitPrice = 5300.0,
                    costAtSale = 4000.0,
                    lineTotal = 53000.0
                )
            )
        )
        assertEquals(53000.0, db.accountDao().getAccountById(custId)!!.balance, 0.01)

        // Customer pays $100 USD @ 535 YER (= 53,500 YER) to settle 53,000 YER full debt -> +500 FX Gain!
        val vchId = repo.postVoucher(
            activityId = actId,
            voucherType = VoucherType.RECEIPT,
            accountId = custId,
            amount = 53000.0,
            paymentChannel = "CASH",
            notes = "تحصيل بالدولار",
            paymentCurrency = "$",
            exchangeRateToBase = 535.0,
            foreignAmountInput = 100.0,
            settledBaseAmount = 53000.0
        )
        assertEquals(0.0, db.accountDao().getAccountById(custId)!!.balance, 0.01)

        // Direct cash sale in SAR (100 SAR @ 140 = 14,000 YER)
        repo.postInvoice(
            activityId = actId,
            invoiceType = InvoiceType.SALE,
            accountId = null,
            accountNameSnapshot = "عميل نقدي",
            paymentMethod = PaymentMethod.CASH,
            discount = 0.0,
            vatAmount = 0.0,
            vatInclusive = true,
            paidAmount = 14000.0,
            cashReceived = 14000.0,
            isQuotation = false,
            isReturn = false,
            parentInvoiceId = null,
            notes = "بيع بالريال السعودي",
            lines = listOf(
                InvoiceLineEntity(
                    activityId = actId,
                    invoiceId = 0L,
                    itemId = itemId,
                    itemNameSnapshot = "بن يمني فاخر",
                    unitSnapshot = "كجم",
                    quantity = 2.0,
                    unitPrice = 7000.0,
                    costAtSale = 4000.0,
                    lineTotal = 14000.0
                )
            ),
            paymentCurrency = "ر.س",
            exchangeRateToBase = 140.0,
            foreignPaidAmountInput = 100.0
        )

        val pl = repo.observeProfitLoss(actId, 0L, System.currentTimeMillis() + 86_400_000L).first()
        assertEquals(500.0, pl.fxGainLossTotal, 0.01)
        val usdVault = pl.currencyVaults.first { it.symbol == "$" }
        val sarVault = pl.currencyVaults.first { it.symbol == "ر.س" }
        assertEquals(100.0, usdVault.cashBalance, 0.01)
        assertEquals(100.0, sarVault.cashBalance, 0.01)
        // Total treasury in YER base = 100 * 530 (latest USD rate) + 100 * 140 (SAR rate) = 67,000 YER
        assertEquals(67000.0, pl.totalTreasuryInBase, 0.01)

        // 3. Rebase currency from YER -> SAR and verify re-indexed rates
        repo.changeBaseCurrency(actId, "ر.س")
        val afterRebase = db.settingsDao().getCurrenciesOnce(actId)
        val newSar = afterRebase.first { it.symbol == "ر.س" }
        val newYer = afterRebase.first { it.symbol == "ر.ي" }
        assertTrue(newSar.isBase)
        assertEquals(1.0, newSar.rateToBase, 0.0001)
        assertFalse(newYer.isBase)
        assertEquals(0.0071, newYer.rateToBase, 0.0005)

        // 4. Backup v5 preserves currencies & FX voucher fields
        val fxFile = File(context.cacheDir, "tajer_fx_backup.json")
        val uri = Uri.fromFile(fxFile)
        JsonBackupEngine.exportBackupToUri(context, db, uri)
        db.clearAllTables()
        JsonBackupEngine.restoreBackupFromUri(context, db, uri)
        val restoredVch = db.accountingTxDao().getVoucher(vchId)!!
        assertEquals("$", restoredVch.paymentCurrency)
        assertEquals(100.0, restoredVch.foreignAmount, 0.01)
        assertEquals(500.0, restoredVch.fxGainLossBase, 0.01)
        assertTrue(db.settingsDao().getCurrenciesOnce(actId).any { it.symbol == "ر.س" && it.isBase })
        fxFile.delete()
    }

    @Test
    fun cpaAudit_paymentVoucherAddsCashInvoiceExcludedNoDoubleCountingAndReturnsWork() = runTest {
        val actId = repo.createActivityAndActivate(
            businessName = "متجر التدقيق المحاسبي",
            senderName = "التدقيق",
            currencySymbol = "ر.ي",
            activityType = ActivityType.GENERAL,
            loadSampleData = false
        )
        val itemId = repo.upsertItem(
            ItemEntity(activityId = actId, name = "صنف قياسي", unit = "حبة", purchasePrice = 40.0, sellingPrice = 100.0, stockQuantity = 50.0)
        )
        val custId = repo.upsertAccount(
            AccountEntity(activityId = actId, partyType = PartyType.CUSTOMER, name = "عميل المراجعة", balance = 0.0)
        )
        val supId = repo.upsertAccount(
            AccountEntity(activityId = actId, partyType = PartyType.SUPPLIER, name = "مورد المراجعة", balance = 0.0)
        )

        // 1. Cash invoice linked to customer MUST NOT add to customer debit balance or billed stats (Rule II.2)
        repo.postInvoice(
            activityId = actId,
            invoiceType = InvoiceType.SALE,
            accountId = custId,
            accountNameSnapshot = "عميل المراجعة",
            paymentMethod = PaymentMethod.CASH,
            discount = 0.0,
            vatAmount = 0.0,
            vatInclusive = true,
            paidAmount = 200.0,
            cashReceived = 200.0,
            isQuotation = false,
            isReturn = false,
            parentInvoiceId = null,
            notes = "فاتورة نقدية",
            lines = listOf(
                InvoiceLineEntity(
                    activityId = actId,
                    invoiceId = 0L,
                    itemId = itemId,
                    itemNameSnapshot = "صنف قياسي",
                    unitSnapshot = "حبة",
                    quantity = 2.0,
                    unitPrice = 100.0,
                    costAtSale = 40.0,
                    lineTotal = 200.0
                )
            )
        )
        assertEquals(0.0, db.accountDao().getAccountById(custId)!!.balance, 0.01)
        val billedAfterCash = db.invoiceDao().observeAccountBilledStats(actId).first()
        assertTrue(billedAfterCash.none { it.accountId == custId && it.netBilled > 0.005 })

        // 2. Credit invoice adds to customer debit balance (Rule II.1) -> +300
        val creditInvId = repo.postInvoice(
            activityId = actId,
            invoiceType = InvoiceType.SALE,
            accountId = custId,
            accountNameSnapshot = "عميل المراجعة",
            paymentMethod = PaymentMethod.CREDIT,
            discount = 0.0,
            vatAmount = 0.0,
            vatInclusive = true,
            paidAmount = 0.0,
            cashReceived = 0.0,
            isQuotation = false,
            isReturn = false,
            parentInvoiceId = null,
            notes = "فاتورة آجلة",
            lines = listOf(
                InvoiceLineEntity(
                    activityId = actId,
                    invoiceId = 0L,
                    itemId = itemId,
                    itemNameSnapshot = "صنف قياسي",
                    unitSnapshot = "حبة",
                    quantity = 3.0,
                    unitPrice = 100.0,
                    costAtSale = 40.0,
                    lineTotal = 300.0
                )
            )
        )
        assertEquals(300.0, db.accountDao().getAccountById(custId)!!.balance, 0.01)

        // 3. Receipt Voucher reduces customer debit balance (Rule II.3) -> 300 - 100 = 200
        val rcvId = repo.postVoucher(actId, VoucherType.RECEIPT, custId, 100.0, "CASH", "قبض نقدي")
        assertEquals(200.0, db.accountDao().getAccountById(custId)!!.balance, 0.01)

        // 4. Payment Voucher to customer INCREASES customer debit balance (Rule II.4 / Audit Q1) -> 200 + 50 = 250
        val payId = repo.postVoucher(actId, VoucherType.PAYMENT, custId, 50.0, "CASH", "صرف للعميل")
        assertEquals(250.0, db.accountDao().getAccountById(custId)!!.balance, 0.01)

        // 5. Statement of Account matches running balance = 250.0 and Cash invoice has 0 debit / 0 credit
        val stmt = repo.buildStatementWithOpening(actId, custId, 0L, System.currentTimeMillis() + 86_400_000L)
        assertEquals(0.0, stmt.openingBalance, 0.01)
        assertEquals(250.0, stmt.closingBalance, 0.01)
        val cashStmtRow = stmt.entries.first { it.description.contains("لا يؤثر على الرصيد") }
        assertEquals(0.0, cashStmtRow.debit, 0.01)
        assertEquals(0.0, cashStmtRow.credit, 0.01)
        assertEquals(0.0, cashStmtRow.runningBalance, 0.01)

        // 6. Cancelling Payment Voucher reverses cleanly (-50 -> 200) with ZERO double counting (Audit Q3)
        repo.cancelVoucher(actId, payId, "خطأ إدخال")
        assertEquals(200.0, db.accountDao().getAccountById(custId)!!.balance, 0.01)

        // Cancelling Receipt Voucher reverses cleanly (+100 -> 300)
        repo.cancelVoucher(actId, rcvId, "خطأ قبض")
        assertEquals(300.0, db.accountDao().getAccountById(custId)!!.balance, 0.01)

        // 7. Returns: Credit Return reduces customer balance (300 -> 200); Cash Return does NOT change AR (200 -> 200)
        repo.postInvoice(
            activityId = actId,
            invoiceType = InvoiceType.SALE,
            accountId = custId,
            accountNameSnapshot = "عميل المراجعة",
            paymentMethod = PaymentMethod.CREDIT,
            discount = 0.0,
            vatAmount = 0.0,
            vatInclusive = true,
            paidAmount = 0.0,
            cashReceived = 0.0,
            isQuotation = false,
            isReturn = true,
            parentInvoiceId = creditInvId,
            notes = "مرتجع آجل",
            lines = listOf(
                InvoiceLineEntity(
                    activityId = actId,
                    invoiceId = 0L,
                    itemId = itemId,
                    itemNameSnapshot = "صنف قياسي",
                    unitSnapshot = "حبة",
                    quantity = 1.0,
                    unitPrice = 100.0,
                    costAtSale = 40.0,
                    lineTotal = 100.0
                )
            )
        )
        assertEquals(200.0, db.accountDao().getAccountById(custId)!!.balance, 0.01)

        repo.postInvoice(
            activityId = actId,
            invoiceType = InvoiceType.SALE,
            accountId = custId,
            accountNameSnapshot = "عميل المراجعة",
            paymentMethod = PaymentMethod.CASH,
            discount = 0.0,
            vatAmount = 0.0,
            vatInclusive = true,
            paidAmount = 100.0,
            cashReceived = 0.0,
            isQuotation = false,
            isReturn = true,
            parentInvoiceId = creditInvId,
            notes = "مرتجع نقدي",
            lines = listOf(
                InvoiceLineEntity(
                    activityId = actId,
                    invoiceId = 0L,
                    itemId = itemId,
                    itemNameSnapshot = "صنف قياسي",
                    unitSnapshot = "حبة",
                    quantity = 1.0,
                    unitPrice = 100.0,
                    costAtSale = 40.0,
                    lineTotal = 100.0
                )
            )
        )
        assertEquals(200.0, db.accountDao().getAccountById(custId)!!.balance, 0.01)
        // Stock: 50 - 2 (cash) - 3 (credit) + 1 (ret credit) + 1 (ret cash) = 47
        assertEquals(47.0, db.itemDao().getItemById(itemId)!!.stockQuantity, 0.01)

        // 8. Supplier Credit Purchase (+500), Supplier Payment (-150 -> 350), Supplier Receipt (+50 -> 400), Cancel Receipt (-50 -> 350)
        repo.postInvoice(
            activityId = actId,
            invoiceType = InvoiceType.PURCHASE,
            accountId = supId,
            accountNameSnapshot = "مورد المراجعة",
            paymentMethod = PaymentMethod.CREDIT,
            discount = 0.0,
            vatAmount = 0.0,
            vatInclusive = true,
            paidAmount = 0.0,
            cashReceived = 0.0,
            isQuotation = false,
            isReturn = false,
            parentInvoiceId = null,
            notes = "شراء آجل",
            lines = listOf(
                InvoiceLineEntity(
                    activityId = actId,
                    invoiceId = 0L,
                    itemId = itemId,
                    itemNameSnapshot = "صنف قياسي",
                    unitSnapshot = "حبة",
                    quantity = 12.5,
                    unitPrice = 40.0,
                    costAtSale = 40.0,
                    lineTotal = 500.0
                )
            )
        )
        assertEquals(500.0, db.accountDao().getAccountById(supId)!!.balance, 0.01)
        repo.postVoucher(actId, VoucherType.PAYMENT, supId, 150.0, "CASH", "سداد للمورد")
        assertEquals(350.0, db.accountDao().getAccountById(supId)!!.balance, 0.01)
        val supRcvId = repo.postVoucher(actId, VoucherType.RECEIPT, supId, 50.0, "CASH", "استلام نقدية من المورد")
        assertEquals(400.0, db.accountDao().getAccountById(supId)!!.balance, 0.01)
        repo.cancelVoucher(actId, supRcvId, "إلغاء")
        assertEquals(350.0, db.accountDao().getAccountById(supId)!!.balance, 0.01)

        // 9. Double-Entry integrity holds across ALL generated journal entries
        val (allBalanced, entryCount) = repo.verifyDoubleEntryJournalIntegrity(actId)
        assertTrue(allBalanced)
        assertTrue(entryCount >= 8)
    }

    @Test
    @Config(sdk = [36], shadows = [ShadowTestPdfDocument::class, ShadowTestPdfPage::class])
    fun financialStatements_trialBalanceAndPdfAndBackupV6_areBalanced() = runTest {
        val actId = repo.createActivityAndActivate(
            businessName = "شركة القوائم المتوازنة",
            senderName = "القوائم",
            currencySymbol = "ر.ي",
            activityType = ActivityType.GENERAL,
            loadSampleData = false
        )
        val itemId = repo.upsertItem(
            ItemEntity(activityId = actId, name = "بضاعة تجارية", unit = "قطعة", purchasePrice = 100.0, sellingPrice = 150.0, stockQuantity = 10.0)
        )
        val custId = repo.upsertAccount(
            AccountEntity(activityId = actId, partyType = PartyType.CUSTOMER, name = "عميل مالي", balance = 500.0)
        )

        // Credit sale of 4 units (600 rev, 400 COGS) -> cust balance becomes 500 + 600 = 1100
        val saleId = repo.postInvoice(
            activityId = actId,
            invoiceType = InvoiceType.SALE,
            accountId = custId,
            accountNameSnapshot = "عميل مالي",
            paymentMethod = PaymentMethod.CREDIT,
            discount = 0.0,
            vatAmount = 0.0,
            vatInclusive = true,
            paidAmount = 0.0,
            cashReceived = 0.0,
            isQuotation = false,
            isReturn = false,
            parentInvoiceId = null,
            notes = "مبيعات آجلة",
            lines = listOf(
                InvoiceLineEntity(
                    activityId = actId,
                    invoiceId = 0L,
                    itemId = itemId,
                    itemNameSnapshot = "بضاعة تجارية",
                    unitSnapshot = "قطعة",
                    quantity = 4.0,
                    unitPrice = 150.0,
                    costAtSale = 100.0,
                    lineTotal = 600.0
                )
            )
        )
        // Receipt 300 (CASH) -> cust balance = 800
        repo.postVoucher(actId, VoucherType.RECEIPT, custId, 300.0, "CASH", "دفعة")
        // Operating expense 80 (date = 0L should sanitize to > 0L)
        repo.insertExpense(
            ExpenseEntity(activityId = actId, category = "إيجار", description = "إيجار مكتب", amount = 80.0, incurredAt = 0L)
        )
        // Owner drawing 50
        repo.addOwnerDrawing(OwnerDrawingEntity(activityId = actId, partnerName = "المالك", amount = 50.0, notes = "سحب"))
        // Negative voucher rejected
        val invalidVoucher = repo.postVoucher(actId, VoucherType.RECEIPT, custId, -25.0, "CASH", "سالب")
        assertEquals(0L, invalidVoucher)

        // Statement with initial opening balance = 500 -> closingBalance = 800
        val stmt = repo.buildStatementWithOpening(actId, custId, 0L, System.currentTimeMillis() + 86_400_000L)
        assertEquals(500.0, stmt.openingBalance, 0.01)
        assertEquals(800.0, stmt.closingBalance, 0.01)

        // Financial Statements Bundle
        val bundle = repo.getFinancialStatementsSnapshot(actId, 0L, System.currentTimeMillis() + 86_400_000L)
        assertTrue(bundle.trialBalance.isBalanced)
        assertEquals(bundle.trialBalance.totalPeriodDebit, bundle.trialBalance.totalPeriodCredit, 0.01)
        assertEquals(bundle.trialBalance.totalClosingDebit, bundle.trialBalance.totalClosingCredit, 0.01)
        assertTrue(bundle.balanceSheet.isBalanced)
        assertEquals(bundle.balanceSheet.totalAssets, bundle.balanceSheet.totalLiabilitiesAndEquity, 0.01)
        assertEquals(120.0, bundle.incomeStatement.netProfit, 0.01) // 600 - 400 - 80
        assertEquals(170.0, bundle.cashFlow.closingCashAndBank, 0.01) // 300 - 80 - 50
        assertEquals(bundle.balanceSheet.totalEquity, bundle.equityChanges.endingEquity, 0.01)

        // Cancel invoice reverses debt (-600 -> 200) and stock (6 -> 10)
        repo.cancelInvoice(actId, saleId, "إلغاء تجريبي")
        assertEquals(200.0, db.accountDao().getAccountById(custId)!!.balance, 0.01)
        assertEquals(10.0, db.itemDao().getItemById(itemId)!!.stockQuantity, 0.01)
        val (allJBalanced, _) = repo.verifyDoubleEntryJournalIntegrity(actId)
        assertTrue(allJBalanced)

        // Export Financial Statements PDF & check valid %PDF header
        val act = db.settingsDao().getActivityById(actId)!!
        val pdfFile = File(context.cacheDir, "tajer_statements_test.pdf")
        if (pdfFile.exists()) pdfFile.delete()
        PdfExportEngine.exportFinancialStatementsPdfToUri(
            context = context,
            uri = Uri.fromFile(pdfFile),
            activity = act,
            periodLabel = "كل الفترات",
            statements = bundle
        )
        assertTrue(pdfFile.exists() && pdfFile.length() > 30)
        val header = pdfFile.inputStream().use { ins -> ByteArray(5).also { ins.read(it) } }.decodeToString()
        assertEquals("%PDF-", header)
        pdfFile.delete()

        // JSON Backup v6 preserves Double-Entry journal entries & lines
        val jFile = File(context.cacheDir, "tajer_v6_backup.json")
        val jUri = Uri.fromFile(jFile)
        val beforeCount = db.journalDao().countJournalEntries(actId)
        assertTrue(beforeCount > 0)
        JsonBackupEngine.exportBackupToUri(context, db, jUri)
        db.clearAllTables()
        JsonBackupEngine.restoreBackupFromUri(context, db, jUri)
        assertEquals(beforeCount, db.journalDao().countJournalEntries(actId))
        val (restoredBalanced, _) = repo.verifyDoubleEntryJournalIntegrity(actId)
        assertTrue(restoredBalanced)
        jFile.delete()
    }
}

@Implements(PdfDocument::class)
class ShadowTestPdfDocument {
    private var closed = false
    private var openPage: PdfDocument.Page? = null
    private var pageCount = 0

    @Implementation
    fun __constructor__() {
        closed = false
    }

    @Implementation
    fun startPage(pageInfo: PdfDocument.PageInfo): PdfDocument.Page {
        check(!closed) { "document is closed!" }
        check(openPage == null) { "current page not finished" }
        val page = Shadow.newInstanceOf(PdfDocument.Page::class.java)
        Shadow.extract<ShadowTestPdfPage>(page).init(Canvas(), pageInfo)
        openPage = page
        pageCount++
        return page
    }

    @Implementation
    fun finishPage(page: PdfDocument.Page) {
        openPage = null
    }

    @Implementation
    fun writeTo(out: OutputStream) {
        out.write("%PDF-1.4\n% Tajer Pro Financial Statements ($pageCount pages)\n%%EOF\n".toByteArray())
    }

    @Implementation
    fun close() {
        closed = true
    }
}

@Implements(PdfDocument.Page::class)
class ShadowTestPdfPage {
    private lateinit var canvas: Canvas
    private lateinit var pageInfo: PdfDocument.PageInfo

    fun init(c: Canvas, info: PdfDocument.PageInfo) {
        canvas = c
        pageInfo = info
    }

    @Implementation
    fun getCanvas(): Canvas = canvas

    @Implementation
    fun getInfo(): PdfDocument.PageInfo = pageInfo
}
