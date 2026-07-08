package com.habiba.salonos.core.bluetooth.data

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothSocket
import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.io.IOException
import java.util.UUID

import com.habiba.salonos.core.printer.domain.PrinterConnection

/**
 * Manages the Classic Bluetooth socket connection.
 */
class ClassicConnectionManager(private val context: Context) : PrinterConnection {

    private val bluetoothManager = context.getSystemService(BluetoothManager::class.java)
    private val bluetoothAdapter: BluetoothAdapter? = bluetoothManager?.adapter

    private var currentSocket: BluetoothSocket? = null

    // Standard SPP (Serial Port Profile) UUID for ESC/POS printers
    private val SPP_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

    /**
     * Attempts to connect to the printer with the given MAC address.
     * This is a suspending function that blocks on the IO dispatcher.
     * 
     * @param macAddress The MAC address of the target printer.
     * @param timeoutMillis Maximum time to wait for connection in milliseconds.
     * @return Result.success if connected, Result.failure if an error occurred.
     */
    @SuppressLint("MissingPermission") // We assume permissions are already granted by the UI gatekeeper
    suspend fun connect(macAddress: String, timeoutMillis: Long = 10000L): Result<Unit> = withContext(Dispatchers.IO) {
        if (bluetoothAdapter == null || !bluetoothAdapter.isEnabled) {
            return@withContext Result.failure(IllegalStateException("Bluetooth is not enabled."))
        }

        // 1. Cancel discovery if it is running. 
        // Discovery is a heavy process and will slow down or break connection attempts.
        if (bluetoothAdapter.isDiscovering) {
            bluetoothAdapter.cancelDiscovery()
        }

        // 2. Disconnect any existing connection first
        disconnect()

        return@withContext try {
            val device = bluetoothAdapter.getRemoteDevice(macAddress)
            val socket = device.createRfcommSocketToServiceRecord(SPP_UUID)
            
            // 3. Connect with a timeout
            withTimeout(timeoutMillis) {
                socket.connect() // This is a blocking call
            }
            
            currentSocket = socket
            Result.success(Unit)
            
        } catch (e: IOException) {
            // Includes: Device powered off, out of range, or SPP UUID not supported
            disconnect() // Clean up partially created socket
            Result.failure(e)
        } catch (e: Exception) {
            // Includes: TimeoutCancellationException from withTimeout
            disconnect()
            Result.failure(e)
        }
    }

    override val isConnected: Boolean
        get() = currentSocket?.isConnected == true

    override suspend fun write(bytes: ByteArray) = withContext(Dispatchers.IO) {
        val stream = currentSocket?.outputStream ?: throw IOException("Socket is not connected or output stream is null")
        stream.write(bytes)
        stream.flush()
    }

    /**
     * Closes the current socket if it exists.
     */
    override fun disconnect() {
        try {
            currentSocket?.close()
        } catch (e: IOException) {
            e.printStackTrace()
        } finally {
            currentSocket = null
        }
    }
}
