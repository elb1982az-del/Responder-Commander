package com.responderng.commander.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Process-wide state shared by the UI and the foreground service.
 */
object ResponderRepository {

    private val _state = MutableStateFlow(AppState())
    val state: StateFlow<AppState> = _state.asStateFlow()

    private var prefs: AppPrefs? = null
    private var seq = 0L
    private val clock = SimpleDateFormat("HH:mm:ss", Locale.US)
    private val ansi = Regex("\u001B\\[[;\\d]*[ -/]*[@-~]")

    fun init(context: Context) {
        if (prefs != null) return
        val p = AppPrefs(context.applicationContext)
        prefs = p
        _state.update { it.copy(config = p.loadConfig()) }
    }

    fun accepted(): Boolean = prefs?.accepted ?: false

    fun accept() {
        prefs?.accepted = true
    }

    fun update(block: (AppState) -> AppState) {
        _state.update(block)
    }

    fun saveConfig(cfg: ResponderConfig) {
        prefs?.saveConfig(cfg)
        _state.update { it.copy(config = cfg) }
    }

    fun appendLog(raw: String) {
        val clean = raw.replace(ansi, "").trimEnd()
        if (clean.isBlank()) return
        val level = when {
            clean.contains("Traceback") ||
                clean.contains("Error", true) ||
                clean.contains("failed", true) ||
                clean.contains("denied", true) -> LogLevel.ERROR
            clean.contains("[!]") || clean.contains("WARNING", true) -> LogLevel.WARN
            clean.contains("[+]") ||
                clean.contains("Poison", true) ||
                clean.contains("Captured", true) ||
                clean.contains("Hash", true) ||
                clean.contains("NTLM", true) -> LogLevel.HIT
            clean.contains("[DEBUG]") -> LogLevel.DEBUG
            else -> LogLevel.INFO
        }
        val line = LogLine(++seq, clock.format(Date()), level, clean)
        _state.update { it.copy(logs = (it.logs + line).takeLast(3000)) }
    }

    fun clearLogs() = _state.update { it.copy(logs = emptyList()) }

    fun notice(text: String, tone: Tone = Tone.INFO) =
        _state.update { it.copy(notice = Notice(text, tone)) }

    fun dismissNotice() = _state.update { it.copy(notice = null) }

    fun setFiles(files: List<SessionFile>) = _state.update { it.copy(files = files) }
}
