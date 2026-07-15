package com.habiba.salonos.catalog.presentation.edit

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
fun EditCatalogItemScreen(itemId: String? = null, modifier: Modifier = Modifier) {
    Scaffold(modifier = modifier.fillMaxSize()) { padding ->
        Column(Modifier.padding(padding).padding(16.dp)) {
            Text("Edit Catalog Item", style = MaterialTheme.typography.headlineSmall)
            Text(itemId ?: "Create a new catalog item", style = MaterialTheme.typography.bodyMedium)
        }
    }
}
