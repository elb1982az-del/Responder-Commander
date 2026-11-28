package com.responderng.commander.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.responderng.commander.ResponderViewModel
import com.responderng.commander.data.AppState
import com.responderng.commander.data.SessionFile
import com.responderng.commander.ui.components.EmptyState
import com.responderng.commander.ui.components.Hint
import com.responderng.commander.ui.components.MonoText
import com.responderng.commander.ui.components.Panel
import com.responderng.commander.ui.components.SectionLabel
import com.responderng.commander.ui.fmtBytes
import com.responderng.commander.ui.fmtDate
import com.responderng.commander.ui.theme.Cyan
import com.responderng.commander.ui.theme.Mist
import com.responderng.commander.ui.theme.MistDim
import com.responderng.commander.ui.theme.Mono
import com.responderng.commander.ui.theme.Neon
import com.responderng.commander.ui.theme.Panel as PanelColor

@Composable
fun FilesScreen(state: AppState, vm: ResponderViewModel) {
    var selected by remember { mutableStateOf<SessionFile?>(null) }
    var content by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    val context = LocalContext.current

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SectionLabel("SESSION ARTIFACTS", Modifier.weight(1f))
            IconButton(onClick = { vm.refreshFiles() }) {
                Icon(Icons.Filled.Refresh, null, tint = Neon)
            }
        }
        Hint("Responder writes its session log and captured hashes under ${state.config.responderDir.ifBlank { "the Responder directory" }}/logs.")
        Spacer(Modifier.height(10.dp))

        if (state.files.isEmpty()) {
            EmptyState(
                icon = Icons.Filled.Folder,
                title = "No artifacts yet",
                body = "Start a session, then pull to refresh. Session logs, hashes and captured data will appear here.",
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.files, key = { it.path }) { file ->
                    Panel(onClick = {
                        selected = file
                        content = ""
                        loading = true
                        vm.readFile(file.path) {
                            content = it
                            loading = false
                        }
                    }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Description, null, tint = Cyan, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    file.name,
                                    color = Mist,
                                    fontFamily = Mono,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    "${fmtBytes(file.size)} · ${fmtDate(file.modified)}",
                                    color = MistDim,
                                    fontSize = 10.sp,
                                )
                            }
                            Icon(Icons.Filled.KeyboardArrowRight, null, tint = MistDim)
                        }
                    }
                }
            }
        }
    }

    val file = selected
    if (file != null) {
        AlertDialog(
            onDismissRequest = { selected = null },
            containerColor = PanelColor,
            title = {
                Text(file.name, color = Neon, fontFamily = Mono, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            },
            text = {
                Box(Modifier.fillMaxWidth().heightIn(max = 430.dp)) {
                    if (loading) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = Neon)
                        }
                    } else {
                        SelectionContainer {
                            Text(
                                content.ifBlank { "(empty)" },
                                color = Mist,
                                fontFamily = Mono,
                                fontSize = 9.sp,
                                lineHeight = 13.sp,
                                modifier = Modifier.verticalScroll(rememberScrollState()),
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selected = null }) {
                    Text("CLOSE", color = Neon, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { shareText(context, file.name, content) }) {
                    Text("SHARE", color = Cyan)
                }
            },
        )
    }
}

private fun shareText(context: Context, title: String, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TITLE, title)
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, title))
}
