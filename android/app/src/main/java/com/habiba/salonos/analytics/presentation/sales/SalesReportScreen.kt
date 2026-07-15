package com.habiba.salonos.analytics.presentation.sales

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.habiba.salonos.analytics.presentation.reports.AnalyticsReportScaffold

@Composable
fun SalesReportScreen(modifier: Modifier = Modifier) {
    AnalyticsReportScaffold(
        title = "Sales Report",
        summary = listOf("Gross sales" to "Rs 0", "Net sales" to "Rs 0", "Refunds" to "Rs 0"),
        rows = listOf("Average ticket" to "Rs 0", "Invoices" to "0"),
        modifier = modifier
    )
}
