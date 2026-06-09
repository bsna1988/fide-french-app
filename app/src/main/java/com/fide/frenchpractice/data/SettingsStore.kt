package com.fide.frenchpractice.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** AI evaluation modes. MOCK is the offline default; LOCAL_LLM uses the stub backend. */
enum class AiMode { MOCK, LOCAL_LLM }

/**
 * Tiny preferences wrapper (SharedPreferences) exposing reactive StateFlows.
 * Avoids pulling in DataStore for a couple of flags.
 */
class SettingsStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("fide_settings", Context.MODE_PRIVATE)

    private val _wifiOnly = MutableStateFlow(prefs.getBoolean(KEY_WIFI_ONLY, true))
    val wifiOnly: StateFlow<Boolean> = _wifiOnly

    private val _aiMode = MutableStateFlow(
        runCatching { AiMode.valueOf(prefs.getString(KEY_AI_MODE, AiMode.MOCK.name)!!) }
            .getOrDefault(AiMode.MOCK)
    )
    val aiMode: StateFlow<AiMode> = _aiMode

    fun setWifiOnly(value: Boolean) {
        prefs.edit().putBoolean(KEY_WIFI_ONLY, value).apply()
        _wifiOnly.value = value
    }

    fun setAiMode(mode: AiMode) {
        prefs.edit().putString(KEY_AI_MODE, mode.name).apply()
        _aiMode.value = mode
    }

    companion object {
        private const val KEY_WIFI_ONLY = "wifi_only"
        private const val KEY_AI_MODE = "ai_mode"
    }
}
