package com.habiba.salonos.catalog.presentation.products

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun StockMovementScreen(itemId: String? = null, modifier: Modifier = Modifier) {
    Scaffold(modifier = modifier.fillMaxSize()) { padding ->
        Column(Modifier.padding(padding).padding(16.dp)) {
            Text("Stock Movements", style = MaterialTheme.typography.headlineSmall)
            Text(itemId ?: "Select a product to review movement history.", style = MaterialTheme.typography.bodyMedium)
        }
    }
}
