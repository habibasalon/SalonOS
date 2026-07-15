package com.habiba.salonos.invoices.presentation.list
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.habiba.salonos.invoices.domain.model.InvoiceAggregate
import com.habiba.salonos.invoices.domain.repository.InvoiceRepository
import kotlinx.coroutines.flow.*
data class InvoiceListUiState(val invoices: List<InvoiceAggregate> = emptyList(), val isLoading: Boolean = true, val error: String? = null)
class InvoiceListViewModel(repository: InvoiceRepository) : ViewModel() { val uiState = repository.observeInvoicesForToday().map { InvoiceListUiState(it, false) }.catch { emit(InvoiceListUiState(isLoading = false, error = it.message)) }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), InvoiceListUiState()) }
