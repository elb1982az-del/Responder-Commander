package com.responderng.commander.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.responderng.commander.R
import com.responderng.commander.ResponderViewModel
import com.responderng.commander.data.AppState
import com.responderng.commander.data.Tone
import com.responderng.commander.ui.components.DiagRow
import com.responderng.commander.ui.components.GhostButton
import com.responderng.commander.ui.components.KeyValue
import com.responderng.commander.ui.components.Panel
import com.responderng.commander.ui.components.SectionLabel
import com.responderng.commander.ui.theme.Danger
import com.responderng.commander.ui.theme.Line
import com.responderng.commander.ui.theme.Mist
import com.responderng.commander.ui.theme.MistDim
import com.responderng.commander.ui.theme.Mono
import com.responderng.commander.ui.theme.Neon

@Composable
fun SettingsScreen(state: AppState, vm: ResponderViewModel) {
    var chroot by remember(state.config.chrootRoot) { mutableStateOf(state.config.chrootRoot) }
    var dir by remember(state.config.responderDir) { mutableStateOf(state.config.responderDir) }
    var extra by remember(state.config.extraArgs) { mutableStateOf(state.config.extraArgs) }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 6.dp),
    ) {
        SectionLabel("PATHS")
        Spacer(Modifier.height(8.dp))
        Panel {
            DarkField("CHROOT ROOT", chroot) { chroot = it }
            Spacer(Modifier.height(8.dp))
            DarkField("RESPONDER DIRECTORY", dir) { dir = it }
            Spacer(Modifier.height(8.dp))
            DarkField("EXTRA ARGUMENTS (optional)", extra) { extra = it }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GhostButton("SAVE", Icons.Filled.Check, Modifier.weight(1f)) {
                    vm.setChroot(chroot.trim())
                    vm.setResponderDir(dir.trim())
                    vm.setExtraArgs(extra.trim())
                    vm.notice("Configuration saved", Tone.SUCCESS)
                }
                GhostButton("REDETECT", Icons.Filled.Refresh, Modifier.weight(1f)) { vm.boot() }
            }
        }

        Spacer(Modifier.height(18.dp))
        SectionLabel("RUNTIME")
        Spacer(Modifier.height(8.dp))
        Panel {
            DiagRow("ROOT (MAGISK)", state.diag.root)
            DiagRow("CHROOT", state.diag.chroot)
            DiagRow("RESPONDER.PY", state.diag.responder)
            DiagRow("INTERFACES", state.diag.interfaces)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GhostButton("RECHECK", Icons.Filled.Refresh, Modifier.weight(1f)) { vm.boot() }
                GhostButton("REFRESH NICS", Icons.Filled.Refresh, Modifier.weight(1f)) { vm.refreshIfaces() }
            }
        }

        Spacer(Modifier.height(18.dp))
        SectionLabel("AUTHORIZATION")
        Spacer(Modifier.height(8.dp))
        Panel(accent = Danger.copy(alpha = 0.55f)) {
            Text(
                stringResource(R.string.disclaimer),
                color = Mist,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                fontWeight = FontWeight.Medium,
            )
        }

        Spacer(Modifier.height(18.dp))
        SectionLabel("ABOUT")
        Spacer(Modifier.height(8.dp))
        Panel {
            KeyValue("APP", "Responder NG 1.0.0")
            KeyValue("ENGINE", "Responder-NG 3.2.3.0-ng1")
            KeyValue("TRANSPORT", "Root → Kali chroot")
            KeyValue("CLOUD", "none", Neon)
            KeyValue("TELEMETRY", "none", Neon)
            Spacer(Modifier.height(8.dp))
            Text(
                "Built for authorized network security testing on rooted NetHunter devices. " +
                    "The app never uploads data; everything stays on this device.",
                color = MistDim,
                fontSize = 11.sp,
                lineHeight = 16.sp,
            )
        }

        Spacer(Modifier.height(28.dp))
    }
}

@Composable
private fun DarkField(label: String, value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label, fontFamily = Mono, fontSize = 9.sp, letterSpacing = 0.8.sp) },
        singleLine = true,
        textStyle = TextStyle(fontFamily = Mono, fontSize = 12.sp, color = Mist),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Neon,
            unfocusedBorderColor = Line,
            focusedLabelColor = Neon,
            unfocusedLabelColor = MistDim,
            cursorColor = Neon,
            focusedTextColor = Mist,
            unfocusedTextColor = Mist,
        ),
        modifier = Modifier.fillMaxWidth(),
    )
}
