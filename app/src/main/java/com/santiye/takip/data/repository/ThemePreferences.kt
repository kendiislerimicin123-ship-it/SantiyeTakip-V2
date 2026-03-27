package com.santiye.takip.data.repository

import android.content.Context
import com.santiye.takip.ui.theme.AppTheme
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ThemePreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val prefs = context.getSharedPreferences("theme_prefs", Context.MODE_PRIVATE)

    private val _appTheme = MutableStateFlow(getSavedTheme())
    val appTheme: StateFlow<AppTheme> = _appTheme.asStateFlow()

    private fun getSavedTheme(): AppTheme {
        return when (prefs.getString("app_theme", "ORANGE")) {
            "BLUE" -> AppTheme.BLUE
            "GREEN" -> AppTheme.GREEN
            else -> AppTheme.ORANGE
        }
    }

    fun setTheme(theme: AppTheme) {
        prefs.edit().putString("app_theme", theme.name).apply()
        _appTheme.value = theme
    }
}