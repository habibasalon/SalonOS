package com.habiba.salonos.catalog.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.habiba.salonos.catalog.domain.model.CatalogItem
import com.habiba.salonos.catalog.domain.model.CatalogItemType
import com.habiba.salonos.shared.domain.money.MoneyFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogMvpScreen(type: CatalogItemType, state: CatalogUiState, onNameChange: (String) -> Unit,
    onPriceChange: (String) -> Unit, onDurationChange: (String) -> Unit, onStockChange: (String) -> Unit,
    onCreate: () -> Unit, onBack: () -> Unit) {
    val isService = type == CatalogItemType.SERVICE
    val title = if (isService) "Services" else "Products"
    val rows = if (isService) state.services else state.products
    Scaffold(topBar = { TopAppBar(title = { Text(title) }, navigationIcon = {
        IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
    }) }) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Create ${if (isService) "service" else "product"}", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(state.form.name, onNameChange, label = { Text("Name") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(state.form.price, onPriceChange, label = { Text("Price (PKR)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
                    if (isService) OutlinedTextField(state.form.durationMinutes, onDurationChange, label = { Text("Duration minutes") }, modifier = Modifier.fillMaxWidth())
                    else OutlinedTextField(state.form.initialStock, onStockChange, label = { Text("Initial stock") }, modifier = Modifier.fillMaxWidth())
                    state.form.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    Button(onClick = onCreate, enabled = !state.form.isSaving, modifier = Modifier.fillMaxWidth()) { Text(if (state.form.isSaving) "Saving…" else "Save") }
                }
            }
            if (state.isLoading) item { CircularProgressIndicator() }
            else if (rows.isEmpty()) item { Text("No ${title.lowercase()} yet.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
            else items(rows, key = { it.id }) { CatalogRow(it) }
        }
    }
}

@Composable private fun CatalogRow(item: CatalogItem) { Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp)) {
    Text(item.name, style = MaterialTheme.typography.titleMedium); Text(MoneyFormatter.formatSimple(item.basePrice))
    Text(if (item.type == CatalogItemType.SERVICE) "${item.durationMinutes} minutes" else "Stock: ${item.stockQuantity}")
} } }
