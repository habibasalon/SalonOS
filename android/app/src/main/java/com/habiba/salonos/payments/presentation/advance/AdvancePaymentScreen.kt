package com.habiba.salonos.payments.presentation.advance

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable
fun AdvancePaymentScreen(
    viewModel: AdvancePaymentViewModel,
    customerId: String? = null
) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = "Advance Payment Screen (Customer: $customerId)")
    }
}
