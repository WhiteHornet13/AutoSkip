package dev.whitehornet.autoskip.core.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Repositorio local (SharedPreferences privadas). Singleton por proceso: el servicio de
 * accesibilidad y la interfaz se ejecutan en el mismo proceso y comparten este estado.
 * No realiza ninguna operación de red.
 */
class AutoSkipRepository private constructor(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(
        AutoSkipState(
            isEnabled = prefs.getBoolean(KEY_ENABLED, true),
            totalSkipped = prefs.getLong(KEY_TOTAL_SKIPPED, 0L),
        ),
    )
    val state: StateFlow<AutoSkipState> = _state.asStateFlow()

    fun setEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_ENABLED, enabled).apply()
        _state.update { it.copy(isEnabled = enabled) }
    }

    fun setYouTubeForeground(foreground: Boolean) {
        _state.update { it.copy(isYouTubeForeground = foreground) }
    }

    fun startNewSession() {
        _state.update { it.copy(sessionSkipped = 0, isYouTubeForeground = false) }
    }

    /** Registra un salto confirmado. */
    @Synchronized
    fun recordSkip() {
        val updated = _state.updateAndGetCompat {
            it.copy(sessionSkipped = it.sessionSkipped + 1, totalSkipped = it.totalSkipped + 1)
        }
        prefs.edit().putLong(KEY_TOTAL_SKIPPED, updated.totalSkipped).apply()
    }

    private inline fun MutableStateFlow<AutoSkipState>.updateAndGetCompat(
        transform: (AutoSkipState) -> AutoSkipState,
    ): AutoSkipState {
        update(transform)
        return value
    }

    companion object {
        private const val PREFS_NAME = "autoskip_prefs"
        private const val KEY_ENABLED = "enabled"
        private const val KEY_TOTAL_SKIPPED = "total_skipped"

        @Volatile
        private var instance: AutoSkipRepository? = null

        fun getInstance(context: Context): AutoSkipRepository =
            instance ?: synchronized(this) {
                instance ?: AutoSkipRepository(context.applicationContext).also { instance = it }
            }
    }
}
