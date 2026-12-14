package com.example.util

import android.content.Context
import java.io.File

/**
 * Security & privacy guardrails for Personal Google Drive Backup:
 * - Strictly restricts OAuth access to `drive.file` (app-created folder & backup files only).
 * - Validates Drive fileIds and sanitizes filenames against path traversal / injection.
 * - Confines all download / decrypt / upload staging temp files inside `cacheDir/drive_backup_staging`.
 * - Enforces upload verification (`id` valid + `sizeBytes > 0`) before any old-backup pruning.
 */
object DriveBackupSecurity {

    const val DRIVE_FILE_SCOPE_URI = "https://www.googleapis.com/auth/drive.file"
    const val OAUTH_SCOPE_STRING = "oauth2:https://www.googleapis.com/auth/drive.file"
    const val APP_BACKUP_FOLDER_NAME = "TajerPro_Backups"
    const val STAGING_DIR_NAME = "drive_backup_staging"
    const val ENCRYPTED_EXTENSION = ".tajerenc"
    const val JSON_EXTENSION = ".json"
    const val APP_PACKAGE_ID = "com.aistudio.tajerpro.qmxkrt"
    const val CLOUD_PROJECT_NUMBER = "136386484359"
    const val DEBUG_CERT_SHA1 = "8B:9B:55:D8:74:BF:BD:B0:81:C1:13:B9:DB:BC:E2:97:B2:91:63:B7"

    private val DRIVE_ID_REGEX = Regex("^[A-Za-z0-9_-]{8,128}$")
    private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,64}$")
    private val SAFE_NAME_CHARS = Regex("[^A-Za-z0-9._\\-\\u0600-\\u06FF ]")

    fun isValidDriveFileId(fileId: String): Boolean =
        fileId.isNotBlank() && DRIVE_ID_REGEX.matches(fileId.trim())

    fun isValidAccountEmail(email: String): Boolean =
        email.isNotBlank() && email.length <= 254 && EMAIL_REGEX.matches(email.trim())

    fun sanitizeBackupFileName(rawName: String, encrypted: Boolean = false): String {
        val baseOnly = rawName
            .substringAfterLast('/')
            .substringAfterLast('\\')
            .replace("..", "_")
            .replace(SAFE_NAME_CHARS, "_")
            .trim()
            .take(96)

        val expectedExt = if (encrypted) ENCRYPTED_EXTENSION else JSON_EXTENSION
        val stem = baseOnly
            .removeSuffix(ENCRYPTED_EXTENSION)
            .removeSuffix(JSON_EXTENSION)
            .trim('.', ' ', '_')
            .ifBlank { "tajer_backup_${System.currentTimeMillis()}" }

        return "$stem$expectedExt"
    }

    fun getStagingDirectory(context: Context): File =
        getStagingDirectoryFromCacheRoot(context.cacheDir)

    fun getStagingDirectoryFromCacheRoot(cacheRoot: File): File =
        File(cacheRoot, STAGING_DIR_NAME).apply {
            if (!exists()) mkdirs()
        }

    fun resolveSafeStagingFile(context: Context, rawFileName: String): File =
        resolveSafeStagingFileFromRoot(getStagingDirectory(context), rawFileName)

    fun resolveSafeStagingFileFromRoot(stagingDir: File, rawFileName: String): File {
        if (!stagingDir.exists()) stagingDir.mkdirs()
        val isEncrypted = rawFileName.endsWith(ENCRYPTED_EXTENSION, ignoreCase = true)
        val safeName = sanitizeBackupFileName(rawFileName, encrypted = isEncrypted)
        val baseCanonical = stagingDir.canonicalFile
        val resolved = File(baseCanonical, safeName).canonicalFile
        require(resolved.path.startsWith(baseCanonical.path + File.separator)) {
            "مسار ملف التخزين المؤقت غير آمن"
        }
        return resolved
    }

    fun cleanupStagingFile(file: File?) {
        if (file == null) return
        runCatching {
            if (file.exists() && file.isFile) {
                file.delete()
            }
        }
    }

    fun cleanupAllStagingFiles(context: Context) {
        runCatching {
            val dir = File(context.cacheDir, STAGING_DIR_NAME)
            if (dir.exists() && dir.isDirectory) {
                dir.listFiles()?.forEach { child ->
                    if (child.isFile) child.delete()
                }
            }
        }
    }

    fun verifyUploadedBackup(uploaded: DriveBackupFile?): Boolean {
        if (uploaded == null) return false
        return isValidDriveFileId(uploaded.id) && uploaded.sizeBytes > 0L
    }
}
