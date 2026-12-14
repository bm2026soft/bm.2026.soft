package com.example.util

import android.accounts.Account
import android.accounts.AccountManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.google.android.gms.auth.GoogleAuthUtil
import com.google.android.gms.auth.UserRecoverableAuthException
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.AuthorizationResult
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.CommonStatusCodes
import com.google.android.gms.common.api.Scope
import com.google.android.gms.tasks.Task
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

data class DriveBackupFile(
    val id: String,
    val name: String,
    val sizeBytes: Long,
    val createdTimeMillis: Long,
    val mimeType: String,
    val isEncrypted: Boolean
)

open class DriveAuthException(
    message: String,
    val technicalCode: String = "",
    cause: Throwable? = null
) : Exception(message, cause)

class DriveConsentRequiredException(
    val consentIntent: Intent,
    message: String = "مطلوب الموافقة على صلاحية مجلد النسخ الاحتياطي في Google Drive"
) : DriveAuthException(message, "CONSENT_INTENT")

class DriveAuthorizationResolutionRequiredException(
    val pendingIntent: PendingIntent,
    message: String = "يرجى إتمام اختيار حساب Google ومنح صلاحية مجلد النسخ الاحتياطي"
) : DriveAuthException(message, "AUTH_RESOLUTION_PENDING_INTENT")

class DriveUnauthorizedException(
    message: String = "انتهت صلاحية الجلسة المؤقتة"
) : IOException(message)

/**
 * Ephemeral in-memory Google Drive OAuth manager.
 * - Primary flow uses Google Play Services `Identity.getAuthorizationClient` (account chooser + OAuth consent).
 * - Fallback uses Android System Account Picker + `GoogleAuthUtil.getToken`.
 * - Strictly requests `https://www.googleapis.com/auth/drive.file` (app folder & app-created files only).
 * - Holds short-lived OAuth tokens strictly in volatile RAM fields; ZERO disk/Room/SharedPreferences storage.
 * - Clears and revokes token cleanly on disconnect.
 */
object GoogleDriveAuthManager {

    private const val ACCOUNT_TYPE_GOOGLE = "com.google"
    private const val TOKEN_TTL_MS = 45L * 60L * 1000L

    @Volatile
    private var memAccessToken: String? = null

    @Volatile
    private var memAccountEmail: String? = null

    @Volatile
    private var memExpiresAtMillis: Long = 0L

    @Suppress("DEPRECATION")
    fun buildSystemAccountPickerIntent(): Intent =
        AccountManager.newChooseAccountIntent(
            null,
            null,
            arrayOf(ACCOUNT_TYPE_GOOGLE),
            null,
            null,
            null,
            null
        )

    fun invalidateMemoryToken() {
        memAccessToken = null
        memExpiresAtMillis = 0L
    }

    private suspend fun <T> Task<T>.awaitResult(): T = suspendCancellableCoroutine { cont ->
        addOnSuccessListener { result ->
            if (cont.isActive) cont.resume(result)
        }
        addOnFailureListener { exc ->
            if (cont.isActive) cont.resumeWithException(exc)
        }
        addOnCanceledListener {
            if (cont.isActive) cont.cancel()
        }
    }

    private fun buildDriveAuthorizationRequest(preferredEmail: String? = null): AuthorizationRequest {
        val builder = AuthorizationRequest.builder()
            .setRequestedScopes(listOf(Scope(DriveBackupSecurity.DRIVE_FILE_SCOPE_URI)))
        val clean = preferredEmail?.trim().orEmpty()
        if (DriveBackupSecurity.isValidAccountEmail(clean)) {
            builder.setAccount(Account(clean, ACCOUNT_TYPE_GOOGLE))
        }
        return builder.build()
    }

    private fun mapApiException(e: ApiException): DriveAuthException {
        val code = e.statusCode
        val msg = when (code) {
            CommonStatusCodes.DEVELOPER_ERROR ->
                "رفضت خدمات Google ربط الحساب (DEVELOPER_ERROR / رمز 10). تأكد من تسجيل معرف حزمة التطبيق وبصمة SHA-1 لعميل Android OAuth في Google Cloud، أو استخدم الطريقة البديلة."
            CommonStatusCodes.NETWORK_ERROR ->
                "تعذر الاتصال بخوادم Google. تحقق من اتصال الإنترنت وحاول مرة أخرى."
            CommonStatusCodes.SIGN_IN_REQUIRED ->
                "يلزم تسجيل الدخول إلى حساب Google على الجهاز أولاً ثم إعادة المحاولة."
            CommonStatusCodes.INVALID_ACCOUNT ->
                "حساب Google المحدد غير صالح أو غير مفعّل على الجهاز."
            CommonStatusCodes.CANCELED, 12501 ->
                "تم إلغاء عملية تسجيل الدخول إلى Google Drive."
            CommonStatusCodes.API_NOT_CONNECTED, CommonStatusCodes.SERVICE_VERSION_UPDATE_REQUIRED ->
                "خدمات Google Play غير متوفرة أو تحتاج إلى تحديث على هذا الجهاز."
            12500 ->
                "تعذر إتمام تسجيل الدخول في Google (خطأ 12500). تأكد من تهيئة شاشة موافقة OAuth في Google Cloud وإضافة حسابك ضمن المستخدمين المصرّح لهم إذا كان التطبيق قيد الاختبار."
            else ->
                "تعذر تفويض Google Drive (رمز الحالة $code): ${e.message ?: "خطأ غير معروف"}"
        }
        return DriveAuthException(msg, "GMS_$code", e)
    }

    private fun mapGenericAuthError(e: Exception): DriveAuthException {
        val raw = e.message.orEmpty()
        val msg = when {
            raw.contains("UNREGISTERED_ON_API_CONSOLE", ignoreCase = true) ->
                "التطبيق غير مسجل بعد ببصمة SHA-1 في Google Cloud Console لهذا المشروع."
            raw.contains("BadAuthentication", ignoreCase = true) ->
                "بيانات المصادقة لحساب Google منتهية؛ يرجى تسجيل الدخول في الحساب من إعدادات الجهاز."
            raw.contains("NetworkError", ignoreCase = true) ->
                "تعذر الاتصال بخوادم Google؛ تحقق من اتصال الإنترنت."
            raw.contains("Unknown", ignoreCase = true) ->
                "تعذر الحصول على موافقة Google Drive عبر الطريقة التقليدية؛ جرّب زر الربط المباشر أو تحقق من خدمات Google Play."
            else -> raw.ifBlank { "تعذر الحصول على رمز الوصول المؤقت من Google" }
        }
        return DriveAuthException(msg, "AUTH_${e.javaClass.simpleName}", e)
    }

    /**
     * Primary modern OAuth flow via Play Services `Identity.getAuthorizationClient`.
     * Throws [DriveAuthorizationResolutionRequiredException] when user must approve/choose account via UI.
     */
    suspend fun authorizeInteractive(
        context: Context,
        preferredEmail: String? = null,
        httpClient: OkHttpClient = GoogleDriveRestClient.defaultHttpClient()
    ): Pair<String, String> = withContext(Dispatchers.IO) {
        val appCtx = context.applicationContext
        val request = buildDriveAuthorizationRequest(preferredEmail)
        val authResult: AuthorizationResult = try {
            Identity.getAuthorizationClient(appCtx)
                .authorize(request)
                .awaitResult()
        } catch (apiEx: ApiException) {
            throw mapApiException(apiEx)
        } catch (e: Exception) {
            throw mapGenericAuthError(e)
        }

        if (authResult.hasResolution()) {
            val pending = authResult.pendingIntent
                ?: throw DriveAuthException("تعذر فتح نافذة موافقة Google Drive", "NULL_PENDING_INTENT")
            throw DriveAuthorizationResolutionRequiredException(pending)
        }

        val token = authResult.accessToken?.takeIf { it.isNotBlank() }
            ?: throw DriveAuthException("لم يتم استلام رمز الوصول من Google", "EMPTY_TOKEN")

        val resolvedEmail = resolveEmailFromResultOrApi(authResult, token, preferredEmail, httpClient)
        memAccessToken = token
        memAccountEmail = resolvedEmail
        memExpiresAtMillis = System.currentTimeMillis() + TOKEN_TTL_MS
        resolvedEmail to token
    }

    /**
     * Completes interactive authorization after `StartIntentSenderForResult()` returns `RESULT_OK`.
     */
    suspend fun completeAuthorizationFromIntent(
        context: Context,
        data: Intent?,
        httpClient: OkHttpClient = GoogleDriveRestClient.defaultHttpClient()
    ): Pair<String, String> = withContext(Dispatchers.IO) {
        if (data == null) {
            throw DriveAuthException("تم إلغاء نافذة تسجيل الدخول إلى Google Drive", "CANCELED_EMPTY_INTENT")
        }
        val appCtx = context.applicationContext
        val authResult = try {
            Identity.getAuthorizationClient(appCtx).getAuthorizationResultFromIntent(data)
        } catch (apiEx: ApiException) {
            throw mapApiException(apiEx)
        } catch (e: Exception) {
            throw mapGenericAuthError(e)
        }

        val token = authResult.accessToken?.takeIf { it.isNotBlank() }
            ?: throw DriveAuthException("لم يمنح Google رمز الوصول بعد الموافقة", "EMPTY_TOKEN_AFTER_INTENT")

        val resolvedEmail = resolveEmailFromResultOrApi(authResult, token, null, httpClient)
        memAccessToken = token
        memAccountEmail = resolvedEmail
        memExpiresAtMillis = System.currentTimeMillis() + TOKEN_TTL_MS
        resolvedEmail to token
    }

    private suspend fun resolveEmailFromResultOrApi(
        authResult: AuthorizationResult,
        accessToken: String,
        fallbackEmail: String?,
        httpClient: OkHttpClient
    ): String {
        val fromGsa = runCatching { authResult.toGoogleSignInAccount()?.email?.trim() }.getOrNull().orEmpty()
        if (DriveBackupSecurity.isValidAccountEmail(fromGsa)) return fromGsa

        val fromDriveAbout = runCatching {
            GoogleDriveRestClient(httpClient).fetchAuthenticatedUserEmail(accessToken)
        }.getOrNull().orEmpty()
        if (DriveBackupSecurity.isValidAccountEmail(fromDriveAbout)) return fromDriveAbout

        val cleanFallback = fallbackEmail?.trim().orEmpty()
        if (DriveBackupSecurity.isValidAccountEmail(cleanFallback)) return cleanFallback

        throw DriveAuthException(
            "تم منح الصلاحية ولكن تعذر قراءة البريد الإلكتروني للحساب؛ تأكد من تفعيل Google Drive API في المشروع.",
            "EMAIL_UNRESOLVED"
        )
    }

    suspend fun getAccessToken(
        context: Context,
        accountEmail: String,
        forceRefresh: Boolean = false
    ): String = withContext(Dispatchers.IO) {
        val cleanEmail = accountEmail.trim()
        require(DriveBackupSecurity.isValidAccountEmail(cleanEmail)) {
            "يرجى اختيار حساب Google صالح أولاً"
        }

        val now = System.currentTimeMillis()
        val cached = memAccessToken
        if (!forceRefresh && cached != null && memAccountEmail.equals(cleanEmail, ignoreCase = true) && now < memExpiresAtMillis) {
            return@withContext cached
        }

        if (forceRefresh && cached != null) {
            runCatching { GoogleAuthUtil.clearToken(context.applicationContext, cached) }
            invalidateMemoryToken()
        }

        val appCtx = context.applicationContext

        // 1) Try modern AuthorizationClient silently / with resolution first
        val modernAttempt = runCatching {
            Identity.getAuthorizationClient(appCtx)
                .authorize(buildDriveAuthorizationRequest(cleanEmail))
                .awaitResult()
        }
        modernAttempt.getOrNull()?.let { res ->
            if (!res.hasResolution() && !res.accessToken.isNullOrBlank()) {
                val tok = res.accessToken!!
                memAccessToken = tok
                memAccountEmail = cleanEmail
                memExpiresAtMillis = System.currentTimeMillis() + TOKEN_TTL_MS
                return@withContext tok
            }
            if (res.hasResolution() && res.pendingIntent != null) {
                throw DriveAuthorizationResolutionRequiredException(res.pendingIntent!!)
            }
        }

        // 2) Fallback to GoogleAuthUtil.getToken for older Play Services or account-picker flows
        val account = Account(cleanEmail, ACCOUNT_TYPE_GOOGLE)
        val token = try {
            GoogleAuthUtil.getToken(
                appCtx,
                account,
                DriveBackupSecurity.OAUTH_SCOPE_STRING
            )
        } catch (recoverable: UserRecoverableAuthException) {
            val intent = recoverable.intent
                ?: throw DriveAuthException("تعذر فتح شاشة الموافقة لحساب Google", "CONSENT_NULL", recoverable)
            throw DriveConsentRequiredException(intent)
        } catch (e: Exception) {
            val modernErr = modernAttempt.exceptionOrNull()
            if (modernErr is ApiException) {
                throw mapApiException(modernErr)
            }
            throw mapGenericAuthError(e)
        }

        memAccessToken = token
        memAccountEmail = cleanEmail
        memExpiresAtMillis = System.currentTimeMillis() + TOKEN_TTL_MS
        token
    }

    suspend fun revokeAndDisconnect(
        context: Context,
        accountEmail: String? = null,
        httpClient: OkHttpClient = GoogleDriveRestClient.defaultHttpClient()
    ) = withContext(Dispatchers.IO) {
        var tokenToRevoke = memAccessToken
        invalidateMemoryToken()
        memAccountEmail = null

        val targetEmail = accountEmail?.trim().orEmpty()
        if (tokenToRevoke.isNullOrBlank() && DriveBackupSecurity.isValidAccountEmail(targetEmail)) {
            tokenToRevoke = runCatching {
                GoogleAuthUtil.getToken(
                    context.applicationContext,
                    Account(targetEmail, ACCOUNT_TYPE_GOOGLE),
                    DriveBackupSecurity.OAUTH_SCOPE_STRING
                )
            }.getOrNull()
        }

        if (!tokenToRevoke.isNullOrBlank()) {
            runCatching { GoogleAuthUtil.clearToken(context.applicationContext, tokenToRevoke) }
            runCatching {
                val formBody = FormBody.Builder()
                    .add("token", tokenToRevoke)
                    .build()
                val req = Request.Builder()
                    .url("https://oauth2.googleapis.com/revoke")
                    .post(formBody)
                    .build()
                httpClient.newCall(req).execute().use { /* ignore status; token already wiped locally */ }
            }
        }
    }
}

/**
 * REST client for Google Drive API v3 strictly scoped to `drive.file`.
 * Accepts a pluggable OkHttpClient so unit tests can inject mock responses seamlessly.
 */
class GoogleDriveRestClient(
    private val httpClient: OkHttpClient = defaultHttpClient()
) {

    companion object {
        private const val DRIVE_ABOUT_ENDPOINT = "https://www.googleapis.com/drive/v3/about"
        private const val DRIVE_FILES_ENDPOINT = "https://www.googleapis.com/drive/v3/files"
        private const val DRIVE_UPLOAD_ENDPOINT = "https://www.googleapis.com/upload/drive/v3/files"
        private const val FOLDER_MIME_TYPE = "application/vnd.google-apps.folder"
        private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
        private val OCTET_MEDIA_TYPE = "application/octet-stream".toMediaType()

        fun defaultHttpClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(25, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(90, TimeUnit.SECONDS)
            .build()

        internal fun parseIsoUtcMillis(raw: String?): Long {
            if (raw.isNullOrBlank()) return 0L
            val normalized = raw.substringBefore('.').removeSuffix("Z")
            return runCatching {
                val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
                sdf.timeZone = TimeZone.getTimeZone("UTC")
                sdf.parse(normalized)?.time ?: 0L
            }.getOrDefault(0L)
        }

        private fun parseDriveErrorDetail(code: Int, rawBody: String): String {
            val apiMsg = runCatching {
                val err = JSONObject(rawBody).optJSONObject("error")
                val reason = err?.optJSONArray("errors")?.optJSONObject(0)?.optString("reason").orEmpty()
                val msg = err?.optString("message").orEmpty()
                when {
                    reason.equals("accessNotConfigured", ignoreCase = true) ||
                        msg.contains("Drive API has not been used", ignoreCase = true) ->
                        "خدمة Google Drive API غير مفعّلة في مشروع Google Cloud (#136386484359)"
                    code == 403 && msg.isNotBlank() -> "رفض Google Drive الطلب (403): $msg"
                    msg.isNotBlank() -> "($code) $msg"
                    else -> "($code)"
                }
            }.getOrDefault("($code)")
            return apiMsg
        }
    }

    suspend fun fetchAuthenticatedUserEmail(accessToken: String): String = withContext(Dispatchers.IO) {
        val aboutUrl = DRIVE_ABOUT_ENDPOINT.toHttpUrl().newBuilder()
            .addQueryParameter("fields", "user(emailAddress,displayName)")
            .build()
        val req = Request.Builder()
            .url(aboutUrl)
            .header("Authorization", "Bearer $accessToken")
            .get()
            .build()
        httpClient.newCall(req).execute().use { res ->
            if (res.code == 401) throw DriveUnauthorizedException()
            val bodyStr = res.body?.string().orEmpty()
            if (!res.isSuccessful) {
                throw IOException("تعذر التحقق من حساب Google Drive ${parseDriveErrorDetail(res.code, bodyStr)}")
            }
            val email = JSONObject(bodyStr).optJSONObject("user")?.optString("emailAddress").orEmpty().trim()
            if (!DriveBackupSecurity.isValidAccountEmail(email)) {
                throw IOException("لم يُرجع Google Drive عنوان البريد الإلكتروني للحساب")
            }
            email
        }
    }

    suspend fun findOrCreateAppFolder(
        accessToken: String,
        knownFolderId: String = ""
    ): String = withContext(Dispatchers.IO) {
        val cleanKnown = knownFolderId.trim()
        if (DriveBackupSecurity.isValidDriveFileId(cleanKnown)) {
            val checkUrl = "$DRIVE_FILES_ENDPOINT/$cleanKnown".toHttpUrl().newBuilder()
                .addQueryParameter("fields", "id,name,mimeType,trashed")
                .build()
            val req = Request.Builder()
                .url(checkUrl)
                .header("Authorization", "Bearer $accessToken")
                .get()
                .build()
            val validExisting = httpClient.newCall(req).execute().use { res ->
                if (res.code == 401) throw DriveUnauthorizedException()
                if (res.isSuccessful) {
                    val obj = JSONObject(res.body?.string().orEmpty())
                    val isFolder = obj.optString("mimeType") == FOLDER_MIME_TYPE
                    val isTrashed = obj.optBoolean("trashed", false)
                    val retId = obj.optString("id")
                    if (isFolder && !isTrashed && DriveBackupSecurity.isValidDriveFileId(retId)) retId else null
                } else null
            }
            if (validExisting != null) return@withContext validExisting
        }

        // Query existing app-created folder (restricted by drive.file to app-created folders only)
        val searchUrl = DRIVE_FILES_ENDPOINT.toHttpUrl().newBuilder()
            .addQueryParameter(
                "q",
                "name = '${DriveBackupSecurity.APP_BACKUP_FOLDER_NAME}' and mimeType = '$FOLDER_MIME_TYPE' and trashed = false"
            )
            .addQueryParameter("spaces", "drive")
            .addQueryParameter("fields", "files(id,name)")
            .addQueryParameter("pageSize", "10")
            .build()

        val searchReq = Request.Builder()
            .url(searchUrl)
            .header("Authorization", "Bearer $accessToken")
            .get()
            .build()

        httpClient.newCall(searchReq).execute().use { res ->
            if (res.code == 401) throw DriveUnauthorizedException()
            val bodyStr = res.body?.string().orEmpty()
            if (!res.isSuccessful) {
                throw IOException("تعذر البحث عن مجلد النسخ الاحتياطي ${parseDriveErrorDetail(res.code, bodyStr)}")
            }
            val files = JSONObject(bodyStr).optJSONArray("files")
            if (files != null && files.length() > 0) {
                val foundId = files.getJSONObject(0).optString("id")
                if (DriveBackupSecurity.isValidDriveFileId(foundId)) {
                    return@withContext foundId
                }
            }
        }

        // Create dedicated app folder
        val createUrl = DRIVE_FILES_ENDPOINT.toHttpUrl().newBuilder()
            .addQueryParameter("fields", "id,name")
            .build()
        val metadata = JSONObject().apply {
            put("name", DriveBackupSecurity.APP_BACKUP_FOLDER_NAME)
            put("mimeType", FOLDER_MIME_TYPE)
        }
        val createReq = Request.Builder()
            .url(createUrl)
            .header("Authorization", "Bearer $accessToken")
            .post(metadata.toString().toRequestBody(JSON_MEDIA_TYPE))
            .build()

        httpClient.newCall(createReq).execute().use { res ->
            if (res.code == 401) throw DriveUnauthorizedException()
            val bodyStr = res.body?.string().orEmpty()
            if (!res.isSuccessful) {
                throw IOException("تعذر إنشاء مجلد النسخ الاحتياطي في Google Drive ${parseDriveErrorDetail(res.code, bodyStr)}")
            }
            val newId = JSONObject(bodyStr).optString("id")
            if (!DriveBackupSecurity.isValidDriveFileId(newId)) {
                throw IOException("معرّف المجلد المستلم من Google Drive غير صالح")
            }
            newId
        }
    }

    suspend fun listBackups(
        accessToken: String,
        folderId: String
    ): List<DriveBackupFile> = withContext(Dispatchers.IO) {
        require(DriveBackupSecurity.isValidDriveFileId(folderId)) { "معرّف مجلد Drive غير صالح" }

        val url = DRIVE_FILES_ENDPOINT.toHttpUrl().newBuilder()
            .addQueryParameter("q", "'$folderId' in parents and trashed = false")
            .addQueryParameter("orderBy", "createdTime desc")
            .addQueryParameter("pageSize", "100")
            .addQueryParameter("fields", "files(id,name,size,createdTime,mimeType)")
            .build()

        val req = Request.Builder()
            .url(url)
            .header("Authorization", "Bearer $accessToken")
            .get()
            .build()

        httpClient.newCall(req).execute().use { res ->
            if (res.code == 401) throw DriveUnauthorizedException()
            if (!res.isSuccessful) {
                throw IOException("تعذر جلب قائمة النسخ من Google Drive (${res.code})")
            }
            val json = JSONObject(res.body?.string().orEmpty())
            val files = json.optJSONArray("files") ?: return@withContext emptyList()
            val out = ArrayList<DriveBackupFile>(files.length())
            for (i in 0 until files.length()) {
                val obj = files.optJSONObject(i) ?: continue
                val id = obj.optString("id", "")
                val rawName = obj.optString("name", "")
                val mime = obj.optString("mimeType", "")
                if (!DriveBackupSecurity.isValidDriveFileId(id)) continue
                if (mime == FOLDER_MIME_TYPE) continue
                val isEnc = rawName.endsWith(DriveBackupSecurity.ENCRYPTED_EXTENSION, ignoreCase = true)
                val isJson = rawName.endsWith(DriveBackupSecurity.JSON_EXTENSION, ignoreCase = true)
                if (!isEnc && !isJson) continue
                val safeName = DriveBackupSecurity.sanitizeBackupFileName(rawName, encrypted = isEnc)
                val sizeBytes = obj.optString("size", "0").toLongOrNull() ?: obj.optLong("size", 0L)
                val createdMillis = parseIsoUtcMillis(obj.optString("createdTime", ""))
                out.add(
                    DriveBackupFile(
                        id = id,
                        name = safeName,
                        sizeBytes = sizeBytes,
                        createdTimeMillis = createdMillis,
                        mimeType = mime,
                        isEncrypted = isEnc
                    )
                )
            }
            out
        }
    }

    suspend fun uploadBackupFile(
        accessToken: String,
        folderId: String,
        localFile: File,
        targetFileName: String,
        isEncrypted: Boolean
    ): DriveBackupFile = withContext(Dispatchers.IO) {
        require(DriveBackupSecurity.isValidDriveFileId(folderId)) { "معرّف مجلد Drive غير صالح" }
        require(localFile.exists() && localFile.isFile && localFile.length() > 0L) {
            "ملف النسخة الاحتياطية غير صالح أو فارغ"
        }

        val safeName = DriveBackupSecurity.sanitizeBackupFileName(targetFileName, encrypted = isEncrypted)
        val contentMediaType = if (isEncrypted) OCTET_MEDIA_TYPE else JSON_MEDIA_TYPE
        val metadataJson = JSONObject().apply {
            put("name", safeName)
            put("parents", JSONArray().put(folderId))
            put("mimeType", if (isEncrypted) "application/octet-stream" else "application/json")
        }

        val multipartBody = MultipartBody.Builder()
            .setType("multipart/related".toMediaType())
            .addPart(metadataJson.toString().toRequestBody(JSON_MEDIA_TYPE))
            .addPart(localFile.asRequestBody(contentMediaType))
            .build()

        val url = DRIVE_UPLOAD_ENDPOINT.toHttpUrl().newBuilder()
            .addQueryParameter("uploadType", "multipart")
            .addQueryParameter("fields", "id,name,size,createdTime,mimeType")
            .build()

        val req = Request.Builder()
            .url(url)
            .header("Authorization", "Bearer $accessToken")
            .post(multipartBody)
            .build()

        httpClient.newCall(req).execute().use { res ->
            if (res.code == 401) throw DriveUnauthorizedException()
            if (!res.isSuccessful) {
                throw IOException("فشل رفع النسخة إلى Google Drive (${res.code})")
            }
            val obj = JSONObject(res.body?.string().orEmpty())
            val uploaded = DriveBackupFile(
                id = obj.optString("id", ""),
                name = DriveBackupSecurity.sanitizeBackupFileName(
                    obj.optString("name", safeName),
                    encrypted = isEncrypted
                ),
                sizeBytes = obj.optString("size", "0").toLongOrNull() ?: obj.optLong("size", 0L),
                createdTimeMillis = parseIsoUtcMillis(obj.optString("createdTime", "")),
                mimeType = obj.optString("mimeType", ""),
                isEncrypted = isEncrypted
            )
            if (!DriveBackupSecurity.verifyUploadedBackup(uploaded)) {
                throw IOException("لم يتم التحقق من اكتمال رفع الملف وحجمه على Google Drive")
            }
            uploaded
        }
    }

    suspend fun downloadBackupFile(
        accessToken: String,
        fileId: String,
        destFile: File
    ): File = withContext(Dispatchers.IO) {
        val cleanId = fileId.trim()
        require(DriveBackupSecurity.isValidDriveFileId(cleanId)) { "معرّف الملف غير صالح" }

        val url = "$DRIVE_FILES_ENDPOINT/$cleanId".toHttpUrl().newBuilder()
            .addQueryParameter("alt", "media")
            .build()

        val req = Request.Builder()
            .url(url)
            .header("Authorization", "Bearer $accessToken")
            .get()
            .build()

        httpClient.newCall(req).execute().use { res ->
            if (res.code == 401) throw DriveUnauthorizedException()
            if (!res.isSuccessful) {
                throw IOException("فشل تنزيل النسخة من Google Drive (${res.code})")
            }
            val bodyStream = res.body?.byteStream() ?: throw IOException("استجابة التنزيل فارغة")
            destFile.parentFile?.mkdirs()
            var totalBytes = 0L
            FileOutputStream(destFile).use { out ->
                val buf = ByteArray(16 * 1024)
                while (true) {
                    val n = bodyStream.read(buf)
                    if (n < 0) break
                    if (n > 0) {
                        out.write(buf, 0, n)
                        totalBytes += n
                    }
                }
                out.flush()
            }
            if (totalBytes <= 0L) {
                throw IOException("الملف المنزّل من Google Drive فارغ")
            }
            destFile
        }
    }

    suspend fun deleteBackupFile(
        accessToken: String,
        fileId: String
    ) = withContext(Dispatchers.IO) {
        val cleanId = fileId.trim()
        require(DriveBackupSecurity.isValidDriveFileId(cleanId)) { "معرّف الملف غير صالح للحذف" }

        val url = "$DRIVE_FILES_ENDPOINT/$cleanId".toHttpUrl()
        val req = Request.Builder()
            .url(url)
            .header("Authorization", "Bearer $accessToken")
            .delete()
            .build()

        httpClient.newCall(req).execute().use { res ->
            if (res.code == 401) throw DriveUnauthorizedException()
            if (!res.isSuccessful && res.code != 404) {
                throw IOException("فشل حذف النسخة من Google Drive (${res.code})")
            }
        }
    }

    /**
     * Deletes older backups inside the app folder ONLY after verifying the new upload
     * succeeded with a valid Drive file ID and positive byte size.
     */
    suspend fun pruneOldBackupsAfterVerifiedUpload(
        accessToken: String,
        folderId: String,
        newlyUploaded: DriveBackupFile
    ): Int {
        if (!DriveBackupSecurity.verifyUploadedBackup(newlyUploaded)) {
            return 0
        }
        val existing = listBackups(accessToken, folderId)
        var deletedCount = 0
        for (item in existing) {
            if (item.id != newlyUploaded.id) {
                runCatching {
                    deleteBackupFile(accessToken, item.id)
                    deletedCount++
                }
            }
        }
        return deletedCount
    }
}
