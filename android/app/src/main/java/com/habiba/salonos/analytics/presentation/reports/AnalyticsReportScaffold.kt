package com.habiba.salonos.analytics.presentation.reports

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.habiba.salonos.analytics.domain.filter.ReportDateRangePreset

@Composable
fun AnalyticsReportScaffold(
    title: String,
    summary: List<Pair<String, String>>,
    rows: List<Pair<String, String>>,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    selectedPreset: ReportDateRangePreset = ReportDateRangePreset.TODAY
) {
    Scaffold(modifier = modifier.fillMaxSize()) { padding ->
        Column(
            modifier = Modifier.padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(title, style = MaterialTheme.typography.headlineSmall)
            ReportFilterBar(selectedPreset = selectedPreset)
            when {
                isLoading -> CircularProgressIndicator()
                errorMessage != null -> Text(errorMessage, color = MaterialTheme.colorScheme.error)
                summary.isEmpty() && rows.isEmpty() -> Text("No report data for this range.", style = MaterialTheme.typography.bodyMedium)
                else -> {
                    SummaryCards(summary)
                    rows.forEach { (label, value) -> ReportRow(label, value) }
                }
            }
        }
    }
}

@Composable
private fun SummaryCards(items: List<Pair<String, String>>) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items.forEach { (label, value) ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text(label, style = MaterialTheme.typography.labelMedium)
                    Text(value, style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

@Composable
private fun ReportRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}
