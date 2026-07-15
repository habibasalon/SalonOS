package com.habiba.salonos.shared.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable fun HomeScreen(onCustomers: () -> Unit, onNewCustomer: () -> Unit, onAppointments: () -> Unit, onNewAppointment: () -> Unit,
    onServices: () -> Unit, onProducts: () -> Unit, onNewInvoice: () -> Unit, onReceivePayment: () -> Unit, onPrinter: () -> Unit,
    onStaff: () -> Unit, onStaffLogin: () -> Unit, onSettings: () -> Unit, onSyncStatus: () -> Unit) {
    Scaffold { padding -> LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("SalonOS", style = MaterialTheme.typography.headlineLarge); Text("Offline local MVP", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        listOf("Customers" to onCustomers, "New Customer" to onNewCustomer, "Today's Appointments" to onAppointments, "New Appointment" to onNewAppointment,
            "Services" to onServices, "Products" to onProducts, "New Invoice" to onNewInvoice,
            "Receive Payment" to onReceivePayment, "Print Test Receipt" to onPrinter, "Staff" to onStaff,
            "Staff Login" to onStaffLogin, "Settings" to onSettings, "Sync Status" to onSyncStatus).forEach { (label, action) -> item { Button(action, Modifier.fillMaxWidth()) { Text(label) } } }
    } }
}
