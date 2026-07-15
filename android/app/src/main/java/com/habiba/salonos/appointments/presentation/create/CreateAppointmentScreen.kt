package com.habiba.salonos.appointments.presentation.create

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.habiba.salonos.appointments.presentation.AppointmentMvpUiState
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable fun CreateAppointmentScreen(state: AppointmentMvpUiState, onCustomer: (UUID) -> Unit, onService: (UUID) -> Unit,
    onDate: (String) -> Unit, onTime: (String) -> Unit, onSave: () -> Unit, onBack: () -> Unit, onSaved: () -> Unit) {
    LaunchedEffect(state.saved) { if (state.saved) onSaved() }
    Scaffold(topBar = { TopAppBar(title = { Text("Create Appointment") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } }) }) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item { Text("Customer", style = MaterialTheme.typography.titleMedium) }
            if (state.customers.isEmpty()) item { Text("Add a customer first.") }
            items(state.customers, key = { "c-${it.id}" }) { customer -> FilterChip(selected = state.customerId == customer.id, onClick = { onCustomer(customer.id) }, label = { Text(customer.fullName) }) }
            item { Text("Service", style = MaterialTheme.typography.titleMedium) }
            if (state.services.isEmpty()) item { Text("Add a service first.") }
            items(state.services, key = { "s-${it.id}" }) { service -> FilterChip(selected = state.serviceId == service.id, onClick = { onService(service.id) }, label = { Text(service.name) }) }
            item { OutlinedTextField(state.date, onDate, label = { Text("Date (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth()) }
            item { OutlinedTextField(state.time, onTime, label = { Text("Time (HH:MM)") }, modifier = Modifier.fillMaxWidth()) }
            state.error?.let { item { Text(it, color = MaterialTheme.colorScheme.error) } }
            item { Button(onClick = onSave, enabled = !state.isSaving, modifier = Modifier.fillMaxWidth()) { Text(if (state.isSaving) "Saving…" else "Create Appointment") } }
        }
    }
}
