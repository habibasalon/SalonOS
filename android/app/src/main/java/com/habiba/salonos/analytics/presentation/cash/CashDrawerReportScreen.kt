package com.habiba.salonos.analytics.presentation.cash

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.habiba.salonos.analytics.presentation.reports.AnalyticsReportScaffold

@Composable
fun CashDrawerReportScreen(modifier: Modifier = Modifier) {
    AnalyticsReportScaffold(
        title = "Cash Drawer Report",
        summary = listOf("Opening" to "Rs 0", "Cash payments" to "Rs 0", "Expected close" to "Rs 0"),
        rows = listOf("Cash refunds" to "Rs 0", "Difference" to "Blocked"),
        modifier = modifier
    )
}
