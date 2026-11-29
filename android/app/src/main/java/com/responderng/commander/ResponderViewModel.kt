package com.responderng.commander

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.responderng.commander.data.Diagnostics
import com.responderng.commander.data.ResponderConfig
import com.responderng.commander.data.ResponderRepository
import com.responderng.commander.data.RunMode
import com.responderng.commander.data.RunState
import com.responderng.commander.data.Tone
import com.responderng.commander.root.Chroot
import com.responderng.commander.root.Commands
import com.responderng.commander.root.RootShell
import com.responderng.commander.service.ResponderService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ResponderViewModel(app: Application) : AndroidViewModel(app) {

    val state = ResponderRepository.state

    init {
        ResponderRepository.init(app)
        boot()
    }

    fun boot() {
        viewModelScope.launch(Dispatchers.IO) { runDiagnostics() }
    }

    private suspend fun runDiagnostics() {
        ResponderRepository.update {
            it.copy(diag = it.diag.copy(root = Diagnostics.Check.RUNNING))
        }
        val root = RootShell.run("id", 30_000)
        val rootOk = root.out.contains("uid=0")
        ResponderRepository.update {
            it.copy(diag = it.diag.copy(root = if (rootOk) Diagnostics.Check.OK else Diagnostics.Check.FAIL))
        }
        if (!rootOk) {
            ResponderRepository.notice("Root not granted. Open Magisk and allow Responder NG.", Tone.ERROR)
            return
        }

        val roots = Chroot.detectRoots()
        val current = ResponderRepository.state.value.config
        val savedRoot = current.chrootRoot
        val rootPath = when {
            savedRoot.isNotBlank() && Chroot.validateRoot(savedRoot) -> savedRoot
            roots.isNotEmpty() -> roots.first()
            savedRoot.isNotBlank() -> savedRoot
            else -> "/data/local/nhsystem/kali-arm64"
        }
        val chrootOk = Chroot.validateRoot(rootPath)
        val dirs = Chroot.detectResponderDirs(rootPath)
        val savedDir = current.responderDir
        // Never trust a saved path blindly: a stale/garbage value (e.g. an
        // error line captured by an older build) must fall back to detection.
        val dirPath = when {
            savedDir.isNotBlank() && Chroot.validateResponder(rootPath, savedDir) -> savedDir
            dirs.isNotEmpty() -> dirs.first()
            savedDir.isNotBlank() -> savedDir
            else -> "/root/Responder-NG"
        }
        val responderOk = Chroot.validateResponder(rootPath, dirPath)
        val ifaces = Chroot.listIfaces()
        val iface = current.iface.ifBlank {
            ifaces.firstOrNull { it.uplink }?.name ?: ifaces.firstOrNull()?.name ?: "wlan0"
        }

        ResponderRepository.saveConfig(
            current.copy(chrootRoot = rootPath, responderDir = dirPath, iface = iface)
        )
        ResponderRepository.update {
            it.copy(
                booted = true,
                ifaces = ifaces,
                detectedRoots = roots,
                detectedDirs = dirs,
                diag = it.diag.copy(
                    chroot = if (chrootOk) Diagnostics.Check.OK else Diagnostics.Check.FAIL,
                    responder = if (responderOk) Diagnostics.Check.OK else Diagnostics.Check.FAIL,
                    interfaces = if (ifaces.isNotEmpty()) Diagnostics.Check.OK else Diagnostics.Check.FAIL,
                ),
            )
        }
        refreshFilesInternal()
    }

    fun start() {
        val snapshot = ResponderRepository.state.value
        if (snapshot.run.running || snapshot.run.starting) return
        val cfg = snapshot.config
        if (cfg.chrootRoot.isBlank() || cfg.responderDir.isBlank() || cfg.iface.isBlank()) {
            ResponderRepository.notice(
                "Finish setup first: chroot, Responder directory and interface.",
                Tone.WARN,
            )
            return
        }
        ResponderRepository.update { it.copy(run = RunState(starting = true)) }
        ResponderService.start(
            getApplication(),
            Commands.start(cfg),
            Commands.label(cfg),
            Commands.stop(cfg),
        )
    }

    fun stop() {
        ResponderService.stop(getApplication())
        ResponderRepository.update { it.copy(run = RunState()) }
    }

    fun restart() {
        viewModelScope.launch {
            stop()
            delay(900)
            start()
        }
    }

    fun setMode(mode: RunMode) = updateConfig { it.copy(mode = mode) }
    fun setIface(iface: String) = updateConfig { it.copy(iface = iface) }
    fun setVerbose(value: Boolean) = updateConfig { it.copy(verbose = value) }
    fun setDhcp(value: Boolean) = updateConfig { it.copy(dhcp = value) }
    fun setExtraArgs(value: String) = updateConfig { it.copy(extraArgs = value) }
    fun setChroot(value: String) = updateConfig { it.copy(chrootRoot = value) }
    fun setResponderDir(value: String) = updateConfig { it.copy(responderDir = value) }

    private fun updateConfig(block: (ResponderConfig) -> ResponderConfig) {
        ResponderRepository.saveConfig(block(ResponderRepository.state.value.config))
    }

    fun refreshIfaces() {
        viewModelScope.launch(Dispatchers.IO) {
            val ifaces = Chroot.listIfaces()
            ResponderRepository.update { it.copy(ifaces = ifaces) }
        }
    }

    fun refreshFiles() {
        viewModelScope.launch(Dispatchers.IO) { refreshFilesInternal() }
    }

    private suspend fun refreshFilesInternal() {
        val cfg = ResponderRepository.state.value.config
        if (cfg.chrootRoot.isBlank() || cfg.responderDir.isBlank()) return
        val files = Chroot.listFiles(cfg.chrootRoot, "${cfg.responderDir}/logs")
        ResponderRepository.update { it.copy(files = files) }
    }

    fun readFile(path: String, onLoaded: (String) -> Unit) {
        viewModelScope.launch {
            val cfg = ResponderRepository.state.value.config
            val text = withContext(Dispatchers.IO) { Chroot.readText(cfg.chrootRoot, path) }
            onLoaded(text)
        }
    }

    fun clearLogs() = ResponderRepository.clearLogs()
    fun dismissNotice() = ResponderRepository.dismissNotice()
    fun notice(text: String, tone: Tone = Tone.INFO) = ResponderRepository.notice(text, tone)
    fun accept() = ResponderRepository.accept()
    fun accepted() = ResponderRepository.accepted()
}
