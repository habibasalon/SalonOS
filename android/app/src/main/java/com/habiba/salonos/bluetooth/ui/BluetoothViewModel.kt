package com.habiba.salonos.bluetooth.ui

import android.app.Activity
import com.habiba.salonos.SalonOSApplication
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.habiba.salonos.bluetooth.data.BluetoothRepository
import com.habiba.salonos.bluetooth.data.ClassicBluetoothManager
import com.habiba.salonos.bluetooth.data.ClassicConnectionManager
import com.habiba.salonos.bluetooth.data.ConnectionRepository
import com.habiba.salonos.bluetooth.domain.BluetoothPrinter
import com.habiba.salonos.shared.permissions.BluetoothPermissionManager
import com.habiba.salonos.shared.permissions.BluetoothPermissionState
import com.habiba.salonos.shared.permissions.DefaultBluetoothPermissionManager
import com.habiba.salonos.printer.DefaultPrinterLogger
import com.habiba.salonos.printer.PrinterService
import com.habiba.salonos.printer.domain.PrintResult
import com.habiba.salonos.printer.receipt.Receipt
import com.habiba.salonos.printer.receipt.EscPosReceiptRenderer
import com.habiba.salonos.printer.receipt.PrinterProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/**
 * ViewModel for the Bluetooth Discovery & Connection screen.
 */
class BluetoothViewModel(
    private val permissionManager: BluetoothPermissionManager,
    private val bluetoothRepository: BluetoothRepository,
    private val connectionRepository: ConnectionRepository,
    private val printerService: PrinterService
) : ViewModel() {

    private val _permissionState = MutableStateFlow<BluetoothPermissionState>(BluetoothPermissionState.NotRequested)
    private var pendingConnectedNavigationMac: String? = null

    // Combine permission state, scanning state, discovered devices, and connection state into a single UI State
    val uiState: StateFlow<BluetoothUiState> = combine(
        _permissionState,
        bluetoothRepository.isScanning,
        bluetoothRepository.discoveredPrinters,
        connectionRepository.connectionStatus,
        connectionRepository.targetMacAddress
    ) { permState, isScanning, printers, connStatus, targetMac ->
        BluetoothUiState(
            permissionState = permState,
            isScanning = isScanning,
            discoveredPrinters = printers,
            connectionStatus = connStatus,
            targetMacAddress = targetMac
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = BluetoothUiState()
    )

    fun hasAllPermissions(activity: Activity): Boolean {
        return permissionManager.hasAllPermissions(activity)
    }

    fun getRequiredPermissions(): Array<String> {
        return permissionManager.requiredPermissions.toTypedArray()
    }

    fun onPermissionResult(
        activity: Activity,
        permissions: Map<String, @JvmSuppressWildcards Boolean>
    ) {
        val allGranted = permissionManager.hasAllPermissions(activity)
        
        if (allGranted) {
            _permissionState.value = BluetoothPermissionState.Granted
            startScanning()
        } else {
            val shouldShowRationale = permissionManager.shouldShowRationale(activity)
            if (shouldShowRationale) {
                _permissionState.value = BluetoothPermissionState.Denied
            } else {
                _permissionState.value = BluetoothPermissionState.PermanentlyDenied
            }
        }
    }

    fun dismissPermissionSheet() {
        _permissionState.value = BluetoothPermissionState.NotRequested
    }

    fun onScanClick(activity: Activity, launchPermissionRequest: () -> Unit) {
        if (permissionManager.hasAllPermissions(activity)) {
            _permissionState.value = BluetoothPermissionState.Granted
            if (bluetoothRepository.isScanning.value) {
                bluetoothRepository.stopScanning()
            } else {
                startScanning()
            }
        } else {
            launchPermissionRequest()
        }
    }
    
    fun onPrinterClick(printer: BluetoothPrinter) {
        // We run the connection attempt scoped to the ViewModel so it survives rotation
        pendingConnectedNavigationMac = printer.macAddress
        connectionRepository.connectToPrinter(printer.macAddress, viewModelScope)
    }

    fun consumeConnectedPrinterNavigation(macAddress: String): Boolean {
        if (pendingConnectedNavigationMac != macAddress) return false
        pendingConnectedNavigationMac = null
        return true
    }

    private fun startScanning() {
        bluetoothRepository.startScanning(viewModelScope)
    }

    override fun onCleared() {
        super.onCleared()
        bluetoothRepository.stopScanning()
    }

    /**
     * Disconnects the active printer and resets connection state.
     * Called by the Connected Printer screen's Disconnect button.
     */
    fun disconnect() {
        connectionRepository.disconnect()
    }

    /**
     * Resolves the human-readable name for a printer MAC address
     * from the already-discovered list. Pure derivation, no new state.
     */
    fun printerNameFor(macAddress: String): String? =
        uiState.value.discoveredPrinters
            .firstOrNull { it.macAddress == macAddress }
            ?.name

    suspend fun printTestReceipt(): PrintResult {
        return printerService.printTestReceipt()
    }

    suspend fun printReceipt(receipt: Receipt): PrintResult =
        printerService.printReceipt(receipt, EscPosReceiptRenderer(), PrinterProfile.RPP02N_MP210)

    companion object {
        fun provideFactory(application: SalonOSApplication): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(BluetoothViewModel::class.java)) {
                    val container = application.appContainer
                    return BluetoothViewModel(
                        permissionManager = DefaultBluetoothPermissionManager(),
                        bluetoothRepository = container.bluetoothRepository,
                        connectionRepository = container.connectionRepository,
                        printerService = container.printerService,
                    ) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class")
            }
        }
    }
}
