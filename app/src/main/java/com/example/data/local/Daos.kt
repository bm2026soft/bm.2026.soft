package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.domain.MoneyMath
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.abs

data class TopSellingItemStat(
    val itemId: Long,
    val itemNameSnapshot: String,
    val totalQty: Double,
    val totalRevenue: Double,
    val totalProfit: Double
)

data class AccountBilledStat(
    val accountId: Long,
    val netBilled: Double
)

data class ExpenseCategoryStat(
    val category: String,
    val totalAmount: Double,
    val txCount: Int
)

data class InvoiceCurrencyFlowStat(
    val currencySymbol: String,
    val saleCashForeign: Double,
    val saleCardForeign: Double,
    val purchaseCashForeign: Double,
    val purchaseCardForeign: Double
)

data class VoucherCurrencyFlowStat(
    val currencySymbol: String,
    val receiptCashForeign: Double,
    val receiptCardForeign: Double,
    val paymentCashForeign: Double,
    val paymentCardForeign: Double
)

data class SimpleCurrencyOutflowStat(
    val currencySymbol: String,
    val outflowForeign: Double
)

@Dao
interface SettingsAndActivityDao {
    @Query("SELECT * FROM app_settings WHERE id = 1")
    fun observeSettings(): Flow<AppSettingsEntity?>

    @Query("SELECT * FROM app_settings WHERE id = 1")
    suspend fun getSettingsOnce(): AppSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(settings: AppSettingsEntity)

    @Query("SELECT * FROM activities ORDER BY createdAt ASC")
    fun observeAllActivities(): Flow<List<ActivityProfileEntity>>

    @Query("SELECT * FROM activities ORDER BY createdAt ASC")
    suspend fun getAllActivitiesOnce(): List<ActivityProfileEntity>

    @Query("SELECT * FROM activities WHERE id = :id")
    suspend fun getActivityById(id: Long): ActivityProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivity(activity: ActivityProfileEntity): Long

    @Update
    suspend fun updateActivity(activity: ActivityProfileEntity)

    @Query("SELECT * FROM currencies WHERE activityId = :activityId ORDER BY isBase DESC, isActive DESC, id ASC")
    fun observeCurrencies(activityId: Long): Flow<List<CurrencyEntity>>

    @Query("SELECT * FROM currencies WHERE activityId = :activityId ORDER BY isBase DESC, isActive DESC, id ASC")
    suspend fun getCurrenciesOnce(activityId: Long): List<CurrencyEntity>

    @Query("SELECT * FROM currencies WHERE activityId = :activityId AND id > :lastId ORDER BY id ASC LIMIT :batchSize")
    suspend fun getCurrenciesBatch(activityId: Long, lastId: Long, batchSize: Int): List<CurrencyEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCurrency(currency: CurrencyEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCurrencies(currencies: List<CurrencyEntity>)

    @Query("DELETE FROM currencies WHERE id = :id AND activityId = :activityId")
    suspend fun deleteCurrency(id: Long, activityId: Long)

    @Query("DELETE FROM currencies WHERE activityId = :activityId")
    suspend fun deleteCurrenciesForActivity(activityId: Long)
}

@Dao
interface ItemDao {
    @Query(
        """
        SELECT * FROM items
        WHERE activityId = :activityId
          AND (:query = '' OR name LIKE '%' || :query || '%' OR barcode LIKE '%' || :query || '%' OR scientificName LIKE '%' || :query || '%')
          AND (
            :filterMode = 'ALL'
            OR (:filterMode = 'LOW_STOCK' AND isService = 0 AND stockQuantity <= minStockAlert)
            OR (:filterMode = 'SERVICE' AND isService = 1)
            OR (:filterMode = 'FAVORITE' AND isFavorite = 1)
            OR (:filterMode = 'EXPIRING' AND expiryDate IS NOT NULL AND expiryDate <= :expiryThreshold)
          )
        ORDER BY isFavorite DESC, name ASC
        LIMIT :limit
        """
    )
    fun observePagedItems(
        activityId: Long,
        query: String,
        filterMode: String,
        expiryThreshold: Long,
        limit: Int
    ): Flow<List<ItemEntity>>

    @Query("SELECT * FROM items WHERE activityId = :activityId AND isFavorite = 1 ORDER BY name ASC LIMIT 20")
    fun observeFavoriteItems(activityId: Long): Flow<List<ItemEntity>>

    @Query("SELECT * FROM items WHERE activityId = :activityId")
    suspend fun getAllItemsForActivity(activityId: Long): List<ItemEntity>

    @Query("SELECT * FROM items WHERE activityId = :activityId ORDER BY name ASC")
    fun observeAllItemsForActivity(activityId: Long): Flow<List<ItemEntity>>

    @Query("SELECT * FROM items WHERE activityId = :activityId AND isService = 0 AND stockQuantity <= minStockAlert ORDER BY stockQuantity ASC LIMIT 100")
    fun observeLowStockItems(activityId: Long): Flow<List<ItemEntity>>

    @Query("SELECT * FROM items WHERE activityId = :activityId AND expiryDate IS NOT NULL AND expiryDate <= :threshold ORDER BY expiryDate ASC LIMIT 100")
    fun observeExpiringItems(activityId: Long, threshold: Long): Flow<List<ItemEntity>>

    @Query("SELECT * FROM items WHERE id = :id")
    suspend fun getItemById(id: Long): ItemEntity?

    @Query("SELECT * FROM items WHERE activityId = :activityId AND barcode = :barcode AND barcode != '' LIMIT 1")
    suspend fun findByBarcode(activityId: Long, barcode: String): ItemEntity?

    @Query("SELECT * FROM items WHERE activityId = :activityId AND LOWER(TRIM(name)) = LOWER(TRIM(:name)) LIMIT 1")
    suspend fun findByName(activityId: Long, name: String): ItemEntity?

    @Query("SELECT * FROM items WHERE activityId = :activityId AND id > :lastId ORDER BY id ASC LIMIT :batchSize")
    suspend fun getItemsBatch(activityId: Long, lastId: Long, batchSize: Int): List<ItemEntity>

    @Query("SELECT COUNT(*) FROM items WHERE activityId = :activityId")
    fun observeItemCount(activityId: Long): Flow<Int>

    @Query("SELECT COALESCE(SUM(CASE WHEN isService = 0 THEN stockQuantity * purchasePrice ELSE 0.0 END), 0.0) FROM items WHERE activityId = :activityId")
    fun observeInventoryCostValue(activityId: Long): Flow<Double>

    @Query("DELETE FROM items WHERE activityId = :activityId")
    suspend fun deleteAllItemsForActivity(activityId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertItem(item: ItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertItems(items: List<ItemEntity>)
}

@Dao
interface ItemBatchDao {
    @Query("SELECT * FROM item_batches WHERE activityId = :activityId ORDER BY CASE WHEN expiryDate IS NULL THEN 1 ELSE 0 END, expiryDate ASC, receivedAt ASC, id ASC")
    fun observeBatchesForActivity(activityId: Long): Flow<List<ItemBatchEntity>>

    @Query("SELECT * FROM item_batches WHERE itemId = :itemId ORDER BY CASE WHEN expiryDate IS NULL THEN 1 ELSE 0 END, expiryDate ASC, receivedAt ASC, id ASC")
    fun observeBatchesForItem(itemId: Long): Flow<List<ItemBatchEntity>>

    @Query("SELECT * FROM item_batches WHERE itemId = :itemId ORDER BY receivedAt ASC, id ASC")
    suspend fun getBatchesForItemOnce(itemId: Long): List<ItemBatchEntity>

    @Query("SELECT * FROM item_batches WHERE activityId = :activityId ORDER BY CASE WHEN expiryDate IS NULL THEN 1 ELSE 0 END, expiryDate ASC, receivedAt ASC, id ASC")
    suspend fun getAllBatchesForActivity(activityId: Long): List<ItemBatchEntity>

    @Query("SELECT * FROM item_batches WHERE activityId = :activityId AND id > :lastId ORDER BY id ASC LIMIT :batchSize")
    suspend fun getBatchesBatch(activityId: Long, lastId: Long, batchSize: Int): List<ItemBatchEntity>

    @Query("SELECT * FROM item_batches WHERE id = :id")
    suspend fun getBatchById(id: Long): ItemBatchEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBatch(batch: ItemBatchEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBatches(batches: List<ItemBatchEntity>)

    @Update
    suspend fun updateBatch(batch: ItemBatchEntity)

    @Query("DELETE FROM item_batches WHERE purchaseInvoiceId = :purchaseInvoiceId")
    suspend fun deleteBatchesForPurchaseInvoice(purchaseInvoiceId: Long)

    @Query("DELETE FROM item_batches WHERE itemId = :itemId")
    suspend fun deleteBatchesForItem(itemId: Long)

    @Query("DELETE FROM item_batches WHERE activityId = :activityId")
    suspend fun deleteBatchesForActivity(activityId: Long)
}

@Dao
interface AccountDao {
    @Query(
        """
        SELECT * FROM accounts
        WHERE activityId = :activityId
          AND (:partyType = 'ALL' OR partyType = :partyType)
          AND (:query = '' OR name LIKE '%' || :query || '%' OR phone LIKE '%' || :query || '%' OR groupTag LIKE '%' || :query || '%')
          AND (
            :balanceFilter = 'ALL'
            OR (:balanceFilter = 'DEBTORS' AND balance > 0.005)
            OR (:balanceFilter = 'CREDIT' AND balance < -0.005)
            OR (:balanceFilter = 'OVERDUE' AND balance > 0.005 AND dueDate IS NOT NULL AND dueDate < :nowMillis)
            OR (:balanceFilter = 'SUB_EXPIRING' AND subscriptionEndDate IS NOT NULL AND subscriptionEndDate <= :subThreshold)
          )
        ORDER BY balance DESC, name ASC
        LIMIT :limit
        """
    )
    fun observePagedAccounts(
        activityId: Long,
        partyType: String,
        query: String,
        balanceFilter: String,
        nowMillis: Long,
        subThreshold: Long,
        limit: Int
    ): Flow<List<AccountEntity>>

    @Query("SELECT * FROM accounts WHERE activityId = :activityId ORDER BY name ASC")
    fun observeAllAccountsForActivity(activityId: Long): Flow<List<AccountEntity>>

    @Query("SELECT * FROM accounts WHERE activityId = :activityId")
    suspend fun getAllAccountsForActivity(activityId: Long): List<AccountEntity>

    @Query("SELECT * FROM accounts WHERE activityId = :activityId AND partyType = 'CUSTOMER' AND LOWER(TRIM(groupTag)) = LOWER(TRIM(:groupTag))")
    suspend fun getCustomersByGroup(activityId: Long, groupTag: String): List<AccountEntity>

    @Query("SELECT * FROM accounts WHERE id = :id")
    suspend fun getAccountById(id: Long): AccountEntity?

    @Query("SELECT * FROM accounts WHERE activityId = :activityId AND phone = :phone AND phone != '' LIMIT 1")
    suspend fun findByPhone(activityId: Long, phone: String): AccountEntity?

    @Query("SELECT * FROM accounts WHERE activityId = :activityId AND LOWER(TRIM(name)) = LOWER(TRIM(:name)) AND partyType = :partyType LIMIT 1")
    suspend fun findByNameAndType(activityId: Long, name: String, partyType: String): AccountEntity?

    @Query("SELECT COALESCE(SUM(balance), 0.0) FROM accounts WHERE activityId = :activityId AND partyType = 'CUSTOMER' AND balance > 0")
    fun observeTotalReceivables(activityId: Long): Flow<Double>

    @Query("SELECT COALESCE(SUM(balance), 0.0) FROM accounts WHERE activityId = :activityId AND partyType = 'SUPPLIER' AND balance > 0")
    fun observeTotalPayables(activityId: Long): Flow<Double>

    @Query("SELECT COUNT(*) FROM accounts WHERE activityId = :activityId AND partyType = 'CUSTOMER' AND balance > 0.005")
    fun observeDebtorCount(activityId: Long): Flow<Int>

    @Query("SELECT * FROM accounts WHERE activityId = :activityId AND subscriptionEndDate IS NOT NULL AND subscriptionEndDate <= :threshold ORDER BY subscriptionEndDate ASC")
    fun observeExpiringSubscriptions(activityId: Long, threshold: Long): Flow<List<AccountEntity>>

    @Query("SELECT * FROM accounts WHERE activityId = :activityId AND id > :lastId ORDER BY id ASC LIMIT :batchSize")
    suspend fun getAccountsBatch(activityId: Long, lastId: Long, batchSize: Int): List<AccountEntity>

    @Query("SELECT COUNT(*) FROM accounts WHERE activityId = :activityId")
    fun observeAccountCount(activityId: Long): Flow<Int>

    @Query("SELECT COUNT(*) FROM accounts WHERE activityId = :activityId AND partyType = 'SUPPLIER'")
    fun observeSuppliersCount(activityId: Long): Flow<Int>

    @Query("SELECT COUNT(*) FROM accounts WHERE activityId = :activityId AND partyType = 'CUSTOMER'")
    fun observeCustomersCount(activityId: Long): Flow<Int>

    @Query("UPDATE accounts SET balance = 0.0, loyaltyPoints = 0, updatedAt = :now WHERE activityId = :activityId")
    suspend fun resetAccountBalancesForActivity(activityId: Long, now: Long)

    @Query("DELETE FROM accounts WHERE activityId = :activityId")
    suspend fun deleteAllAccountsForActivity(activityId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAccount(account: AccountEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAccounts(accounts: List<AccountEntity>)
}

@Dao
interface InvoiceAndVoucherDao {
    @Query(
        """
        SELECT * FROM invoices
        WHERE activityId = :activityId
          AND (
            :typeFilter = 'ALL'
            OR (:typeFilter = 'CANCELLED' AND status = 'CANCELLED')
            OR (:typeFilter = 'QUOTATION' AND status = 'QUOTATION')
            OR (:typeFilter = 'RETURN' AND isReturn = 1)
            OR (:typeFilter = 'CREDIT_PURCHASE' AND invoiceType = 'PURCHASE' AND status = 'APPROVED' AND paymentMethod IN ('CREDIT', 'PARTIAL'))
            OR (:typeFilter NOT IN ('CANCELLED', 'QUOTATION', 'RETURN', 'CREDIT_PURCHASE') AND invoiceType = :typeFilter AND status != 'QUOTATION')
          )
          AND (:query = '' OR invoiceNumber LIKE '%' || :query || '%' OR accountNameSnapshot LIKE '%' || :query || '%')
          AND createdAt >= :fromMillis AND createdAt <= :toMillis
        ORDER BY createdAt DESC
        LIMIT :limit
        """
    )
    fun observePagedInvoices(
        activityId: Long,
        typeFilter: String,
        query: String,
        fromMillis: Long,
        toMillis: Long,
        limit: Int
    ): Flow<List<InvoiceEntity>>

    @Query("SELECT * FROM invoice_lines WHERE invoiceId = :invoiceId ORDER BY id ASC")
    suspend fun getLinesForInvoice(invoiceId: Long): List<InvoiceLineEntity>

    @Query("SELECT * FROM invoices WHERE id = :invoiceId")
    suspend fun getInvoiceById(invoiceId: Long): InvoiceEntity?

    @Query("SELECT * FROM invoices WHERE activityId = :activityId AND accountId = :accountId AND status != 'QUOTATION' AND createdAt BETWEEN :fromMillis AND :toMillis ORDER BY createdAt ASC")
    suspend fun getInvoicesForAccountInRange(
        activityId: Long,
        accountId: Long,
        fromMillis: Long,
        toMillis: Long
    ): List<InvoiceEntity>

    @Query(
        """
        SELECT accountId, COALESCE(SUM(CASE WHEN isReturn = 1 THEN -totalAmount ELSE totalAmount END), 0.0) AS netBilled
        FROM invoices
        WHERE activityId = :activityId
          AND accountId IS NOT NULL
          AND invoiceType = 'SALE'
          AND status = 'APPROVED'
          AND paymentMethod IN ('CREDIT', 'PARTIAL')
        GROUP BY accountId
        """
    )
    fun observeAccountBilledStats(activityId: Long): Flow<List<AccountBilledStat>>

    @Query(
        """
        SELECT * FROM vouchers
        WHERE activityId = :activityId
          AND (:query = '' OR voucherNumber LIKE '%' || :query || '%' OR accountNameSnapshot LIKE '%' || :query || '%' OR notes LIKE '%' || :query || '%')
          AND createdAt >= :fromMillis AND createdAt <= :toMillis
        ORDER BY createdAt DESC
        LIMIT :limit
        """
    )
    fun observePagedVouchers(
        activityId: Long,
        query: String,
        fromMillis: Long,
        toMillis: Long,
        limit: Int
    ): Flow<List<VoucherEntity>>

    @Query("SELECT * FROM vouchers WHERE activityId = :activityId AND accountId = :accountId AND createdAt BETWEEN :fromMillis AND :toMillis ORDER BY createdAt ASC")
    suspend fun getVouchersForAccountInRange(
        activityId: Long,
        accountId: Long,
        fromMillis: Long,
        toMillis: Long
    ): List<VoucherEntity>

    @Query("SELECT * FROM vouchers WHERE id = :voucherId")
    suspend fun getVoucherById(voucherId: Long): VoucherEntity?

    // Sales Net of Returns (APPROVED & non-Quotation)
    @Query(
        """
        SELECT COALESCE(SUM(CASE WHEN isReturn = 1 THEN -totalAmount ELSE totalAmount END), 0.0)
        FROM invoices
        WHERE activityId = :activityId AND invoiceType = 'SALE' AND status = 'APPROVED'
          AND createdAt >= :fromMillis AND createdAt <= :toMillis
        """
    )
    fun observeSalesTotal(activityId: Long, fromMillis: Long, toMillis: Long): Flow<Double>

    @Query(
        """
        SELECT COALESCE(SUM(CASE WHEN isReturn = 1 THEN -totalAmount ELSE totalAmount END), 0.0)
        FROM invoices
        WHERE activityId = :activityId AND invoiceType = 'PURCHASE' AND status = 'APPROVED'
          AND createdAt >= :fromMillis AND createdAt <= :toMillis
        """
    )
    fun observePurchasesTotal(activityId: Long, fromMillis: Long, toMillis: Long): Flow<Double>

    @Query(
        """
        SELECT COALESCE(SUM(CASE WHEN isReturn = 1 THEN -totalAmount ELSE totalAmount END), 0.0)
        FROM invoices
        WHERE activityId = :activityId AND invoiceType = 'PURCHASE' AND status = 'APPROVED'
          AND paymentMethod IN ('CREDIT', 'PARTIAL')
        """
    )
    fun observeCreditPurchasesTotal(activityId: Long): Flow<Double>

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM vouchers WHERE activityId = :activityId AND status = 'APPROVED'")
    fun observeApprovedVouchersTotal(activityId: Long): Flow<Double>

    @Query("SELECT COUNT(*) FROM vouchers WHERE activityId = :activityId AND status = 'APPROVED'")
    fun observeApprovedVoucherCount(activityId: Long): Flow<Int>

    @Query("SELECT * FROM invoices WHERE activityId = :activityId AND invoiceType = 'SALE' AND status = 'APPROVED' AND createdAt >= :fromMillis")
    fun observeApprovedSalesSince(activityId: Long, fromMillis: Long): Flow<List<InvoiceEntity>>

    // Cash Drawer only sums CASH / PARTIAL (excluding CARD_BANK)
    @Query(
        """
        SELECT COALESCE(SUM(CASE WHEN isReturn = 1 THEN -paidAmount ELSE paidAmount END), 0.0)
        FROM invoices
        WHERE activityId = :activityId AND invoiceType = 'SALE' AND status = 'APPROVED'
          AND paymentMethod != 'CARD_BANK'
        """
    )
    fun observeAllSaleCashPaidTotal(activityId: Long): Flow<Double>

    @Query(
        """
        SELECT COALESCE(SUM(CASE WHEN isReturn = 1 THEN -paidAmount ELSE paidAmount END), 0.0)
        FROM invoices
        WHERE activityId = :activityId AND invoiceType = 'SALE' AND status = 'APPROVED'
          AND paymentMethod = 'CARD_BANK'
        """
    )
    fun observeAllSaleCardBankTotal(activityId: Long): Flow<Double>

    @Query(
        """
        SELECT COALESCE(SUM(CASE WHEN isReturn = 1 THEN -paidAmount ELSE paidAmount END), 0.0)
        FROM invoices
        WHERE activityId = :activityId AND invoiceType = 'PURCHASE' AND status = 'APPROVED'
          AND paymentMethod != 'CARD_BANK'
        """
    )
    fun observeAllPurchaseCashPaidTotal(activityId: Long): Flow<Double>

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM vouchers WHERE activityId = :activityId AND voucherType = 'RECEIPT' AND status = 'APPROVED' AND paymentChannel = 'CASH'")
    fun observeAllReceiptVouchersTotal(activityId: Long): Flow<Double>

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM vouchers WHERE activityId = :activityId AND voucherType = 'PAYMENT' AND status = 'APPROVED' AND paymentChannel = 'CASH'")
    fun observeAllPaymentVouchersTotal(activityId: Long): Flow<Double>

    @Query(
        """
        SELECT paymentCurrency AS currencySymbol,
               COALESCE(SUM(CASE WHEN invoiceType = 'SALE' AND paymentMethod != 'CARD_BANK' THEN (CASE WHEN isReturn = 1 THEN -(CASE WHEN foreignPaidAmount > 0.0 THEN foreignPaidAmount ELSE paidAmount END) ELSE (CASE WHEN foreignPaidAmount > 0.0 THEN foreignPaidAmount ELSE paidAmount END) END) ELSE 0.0 END), 0.0) AS saleCashForeign,
               COALESCE(SUM(CASE WHEN invoiceType = 'SALE' AND paymentMethod = 'CARD_BANK' THEN (CASE WHEN isReturn = 1 THEN -(CASE WHEN foreignPaidAmount > 0.0 THEN foreignPaidAmount ELSE paidAmount END) ELSE (CASE WHEN foreignPaidAmount > 0.0 THEN foreignPaidAmount ELSE paidAmount END) END) ELSE 0.0 END), 0.0) AS saleCardForeign,
               COALESCE(SUM(CASE WHEN invoiceType = 'PURCHASE' AND paymentMethod != 'CARD_BANK' THEN (CASE WHEN isReturn = 1 THEN -(CASE WHEN foreignPaidAmount > 0.0 THEN foreignPaidAmount ELSE paidAmount END) ELSE (CASE WHEN foreignPaidAmount > 0.0 THEN foreignPaidAmount ELSE paidAmount END) END) ELSE 0.0 END), 0.0) AS purchaseCashForeign,
               COALESCE(SUM(CASE WHEN invoiceType = 'PURCHASE' AND paymentMethod = 'CARD_BANK' THEN (CASE WHEN isReturn = 1 THEN -(CASE WHEN foreignPaidAmount > 0.0 THEN foreignPaidAmount ELSE paidAmount END) ELSE (CASE WHEN foreignPaidAmount > 0.0 THEN foreignPaidAmount ELSE paidAmount END) END) ELSE 0.0 END), 0.0) AS purchaseCardForeign
        FROM invoices
        WHERE activityId = :activityId AND status = 'APPROVED'
        GROUP BY paymentCurrency
        """
    )
    fun observeInvoiceTreasuryByCurrency(activityId: Long): Flow<List<InvoiceCurrencyFlowStat>>

    @Query(
        """
        SELECT paymentCurrency AS currencySymbol,
               COALESCE(SUM(CASE WHEN voucherType = 'RECEIPT' AND paymentChannel = 'CASH' THEN (CASE WHEN foreignAmount > 0.0 THEN foreignAmount ELSE amount END) ELSE 0.0 END), 0.0) AS receiptCashForeign,
               COALESCE(SUM(CASE WHEN voucherType = 'RECEIPT' AND paymentChannel != 'CASH' THEN (CASE WHEN foreignAmount > 0.0 THEN foreignAmount ELSE amount END) ELSE 0.0 END), 0.0) AS receiptCardForeign,
               COALESCE(SUM(CASE WHEN voucherType = 'PAYMENT' AND paymentChannel = 'CASH' THEN (CASE WHEN foreignAmount > 0.0 THEN foreignAmount ELSE amount END) ELSE 0.0 END), 0.0) AS paymentCashForeign,
               COALESCE(SUM(CASE WHEN voucherType = 'PAYMENT' AND paymentChannel != 'CASH' THEN (CASE WHEN foreignAmount > 0.0 THEN foreignAmount ELSE amount END) ELSE 0.0 END), 0.0) AS paymentCardForeign
        FROM vouchers
        WHERE activityId = :activityId AND status = 'APPROVED'
        GROUP BY paymentCurrency
        """
    )
    fun observeVoucherTreasuryByCurrency(activityId: Long): Flow<List<VoucherCurrencyFlowStat>>

    @Query("SELECT COALESCE(SUM(fxGainLossBase), 0.0) FROM invoices WHERE activityId = :activityId AND status = 'APPROVED' AND createdAt >= :fromMillis AND createdAt <= :toMillis")
    fun observeInvoiceFxGainLossTotal(activityId: Long, fromMillis: Long, toMillis: Long): Flow<Double>

    @Query("SELECT COALESCE(SUM(fxGainLossBase), 0.0) FROM vouchers WHERE activityId = :activityId AND status = 'APPROVED' AND createdAt >= :fromMillis AND createdAt <= :toMillis")
    fun observeVoucherFxGainLossTotal(activityId: Long, fromMillis: Long, toMillis: Long): Flow<Double>

    @Query(
        """
        SELECT COALESCE(SUM(CASE WHEN i.isReturn = 1 THEN -(l.quantity * l.conversionFactor * l.costAtSale) ELSE (l.quantity * l.conversionFactor * l.costAtSale) END), 0.0)
        FROM invoice_lines l
        INNER JOIN invoices i ON l.invoiceId = i.id
        WHERE i.activityId = :activityId AND i.invoiceType = 'SALE' AND i.status = 'APPROVED'
          AND i.createdAt >= :fromMillis AND i.createdAt <= :toMillis
        """
    )
    fun observeCogsTotal(activityId: Long, fromMillis: Long, toMillis: Long): Flow<Double>

    @Query(
        """
        SELECT COALESCE(SUM(l.lineTotal), 0.0)
        FROM invoice_lines l
        INNER JOIN invoices i ON l.invoiceId = i.id
        WHERE i.activityId = :activityId AND i.invoiceType = 'SPOILAGE' AND i.status = 'APPROVED'
          AND i.createdAt >= :fromMillis AND i.createdAt <= :toMillis
        """
    )
    fun observeSpoilageTotal(activityId: Long, fromMillis: Long, toMillis: Long): Flow<Double>

    @Query("SELECT COALESCE(SUM(vatAmount), 0.0) FROM invoices WHERE activityId = :activityId AND invoiceType = 'SALE' AND status = 'APPROVED' AND isReturn = 0 AND createdAt >= :fromMillis AND createdAt <= :toMillis")
    fun observeVatCollectedTotal(activityId: Long, fromMillis: Long, toMillis: Long): Flow<Double>

    @Query(
        """
        SELECT l.itemId, l.itemNameSnapshot,
               SUM(CASE WHEN i.isReturn = 1 THEN -l.quantity ELSE l.quantity END) AS totalQty,
               SUM(CASE WHEN i.isReturn = 1 THEN -l.lineTotal ELSE l.lineTotal END) AS totalRevenue,
               SUM(CASE WHEN i.isReturn = 1 THEN -(l.lineTotal - (l.quantity * l.conversionFactor * l.costAtSale)) ELSE (l.lineTotal - (l.quantity * l.conversionFactor * l.costAtSale)) END) AS totalProfit
        FROM invoice_lines l
        INNER JOIN invoices i ON l.invoiceId = i.id
        WHERE i.activityId = :activityId AND i.invoiceType = 'SALE' AND i.status = 'APPROVED'
        GROUP BY l.itemId, l.itemNameSnapshot
        ORDER BY totalRevenue DESC
        LIMIT 10
        """
    )
    fun observeTopSellingItems(activityId: Long): Flow<List<TopSellingItemStat>>

    @Query("SELECT * FROM invoices WHERE activityId = :activityId")
    suspend fun getAllInvoicesForActivity(activityId: Long): List<InvoiceEntity>

    @Query("SELECT * FROM invoices WHERE activityId = :activityId AND status != 'QUOTATION'")
    fun observeAllInvoicesForActivity(activityId: Long): Flow<List<InvoiceEntity>>

    @Query("SELECT * FROM invoice_lines WHERE activityId = :activityId")
    suspend fun getAllInvoiceLinesForActivity(activityId: Long): List<InvoiceLineEntity>

    @Query("SELECT * FROM vouchers WHERE activityId = :activityId")
    suspend fun getAllVouchersForActivity(activityId: Long): List<VoucherEntity>

    @Query("SELECT * FROM vouchers WHERE activityId = :activityId")
    fun observeAllVouchersForActivity(activityId: Long): Flow<List<VoucherEntity>>

    @Query("SELECT * FROM invoices WHERE activityId = :activityId AND id > :lastId ORDER BY id ASC LIMIT :batchSize")
    suspend fun getInvoicesBatch(activityId: Long, lastId: Long, batchSize: Int): List<InvoiceEntity>

    @Query("SELECT * FROM invoice_lines WHERE activityId = :activityId AND id > :lastId ORDER BY id ASC LIMIT :batchSize")
    suspend fun getInvoiceLinesBatch(activityId: Long, lastId: Long, batchSize: Int): List<InvoiceLineEntity>

    @Query("SELECT * FROM vouchers WHERE activityId = :activityId AND id > :lastId ORDER BY id ASC LIMIT :batchSize")
    suspend fun getVouchersBatch(activityId: Long, lastId: Long, batchSize: Int): List<VoucherEntity>

    @Query("SELECT * FROM held_carts WHERE activityId = :activityId AND id > :lastId ORDER BY id ASC LIMIT :batchSize")
    suspend fun getHeldCartsBatch(activityId: Long, lastId: Long, batchSize: Int): List<HeldCartEntity>

    @Query("SELECT COUNT(*) FROM invoices WHERE activityId = :activityId")
    fun observeInvoiceCount(activityId: Long): Flow<Int>

    @Query("SELECT COUNT(*) FROM vouchers WHERE activityId = :activityId")
    fun observeVoucherCount(activityId: Long): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvoice(invoice: InvoiceEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvoices(invoices: List<InvoiceEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvoiceLines(lines: List<InvoiceLineEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVoucher(voucher: VoucherEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVouchers(vouchers: List<VoucherEntity>)

    @Query("DELETE FROM invoice_lines WHERE activityId = :activityId")
    suspend fun deleteInvoiceLinesForActivity(activityId: Long)

    @Query("DELETE FROM invoices WHERE activityId = :activityId")
    suspend fun deleteInvoicesForActivity(activityId: Long)

    @Query("DELETE FROM vouchers WHERE activityId = :activityId")
    suspend fun deleteVouchersForActivity(activityId: Long)

    @Query("DELETE FROM held_carts WHERE activityId = :activityId")
    suspend fun deleteHeldCartsForActivity(activityId: Long)

    @Query("DELETE FROM invoice_lines WHERE activityId = :activityId AND invoiceId IN (SELECT id FROM invoices WHERE activityId = :activityId AND accountId IS NOT NULL)")
    suspend fun deleteAccountLinkedInvoiceLinesForActivity(activityId: Long)

    @Query("DELETE FROM invoices WHERE activityId = :activityId AND accountId IS NOT NULL")
    suspend fun deleteAccountLinkedInvoicesForActivity(activityId: Long)

    // Held Carts
    @Query("SELECT * FROM held_carts WHERE activityId = :activityId ORDER BY createdAt DESC")
    fun observeHeldCarts(activityId: Long): Flow<List<HeldCartEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHeldCart(cart: HeldCartEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHeldCarts(carts: List<HeldCartEntity>)

    @Query("DELETE FROM held_carts WHERE id = :id AND activityId = :activityId")
    suspend fun deleteHeldCart(id: Long, activityId: Long)
}

@Dao
interface ExpenseMessagingAuditDao {
    @Query(
        """
        SELECT * FROM expenses
        WHERE activityId = :activityId
          AND (:category = 'ALL' OR category = :category)
          AND (:query = '' OR description LIKE '%' || :query || '%' OR category LIKE '%' || :query || '%')
          AND incurredAt >= :fromMillis AND incurredAt <= :toMillis
        ORDER BY incurredAt DESC
        LIMIT :limit
        """
    )
    fun observePagedExpenses(
        activityId: Long,
        category: String,
        query: String,
        fromMillis: Long,
        toMillis: Long,
        limit: Int
    ): Flow<List<ExpenseEntity>>

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM expenses WHERE activityId = :activityId AND incurredAt >= :fromMillis AND incurredAt <= :toMillis")
    fun observeExpensesTotal(activityId: Long, fromMillis: Long, toMillis: Long): Flow<Double>

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM expenses WHERE activityId = :activityId")
    fun observeAllExpensesTotal(activityId: Long): Flow<Double>

    @Query(
        """
        SELECT currencySymbol,
               COALESCE(SUM(CASE WHEN foreignAmount > 0.0 THEN foreignAmount ELSE amount END), 0.0) AS outflowForeign
        FROM expenses
        WHERE activityId = :activityId
        GROUP BY currencySymbol
        """
    )
    fun observeExpenseByCurrency(activityId: Long): Flow<List<SimpleCurrencyOutflowStat>>

    @Query("SELECT * FROM expenses WHERE activityId = :activityId AND incurredAt >= :fromMillis")
    fun observeExpensesSince(activityId: Long, fromMillis: Long): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses WHERE activityId = :activityId ORDER BY incurredAt DESC")
    suspend fun getAllExpensesForActivity(activityId: Long): List<ExpenseEntity>

    @Query(
        """
        SELECT category, COALESCE(SUM(amount), 0.0) AS totalAmount, COUNT(*) AS txCount
        FROM expenses
        WHERE activityId = :activityId AND incurredAt >= :fromMillis AND incurredAt <= :toMillis
        GROUP BY category
        ORDER BY totalAmount DESC
        """
    )
    fun observeExpensesByCategory(activityId: Long, fromMillis: Long, toMillis: Long): Flow<List<ExpenseCategoryStat>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: ExpenseEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpenses(expenses: List<ExpenseEntity>)

    @Query("DELETE FROM expenses WHERE id = :id AND activityId = :activityId")
    suspend fun deleteExpense(id: Long, activityId: Long)

    // Recurring Expenses
    @Query("SELECT * FROM recurring_expenses WHERE activityId = :activityId ORDER BY id ASC")
    fun observeRecurringExpenses(activityId: Long): Flow<List<RecurringExpenseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRecurringExpense(rec: RecurringExpenseEntity): Long

    @Query("DELETE FROM recurring_expenses WHERE id = :id AND activityId = :activityId")
    suspend fun deleteRecurringExpense(id: Long, activityId: Long)

    // Owner Drawings
    @Query("SELECT * FROM owner_drawings WHERE activityId = :activityId ORDER BY drawnAt DESC LIMIT 50")
    fun observeOwnerDrawings(activityId: Long): Flow<List<OwnerDrawingEntity>>

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM owner_drawings WHERE activityId = :activityId")
    fun observeAllDrawingsTotal(activityId: Long): Flow<Double>

    @Query(
        """
        SELECT currencySymbol,
               COALESCE(SUM(CASE WHEN foreignAmount > 0.0 THEN foreignAmount ELSE amount END), 0.0) AS outflowForeign
        FROM owner_drawings
        WHERE activityId = :activityId
        GROUP BY currencySymbol
        """
    )
    fun observeDrawingByCurrency(activityId: Long): Flow<List<SimpleCurrencyOutflowStat>>

    @Query("SELECT * FROM owner_drawings WHERE activityId = :activityId")
    suspend fun getAllDrawingsForActivity(activityId: Long): List<OwnerDrawingEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOwnerDrawing(drawing: OwnerDrawingEntity): Long

    // Shift Closings (Z-Report)
    @Query("SELECT * FROM shift_closings WHERE activityId = :activityId ORDER BY closedAt DESC LIMIT 30")
    fun observeShiftClosings(activityId: Long): Flow<List<ShiftClosingEntity>>

    @Query("SELECT * FROM shift_closings WHERE activityId = :activityId")
    suspend fun getAllShiftClosingsForActivity(activityId: Long): List<ShiftClosingEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShiftClosing(shift: ShiftClosingEntity): Long

    @Query("SELECT * FROM expenses WHERE activityId = :activityId AND id > :lastId ORDER BY id ASC LIMIT :batchSize")
    suspend fun getExpensesBatch(activityId: Long, lastId: Long, batchSize: Int): List<ExpenseEntity>

    @Query("SELECT * FROM recurring_expenses WHERE activityId = :activityId AND id > :lastId ORDER BY id ASC LIMIT :batchSize")
    suspend fun getRecurringExpensesBatch(activityId: Long, lastId: Long, batchSize: Int): List<RecurringExpenseEntity>

    @Query("SELECT * FROM owner_drawings WHERE activityId = :activityId AND id > :lastId ORDER BY id ASC LIMIT :batchSize")
    suspend fun getDrawingsBatch(activityId: Long, lastId: Long, batchSize: Int): List<OwnerDrawingEntity>

    @Query("SELECT * FROM shift_closings WHERE activityId = :activityId AND id > :lastId ORDER BY id ASC LIMIT :batchSize")
    suspend fun getShiftClosingsBatch(activityId: Long, lastId: Long, batchSize: Int): List<ShiftClosingEntity>

    @Query("SELECT * FROM message_templates WHERE activityId = :activityId AND id > :lastId ORDER BY id ASC LIMIT :batchSize")
    suspend fun getTemplatesBatch(activityId: Long, lastId: Long, batchSize: Int): List<MessageTemplateEntity>

    @Query("SELECT * FROM message_logs WHERE activityId = :activityId AND id > :lastId ORDER BY id ASC LIMIT :batchSize")
    suspend fun getMessageLogsBatch(activityId: Long, lastId: Long, batchSize: Int): List<MessageLogEntity>

    @Query("SELECT * FROM audit_logs WHERE activityId = :activityId AND id > :lastId ORDER BY id ASC LIMIT :batchSize")
    suspend fun getAuditLogsBatch(activityId: Long, lastId: Long, batchSize: Int): List<AuditLogEntity>

    @Query("SELECT COUNT(*) FROM expenses WHERE activityId = :activityId")
    fun observeExpenseCount(activityId: Long): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecurringExpenses(items: List<RecurringExpenseEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOwnerDrawings(items: List<OwnerDrawingEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShiftClosings(items: List<ShiftClosingEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTemplates(items: List<MessageTemplateEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessageLogs(items: List<MessageLogEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLogs(items: List<AuditLogEntity>)

    @Query("DELETE FROM expenses WHERE activityId = :activityId")
    suspend fun deleteExpensesForActivity(activityId: Long)

    @Query("DELETE FROM recurring_expenses WHERE activityId = :activityId")
    suspend fun deleteRecurringForActivity(activityId: Long)

    @Query("DELETE FROM owner_drawings WHERE activityId = :activityId")
    suspend fun deleteDrawingsForActivity(activityId: Long)

    @Query("DELETE FROM shift_closings WHERE activityId = :activityId")
    suspend fun deleteShiftClosingsForActivity(activityId: Long)

    @Query("DELETE FROM message_templates WHERE activityId = :activityId")
    suspend fun deleteTemplatesForActivity(activityId: Long)

    @Query("DELETE FROM message_logs WHERE activityId = :activityId")
    suspend fun deleteMessageLogsForActivity(activityId: Long)

    @Query("DELETE FROM audit_logs WHERE activityId = :activityId")
    suspend fun deleteAuditLogsForActivity(activityId: Long)

    @Query("SELECT * FROM message_templates WHERE activityId = :activityId ORDER BY isDefault DESC, id ASC")
    fun observeTemplates(activityId: Long): Flow<List<MessageTemplateEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTemplate(template: MessageTemplateEntity): Long

    @Query("DELETE FROM message_templates WHERE id = :id AND activityId = :activityId")
    suspend fun deleteTemplate(id: Long, activityId: Long)

    @Query("SELECT * FROM message_logs WHERE activityId = :activityId ORDER BY sentAt DESC LIMIT :limit")
    fun observeMessageLogs(activityId: Long, limit: Int): Flow<List<MessageLogEntity>>

    @Insert
    suspend fun insertMessageLog(log: MessageLogEntity): Long

    @Query("SELECT * FROM audit_logs WHERE activityId = :activityId ORDER BY createdAt DESC LIMIT :limit")
    fun observeAuditLogs(activityId: Long, limit: Int): Flow<List<AuditLogEntity>>

    @Insert
    suspend fun insertAuditLog(log: AuditLogEntity): Long
}

@Dao
interface JournalDao {
    @Query("SELECT * FROM journal_entries WHERE activityId = :activityId ORDER BY entryDate DESC, id DESC LIMIT :limit")
    fun observeJournalEntries(activityId: Long, limit: Int): Flow<List<JournalEntryEntity>>

    @Query("SELECT * FROM journal_entries WHERE activityId = :activityId AND entryDate BETWEEN :fromMillis AND :toMillis ORDER BY entryDate ASC, id ASC")
    fun observeJournalEntriesInRange(activityId: Long, fromMillis: Long, toMillis: Long): Flow<List<JournalEntryEntity>>

    @Query("SELECT * FROM journal_lines WHERE activityId = :activityId")
    fun observeAllJournalLines(activityId: Long): Flow<List<JournalLineEntity>>

    @Query("SELECT * FROM journal_entries WHERE activityId = :activityId ORDER BY entryDate ASC, id ASC")
    suspend fun getAllJournalEntries(activityId: Long): List<JournalEntryEntity>

    @Query("SELECT * FROM journal_lines WHERE activityId = :activityId ORDER BY id ASC")
    suspend fun getAllJournalLines(activityId: Long): List<JournalLineEntity>

    @Query("SELECT * FROM journal_lines WHERE entryId = :entryId ORDER BY id ASC")
    suspend fun getLinesForEntry(entryId: Long): List<JournalLineEntity>

    @Query("SELECT * FROM journal_entries WHERE activityId = :activityId AND id > :lastId ORDER BY id ASC LIMIT :batchSize")
    suspend fun getJournalEntriesBatch(activityId: Long, lastId: Long, batchSize: Int): List<JournalEntryEntity>

    @Query("SELECT * FROM journal_lines WHERE activityId = :activityId AND id > :lastId ORDER BY id ASC LIMIT :batchSize")
    suspend fun getJournalLinesBatch(activityId: Long, lastId: Long, batchSize: Int): List<JournalLineEntity>

    @Query("SELECT COUNT(*) FROM journal_entries WHERE activityId = :activityId")
    suspend fun countJournalEntries(activityId: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJournalEntry(entry: JournalEntryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJournalEntries(entries: List<JournalEntryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJournalLines(lines: List<JournalLineEntity>)

    @Query("UPDATE journal_entries SET isReversed = 1 WHERE activityId = :activityId AND sourceType = :sourceType AND sourceId = :sourceId")
    suspend fun markReversed(activityId: Long, sourceType: String, sourceId: Long)

    @Query("DELETE FROM journal_lines WHERE activityId = :activityId")
    suspend fun deleteJournalLinesForActivity(activityId: Long)

    @Query("DELETE FROM journal_entries WHERE activityId = :activityId")
    suspend fun deleteJournalEntriesForActivity(activityId: Long)
}

@Dao
interface AccountingTransactionDao {
    @Query("SELECT * FROM app_settings WHERE id = 1")
    suspend fun getSettings(): AppSettingsEntity?

    @Query("SELECT * FROM items WHERE id = :id")
    suspend fun getItem(id: Long): ItemEntity?

    @Update
    suspend fun updateItem(item: ItemEntity)

    @Query("SELECT * FROM accounts WHERE id = :id")
    suspend fun getAccount(id: Long): AccountEntity?

    @Update
    suspend fun updateAccount(account: AccountEntity)

    @Insert
    suspend fun insertInvoice(invoice: InvoiceEntity): Long

    @Update
    suspend fun updateInvoice(invoice: InvoiceEntity)

    @Insert
    suspend fun insertInvoiceLines(lines: List<InvoiceLineEntity>)

    @Query("SELECT * FROM invoices WHERE id = :id")
    suspend fun getInvoice(id: Long): InvoiceEntity?

    @Query("SELECT * FROM invoice_lines WHERE invoiceId = :invoiceId")
    suspend fun getInvoiceLines(invoiceId: Long): List<InvoiceLineEntity>

    @Insert
    suspend fun insertVoucher(voucher: VoucherEntity): Long

    @Update
    suspend fun updateVoucher(voucher: VoucherEntity)

    @Query("SELECT * FROM vouchers WHERE id = :id")
    suspend fun getVoucher(id: Long): VoucherEntity?

    @Insert
    suspend fun insertAuditLog(log: AuditLogEntity): Long

    @Query("SELECT COUNT(*) FROM invoices WHERE activityId = :activityId")
    suspend fun countInvoices(activityId: Long): Int

    @Query("SELECT COUNT(*) FROM vouchers WHERE activityId = :activityId")
    suspend fun countVouchers(activityId: Long): Int

    @Query("SELECT COUNT(*) FROM journal_entries WHERE activityId = :activityId")
    suspend fun countJournalEntries(activityId: Long): Int

    @Insert
    suspend fun insertJournalEntry(entry: JournalEntryEntity): Long

    @Insert
    suspend fun insertJournalLines(lines: List<JournalLineEntity>)

    @Query("SELECT * FROM journal_entries WHERE activityId = :activityId AND sourceType = :sourceType AND sourceId = :sourceId")
    suspend fun getJournalEntriesBySource(activityId: Long, sourceType: String, sourceId: Long): List<JournalEntryEntity>

    @Query("SELECT * FROM journal_lines WHERE entryId = :entryId ORDER BY id ASC")
    suspend fun getJournalLinesForEntry(entryId: Long): List<JournalLineEntity>

    @Query("UPDATE journal_entries SET isReversed = 1 WHERE activityId = :activityId AND sourceType = :sourceType AND sourceId = :sourceId")
    suspend fun markJournalReversed(activityId: Long, sourceType: String, sourceId: Long)

    @Query("SELECT * FROM item_batches WHERE itemId = :itemId ORDER BY receivedAt ASC, id ASC")
    suspend fun getItemBatches(itemId: Long): List<ItemBatchEntity>

    @Query("SELECT * FROM item_batches WHERE id = :id")
    suspend fun getBatchById(id: Long): ItemBatchEntity?

    @Insert
    suspend fun insertBatch(batch: ItemBatchEntity): Long

    @Update
    suspend fun updateBatch(batch: ItemBatchEntity)

    @Query("DELETE FROM item_batches WHERE purchaseInvoiceId = :invoiceId")
    suspend fun deleteBatchesForPurchaseInvoice(invoiceId: Long)

    @Query("DELETE FROM invoice_lines WHERE invoiceId = :invoiceId")
    suspend fun deleteLinesForInvoice(invoiceId: Long)

    private data class BatchConsumeResult(
        val effectiveUnitCostBase: Double,
        val deductionsJson: String,
        val primaryBatchNumber: String,
        val primaryExpiryDate: Long?
    )

    private suspend fun consumeItemBatches(
        item: ItemEntity,
        baseQty: Double,
        costingMethod: String
    ): BatchConsumeResult {
        if (baseQty <= 0.0001 || item.isService) {
            return BatchConsumeResult(MoneyMath.round2(abs(item.purchasePrice)), "", item.batchNumber, item.expiryDate)
        }
        val activeBatches = getItemBatches(item.id)
            .filter { it.remainingQtyBase > 0.0001 }
            .let { list ->
                when (costingMethod) {
                    CostingMethod.FEFO -> list.sortedWith(
                        compareBy<ItemBatchEntity>({ it.expiryDate == null }, { it.expiryDate ?: Long.MAX_VALUE }, { it.receivedAt }, { it.id })
                    )
                    else -> list.sortedWith(compareBy<ItemBatchEntity>({ it.receivedAt }, { it.id }))
                }
            }

        var remainingNeed = baseQty
        var weightedCostSum = 0.0
        val deductionsArr = JSONArray()
        var firstBatchNo = item.batchNumber
        var firstExpiry = item.expiryDate
        var hasFirst = false

        for (batch in activeBatches) {
            if (remainingNeed <= 0.0001) break
            val take = minOf(remainingNeed, batch.remainingQtyBase)
            if (take <= 0.0001) continue
            val batchCost = abs(batch.unitCostBase).takeIf { it > 0.0 } ?: abs(item.purchasePrice)
            weightedCostSum += take * batchCost
            val updatedRemaining = MoneyMath.round3((batch.remainingQtyBase - take).coerceAtLeast(0.0))
            updateBatch(batch.copy(remainingQtyBase = updatedRemaining))
            deductionsArr.put(
                JSONObject().apply {
                    put("batchId", batch.id)
                    put("qtyBase", MoneyMath.round3(take))
                    put("unitCost", MoneyMath.round2(batchCost))
                }
            )
            if (!hasFirst) {
                firstBatchNo = batch.batchNumber
                firstExpiry = batch.expiryDate
                hasFirst = true
            }
            remainingNeed = MoneyMath.round3((remainingNeed - take).coerceAtLeast(0.0))
        }

        if (remainingNeed > 0.0001) {
            weightedCostSum += remainingNeed * abs(item.purchasePrice)
        }

        val effectiveBaseCost = if (costingMethod == CostingMethod.FIFO || costingMethod == CostingMethod.FEFO) {
            if (deductionsArr.length() > 0 && baseQty > 0.0001) {
                MoneyMath.round2(abs(weightedCostSum / baseQty))
            } else {
                MoneyMath.round2(abs(item.purchasePrice))
            }
        } else {
            MoneyMath.round2(abs(item.purchasePrice))
        }

        return BatchConsumeResult(
            effectiveUnitCostBase = effectiveBaseCost,
            deductionsJson = if (deductionsArr.length() > 0) deductionsArr.toString() else "",
            primaryBatchNumber = firstBatchNo,
            primaryExpiryDate = firstExpiry
        )
    }

    private suspend fun syncItemSummaryFromActiveBatches(item: ItemEntity, now: Long) {
        if (item.isService) return
        val remaining = getItemBatches(item.id)
            .filter { it.remainingQtyBase > 0.0001 }
            .sortedWith(
                compareBy<ItemBatchEntity>({ it.expiryDate == null }, { it.expiryDate ?: Long.MAX_VALUE }, { it.receivedAt }, { it.id })
            )
        val earliest = remaining.firstOrNull()
        val refreshed = getItem(item.id) ?: item
        if (earliest != null) {
            updateItem(
                refreshed.copy(
                    batchNumber = earliest.batchNumber.ifBlank { refreshed.batchNumber },
                    expiryDate = earliest.expiryDate ?: refreshed.expiryDate,
                    updatedAt = now
                )
            )
        }
    }

    private suspend fun restoreLineBatches(line: InvoiceLineEntity) {
        if (line.batchDeductions.isBlank()) return
        runCatching {
            val arr = JSONArray(line.batchDeductions)
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val batchId = obj.optLong("batchId", 0L)
                val qtyBase = obj.optDouble("qtyBase", 0.0)
                if (batchId > 0L && qtyBase > 0.0001) {
                    val batch = getBatchById(batchId)
                    if (batch != null) {
                        val restored = MoneyMath.round3(
                            (batch.remainingQtyBase + qtyBase).coerceAtMost(batch.initialQtyBase.coerceAtLeast(batch.remainingQtyBase + qtyBase))
                        )
                        updateBatch(batch.copy(remainingQtyBase = restored))
                    }
                }
            }
        }
    }

    private fun jLine(
        activityId: Long,
        accountCode: String,
        debit: Double = 0.0,
        credit: Double = 0.0,
        memo: String = ""
    ): JournalLineEntity = JournalLineEntity(
        activityId = activityId,
        entryId = 0L,
        accountCode = accountCode,
        accountNameAr = ChartOfAccounts.nameAr(accountCode),
        debit = MoneyMath.round2(abs(debit)),
        credit = MoneyMath.round2(abs(credit)),
        lineMemo = memo
    )

    private suspend fun recordBalancedJournalEntry(
        activityId: Long,
        sourceType: String,
        sourceId: Long,
        referenceNumber: String,
        description: String,
        entryDate: Long,
        rawLines: List<JournalLineEntity>
    ): Long {
        val cleanDate = entryDate.takeIf { it > 0L } ?: System.currentTimeMillis().coerceAtLeast(1L)
        val nonZeroLines = rawLines.filter { it.debit > 0.005 || it.credit > 0.005 }
        if (nonZeroLines.isEmpty()) return 0L
        check(nonZeroLines.size >= 2) {
            "Double-entry violation ($sourceType $referenceNumber): at least 2 accounts required"
        }
        val totalDebit = MoneyMath.round2(nonZeroLines.sumOf { it.debit })
        val totalCredit = MoneyMath.round2(nonZeroLines.sumOf { it.credit })
        check(MoneyMath.isZero(MoneyMath.subtract(totalDebit, totalCredit))) {
            "Double-entry imbalance ($sourceType $referenceNumber): debit=$totalDebit credit=$totalCredit"
        }
        val seq = countJournalEntries(activityId) + 1
        val entryNumber = "JRN-${seq.toString().padStart(6, '0')}"
        val entryId = insertJournalEntry(
            JournalEntryEntity(
                activityId = activityId,
                entryNumber = entryNumber,
                sourceType = sourceType,
                sourceId = sourceId,
                referenceNumber = referenceNumber,
                description = description,
                entryDate = cleanDate,
                totalDebit = totalDebit,
                totalCredit = totalCredit,
                isReversed = false,
                createdAt = cleanDate
            )
        )
        insertJournalLines(nonZeroLines.map { it.copy(entryId = entryId) })
        return entryId
    }

    @Transaction
    suspend fun postInvoiceAtomically(
        activityId: Long,
        invoiceType: String,
        accountId: Long?,
        accountNameSnapshot: String,
        paymentMethod: String,
        discount: Double,
        vatAmount: Double,
        vatInclusive: Boolean = true,
        paidAmount: Double,
        cashReceived: Double,
        isQuotation: Boolean,
        isReturn: Boolean,
        parentInvoiceId: Long?,
        notes: String,
        draftLines: List<InvoiceLineEntity>,
        paymentCurrency: String = "",
        exchangeRateToBase: Double = 1.0,
        foreignPaidAmountInput: Double? = null,
        fxGainLossBase: Double = 0.0
    ): Long {
        val cleanDiscount = MoneyMath.round2(abs(if (discount.isNaN() || discount.isInfinite()) 0.0 else discount))
        val cleanVat = MoneyMath.round2(abs(if (vatAmount.isNaN() || vatAmount.isInfinite()) 0.0 else vatAmount))
        val cleanCashReceived = MoneyMath.round2(abs(if (cashReceived.isNaN() || cashReceived.isInfinite()) 0.0 else cashReceived))
        val cleanPaidInput = MoneyMath.round2(abs(if (paidAmount.isNaN() || paidAmount.isInfinite()) 0.0 else paidAmount))

        val normalizedDrafts = draftLines.map { l ->
            val q = MoneyMath.round3(abs(if (l.quantity.isNaN() || l.quantity.isInfinite()) 0.0 else l.quantity))
            val p = MoneyMath.round2(abs(if (l.unitPrice.isNaN() || l.unitPrice.isInfinite()) 0.0 else l.unitPrice))
            val d = MoneyMath.round2(abs(if (l.discount.isNaN() || l.discount.isInfinite()) 0.0 else l.discount))
            val conv = if (l.conversionFactor.isNaN() || l.conversionFactor.isInfinite() || l.conversionFactor <= 0.0) 1.0 else l.conversionFactor
            val lt = MoneyMath.round2((q * p - d).coerceAtLeast(0.0))
            l.copy(
                quantity = q,
                unitPrice = p,
                discount = d,
                conversionFactor = conv,
                costAtSale = MoneyMath.round2(abs(l.costAtSale)),
                lineTotal = lt
            )
        }

        val subtotal = MoneyMath.round2(normalizedDrafts.sumOf { it.lineTotal })
        val total = MoneyMath.computeTotalWithVat((subtotal - cleanDiscount).coerceAtLeast(0.0), cleanVat, vatInclusive)
        val effectiveVat = if (cleanVat > total) total else cleanVat
        val cleanRate = if (exchangeRateToBase.isNaN() || exchangeRateToBase.isInfinite() || exchangeRateToBase <= 0.0) 1.0 else exchangeRateToBase
        val cleanCurrency = paymentCurrency.trim()

        val effectivePaid = when {
            isQuotation -> 0.0
            invoiceType == InvoiceType.SPOILAGE -> 0.0
            paymentMethod == PaymentMethod.CASH || paymentMethod == PaymentMethod.CARD_BANK -> total
            paymentMethod == PaymentMethod.CREDIT -> 0.0
            else -> MoneyMath.round2(cleanPaidInput.coerceIn(0.0, total))
        }
        val remaining = if (isQuotation || invoiceType == InvoiceType.SPOILAGE) 0.0 else MoneyMath.subtract(total, effectivePaid).coerceAtLeast(0.0)
        val foreignTotal = MoneyMath.convertBaseToForeign(total, cleanRate)
        val foreignPaid = when {
            isQuotation || invoiceType == InvoiceType.SPOILAGE || effectivePaid <= 0.005 -> 0.0
            foreignPaidAmountInput != null && cleanCurrency.isNotEmpty() -> MoneyMath.round2(abs(foreignPaidAmountInput))
            else -> MoneyMath.convertBaseToForeign(effectivePaid, cleanRate)
        }

        val seq = countInvoices(activityId) + 1
        val prefix = when {
            isQuotation -> "QUO"
            isReturn -> "RET"
            invoiceType == InvoiceType.PURCHASE -> "PUR"
            invoiceType == InvoiceType.SPOILAGE -> "WST"
            else -> "INV"
        }
        val invoiceNumber = "$prefix-${seq.toString().padStart(5, '0')}"

        val now = System.currentTimeMillis().coerceAtLeast(1L)
        val status = if (isQuotation) DocumentStatus.QUOTATION else DocumentStatus.APPROVED
        val invoice = InvoiceEntity(
            activityId = activityId,
            invoiceNumber = invoiceNumber,
            invoiceType = invoiceType,
            accountId = accountId,
            accountNameSnapshot = accountNameSnapshot,
            paymentMethod = paymentMethod,
            subtotal = subtotal,
            discount = cleanDiscount,
            vatAmount = effectiveVat,
            totalAmount = total,
            paidAmount = effectivePaid,
            remainingAmount = remaining,
            cashReceived = cleanCashReceived,
            status = status,
            isReturn = isReturn,
            parentInvoiceId = parentInvoiceId,
            notes = notes,
            createdAt = now,
            paymentCurrency = cleanCurrency,
            exchangeRateToBase = MoneyMath.round4(cleanRate),
            foreignTotalAmount = foreignTotal,
            foreignPaidAmount = foreignPaid,
            fxGainLossBase = MoneyMath.round2(fxGainLossBase)
        )
        val invoiceId = insertInvoice(invoice)

        val costingMethod = getSettings()?.costingMethod ?: CostingMethod.WAC
        val resolvedLines = mutableListOf<InvoiceLineEntity>()
        for (line in normalizedDrafts) {
            val item = getItem(line.itemId)
            var costSnapshot = MoneyMath.round2(abs(item?.purchasePrice ?: line.costAtSale))
            var batchDeductionsJson = ""
            var snapBatchNo = line.batchNumberSnapshot.ifBlank { item?.batchNumber.orEmpty() }
            var snapExpiry = line.expiryDateSnapshot ?: item?.expiryDate

            if (!isQuotation && item != null && !item.isService) {
                val baseQty = MoneyMath.round3(line.quantity * line.conversionFactor)
                when {
                    (invoiceType == InvoiceType.SALE && !isReturn) || invoiceType == InvoiceType.SPOILAGE || (invoiceType == InvoiceType.PURCHASE && isReturn) -> {
                        val consumeRes = consumeItemBatches(item, baseQty, costingMethod)
                        costSnapshot = consumeRes.effectiveUnitCostBase
                        batchDeductionsJson = consumeRes.deductionsJson
                        if (consumeRes.primaryBatchNumber.isNotBlank()) snapBatchNo = consumeRes.primaryBatchNumber
                        if (consumeRes.primaryExpiryDate != null) snapExpiry = consumeRes.primaryExpiryDate
                        val newQty = MoneyMath.round3((item.stockQuantity - baseQty).coerceAtLeast(0.0))
                        updateItem(item.copy(stockQuantity = newQty, updatedAt = now))
                        syncItemSummaryFromActiveBatches(item, now)
                    }
                    (invoiceType == InvoiceType.PURCHASE && !isReturn) || (invoiceType == InvoiceType.SALE && isReturn) -> {
                        val unitCostInBase = if (invoiceType == InvoiceType.PURCHASE && !isReturn) {
                            abs(line.unitPrice / line.conversionFactor.coerceAtLeast(0.001))
                        } else {
                            abs(line.costAtSale.takeIf { it > 0.0 } ?: item.purchasePrice)
                        }
                        costSnapshot = MoneyMath.round2(unitCostInBase)
                        if (baseQty > 0.0001) {
                            insertBatch(
                                ItemBatchEntity(
                                    activityId = activityId,
                                    itemId = item.id,
                                    batchNumber = snapBatchNo.ifBlank { invoiceNumber },
                                    expiryDate = snapExpiry,
                                    unitCostBase = costSnapshot,
                                    initialQtyBase = baseQty,
                                    remainingQtyBase = baseQty,
                                    receivedAt = now,
                                    purchaseInvoiceId = invoiceId,
                                    notes = if (isReturn) "مرتجع بيع $invoiceNumber" else "توريد $invoiceNumber"
                                )
                            )
                        }
                        val newWac = if (invoiceType == InvoiceType.PURCHASE && !isReturn && baseQty > 0) {
                            MoneyMath.computeWeightedAverageCost(item.stockQuantity, item.purchasePrice, baseQty, unitCostInBase)
                        } else item.purchasePrice
                        val newQty = MoneyMath.round3(item.stockQuantity + baseQty)
                        updateItem(item.copy(stockQuantity = newQty, purchasePrice = newWac, updatedAt = now))
                        syncItemSummaryFromActiveBatches(item, now)
                    }
                }
            }
            val expectedCostTotal = MoneyMath.round2(abs(costSnapshot) * line.conversionFactor * line.quantity)
            val lineBelowCostLoss = if (invoiceType == InvoiceType.SALE && !isReturn && !line.isServiceSnapshot) {
                MoneyMath.round2((expectedCostTotal - line.lineTotal).coerceAtLeast(0.0))
            } else 0.0

            resolvedLines.add(
                line.copy(
                    activityId = activityId,
                    invoiceId = invoiceId,
                    costAtSale = costSnapshot,
                    belowCostLoss = lineBelowCostLoss,
                    batchDeductions = batchDeductionsJson,
                    batchNumberSnapshot = snapBatchNo,
                    expiryDateSnapshot = snapExpiry
                )
            )
        }
        insertInvoiceLines(resolvedLines)

        var targetAccount: AccountEntity? = null
        if (!isQuotation && accountId != null) {
            val account = getAccount(accountId)
            if (account != null) {
                targetAccount = account
                var updatedBal = account.balance
                if (MoneyMath.isPositive(remaining)) {
                    updatedBal = if (isReturn) MoneyMath.subtract(updatedBal, remaining) else MoneyMath.add(updatedBal, remaining)
                }
                val bonusPoints = if (invoiceType == InvoiceType.SALE && !isReturn && account.partyType == PartyType.CUSTOMER) {
                    (total / 10.0).toInt()
                } else 0
                updateAccount(
                    account.copy(
                        balance = updatedBal,
                        loyaltyPoints = account.loyaltyPoints + bonusPoints,
                        updatedAt = now
                    )
                )
            }
        }

        // Double-Entry Journal Posting for Approved Invoices
        if (!isQuotation && total > 0.005) {
            val jLines = mutableListOf<JournalLineEntity>()
            val cashAccount = if (paymentMethod == PaymentMethod.CARD_BANK) ChartOfAccounts.BANK else ChartOfAccounts.CASH
            val netExVat = MoneyMath.subtract(total, effectiveVat).coerceAtLeast(0.0)
            val cogsTotal = MoneyMath.round2(
                resolvedLines.filter { !it.isServiceSnapshot }
                    .sumOf { it.quantity * it.conversionFactor * it.costAtSale }
            )

            when {
                invoiceType == InvoiceType.SPOILAGE -> {
                    jLines += jLine(activityId, ChartOfAccounts.SPOILAGE_LOSS, debit = total, memo = invoiceNumber)
                    jLines += jLine(activityId, ChartOfAccounts.INVENTORY, credit = total, memo = invoiceNumber)
                }
                invoiceType == InvoiceType.SALE && !isReturn -> {
                    if (effectivePaid > 0.005) jLines += jLine(activityId, cashAccount, debit = effectivePaid, memo = accountNameSnapshot)
                    if (remaining > 0.005) jLines += jLine(activityId, ChartOfAccounts.AR_CUSTOMERS, debit = remaining, memo = accountNameSnapshot)
                    if (netExVat > 0.005) jLines += jLine(activityId, ChartOfAccounts.SALES_REVENUE, credit = netExVat, memo = invoiceNumber)
                    if (effectiveVat > 0.005) jLines += jLine(activityId, ChartOfAccounts.VAT_PAYABLE, credit = effectiveVat, memo = invoiceNumber)
                    if (cogsTotal > 0.005) {
                        jLines += jLine(activityId, ChartOfAccounts.COGS, debit = cogsTotal, memo = invoiceNumber)
                        jLines += jLine(activityId, ChartOfAccounts.INVENTORY, credit = cogsTotal, memo = invoiceNumber)
                    }
                }
                invoiceType == InvoiceType.SALE && isReturn -> {
                    if (netExVat > 0.005) jLines += jLine(activityId, ChartOfAccounts.SALES_RETURNS, debit = netExVat, memo = invoiceNumber)
                    if (effectiveVat > 0.005) jLines += jLine(activityId, ChartOfAccounts.VAT_PAYABLE, debit = effectiveVat, memo = invoiceNumber)
                    if (effectivePaid > 0.005) jLines += jLine(activityId, cashAccount, credit = effectivePaid, memo = accountNameSnapshot)
                    if (remaining > 0.005) jLines += jLine(activityId, ChartOfAccounts.AR_CUSTOMERS, credit = remaining, memo = accountNameSnapshot)
                    if (cogsTotal > 0.005) {
                        jLines += jLine(activityId, ChartOfAccounts.INVENTORY, debit = cogsTotal, memo = invoiceNumber)
                        jLines += jLine(activityId, ChartOfAccounts.COGS, credit = cogsTotal, memo = invoiceNumber)
                    }
                }
                invoiceType == InvoiceType.PURCHASE && !isReturn -> {
                    if (netExVat > 0.005) jLines += jLine(activityId, ChartOfAccounts.INVENTORY, debit = netExVat, memo = invoiceNumber)
                    if (effectiveVat > 0.005) jLines += jLine(activityId, ChartOfAccounts.VAT_PAYABLE, debit = effectiveVat, memo = invoiceNumber)
                    if (effectivePaid > 0.005) jLines += jLine(activityId, cashAccount, credit = effectivePaid, memo = accountNameSnapshot)
                    if (remaining > 0.005) {
                        val creditCode = if (targetAccount?.partyType == PartyType.CUSTOMER) ChartOfAccounts.AR_CUSTOMERS else ChartOfAccounts.AP_SUPPLIERS
                        jLines += jLine(activityId, creditCode, credit = remaining, memo = accountNameSnapshot)
                    }
                }
                invoiceType == InvoiceType.PURCHASE && isReturn -> {
                    if (effectivePaid > 0.005) jLines += jLine(activityId, cashAccount, debit = effectivePaid, memo = accountNameSnapshot)
                    if (remaining > 0.005) {
                        val debitCode = if (targetAccount?.partyType == PartyType.CUSTOMER) ChartOfAccounts.AR_CUSTOMERS else ChartOfAccounts.AP_SUPPLIERS
                        jLines += jLine(activityId, debitCode, debit = remaining, memo = accountNameSnapshot)
                    }
                    if (netExVat > 0.005) jLines += jLine(activityId, ChartOfAccounts.INVENTORY, credit = netExVat, memo = invoiceNumber)
                    if (effectiveVat > 0.005) jLines += jLine(activityId, ChartOfAccounts.VAT_PAYABLE, credit = effectiveVat, memo = invoiceNumber)
                }
            }

            if (jLines.size >= 2) {
                recordBalancedJournalEntry(
                    activityId = activityId,
                    sourceType = "INVOICE",
                    sourceId = invoiceId,
                    referenceNumber = invoiceNumber,
                    description = "${if (isReturn) "مرتجع" else if (invoiceType == InvoiceType.PURCHASE) "مشتريات" else if (invoiceType == InvoiceType.SPOILAGE) "تالف" else "مبيعات"} $invoiceNumber — $accountNameSnapshot",
                    entryDate = now,
                    rawLines = jLines
                )
            }
        }

        val fxNote = if (cleanCurrency.isNotEmpty() && cleanRate != 1.0 && foreignPaid > 0.0) {
            " ($foreignPaid $cleanCurrency @ ${MoneyMath.formatRate(cleanRate)})"
        } else ""
        insertAuditLog(
            AuditLogEntity(
                activityId = activityId,
                entityType = "INVOICE",
                entityId = invoiceId,
                action = if (isQuotation) "QUOTATION" else if (isReturn) "RETURN" else "CREATE",
                summary = "${if (isQuotation) "عرض سعر" else if (isReturn) "مرتجع" else "اعتماد"} $invoiceNumber بقيمة ${MoneyMath.formatPlainNumber(total)}$fxNote ($accountNameSnapshot)",
                createdAt = now
            )
        )
        return invoiceId
    }

    @Transaction
    suspend fun convertQuotationToInvoiceAtomically(activityId: Long, quotationId: Long): Long? {
        val quo = getInvoice(quotationId) ?: return null
        if (quo.activityId != activityId || quo.status != DocumentStatus.QUOTATION) return null
        val lines = getInvoiceLines(quotationId)
        val newId = postInvoiceAtomically(
            activityId = activityId,
            invoiceType = quo.invoiceType,
            accountId = quo.accountId,
            accountNameSnapshot = quo.accountNameSnapshot,
            paymentMethod = quo.paymentMethod,
            discount = quo.discount,
            vatAmount = quo.vatAmount,
            vatInclusive = true,
            paidAmount = quo.paidAmount.takeIf { it > 0.0 } ?: quo.totalAmount,
            cashReceived = 0.0,
            isQuotation = false,
            isReturn = false,
            parentInvoiceId = quotationId,
            notes = "محوّلة من عرض السعر ${quo.invoiceNumber}",
            draftLines = lines.map { it.copy(id = 0L, invoiceId = 0L) },
            paymentCurrency = quo.paymentCurrency,
            exchangeRateToBase = quo.exchangeRateToBase
        )
        updateInvoice(quo.copy(status = DocumentStatus.CANCELLED, cancelReason = "تم التحويل إلى فاتورة بيع", cancelledAt = System.currentTimeMillis()))
        return newId
    }

    @Transaction
    suspend fun cancelInvoiceAtomically(
        activityId: Long,
        invoiceId: Long,
        reason: String
    ): Pair<Boolean, String> {
        val cleanReason = reason.trim()
        if (cleanReason.isEmpty()) return false to "يجب كتابة سبب الإلغاء"
        val invoice = getInvoice(invoiceId) ?: return false to "الفاتورة غير موجودة"
        if (invoice.activityId != activityId || invoice.status == DocumentStatus.CANCELLED) {
            return false to "الفاتورة ملغاة مسبقاً"
        }
        val settings = getSettings()
        if (settings != null && settings.closedBeforeMillis > 0L && invoice.createdAt <= settings.closedBeforeMillis && invoice.status != DocumentStatus.QUOTATION) {
            return false to "هذه الفاتورة تقع ضمن فترة مالية مقفلة ولا يمكن إلغاؤها"
        }

        val now = System.currentTimeMillis().coerceAtLeast(1L)
        val wasQuotation = invoice.status == DocumentStatus.QUOTATION
        updateInvoice(
            invoice.copy(
                status = DocumentStatus.CANCELLED,
                cancelReason = cleanReason,
                cancelledAt = now
            )
        )

        if (!wasQuotation) {
            val lines = getInvoiceLines(invoiceId)
            for (line in lines) {
                restoreLineBatches(line)
                val item = getItem(line.itemId) ?: continue
                if (!item.isService) {
                    val baseQty = MoneyMath.round3(line.quantity * line.conversionFactor)
                    val restoredQty = when {
                        (invoice.invoiceType == InvoiceType.SALE && !invoice.isReturn) || invoice.invoiceType == InvoiceType.SPOILAGE || (invoice.invoiceType == InvoiceType.PURCHASE && invoice.isReturn) ->
                            MoneyMath.round3(item.stockQuantity + baseQty)
                        else -> MoneyMath.round3((item.stockQuantity - baseQty).coerceAtLeast(0.0))
                    }
                    updateItem(item.copy(stockQuantity = restoredQty, updatedAt = now))
                    syncItemSummaryFromActiveBatches(item, now)
                }
            }
            if ((invoice.invoiceType == InvoiceType.PURCHASE && !invoice.isReturn) || (invoice.invoiceType == InvoiceType.SALE && invoice.isReturn)) {
                deleteBatchesForPurchaseInvoice(invoiceId)
            }

            if (invoice.accountId != null) {
                val account = getAccount(invoice.accountId)
                if (account != null) {
                    val reversedBalance = if (MoneyMath.isPositive(invoice.remainingAmount)) {
                        if (invoice.isReturn) {
                            MoneyMath.add(account.balance, invoice.remainingAmount)
                        } else {
                            MoneyMath.subtract(account.balance, invoice.remainingAmount)
                        }
                    } else account.balance
                    val pointsToRevoke = if (invoice.invoiceType == InvoiceType.SALE && !invoice.isReturn && account.partyType == PartyType.CUSTOMER) {
                        (invoice.totalAmount / 10.0).toInt()
                    } else 0
                    updateAccount(
                        account.copy(
                            balance = reversedBalance,
                            loyaltyPoints = (account.loyaltyPoints - pointsToRevoke).coerceAtLeast(0),
                            updatedAt = now
                        )
                    )
                }
            }

            // Double-entry reversal of invoice journal entry
            val origEntries = getJournalEntriesBySource(activityId, "INVOICE", invoiceId)
            markJournalReversed(activityId, "INVOICE", invoiceId)
            val reversalLines = origEntries.flatMap { entry ->
                getJournalLinesForEntry(entry.id).map { orig ->
                    orig.copy(
                        id = 0L,
                        entryId = 0L,
                        debit = orig.credit,
                        credit = orig.debit,
                        lineMemo = "عكس قيد ${invoice.invoiceNumber}"
                    )
                }
            }
            if (reversalLines.size >= 2) {
                recordBalancedJournalEntry(
                    activityId = activityId,
                    sourceType = "INVOICE_CANCEL",
                    sourceId = invoiceId,
                    referenceNumber = invoice.invoiceNumber,
                    description = "عكس قيد إلغاء ${invoice.invoiceNumber}: $cleanReason",
                    entryDate = now,
                    rawLines = reversalLines
                )
            }
        }

        insertAuditLog(
            AuditLogEntity(
                activityId = activityId,
                entityType = "INVOICE",
                entityId = invoiceId,
                action = "CANCEL",
                summary = "إلغاء ${invoice.invoiceNumber} بقيمة ${MoneyMath.formatPlainNumber(invoice.totalAmount)}",
                reason = cleanReason,
                createdAt = now
            )
        )
        return true to "تم إلغاء المستند وعكس الأثر المالي والمخزني"
    }

    @Transaction
    suspend fun updatePostedInvoiceAtomically(
        activityId: Long,
        existingInvoiceId: Long,
        invoiceType: String,
        accountId: Long?,
        accountNameSnapshot: String,
        paymentMethod: String,
        discount: Double,
        vatAmount: Double,
        vatInclusive: Boolean = true,
        paidAmount: Double,
        cashReceived: Double,
        isQuotation: Boolean,
        notes: String,
        draftLines: List<InvoiceLineEntity>,
        paymentCurrency: String = "",
        exchangeRateToBase: Double = 1.0,
        foreignPaidAmountInput: Double? = null,
        fxGainLossBase: Double = 0.0
    ): Pair<Boolean, String> {
        val oldInvoice = getInvoice(existingInvoiceId) ?: return false to "الفاتورة غير موجودة"
        if (oldInvoice.activityId != activityId || oldInvoice.status == DocumentStatus.CANCELLED) {
            return false to "لا يمكن تعديل فاتورة ملغاة"
        }
        if (oldInvoice.isReturn) {
            return false to "لا يمكن تعديل إشعار مرتجع مباشرة"
        }
        val settings = getSettings()
        if (settings != null && settings.closedBeforeMillis > 0L && oldInvoice.createdAt <= settings.closedBeforeMillis && oldInvoice.status != DocumentStatus.QUOTATION) {
            return false to "هذه الفاتورة تقع ضمن فترة مالية مقفلة ولا يمكن تعديلها"
        }

        val now = System.currentTimeMillis().coerceAtLeast(1L)
        val wasQuotation = oldInvoice.status == DocumentStatus.QUOTATION

        // 1. Reverse prior inventory, batches, account balance, and journal entries
        if (!wasQuotation) {
            val oldLines = getInvoiceLines(existingInvoiceId)
            for (line in oldLines) {
                restoreLineBatches(line)
                val item = getItem(line.itemId) ?: continue
                if (!item.isService) {
                    val baseQty = MoneyMath.round3(line.quantity * line.conversionFactor)
                    val restoredQty = when {
                        (oldInvoice.invoiceType == InvoiceType.SALE && !oldInvoice.isReturn) || oldInvoice.invoiceType == InvoiceType.SPOILAGE ->
                            MoneyMath.round3(item.stockQuantity + baseQty)
                        else -> MoneyMath.round3((item.stockQuantity - baseQty).coerceAtLeast(0.0))
                    }
                    updateItem(item.copy(stockQuantity = restoredQty, updatedAt = now))
                    syncItemSummaryFromActiveBatches(item, now)
                }
            }
            if (oldInvoice.invoiceType == InvoiceType.PURCHASE) {
                deleteBatchesForPurchaseInvoice(existingInvoiceId)
            }
            if (oldInvoice.accountId != null) {
                val oldAcc = getAccount(oldInvoice.accountId)
                if (oldAcc != null) {
                    val reversedBal = if (MoneyMath.isPositive(oldInvoice.remainingAmount)) {
                        MoneyMath.subtract(oldAcc.balance, oldInvoice.remainingAmount)
                    } else oldAcc.balance
                    val ptsToRevoke = if (oldInvoice.invoiceType == InvoiceType.SALE && oldAcc.partyType == PartyType.CUSTOMER) {
                        (oldInvoice.totalAmount / 10.0).toInt()
                    } else 0
                    updateAccount(
                        oldAcc.copy(
                            balance = reversedBal,
                            loyaltyPoints = (oldAcc.loyaltyPoints - ptsToRevoke).coerceAtLeast(0),
                            updatedAt = now
                        )
                    )
                }
            }
            val origEntries = getJournalEntriesBySource(activityId, "INVOICE", existingInvoiceId)
            markJournalReversed(activityId, "INVOICE", existingInvoiceId)
            val reversalLines = origEntries.flatMap { entry ->
                getJournalLinesForEntry(entry.id).map { orig ->
                    orig.copy(
                        id = 0L,
                        entryId = 0L,
                        debit = orig.credit,
                        credit = orig.debit,
                        lineMemo = "تعديل ${oldInvoice.invoiceNumber}"
                    )
                }
            }
            if (reversalLines.size >= 2) {
                recordBalancedJournalEntry(
                    activityId = activityId,
                    sourceType = "INVOICE_EDIT_REV",
                    sourceId = existingInvoiceId,
                    referenceNumber = oldInvoice.invoiceNumber,
                    description = "عكس قيد قبل تعديل الفاتورة ${oldInvoice.invoiceNumber}",
                    entryDate = now,
                    rawLines = reversalLines
                )
            }
        }
        deleteLinesForInvoice(existingInvoiceId)

        // 2. Post updated lines & balances onto the same InvoiceEntity ID & InvoiceNumber
        val cleanDiscount = MoneyMath.round2(abs(if (discount.isNaN() || discount.isInfinite()) 0.0 else discount))
        val cleanVat = MoneyMath.round2(abs(if (vatAmount.isNaN() || vatAmount.isInfinite()) 0.0 else vatAmount))
        val cleanCashReceived = MoneyMath.round2(abs(if (cashReceived.isNaN() || cashReceived.isInfinite()) 0.0 else cashReceived))
        val cleanPaidInput = MoneyMath.round2(abs(if (paidAmount.isNaN() || paidAmount.isInfinite()) 0.0 else paidAmount))

        val normalizedDrafts = draftLines.map { l ->
            val q = MoneyMath.round3(abs(if (l.quantity.isNaN() || l.quantity.isInfinite()) 0.0 else l.quantity))
            val p = MoneyMath.round2(abs(if (l.unitPrice.isNaN() || l.unitPrice.isInfinite()) 0.0 else l.unitPrice))
            val d = MoneyMath.round2(abs(if (l.discount.isNaN() || l.discount.isInfinite()) 0.0 else l.discount))
            val conv = if (l.conversionFactor.isNaN() || l.conversionFactor.isInfinite() || l.conversionFactor <= 0.0) 1.0 else l.conversionFactor
            val lt = MoneyMath.round2((q * p - d).coerceAtLeast(0.0))
            l.copy(
                quantity = q,
                unitPrice = p,
                discount = d,
                conversionFactor = conv,
                costAtSale = MoneyMath.round2(abs(l.costAtSale)),
                lineTotal = lt
            )
        }

        val subtotal = MoneyMath.round2(normalizedDrafts.sumOf { it.lineTotal })
        val total = MoneyMath.computeTotalWithVat((subtotal - cleanDiscount).coerceAtLeast(0.0), cleanVat, vatInclusive)
        val effectiveVat = if (cleanVat > total) total else cleanVat
        val cleanRate = if (exchangeRateToBase.isNaN() || exchangeRateToBase.isInfinite() || exchangeRateToBase <= 0.0) 1.0 else exchangeRateToBase
        val cleanCurrency = paymentCurrency.trim()

        val effectivePaid = when {
            isQuotation -> 0.0
            invoiceType == InvoiceType.SPOILAGE -> 0.0
            paymentMethod == PaymentMethod.CASH || paymentMethod == PaymentMethod.CARD_BANK -> total
            paymentMethod == PaymentMethod.CREDIT -> 0.0
            else -> MoneyMath.round2(cleanPaidInput.coerceIn(0.0, total))
        }
        val remaining = if (isQuotation || invoiceType == InvoiceType.SPOILAGE) 0.0 else MoneyMath.subtract(total, effectivePaid).coerceAtLeast(0.0)
        val foreignTotal = MoneyMath.convertBaseToForeign(total, cleanRate)
        val foreignPaid = when {
            isQuotation || invoiceType == InvoiceType.SPOILAGE || effectivePaid <= 0.005 -> 0.0
            foreignPaidAmountInput != null && cleanCurrency.isNotEmpty() -> MoneyMath.round2(abs(foreignPaidAmountInput))
            else -> MoneyMath.convertBaseToForeign(effectivePaid, cleanRate)
        }
        val newStatus = if (isQuotation) DocumentStatus.QUOTATION else DocumentStatus.APPROVED

        updateInvoice(
            oldInvoice.copy(
                invoiceType = invoiceType,
                accountId = accountId,
                accountNameSnapshot = accountNameSnapshot,
                paymentMethod = paymentMethod,
                subtotal = subtotal,
                discount = cleanDiscount,
                vatAmount = effectiveVat,
                totalAmount = total,
                paidAmount = effectivePaid,
                remainingAmount = remaining,
                cashReceived = cleanCashReceived,
                status = newStatus,
                notes = notes,
                paymentCurrency = cleanCurrency,
                exchangeRateToBase = MoneyMath.round4(cleanRate),
                foreignTotalAmount = foreignTotal,
                foreignPaidAmount = foreignPaid,
                fxGainLossBase = MoneyMath.round2(fxGainLossBase)
            )
        )

        val costingMethod = settings?.costingMethod ?: CostingMethod.WAC
        val resolvedLines = mutableListOf<InvoiceLineEntity>()
        for (line in normalizedDrafts) {
            val item = getItem(line.itemId)
            var costSnapshot = MoneyMath.round2(abs(item?.purchasePrice ?: line.costAtSale))
            var batchDeductionsJson = ""
            var snapBatchNo = line.batchNumberSnapshot.ifBlank { item?.batchNumber.orEmpty() }
            var snapExpiry = line.expiryDateSnapshot ?: item?.expiryDate

            if (!isQuotation && item != null && !item.isService) {
                val baseQty = MoneyMath.round3(line.quantity * line.conversionFactor)
                when {
                    invoiceType == InvoiceType.SALE || invoiceType == InvoiceType.SPOILAGE -> {
                        val consumeRes = consumeItemBatches(item, baseQty, costingMethod)
                        costSnapshot = consumeRes.effectiveUnitCostBase
                        batchDeductionsJson = consumeRes.deductionsJson
                        if (consumeRes.primaryBatchNumber.isNotBlank()) snapBatchNo = consumeRes.primaryBatchNumber
                        if (consumeRes.primaryExpiryDate != null) snapExpiry = consumeRes.primaryExpiryDate
                        val newQty = MoneyMath.round3((item.stockQuantity - baseQty).coerceAtLeast(0.0))
                        updateItem(item.copy(stockQuantity = newQty, updatedAt = now))
                        syncItemSummaryFromActiveBatches(item, now)
                    }
                    invoiceType == InvoiceType.PURCHASE -> {
                        val unitCostInBase = abs(line.unitPrice / line.conversionFactor.coerceAtLeast(0.001))
                        costSnapshot = MoneyMath.round2(unitCostInBase)
                        if (baseQty > 0.0001) {
                            insertBatch(
                                ItemBatchEntity(
                                    activityId = activityId,
                                    itemId = item.id,
                                    batchNumber = snapBatchNo.ifBlank { oldInvoice.invoiceNumber },
                                    expiryDate = snapExpiry,
                                    unitCostBase = costSnapshot,
                                    initialQtyBase = baseQty,
                                    remainingQtyBase = baseQty,
                                    receivedAt = now,
                                    purchaseInvoiceId = existingInvoiceId,
                                    notes = "توريد معدّل ${oldInvoice.invoiceNumber}"
                                )
                            )
                        }
                        val newWac = if (baseQty > 0) {
                            MoneyMath.computeWeightedAverageCost(item.stockQuantity, item.purchasePrice, baseQty, unitCostInBase)
                        } else item.purchasePrice
                        val newQty = MoneyMath.round3(item.stockQuantity + baseQty)
                        updateItem(item.copy(stockQuantity = newQty, purchasePrice = newWac, updatedAt = now))
                        syncItemSummaryFromActiveBatches(item, now)
                    }
                }
            }

            val expectedCostTotal = MoneyMath.round2(abs(costSnapshot) * line.conversionFactor * line.quantity)
            val lineBelowCostLoss = if (invoiceType == InvoiceType.SALE && !line.isServiceSnapshot) {
                MoneyMath.round2((expectedCostTotal - line.lineTotal).coerceAtLeast(0.0))
            } else 0.0

            resolvedLines.add(
                line.copy(
                    activityId = activityId,
                    invoiceId = existingInvoiceId,
                    costAtSale = costSnapshot,
                    belowCostLoss = lineBelowCostLoss,
                    batchDeductions = batchDeductionsJson,
                    batchNumberSnapshot = snapBatchNo,
                    expiryDateSnapshot = snapExpiry
                )
            )
        }
        insertInvoiceLines(resolvedLines)

        var targetAccount: AccountEntity? = null
        if (!isQuotation && accountId != null) {
            val account = getAccount(accountId)
            if (account != null) {
                targetAccount = account
                val updatedBal = if (MoneyMath.isPositive(remaining)) {
                    MoneyMath.add(account.balance, remaining)
                } else account.balance
                val bonusPoints = if (invoiceType == InvoiceType.SALE && account.partyType == PartyType.CUSTOMER) {
                    (total / 10.0).toInt()
                } else 0
                updateAccount(
                    account.copy(
                        balance = updatedBal,
                        loyaltyPoints = account.loyaltyPoints + bonusPoints,
                        updatedAt = now
                    )
                )
            }
        }

        if (!isQuotation && total > 0.005) {
            val jLines = mutableListOf<JournalLineEntity>()
            val cashAccount = if (paymentMethod == PaymentMethod.CARD_BANK) ChartOfAccounts.BANK else ChartOfAccounts.CASH
            val netExVat = MoneyMath.subtract(total, effectiveVat).coerceAtLeast(0.0)
            val cogsTotal = MoneyMath.round2(
                resolvedLines.filter { !it.isServiceSnapshot }
                    .sumOf { it.quantity * it.conversionFactor * it.costAtSale }
            )
            when (invoiceType) {
                InvoiceType.SPOILAGE -> {
                    jLines += jLine(activityId, ChartOfAccounts.SPOILAGE_LOSS, debit = total, memo = oldInvoice.invoiceNumber)
                    jLines += jLine(activityId, ChartOfAccounts.INVENTORY, credit = total, memo = oldInvoice.invoiceNumber)
                }
                InvoiceType.PURCHASE -> {
                    if (netExVat > 0.005) jLines += jLine(activityId, ChartOfAccounts.INVENTORY, debit = netExVat, memo = oldInvoice.invoiceNumber)
                    if (effectiveVat > 0.005) jLines += jLine(activityId, ChartOfAccounts.VAT_PAYABLE, debit = effectiveVat, memo = oldInvoice.invoiceNumber)
                    if (effectivePaid > 0.005) jLines += jLine(activityId, cashAccount, credit = effectivePaid, memo = accountNameSnapshot)
                    if (remaining > 0.005) {
                        val creditCode = if (targetAccount?.partyType == PartyType.CUSTOMER) ChartOfAccounts.AR_CUSTOMERS else ChartOfAccounts.AP_SUPPLIERS
                        jLines += jLine(activityId, creditCode, credit = remaining, memo = accountNameSnapshot)
                    }
                }
                else -> {
                    if (effectivePaid > 0.005) jLines += jLine(activityId, cashAccount, debit = effectivePaid, memo = accountNameSnapshot)
                    if (remaining > 0.005) jLines += jLine(activityId, ChartOfAccounts.AR_CUSTOMERS, debit = remaining, memo = accountNameSnapshot)
                    if (netExVat > 0.005) jLines += jLine(activityId, ChartOfAccounts.SALES_REVENUE, credit = netExVat, memo = oldInvoice.invoiceNumber)
                    if (effectiveVat > 0.005) jLines += jLine(activityId, ChartOfAccounts.VAT_PAYABLE, credit = effectiveVat, memo = oldInvoice.invoiceNumber)
                    if (cogsTotal > 0.005) {
                        jLines += jLine(activityId, ChartOfAccounts.COGS, debit = cogsTotal, memo = oldInvoice.invoiceNumber)
                        jLines += jLine(activityId, ChartOfAccounts.INVENTORY, credit = cogsTotal, memo = oldInvoice.invoiceNumber)
                    }
                }
            }
            if (jLines.size >= 2) {
                recordBalancedJournalEntry(
                    activityId = activityId,
                    sourceType = "INVOICE",
                    sourceId = existingInvoiceId,
                    referenceNumber = oldInvoice.invoiceNumber,
                    description = "تعديل ${oldInvoice.invoiceNumber} — $accountNameSnapshot",
                    entryDate = now,
                    rawLines = jLines
                )
            }
        }

        insertAuditLog(
            AuditLogEntity(
                activityId = activityId,
                entityType = "INVOICE",
                entityId = existingInvoiceId,
                action = "EDIT",
                summary = "تعديل الفاتورة ${oldInvoice.invoiceNumber} — الإجمالي الجديد ${MoneyMath.formatPlainNumber(total)} ($accountNameSnapshot)",
                createdAt = now
            )
        )
        return true to "تم تعديل الفاتورة وتحديث المخزون والقيود بنجاح"
    }

    @Transaction
    suspend fun postVoucherAtomically(
        activityId: Long,
        voucherType: String,
        accountId: Long,
        amount: Double,
        paymentChannel: String,
        notes: String,
        paymentCurrency: String = "",
        exchangeRateToBase: Double = 1.0,
        foreignAmountInput: Double? = null,
        settledBaseAmount: Double? = null
    ): Long {
        if (amount.isNaN() || amount.isInfinite() || amount <= 0.0) return 0L
        if (foreignAmountInput != null && (foreignAmountInput.isNaN() || foreignAmountInput.isInfinite() || foreignAmountInput <= 0.0)) return 0L
        if (settledBaseAmount != null && (settledBaseAmount.isNaN() || settledBaseAmount.isInfinite() || settledBaseAmount <= 0.0)) return 0L

        val account = getAccount(accountId) ?: return 0L
        val cleanRate = if (exchangeRateToBase.isNaN() || exchangeRateToBase.isInfinite() || exchangeRateToBase <= 0.0) 1.0 else exchangeRateToBase
        val cleanCurrency = paymentCurrency.trim()
        val rawForeign = foreignAmountInput ?: if (cleanCurrency.isEmpty() || cleanRate == 1.0) amount else MoneyMath.convertBaseToForeign(amount, cleanRate)
        val cleanForeign = MoneyMath.round2(abs(rawForeign))
        val cashBaseValue = if (foreignAmountInput != null && cleanCurrency.isNotEmpty()) {
            MoneyMath.convertForeignToBase(cleanForeign, cleanRate)
        } else {
            MoneyMath.round2(abs(amount))
        }
        val cleanAmount = MoneyMath.round2(abs(settledBaseAmount ?: cashBaseValue))
        if (cleanAmount <= 0.005 || cashBaseValue <= 0.005) return 0L

        val fxGainLoss = if (settledBaseAmount != null) {
            if (voucherType == VoucherType.RECEIPT) {
                MoneyMath.computeReceiptFxGainLoss(cashBaseValue, cleanAmount)
            } else {
                MoneyMath.computePaymentFxGainLoss(cashBaseValue, cleanAmount)
            }
        } else 0.0

        val seq = countVouchers(activityId) + 1
        val prefix = if (voucherType == VoucherType.RECEIPT) "RCV" else "PAY"
        val voucherNumber = "$prefix-${seq.toString().padStart(5, '0')}"
        val now = System.currentTimeMillis().coerceAtLeast(1L)

        val voucherId = insertVoucher(
            VoucherEntity(
                activityId = activityId,
                voucherNumber = voucherNumber,
                voucherType = voucherType,
                accountId = accountId,
                accountNameSnapshot = account.name,
                amount = cleanAmount,
                paymentChannel = paymentChannel,
                notes = notes,
                status = DocumentStatus.APPROVED,
                createdAt = now,
                paymentCurrency = cleanCurrency,
                exchangeRateToBase = MoneyMath.round4(cleanRate),
                foreignAmount = cleanForeign,
                fxGainLossBase = fxGainLoss
            )
        )

        // Accounting Constitution Rule II.3 & II.4:
        // CUSTOMER (+balance = Receivable/Debit):
        //   RECEIPT (customer pays us) -> decreases customer debit balance (-)
        //   PAYMENT (we give cash/goods to customer or refund advance credit) -> increases debit / reduces advance credit toward 0 (+)
        // SUPPLIER (+balance = Payable/Credit):
        //   PAYMENT (we pay supplier) -> decreases payable (-)
        //   RECEIPT (supplier refunds us) -> increases payable / reduces advance (+)
        val updatedBalance = when (account.partyType) {
            PartyType.SUPPLIER -> {
                if (voucherType == VoucherType.PAYMENT) {
                    MoneyMath.subtract(account.balance, cleanAmount)
                } else {
                    MoneyMath.add(account.balance, cleanAmount)
                }
            }
            else -> {
                if (voucherType == VoucherType.RECEIPT) {
                    MoneyMath.subtract(account.balance, cleanAmount)
                } else {
                    MoneyMath.add(account.balance, cleanAmount)
                }
            }
        }
        updateAccount(account.copy(balance = updatedBalance, updatedAt = now))

        // Double-Entry Journal Posting for Voucher
        val cashCode = if (paymentChannel == "CASH") ChartOfAccounts.CASH else ChartOfAccounts.BANK
        val partyCode = if (account.partyType == PartyType.SUPPLIER) ChartOfAccounts.AP_SUPPLIERS else ChartOfAccounts.AR_CUSTOMERS
        val jLines = mutableListOf<JournalLineEntity>()
        if (voucherType == VoucherType.RECEIPT) {
            jLines += jLine(activityId, cashCode, debit = cashBaseValue, memo = voucherNumber)
            jLines += jLine(activityId, partyCode, credit = cleanAmount, memo = account.name)
        } else {
            jLines += jLine(activityId, partyCode, debit = cleanAmount, memo = account.name)
            jLines += jLine(activityId, cashCode, credit = cashBaseValue, memo = voucherNumber)
        }
        if (fxGainLoss > 0.005) {
            jLines += jLine(activityId, ChartOfAccounts.FX_GAIN, credit = fxGainLoss, memo = voucherNumber)
        } else if (fxGainLoss < -0.005) {
            jLines += jLine(activityId, ChartOfAccounts.FX_LOSS, debit = abs(fxGainLoss), memo = voucherNumber)
        }
        recordBalancedJournalEntry(
            activityId = activityId,
            sourceType = "VOUCHER",
            sourceId = voucherId,
            referenceNumber = voucherNumber,
            description = "${if (voucherType == VoucherType.RECEIPT) "سند قبض" else "سند صرف"} $voucherNumber — ${account.name}",
            entryDate = now,
            rawLines = jLines
        )

        val typeLabel = if (voucherType == VoucherType.RECEIPT) "سند قبض" else "سند صرف"
        val fxNote = if (cleanCurrency.isNotEmpty() && cleanRate != 1.0) {
            " ($cleanForeign $cleanCurrency @ ${MoneyMath.formatRate(cleanRate)})"
        } else ""
        insertAuditLog(
            AuditLogEntity(
                activityId = activityId,
                entityType = "VOUCHER",
                entityId = voucherId,
                action = "CREATE",
                summary = "اعتماد $typeLabel $voucherNumber (${account.name}) بقيمة ${MoneyMath.formatPlainNumber(cleanAmount)}$fxNote",
                createdAt = now
            )
        )
        return voucherId
    }

    @Transaction
    suspend fun cancelVoucherAtomically(
        activityId: Long,
        voucherId: Long,
        reason: String
    ): Pair<Boolean, String> {
        val cleanReason = reason.trim()
        if (cleanReason.isEmpty()) return false to "يجب كتابة سبب الإلغاء"
        val voucher = getVoucher(voucherId) ?: return false to "السند غير موجود"
        if (voucher.activityId != activityId || voucher.status == DocumentStatus.CANCELLED) {
            return false to "السند ملغى مسبقاً"
        }
        val settings = getSettings()
        if (settings != null && settings.closedBeforeMillis > 0L && voucher.createdAt <= settings.closedBeforeMillis) {
            return false to "السند ضمن فترة مالية مقفلة ولا يمكن إلغاؤه"
        }

        val now = System.currentTimeMillis().coerceAtLeast(1L)
        updateVoucher(
            voucher.copy(
                status = DocumentStatus.CANCELLED,
                cancelReason = cleanReason,
                cancelledAt = now
            )
        )

        val account = getAccount(voucher.accountId)
        if (account != null) {
            // Exact inverse of postVoucherAtomically — prevents double-counting on PAYMENT cancel
            val restoredBalance = when (account.partyType) {
                PartyType.SUPPLIER -> {
                    if (voucher.voucherType == VoucherType.PAYMENT) {
                        MoneyMath.add(account.balance, voucher.amount)
                    } else {
                        MoneyMath.subtract(account.balance, voucher.amount)
                    }
                }
                else -> {
                    if (voucher.voucherType == VoucherType.RECEIPT) {
                        MoneyMath.add(account.balance, voucher.amount)
                    } else {
                        MoneyMath.subtract(account.balance, voucher.amount)
                    }
                }
            }
            updateAccount(account.copy(balance = restoredBalance, updatedAt = now))
        }

        val origEntries = getJournalEntriesBySource(activityId, "VOUCHER", voucherId)
        markJournalReversed(activityId, "VOUCHER", voucherId)
        val reversalLines = origEntries.flatMap { entry ->
            getJournalLinesForEntry(entry.id).map { orig ->
                orig.copy(
                    id = 0L,
                    entryId = 0L,
                    debit = orig.credit,
                    credit = orig.debit,
                    lineMemo = "عكس سند ${voucher.voucherNumber}"
                )
            }
        }
        if (reversalLines.size >= 2) {
            recordBalancedJournalEntry(
                activityId = activityId,
                sourceType = "VOUCHER_CANCEL",
                sourceId = voucherId,
                referenceNumber = voucher.voucherNumber,
                description = "عكس قيد إلغاء ${voucher.voucherNumber}: $cleanReason",
                entryDate = now,
                rawLines = reversalLines
            )
        }

        insertAuditLog(
            AuditLogEntity(
                activityId = activityId,
                entityType = "VOUCHER",
                entityId = voucherId,
                action = "CANCEL",
                summary = "إلغاء السند ${voucher.voucherNumber} (${voucher.accountNameSnapshot})",
                reason = cleanReason,
                createdAt = now
            )
        )
        return true to "تم إلغاء السند وعكس الرصيد"
    }

    @Transaction
    suspend fun applyStocktakingAdjustmentsAtomically(
        activityId: Long,
        adjustments: List<Pair<Long, Double>>,
        notes: String
    ): Int {
        val now = System.currentTimeMillis().coerceAtLeast(1L)
        var count = 0
        var netValueDelta = 0.0
        for ((itemId, rawActualQty) in adjustments) {
            val item = getItem(itemId) ?: continue
            val cleanActual = if (rawActualQty.isNaN() || rawActualQty.isInfinite()) item.stockQuantity else rawActualQty.coerceAtLeast(0.0)
            val diff = MoneyMath.round3(cleanActual - item.stockQuantity)
            if (!MoneyMath.isZero(diff)) {
                updateItem(item.copy(stockQuantity = MoneyMath.round3(cleanActual), updatedAt = now))
                netValueDelta = MoneyMath.add(netValueDelta, MoneyMath.multiply(diff, item.purchasePrice))
                count++
            }
        }
        if (count > 0) {
            if (netValueDelta < -0.005) {
                val loss = abs(netValueDelta)
                recordBalancedJournalEntry(
                    activityId = activityId,
                    sourceType = "STOCKTAKING",
                    sourceId = 0L,
                    referenceNumber = "STK-${MoneyMath.formatDate(now)}",
                    description = "عجز جرد مخزني (${notes.ifBlank { "جرد دوري" }})",
                    entryDate = now,
                    rawLines = listOf(
                        jLine(activityId, ChartOfAccounts.SPOILAGE_LOSS, debit = loss, memo = "عجز جرد"),
                        jLine(activityId, ChartOfAccounts.INVENTORY, credit = loss, memo = "تخفيض المخزون")
                    )
                )
            } else if (netValueDelta > 0.005) {
                recordBalancedJournalEntry(
                    activityId = activityId,
                    sourceType = "STOCKTAKING",
                    sourceId = 0L,
                    referenceNumber = "STK-${MoneyMath.formatDate(now)}",
                    description = "زيادة جرد مخزني (${notes.ifBlank { "جرد دوري" }})",
                    entryDate = now,
                    rawLines = listOf(
                        jLine(activityId, ChartOfAccounts.INVENTORY, debit = netValueDelta, memo = "زيادة المخزون"),
                        jLine(activityId, ChartOfAccounts.OWNER_CAPITAL, credit = netValueDelta, memo = "تسوية جرد")
                    )
                )
            }
            insertAuditLog(
                AuditLogEntity(
                    activityId = activityId,
                    entityType = "STOCKTAKING",
                    entityId = 0L,
                    action = "ADJUST",
                    summary = "تسوية جرد مخزني لـ $count صنف",
                    reason = notes.ifBlank { "جرد دوري" },
                    createdAt = now
                )
            )
        }
        return count
    }

    @Transaction
    suspend fun postBatchSchoolFeeAtomically(
        activityId: Long,
        students: List<AccountEntity>,
        feeItem: ItemEntity,
        notes: String
    ): Int {
        var count = 0
        for (student in students) {
            postInvoiceAtomically(
                activityId = activityId,
                invoiceType = InvoiceType.SALE,
                accountId = student.id,
                accountNameSnapshot = student.name,
                paymentMethod = PaymentMethod.CREDIT,
                discount = 0.0,
                vatAmount = 0.0,
                vatInclusive = true,
                paidAmount = 0.0,
                cashReceived = 0.0,
                isQuotation = false,
                isReturn = false,
                parentInvoiceId = null,
                notes = notes.ifBlank { "قيد رسوم جماعي: ${feeItem.name}" },
                draftLines = listOf(
                    InvoiceLineEntity(
                        activityId = activityId,
                        invoiceId = 0L,
                        itemId = feeItem.id,
                        itemNameSnapshot = feeItem.name,
                        unitSnapshot = feeItem.unit,
                        conversionFactor = 1.0,
                        quantity = 1.0,
                        unitPrice = abs(feeItem.sellingPrice),
                        costAtSale = abs(feeItem.purchasePrice),
                        lineTotal = abs(feeItem.sellingPrice),
                        isServiceSnapshot = feeItem.isService
                    )
                )
            )
            count++
        }
        return count
    }
}
