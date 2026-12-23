package com.nova.jarvis.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nova.jarvis.AppContainer
import com.nova.jarvis.R
import com.nova.jarvis.core.compat.DeviceCompat
import com.nova.jarvis.core.network.NetworkStatus
import com.nova.jarvis.ui.components.JarvisOrb
import com.nova.jarvis.ui.navigation.Dest
import com.nova.jarvis.ui.theme.NovaCyan
import com.nova.jarvis.ui.theme.NovaMint
import com.nova.jarvis.ui.theme.NovaMuted
import com.nova.jarvis.ui.theme.NovaSurface
import com.nova.jarvis.ui.theme.NovaSurfaceVariant
import com.nova.jarvis.ui.theme.NovaText

@Composable
fun HomeScreen(container: AppContainer, onNavigate: (Dest) -> Unit) {
    val context = LocalContext.current
    val pending by container.tasks.observePendingCount().collectAsState(initial = 0)
    val noteCount by container.notes.observeCount().collectAsState(initial = 0)
    val online = remember { NetworkStatus.isOnline(context) }
    val compat = remember { DeviceCompat.check(context) }

    LazyColumn(
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text(
                stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium,
                color = NovaCyan,
                fontWeight = FontWeight.Bold
            )
        }
        item {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { JarvisOrb() }
        }
        item {
            Text(
                if (online) stringResource(R.string.status_online) else stringResource(R.string.status_offline),
                color = if (online) NovaMint else NovaMuted
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                StatCard(pending.toString(), stringResource(R.string.home_pending), Modifier.weight(1f)) {
                    onNavigate(Dest.TASKS)
                }
                StatCard(noteCount.toString(), stringResource(R.string.home_notes), Modifier.weight(1f)) {
                    onNavigate(Dest.NOTES)
                }
            }
        }
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = NovaSurface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(stringResource(R.string.compat_title), style = MaterialTheme.typography.titleMedium, color = NovaText)
                    Text(
                        "${stringResource(R.string.compat_android)}: ${compat.androidRelease} (API ${compat.apiLevel})",
                        color = NovaMuted
                    )
                    Text("${stringResource(R.string.compat_google)}: ${yesNo(compat.hasGoogleServices)}", color = NovaMuted)
                    Text("${stringResource(R.string.compat_huawei)}: ${yesNo(compat.hasHuaweiServices)}", color = NovaMuted)
                    Text(stringResource(compat.recommendation), color = NovaText)
                }
            }
        }
    }
}

@Composable
private fun StatCard(value: String, label: String, modifier: Modifier, onClick: () -> Unit) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = NovaSurfaceVariant)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(value, style = MaterialTheme.typography.headlineMedium, color = NovaCyan, fontWeight = FontWeight.Bold)
            Text(label, color = NovaMuted)
        }
    }
}

@Composable
private fun yesNo(value: Boolean): String =
    if (value) stringResource(R.string.found) else stringResource(R.string.not_found)
