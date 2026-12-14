package com.example.util

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.data.local.TajerDatabase
import com.example.domain.MoneyMath
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * Daily automatic Google Drive backup worker.
 * - Runs only when user has enabled daily auto-upload AND linked a valid personal Google account.
 * - Uses RAM-only ephemeral access token via GoogleDriveAuthManager.
 * - Cleans staging temp files inside cacheDir/drive_backup_staging in finally {}.
 * - Optionally prunes older Drive backups ONLY after verified upload success (`id` valid + `sizeBytes > 0`).
 */
class DriveDailyBackupWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val db = TajerDatabase.getInstance(applicationContext)
        val settings = db.settingsDao().getSettingsOnce() ?: return Result.success()
        val email = settings.driveAccountEmail.trim()
        if (!settings.driveAutoBackupDaily || !DriveBackupSecurity.isValidAccountEmail(email)) {
            return Result.success()
        }

        val restClient = GoogleDriveRestClient()
        var stagingFile: File? = null

        return try {
            val stamp = MoneyMath.formatDateCompact(System.currentTimeMillis())
            val targetName = DriveBackupSecurity.sanitizeBackupFileName("tajer_auto_$stamp", encrypted = false)
            stagingFile = DriveBackupSecurity.resolveSafeStagingFile(applicationContext, targetName)

            val recordsCount = JsonBackupEngine.exportBackupToFile(db, stagingFile)

            val (uploaded, folderId, prunedCount) = executeWithFreshTokenRetry(email) { token ->
                val resolvedFolder = restClient.findOrCreateAppFolder(token, settings.driveFolderId)
                val up = restClient.uploadBackupFile(
                    accessToken = token,
                    folderId = resolvedFolder,
                    localFile = stagingFile,
                    targetFileName = targetName,
                    isEncrypted = false
                )
                val pruned = if (settings.driveDeleteOldAfterUpload && DriveBackupSecurity.verifyUploadedBackup(up)) {
                    restClient.pruneOldBackupsAfterVerifiedUpload(token, resolvedFolder, up)
                } else 0
                Triple(up, resolvedFolder, pruned)
            }

            val latestSettings = db.settingsDao().getSettingsOnce() ?: settings
            val statusMsg = if (prunedCount > 0) {
                "تم الرفع اليومي التلقائي ($recordsCount سجل) وحذف $prunedCount نسخة أقدم"
            } else {
                "تم الرفع اليومي التلقائي بنجاح ($recordsCount سجل)"
            }
            db.settingsDao().upsertSettings(
                latestSettings.copy(
                    driveFolderId = folderId,
                    lastBackupAt = System.currentTimeMillis(),
                    lastDriveBackupAt = uploaded.createdTimeMillis.takeIf { it > 0L } ?: System.currentTimeMillis(),
                    lastDriveBackupStatus = statusMsg
                )
            )
            Result.success()
        } catch (_: DriveConsentRequiredException) {
            val latestSettings = db.settingsDao().getSettingsOnce() ?: settings
            db.settingsDao().upsertSettings(
                latestSettings.copy(
                    lastDriveBackupStatus = "يرجى فتح النسخ الاحتياطي لتجديد موافقة Google Drive"
                )
            )
            Result.failure()
        } catch (_: DriveAuthorizationResolutionRequiredException) {
            val latestSettings = db.settingsDao().getSettingsOnce() ?: settings
            db.settingsDao().upsertSettings(
                latestSettings.copy(
                    lastDriveBackupStatus = "يرجى فتح النسخ الاحتياطي لتجديد موافقة Google Drive"
                )
            )
            Result.failure()
        } catch (e: Exception) {
            val latestSettings = db.settingsDao().getSettingsOnce() ?: settings
            db.settingsDao().upsertSettings(
                latestSettings.copy(
                    lastDriveBackupStatus = "تعذر الرفع التلقائي: ${e.message ?: "خطأ في الاتصال"}"
                )
            )
            if (runAttemptCount < 2) Result.retry() else Result.failure()
        } finally {
            DriveBackupSecurity.cleanupStagingFile(stagingFile)
        }
    }

    private suspend fun <T> executeWithFreshTokenRetry(
        email: String,
        block: suspend (token: String) -> T
    ): T {
        val firstToken = GoogleDriveAuthManager.getAccessToken(applicationContext, email, forceRefresh = false)
        return try {
            block(firstToken)
        } catch (_: DriveUnauthorizedException) {
            val refreshed = GoogleDriveAuthManager.getAccessToken(applicationContext, email, forceRefresh = true)
            block(refreshed)
        }
    }
}

object DriveBackupScheduler {
    private const val UNIQUE_WORK_NAME = "tajer_pro_daily_drive_backup"

    fun syncDailyWork(
        context: Context,
        enabled: Boolean,
        accountEmail: String
    ) {
        val workManager = WorkManager.getInstance(context.applicationContext)
        if (!enabled || !DriveBackupSecurity.isValidAccountEmail(accountEmail)) {
            workManager.cancelUniqueWork(UNIQUE_WORK_NAME)
            return
        }
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .setRequiresBatteryNotLow(true)
            .build()

        val request = PeriodicWorkRequestBuilder<DriveDailyBackupWorker>(24, TimeUnit.HOURS)
            .setConstraints(constraints)
            .build()

        workManager.enqueueUniquePeriodicWork(
            UNIQUE_WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }
}
