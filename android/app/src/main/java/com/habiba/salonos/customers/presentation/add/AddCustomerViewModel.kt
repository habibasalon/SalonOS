package com.habiba.salonos.customers.presentation.add

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.habiba.salonos.customers.domain.Customer
import com.habiba.salonos.customers.domain.CustomerStatus
import com.habiba.salonos.shared.domain.money.Money
import com.habiba.salonos.shared.presentation.UserFacingErrors
import com.habiba.salonos.customers.domain.CustomerValidation
import com.habiba.salonos.customers.domain.repository.CustomerRepository
import com.habiba.salonos.staff.domain.model.Permission
import com.habiba.salonos.staff.domain.permission.requireOrAllowDevelopment
import com.habiba.salonos.staff.domain.repository.StaffRepository
import com.habiba.salonos.sync.SyncStatus
import com.habiba.salonos.sync.repository.SyncContextProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.util.UUID

data class AddCustomerUiState(
    val firstName: String = "",
    val lastName: String = "",
    val phone: String = "",
    val alternatePhone: String = "",
    val email: String = "",
    val address: String = "",
    val notes: String = "",
    val referralSource: String = "",
    val firstNameError: String? = null,
    val isSaving: Boolean = false,
    val saveSuccess: Boolean = false,
    val saveError: String? = null
)

class AddCustomerViewModel(
    private val repository: CustomerRepository,
    private val staffRepository: StaffRepository? = null,
    private val syncContextProvider: SyncContextProvider? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddCustomerUiState())
    val uiState: StateFlow<AddCustomerUiState> = _uiState.asStateFlow()

    fun updateFirstName(name: String) {
        _uiState.update { it.copy(firstName = name, firstNameError = null) }
    }
    
    fun updateLastName(name: String) {
        _uiState.update { it.copy(lastName = name) }
    }

    fun updatePhone(phone: String) {
        _uiState.update { it.copy(phone = phone) }
    }

    fun updateAlternatePhone(phone: String) {
        _uiState.update { it.copy(alternatePhone = phone) }
    }

    fun updateEmail(email: String) {
        _uiState.update { it.copy(email = email) }
    }
    
    fun updateAddress(address: String) {
        _uiState.update { it.copy(address = address) }
    }

    fun updateNotes(notes: String) {
        _uiState.update { it.copy(notes = notes) }
    }

    fun updateReferralSource(source: String) {
        _uiState.update { it.copy(referralSource = source) }
    }

    fun saveCustomer() {
        val state = _uiState.value
        val validation = CustomerValidation.validate(state.firstName, state.phone, state.email)

        if (!validation.isSuccessful) {
            _uiState.update { it.copy(firstNameError = validation.errorMessage) }
            return
        }

        _uiState.update { it.copy(isSaving = true, saveError = null) }

        viewModelScope.launch {
            try {
                staffRepository.requireOrAllowDevelopment(Permission.MANAGE_CUSTOMERS)
                val context = syncContextProvider?.currentContextOrNull()
                    ?: throw IllegalStateException("TENANT_SELECTION_REQUIRED")
                val newCustomer = Customer(
                    id = UUID.randomUUID(),
                    branchId = UUID.fromString(context.branchId),
                    firstName = state.firstName.trim(),
                    lastName = state.lastName.trim(),
                    phone = CustomerValidation.normalizePhone(state.phone),
                    alternatePhone = CustomerValidation.normalizePhone(state.alternatePhone),
                    email = state.email.trim().takeIf { it.isNotBlank() },
                    gender = null,
                    birthday = null,
                    anniversary = null,
                    address = state.address.trim().takeIf { it.isNotBlank() },
                    city = null,
                    notes = state.notes.trim().takeIf { it.isNotBlank() },
                    referralSource = state.referralSource.trim().takeIf { it.isNotBlank() },
                    preferredStaffId = null,
                    preferredLanguage = null,
                    loyaltyPoints = 0,
                    totalVisits = 0,
                    totalSpent = Money.local(0L),
                    lastVisit = null,
                    status = CustomerStatus.Active,
                    syncState = SyncStatus.PENDING,
                    createdAt = LocalDateTime.now(),
                    updatedAt = LocalDateTime.now(),
                    deletedAt = null
                )
                repository.insert(newCustomer)
                _uiState.update { it.copy(isSaving = false, saveSuccess = true) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isSaving = false, saveError = UserFacingErrors.saveFailure(e)) }
            }
        }
    }
}
