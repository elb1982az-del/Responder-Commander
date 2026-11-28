package com.responderng.commander.ui

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun fmtBytes(bytes: Long): String = when {
    bytes >= 1_048_576 -> String.format(Locale.US, "%.1f MB", bytes / 1_048_576.0)
    bytes >= 1024 -> String.format(Locale.US, "%.1f KB", bytes / 1024.0)
    else -> "$bytes B"
}

fun fmtDate(ms: Long): String {
    if (ms <= 0) return "—"
    return SimpleDateFormat("dd MMM · HH:mm", Locale.US).format(Date(ms))
}

fun fmtDuration(secs: Long): String {
    val h = secs / 3600
    val m = (secs % 3600) / 60
    val s = secs % 60
    return if (h > 0) String.format(Locale.US, "%d:%02d:%02d", h, m, s)
    else String.format(Locale.US, "%02d:%02d", m, s)
}
