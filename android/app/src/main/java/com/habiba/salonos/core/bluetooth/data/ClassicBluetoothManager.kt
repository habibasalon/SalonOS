package com.habiba.salonos.core.bluetooth.data

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.habiba.salonos.core.bluetooth.domain.BluetoothPrinter
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/**
 * Manages Classic Bluetooth discovery using the Android framework.
 */
class ClassicBluetoothManager(private val context: Context) {

    private val bluetoothManager: BluetoothManager? =
        context.getSystemService(BluetoothManager::class.java)
    private val bluetoothAdapter: BluetoothAdapter? = bluetoothManager?.adapter

    /**
     * Checks if we have the minimum required permissions to start scanning.
     */
    private fun hasScanPermission(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            return ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.BLUETOOTH_SCAN
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            return ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        }
    }

    /**
     * Starts discovering nearby Bluetooth devices.
     * Yields discovered [BluetoothPrinter]s via a Flow.
     */
    @SuppressLint("MissingPermission") // Permission check is handled by hasScanPermission()
    fun discoverDevices(): Flow<BluetoothPrinter> = callbackFlow {
        if (bluetoothAdapter == null || !bluetoothAdapter.isEnabled) {
            close(IllegalStateException("Bluetooth is not available or not enabled."))
            return@callbackFlow
        }

        if (!hasScanPermission()) {
            close(SecurityException("Missing required Bluetooth scanning permissions."))
            return@callbackFlow
        }

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                val action = intent.action
                if (BluetoothDevice.ACTION_FOUND == action) {
                    val device: BluetoothDevice? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
                    } else {
                        @Suppress("DEPRECATION")
                        intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
                    }

                    val rssi = intent.getShortExtra(BluetoothDevice.EXTRA_RSSI, Short.MIN_VALUE).toInt()

                    device?.let {
                        // In Classic Bluetooth, ACTION_FOUND can trigger multiple times for the same device.
                        // The repository layer will handle deduplication.
                        val printer = BluetoothPrinter(
                            name = it.name, // Requires BLUETOOTH_CONNECT on Android 12+, which we assume is granted if SCAN is.
                            macAddress = it.address,
                            rssi = if (rssi == Short.MIN_VALUE.toInt()) null else rssi
                        )
                        trySend(printer)
                    }
                }
            }
        }

        val filter = IntentFilter(BluetoothDevice.ACTION_FOUND)
        context.registerReceiver(receiver, filter)

        // Start discovery
        if (bluetoothAdapter.isDiscovering) {
            bluetoothAdapter.cancelDiscovery()
        }
        bluetoothAdapter.startDiscovery()

        awaitClose {
            // Clean up when the flow is cancelled/closed
            if (hasScanPermission()) {
                bluetoothAdapter.cancelDiscovery()
            }
            context.unregisterReceiver(receiver)
        }
    }
}
