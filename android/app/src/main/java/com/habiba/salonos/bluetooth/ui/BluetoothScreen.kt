package com.habiba.salonos.bluetooth.ui

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Print
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.habiba.salonos.R
import com.habiba.salonos.SalonOSApplication
import com.habiba.salonos.bluetooth.domain.BluetoothPrinter
import com.habiba.salonos.bluetooth.domain.ConnectionStatus
import com.habiba.salonos.shared.permissions.PermissionBottomSheet

private val GreenConnected = Color(0xFF2D7D46)
private val GreenConnectedContainer = Color(0xFFE8F5E9)

/**
 * Bluetooth Discovery screen.
 *
 * @param onNavigateToConnectedPrinter Invoked automatically when [ConnectionStatus.CONNECTED] is
 *   observed. Pushes [Screen.ConnectedPrinter] onto the back stack.
 */
@Composable
fun BluetoothScreen(
    modifier: Modifier = Modifier,
    onNavigateToConnectedPrinter: (macAddress: String, printerName: String?) -> Unit = { _, _ -> },
) {
    val context = LocalContext.current
    val activity = context as Activity

    val viewModel: BluetoothViewModel = viewModel(
        factory = BluetoothViewModel.provideFactory(context.applicationContext as SalonOSApplication)
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // ── Auto-navigate on successful connection ───────────────────────────────
    LaunchedEffect(uiState.connectionStatus, uiState.targetMacAddress) {
        if (uiState.connectionStatus == ConnectionStatus.CONNECTED) {
            val mac  = uiState.targetMacAddress ?: return@LaunchedEffect
            if (!viewModel.consumeConnectedPrinterNavigation(mac)) return@LaunchedEffect
            val name = viewModel.printerNameFor(mac)
            onNavigateToConnectedPrinter(mac, name)
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        viewModel.onPermissionResult(activity, results)
    }

    BluetoothScreenContent(
        uiState = uiState,
        onScanClick = {
            viewModel.onScanClick(
                activity = activity,
                launchPermissionRequest = {
                    permissionLauncher.launch(viewModel.getRequiredPermissions())
                }
            )
        },
        onPrinterClick = { printer ->
            if (uiState.connectionStatus == ConnectionStatus.CONNECTED && uiState.targetMacAddress == printer.macAddress) {
                onNavigateToConnectedPrinter(printer.macAddress, printer.name)
            } else {
                viewModel.onPrinterClick(printer)
            }
        },
        modifier = modifier,
    )

    PermissionBottomSheet(
        permissionState = uiState.permissionState,
        onDismiss = { viewModel.dismissPermissionSheet() },
        onRetryClick = {
            permissionLauncher.launch(viewModel.getRequiredPermissions())
        },
        onOpenSettingsClick = {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
            }
            context.startActivity(intent)
            viewModel.dismissPermissionSheet()
        }
    )
}

@Composable
internal fun BluetoothScreenContent(
    uiState: BluetoothUiState,
    onScanClick: () -> Unit,
    onPrinterClick: (BluetoothPrinter) -> Unit,
    modifier: Modifier = Modifier,
) {
    // Partition list: connected printer (if any) at the top, rest as "Previously Found"
    val connectedPrinter = uiState.discoveredPrinters.firstOrNull {
        it.macAddress == uiState.targetMacAddress &&
            uiState.connectionStatus == ConnectionStatus.CONNECTED
    }
    val previousPrinters = uiState.discoveredPrinters.filter {
        it.macAddress != connectedPrinter?.macAddress
    }

    // Show "Scan Again" CTA when we have prior results but are not currently scanning
    val showScanAgain = !uiState.isScanning && uiState.discoveredPrinters.isNotEmpty()

    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp),
        ) {
            item {
                Spacer(Modifier.height(28.dp))

                // App bar row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Print,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }

                Spacer(Modifier.height(28.dp))

                // Headline
                Text(
                    text = if (uiState.isScanning) "Discovery in progress" else "Nearby Printers",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                )

                if (uiState.isScanning) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Searching for nearby printers via Bluetooth...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Spacer(Modifier.height(20.dp))

                // Scan / Stop button
                Button(
                    onClick = onScanClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                    )
                ) {
                    if (uiState.isScanning) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                        Spacer(Modifier.width(10.dp))
                        Text("Stop Scanning", fontWeight = FontWeight.SemiBold)
                    } else {
                        Text("Scan for Printers", fontWeight = FontWeight.SemiBold)
                    }
                }

                Spacer(Modifier.height(24.dp))
            }

            // ── Connected section ─────────────────────────────────────────────
            if (connectedPrinter != null) {
                item {
                    SectionLabel("✓  Connected")
                    Spacer(Modifier.height(8.dp))
                }
                item {
                    PrinterListItem(
                        printer = connectedPrinter,
                        globalConnectionStatus = ConnectionStatus.CONNECTED,
                        onClick = { onPrinterClick(connectedPrinter) }
                    )
                    Spacer(Modifier.height(20.dp))
                }
            }

            // ── Previously found / discovered section ─────────────────────────
            if (previousPrinters.isNotEmpty()) {
                item {
                    SectionLabel(
                        if (connectedPrinter != null) "Previously Found" else "Discovered Devices"
                    )
                    Spacer(Modifier.height(8.dp))
                }
                items(previousPrinters, key = { it.macAddress }) { printer ->
                    val isTargeted = uiState.targetMacAddress == printer.macAddress
                    PrinterListItem(
                        printer = printer,
                        globalConnectionStatus = if (isTargeted) uiState.connectionStatus else ConnectionStatus.IDLE,
                        onClick = { onPrinterClick(printer) }
                    )
                    Spacer(Modifier.height(8.dp))
                }
            }

            // Scanning spinner when list is empty
            if (uiState.isScanning && uiState.discoveredPrinters.isEmpty()) {
                item {
                    Spacer(Modifier.height(16.dp))
                    LookingForMoreCard()
                }
            }

            // ── Scan Again CTA (post-disconnect state) ────────────────────────
            if (showScanAgain) {
                item {
                    Spacer(Modifier.height(16.dp))
                    OutlinedButton(
                        onClick = onScanClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Text(
                            text = "Scan Again",
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.5.sp,
    )
}

@Composable
private fun LookingForMoreCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(28.dp),
                strokeWidth = 2.5.dp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Looking for more devices...",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
fun PrinterListItem(
    printer: BluetoothPrinter,
    globalConnectionStatus: ConnectionStatus,
    onClick: () -> Unit
) {
    val isConnected   = globalConnectionStatus == ConnectionStatus.CONNECTED
    val isConnecting  = globalConnectionStatus == ConnectionStatus.CONNECTING
    val isFailed      = globalConnectionStatus == ConnectionStatus.FAILED

    val cardContainerColor = when {
        isConnected  -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f)
        else         -> MaterialTheme.colorScheme.surface
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardContainerColor),
        border = androidx.compose.foundation.BorderStroke(
            width = if (isConnected) 1.5.dp else 1.dp,
            color = if (isConnected)
                MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
            else
                MaterialTheme.colorScheme.outlineVariant,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Printer icon avatar
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        if (isConnected)
                            MaterialTheme.colorScheme.primaryContainer
                        else
                            MaterialTheme.colorScheme.surfaceVariant
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.Print,
                    contentDescription = null,
                    tint = if (isConnected)
                        MaterialTheme.colorScheme.primary
                    else
                        MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp),
                )
            }

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = printer.name ?: "Unknown Device",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = printer.macAddress,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                // Connection status badge
                if (globalConnectionStatus != ConnectionStatus.IDLE) {
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (isConnecting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(10.dp),
                                strokeWidth = 1.5.dp,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Spacer(Modifier.width(5.dp))
                        } else if (isConnected) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(GreenConnected)
                            )
                            Spacer(Modifier.width(5.dp))
                        }
                        Text(
                            text = when (globalConnectionStatus) {
                                ConnectionStatus.CONNECTING -> "Connecting..."
                                ConnectionStatus.CONNECTED  -> "Connected"
                                ConnectionStatus.FAILED     -> "Connection Failed"
                                else -> ""
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = when (globalConnectionStatus) {
                                ConnectionStatus.CONNECTED  -> GreenConnected
                                ConnectionStatus.FAILED     -> MaterialTheme.colorScheme.error
                                else                        -> MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }

            // Signal strength badge
            if (printer.rssi != null) {
                val rssiLabel = when {
                    printer.rssi >= -60 -> "EXCELLENT"
                    printer.rssi >= -70 -> "GOOD"
                    else                -> "WEAK"
                }
                val rssiColor = when {
                    printer.rssi >= -60 -> MaterialTheme.colorScheme.primary
                    printer.rssi >= -70 -> Color(0xFF795600)
                    else                -> MaterialTheme.colorScheme.error
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    // Simple bar indicator
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.Bottom,
                        modifier = Modifier.height(14.dp),
                    ) {
                        listOf(4.dp, 7.dp, 10.dp, 14.dp).forEachIndexed { i, h ->
                            val filled = when {
                                printer.rssi >= -60 -> true
                                printer.rssi >= -70 -> i < 3
                                else                -> i < 2
                            }
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .height(h)
                                    .clip(RoundedCornerShape(1.dp))
                                    .background(
                                        if (filled) rssiColor
                                        else MaterialTheme.colorScheme.outlineVariant
                                    )
                            )
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = rssiLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = rssiColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                    )
                }
            }
        }
    }
}
