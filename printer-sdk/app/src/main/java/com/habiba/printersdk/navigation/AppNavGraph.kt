package com.habiba.printersdk.navigation

import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.habiba.printersdk.ui.screens.bluetooth.BluetoothScreen
import com.habiba.printersdk.ui.screens.printer.ConnectedPrinterScreen

/**
 * Application navigation graph.
 *
 * Navigation flow (Sprint 5):
 *   BluetoothScreen  ──(CONNECTED)──►  ConnectedPrinterScreen
 *                    ◄──(back)─────────
 *                    ◄──(Disconnect)───  also clears connection state
 */
@Composable
fun AppNavGraph() {
    val backStack = rememberNavBackStack(Screen.Bluetooth)

    NavDisplay(
        backStack = backStack,
        onBack    = { backStack.removeLastOrNull() },
        entryProvider = entryProvider {

            entry<Screen.Bluetooth> {
                BluetoothScreen(
                    modifier = Modifier.safeDrawingPadding(),
                    onNavigateToConnectedPrinter = { macAddress, printerName ->
                        backStack.add(Screen.ConnectedPrinter(macAddress, printerName))
                    }
                )
            }

            entry<Screen.ConnectedPrinter> { key ->
                ConnectedPrinterScreen(
                    macAddress  = key.macAddress,
                    printerName = key.printerName,
                    modifier    = Modifier.safeDrawingPadding(),
                    onNavigateBack = { backStack.removeLastOrNull() },
                )
            }
        },
    )
}

