package com.habiba.salonos.core.bluetooth.data

import com.habiba.salonos.core.bluetooth.domain.BluetoothPrinter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update

/**
 * Single source of truth for discovered Bluetooth printers.
 */
class BluetoothRepository(
    private val bluetoothManager: ClassicBluetoothManager
) {
    private val _discoveredPrinters = MutableStateFlow<List<BluetoothPrinter>>(emptyList())
    val discoveredPrinters: StateFlow<List<BluetoothPrinter>> = _discoveredPrinters.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private var scanJob: Job? = null

    /**
     * Starts discovering devices. The repository handles deduplication
     * (updating RSSI if a device is found multiple times).
     */
    fun startScanning(scope: CoroutineScope) {
        if (_isScanning.value) return

        _discoveredPrinters.value = emptyList() // Clear previous results
        _isScanning.value = true

        scanJob = bluetoothManager.discoverDevices()
            .onEach { newPrinter ->
                _discoveredPrinters.update { currentList ->
                    val existingIndex = currentList.indexOfFirst { it.macAddress == newPrinter.macAddress }
                    if (existingIndex >= 0) {
                        // Replace existing device to update its RSSI/status
                        val mutableList = currentList.toMutableList()
                        mutableList[existingIndex] = newPrinter
                        mutableList
                    } else {
                        // Add new device
                        currentList + newPrinter
                    }
                }
            }
            .catch { e ->
                // In a production app, we would emit an error state here.
                // For now, we just stop scanning.
                e.printStackTrace()
                _isScanning.value = false
            }
            .launchIn(scope)
    }

    /**
     * Stops the discovery process.
     */
    fun stopScanning() {
        scanJob?.cancel()
        scanJob = null
        _isScanning.value = false
    }
}
