package com.janhes.alcaf.data

import android.content.Context
import com.janhes.alcaf.BuildConfig

class AppVersionManager(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    val currentVersion: String
        get() = BuildConfig.VERSION_NAME

    fun shouldShowWhatsNew(): Boolean {
        val lastShown = prefs.getString(KEY_LAST_SHOWN_VERSION, "") ?: ""
        return lastShown != currentVersion
    }

    fun markWhatsNewAsShown() {
        prefs.edit().putString(KEY_LAST_SHOWN_VERSION, currentVersion).apply()
    }

    companion object {
        private const val PREFS_NAME = "alcaf_prefs"
        private const val KEY_LAST_SHOWN_VERSION = "lastShownWhatsNewVersion"
    }
}

