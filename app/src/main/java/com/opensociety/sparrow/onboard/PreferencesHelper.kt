package com.opensociety.sparrow.onboard

import android.content.Context

object PreferencesHelper {
    private const val PREF_NAME = "OnboardingPreferences"
    private const val MODE = Context.MODE_PRIVATE

    fun saveData(context: Context, key: String, value: String) {
        val sharedPreferences = context.getSharedPreferences(PREF_NAME, MODE)
        sharedPreferences.edit().putString(key, value).apply()
    }

    fun getData(context: Context, key: String): String? {
        val sharedPreferences = context.getSharedPreferences(PREF_NAME, MODE)
        return sharedPreferences.getString(key, null)
    }
}
