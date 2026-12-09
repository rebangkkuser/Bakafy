package org.bangkkuser.bakafy.data.preferences

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColor: Boolean = true,
    val showLosslessBadges: Boolean = true,
)

class AppPreferences(context: Context) {

    private val preferences = context.applicationContext.getSharedPreferences(
        PREFERENCES_NAME,
        Context.MODE_PRIVATE,
    )

    private val _settings = MutableStateFlow(loadSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    fun setThemeMode(mode: ThemeMode) {
        preferences.edit().putString(KEY_THEME_MODE, mode.name).apply()
        update { it.copy(themeMode = mode) }
    }

    fun setDynamicColor(enabled: Boolean) {
        preferences.edit().putBoolean(KEY_DYNAMIC_COLOR, enabled).apply()
        update { it.copy(dynamicColor = enabled) }
    }

    fun setShowLosslessBadges(enabled: Boolean) {
        preferences.edit().putBoolean(KEY_LOSSLESS_BADGES, enabled).apply()
        update { it.copy(showLosslessBadges = enabled) }
    }

    private fun update(transform: (AppSettings) -> AppSettings) {
        _settings.value = transform(_settings.value)
    }

    private fun loadSettings(): AppSettings {
        val themeMode = preferences.getString(KEY_THEME_MODE, null)
            ?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
            ?: ThemeMode.SYSTEM
        return AppSettings(
            themeMode = themeMode,
            dynamicColor = preferences.getBoolean(KEY_DYNAMIC_COLOR, true),
            showLosslessBadges = preferences.getBoolean(KEY_LOSSLESS_BADGES, true),
        )
    }

    private companion object {
        const val PREFERENCES_NAME = "bakafy_settings"
        const val KEY_THEME_MODE = "theme_mode"
        const val KEY_DYNAMIC_COLOR = "dynamic_color"
        const val KEY_LOSSLESS_BADGES = "lossless_badges"
    }
}
