package com.habiba.salonos.analytics.presentation.customers

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.habiba.salonos.analytics.presentation.reports.AnalyticsReportScaffold

@Composable
fun CustomerReportScreen(modifier: Modifier = Modifier) {
    AnalyticsReportScaffold(
        title = "Customer Report",
        summary = listOf("Total customers" to "0", "New customers" to "0", "Returning" to "0"),
        rows = listOf("Inactive" to "0", "Birthdays" to "0"),
        modifier = modifier
    )
}
