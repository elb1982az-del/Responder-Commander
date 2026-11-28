package com.responderng.commander.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.responderng.commander.ResponderViewModel
import com.responderng.commander.data.AppState
import com.responderng.commander.data.LogLevel
import com.responderng.commander.data.LogLine
import com.responderng.commander.ui.components.EmptyState
import com.responderng.commander.ui.components.GhostButton
import com.responderng.commander.ui.components.Pill
import com.responderng.commander.ui.components.SectionLabel
import com.responderng.commander.ui.theme.Amber
import com.responderng.commander.ui.theme.Cyan
import com.responderng.commander.ui.theme.Danger
import com.responderng.commander.ui.theme.Ink
import com.responderng.commander.ui.theme.Line
import com.responderng.commander.ui.theme.Mist
import com.responderng.commander.ui.theme.MistDim
import com.responderng.commander.ui.theme.Mono
import com.responderng.commander.ui.theme.Neon

@Composable
fun ConsoleScreen(state: AppState, vm: ResponderViewModel) {
    var autoScroll by rememberSaveable { mutableStateOf(true) }
    val listState = rememberLazyListState()
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    LaunchedEffect(state.logs.size, autoScroll) {
        if (autoScroll && state.logs.isNotEmpty()) {
            listState.animateScrollToItem(state.logs.lastIndex)
        }
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SectionLabel("LIVE CONSOLE", Modifier.weight(1f)) {
                Pill("${state.logs.size} LINES", MistDim)
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GhostButton(
                if (autoScroll) "PAUSE" else "FOLLOW",
                if (autoScroll) Icons.Filled.Pause else Icons.Filled.ArrowDownward,
                Modifier.weight(1f),
            ) { autoScroll = !autoScroll }
            GhostButton("CLEAR", Icons.Filled.Delete, Modifier.weight(1f)) { vm.clearLogs() }
            GhostButton("COPY", Icons.Filled.ContentCopy, Modifier.weight(1f)) {
                clipboard.setText(AnnotatedString(consoleText(state)))
            }
            GhostButton("SHARE", Icons.Filled.Share, Modifier.weight(1f)) {
                shareText(context, "Responder NG console", consoleText(state))
            }
        }
        Spacer(Modifier.height(10.dp))
        Box(
            Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(14.dp))
                .background(Ink)
                .border(1.dp, Line, RoundedCornerShape(14.dp)),
        ) {
            if (state.logs.isEmpty()) {
                EmptyState(
                    icon = Icons.Filled.List,
                    title = "Console is quiet",
                    body = "Start a session. Responder's output streams here in real time — every query, answer and capture.",
                )
            } else {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(10.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    items(state.logs, key = { it.seq }) { line -> LogRow(line) }
                }
            }
        }
    }
}

@Composable
private fun LogRow(line: LogLine) {
    val color = when (line.level) {
        LogLevel.ERROR -> Danger
        LogLevel.WARN -> Amber
        LogLevel.HIT -> Neon
        LogLevel.DEBUG -> MistDim
        LogLevel.INFO -> Mist
    }
    Row(Modifier.fillMaxWidth()) {
        Text(
            line.time,
            color = MistDim.copy(alpha = 0.7f),
            fontFamily = Mono,
            fontSize = 9.sp,
            modifier = Modifier.width(54.dp),
        )
        Box(
            Modifier
                .padding(top = 5.dp)
                .size(4.dp)
                .clip(CircleShape)
                .background(color),
        )
        Spacer(Modifier.width(6.dp))
        Text(
            line.text,
            color = color,
            fontFamily = Mono,
            fontSize = 10.sp,
            lineHeight = 14.sp,
            fontWeight = if (line.level == LogLevel.HIT) FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier.weight(1f),
        )
    }
}

private fun consoleText(state: AppState): String =
    state.logs.joinToString("\n") { "${it.time}  ${it.text}" }

private fun shareText(context: Context, title: String, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TITLE, title)
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, title))
}
