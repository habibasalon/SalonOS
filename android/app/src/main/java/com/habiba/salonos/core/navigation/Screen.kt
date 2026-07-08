package com.habiba.salonos.core.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/**
 * Sealed hierarchy of navigation destinations.
 */
sealed class Screen {

    /**
     * Bluetooth screen — the entry point of the application.
     * Displays the SDK title, scan button, and discovered devices.
     */
    @Serializable
    data object Bluetooth : Screen(), NavKey

    /**
     * Connected Printer screen.
     * Pushed automatically when [ConnectionStatus.CONNECTED] is emitted.
     *
     * @param macAddress  The MAC address of the connected printer.
     * @param printerName The human-readable name, or null if unavailable.
     */
    @Serializable
    data class ConnectedPrinter(
        val macAddress: String,
        val printerName: String?,
    ) : Screen(), NavKey
}
