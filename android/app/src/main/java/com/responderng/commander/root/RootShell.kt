package com.responderng.commander.root

import java.io.File
import java.util.concurrent.TimeUnit

/**
 * Runs commands through Magisk's su. Every call is explicit and short-lived;
 * the long-running Responder process is owned by [com.responderng.commander.service.ResponderService].
 */
object RootShell {

    val suBinary: String by lazy {
        listOf("/system/bin/su", "/debug_ramdisk/su", "/sbin/su")
            .firstOrNull { File(it).exists() } ?: "su"
    }

    data class Result(val code: Int, val out: String) {
        val ok: Boolean get() = code == 0
    }

    fun run(command: String, timeoutMs: Long = 30_000): Result {
        return try {
            val process = ProcessBuilder(suBinary, "-c", command)
                .redirectErrorStream(true)
                .start()
            val buffer = StringBuilder()
            val reader = Thread {
                try {
                    process.inputStream.bufferedReader().forEachLine { buffer.appendLine(it) }
                } catch (_: Exception) {
                }
            }
            reader.start()
            val finished = process.waitFor(timeoutMs, TimeUnit.MILLISECONDS)
            if (!finished) {
                process.destroyForcibly()
                reader.join(800)
                return Result(-1, buffer.toString().trim() + "\n[timeout]")
            }
            reader.join(1200)
            Result(process.exitValue(), buffer.toString().trim())
        } catch (e: Exception) {
            Result(-1, e.message ?: "failed to run su")
        }
    }

    /** Single-quote a value for safe interpolation into a POSIX shell command. */
    fun quote(value: String): String = "'" + value.replace("'", "'\\''") + "'"
}
