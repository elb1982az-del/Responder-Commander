package com.responderng.commander.root

import com.responderng.commander.data.Iface
import com.responderng.commander.data.SessionFile

/**
 * Everything here runs through [RootShell] because the app cannot see the
 * chroot filesystem directly. Commands are read-only except for the service.
 */
object Chroot {

    private fun lines(raw: String): List<String> =
        raw.lineSequence().map { it.trim() }.filter { it.isNotEmpty() }.toList()

    /**
     * Detection output is tagged with a sentinel and stderr is discarded: the
     * chroot's /etc/profile can emit messages like
     * "/etc/profile: line 4: /system/bin/id: cannot execute" when the caller's
     * PATH points at Android binaries. Those lines start with "/" and would
     * otherwise be mistaken for paths.
     */
    fun detectRoots(): List<String> {
        val script = "for d in /data/local/nhsystem/kali-arm64 /data/local/nhsystem/kali-armhf /data/local/nhsystem/*; do " +
            "[ -x \"\$d/bin/bash\" ] && printf 'NHROOT:%s\\n' \"\$d\"; done 2>/dev/null"
        return tagged(RootShell.run(script).out, "NHROOT:")
    }

    fun detectResponderDirs(root: String): List<String> {
        if (root.isBlank()) return emptyList()
        val script = "for d in /root/Responder-NG /Responder-NG /opt/Responder-NG " +
            "/usr/share/responder /root/responder /root/tools/Responder-NG; do " +
            "[ -f \"\$d/Responder.py\" ] && printf 'RSPDIR:%s\\n' \"\$d\"; done"
        val cmd = "chroot ${RootShell.quote(root)} /bin/bash -lc ${RootShell.quote(script)} 2>/dev/null"
        return tagged(RootShell.run(cmd).out, "RSPDIR:")
    }

    /** Keep only sentinel-tagged lines, then sanity-check the path itself. */
    private fun tagged(raw: String, prefix: String): List<String> =
        lines(raw)
            .filter { it.startsWith(prefix) }
            .map { it.removePrefix(prefix).trim() }
            .filter { it.startsWith("/") && !it.contains(":") && !it.contains(" ") }
            .distinct()

    fun validateRoot(root: String): Boolean {
        if (root.isBlank()) return false
        val result = RootShell.run(
            "chroot ${RootShell.quote(root)} /bin/bash -lc 'echo ok' 2>/dev/null",
            20_000,
        )
        return result.out.contains("ok")
    }

    fun validateResponder(root: String, dir: String): Boolean {
        if (root.isBlank() || dir.isBlank()) return false
        val script = "[ -f ${RootShell.quote(dir)}/Responder.py ] && echo ok"
        val cmd = "chroot ${RootShell.quote(root)} /bin/bash -lc ${RootShell.quote(script)} 2>/dev/null"
        return RootShell.run(cmd, 20_000).out.contains("ok")
    }

    fun listIfaces(): List<Iface> {
        val script = "for i in /sys/class/net/*; do n=\${i##*/}; [ \"\$n\" = lo ] && continue; " +
            "echo \"\$n|\$(cat \$i/address 2>/dev/null)|\$(cat \$i/operstate 2>/dev/null)\"; done"
        val raw = RootShell.run(script).out
        val uplink = Regex("dev\\s+(\\S+)")
            .find(RootShell.run("ip route show default 2>/dev/null").out)
            ?.groupValues?.get(1)

        return lines(raw).mapNotNull { line ->
            val parts = line.split("|")
            if (parts.size < 3) return@mapNotNull null
            val name = parts[0]
            val mac = parts[1].takeIf { it.isNotBlank() && it != "00:00:00:00:00:00" }
            Iface(
                name = name,
                up = parts[2].equals("up", ignoreCase = true),
                mac = mac,
                uplink = name == uplink,
            )
        }.sortedWith(compareByDescending<Iface> { it.uplink }.thenBy { it.name })
    }

    fun listFiles(root: String, dir: String): List<SessionFile> {
        if (root.isBlank() || dir.isBlank()) return emptyList()
        val script = "find ${RootShell.quote(dir)} -maxdepth 1 -type f -printf '%f|%s|%T@\\n' 2>/dev/null"
        val cmd = "chroot ${RootShell.quote(root)} /bin/bash -lc ${RootShell.quote(script)} 2>/dev/null"
        return lines(RootShell.run(cmd).out).mapNotNull { line ->
            val parts = line.split("|")
            if (parts.size < 3) return@mapNotNull null
            val size = parts[1].toLongOrNull() ?: return@mapNotNull null
            val secs = parts[2].toDoubleOrNull() ?: 0.0
            SessionFile(
                name = parts[0],
                path = "$dir/${parts[0]}",
                size = size,
                modified = (secs * 1000).toLong(),
            )
        }.sortedByDescending { it.modified }
    }

    fun readText(root: String, path: String, maxBytes: Int = 300_000): String {
        if (root.isBlank() || path.isBlank()) return ""
        val script = "head -c $maxBytes ${RootShell.quote(path)} 2>/dev/null"
        val cmd = "chroot ${RootShell.quote(root)} /bin/bash -lc ${RootShell.quote(script)} 2>/dev/null"
        return RootShell.run(cmd, 30_000).out
    }
}
