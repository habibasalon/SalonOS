package com.habiba.salonos.printer.ui

import android.app.Activity
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LinkOff
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton

import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import com.habiba.salonos.bluetooth.domain.ConnectionStatus
import com.habiba.salonos.bluetooth.ui.BluetoothViewModel
import com.habiba.salonos.SalonOSApplication

// ── Private palette tokens matching Stitch design ─────────────────────────────
private val GreenConnected      = Color(0xFF2D7D46)
private val GreenConnectedBg    = Color(0xFFE8F5E9)
private val GreenBar            = Color(0xFF34A853)
private val SurfaceContainerLow = Color(0xFFF2F4F7)
private val OutlineVariantColor = Color(0xFFC3C6D6)

/**
 * Connected Printer screen — Sprint 5.
 *
 * Design source: stitch_material_pos_printer/connected_printer/screen.png
 *
 * Sections (top to bottom):
 *   1. LargeTopAppBar with back arrow (collapses on scroll)
 *   2. Hero Card  — printer icon + name + pulsing Connected chip
 *                   Bento tiles: Paper Level | Battery | Signal row
 *   3. Primary Actions — Test Print (filled) + Disconnect (outlined)
 *   4. Specifications Card — address, status, paper, model
 *
 * @param macAddress    MAC address of the connected printer.
 * @param printerName   Human-readable name, or null if unavailable.
 * @param onNavigateBack Called by back arrow and Disconnect button.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConnectedPrinterScreen(
    macAddress: String,
    printerName: String?,
    modifier: Modifier = Modifier,
    onNavigateBack: () -> Unit = {},
) {
    val context  = LocalContext.current
    val activity = context as? Activity

    val viewModel: BluetoothViewModel = viewModel(
        factory = BluetoothViewModel.provideFactory(context.applicationContext as SalonOSApplication)
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val modelLabel = deriveModel(printerName)

    // Test-print transient state
    var testPrintState by remember { mutableStateOf(TestPrintState.IDLE) }
    val scope = rememberCoroutineScope()

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = {
                    Text(
                        text = "Connected Printer",
                        fontWeight = FontWeight.SemiBold,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor             = MaterialTheme.colorScheme.background,
                    scrolledContainerColor     = MaterialTheme.colorScheme.surface,
                    titleContentColor          = MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
                ),
                scrollBehavior = scrollBehavior,
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp),
        ) {

            // ── 1. Hero Card ─────────────────────────────────────────────────
            item {
                Spacer(Modifier.height(8.dp))
                HeroCard(printerName = printerName, macAddress = macAddress)
                Spacer(Modifier.height(20.dp))
            }

            // ── 2. Action Buttons ────────────────────────────────────────────
            item {
                // Test Print — filled primary (matches Stitch blue pill button)
                Button(
                    onClick = {
                        if (testPrintState == TestPrintState.IDLE) {
                            scope.launch {
                                testPrintState = TestPrintState.PRINTING
                                val result = viewModel.printTestReceipt()
                                if (result is com.habiba.salonos.printer.domain.PrintResult.Success) {
                                    testPrintState = TestPrintState.SUCCESS
                                    kotlinx.coroutines.delay(2000)
                                    testPrintState = TestPrintState.IDLE
                                } else if (result is com.habiba.salonos.printer.domain.PrintResult.Failure) {
                                    testPrintState = TestPrintState.IDLE
                                    val errorMsg = when (result.error) {
                                        is com.habiba.salonos.printer.domain.PrinterError.NoConnection -> "No printer connected."
                                        is com.habiba.salonos.printer.domain.PrinterError.Timeout -> "Printer connection timed out."
                                        is com.habiba.salonos.printer.domain.PrinterError.IoError -> "Failed to send data to printer."
                                    }
                                    snackbarHostState.showSnackbar(errorMsg)
                                }
                            }
                        }
                    },
                    enabled = testPrintState != TestPrintState.PRINTING,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor   = MaterialTheme.colorScheme.onPrimary,
                    ),
                ) {
                    val icon: ImageVector = when (testPrintState) {
                        TestPrintState.PRINTING -> Icons.Filled.Refresh
                        else                    -> Icons.Filled.Print
                    }
                    val label = when (testPrintState) {
                        TestPrintState.IDLE     -> "Test Print"
                        TestPrintState.PRINTING -> "Printing..."
                        TestPrintState.SUCCESS  -> "✓  Success"
                    }
                    Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(label, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                }

                Spacer(Modifier.height(12.dp))

                // Disconnect — outlined (matches Stitch border button)
                OutlinedButton(
                    onClick = {
                        viewModel.disconnect()
                        onNavigateBack()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Filled.LinkOff,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = MaterialTheme.colorScheme.error,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Disconnect", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                }

                Spacer(Modifier.height(20.dp))
            }

            // ── 3. Specifications Card ───────────────────────────────────────
            item {
                SpecificationsCard(
                    macAddress       = macAddress,
                    connectionStatus = uiState.connectionStatus,
                    modelLabel       = modelLabel,
                )
                Spacer(Modifier.height(32.dp))
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Hero Card
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun HeroCard(printerName: String?, macAddress: String) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue  = 0.35f,
        animationSpec = infiniteRepeatable(
            animation  = tween(durationMillis = 1100),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulseAlpha",
    )

    Card(
        modifier  = Modifier.fillMaxWidth(),
        shape     = RoundedCornerShape(24.dp),
        colors    = CardDefaults.cardColors(containerColor = Color.White),
        border    = BorderStroke(1.dp, OutlineVariantColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(modifier = Modifier.padding(24.dp)) {

            // Header: printer icon avatar + Connected chip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.Top,
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Print,
                        contentDescription = "Printer",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(36.dp),
                    )
                }

                // Pulsing green "Connected" chip
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(GreenConnectedBg)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment     = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(GreenConnected.copy(alpha = pulseAlpha))
                    )
                    Text(
                        text  = "Connected",
                        style = MaterialTheme.typography.labelMedium,
                        color = GreenConnected,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Printer name + MAC address
            Text(
                text  = printerName ?: "Unknown Printer",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text  = macAddress,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(20.dp))

            // Bento status tiles — 2-column grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                StatusTile(
                    modifier = Modifier.weight(1f),
                    icon  = Icons.Filled.Description,
                    label = "PAPER LEVEL",
                    value = "—",
                )
                StatusTile(
                    modifier = Modifier.weight(1f),
                    icon  = Icons.Filled.BatteryFull,
                    label = "BATTERY",
                    value = "—",
                )
            }

            Spacer(Modifier.height(12.dp))

            // Full-width signal row
            SignalTile()
        }
    }
}

/**
 * Small bento tile for Paper Level / Battery.
 * Shows icon + value header, a label, and a greyed-out progress bar placeholder.
 */
@Composable
private fun StatusTile(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    label: String,
    value: String,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceContainerLow)
            .padding(14.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text  = value,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text  = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                letterSpacing = 0.8.sp,
                fontSize = 10.sp,
            )
            Spacer(Modifier.height(10.dp))
            // Placeholder greyed bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(OutlineVariantColor)
            )
        }
    }
}

/**
 * Full-width tile showing connection type and signal bars.
 */
@Composable
private fun SignalTile() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceContainerLow)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment     = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Filled.SignalCellularAlt,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp),
            )
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text  = "CONNECTION",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 0.8.sp,
                    fontSize = 10.sp,
                )
                Text(
                    text  = "Bluetooth Classic",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }

        // 4-bar filled chart (all bars = strong signal / connected state)
        Row(
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment     = Alignment.Bottom,
            modifier = Modifier.height(16.dp),
        ) {
            listOf(4.dp, 7.dp, 11.dp, 16.dp).forEach { h ->
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(h)
                        .clip(RoundedCornerShape(2.dp))
                        .background(MaterialTheme.colorScheme.primary)
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Specifications Card
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun SpecificationsCard(
    macAddress: String,
    connectionStatus: ConnectionStatus,
    modelLabel: String,
) {
    Card(
        modifier  = Modifier.fillMaxWidth(),
        shape     = RoundedCornerShape(16.dp),
        colors    = CardDefaults.cardColors(containerColor = Color.White),
        border    = BorderStroke(1.dp, OutlineVariantColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {

            // Card header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically,
            ) {
                Text(
                    text  = "Specifications",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Icon(
                    imageVector = Icons.Filled.Info,
                    contentDescription = "Info",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
            }

            Spacer(Modifier.height(4.dp))

            SpecRow(label = "Bluetooth Address", value = macAddress)
            HorizontalDivider(color = OutlineVariantColor.copy(alpha = 0.5f))
            SpecRow(
                label = "Connection Status",
                value = when (connectionStatus) {
                    ConnectionStatus.CONNECTED  -> "Connected"
                    ConnectionStatus.CONNECTING -> "Connecting..."
                    ConnectionStatus.FAILED     -> "Failed"
                    ConnectionStatus.IDLE       -> "Idle"
                },
                valueColor = when (connectionStatus) {
                    ConnectionStatus.CONNECTED -> GreenConnected
                    ConnectionStatus.FAILED    -> Color(0xFFBA1A1A)
                    else                       -> null
                },
            )
            HorizontalDivider(color = OutlineVariantColor.copy(alpha = 0.5f))
            SpecRow(label = "Paper Status", value = "Not available", valueDimmed = true)
            HorizontalDivider(color = OutlineVariantColor.copy(alpha = 0.5f))
            SpecRow(label = "Model", value = modelLabel, valueDimmed = modelLabel == "—")
        }
    }
}

@Composable
private fun SpecRow(
    label: String,
    value: String,
    valueColor: Color? = null,
    valueDimmed: Boolean = false,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment     = Alignment.CenterVertically,
    ) {
        Text(
            text  = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text  = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (!valueDimmed) FontWeight.SemiBold else FontWeight.Normal,
            color = valueColor
                ?: if (valueDimmed) MaterialTheme.colorScheme.onSurfaceVariant
                else MaterialTheme.colorScheme.onSurface,
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Helpers
// ─────────────────────────────────────────────────────────────────────────────

private enum class TestPrintState { IDLE, PRINTING, SUCCESS }

/**
 * Derives a human-readable model string from a Bluetooth device name.
 * Covers known thermal printer naming conventions.
 */
private fun deriveModel(name: String?): String = when {
    name == null               -> "—"
    name.startsWith("RPP")    -> "RPP Series Thermal"
    name.startsWith("MP")     -> "MP Series Thermal"
    name.startsWith("TM-")    -> "Epson TM Series"
    name.startsWith("TSP")    -> "Star TSP Series"
    name.startsWith("MTP")    -> "Seiko MTP Series"
    else                      -> "—"
}
