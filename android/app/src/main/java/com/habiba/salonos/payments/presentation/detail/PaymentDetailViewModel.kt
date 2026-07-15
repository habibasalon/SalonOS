package com.habiba.salonos.payments.presentation.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.habiba.salonos.payments.domain.model.PaymentAggregate
import com.habiba.salonos.payments.domain.repository.PaymentRepository
import kotlinx.coroutines.flow.*

data class PaymentDetailUiState(val payment: PaymentAggregate? = null, val isLoading: Boolean = true, val error: String? = null)
class PaymentDetailViewModel(repository: PaymentRepository, id: String) : ViewModel() {
    val uiState = repository.observePayment(id).map { PaymentDetailUiState(it, false, if (it == null) "Payment not found" else null) }
        .catch { emit(PaymentDetailUiState(null, false, it.message ?: "Unable to load payment")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PaymentDetailUiState())
}
