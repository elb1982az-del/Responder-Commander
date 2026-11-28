package com.responderng.commander.data

enum class RunMode(val label: String) {
    ANALYZE("ANALYZE"),
    POISON("POISON"),
}

data class Iface(
    val name: String,
    val up: Boolean,
    val mac: String?,
    val uplink: Boolean,
)

data class ResponderConfig(
    val chrootRoot: String = "",
    val responderDir: String = "",
    val iface: String = "",
    val mode: RunMode = RunMode.ANALYZE,
    val verbose: Boolean = true,
    val dhcp: Boolean = false,
    val extraArgs: String = "",
)

data class RunState(
    val running: Boolean = false,
    val starting: Boolean = false,
    val startedAt: Long? = null,
    val exitCode: Int? = null,
    val lastError: String? = null,
)

enum class LogLevel { INFO, WARN, ERROR, DEBUG, HIT }

data class LogLine(
    val seq: Long,
    val time: String,
    val level: LogLevel,
    val text: String,
)

data class SessionFile(
    val name: String,
    val path: String,
    val size: Long,
    val modified: Long,
)

enum class Tone { INFO, WARN, ERROR, SUCCESS }

data class Notice(val text: String, val tone: Tone = Tone.INFO)

data class Diagnostics(
    val root: Check = Check.PENDING,
    val chroot: Check = Check.PENDING,
    val responder: Check = Check.PENDING,
    val interfaces: Check = Check.PENDING,
) {
    enum class Check { PENDING, RUNNING, OK, FAIL }
}

data class AppState(
    val booted: Boolean = false,
    val diag: Diagnostics = Diagnostics(),
    val ifaces: List<Iface> = emptyList(),
    val config: ResponderConfig = ResponderConfig(),
    val run: RunState = RunState(),
    val logs: List<LogLine> = emptyList(),
    val files: List<SessionFile> = emptyList(),
    val notice: Notice? = null,
    val detectedRoots: List<String> = emptyList(),
    val detectedDirs: List<String> = emptyList(),
)
