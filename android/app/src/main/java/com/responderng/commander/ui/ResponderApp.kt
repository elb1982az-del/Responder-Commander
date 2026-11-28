package com.responderng.commander.ui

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.responderng.commander.R
import com.responderng.commander.ResponderViewModel
import com.responderng.commander.data.AppState
import com.responderng.commander.data.Diagnostics
import com.responderng.commander.data.Notice
import com.responderng.commander.data.Tone
import com.responderng.commander.ui.components.Pill
import com.responderng.commander.ui.components.RadarScope
import com.responderng.commander.ui.screens.ConsoleScreen
import com.responderng.commander.ui.screens.ControlScreen
import com.responderng.commander.ui.screens.FilesScreen
import com.responderng.commander.ui.screens.SettingsScreen
import com.responderng.commander.ui.theme.Amber
import com.responderng.commander.ui.theme.Cyan
import com.responderng.commander.ui.theme.Danger
import com.responderng.commander.ui.theme.Ink
import com.responderng.commander.ui.theme.Line
import com.responderng.commander.ui.theme.Mist
import com.responderng.commander.ui.theme.MistDim
import com.responderng.commander.ui.theme.Mono
import com.responderng.commander.ui.theme.Neon
import com.responderng.commander.ui.theme.OnNeon
import com.responderng.commander.ui.theme.Panel as PanelColor
import com.responderng.commander.ui.theme.PanelHigh
import com.responderng.commander.ui.theme.ResponderTheme

@Composable
fun ResponderApp(vm: ResponderViewModel) {
    var accepted by rememberSaveable { mutableStateOf(vm.accepted()) }
    ResponderTheme {
        if (accepted) {
            MainScreen(vm)
        } else {
            GateScreen(
                onAccept = {
                    vm.accept()
                    accepted = true
                },
            )
        }
    }
}

@Composable
private fun GateScreen(onAccept: () -> Unit) {
    var checked by rememberSaveable { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF081712), Ink, Color(0xFF030706)),
                ),
            ),
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        listOf(Neon.copy(alpha = 0.08f), Color.Transparent),
                        radius = 900f,
                    ),
                ),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(Modifier.size(190.dp)) {
                RadarScope(active = false, alert = false, modifier = Modifier.fillMaxSize())
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "RESPONDER",
                color = Mist,
                fontSize = 30.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 6.sp,
            )
            Text(
                "// NG · DECEPTION CONSOLE",
                color = Neon,
                fontFamily = Mono,
                fontSize = 9.sp,
                letterSpacing = 2.4.sp,
            )

            Spacer(Modifier.height(26.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Danger.copy(alpha = 0.08f))
                    .border(1.5.dp, Danger.copy(alpha = 0.75f), RoundedCornerShape(14.dp))
                    .padding(16.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Warning, null, tint = Danger, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "MISSION BRIEF",
                        color = Danger,
                        fontFamily = Mono,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp,
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    stringResource(R.string.disclaimer),
                    color = Mist,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 20.sp,
                )
            }

            Spacer(Modifier.height(20.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { checked = !checked }
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(
                    checked = checked,
                    onCheckedChange = { checked = it },
                    colors = CheckboxDefaults.colors(
                        checkedColor = Neon,
                        uncheckedColor = MistDim,
                        checkmarkColor = OnNeon,
                    ),
                )
                Text(
                    "I understand that I am solely responsible for how I use this tool, " +
                        "and that I will only target networks I own or am explicitly authorized to test.",
                    color = MistDim,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                )
            }

            Spacer(Modifier.height(14.dp))

            Button(
                onClick = onAccept,
                enabled = checked,
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Neon,
                    contentColor = OnNeon,
                    disabledContainerColor = Line.copy(alpha = 0.5f),
                    disabledContentColor = MistDim,
                ),
            ) {
                Text(
                    "AUTHORIZE & ARM",
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.4.sp,
                    fontSize = 13.sp,
                )
            }

            Spacer(Modifier.height(18.dp))
            Text(
                "Root → Kali chroot → Responder-NG\nNo cloud. No telemetry. Nothing leaves this device.",
                color = MistDim,
                fontFamily = Mono,
                fontSize = 9.sp,
                textAlign = TextAlign.Center,
                lineHeight = 15.sp,
            )
        }
    }
}

private data class Tab(val label: String, val icon: ImageVector)

@Composable
private fun MainScreen(vm: ResponderViewModel) {
    val state by vm.state.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableStateOf(0) }
    val tabs = listOf(
        Tab("CONTROL", Icons.Filled.Bolt),
        Tab("CONSOLE", Icons.AutoMirrored.Filled.List),
        Tab("FILES", Icons.Filled.Folder),
        Tab("SETTINGS", Icons.Filled.Settings),
    )

    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            NavigationBar(containerColor = PanelColor, tonalElevation = 0.dp) {
                tabs.forEachIndexed { index, item ->
                    NavigationBarItem(
                        selected = tab == index,
                        onClick = { tab = index },
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = {
                            Text(
                                item.label,
                                fontFamily = Mono,
                                fontSize = 8.sp,
                                letterSpacing = 0.8.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Neon,
                            selectedTextColor = Neon,
                            indicatorColor = Neon.copy(alpha = 0.14f),
                            unselectedIconColor = MistDim,
                            unselectedTextColor = MistDim,
                        ),
                    )
                }
            }
        },
    ) { padding ->
        Box(
            Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF07120E), Ink, Color(0xFF030705)))),
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            listOf(Neon.copy(alpha = 0.05f), Color.Transparent),
                            radius = 1000f,
                        ),
                    ),
            )
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .statusBarsPadding(),
            ) {
                TopBar(state)
                Box(Modifier.weight(1f)) {
                    when (tab) {
                        0 -> ControlScreen(vm, state) { tab = 1 }
                        1 -> ConsoleScreen(state, vm)
                        2 -> FilesScreen(state, vm)
                        else -> SettingsScreen(state, vm)
                    }
                }
            }
            state.notice?.let { notice ->
                NoticeBanner(notice) { vm.dismissNotice() }
            }
        }
    }
}

@Composable
private fun TopBar(state: AppState) {
    val running = state.run.running || state.run.starting
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                "RESPONDER",
                color = Mist,
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 3.sp,
            )
            Text(
                "DECEPTION CONSOLE",
                color = Neon,
                fontFamily = Mono,
                fontSize = 8.sp,
                letterSpacing = 2.sp,
            )
        }
        if (state.diag.root == Diagnostics.Check.FAIL) {
            Pill("NO ROOT", Danger, filled = true)
        } else {
            Pill(
                if (running) "LIVE" else "IDLE",
                if (running) Neon else MistDim,
                filled = running,
            )
        }
    }
}

@Composable
private fun NoticeBanner(notice: Notice, onDismiss: () -> Unit) {
    val color = when (notice.tone) {
        Tone.INFO -> Cyan
        Tone.WARN -> Amber
        Tone.ERROR -> Danger
        Tone.SUCCESS -> Neon
    }
    Box(
        Modifier.fillMaxSize().padding(16.dp),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(PanelHigh)
                .border(1.dp, color.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                .clickable(onClick = onDismiss)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(color))
            Spacer(Modifier.width(10.dp))
            Text(
                notice.text,
                color = Mist,
                fontSize = 12.sp,
                modifier = Modifier.weight(1f),
            )
            Text(
                "DISMISS",
                color = color,
                fontFamily = Mono,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
            )
        }
    }
}
