package com.habiba.salonos.invoices.presentation.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.habiba.salonos.invoices.domain.model.InvoiceAggregate
import com.habiba.salonos.invoices.domain.repository.InvoiceRepository
import kotlinx.coroutines.flow.*
import java.util.UUID

data class InvoiceDetailUiState(val invoice: InvoiceAggregate? = null, val isLoading: Boolean = true, val error: String? = null)
class InvoiceDetailViewModel(repository: InvoiceRepository, id: UUID) : ViewModel() {
    val uiState = repository.observeInvoice(id).map { InvoiceDetailUiState(it, false, if (it == null) "Invoice not found" else null) }
        .catch { emit(InvoiceDetailUiState(null, false, it.message ?: "Unable to load invoice")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), InvoiceDetailUiState())
}
