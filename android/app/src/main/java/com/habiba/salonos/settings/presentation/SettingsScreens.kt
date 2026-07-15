package com.habiba.salonos.settings.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.habiba.salonos.settings.domain.model.Branch
import com.habiba.salonos.settings.domain.model.BranchSettingsSnapshot

@Composable
fun SettingsHomeScreen(state: SettingsHomeUiState, onBusiness: () -> Unit, onBranches: () -> Unit, onHours: () -> Unit, onReceipt: () -> Unit, onInvoice: () -> Unit, onAppointment: () -> Unit, onTax: () -> Unit, onDevice: () -> Unit, onBack: () -> Unit) {
    SettingsScaffold("Settings", onBack) {
        if (state.isLoading) CircularProgressIndicator() else {
            Text(state.profile?.businessName ?: "Business profile not configured", style = MaterialTheme.typography.titleLarge)
            Text(state.branch?.branchName ?: "No primary branch", color = MaterialTheme.colorScheme.onSurfaceVariant)
            listOf("Business Profile" to onBusiness, "Branches" to onBranches, "Business Hours" to onHours, "Receipt Settings" to onReceipt, "Invoice Settings" to onInvoice, "Appointment Settings" to onAppointment, "Tax Settings" to onTax, "Device Settings" to onDevice).forEach { (label, action) ->
                Button(onClick = action, modifier = Modifier.fillMaxWidth()) { Text(label) }
            }
        }
    }
}

@Composable
fun BusinessProfileScreen(state: BusinessProfileUiState, onName: (String) -> Unit, onPhone: (String) -> Unit, onEmail: (String) -> Unit, onSave: () -> Unit, onBack: () -> Unit) {
    SettingsScaffold("Business Profile", onBack) {
        if (state.profile == null) Text("No profile yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        OutlinedTextField(state.businessName, onName, label = { Text("Business name") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(state.phone, onPhone, label = { Text("Phone") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(state.email, onEmail, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(onClick = onSave, enabled = !state.isSaving && state.businessName.isNotBlank(), modifier = Modifier.fillMaxWidth()) { Text(if (state.isSaving) "Saving..." else "Save") }
    }
}

@Composable
fun BranchListScreen(state: BranchListUiState, onBranch: (String) -> Unit, onAdd: () -> Unit, onBack: () -> Unit) {
    Scaffold(topBar = { SettingsTopBar("Branches", onBack) }) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item { Button(onClick = onAdd, modifier = Modifier.fillMaxWidth()) { Text("Add branch") } }
            if (state.isLoading) item { CircularProgressIndicator() } else if (state.branches.isEmpty()) item { Text("No branches configured.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
            items(state.branches, key = { it.id }) { branch -> BranchRow(branch, onBranch) }
        }
    }
}

@Composable
fun BranchDetailScreen(branch: Branch?, onEdit: () -> Unit, onBack: () -> Unit) {
    SettingsScaffold("Branch Detail", onBack) {
        if (branch == null) Text("Branch not found.", color = MaterialTheme.colorScheme.onSurfaceVariant) else {
            Text(branch.branchName, style = MaterialTheme.typography.titleLarge)
            Text(branch.branchCode)
            Text("${branch.currencyCode} | ${branch.timezone}", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Button(onClick = onEdit, modifier = Modifier.fillMaxWidth()) { Text("Edit branch") }
        }
    }
}

@Composable
fun EditBranchScreen(state: BranchEditUiState, onCode: (String) -> Unit, onName: (String) -> Unit, onPhone: (String) -> Unit, onCity: (String) -> Unit, onSave: () -> Unit, onBack: () -> Unit) {
    SettingsScaffold("Edit Branch", onBack) {
        OutlinedTextField(state.code, onCode, label = { Text("Branch code") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(state.name, onName, label = { Text("Branch name") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(state.phone, onPhone, label = { Text("Phone") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(state.city, onCity, label = { Text("City") }, modifier = Modifier.fillMaxWidth())
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(onClick = onSave, enabled = !state.isSaving && state.code.isNotBlank() && state.name.isNotBlank(), modifier = Modifier.fillMaxWidth()) { Text(if (state.isSaving) "Saving..." else "Save") }
    }
}

@Composable
fun BusinessHoursScreen(snapshot: BranchSettingsSnapshot?, error: String?, onBack: () -> Unit) {
    SettingsScaffold("Business Hours", onBack) {
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        val rows = snapshot?.businessHours.orEmpty()
        if (snapshot == null) CircularProgressIndicator() else if (rows.isEmpty()) Text("No business hours configured.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        rows.forEach { Text("${it.dayOfWeek}: ${if (it.isOpen) "${it.openTime} - ${it.closeTime}" else "Closed"}") }
    }
}

@Composable
fun ReceiptSettingsScreen(snapshot: BranchSettingsSnapshot?, error: String?, onSave: (String, String) -> Unit, onBack: () -> Unit) {
    val settings = snapshot?.receiptSettings
    var chars by remember(settings?.id) { mutableStateOf(settings?.charactersPerLine?.toString().orEmpty()) }
    var copies by remember(settings?.id) { mutableStateOf(settings?.defaultCopies?.toString().orEmpty()) }
    SettingsScaffold("Receipt Settings", onBack) {
        if (settings == null) CircularProgressIndicator() else {
            OutlinedTextField(chars, { chars = it }, label = { Text("Characters per line") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(copies, { copies = it }, label = { Text("Default copies") }, modifier = Modifier.fillMaxWidth())
            Text("Cutter enabled: ${settings.cutterEnabled}")
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(onClick = { onSave(chars, copies) }, modifier = Modifier.fillMaxWidth()) { Text("Save") }
        }
    }
}

@Composable
fun InvoiceSettingsScreen(snapshot: BranchSettingsSnapshot?, error: String?, onSave: (String, String) -> Unit, onBack: () -> Unit) {
    val settings = snapshot?.invoiceSettings
    var prefix by remember(settings?.id) { mutableStateOf(settings?.invoicePrefix.orEmpty()) }
    var sequence by remember(settings?.id) { mutableStateOf(settings?.nextInvoiceSequence?.toString().orEmpty()) }
    SettingsScaffold("Invoice Settings", onBack) {
        if (settings == null) CircularProgressIndicator() else {
            OutlinedTextField(prefix, { prefix = it }, label = { Text("Prefix") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(sequence, { sequence = it }, label = { Text("Next sequence") }, modifier = Modifier.fillMaxWidth())
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(onClick = { onSave(prefix, sequence) }, modifier = Modifier.fillMaxWidth()) { Text("Save") }
        }
    }
}

@Composable
fun AppointmentSettingsScreen(snapshot: BranchSettingsSnapshot?, error: String?, onSave: (String, String) -> Unit, onBack: () -> Unit) {
    val settings = snapshot?.appointmentSettings
    var slot by remember(settings?.id) { mutableStateOf(settings?.slotDurationMinutes?.toString().orEmpty()) }
    var duration by remember(settings?.id) { mutableStateOf(settings?.defaultAppointmentDurationMinutes?.toString().orEmpty()) }
    SettingsScaffold("Appointment Settings", onBack) {
        if (settings == null) CircularProgressIndicator() else {
            OutlinedTextField(slot, { slot = it }, label = { Text("Slot minutes") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(duration, { duration = it }, label = { Text("Default duration") }, modifier = Modifier.fillMaxWidth())
            Text("Prevent double booking: ${settings.preventDoubleBooking}")
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(onClick = { onSave(slot, duration) }, modifier = Modifier.fillMaxWidth()) { Text("Save") }
        }
    }
}

@Composable
fun TaxSettingsScreen(snapshot: BranchSettingsSnapshot?, error: String?, onSave: (String, String, Boolean) -> Unit, onBack: () -> Unit) {
    val settings = snapshot?.taxSettings
    var name by remember(settings?.id) { mutableStateOf(settings?.taxName.orEmpty()) }
    var rate by remember(settings?.id) { mutableStateOf(settings?.taxRateBasisPoints?.toString().orEmpty()) }
    var enabled by remember(settings?.id) { mutableStateOf(settings?.taxEnabled ?: false) }
    SettingsScaffold("Tax Settings", onBack) {
        if (settings == null) CircularProgressIndicator() else {
            OutlinedTextField(name, { name = it }, label = { Text("Tax name") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(rate, { rate = it }, label = { Text("Basis points") }, modifier = Modifier.fillMaxWidth())
            Row { Checkbox(enabled, { enabled = it }); Text("Tax enabled") }
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(onClick = { onSave(name, rate, enabled) }, modifier = Modifier.fillMaxWidth()) { Text("Save") }
        }
    }
}

@Composable
fun DeviceSettingsScreen(snapshot: BranchSettingsSnapshot?, error: String?, onSave: (String) -> Unit, onBack: () -> Unit) {
    val settings = snapshot?.deviceSettings
    var name by remember(settings?.id) { mutableStateOf(settings?.deviceName.orEmpty()) }
    SettingsScaffold("Device Settings", onBack) {
        if (settings == null) CircularProgressIndicator() else {
            Text(settings.deviceId, color = MaterialTheme.colorScheme.onSurfaceVariant)
            OutlinedTextField(name, { name = it }, label = { Text("Device name") }, modifier = Modifier.fillMaxWidth())
            Text("Role: ${settings.deviceRole}")
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(onClick = { onSave(name) }, modifier = Modifier.fillMaxWidth()) { Text("Save") }
        }
    }
}

@Composable private fun BranchRow(branch: Branch, onBranch: (String) -> Unit) {
    Card(onClick = { onBranch(branch.id.toString()) }, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(branch.branchName, style = MaterialTheme.typography.titleMedium)
            Text("${branch.branchCode} | ${branch.status}", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable private fun SettingsScaffold(title: String, onBack: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Scaffold(topBar = { SettingsTopBar(title, onBack) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun SettingsTopBar(title: String, onBack: () -> Unit) {
    TopAppBar(title = { Text(title) }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } })
}
