package com.habiba.salonos.core.bluetooth.domain

/**
 * Domain model representing a discovered or connected Bluetooth printer.
 */
data class BluetoothPrinter(
    val name: String?,
    val macAddress: String,
    val rssi: Int?,
    val status: ConnectionStatus = ConnectionStatus.IDLE
)
