package com.responderng.commander.data

import android.content.Context

class AppPrefs(context: Context) {

    private val sp = context.getSharedPreferences("responder_ng", Context.MODE_PRIVATE)

    var accepted: Boolean
        get() = sp.getBoolean("accepted", false)
        set(value) {
            sp.edit().putBoolean("accepted", value).apply()
        }

    fun loadConfig(): ResponderConfig = ResponderConfig(
        chrootRoot = sp.getString("chroot", "") ?: "",
        responderDir = sp.getString("dir", "") ?: "",
        iface = sp.getString("iface", "") ?: "",
        mode = runCatching {
            RunMode.valueOf(sp.getString("mode", RunMode.ANALYZE.name) ?: RunMode.ANALYZE.name)
        }.getOrDefault(RunMode.ANALYZE),
        verbose = sp.getBoolean("verbose", true),
        dhcp = sp.getBoolean("dhcp", false),
        extraArgs = sp.getString("extra", "") ?: "",
    )

    fun saveConfig(cfg: ResponderConfig) {
        sp.edit()
            .putString("chroot", cfg.chrootRoot)
            .putString("dir", cfg.responderDir)
            .putString("iface", cfg.iface)
            .putString("mode", cfg.mode.name)
            .putBoolean("verbose", cfg.verbose)
            .putBoolean("dhcp", cfg.dhcp)
            .putString("extra", cfg.extraArgs)
            .apply()
    }
}
