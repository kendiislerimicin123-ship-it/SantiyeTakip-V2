package com.santiye.takip.data.repository

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PinManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val prefs = context.getSharedPreferences("santiye_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_PIN = "attendance_pin"
        const val DEFAULT_PIN = "1234"
    }

    fun getPin(): String = prefs.getString(KEY_PIN, DEFAULT_PIN) ?: DEFAULT_PIN

    fun setPin(newPin: String) {
        prefs.edit().putString(KEY_PIN, newPin).apply()
    }

    fun verifyPin(pin: String): Boolean = pin == getPin()
}