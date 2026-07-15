package com.habiba.salonos.analytics.presentation.staff

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.habiba.salonos.analytics.presentation.reports.AnalyticsReportScaffold

@Composable
fun StaffReportScreen(modifier: Modifier = Modifier) {
    AnalyticsReportScaffold(
        title = "Staff Report",
        summary = listOf("Service revenue" to "Rs 0", "Product revenue" to "Rs 0", "Appointments" to "0"),
        rows = listOf("Commission estimate" to "Blocked", "Average ticket" to "Rs 0"),
        modifier = modifier
    )
}
