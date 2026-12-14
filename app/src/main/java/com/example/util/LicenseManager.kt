package com.example.util

import android.content.Context
import android.util.Base64
import io.jsonwebtoken.Claims
import io.jsonwebtoken.Jwts
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.security.KeyFactory
import java.security.PublicKey
import java.security.spec.X509EncodedKeySpec
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class LicenseStatusType(val labelAr: String) {
    ACTIVE("نشط"),
    TRIAL("فترة تجريبية"),
    EXPIRED("منتهي"),
    REVOKED("ملغى"),
    TAMPERED("تلاعب بالتاريخ")
}

data class LicenseStatusInfo(
    val status: LicenseStatusType = LicenseStatusType.TRIAL,
    val isReadOnly: Boolean = false,
    val isSubscribed: Boolean = false,
    val expiryMillis: Long = 0L,
    val remainingDays: Int = 14,
    val expiryFormatted: String = "",
    val enabledFeatures: Set<String> = LicenseManager.DEFAULT_FEATURES,
    val message: String = ""
)

class LicenseValidationException(message: String) : Exception(message)

/**
 * Offline RS256 JWT License & Subscription Manager for Tajer Pro.
 * Handles 14-day initial trial, RSA-256 signature verification, app_id/hardware binding,
 * revocation tokens (evaluated before exp), clock-tampering protection, and Read-Only state.
 */
object LicenseManager {

    const val APP_ID: String = "tajer_pro"

    /**
     * ضع المفتاح العام بصيغة PEM (RSA Public Key - X.509) هنا لاحقاً.
     */
    const val PUBLIC_KEY: String = """
-----BEGIN PUBLIC KEY-----
MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAqcgstg1NrrnbxFABXwgp
4o2r3qQgEJoyipsoKWc8VWTirpv8cE7/0p22TWENqyFGNf5foIGvNrekzWCnuxlK
q1/sJQdBfVEt0sUv3+LsMNvt77D87UNdnEzxFHksYKyn3mPa5K3gEmsRpA5GxBP3
7bn2Cv4agUp3hwowhILy6TNfvdk9shhxlsOMizSk7U9+a0mtBZN/WI0roHPd7VTM
8Roaug6pWB0WkPeMT6uybtOY+GVhwEPIjKGmGbEo/fgrZQMHe1GCCLRA6tlonYRz
FdUJnfWvnz79A5DvLfmtuRxteAL166Jwg/Vhx2Yg7VjSP3PTbGvWulbw53GB8uEa
5wIDAQAB
-----END PUBLIC KEY-----
"""

    private const val PREFS_NAME = "tajer_pro_license_prefs"
    private const val KEY_LICENSE_TOKEN = "license_token"
    private const val KEY_TRIAL_END_DATE = "trial_end_date"
    private const val KEY_IS_SUBSCRIBED = "is_subscribed"
    private const val KEY_LAST_OPENED_DATE = "last_opened_date"
    private const val KEY_FEATURES = "features"
    private const val KEY_SUBSCRIPTION_EXP_DATE = "subscription_exp_date"
    private const val KEY_REVOKED = "is_revoked"

    private const val TRIAL_DURATION_DAYS = 14L
    private const val MILLIS_PER_DAY = 24L * 60L * 60L * 1000L
    private const val ALLOW_EXPIRED_PARSE_SKEW_SECONDS = 31_536_000_000L // ~1000 years

    val DEFAULT_FEATURES: Set<String> = setOf("pos", "inv", "cust", "rep", "bkp", "wa")
    private const val DEFAULT_FEATURES_CSV = "pos,inv,cust,rep,bkp,wa"

    private val _isReadOnly = MutableStateFlow(false)
    val isReadOnly: StateFlow<Boolean> = _isReadOnly.asStateFlow()

    private val _statusInfo = MutableStateFlow(LicenseStatusInfo())
    val statusInfo: StateFlow<LicenseStatusInfo> = _statusInfo.asStateFlow()

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun ensureTrialInitialized(
        context: Context,
        nowMillis: Long = System.currentTimeMillis()
    ): LicenseStatusInfo {
        val sp = prefs(context)
        val lastOpened = sp.getLong(KEY_LAST_OPENED_DATE, 0L)

        // Clock tampering protection: rollback below last recorded valid timestamp locks app
        if (lastOpened > 0L && nowMillis < lastOpened) {
            val info = LicenseStatusInfo(
                status = LicenseStatusType.TAMPERED,
                isReadOnly = true,
                isSubscribed = sp.getBoolean(KEY_IS_SUBSCRIBED, false),
                expiryMillis = resolveCurrentExpiryMillis(sp),
                remainingDays = 0,
                expiryFormatted = formatExpiryDate(resolveCurrentExpiryMillis(sp)),
                enabledFeatures = emptySet(),
                message = "تم اكتشاف تغيير غير طبيعي في تاريخ الجهاز"
            )
            _isReadOnly.value = true
            _statusInfo.value = info
            return info
        }

        val editor = sp.edit()
        if (!sp.contains(KEY_TRIAL_END_DATE)) {
            val trialEnd = nowMillis + TRIAL_DURATION_DAYS * MILLIS_PER_DAY
            editor.putLong(KEY_TRIAL_END_DATE, trialEnd)
            if (!sp.contains(KEY_FEATURES)) {
                editor.putString(KEY_FEATURES, DEFAULT_FEATURES_CSV)
            }
        }
        editor.putLong(KEY_LAST_OPENED_DATE, maxOf(lastOpened, nowMillis))
        editor.apply()

        return refreshStatus(context, nowMillis)
    }

    fun refreshStatus(
        context: Context,
        nowMillis: Long = System.currentTimeMillis()
    ): LicenseStatusInfo {
        val sp = prefs(context)
        val lastOpened = sp.getLong(KEY_LAST_OPENED_DATE, 0L)
        if (lastOpened > 0L && nowMillis < lastOpened) {
            val tamperedInfo = LicenseStatusInfo(
                status = LicenseStatusType.TAMPERED,
                isReadOnly = true,
                isSubscribed = sp.getBoolean(KEY_IS_SUBSCRIBED, false),
                expiryMillis = resolveCurrentExpiryMillis(sp),
                remainingDays = 0,
                expiryFormatted = formatExpiryDate(resolveCurrentExpiryMillis(sp)),
                enabledFeatures = emptySet(),
                message = "تم اكتشاف تغيير غير طبيعي في تاريخ الجهاز"
            )
            _isReadOnly.value = true
            _statusInfo.value = tamperedInfo
            return tamperedInfo
        }

        val isRevoked = sp.getBoolean(KEY_REVOKED, false)
        if (isRevoked) {
            val revokedInfo = LicenseStatusInfo(
                status = LicenseStatusType.REVOKED,
                isReadOnly = true,
                isSubscribed = false,
                expiryMillis = 0L,
                remainingDays = 0,
                expiryFormatted = "--",
                enabledFeatures = emptySet(),
                message = "تم إلغاء الاشتراك، يرجى إدخال كود اشتراك جديد"
            )
            _isReadOnly.value = true
            _statusInfo.value = revokedInfo
            return revokedInfo
        }

        val isSubscribed = sp.getBoolean(KEY_IS_SUBSCRIBED, false)
        val subExp = sp.getLong(KEY_SUBSCRIPTION_EXP_DATE, 0L)
        val trialEnd = sp.getLong(KEY_TRIAL_END_DATE, 0L)
        val features = parseFeaturesCsv(sp.getString(KEY_FEATURES, DEFAULT_FEATURES_CSV))

        val info = if (isSubscribed) {
            if (subExp > nowMillis) {
                LicenseStatusInfo(
                    status = LicenseStatusType.ACTIVE,
                    isReadOnly = false,
                    isSubscribed = true,
                    expiryMillis = subExp,
                    remainingDays = computeRemainingDays(subExp, nowMillis),
                    expiryFormatted = formatExpiryDate(subExp),
                    enabledFeatures = features.ifEmpty { DEFAULT_FEATURES },
                    message = "الاشتراك مفعّل"
                )
            } else {
                sp.edit().putBoolean(KEY_IS_SUBSCRIBED, false).apply()
                LicenseStatusInfo(
                    status = LicenseStatusType.EXPIRED,
                    isReadOnly = true,
                    isSubscribed = false,
                    expiryMillis = subExp,
                    remainingDays = 0,
                    expiryFormatted = formatExpiryDate(subExp),
                    enabledFeatures = emptySet(),
                    message = "انتهت صلاحية الاشتراك"
                )
            }
        } else if (trialEnd > nowMillis) {
            LicenseStatusInfo(
                status = LicenseStatusType.TRIAL,
                isReadOnly = false,
                isSubscribed = false,
                expiryMillis = trialEnd,
                remainingDays = computeRemainingDays(trialEnd, nowMillis),
                expiryFormatted = formatExpiryDate(trialEnd),
                enabledFeatures = DEFAULT_FEATURES,
                message = "فترة تجريبية مجانية"
            )
        } else {
            LicenseStatusInfo(
                status = LicenseStatusType.EXPIRED,
                isReadOnly = true,
                isSubscribed = false,
                expiryMillis = trialEnd,
                remainingDays = 0,
                expiryFormatted = formatExpiryDate(trialEnd),
                enabledFeatures = emptySet(),
                message = "انتهت الفترة التجريبية"
            )
        }

        _isReadOnly.value = info.isReadOnly
        _statusInfo.value = info
        return info
    }

    fun verifyCode(context: Context, code: String): Result<LicenseStatusInfo> =
        verifyCodeInternal(context, code, System.currentTimeMillis(), PUBLIC_KEY)

    internal fun verifyCodeInternal(
        context: Context,
        code: String,
        nowMillis: Long,
        publicKeyPem: String
    ): Result<LicenseStatusInfo> {
        // 1. Clean whitespace from code
        val cleanCode = code.replace("\\s+".toRegex(), "").trim()
        if (cleanCode.isEmpty()) {
            return Result.failure(LicenseValidationException("يرجى إدخال كود التفعيل"))
        }

        // 2. Parse RS256 public key & verify JWT signature (deferring exp check so revoke runs first)
        val publicKey = runCatching { parseRsaPublicKey(publicKeyPem) }.getOrElse {
            return Result.failure(LicenseValidationException("توقيع الكود غير صحيح (مفتاح التحقق غير صالح)"))
        }

        val claims: Claims = try {
            val jws = Jwts.parserBuilder()
                .setSigningKey(publicKey)
                .setAllowedClockSkewSeconds(ALLOW_EXPIRED_PARSE_SKEW_SECONDS)
                .build()
                .parseClaimsJws(cleanCode)
            val alg = jws.header?.algorithm?.uppercase(Locale.US).orEmpty()
            if (alg != "RS256") {
                return Result.failure(LicenseValidationException("توقيع الكود غير صحيح"))
            }
            jws.body
        } catch (_: Throwable) {
            return Result.failure(LicenseValidationException("توقيع الكود غير صحيح أو الكود تالف"))
        }

        // 3 & 4. Check app_id == APP_ID
        val tokenAppId = claims["app_id"]?.toString()?.trim().orEmpty()
        if (tokenAppId != APP_ID) {
            return Result.failure(LicenseValidationException("هذا الكود مخصص لتطبيق آخر"))
        }

        // 5. Check hardware / hw == DeviceIdentifier.getDeviceId(context)
        val tokenHardware = (claims["hardware"] ?: claims["hw"])?.toString()
            ?.replace("\\s+".toRegex(), "")?.trim().orEmpty()
        val currentDeviceId = DeviceIdentifier.getDeviceId(context)
        if (tokenHardware.isEmpty() || tokenHardware != currentDeviceId) {
            return Result.failure(LicenseValidationException("هذا الكود مسجل على جهاز آخر"))
        }

        // 6. IMPORTANT: Before checking exp, handle type == "revoke"
        val tokenType = claims["type"]?.toString()?.trim()?.lowercase(Locale.US).orEmpty()
        val sp = prefs(context)
        if (tokenType == "revoke") {
            sp.edit()
                .clear()
                .putLong(KEY_TRIAL_END_DATE, 0L)
                .putBoolean(KEY_IS_SUBSCRIBED, false)
                .putBoolean(KEY_REVOKED, true)
                .putLong(KEY_LAST_OPENED_DATE, maxOf(sp.getLong(KEY_LAST_OPENED_DATE, 0L), nowMillis))
                .apply()

            val revokedMessage = "تم إلغاء الاشتراك، يرجى إدخال كود اشتراك جديد"
            val revokedInfo = LicenseStatusInfo(
                status = LicenseStatusType.REVOKED,
                isReadOnly = true,
                isSubscribed = false,
                expiryMillis = 0L,
                remainingDays = 0,
                expiryFormatted = "--",
                enabledFeatures = emptySet(),
                message = revokedMessage
            )
            _isReadOnly.value = true
            _statusInfo.value = revokedInfo
            return Result.failure(LicenseValidationException(revokedMessage))
        }

        // 7. Check exp
        val expDate = claims.expiration
        if (expDate == null || expDate.time <= nowMillis) {
            return Result.failure(LicenseValidationException("انتهت صلاحية الكود"))
        }

        // 8. Success: save token, expiry, is_subscribed=true, and features (pos,inv,cust,rep,bkp,wa)
        val parsedFeatures = extractFeaturesFromClaims(claims)
        val featuresCsv = parsedFeatures.joinToString(",")
        val prevLastOpened = sp.getLong(KEY_LAST_OPENED_DATE, 0L)

        sp.edit()
            .putString(KEY_LICENSE_TOKEN, cleanCode)
            .putLong(KEY_SUBSCRIPTION_EXP_DATE, expDate.time)
            .putBoolean(KEY_IS_SUBSCRIBED, true)
            .putString(KEY_FEATURES, featuresCsv)
            .putBoolean(KEY_REVOKED, false)
            .putLong(KEY_LAST_OPENED_DATE, maxOf(prevLastOpened, nowMillis))
            .apply()

        val activeInfo = LicenseStatusInfo(
            status = LicenseStatusType.ACTIVE,
            isReadOnly = false,
            isSubscribed = true,
            expiryMillis = expDate.time,
            remainingDays = computeRemainingDays(expDate.time, nowMillis),
            expiryFormatted = formatExpiryDate(expDate.time),
            enabledFeatures = parsedFeatures,
            message = "تم تفعيل الاشتراك بنجاح"
        )
        _isReadOnly.value = false
        _statusInfo.value = activeInfo
        return Result.success(activeInfo)
    }

    fun getRemainingDays(): Int = _statusInfo.value.remainingDays

    fun getRemainingDays(context: Context, nowMillis: Long = System.currentTimeMillis()): Int =
        refreshStatus(context, nowMillis).remainingDays

    fun getExpiryDateFormatted(): String = _statusInfo.value.expiryFormatted.ifBlank { "--" }

    fun getExpiryDateFormatted(context: Context): String =
        refreshStatus(context).expiryFormatted.ifBlank { "--" }

    fun hasFeature(featureCode: String): Boolean {
        val status = _statusInfo.value
        if (status.isReadOnly) return false
        return featureCode.lowercase(Locale.US) in status.enabledFeatures
    }

    private fun resolveCurrentExpiryMillis(sp: android.content.SharedPreferences): Long {
        val subExp = sp.getLong(KEY_SUBSCRIPTION_EXP_DATE, 0L)
        return if (subExp > 0L) subExp else sp.getLong(KEY_TRIAL_END_DATE, 0L)
    }

    private fun computeRemainingDays(expiryMillis: Long, nowMillis: Long): Int {
        if (expiryMillis <= nowMillis) return 0
        val diff = expiryMillis - nowMillis
        return ((diff + MILLIS_PER_DAY - 1L) / MILLIS_PER_DAY).toInt().coerceAtLeast(1)
    }

    private fun formatExpiryDate(expiryMillis: Long): String {
        if (expiryMillis <= 0L) return "--"
        val sdf = SimpleDateFormat("yyyy/MM/dd", Locale.US)
        return sdf.format(Date(expiryMillis))
    }

    private fun parseRsaPublicKey(pem: String): PublicKey {
        val cleanedPem = pem
            .replace("-----BEGIN PUBLIC KEY-----", "")
            .replace("-----END PUBLIC KEY-----", "")
            .replace("\\s+".toRegex(), "")
            .trim()
        val decoded = Base64.decode(cleanedPem, Base64.DEFAULT)
        val spec = X509EncodedKeySpec(decoded)
        return KeyFactory.getInstance("RSA").generatePublic(spec)
    }

    private fun extractFeaturesFromClaims(claims: Claims): Set<String> {
        val raw = claims["features"]
        val parsed = when (raw) {
            is Collection<*> -> raw.mapNotNull { it?.toString()?.trim()?.lowercase(Locale.US) }
                .filter { it.isNotEmpty() }
                .toSet()
            is String -> parseFeaturesCsv(raw)
            else -> emptySet()
        }
        return if (parsed.isEmpty()) DEFAULT_FEATURES else parsed
    }

    private fun parseFeaturesCsv(csv: String?): Set<String> {
        if (csv.isNullOrBlank()) return emptySet()
        return csv.split(',')
            .map { it.trim().lowercase(Locale.US) }
            .filter { it.isNotEmpty() }
            .toSet()
    }
}
