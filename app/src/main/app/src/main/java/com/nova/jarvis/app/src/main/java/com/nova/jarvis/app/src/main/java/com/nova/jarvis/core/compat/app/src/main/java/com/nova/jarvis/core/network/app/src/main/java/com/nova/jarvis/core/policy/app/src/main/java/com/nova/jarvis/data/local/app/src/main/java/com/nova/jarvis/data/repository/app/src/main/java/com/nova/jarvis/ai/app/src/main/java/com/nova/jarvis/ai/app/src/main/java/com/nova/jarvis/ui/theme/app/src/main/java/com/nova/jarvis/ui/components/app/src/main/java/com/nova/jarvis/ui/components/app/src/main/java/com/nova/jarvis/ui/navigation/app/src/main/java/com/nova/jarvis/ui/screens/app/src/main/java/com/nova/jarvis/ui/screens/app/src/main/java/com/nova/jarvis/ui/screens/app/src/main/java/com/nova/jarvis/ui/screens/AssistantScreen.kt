package com.nova.jarvis.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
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
import com.nova.jarvis.ui.theme.NovaBlue
import com.nova.jarvis.ui.theme.NovaCyan
import com.nova.jarvis.ui.theme.NovaMuted
import com.nova.jarvis.ui.theme.NovaSurfaceVariant
import com.nova.jarvis.ui.theme.NovaText
import kotlinx.coroutines.launch

@Composable
fun AssistantScreen(container: AppContainer) {
    val scope = rememberCoroutineScope()
    var input by rememberSaveable { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    // Pair: (true = user message, false = NOVA reply)
    val chat = remember { mutableStateListOf<Pair<Boolean, String>>() }

    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Text(
            stringResource(R.string.assistant_title),
            style = MaterialTheme.typography.headlineMedium,
            color = NovaCyan,
            fontWeight = FontWeight.Bold
        )
        Text(stringResource(R.string.assistant_mode_offline), color = NovaMuted, style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(chat) { pair ->
                val fromUser = pair.first
                Box(
                    Modifier.fillMaxWidth(),
                    contentAlignment = if (fromUser) Alignment.CenterEnd else Alignment.CenterStart
                ) {
                    Surface(
                        color = if (fromUser) NovaBlue else NovaSurfaceVariant,
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(pair.second, color = NovaText, modifier = Modifier.padding(12.dp))
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text(stringResource(R.string.assistant_hint)) },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Button(
                enabled = !busy && input.isNotBlank(),
                onClick = {
                    val question = input.trim()
                    input = ""
                    busy = true
                    chat.add(true to question)
                    scope.launch {
                        val reply = container.assistant.reply(question)
                        chat.add(false to reply.text)
                        busy = false
                    }
                }
            ) { Text(stringResource(R.string.send)) }
        }
    }
}
