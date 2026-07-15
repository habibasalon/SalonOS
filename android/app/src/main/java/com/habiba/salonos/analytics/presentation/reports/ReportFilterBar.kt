package com.habiba.salonos.analytics.presentation.reports

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.habiba.salonos.analytics.domain.filter.ReportDateRangePreset

@Composable
fun ReportFilterBar(
    selectedPreset: ReportDateRangePreset,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        listOf(
            ReportDateRangePreset.TODAY,
            ReportDateRangePreset.THIS_WEEK,
            ReportDateRangePreset.THIS_MONTH,
            ReportDateRangePreset.CUSTOM
        ).forEach { preset ->
            FilterChip(
                selected = preset == selectedPreset,
                onClick = {},
                label = { Text(preset.name.replace('_', ' ')) }
            )
        }
    }
}
