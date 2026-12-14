package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        AppSettingsEntity::class,
        ActivityProfileEntity::class,
        CurrencyEntity::class,
        ItemEntity::class,
        ItemBatchEntity::class,
        AccountEntity::class,
        InvoiceEntity::class,
        InvoiceLineEntity::class,
        VoucherEntity::class,
        ExpenseEntity::class,
        RecurringExpenseEntity::class,
        OwnerDrawingEntity::class,
        HeldCartEntity::class,
        ShiftClosingEntity::class,
        MessageTemplateEntity::class,
        MessageLogEntity::class,
        AuditLogEntity::class,
        JournalEntryEntity::class,
        JournalLineEntity::class
    ],
    version = 11,
    exportSchema = false
)
abstract class TajerDatabase : RoomDatabase() {
    abstract fun settingsDao(): SettingsAndActivityDao
    abstract fun itemDao(): ItemDao
    abstract fun itemBatchDao(): ItemBatchDao
    abstract fun accountDao(): AccountDao
    abstract fun invoiceDao(): InvoiceAndVoucherDao
    abstract fun expenseMessagingDao(): ExpenseMessagingAuditDao
    abstract fun accountingTxDao(): AccountingTransactionDao
    abstract fun journalDao(): JournalDao

    companion object {
        @Volatile
        private var INSTANCE: TajerDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE app_settings ADD COLUMN thermalWidthMm INTEGER NOT NULL DEFAULT 80")
                db.execSQL("ALTER TABLE app_settings ADD COLUMN rbacEnabled INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE app_settings ADD COLUMN adminPin TEXT NOT NULL DEFAULT '1234'")
                db.execSQL("ALTER TABLE app_settings ADD COLUMN cashierPin TEXT NOT NULL DEFAULT '0000'")
                db.execSQL("ALTER TABLE app_settings ADD COLUMN activeRole TEXT NOT NULL DEFAULT 'ADMIN'")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE app_settings ADD COLUMN vatEnabled INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE app_settings ADD COLUMN vatRatePercent REAL NOT NULL DEFAULT 15.0")
                db.execSQL("ALTER TABLE app_settings ADD COLUMN vatInclusive INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE app_settings ADD COLUMN secondaryCurrency TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE app_settings ADD COLUMN exchangeRate REAL NOT NULL DEFAULT 1.0")
                db.execSQL("ALTER TABLE app_settings ADD COLUMN closedBeforeMillis INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE app_settings ADD COLUMN preventBelowCostSale INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE app_settings ADD COLUMN enforceCreditLimit INTEGER NOT NULL DEFAULT 0")

                db.execSQL("ALTER TABLE items ADD COLUMN wholesalePrice REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE items ADD COLUMN secondaryUnit TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE items ADD COLUMN unitConversionFactor REAL NOT NULL DEFAULT 1.0")
                db.execSQL("ALTER TABLE items ADD COLUMN scientificName TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE items ADD COLUMN isFavorite INTEGER NOT NULL DEFAULT 0")

                db.execSQL("ALTER TABLE accounts ADD COLUMN tier TEXT NOT NULL DEFAULT 'RETAIL'")
                db.execSQL("ALTER TABLE accounts ADD COLUMN groupTag TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE accounts ADD COLUMN subscriptionEndDate INTEGER")
                db.execSQL("ALTER TABLE accounts ADD COLUMN loyaltyPoints INTEGER NOT NULL DEFAULT 0")

                db.execSQL("ALTER TABLE invoices ADD COLUMN vatAmount REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE invoices ADD COLUMN cashReceived REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE invoices ADD COLUMN isReturn INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE invoices ADD COLUMN parentInvoiceId INTEGER")

                db.execSQL("ALTER TABLE invoice_lines ADD COLUMN conversionFactor REAL NOT NULL DEFAULT 1.0")
                db.execSQL("ALTER TABLE expenses ADD COLUMN attachmentUri TEXT NOT NULL DEFAULT ''")

                db.execSQL("CREATE TABLE IF NOT EXISTS recurring_expenses (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, activityId INTEGER NOT NULL, category TEXT NOT NULL, description TEXT NOT NULL, amount REAL NOT NULL, lastLoggedAt INTEGER)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_recurring_expenses_activityId ON recurring_expenses(activityId)")

                db.execSQL("CREATE TABLE IF NOT EXISTS owner_drawings (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, activityId INTEGER NOT NULL, partnerName TEXT NOT NULL, amount REAL NOT NULL, notes TEXT NOT NULL, drawnAt INTEGER NOT NULL)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_owner_drawings_activityId_drawnAt ON owner_drawings(activityId, drawnAt)")

                db.execSQL("CREATE TABLE IF NOT EXISTS held_carts (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, activityId INTEGER NOT NULL, label TEXT NOT NULL, accountId INTEGER, accountName TEXT NOT NULL, cartJson TEXT NOT NULL, createdAt INTEGER NOT NULL)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_held_carts_activityId_createdAt ON held_carts(activityId, createdAt)")

                db.execSQL("CREATE TABLE IF NOT EXISTS shift_closings (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, activityId INTEGER NOT NULL, openedAt INTEGER NOT NULL, closedAt INTEGER NOT NULL, expectedCash REAL NOT NULL, actualCash REAL NOT NULL, variance REAL NOT NULL, cardBankTotal REAL NOT NULL, salesTotal REAL NOT NULL, notes TEXT NOT NULL)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_shift_closings_activityId_closedAt ON shift_closings(activityId, closedAt)")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE app_settings ADD COLUMN schoolPaymentThresholdPercent REAL NOT NULL DEFAULT 50.0")
                db.execSQL("ALTER TABLE app_settings ADD COLUMN expiryAlertDays INTEGER NOT NULL DEFAULT 90")
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE app_settings ADD COLUMN fontFamily TEXT NOT NULL DEFAULT 'CAIRO'")
                db.execSQL("ALTER TABLE app_settings ADD COLUMN fontScale REAL NOT NULL DEFAULT 1.0")
                db.execSQL("ALTER TABLE app_settings ADD COLUMN boldTextMode INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE app_settings ADD COLUMN colorPalette TEXT NOT NULL DEFAULT 'EMERALD'")
                db.execSQL("ALTER TABLE activities ADD COLUMN uiConfigJson TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE activities ADD COLUMN phoneNumbers TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE activities ADD COLUMN businessAddress TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE activities ADD COLUMN footerNote TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE app_settings ADD COLUMN appLanguage TEXT NOT NULL DEFAULT 'ar'")
                db.execSQL("ALTER TABLE app_settings ADD COLUMN showDecimals INTEGER NOT NULL DEFAULT 0")

                db.execSQL("CREATE TABLE IF NOT EXISTS currencies (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, activityId INTEGER NOT NULL, code TEXT NOT NULL, symbol TEXT NOT NULL, nameAr TEXT NOT NULL, nameEn TEXT NOT NULL, rateToBase REAL NOT NULL DEFAULT 1.0, isBase INTEGER NOT NULL DEFAULT 0, isActive INTEGER NOT NULL DEFAULT 1, updatedAt INTEGER NOT NULL)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_currencies_activityId_symbol ON currencies(activityId, symbol)")

                db.execSQL("ALTER TABLE invoices ADD COLUMN paymentCurrency TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE invoices ADD COLUMN exchangeRateToBase REAL NOT NULL DEFAULT 1.0")
                db.execSQL("ALTER TABLE invoices ADD COLUMN foreignTotalAmount REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE invoices ADD COLUMN foreignPaidAmount REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE invoices ADD COLUMN fxGainLossBase REAL NOT NULL DEFAULT 0.0")

                db.execSQL("ALTER TABLE vouchers ADD COLUMN paymentCurrency TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE vouchers ADD COLUMN exchangeRateToBase REAL NOT NULL DEFAULT 1.0")
                db.execSQL("ALTER TABLE vouchers ADD COLUMN foreignAmount REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE vouchers ADD COLUMN fxGainLossBase REAL NOT NULL DEFAULT 0.0")

                db.execSQL("ALTER TABLE expenses ADD COLUMN currencySymbol TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE expenses ADD COLUMN exchangeRateToBase REAL NOT NULL DEFAULT 1.0")
                db.execSQL("ALTER TABLE expenses ADD COLUMN foreignAmount REAL NOT NULL DEFAULT 0.0")

                db.execSQL("ALTER TABLE owner_drawings ADD COLUMN currencySymbol TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE owner_drawings ADD COLUMN exchangeRateToBase REAL NOT NULL DEFAULT 1.0")
                db.execSQL("ALTER TABLE owner_drawings ADD COLUMN foreignAmount REAL NOT NULL DEFAULT 0.0")
            }
        }

        private val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS journal_entries (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, activityId INTEGER NOT NULL, entryNumber TEXT NOT NULL, sourceType TEXT NOT NULL, sourceId INTEGER NOT NULL, referenceNumber TEXT NOT NULL, description TEXT NOT NULL, entryDate INTEGER NOT NULL, totalDebit REAL NOT NULL, totalCredit REAL NOT NULL, isReversed INTEGER NOT NULL DEFAULT 0, createdAt INTEGER NOT NULL)"
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_journal_entries_activityId_entryDate ON journal_entries(activityId, entryDate)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_journal_entries_activityId_sourceType_sourceId ON journal_entries(activityId, sourceType, sourceId)")

                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS journal_lines (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, activityId INTEGER NOT NULL, entryId INTEGER NOT NULL, accountCode TEXT NOT NULL, accountNameAr TEXT NOT NULL, debit REAL NOT NULL DEFAULT 0.0, credit REAL NOT NULL DEFAULT 0.0, lineMemo TEXT NOT NULL DEFAULT '')"
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_journal_lines_entryId ON journal_lines(entryId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_journal_lines_activityId_accountCode ON journal_lines(activityId, accountCode)")
            }
        }

        private val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE app_settings ADD COLUMN allowOutOfStockSale INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE app_settings ADD COLUMN driveAccountEmail TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE app_settings ADD COLUMN driveAutoBackupDaily INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE app_settings ADD COLUMN driveDeleteOldAfterUpload INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE app_settings ADD COLUMN driveFolderId TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE app_settings ADD COLUMN lastDriveBackupAt INTEGER")
                db.execSQL("ALTER TABLE app_settings ADD COLUMN lastDriveBackupStatus TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_10_11 = object : Migration(10, 11) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE app_settings ADD COLUMN costingMethod TEXT NOT NULL DEFAULT 'WAC'")
                db.execSQL("ALTER TABLE app_settings ADD COLUMN enforceSystemPrice INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE app_settings ADD COLUMN enableProfitMarginCheck INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE app_settings ADD COLUMN minProfitMarginPercent REAL NOT NULL DEFAULT 10.0")
                db.execSQL("ALTER TABLE app_settings ADD COLUMN goldenMaxDelayDays INTEGER NOT NULL DEFAULT 7")
                db.execSQL("ALTER TABLE app_settings ADD COLUMN delinquentMinDelayDays INTEGER NOT NULL DEFAULT 15")
                db.execSQL("ALTER TABLE app_settings ADD COLUMN stoppedInactiveDays INTEGER NOT NULL DEFAULT 60")
                db.execSQL("ALTER TABLE app_settings ADD COLUMN dueReminderDaysBefore INTEGER NOT NULL DEFAULT 3")

                db.execSQL("ALTER TABLE accounts ADD COLUMN manualBehaviorTier TEXT NOT NULL DEFAULT ''")

                db.execSQL("ALTER TABLE invoice_lines ADD COLUMN belowCostLoss REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE invoice_lines ADD COLUMN batchDeductions TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE invoice_lines ADD COLUMN batchNumberSnapshot TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE invoice_lines ADD COLUMN expiryDateSnapshot INTEGER")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS item_batches (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        activityId INTEGER NOT NULL,
                        itemId INTEGER NOT NULL,
                        batchNumber TEXT NOT NULL DEFAULT '',
                        expiryDate INTEGER,
                        unitCostBase REAL NOT NULL DEFAULT 0.0,
                        initialQtyBase REAL NOT NULL DEFAULT 0.0,
                        remainingQtyBase REAL NOT NULL DEFAULT 0.0,
                        receivedAt INTEGER NOT NULL DEFAULT 0,
                        purchaseInvoiceId INTEGER,
                        notes TEXT NOT NULL DEFAULT ''
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_item_batches_activityId_itemId ON item_batches(activityId, itemId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_item_batches_activityId_expiryDate ON item_batches(activityId, expiryDate)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_item_batches_purchaseInvoiceId ON item_batches(purchaseInvoiceId)")

                db.execSQL(
                    """
                    INSERT INTO item_batches (activityId, itemId, batchNumber, expiryDate, unitCostBase, initialQtyBase, remainingQtyBase, receivedAt, purchaseInvoiceId, notes)
                    SELECT activityId, id, CASE WHEN batchNumber != '' THEN batchNumber ELSE 'OPENING' END, expiryDate, purchasePrice, stockQuantity, stockQuantity, updatedAt, NULL, 'رصيد افتتاحي مرحّل'
                    FROM items
                    WHERE isService = 0 AND stockQuantity > 0.0001
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): TajerDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TajerDatabase::class.java,
                    "tajer_pro_offline.db"
                )
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3,
                        MIGRATION_3_4,
                        MIGRATION_4_5,
                        MIGRATION_5_6,
                        MIGRATION_6_7,
                        MIGRATION_7_8,
                        MIGRATION_8_9,
                        MIGRATION_9_10,
                        MIGRATION_10_11
                    )
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
