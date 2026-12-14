package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AccountEntity
import com.example.data.local.InvoiceLineEntity
import com.example.data.local.InvoiceType
import com.example.data.local.ItemEntity
import com.example.data.local.PartyType
import com.example.data.local.PaymentMethod
import com.example.data.local.TajerDatabase
import com.example.data.local.VoucherType
import com.example.data.repository.SettingsResetScope
import com.example.data.repository.TajerRepository
import com.example.domain.ActivityType
import com.example.util.DriveBackupFile
import com.example.util.DriveBackupSecurity
import com.example.util.GoogleDriveRestClient
import com.example.util.JsonBackupEngine
import com.example.util.TajerBackupCrypto
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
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
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class TajerDriveBackupTest {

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
        DriveBackupSecurity.cleanupAllStagingFiles(context)
        db.close()
    }

    @Test
    fun encryptedBackup_roundTripMultiActivity_wipesPassword_andWrongPasswordLeavesDbIntact() = runTest {
        val act1 = repo.createActivityAndActivate(
            businessName = "النشاط الأول",
            senderName = "الأول",
            currencySymbol = "ر.س",
            activityType = ActivityType.GROCERY,
            loadSampleData = false
        )
        val item1Id = repo.upsertItem(
            ItemEntity(activityId = act1, name = "سكر 5 كجم", purchasePrice = 18.0, sellingPrice = 25.0, stockQuantity = 20.0)
        )
        val cust1Id = repo.upsertAccount(
            AccountEntity(activityId = act1, partyType = PartyType.CUSTOMER, name = "خالد")
        )
        repo.postInvoice(
            activityId = act1,
            invoiceType = InvoiceType.SALE,
            accountId = cust1Id,
            accountNameSnapshot = "خالد",
            paymentMethod = PaymentMethod.CASH,
            discount = 0.0,
            vatAmount = 0.0,
            vatInclusive = true,
            paidAmount = 50.0,
            cashReceived = 50.0,
            isQuotation = false,
            isReturn = false,
            parentInvoiceId = null,
            notes = "",
            lines = listOf(
                InvoiceLineEntity(
                    activityId = act1,
                    invoiceId = 0L,
                    itemId = item1Id,
                    itemNameSnapshot = "سكر 5 كجم",
                    unitSnapshot = "قطعة",
                    conversionFactor = 1.0,
                    quantity = 2.0,
                    unitPrice = 25.0,
                    costAtSale = 18.0,
                    discount = 0.0,
                    lineTotal = 50.0,
                    isServiceSnapshot = false
                )
            )
        )

        val act2 = repo.createActivityAndActivate(
            businessName = "النشاط الثاني",
            senderName = "الثاني",
            currencySymbol = "$",
            activityType = ActivityType.PHARMACY,
            loadSampleData = false
        )
        val cust2Id = repo.upsertAccount(
            AccountEntity(activityId = act2, partyType = PartyType.CUSTOMER, name = "منى")
        )
        repo.postVoucher(
            activityId = act2,
            voucherType = VoucherType.RECEIPT,
            accountId = cust2Id,
            amount = 100.0,
            paymentChannel = PaymentMethod.CASH,
            notes = "دفعة مقدمة"
        )
        repo.updateSettings {
            it.copy(
                driveAccountEmail = "merchant@gmail.com",
                driveAutoBackupDaily = true,
                driveFolderId = "folder_1234567890"
            )
        }

        val plainFile = DriveBackupSecurity.resolveSafeStagingFile(context, "multi_act.json")
        val encFile = DriveBackupSecurity.resolveSafeStagingFile(context, "multi_act.tajerenc")
        val decFile = DriveBackupSecurity.resolveSafeStagingFile(context, "multi_act_dec.json")

        val exportedCount = JsonBackupEngine.exportBackupToFile(db, plainFile)
        assertTrue(exportedCount >= 6)

        val passwordChars = "TajerPass#2026".toCharArray()
        TajerBackupCrypto.encryptFile(plainFile, encFile, passwordChars)
        assertTrue(passwordChars.all { it == '\u0000' })
        assertTrue(TajerBackupCrypto.isEncryptedBackupFile(encFile))
        assertFalse(encFile.readText().contains("سكر 5 كجم"))

        // Wrong password must throw SecurityException and never corrupt the live DB
        var wrongPasswordThrew = false
        try {
            TajerBackupCrypto.decryptFile(encFile, decFile, "WrongPass123".toCharArray())
        } catch (_: SecurityException) {
            wrongPasswordThrew = true
        }
        assertTrue(wrongPasswordThrew)
        assertEquals(2, db.settingsDao().getAllActivitiesOnce().size)

        // Wipe DB completely, then decrypt + restore
        db.clearAllTables()
        assertEquals(0, db.settingsDao().getAllActivitiesOnce().size)

        TajerBackupCrypto.decryptFile(encFile, decFile, "TajerPass#2026".toCharArray())
        val restoredCount = JsonBackupEngine.restoreBackupFromFile(db, decFile)
        assertTrue(restoredCount >= 6)

        val restoredActivities = db.settingsDao().getAllActivitiesOnce()
        assertEquals(2, restoredActivities.size)
        assertEquals(1, db.itemDao().getAllItemsForActivity(act1).size)
        assertEquals(1, db.invoiceDao().getAllInvoicesForActivity(act1).size)
        assertEquals(1, db.invoiceDao().getAllVouchersForActivity(act2).size)
        assertFalse(db.journalDao().getAllJournalEntries(act1).isEmpty())
    }

    @Test
    fun driveSecurity_validatesIds_sanitizesNames_confinesStaging_andRequiresVerifiedUpload() {
        assertTrue(DriveBackupSecurity.isValidDriveFileId("1AbCdEfGhIjKlMnOpQrStUvWxYz_09-123"))
        assertFalse(DriveBackupSecurity.isValidDriveFileId("../etc/passwd"))
        assertFalse(DriveBackupSecurity.isValidDriveFileId("abc/def"))
        assertFalse(DriveBackupSecurity.isValidDriveFileId("short"))

        assertTrue(DriveBackupSecurity.isValidAccountEmail("owner@gmail.com"))
        assertFalse(DriveBackupSecurity.isValidAccountEmail("not-an-email"))

        val sanitized = DriveBackupSecurity.sanitizeBackupFileName("../../evil<script>.json", encrypted = false)
        assertFalse(sanitized.contains(".."))
        assertFalse(sanitized.contains("/"))
        assertTrue(sanitized.endsWith(".json"))

        val stagingFile = DriveBackupSecurity.resolveSafeStagingFile(context, "../../attack.tajerenc")
        val stagingRoot = DriveBackupSecurity.getStagingDirectory(context).canonicalFile
        assertTrue(stagingFile.canonicalPath.startsWith(stagingRoot.path + File.separator))
        assertTrue(stagingFile.name.endsWith(".tajerenc"))

        assertFalse(
            DriveBackupSecurity.verifyUploadedBackup(
                DriveBackupFile("1234567890abcdef", "ok.json", 0L, 100L, "application/json", false)
            )
        )
        assertFalse(
            DriveBackupSecurity.verifyUploadedBackup(
                DriveBackupFile("bad/id", "ok.json", 512L, 100L, "application/json", false)
            )
        )
        assertTrue(
            DriveBackupSecurity.verifyUploadedBackup(
                DriveBackupFile("1234567890abcdef", "ok.json", 512L, 100L, "application/json", false)
            )
        )
    }

    @Test
    fun googleDriveRestClient_folderCreation_verifiedUpload_andSafePruning() = runTest {
        val deletedIds = mutableListOf<String>()
        val mockClient = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val req = chain.request()
                val url = req.url.toString()
                val method = req.method
                val jsonType = "application/json; charset=utf-8".toMediaType()

                val (code, bodyStr) = when {
                    method == "GET" && url.contains("files?") && url.contains("TajerPro_Backups") -> {
                        200 to """{"files":[]}"""
                    }
                    method == "POST" && url.contains("/drive/v3/files") && !url.contains("/upload/") -> {
                        200 to """{"id":"folder_app_99887766","name":"TajerPro_Backups"}"""
                    }
                    method == "POST" && url.contains("/upload/drive/v3/files") -> {
                        200 to """{"id":"new_backup_file_11223344","name":"tajer_drive_20261208.json","size":"2048","createdTime":"2026-12-08T10:00:00Z","mimeType":"application/json"}"""
                    }
                    method == "GET" && url.contains("files?") && (url.contains("in%20parents") || url.contains("in+parents")) -> {
                        200 to """{"files":[
                            {"id":"new_backup_file_11223344","name":"tajer_drive_20261208.json","size":"2048","createdTime":"2026-12-08T10:00:00Z","mimeType":"application/json"},
                            {"id":"old_backup_file_00001111","name":"tajer_drive_20261207.json","size":"1900","createdTime":"2026-12-07T10:00:00Z","mimeType":"application/json"},
                            {"id":"old_backup_file_00002222","name":"tajer_drive_20261206.tajerenc","size":"1800","createdTime":"2026-12-06T10:00:00Z","mimeType":"application/octet-stream"}
                        ]}"""
                    }
                    method == "GET" && url.contains("/files/new_backup_file_11223344") && url.contains("alt=media") -> {
                        200 to """{"app":"تاجر برو","version":6,"activities":[]}"""
                    }
                    method == "DELETE" && url.contains("/files/") -> {
                        deletedIds.add(url.substringAfterLast("/files/"))
                        204 to ""
                    }
                    else -> 404 to "{}"
                }

                Response.Builder()
                    .request(req)
                    .protocol(Protocol.HTTP_1_1)
                    .code(code)
                    .message("OK")
                    .body(bodyStr.toResponseBody(jsonType))
                    .build()
            }
            .build()

        val client = GoogleDriveRestClient(mockClient)
        val folderId = client.findOrCreateAppFolder("ram_token_abc")
        assertEquals("folder_app_99887766", folderId)

        val localStaging = DriveBackupSecurity.resolveSafeStagingFile(context, "upload_test.json")
        localStaging.writeText("""{"app":"تاجر برو","version":6,"activities":[]}""", Charsets.UTF_8)

        val uploaded = client.uploadBackupFile(
            accessToken = "ram_token_abc",
            folderId = folderId,
            localFile = localStaging,
            targetFileName = "tajer_drive_20261208.json",
            isEncrypted = false
        )
        assertEquals("new_backup_file_11223344", uploaded.id)
        assertEquals(2048L, uploaded.sizeBytes)

        // Pruning with unverified 0-byte upload must delete NOTHING
        val zeroPruned = client.pruneOldBackupsAfterVerifiedUpload(
            accessToken = "ram_token_abc",
            folderId = folderId,
            newlyUploaded = uploaded.copy(sizeBytes = 0L)
        )
        assertEquals(0, zeroPruned)
        assertTrue(deletedIds.isEmpty())

        // Pruning with verified upload deletes ONLY the 2 older backups
        val prunedCount = client.pruneOldBackupsAfterVerifiedUpload(
            accessToken = "ram_token_abc",
            folderId = folderId,
            newlyUploaded = uploaded
        )
        assertEquals(2, prunedCount)
        assertEquals(listOf("old_backup_file_00001111", "old_backup_file_00002222"), deletedIds)
        assertFalse(deletedIds.contains("new_backup_file_11223344"))

        // Download test
        val downloadDest = DriveBackupSecurity.resolveSafeStagingFile(context, "dl_test.json")
        client.downloadBackupFile("ram_token_abc", "new_backup_file_11223344", downloadDest)
        assertTrue(downloadDest.exists() && downloadDest.readText().contains("تاجر برو"))

        // Malformed fileId rejected before network
        var badIdRejected = false
        try {
            client.deleteBackupFile("ram_token_abc", "../bad_id")
        } catch (_: IllegalArgumentException) {
            badIdRejected = true
        }
        assertTrue(badIdRejected)
    }

    @Test
    fun resetAllSettings_preservesDriveLastTimestampAndLocalBackupPreservesDriveLink() = runTest {
        val actId = repo.createActivityAndActivate(
            businessName = "متجر النور",
            senderName = "النور",
            currencySymbol = "ر.س",
            activityType = ActivityType.GENERAL,
            loadSampleData = false
        )
        repo.updateSettings {
            it.copy(
                driveAccountEmail = "backup@gmail.com",
                driveAutoBackupDaily = true,
                driveFolderId = "folder_99887766",
                lastDriveBackupAt = 1_700_000_000_000L
            )
        }

        val staging = DriveBackupSecurity.resolveSafeStagingFile(context, "portable.json")
        JsonBackupEngine.exportBackupToFile(db, staging)
        JsonBackupEngine.restoreBackupFromFile(db, staging)

        val afterRestore = db.settingsDao().getSettingsOnce()!!
        assertEquals("backup@gmail.com", afterRestore.driveAccountEmail)
        assertTrue(afterRestore.driveAutoBackupDaily)
        assertEquals("folder_99887766", afterRestore.driveFolderId)

        repo.resetSettingsOnly(actId, SettingsResetScope.ALL_SETTINGS)
        val afterReset = db.settingsDao().getSettingsOnce()!!
        assertNotNull(afterReset.lastDriveBackupAt)
    }
}
