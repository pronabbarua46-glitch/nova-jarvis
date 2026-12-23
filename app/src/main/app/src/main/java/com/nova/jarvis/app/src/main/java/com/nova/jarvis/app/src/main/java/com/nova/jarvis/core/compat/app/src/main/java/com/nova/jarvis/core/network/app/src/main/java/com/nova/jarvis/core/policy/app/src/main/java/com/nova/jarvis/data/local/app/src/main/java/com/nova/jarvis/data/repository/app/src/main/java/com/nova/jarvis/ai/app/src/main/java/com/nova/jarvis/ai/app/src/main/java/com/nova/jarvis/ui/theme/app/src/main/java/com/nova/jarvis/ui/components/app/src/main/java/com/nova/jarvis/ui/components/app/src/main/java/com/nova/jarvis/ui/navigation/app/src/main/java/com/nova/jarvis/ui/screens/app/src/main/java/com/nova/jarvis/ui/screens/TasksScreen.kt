package com.nova.jarvis.ui.screens

import android.Manifest
import android.widget.Toast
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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.nova.jarvis.AppContainer
import com.nova.jarvis.R
import com.nova.jarvis.core.policy.ActionPolicy
import com.nova.jarvis.core.policy.ActionRisk
import com.nova.jarvis.core.policy.AssistantAction
import com.nova.jarvis.data.local.TaskEntity
import com.nova.jarvis.ui.components.ConfirmDialog
import com.nova.jarvis.ui.components.rememberPermissionRequest
import com.nova.jarvis.ui.theme.NovaCyan
import com.nova.jarvis.ui.theme.NovaMuted
import com.nova.jarvis.ui.theme.NovaSurface
import com.nova.jarvis.ui.theme.NovaText
import kotlinx.coroutines.launch

@Composable
fun TasksScreen(container: AppContainer) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val tasks by container.tasks.observeTasks().collectAsState(initial = emptyList())
    var draft by rememberSaveable { mutableStateOf("") }
    var pendingDelete by remember { mutableStateOf<TaskEntity?>(null) }

    val requestMic = rememberPermissionRequest(
        permission = Manifest.permission.RECORD_AUDIO,
        title = stringResource(R.string.voice_permission_title),
        message = stringResource(R.string.voice_permission_body)
    ) { granted ->
        if (granted) Toast.makeText(context, R.string.voice_coming, Toast.LENGTH_SHORT).show()
    }

    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Text(
            stringResource(R.string.tasks_title),
            style = MaterialTheme.typography.headlineMedium,
            color = NovaCyan,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = draft,
            onValueChange = { draft = it },
            placeholder = { Text(stringResource(R.string.task_hint)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(onClick = { requestMic() }, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.voice))
            }
            Button(
                onClick = {
                    val title = draft
                    draft = ""
                    scope.launch { container.tasks.add(title) }
                },
                enabled = draft.isNotBlank(),
                modifier = Modifier.weight(1f)
            ) { Text(stringResource(R.string.add)) }
        }

        Spacer(Modifier.height(16.dp))

        if (tasks.isEmpty()) {
            Text(stringResource(R.string.task_empty), color = NovaMuted)
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(tasks, key = { it.id }) { task ->
                Card(colors = CardDefaults.cardColors(containerColor = NovaSurface), modifier = Modifier.fillMaxWidth()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                    ) {
                        Checkbox(
                            checked = task.isDone,
                            onCheckedChange = { done -> scope.launch { container.tasks.setDone(task, done) } }
                        )
                        Text(
                            task.title,
                            color = if (task.isDone) NovaMuted else NovaText,
                            textDecoration = if (task.isDone) TextDecoration.LineThrough else null,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = {
                            // Deletion is classified by policy. Non-safe actions always ask first.
                            if (ActionPolicy.riskOf(AssistantAction.DeleteItem) != ActionRisk.SAFE) {
                                pendingDelete = task
                            }
                        }) {
                            Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.delete))
                        }
                    }
                }
            }
        }
    }

    pendingDelete?.let { task ->
        ConfirmDialog(
            title = stringResource(R.string.delete_title),
            message = stringResource(R.string.delete_body) + "\n\n\"" + task.title + "\"",
            confirmText = stringResource(R.string.confirm),
            dismissText = stringResource(R.string.cancel),
            onConfirm = {
                pendingDelete = null
                scope.launch { container.tasks.delete(task.id) }
            },
            onDismiss = { pendingDelete = null }
        )
    }
}
