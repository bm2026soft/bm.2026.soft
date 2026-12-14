package com.example

import android.content.Context
import android.provider.Settings
import android.util.Base64
import androidx.test.core.app.ApplicationProvider
import com.example.util.DeviceIdentifier
import com.example.util.LicenseManager
import com.example.util.LicenseStatusType
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.SignatureAlgorithm
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.util.Date

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LicenseManagerTest {

    private lateinit var context: Context
    private lateinit var keyPair: KeyPair
    private lateinit var publicKeyPem: String
    private val testDeviceId = "DEVICE_TEST_001"
    private val baseNow = 1_750_000_000_000L // fixed valid epoch millis
    private val dayMillis = 24L * 60L * 60L * 1000L

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        context.applicationContext
            .getSharedPreferences("tajer_pro_license_prefs", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()

        Settings.Secure.putString(
            context.contentResolver,
            Settings.Secure.ANDROID_ID,
            "  $testDeviceId \n"
        )

        val generator = KeyPairGenerator.getInstance("RSA")
        generator.initialize(2048)
        keyPair = generator.generateKeyPair()
        val encoded = Base64.encodeToString(keyPair.public.encoded, Base64.NO_WRAP)
        publicKeyPem = "-----BEGIN PUBLIC KEY-----\n$encoded\n-----END PUBLIC KEY-----"
    }

    @Test
    fun `device id falls back to ANDROID_ID cleanly without whitespace`() {
        val id = DeviceIdentifier.getDeviceId(context)
        assertEquals(testDeviceId, id)
        assertFalse(id.any { it.isWhitespace() })
    }

    @Test
    fun `trial initializes for 14 days and transitions to read-only after expiry`() {
        val initial = LicenseManager.ensureTrialInitialized(context, baseNow)
        assertEquals(LicenseStatusType.TRIAL, initial.status)
        assertFalse(initial.isReadOnly)
        assertFalse(LicenseManager.isReadOnly.value)
        assertEquals(14, LicenseManager.getRemainingDays())
        assertTrue(LicenseManager.getExpiryDateFormatted().matches(Regex("\\d{4}/\\d{2}/\\d{2}")))

        val after15Days = baseNow + 15L * dayMillis
        val expired = LicenseManager.ensureTrialInitialized(context, after15Days)
        assertEquals(LicenseStatusType.EXPIRED, expired.status)
        assertTrue(expired.isReadOnly)
        assertTrue(LicenseManager.isReadOnly.value)
        assertEquals(0, LicenseManager.getRemainingDays())
    }

    @Test
    fun `valid RS256 license activates subscription and parses features`() {
        LicenseManager.ensureTrialInitialized(context, baseNow)
        val expMillis = baseNow + 30L * dayMillis
        val rawToken = Jwts.builder()
            .claim("app_id", LicenseManager.APP_ID)
            .claim("hw", testDeviceId)
            .claim("features", listOf("pos", "inv", "cust"))
            .setExpiration(Date(expMillis))
            .signWith(keyPair.private, SignatureAlgorithm.RS256)
            .compact()

        val tokenWithWhitespace = rawToken.chunked(24).joinToString(" \n ")
        val result = LicenseManager.verifyCodeInternal(context, tokenWithWhitespace, baseNow, publicKeyPem)

        assertTrue(result.isSuccess)
        val info = result.getOrThrow()
        assertEquals(LicenseStatusType.ACTIVE, info.status)
        assertTrue(info.isSubscribed)
        assertFalse(info.isReadOnly)
        assertFalse(LicenseManager.isReadOnly.value)
        assertEquals(30, LicenseManager.getRemainingDays())
        assertEquals(setOf("pos", "inv", "cust"), info.enabledFeatures)
        assertTrue(LicenseManager.hasFeature("pos"))
        assertFalse(LicenseManager.hasFeature("wa"))
    }

    @Test
    fun `wrong signature rejects activation`() {
        LicenseManager.ensureTrialInitialized(context, baseNow)
        val otherKeyPair = KeyPairGenerator.getInstance("RSA").apply { initialize(2048) }.generateKeyPair()
        val token = Jwts.builder()
            .claim("app_id", LicenseManager.APP_ID)
            .claim("hardware", testDeviceId)
            .setExpiration(Date(baseNow + 10L * dayMillis))
            .signWith(otherKeyPair.private, SignatureAlgorithm.RS256)
            .compact()

        val result = LicenseManager.verifyCodeInternal(context, token, baseNow, publicKeyPem)
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message.orEmpty().contains("توقيع"))
    }

    @Test
    fun `wrong app_id returns Arabic error`() {
        LicenseManager.ensureTrialInitialized(context, baseNow)
        val token = Jwts.builder()
            .claim("app_id", "other_app")
            .claim("hardware", testDeviceId)
            .setExpiration(Date(baseNow + 10L * dayMillis))
            .signWith(keyPair.private, SignatureAlgorithm.RS256)
            .compact()

        val result = LicenseManager.verifyCodeInternal(context, token, baseNow, publicKeyPem)
        assertTrue(result.isFailure)
        assertEquals("هذا الكود مخصص لتطبيق آخر", result.exceptionOrNull()?.message)
    }

    @Test
    fun `wrong hardware id returns Arabic error`() {
        LicenseManager.ensureTrialInitialized(context, baseNow)
        val token = Jwts.builder()
            .claim("app_id", LicenseManager.APP_ID)
            .claim("hardware", "ANOTHER_DEVICE")
            .setExpiration(Date(baseNow + 10L * dayMillis))
            .signWith(keyPair.private, SignatureAlgorithm.RS256)
            .compact()

        val result = LicenseManager.verifyCodeInternal(context, token, baseNow, publicKeyPem)
        assertTrue(result.isFailure)
        assertEquals("هذا الكود مسجل على جهاز آخر", result.exceptionOrNull()?.message)
    }

    @Test
    fun `revoke token executes before exp check and locks app even after re-init`() {
        LicenseManager.ensureTrialInitialized(context, baseNow)

        // First activate a valid subscription
        val activeToken = Jwts.builder()
            .claim("app_id", LicenseManager.APP_ID)
            .claim("hardware", testDeviceId)
            .claim("features", "pos,inv,cust,rep,bkp,wa")
            .setExpiration(Date(baseNow + 60L * dayMillis))
            .signWith(keyPair.private, SignatureAlgorithm.RS256)
            .compact()
        assertTrue(LicenseManager.verifyCodeInternal(context, activeToken, baseNow, publicKeyPem).isSuccess)

        // Issue revoke token whose exp is ALREADY in the past to verify pre-exp handling
        val revokeToken = Jwts.builder()
            .claim("app_id", LicenseManager.APP_ID)
            .claim("hw", testDeviceId)
            .claim("type", "revoke")
            .setExpiration(Date(baseNow - 5L * dayMillis))
            .signWith(keyPair.private, SignatureAlgorithm.RS256)
            .compact()

        val revokeResult = LicenseManager.verifyCodeInternal(context, revokeToken, baseNow, publicKeyPem)
        assertTrue(revokeResult.isFailure)
        assertEquals("تم إلغاء الاشتراك، يرجى إدخال كود اشتراك جديد", revokeResult.exceptionOrNull()?.message)
        assertTrue(LicenseManager.isReadOnly.value)
        assertEquals(LicenseStatusType.REVOKED, LicenseManager.statusInfo.value.status)
        assertFalse(LicenseManager.hasFeature("pos"))

        // Re-initializing later must NOT restore trial after revocation
        val recheck = LicenseManager.ensureTrialInitialized(context, baseNow + dayMillis)
        assertTrue(recheck.isReadOnly)
        assertEquals(LicenseStatusType.REVOKED, recheck.status)
    }

    @Test
    fun `expired activation token is rejected`() {
        LicenseManager.ensureTrialInitialized(context, baseNow)
        val expiredToken = Jwts.builder()
            .claim("app_id", LicenseManager.APP_ID)
            .claim("hardware", testDeviceId)
            .setExpiration(Date(baseNow - dayMillis))
            .signWith(keyPair.private, SignatureAlgorithm.RS256)
            .compact()

        val result = LicenseManager.verifyCodeInternal(context, expiredToken, baseNow, publicKeyPem)
        assertTrue(result.isFailure)
        assertEquals("انتهت صلاحية الكود", result.exceptionOrNull()?.message)
    }

    @Test
    fun `clock rollback locks app into read-only with tamper message`() {
        LicenseManager.ensureTrialInitialized(context, baseNow)
        val rollbackTime = baseNow - 60_000L

        val tampered = LicenseManager.ensureTrialInitialized(context, rollbackTime)
        assertEquals(LicenseStatusType.TAMPERED, tampered.status)
        assertTrue(tampered.isReadOnly)
        assertTrue(LicenseManager.isReadOnly.value)
        assertEquals("تم اكتشاف تغيير غير طبيعي في تاريخ الجهاز", tampered.message)
        assertFalse(LicenseManager.hasFeature("pos"))
    }

    @Test
    fun `configured PUBLIC_KEY parses as valid RSA key`() {
        val dummyJwt = Jwts.builder()
            .claim("app_id", LicenseManager.APP_ID)
            .claim("hardware", testDeviceId)
            .setExpiration(Date(baseNow + dayMillis))
            .signWith(keyPair.private, SignatureAlgorithm.RS256)
            .compact()

        val result = LicenseManager.verifyCode(context, dummyJwt)
        assertTrue(result.isFailure)
        assertEquals("توقيع الكود غير صحيح أو الكود تالف", result.exceptionOrNull()?.message)
    }
}
