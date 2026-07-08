package com.habiba.printersdk.ui.screens.bluetooth

import com.habiba.printersdk.bluetooth.domain.BluetoothPrinter
import com.habiba.printersdk.bluetooth.domain.ConnectionStatus
import com.habiba.printersdk.permissions.BluetoothPermissionState

/**
 * UI state for the Bluetooth Discovery screen.
 */
data class BluetoothUiState(
    /**
     * The current state of Bluetooth permissions.
     */
    val permissionState: BluetoothPermissionState = BluetoothPermissionState.NotRequested,

    /**
     * Whether the app is currently actively scanning for nearby Bluetooth devices.
     */
    val isScanning: Boolean = false,

    /**
     * The list of deduplicated printers discovered during the scan.
     */
    val discoveredPrinters: List<BluetoothPrinter> = emptyList(),

    /**
     * The global connection status for the targeted printer.
     */
    val connectionStatus: ConnectionStatus = ConnectionStatus.IDLE,

    /**
     * The MAC address of the printer we are currently connecting to, or connected to.
     */
    val targetMacAddress: String? = null
)
