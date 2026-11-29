package com.responderng.commander.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.responderng.commander.ResponderViewModel
import com.responderng.commander.data.AppState
import com.responderng.commander.data.Diagnostics
import com.responderng.commander.data.RunMode
import com.responderng.commander.ui.components.DiagChip
import com.responderng.commander.ui.components.GhostButton
import com.responderng.commander.ui.components.GlowActionButton
import com.responderng.commander.ui.components.Hint
import com.responderng.commander.ui.components.KeyValue
import com.responderng.commander.ui.components.MonoText
import com.responderng.commander.ui.components.NeonToggle
import com.responderng.commander.ui.components.Panel
import com.responderng.commander.ui.components.Pill
import com.responderng.commander.ui.components.RadarScope
import com.responderng.commander.ui.components.SectionLabel
import com.responderng.commander.ui.components.Segmented
import com.responderng.commander.ui.fmtDuration
import com.responderng.commander.ui.theme.Amber
import com.responderng.commander.ui.theme.Cyan
import com.responderng.commander.ui.theme.Danger
import com.responderng.commander.ui.theme.Ink
import com.responderng.commander.ui.theme.Line
import com.responderng.commander.ui.theme.Mist
import com.responderng.commander.ui.theme.MistDim
import com.responderng.commander.ui.theme.Mono
import com.responderng.commander.ui.theme.Neon
import com.responderng.commander.ui.theme.Panel as PanelColor
import com.responderng.commander.ui.theme.PanelHigh
import com.responderng.commander.ui.theme.Plasma
import kotlinx.coroutines.delay

@Composable
fun ControlScreen(
    vm: ResponderViewModel,
    state: AppState,
    onOpenConsole: () -> Unit,
) {
    val running = state.run.running || state.run.starting
    val uplink = state.ifaces.firstOrNull { it.uplink }?.name
    val poisonOnUplink = state.config.mode == RunMode.POISON && state.config.iface == uplink
    var confirmPoison by remember { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 6.dp),
    ) {
        Hero(state)
        Spacer(Modifier.height(14.dp))

        GlowActionButton(
            text = when {
                state.run.starting -> "ARMING…"
                running -> "STOP SESSION"
                else -> "START SESSION"
            },
            icon = if (running) Icons.Filled.Stop else Icons.Filled.PlayArrow,
            active = running,
            enabled = !state.run.starting,
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                if (running) vm.stop()
                else if (poisonOnUplink) confirmPoison = true
                else vm.start()
            },
        )

        if (running) {
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GhostButton("RESTART", Icons.Filled.Refresh, Modifier.weight(1f)) { vm.restart() }
                GhostButton("CONSOLE", Icons.Filled.KeyboardArrowRight, Modifier.weight(1f), onClick = onOpenConsole)
            }
        }

        Spacer(Modifier.height(18.dp))
        SectionLabel("TARGET")
        Spacer(Modifier.height(8.dp))
        Panel {
            InterfacePicker(state, vm)
            Spacer(Modifier.height(12.dp))
            MonoText("MODE", color = MistDim, size = 9)
            Spacer(Modifier.height(6.dp))
            Segmented(
                options = listOf(RunMode.ANALYZE to "ANALYZE", RunMode.POISON to "POISON"),
                selected = state.config.mode,
                onSelect = vm::setMode,
            )
            Spacer(Modifier.height(6.dp))
            Hint(
                if (state.config.mode == RunMode.ANALYZE)
                    "Passive. Listens and logs without answering queries."
                else
                    "Active. Answers LLMNR, NBT-NS and mDNS to capture credentials.",
            )
            Spacer(Modifier.height(8.dp))
            NeonToggle("Verbose output", state.config.verbose, vm::setVerbose, "Stream every event to the console")
            NeonToggle(
                "DHCP poisoning",
                state.config.dhcp && state.config.mode == RunMode.POISON,
                vm::setDhcp,
                if (state.config.mode == RunMode.POISON) "Inject WPAD in DHCP replies"
                else "Active only in POISON mode",
                enabled = state.config.mode == RunMode.POISON,
            )
        }

        if (poisonOnUplink) {
            Spacer(Modifier.height(12.dp))
            Panel(accent = Danger) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Warning, null, tint = Danger, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("UPLINK WARNING", color = Danger, fontFamily = Mono, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "${state.config.iface} carries this phone's internet. Poisoning it will disrupt the LAN and may take this device offline.",
                    color = Mist, fontSize = 12.sp, lineHeight = 17.sp,
                )
            }
        }

        Spacer(Modifier.height(18.dp))
        SectionLabel("SYSTEM CHECK")
        Spacer(Modifier.height(8.dp))
        Panel {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                DiagChip("ROOT", state.diag.root)
                DiagChip("CHROOT", state.diag.chroot)
                DiagChip("ENGINE", state.diag.responder)
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                DiagChip("NICS", state.diag.interfaces)
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GhostButton("RECHECK", Icons.Filled.Refresh, Modifier.weight(1f)) { vm.boot() }
                GhostButton("NICS", Icons.Filled.NetworkCheck, Modifier.weight(1f)) { vm.refreshIfaces() }
            }
            if (state.diag.root == Diagnostics.Check.FAIL) {
                Spacer(Modifier.height(8.dp))
                Hint("Root denied. Open Magisk → Superuser and allow Responder NG, then recheck.", Danger)
            }
        }

        Spacer(Modifier.height(18.dp))
        SectionLabel("SESSION")
        Spacer(Modifier.height(8.dp))
        Panel {
            KeyValue("CHROOT", state.config.chrootRoot.ifBlank { "not set" })
            KeyValue("ENGINE", state.config.responderDir.ifBlank { "not set" })
            KeyValue("MODE", state.config.mode.label, if (state.config.mode == RunMode.POISON) Plasma else Cyan)
            KeyValue("NIC", state.config.iface.ifBlank { "not set" })
            val mac = state.ifaces.firstOrNull { it.name == state.config.iface }?.mac
            KeyValue("MAC", mac ?: "—")
            if (state.run.exitCode != null) {
                KeyValue("EXIT", state.run.exitCode.toString(), if (state.run.exitCode == 0) Neon else Danger)
            }
            state.run.lastError?.let { KeyValue("ERROR", it, Danger) }
        }

        Spacer(Modifier.height(24.dp))
    }

    if (confirmPoison) {
        AlertDialog(
            onDismissRequest = { confirmPoison = false },
            containerColor = PanelColor,
            title = {
                Text("POISON THE UPLINK?", color = Danger, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
            },
            text = {
                Text(
                    "${state.config.iface} is the interface carrying this phone's internet. " +
                        "Active poisoning can knock this device and other hosts off the network.\n\n" +
                        "Only continue on a network you own or have explicit written authorization to test.",
                    color = Mist, fontSize = 13.sp, lineHeight = 19.sp,
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmPoison = false
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    vm.start()
                }) {
                    Text("START ANYWAY", color = Danger, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmPoison = false }) {
                    Text("CANCEL", color = MistDim)
                }
            },
        )
    }
}

@Composable
private fun Hero(state: AppState) {
    val running = state.run.running || state.run.starting
    val poison = state.config.mode == RunMode.POISON
    val accent = when {
        poison && running -> Plasma
        running -> Neon
        else -> Cyan
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(258.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.radialGradient(listOf(accent.copy(alpha = 0.16f), PanelColor), radius = 760f))
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(20.dp)),
    ) {
        RadarScope(
            active = running,
            alert = poison && running,
            modifier = Modifier.fillMaxSize().padding(14.dp),
        )
        Column(
            modifier = Modifier.fillMaxSize().padding(18.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column {
                    Text("RESPONDER", color = Mist, fontSize = 22.sp, fontWeight = FontWeight.Black, letterSpacing = 4.sp)
                    Text("// NG", color = accent, fontFamily = Mono, fontSize = 12.sp, letterSpacing = 6.sp)
                }
                Pill(
                    if (running) (if (poison) "DECEIVING" else "LISTENING") else "IDLE",
                    accent,
                    filled = running,
                )
            }
            Column {
                Text(
                    when {
                        state.run.starting -> "ARMING"
                        running && poison -> "POISONING"
                        running -> "ANALYZING"
                        else -> "STANDBY"
                    },
                    color = accent,
                    fontFamily = Mono,
                    fontSize = 11.sp,
                    letterSpacing = 3.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    when {
                        state.run.starting -> "Entering chroot…"
                        running -> "${state.config.mode.label} on ${state.config.iface}"
                        else -> "Radar idle · no packets poisoned"
                    },
                    color = Mist,
                    fontSize = 13.sp,
                )
                if (running) {
                    Spacer(Modifier.height(6.dp))
                    LiveUptime(state.run.startedAt)
                }
            }
        }
    }
}

@Composable
private fun LiveUptime(startedAt: Long?) {
    var now by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(startedAt) {
        while (startedAt != null) {
            now = System.currentTimeMillis()
            delay(1000)
        }
    }
    val secs = startedAt?.let { ((now - it) / 1000).coerceAtLeast(0) } ?: 0
    MonoText("UPTIME  ${fmtDuration(secs)}", color = MistDim, size = 10)
}

@Composable
private fun InterfacePicker(state: AppState, vm: ResponderViewModel) {
    var expanded by remember { mutableStateOf(false) }
    val selected = state.ifaces.firstOrNull { it.name == state.config.iface }

    Box {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(11.dp))
                .background(Ink)
                .border(1.dp, Line, RoundedCornerShape(11.dp))
                .clickable { expanded = true }
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Filled.NetworkCheck, null, tint = Cyan, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                MonoText("INTERFACE", color = MistDim, size = 8)
                Text(
                    state.config.iface.ifBlank { "select an interface" },
                    color = Mist,
                    fontFamily = Mono,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (selected?.uplink == true) Pill("UPLINK", Amber)
            IconButton(onClick = { vm.refreshIfaces() }) {
                Icon(Icons.Filled.Refresh, null, tint = MistDim, modifier = Modifier.size(17.dp))
            }
            Icon(Icons.Filled.ArrowDropDown, null, tint = MistDim)
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = PanelHigh,
        ) {
            if (state.ifaces.isEmpty()) {
                DropdownMenuItem(
                    text = { Text("No interfaces detected — tap refresh", color = MistDim, fontSize = 12.sp) },
                    onClick = { expanded = false },
                )
            }
            state.ifaces.forEach { iface ->
                DropdownMenuItem(
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            MonoText(iface.name, Mist, 13)
                            Spacer(Modifier.width(8.dp))
                            if (iface.uplink) Pill("UPLINK", Amber)
                            Spacer(Modifier.width(8.dp))
                            MonoText(iface.mac ?: "", MistDim, 8)
                        }
                    },
                    onClick = {
                        vm.setIface(iface.name)
                        expanded = false
                    },
                )
            }
        }
    }
}
