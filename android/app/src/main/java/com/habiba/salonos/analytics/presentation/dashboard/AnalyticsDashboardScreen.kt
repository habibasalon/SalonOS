package com.habiba.salonos.analytics.presentation.dashboard

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.habiba.salonos.analytics.presentation.reports.AnalyticsReportScaffold

@Composable
fun AnalyticsDashboardScreen(modifier: Modifier = Modifier) {
    AnalyticsReportScaffold(
        title = "Analytics Dashboard",
        summary = listOf("Net sales" to "Rs 0", "Appointments" to "0", "Low stock" to "0"),
        rows = listOf("Top service" to "Not available", "Top product" to "Not available"),
        modifier = modifier
    )
}
