package com.nova.jarvis.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.nova.jarvis.AppContainer
import com.nova.jarvis.R
import com.nova.jarvis.ui.screens.AssistantScreen
import com.nova.jarvis.ui.screens.HomeScreen
import com.nova.jarvis.ui.screens.NotesScreen
import com.nova.jarvis.ui.screens.TasksScreen
import com.nova.jarvis.ui.theme.NovaBackground
import com.nova.jarvis.ui.theme.NovaSurface

enum class Dest(@StringRes val label: Int, val icon: ImageVector) {
    HOME(R.string.nav_home, Icons.Filled.Home),
    TASKS(R.string.nav_tasks, Icons.Filled.Check),
    NOTES(R.string.nav_notes, Icons.Filled.Edit),
    ASSISTANT(R.string.nav_assistant, Icons.Filled.Info)
}

@Composable
fun NovaRoot(container: AppContainer) {
    var dest by rememberSaveable { mutableStateOf(Dest.HOME) }

    Scaffold(
        containerColor = NovaBackground,
        bottomBar = {
            NavigationBar(containerColor = NovaSurface) {
                Dest.entries.forEach { d ->
                    NavigationBarItem(
                        selected = dest == d,
                        onClick = { dest = d },
                        icon = { Icon(d.icon, contentDescription = stringResource(d.label)) },
                        label = { Text(stringResource(d.label)) }
                    )
                }
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding)) {
            when (dest) {
                Dest.HOME -> HomeScreen(container, onNavigate = { dest = it })
                Dest.TASKS -> TasksScreen(container)
                Dest.NOTES -> NotesScreen(container)
                Dest.ASSISTANT -> AssistantScreen(container)
            }
        }
    }
}
