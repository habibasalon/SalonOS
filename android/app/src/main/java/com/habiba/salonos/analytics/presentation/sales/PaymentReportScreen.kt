package com.habiba.salonos.analytics.presentation.sales

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.habiba.salonos.analytics.presentation.reports.AnalyticsReportScaffold

@Composable
fun PaymentReportScreen(modifier: Modifier = Modifier) {
    AnalyticsReportScaffold(
        title = "Payment Report",
        summary = listOf("Cash" to "Rs 0", "Card" to "Rs 0", "Refunds" to "Rs 0"),
        rows = listOf("Split payments" to "0", "Failed payments" to "0"),
        modifier = modifier
    )
}
