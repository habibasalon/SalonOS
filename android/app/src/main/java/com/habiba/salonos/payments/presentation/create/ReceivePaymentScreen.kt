package com.habiba.salonos.payments.presentation.create

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.habiba.salonos.payments.domain.model.PaymentMethod
import com.habiba.salonos.shared.domain.money.MoneyFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable fun ReceivePaymentScreen(state: CreatePaymentUiState, onAmount: (String) -> Unit, onMethod: (PaymentMethod) -> Unit,
    onPost: () -> Unit, onBack: () -> Unit, onPosted: (String) -> Unit) {
    LaunchedEffect(state.paymentId) { state.paymentId?.let(onPosted) }
    Scaffold(topBar = { TopAppBar(title = { Text("Receive Payment") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } }) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (state.isLoading) CircularProgressIndicator()
            state.invoice?.invoice?.let { invoice -> Text(invoice.invoiceNumber, style = MaterialTheme.typography.titleLarge); Text("Remaining: ${MoneyFormatter.formatSimple(invoice.remainingAmount)}") }
            OutlinedTextField(state.amount, onAmount, label = { Text("Amount (PKR)") }, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { listOf(PaymentMethod.CASH, PaymentMethod.CARD, PaymentMethod.BANK_TRANSFER).forEach { method -> FilterChip(state.method == method, { onMethod(method) }, { Text(method.name.replace('_', ' ')) }) } }
            state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(onClick = onPost, enabled = !state.isSaving && state.invoice != null, modifier = Modifier.fillMaxWidth()) { Text(if (state.isSaving) "Posting…" else "Post Payment") }
            Text("Payment is saved before any print attempt. Printer failure cannot reverse or create payment success.", style = MaterialTheme.typography.bodySmall)
        }
    }
}
