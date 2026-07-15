package com.habiba.salonos.printer.receipt

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.habiba.salonos.shared.domain.money.MoneyFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable fun ReceiptPreviewScreen(state: ReceiptPreviewUiState, onPrint: () -> Unit, onPrinterSetup: () -> Unit, onBack: () -> Unit) {
    Scaffold(topBar = { TopAppBar(title = { Text("Receipt Preview") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } }) }) { padding ->
        val receipt = state.receipt
        when { state.isLoading -> CircularProgressIndicator(Modifier.padding(padding).padding(24.dp)); receipt == null -> Text(state.error ?: "Receipt unavailable", Modifier.padding(padding).padding(24.dp)); else ->
            LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item { Text(receipt.businessName, style = MaterialTheme.typography.headlineSmall); Text(receipt.type.name.replace('_', ' ')); Text(receipt.reference.invoiceNumber.orEmpty()); Text(receipt.reference.paymentNumber.orEmpty()) }
                items(receipt.lines) { line -> Text("${line.name} × ${line.quantity}: ${line.amount?.let(MoneyFormatter::formatSimple).orEmpty()}") }
                item { HorizontalDivider(); Text("Invoice total: ${MoneyFormatter.formatSimple(receipt.totals.invoiceTotal)}"); Text("Received now: ${MoneyFormatter.formatSimple(receipt.totals.receivedThisTransaction)}"); Text("Paid to date: ${MoneyFormatter.formatSimple(receipt.totals.paidToDate)}"); Text("Remaining: ${MoneyFormatter.formatSimple(receipt.totals.remainingBalance)}") }
                state.printMessage?.let { item { Text(it, color = if (it.startsWith("Print failed")) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary) } }
                item { Button(onClick = onPrint, enabled = !state.isPrinting, modifier = Modifier.fillMaxWidth()) { Text(if (state.isPrinting) "Printing…" else "Print Receipt") }; OutlinedButton(onClick = onPrinterSetup, modifier = Modifier.fillMaxWidth()) { Text("Printer Setup / Test Print") } }
            }
        }
    }
}
