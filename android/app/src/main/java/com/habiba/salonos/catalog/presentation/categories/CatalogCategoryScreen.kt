package com.habiba.salonos.catalog.presentation.categories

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
fun CatalogCategoryScreen(modifier: Modifier = Modifier) {
    Scaffold(modifier = modifier.fillMaxSize()) { padding ->
        Column(Modifier.padding(padding).padding(16.dp)) {
            Text("Catalog Categories", style = MaterialTheme.typography.headlineSmall)
            Text("Service and product categories will appear here.", style = MaterialTheme.typography.bodyMedium)
        }
    }
}
