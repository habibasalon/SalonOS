package com.habiba.salonos.customers.presentation.edit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.habiba.salonos.customers.domain.Customer
import com.habiba.salonos.customers.domain.CustomerValidation
import com.habiba.salonos.customers.domain.repository.CustomerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.util.UUID

data class EditCustomerUiState(
    val customerId: UUID? = null,
    val firstName: String = "",
    val lastName: String = "",
    val phone: String = "",
    val alternatePhone: String = "",
    val email: String = "",
    val address: String = "",
    val notes: String = "",
    val referralSource: String = "",
    val firstNameError: String? = null,
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val saveSuccess: Boolean = false,
    val saveError: String? = null,
    val hasUnsavedChanges: Boolean = false
)

class EditCustomerViewModel(
    private val repository: CustomerRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditCustomerUiState())
    val uiState: StateFlow<EditCustomerUiState> = _uiState.asStateFlow()

    private var originalCustomer: Customer? = null

    fun loadCustomer(id: UUID) {
        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            val customer = repository.observeById(id).firstOrNull()
            if (customer != null) {
                originalCustomer = customer
                _uiState.update {
                    it.copy(
                        customerId = customer.id,
                        firstName = customer.firstName,
                        lastName = customer.lastName,
                        phone = customer.phone ?: "",
                        alternatePhone = customer.alternatePhone ?: "",
                        email = customer.email ?: "",
                        address = customer.address ?: "",
                        notes = customer.notes ?: "",
                        referralSource = customer.referralSource ?: "",
                        isLoading = false,
                        hasUnsavedChanges = false
                    )
                }
            } else {
                _uiState.update { it.copy(isLoading = false, saveError = "Customer not found") }
            }
        }
    }

    private fun markUnsavedChanges() {
        _uiState.update { it.copy(hasUnsavedChanges = true) }
    }

    fun updateFirstName(name: String) {
        _uiState.update { it.copy(firstName = name, firstNameError = null) }
        markUnsavedChanges()
    }
    
    fun updateLastName(name: String) {
        _uiState.update { it.copy(lastName = name) }
        markUnsavedChanges()
    }

    fun updatePhone(phone: String) {
        _uiState.update { it.copy(phone = phone) }
        markUnsavedChanges()
    }

    fun updateAlternatePhone(phone: String) {
        _uiState.update { it.copy(alternatePhone = phone) }
        markUnsavedChanges()
    }

    fun updateEmail(email: String) {
        _uiState.update { it.copy(email = email) }
        markUnsavedChanges()
    }
    
    fun updateAddress(address: String) {
        _uiState.update { it.copy(address = address) }
        markUnsavedChanges()
    }

    fun updateNotes(notes: String) {
        _uiState.update { it.copy(notes = notes) }
        markUnsavedChanges()
    }

    fun updateReferralSource(source: String) {
        _uiState.update { it.copy(referralSource = source) }
        markUnsavedChanges()
    }

    fun saveCustomer() {
        val state = _uiState.value
        val customerToUpdate = originalCustomer ?: return

        val validation = CustomerValidation.validate(state.firstName, state.phone, state.email)

        if (!validation.isSuccessful) {
            _uiState.update { it.copy(firstNameError = validation.errorMessage) }
            return
        }

        _uiState.update { it.copy(isSaving = true, saveError = null) }

        viewModelScope.launch {
            try {
                val updatedCustomer = customerToUpdate.copy(
                    firstName = state.firstName.trim(),
                    lastName = state.lastName.trim(),
                    phone = CustomerValidation.normalizePhone(state.phone),
                    alternatePhone = CustomerValidation.normalizePhone(state.alternatePhone),
                    email = state.email.trim().takeIf { it.isNotBlank() },
                    address = state.address.trim().takeIf { it.isNotBlank() },
                    notes = state.notes.trim().takeIf { it.isNotBlank() },
                    referralSource = state.referralSource.trim().takeIf { it.isNotBlank() },
                    updatedAt = LocalDateTime.now()
                )
                repository.update(updatedCustomer)
                _uiState.update { it.copy(isSaving = false, saveSuccess = true, hasUnsavedChanges = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isSaving = false, saveError = e.message ?: "Failed to update") }
            }
        }
    }
}
