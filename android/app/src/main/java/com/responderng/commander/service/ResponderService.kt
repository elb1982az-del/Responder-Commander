package com.responderng.commander.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.responderng.commander.MainActivity
import com.responderng.commander.R
import com.responderng.commander.data.ResponderRepository
import com.responderng.commander.data.RunState
import com.responderng.commander.root.RootShell
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

class ResponderService : Service() {

    companion object {
        private const val CHANNEL = "responder_session"
        private const val NOTIF_ID = 4210
        const val ACTION_START = "com.responderng.commander.action.START"
        const val ACTION_STOP = "com.responderng.commander.action.STOP"
        const val EXTRA_COMMAND = "command"
        const val EXTRA_LABEL = "label"
        const val EXTRA_STOP_COMMAND = "stop_command"

        fun start(context: Context, command: String, label: String, stopCommand: String) {
            val intent = Intent(context, ResponderService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_COMMAND, command)
                putExtra(EXTRA_LABEL, label)
                putExtra(EXTRA_STOP_COMMAND, stopCommand)
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun stop(context: Context) {
            val intent = Intent(context, ResponderService::class.java).apply { action = ACTION_STOP }
            context.startService(intent)
        }
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var process: Process? = null
    private var timer: Job? = null
    private var stopCommand: String = "pkill -f Responder.py 2>/dev/null; true"
    private var label: String = "Responder"
    private var startedAt: Long = 0L

    override fun onCreate() {
        super.onCreate()
        createChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                val command = intent.getStringExtra(EXTRA_COMMAND)
                if (command.isNullOrBlank()) {
                    stopSelf()
                    return START_NOT_STICKY
                }
                label = intent.getStringExtra(EXTRA_LABEL) ?: "Responder"
                stopCommand = intent.getStringExtra(EXTRA_STOP_COMMAND) ?: stopCommand
                startForeground(NOTIF_ID, buildNotification("Starting…"))
                scope.launch { launchProcess(command) }
            }
            ACTION_STOP -> {
                scope.launch {
                    stopProcess()
                    withContext(Dispatchers.Main) { stopSelf() }
                }
            }
            else -> if (process == null) stopSelf()
        }
        return START_NOT_STICKY
    }

    private fun launchProcess(command: String) {
        stopProcess(quiet = true)
        startedAt = System.currentTimeMillis()
        ResponderRepository.update { it.copy(run = RunState(starting = true, startedAt = startedAt)) }

        try {
            val p = ProcessBuilder(RootShell.suBinary, "-c", command)
                .redirectErrorStream(true)
                .start()
            process = p
            ResponderRepository.update { it.copy(run = RunState(running = true, startedAt = startedAt)) }
            startTimer()

            Thread {
                try {
                    p.inputStream.bufferedReader().forEachLine { ResponderRepository.appendLog(it) }
                    val code = p.waitFor()
                    ResponderRepository.appendLog("[system] Responder exited (code $code)")
                    ResponderRepository.update { it.copy(run = RunState(running = false, exitCode = code)) }
                } catch (e: Exception) {
                    ResponderRepository.appendLog("[system] ${e.message}")
                    ResponderRepository.update { it.copy(run = RunState(running = false, lastError = e.message)) }
                } finally {
                    process = null
                    timer?.cancel()
                    timer = null
                    stopForegroundCompat()
                    stopSelf()
                }
            }.start()
        } catch (e: Exception) {
            ResponderRepository.appendLog("[system] failed to start: ${e.message}")
            ResponderRepository.update { it.copy(run = RunState(running = false, lastError = e.message)) }
            stopForegroundCompat()
            stopSelf()
        }
    }

    private fun stopProcess(quiet: Boolean = false) {
        timer?.cancel()
        timer = null
        process?.let {
            runCatching { it.destroy() }
            runCatching { it.destroyForcibly() }
        }
        process = null
        if (stopCommand.isNotBlank()) {
            runCatching {
                ProcessBuilder(RootShell.suBinary, "-c", stopCommand)
                    .redirectErrorStream(true)
                    .start()
                    .waitFor()
            }
        }
        if (!quiet) {
            ResponderRepository.appendLog("[system] stop requested")
            ResponderRepository.update { it.copy(run = RunState()) }
        }
    }

    private fun startTimer() {
        timer?.cancel()
        timer = scope.launch {
            while (isActive) {
                val secs = ((System.currentTimeMillis() - startedAt) / 1000).coerceAtLeast(0)
                notify(buildNotification("Running · ${formatElapsed(secs)}"))
                delay(1000)
            }
        }
    }

    private fun buildNotification(status: String): Notification {
        val open = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val stop = PendingIntent.getService(
            this,
            1,
            Intent(this, ResponderService::class.java).apply { action = ACTION_STOP },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        return NotificationCompat.Builder(this, CHANNEL)
            .setSmallIcon(R.drawable.ic_stat_responder)
            .setContentTitle("Responder NG · $label")
            .setContentText(status)
            .setContentIntent(open)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setShowWhen(false)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .addAction(0, "STOP", stop)
            .build()
    }

    private fun notify(notification: Notification) {
        runCatching {
            getSystemService(NotificationManager::class.java).notify(NOTIF_ID, notification)
        }
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL,
                "Responder session",
                NotificationManager.IMPORTANCE_LOW,
            ).apply {
                description = "Shows the active Responder-NG session"
                setShowBadge(false)
            }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun stopForegroundCompat() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            @Suppress("DEPRECATION")
            stopForeground(true)
        }
    }

    private fun formatElapsed(total: Long): String {
        val h = total / 3600
        val m = (total % 3600) / 60
        val s = total % 60
        return if (h > 0) String.format(Locale.US, "%d:%02d:%02d", h, m, s)
        else String.format(Locale.US, "%02d:%02d", m, s)
    }

    override fun onDestroy() {
        stopProcess(quiet = true)
        scope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
