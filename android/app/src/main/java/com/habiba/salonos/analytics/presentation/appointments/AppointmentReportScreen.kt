package com.habiba.salonos.analytics.presentation.appointments

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.habiba.salonos.analytics.presentation.reports.AnalyticsReportScaffold

@Composable
fun AppointmentReportScreen(modifier: Modifier = Modifier) {
    AnalyticsReportScaffold(
        title = "Appointment Report",
        summary = listOf("Completed" to "0", "Cancelled" to "0", "No-show" to "0"),
        rows = listOf("Walk-ins" to "0", "Average duration" to "0 min"),
        modifier = modifier
    )
}
