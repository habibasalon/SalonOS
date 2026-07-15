package com.habiba.salonos.shared.permissions

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

/**
 * Handles the logic for which Bluetooth permissions are required
 * based on the Android API level, and checks their current status.
 */
interface BluetoothPermissionManager {
    /**
     * Returns the list of permission strings required for the current Android version.
     */
    val requiredPermissions: List<String>

    /**
     * Checks if all required permissions are currently granted.
     */
    fun hasAllPermissions(context: Context): Boolean

    /**
     * Checks if we should show a rationale for any of the required permissions.
     * This returns true if the user has previously denied the request, but not permanently.
     */
    fun shouldShowRationale(activity: Activity): Boolean
}

class DefaultBluetoothPermissionManager : BluetoothPermissionManager {

    override val requiredPermissions: List<String>
        get() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            // Android 12+ (API 31+)
            listOf(
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_CONNECT
            )
        } else {
            // Android 10, 11 (API 29, 30)
            // Location is required for BT scanning on older Android versions.
            listOf(
                Manifest.permission.ACCESS_FINE_LOCATION
            )
        }

    override fun hasAllPermissions(context: Context): Boolean {
        return requiredPermissions.all { permission ->
            ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
        }
    }

    override fun shouldShowRationale(activity: Activity): Boolean {
        return requiredPermissions.any { permission ->
            ActivityCompat.shouldShowRequestPermissionRationale(activity, permission)
        }
    }
}
