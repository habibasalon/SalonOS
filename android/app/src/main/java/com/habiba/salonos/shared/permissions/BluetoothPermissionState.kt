package com.habiba.salonos.shared.permissions

/**
 * Represents the current state of Bluetooth permissions required for the SDK.
 */
sealed interface BluetoothPermissionState {
    
    /**
     * Initial state. We haven't checked or requested permissions yet,
     * or the user hasn't interacted with the connect button.
     */
    data object NotRequested : BluetoothPermissionState

    /**
     * All required permissions for the current OS version have been granted.
     * Ready to scan or connect.
     */
    data object Granted : BluetoothPermissionState

    /**
     * One or more permissions were denied, but we can still request them again.
     * We should show a rationale explaining why we need the permission.
     */
    data object Denied : BluetoothPermissionState

    /**
     * One or more permissions were denied and the user checked "Don't ask again"
     * (or the OS automatically blocked future requests, typical in Android 11+ after 2 denials).
     * We must direct the user to the app settings to manually grant them.
     */
    data object PermanentlyDenied : BluetoothPermissionState
}
