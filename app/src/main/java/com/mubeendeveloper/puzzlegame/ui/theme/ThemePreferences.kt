package com.mubeendeveloper.puzzlegame.ui.theme

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

/**
 * Repository to persist and restore user theme preferences across app launches.
 */
class ThemePreferences(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("color_puzzle_theme_prefs", Context.MODE_PRIVATE)

    fun getSavedTheme(): AppTheme {
        val themeName = prefs.getString(KEY_THEME, AppTheme.SYSTEM.name)
        return try {
            AppTheme.valueOf(themeName ?: AppTheme.SYSTEM.name)
        } catch (_: IllegalArgumentException) {
            AppTheme.SYSTEM
        }
    }

    fun saveTheme(theme: AppTheme) {
        prefs.edit { putString(KEY_THEME, theme.name) }
    }

    companion object {
        private const val KEY_THEME = "selected_app_theme"
    }
}
