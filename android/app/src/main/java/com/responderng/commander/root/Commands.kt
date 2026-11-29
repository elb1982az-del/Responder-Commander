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
            // Responder-NG does NOT gate its DHCP poisoner on analyze mode, so
            // only pass -d when the user has explicitly chosen POISON.
            if (cfg.mode == RunMode.POISON && cfg.dhcp) add("-d")
            cfg.extraArgs.trim().takeIf { it.isNotEmpty() }?.let { add(it) }
        }.joinToString(" ")

        // Use a non-login shell with an explicit PATH: the chroot's /etc/profile
        // calls `id`, which resolves to Android's /system/bin/id when the
        // caller's PATH is Android's, and fails noisily inside the chroot.
        val inner = "export PATH=/usr/local/sbin:/usr/local/bin:/usr/sbin:/usr/bin:/sbin:/bin; " +
            "cd ${RootShell.quote(cfg.responderDir)} && exec python3 -u Responder.py $args"
        return "chroot ${RootShell.quote(cfg.chrootRoot)} /bin/bash -c ${RootShell.quote(inner)}"
    }

    fun stop(cfg: ResponderConfig): String =
        "chroot ${RootShell.quote(cfg.chrootRoot)} /bin/bash -c 'pkill -f Responder.py 2>/dev/null; true' 2>/dev/null; true"

    fun label(cfg: ResponderConfig): String = "${cfg.mode.label} · ${cfg.iface}"
}
