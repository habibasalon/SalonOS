package com.habiba.salonos.payments.presentation.detail

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.habiba.salonos.shared.domain.money.MoneyFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable fun PaymentDetailScreen(state: PaymentDetailUiState, onReceipt: () -> Unit, onBack: () -> Unit) {
    Scaffold(topBar = { TopAppBar(title = { Text("Payment Detail") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } }) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (state.isLoading) CircularProgressIndicator()
            val payment = state.payment?.payment
            if (payment == null && !state.isLoading) Text(state.error ?: "Payment not found")
            payment?.let { Text(it.paymentNumber, style = MaterialTheme.typography.titleLarge); Text("Status: ${it.status}"); Text("Received: ${MoneyFormatter.formatSimple(it.totalAmount)}"); Button(onClick = onReceipt, modifier = Modifier.fillMaxWidth()) { Text("Receipt Preview") } }
        }
    }
}
