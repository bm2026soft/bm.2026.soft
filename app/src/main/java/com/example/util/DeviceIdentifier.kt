package com.example.util

import android.annotation.SuppressLint
import android.content.Context
import android.media.MediaDrm
import android.os.Build
import android.provider.Settings
import android.util.Base64
import java.util.UUID

/**
 * Provides a persistent, whitespace-free hardware device identifier for offline license binding.
 * Primary source: Widevine DRM PROPERTY_DEVICE_UNIQUE_ID.
 * Fallback source: Settings.Secure.ANDROID_ID.
 */
object DeviceIdentifier {

    private val WIDEVINE_UUID: UUID = UUID.fromString("edef8ba9-79d6-4ace-a3c8-27dcd51d21ed")

    @SuppressLint("HardwareIds")
    fun getDeviceId(context: Context): String {
        val drmId = readWidevineDeviceId()
        if (drmId.isNotEmpty()) {
            return drmId
        }
        val androidId = runCatching {
            Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
        }.getOrNull().orEmpty()
        return cleanId(androidId)
    }

    private fun readWidevineDeviceId(): String {
        var mediaDrm: MediaDrm? = null
        return try {
            mediaDrm = MediaDrm(WIDEVINE_UUID)
            val rawBytes = mediaDrm.getPropertyByteArray(MediaDrm.PROPERTY_DEVICE_UNIQUE_ID)
            if (rawBytes.isEmpty()) {
                ""
            } else {
                val encoded = Base64.encodeToString(rawBytes, Base64.NO_WRAP)
                cleanId(encoded)
            }
        } catch (_: Throwable) {
            ""
        } finally {
            if (mediaDrm != null) {
                runCatching {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        mediaDrm.close()
                    } else {
                        @Suppress("DEPRECATION")
                        mediaDrm.release()
                    }
                }
            }
        }
    }

    internal fun cleanId(raw: String): String =
        raw.replace("\\s+".toRegex(), "").trim()
}
