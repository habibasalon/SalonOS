package com.habiba.salonos.core.bluetooth.data

import com.habiba.salonos.core.bluetooth.domain.ConnectionStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Single source of truth for the active Bluetooth printer connection.
 */
class ConnectionRepository(
    private val connectionManager: ClassicConnectionManager
) {
    // We track the status of the connection globally
    private val _connectionStatus = MutableStateFlow(ConnectionStatus.IDLE)
    val connectionStatus: StateFlow<ConnectionStatus> = _connectionStatus.asStateFlow()

    // And we track WHICH printer we are attempting to connect to / are connected to
    private val _targetMacAddress = MutableStateFlow<String?>(null)
    val targetMacAddress: StateFlow<String?> = _targetMacAddress.asStateFlow()

    private var connectionJob: Job? = null

    /**
     * Connects to the specified printer.
     */
    fun connectToPrinter(macAddress: String, scope: CoroutineScope) {
        // If we're already connected or connecting to this same printer, do nothing.
        if (_targetMacAddress.value == macAddress && 
            (_connectionStatus.value == ConnectionStatus.CONNECTED || _connectionStatus.value == ConnectionStatus.CONNECTING)) {
            return
        }

        // Cancel any ongoing connection attempt
        connectionJob?.cancel()

        _targetMacAddress.value = macAddress
        _connectionStatus.value = ConnectionStatus.CONNECTING

        connectionJob = scope.launch {
            val result = connectionManager.connect(macAddress)
            
            if (result.isSuccess) {
                _connectionStatus.value = ConnectionStatus.CONNECTED
            } else {
                _connectionStatus.value = ConnectionStatus.FAILED
                // In a real app we might expose the reason (Timeout, Off, etc) 
                // but for this phase, FAILED is sufficient.
            }
        }
    }

    /**
     * Disconnects the active printer.
     */
    fun disconnect() {
        connectionJob?.cancel()
        connectionManager.disconnect()
        _connectionStatus.value = ConnectionStatus.IDLE
        _targetMacAddress.value = null
    }
}
