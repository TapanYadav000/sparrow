package com.opensociety.sparrow.api

import android.content.Context
import android.util.Log

object TokenManager {
    private lateinit var appContext: Context

    fun init(context: Context) {
        appContext = context.applicationContext
        Log.d("TokenManager", "TokenManager initialized")
    }
    @Synchronized
    fun getToken(): String? {
        val sharedPreferences = appContext.getSharedPreferences("MyPrefs", Context.MODE_PRIVATE)
        val jwtToken = sharedPreferences.getString("jwtToken", null)
        Log.d("TokenManager", "Retrieved JWT Token: $jwtToken")
        return sharedPreferences.getString("jwtToken", null)
    }
    @Synchronized
    fun getRefreshToken(): String? {
        val sharedPreferences = appContext.getSharedPreferences("MyPrefs", Context.MODE_PRIVATE)
        val refreshToken = sharedPreferences.getString("refreshToken", null)
        Log.d("TokenManager", "Retrieved Refresh Token: $refreshToken")
        return sharedPreferences.getString("refreshToken", null)
    }
    @Synchronized
    fun saveToken(jwtToken: String, refreshToken: String) {
        val sharedPreferences = appContext.getSharedPreferences("MyPrefs", Context.MODE_PRIVATE)
        with(sharedPreferences.edit()) {
            putString("jwtToken", jwtToken)
            putString("refreshToken", refreshToken)
            apply()
        }
        Log.d("TokenManager", "Saved JWT Token: $jwtToken, Refresh Token: $refreshToken")
        // Log to confirm values
        Log.d("TokenManager", "After saving - JWT: ${getToken()}, Refresh: ${getRefreshToken()}")
    }
}

