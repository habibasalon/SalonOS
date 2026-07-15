package com.habiba.salonos.invoices.presentation.create

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable fun CreateInvoiceScreen(state: CreateInvoiceUiState, onCustomer: (UUID) -> Unit, onAppointment: (UUID?) -> Unit,
    onItem: (UUID) -> Unit, onQuantity: (String) -> Unit, onCreate: () -> Unit, onBack: () -> Unit, onCreated: (UUID) -> Unit) {
    LaunchedEffect(state.createdInvoiceId) { state.createdInvoiceId?.let(onCreated) }
    Scaffold(topBar = { TopAppBar(title = { Text("Create Invoice") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } }) }) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item { Text("Customer", style = MaterialTheme.typography.titleMedium) }
            if (state.customers.isEmpty()) item { Text("Add a customer first.") }
            items(state.customers, key = { "c-${it.id}" }) { row -> FilterChip(state.customerId == row.id, { onCustomer(row.id) }, { Text(row.fullName) }) }
            item { Text("Appointment (optional)", style = MaterialTheme.typography.titleMedium); FilterChip(state.appointmentId == null, { onAppointment(null) }, { Text("Manual invoice") }) }
            items(state.appointments.filter { it.customerId == state.customerId }, key = { "a-${it.id}" }) { row -> FilterChip(state.appointmentId == row.id, { onAppointment(row.id) }, { Text("${row.date} ${row.startTime}") }) }
            item { Text("Catalog item", style = MaterialTheme.typography.titleMedium) }
            if (state.catalog.isEmpty()) item { Text("Add a service or product first.") }
            items(state.catalog, key = { "i-${it.id}" }) { row -> FilterChip(state.catalogItemId == row.id, { onItem(row.id) }, { Text(row.name) }) }
            item { OutlinedTextField(state.quantity, onQuantity, label = { Text("Quantity") }, modifier = Modifier.fillMaxWidth()) }
            state.error?.let { item { Text(it, color = MaterialTheme.colorScheme.error) } }
            item { Button(onClick = onCreate, enabled = !state.isSaving, modifier = Modifier.fillMaxWidth()) { Text(if (state.isSaving) "Saving…" else "Create Invoice") } }
        }
    }
}
