package com.habiba.salonos.invoices.presentation.detail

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
@Composable fun InvoiceDetailScreen(state: InvoiceDetailUiState, onPay: () -> Unit, onBack: () -> Unit) {
    Scaffold(topBar = { TopAppBar(title = { Text(state.invoice?.invoice?.invoiceNumber ?: "Invoice") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } }) }) { padding ->
        val aggregate = state.invoice
        when { state.isLoading -> CircularProgressIndicator(Modifier.padding(padding).padding(24.dp)); aggregate == null -> Text(state.error ?: "Invoice not found", Modifier.padding(padding).padding(24.dp)); else ->
            LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item { Text("Status: ${aggregate.invoice.status}") }
                items(aggregate.items, key = { it.id }) { item -> Text("${item.name} × ${item.quantity}: ${MoneyFormatter.formatSimple(item.lineTotal)}") }
                item { HorizontalDivider(); Text("Total: ${MoneyFormatter.formatSimple(aggregate.invoice.grandTotal)}"); Text("Paid: ${MoneyFormatter.formatSimple(aggregate.invoice.paidAmount)}"); Text("Remaining: ${MoneyFormatter.formatSimple(aggregate.invoice.remainingAmount)}") }
                if (aggregate.invoice.remainingAmount.isPositive()) item { Button(onClick = onPay, modifier = Modifier.fillMaxWidth()) { Text("Receive Payment") } }
            }
        }
    }
}
