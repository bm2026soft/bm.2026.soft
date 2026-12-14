package com.example.util

import android.content.Context

/**
 * Stores one-time onboarding state in SharedPreferences so SplashScreen
 * shows only once and Disclaimer acceptance persists across launches.
 */
object OnboardingPrefs {
    private const val PREFS_NAME = "tajer_lite_onboarding"
    private const val KEY_SPLASH_COMPLETED = "splash_completed"
    private const val KEY_WELCOME_SEEN = "welcome_seen"
    private const val KEY_DISCLAIMER_ACCEPTED = "disclaimer_accepted"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isSplashCompleted(context: Context): Boolean =
        prefs(context).getBoolean(KEY_SPLASH_COMPLETED, false)

    fun markSplashCompleted(context: Context) {
        prefs(context).edit().putBoolean(KEY_SPLASH_COMPLETED, true).apply()
    }

    fun isWelcomeSeen(context: Context): Boolean =
        prefs(context).getBoolean(KEY_WELCOME_SEEN, false)

    fun markWelcomeSeen(context: Context) {
        prefs(context).edit().putBoolean(KEY_WELCOME_SEEN, true).apply()
    }

    fun isDisclaimerAccepted(context: Context): Boolean =
        prefs(context).getBoolean(KEY_DISCLAIMER_ACCEPTED, false)

    fun markDisclaimerAccepted(context: Context) {
        prefs(context).edit().putBoolean(KEY_DISCLAIMER_ACCEPTED, true).apply()
    }
}
