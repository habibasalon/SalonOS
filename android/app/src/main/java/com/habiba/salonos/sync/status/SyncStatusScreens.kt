package com.habiba.salonos.sync.status

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.habiba.salonos.sync.conflict.SyncConflict
import java.util.UUID

@Composable
fun SyncStatusScreen(
    state: SyncStatusSnapshot,
    onSyncNow: () -> Unit,
    onCloudAccount: () -> Unit,
    onConflicts: () -> Unit,
    onBack: () -> Unit
) {
    SyncScaffold("Sync Status", onBack) {
        Text(state.state, style = MaterialTheme.typography.headlineSmall)
        Text("Pending mutations: ${state.pendingCount}")
        Text("Conflicts: ${state.conflictCount}")
        Text("Last successful sync: ${state.lastSuccessfulSync ?: "Never"}")
        state.safeMessage?.let { Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        Button(onClick = onSyncNow, modifier = Modifier.fillMaxWidth()) { Text("Sync Now") }
        OutlinedButton(onClick = onCloudAccount, modifier = Modifier.fillMaxWidth()) { Text("Cloud Account") }
        OutlinedButton(onClick = onConflicts, modifier = Modifier.fillMaxWidth()) { Text("Review Conflicts") }
    }
}

@Composable
fun CloudAccountScreen(status: String, onBack: () -> Unit) {
    SyncScaffold("Cloud Account", onBack) {
        Text(status, style = MaterialTheme.typography.titleLarge)
        Text("Use a dedicated non-production Supabase owner account for Phase 21.1 proof.", color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun SyncConflictListScreen(
    conflicts: List<SyncConflict>,
    onKeepLocal: (UUID) -> Unit,
    onKeepRemote: (UUID) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(topBar = { SyncTopBar("Sync Conflicts", onBack) }) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (conflicts.isEmpty()) {
                item { Text("No unresolved conflicts.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
            items(conflicts, key = { it.id }) { conflict ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("${conflict.entityType} conflict", style = MaterialTheme.typography.titleMedium)
                        Text(conflict.reason, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Local v${conflict.localVersion ?: "-"} / Remote v${conflict.remoteVersion ?: "-"}")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { onKeepLocal(conflict.id) }) { Text("Keep Local") }
                            Button(onClick = { onKeepRemote(conflict.id) }) { Text("Keep Remote") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SyncScaffold(title: String, onBack: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Scaffold(topBar = { SyncTopBar(title, onBack) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SyncTopBar(title: String, onBack: () -> Unit) {
    TopAppBar(title = { Text(title) }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } })
}
