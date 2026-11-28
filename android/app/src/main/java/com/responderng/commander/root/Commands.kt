package com.responderng.commander.root

import com.responderng.commander.data.ResponderConfig
import com.responderng.commander.data.RunMode

object Commands {

    fun start(cfg: ResponderConfig): String {
        val args = buildList {
            add("-I")
            add(cfg.iface)
            if (cfg.mode == RunMode.ANALYZE) add("-A")
            if (cfg.verbose) add("-v")
            if (cfg.dhcp) add("-d")
            cfg.extraArgs.trim().takeIf { it.isNotEmpty() }?.let { add(it) }
        }.joinToString(" ")

        val inner = "cd ${RootShell.quote(cfg.responderDir)} && exec python3 -u Responder.py $args"
        return "chroot ${RootShell.quote(cfg.chrootRoot)} /bin/bash -lc ${RootShell.quote(inner)}"
    }

    fun stop(): String = "pkill -f Responder.py 2>/dev/null; true"

    fun label(cfg: ResponderConfig): String = "${cfg.mode.label} · ${cfg.iface}"
}
