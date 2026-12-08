package com.vitalis.core.settings

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ThemeMode { SYSTEM, LIGHT, DARK }

/** Préférences locales, exposées en StateFlow pour être lues directement par Compose. */
class SettingsStore(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("vitalis_settings", Context.MODE_PRIVATE)

    private val _themeMode = MutableStateFlow(
        runCatching { ThemeMode.valueOf(prefs.getString(KEY_THEME, ThemeMode.SYSTEM.name)!!) }
            .getOrDefault(ThemeMode.SYSTEM),
    )
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _readerScale = MutableStateFlow(prefs.getFloat(KEY_SCALE, 1f))
    /** 0.9 = compact, 1.0 = normal, 1.15 = confort, 1.3 = large (lecture au lit). */
    val readerScale: StateFlow<Float> = _readerScale.asStateFlow()

    fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putString(KEY_THEME, mode.name).apply()
        _themeMode.value = mode
    }

    fun setReaderScale(scale: Float) {
        prefs.edit().putFloat(KEY_SCALE, scale).apply()
        _readerScale.value = scale
    }

    private companion object {
        const val KEY_THEME = "theme_mode"
        const val KEY_SCALE = "reader_scale"
    }
}
