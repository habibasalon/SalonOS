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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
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
        Text("Pending appointments: ${state.pendingAppointments}")
        Text("Pending invoices: ${state.pendingInvoices}")
        Text("Pending payments: ${state.pendingPayments}")
        Text("Financial manual review: ${state.financialManualReviewCount}")
        Text("Conflicts: ${state.conflictCount}")
        Text("Last successful sync: ${state.lastSuccessfulSync ?: "Never"}")
        state.safeMessage?.let { Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        Button(onClick = onSyncNow, modifier = Modifier.fillMaxWidth()) { Text("Sync Now") }
        OutlinedButton(onClick = onCloudAccount, modifier = Modifier.fillMaxWidth()) { Text("Cloud Account") }
        OutlinedButton(onClick = onConflicts, modifier = Modifier.fillMaxWidth()) { Text("Review Conflicts") }
    }
}

@Composable
fun CloudAccountScreen(
    state: CloudAccountUiState,
    onEmailChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onSignIn: () -> Unit,
    onSignOut: () -> Unit,
    onTestConnection: () -> Unit,
    onBack: () -> Unit
) {
    var showPassword by remember { mutableStateOf(false) }
    SyncScaffold("Cloud Account", onBack) {
        Text(state.status, style = MaterialTheme.typography.titleLarge)
        state.safeMessage?.let { Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        OutlinedTextField(
            value = state.email,
            onValueChange = onEmailChanged,
            label = { Text("Owner email") },
            enabled = !state.isBusy,
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = state.password,
            onValueChange = onPasswordChanged,
            label = { Text("Password") },
            enabled = !state.isBusy,
            singleLine = true,
            visualTransformation = if (showPassword) androidx.compose.ui.text.input.VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                TextButton(onClick = { showPassword = !showPassword }) {
                    Text(if (showPassword) "Hide" else "Show")
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = onSignIn,
            enabled = !state.isBusy && state.email.isNotBlank() && state.password.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (state.isBusy) "Signing in" else "Sign In")
        }
        OutlinedButton(
            onClick = onSignOut,
            enabled = !state.isBusy,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Sign Out")
        }
        if (state.showDebugConnectionTest) {
            OutlinedButton(
                onClick = onTestConnection,
                enabled = !state.isBusy && !state.isTestingConnection,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (state.isTestingConnection) "Testing Cloud Connection" else "Test Cloud Connection")
            }
            state.diagnosticText?.let {
                Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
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
