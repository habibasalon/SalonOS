package com.habiba.salonos.shared.permissions

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PermissionBottomSheet(
    permissionState: BluetoothPermissionState,
    onDismiss: () -> Unit,
    onRetryClick: () -> Unit,
    onOpenSettingsClick: () -> Unit
) {
    // Only show the bottom sheet if we are in Denied or PermanentlyDenied state.
    if (permissionState !is BluetoothPermissionState.Denied && 
        permissionState !is BluetoothPermissionState.PermanentlyDenied) {
        return
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .padding(bottom = 24.dp) // Extra padding for the bottom edge
        ) {
            Text(
                text = "Bluetooth Required",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            
            Spacer(modifier = Modifier.height(16.dp))

            if (permissionState is BluetoothPermissionState.Denied) {
                Text(
                    text = "Habiba Printer SDK needs Bluetooth access to discover and connect to your thermal printer. Please grant the permission to continue.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                Spacer(modifier = Modifier.height(32.dp))
                
                Button(
                    onClick = onRetryClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Grant Permission")
                }
            } else if (permissionState is BluetoothPermissionState.PermanentlyDenied) {
                Text(
                    text = "Bluetooth permission is permanently denied. You must open app settings and manually grant the permission to connect a printer.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.error
                )
                
                Spacer(modifier = Modifier.height(32.dp))
                
                Button(
                    onClick = onOpenSettingsClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Open App Settings")
                }
            }
        }
    }
}
