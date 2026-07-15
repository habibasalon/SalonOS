package com.habiba.salonos.appointments.presentation.list

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.habiba.salonos.appointments.presentation.AppointmentMvpUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable fun TodayAppointmentsScreen(state: AppointmentMvpUiState, onCreate: () -> Unit, onBack: () -> Unit) {
    Scaffold(topBar = { TopAppBar(title = { Text("Today's Appointments") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } }) },
        floatingActionButton = { FloatingActionButton(onClick = onCreate) { Text("+") } }) { padding ->
        when { state.isLoading -> Box(Modifier.fillMaxSize().padding(padding)) { CircularProgressIndicator() }
            state.appointments.isEmpty() -> Box(Modifier.fillMaxSize().padding(padding)) { Text("No appointments today.", Modifier.padding(24.dp)) }
            else -> LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.appointments, key = { it.id }) { row -> Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp)) { Text(row.appointmentNumber); Text("${row.startTime}–${row.endTime} · ${row.status}") } } }
            }
        }
    }
}
