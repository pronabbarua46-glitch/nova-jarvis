package com.nova.jarvis.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nova.jarvis.AppContainer
import com.nova.jarvis.R
import com.nova.jarvis.core.policy.ActionPolicy
import com.nova.jarvis.core.policy.ActionRisk
import com.nova.jarvis.core.policy.AssistantAction
import com.nova.jarvis.data.local.NoteEntity
import com.nova.jarvis.ui.components.ConfirmDialog
import com.nova.jarvis.ui.theme.NovaCyan
import com.nova.jarvis.ui.theme.NovaMuted
import com.nova.jarvis.ui.theme.NovaSurface
import com.nova.jarvis.ui.theme.NovaText
import kotlinx.coroutines.launch

@Composable
fun NotesScreen(container: AppContainer) {
    val scope = rememberCoroutineScope()
    val notes by container.notes.observeNotes().collectAsState(initial = emptyList())
    var title by rememberSaveable { mutableStateOf("") }
    var body by rememberSaveable { mutableStateOf("") }
    var pendingDelete by remember { mutableStateOf<NoteEntity?>(null) }

    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Text(
            stringResource(R.string.notes_title),
            style = MaterialTheme.typography.headlineMedium,
            color = NovaCyan,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            placeholder = { Text(stringResource(R.string.note_title_hint)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = body,
            onValueChange = { body = it },
            placeholder = { Text(stringResource(R.string.note_body_hint)) },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2
        )
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Button(
                enabled = title.isNotBlank(),
                onClick = {
                    val t = title
                    val b = body
                    title = ""
                    body = ""
                    scope.launch { container.notes.add(t, b) }
                }
            ) { Text(stringResource(R.string.save)) }
        }

        Spacer(Modifier.height(16.dp))

        if (notes.isEmpty()) {
            Text(stringResource(R.string.notes_empty), color = NovaMuted)
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(notes, key = { it.id }) { note ->
                Card(colors = CardDefaults.cardColors(containerColor = NovaSurface), modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.Top, modifier = Modifier.padding(12.dp)) {
                        Column(Modifier.weight(1f)) {
                            Text(note.title, color = NovaText, fontWeight = FontWeight.SemiBold)
                            if (note.body.isNotBlank()) Text(note.body, color = NovaMuted, maxLines = 3)
                        }
                        IconButton(onClick = {
                            if (ActionPolicy.riskOf(AssistantAction.DeleteItem) != ActionRisk.SAFE) {
                                pendingDelete = note
                            }
                        }) {
                            Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.delete))
                        }
                    }
                }
            }
        }
    }

    pendingDelete?.let { note ->
        ConfirmDialog(
            title = stringResource(R.string.delete_title),
            message = stringResource(R.string.delete_body) + "\n\n\"" + note.title + "\"",
            confirmText = stringResource(R.string.confirm),
            dismissText = stringResource(R.string.cancel),
            onConfirm = {
                pendingDelete = null
                scope.launch { container.notes.delete(note.id) }
            },
            onDismiss = { pendingDelete = null }
        )
    }
}
