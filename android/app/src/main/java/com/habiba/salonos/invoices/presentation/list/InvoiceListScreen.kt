package com.habiba.salonos.invoices.presentation.list
import androidx.compose.foundation.clickable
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
import java.util.UUID
@OptIn(ExperimentalMaterial3Api::class)
@Composable fun InvoiceListScreen(state: InvoiceListUiState, onInvoice: (UUID) -> Unit, onBack: () -> Unit) { Scaffold(topBar = { TopAppBar(title = { Text("Select Invoice") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } }) }) { padding ->
    when { state.isLoading -> CircularProgressIndicator(Modifier.padding(padding).padding(24.dp)); state.error != null -> Text(state.error, Modifier.padding(padding).padding(24.dp)); state.invoices.none { it.invoice.remainingAmount.isPositive() } -> Text("No unpaid invoices today.", Modifier.padding(padding).padding(24.dp)); else -> LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { items(state.invoices.filter { it.invoice.remainingAmount.isPositive() }, key = { it.invoice.id }) { row -> Card(Modifier.fillMaxWidth().clickable { onInvoice(row.invoice.id) }) { Column(Modifier.padding(16.dp)) { Text(row.invoice.invoiceNumber); Text("Remaining ${MoneyFormatter.formatSimple(row.invoice.remainingAmount)}") } } } }
    }
} }
