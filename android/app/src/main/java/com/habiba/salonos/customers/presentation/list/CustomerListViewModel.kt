package com.habiba.salonos.customers.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.habiba.salonos.customers.domain.Customer
import com.habiba.salonos.customers.domain.repository.CustomerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface CustomerListUiState {
    object Loading : CustomerListUiState
    data class Success(val customers: List<Customer>) : CustomerListUiState
    data class Error(val message: String) : CustomerListUiState
}

class CustomerListViewModel(
    private val repository: CustomerRepository
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")

    val uiState: StateFlow<CustomerListUiState> = combine(
        repository.observeAll(),
        searchQuery
    ) { customers, query ->
        try {
            val filtered = if (query.isBlank()) {
                customers
            } else {
                customers.filter {
                    it.firstName.contains(query, ignoreCase = true) ||
                    it.lastName.contains(query, ignoreCase = true) ||
                    (it.phone?.contains(query) == true) ||
                    (it.email?.contains(query, ignoreCase = true) == true) ||
                    (it.notes?.contains(query, ignoreCase = true) == true) ||
                    (it.referralSource?.contains(query, ignoreCase = true) == true)
                }
            }
            CustomerListUiState.Success(filtered)
        } catch (e: Exception) {
            CustomerListUiState.Error(e.message ?: "An unexpected error occurred")
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CustomerListUiState.Loading
    )

    fun onSearchQueryChanged(query: String) {
        searchQuery.value = query
    }

    fun softDeleteCustomer(id: UUID) {
        viewModelScope.launch {
            repository.softDelete(id)
        }
    }
}
