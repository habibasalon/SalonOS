package com.habiba.salonos.staff.presentation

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.habiba.salonos.staff.domain.model.Permission
import com.habiba.salonos.staff.domain.model.Role
import com.habiba.salonos.staff.domain.model.StaffMember

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StaffLoginScreen(state: StaffLoginUiState, onEmployeeChange: (String) -> Unit, onLogin: (CharArray) -> Unit, onSetup: () -> Unit, onBack: () -> Unit) {
    var pin by remember { mutableStateOf("") }
    StaffScaffold("Staff Login", onBack) {
        OutlinedTextField(state.employeeNumber, onEmployeeChange, label = { Text("Employee number") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(pin, { pin = it }, label = { Text("PIN") }, visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword), modifier = Modifier.fillMaxWidth())
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(onClick = { onLogin(pin.toCharArray()); pin = "" }, enabled = !state.isLoading && state.employeeNumber.isNotBlank() && pin.isNotBlank(), modifier = Modifier.fillMaxWidth()) {
            Text(if (state.isLoading) "Signing in..." else "Sign in")
        }
        TextButton(onClick = onSetup) { Text("First owner setup") }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FirstOwnerSetupScreen(state: FirstOwnerSetupUiState, onFirstName: (String) -> Unit, onLastName: (String) -> Unit, onSetup: (CharArray) -> Unit, onBack: () -> Unit) {
    var pin by remember { mutableStateOf("") }
    StaffScaffold("First Owner Setup", onBack) {
        OutlinedTextField(state.firstName, onFirstName, label = { Text("First name") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(state.lastName, onLastName, label = { Text("Last name") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(pin, { pin = it }, label = { Text("Owner PIN") }, visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword), modifier = Modifier.fillMaxWidth())
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(onClick = { onSetup(pin.toCharArray()); pin = "" }, enabled = !state.isSaving && state.firstName.isNotBlank() && pin.length >= 4, modifier = Modifier.fillMaxWidth()) {
            Text(if (state.isSaving) "Saving..." else "Create owner")
        }
        state.createdOwner?.let { Text("Owner created: ${it.employeeNumber}") }
    }
}

@Composable
fun StaffListScreen(state: StaffListUiState, onAdd: () -> Unit, onRoles: () -> Unit, onSession: () -> Unit, onStaff: (String) -> Unit, onBack: () -> Unit) {
    StaffScaffold("Staff", onBack) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onAdd, modifier = Modifier.weight(1f)) { Text("Add") }
            Button(onClick = onRoles, modifier = Modifier.weight(1f)) { Text("Roles") }
            Button(onClick = onSession, modifier = Modifier.weight(1f)) { Text("Session") }
        }
        if (state.isLoading) CircularProgressIndicator() else if (state.staff.isEmpty()) Text("No staff yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        state.staff.forEach { staff ->
            StaffRow(staff, state.roles.firstOrNull { it.id == staff.roleId }, onStaff)
        }
    }
}

@Composable
fun StaffDetailScreen(staff: StaffMember?, role: Role?, onEdit: () -> Unit, onBack: () -> Unit) {
    StaffScaffold("Staff Detail", onBack) {
        if (staff == null) Text("Staff member not found.", color = MaterialTheme.colorScheme.onSurfaceVariant) else {
            Text(staff.fullName, style = MaterialTheme.typography.titleLarge)
            Text(staff.employeeNumber)
            Text(role?.name ?: "Role unavailable", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Status: ${staff.status}")
            Button(onClick = onEdit, modifier = Modifier.fillMaxWidth()) { Text("Edit staff") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditStaffScreen(state: EditStaffUiState, onFirstName: (String) -> Unit, onLastName: (String) -> Unit, onEmployee: (String) -> Unit, onPhone: (String) -> Unit, onEmail: (String) -> Unit, onRole: (java.util.UUID) -> Unit, onSave: (CharArray?) -> Unit, onBack: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    var pin by remember { mutableStateOf("") }
    StaffScaffold("Edit Staff", onBack) {
        OutlinedTextField(state.firstName, onFirstName, label = { Text("First name") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(state.lastName, onLastName, label = { Text("Last name") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(state.employeeNumber, onEmployee, label = { Text("Employee number") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(state.phone, onPhone, label = { Text("Phone") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(state.email, onEmail, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
            OutlinedTextField(
                value = state.roles.firstOrNull { it.id == state.roleId }?.name.orEmpty(),
                onValueChange = {},
                readOnly = true,
                label = { Text("Role") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                state.roles.forEach { role ->
                    DropdownMenuItem(text = { Text(role.name) }, onClick = { onRole(role.id); expanded = false })
                }
            }
        }
        OutlinedTextField(pin, { pin = it }, label = { Text("PIN") }, visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword), modifier = Modifier.fillMaxWidth())
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        state.pinMessage?.let { Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        Button(onClick = { onSave(pin.takeIf { it.isNotBlank() }?.toCharArray()); pin = "" }, enabled = state.canSave, modifier = Modifier.fillMaxWidth()) {
            Text(if (state.isSaving) "Saving..." else "Save staff")
        }
    }
}

@Composable
fun RoleListScreen(state: RoleListUiState, onSeed: () -> Unit, onRole: (String) -> Unit, onMatrix: () -> Unit, onBack: () -> Unit) {
    StaffScaffold("Roles", onBack) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onSeed, enabled = !state.isSeeding, modifier = Modifier.weight(1f)) { Text(if (state.isSeeding) "Seeding..." else "Seed roles") }
            Button(onClick = onMatrix, modifier = Modifier.weight(1f)) { Text("Matrix") }
        }
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        if (state.isLoading) CircularProgressIndicator() else if (state.roles.isEmpty()) Text("No roles yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        state.roles.forEach { role ->
            Card(onClick = { onRole(role.id.toString()) }, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text(role.name, style = MaterialTheme.typography.titleMedium)
                    Text("${role.type} | ${role.permissions.size} explicit permissions", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun RoleDetailScreen(role: Role?, onBack: () -> Unit) {
    StaffScaffold("Role Detail", onBack) {
        if (role == null) Text("Role not found.", color = MaterialTheme.colorScheme.onSurfaceVariant) else {
            Text(role.name, style = MaterialTheme.typography.titleLarge)
            Text(role.description.orEmpty(), color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Type: ${role.type}")
            Text("Status: ${role.status}")
            role.permissions.sortedBy { it.name }.forEach { Text(it.name) }
        }
    }
}

@Composable
fun PermissionMatrixScreen(roles: List<Role>, onBack: () -> Unit) {
    Scaffold(topBar = { TopAppBarWithBack("Permission Matrix", onBack) }) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(Permission.entries, key = { it.name }) { permission ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(permission.name, style = MaterialTheme.typography.labelLarge)
                        Text(roles.filter { permission in it.permissions || it.type.name == "OWNER" }.joinToString { it.name }.ifBlank { "No explicit role" }, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
fun ActiveSessionScreen(sessionText: String, onBack: () -> Unit) {
    StaffScaffold("Active Session", onBack) {
        Text(sessionText, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun StaffRow(staff: StaffMember, role: Role?, onStaff: (String) -> Unit) {
    Card(onClick = { onStaff(staff.id.toString()) }, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(staff.fullName, style = MaterialTheme.typography.titleMedium)
            Text("${staff.employeeNumber} | ${role?.name ?: "No role"}", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(staff.status.name, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun StaffScaffold(title: String, onBack: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Scaffold(topBar = { TopAppBarWithBack(title, onBack) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TopAppBarWithBack(title: String, onBack: () -> Unit) {
    TopAppBar(title = { Text(title) }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } })
}
