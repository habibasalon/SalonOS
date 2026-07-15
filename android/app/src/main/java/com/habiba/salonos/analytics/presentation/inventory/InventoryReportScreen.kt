package com.habiba.salonos.analytics.presentation.inventory

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.habiba.salonos.analytics.presentation.reports.AnalyticsReportScaffold

@Composable
fun InventoryReportScreen(modifier: Modifier = Modifier) {
    AnalyticsReportScaffold(
        title = "Inventory Report",
        summary = listOf("Products" to "0", "Low stock" to "0", "Out of stock" to "0"),
        rows = listOf("Wastage" to "Rs 0", "Stock value" to "Rs 0"),
        modifier = modifier
    )
}
