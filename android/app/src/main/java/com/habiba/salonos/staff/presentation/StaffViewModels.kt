package com.habiba.salonos.staff.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.habiba.salonos.shared.presentation.UserFacingErrors
import com.habiba.salonos.staff.domain.model.Permission
import com.habiba.salonos.staff.domain.model.Role
import com.habiba.salonos.staff.domain.model.RoleType
import com.habiba.salonos.staff.domain.model.StaffMember
import com.habiba.salonos.staff.domain.model.StaffSession
import com.habiba.salonos.staff.domain.model.StaffStatus
import com.habiba.salonos.staff.domain.permission.DefaultRoleTemplates
import com.habiba.salonos.staff.domain.repository.StaffRepository
import com.habiba.salonos.staff.domain.validation.StaffValidator
import com.habiba.salonos.sync.SyncStatus
import com.habiba.salonos.sync.repository.SyncContextProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.util.UUID

data class StaffLoginUiState(
    val employeeNumber: String = "",
    val isLoading: Boolean = false,
    val loggedInStaff: StaffMember? = null,
    val error: String? = null
)

class StaffLoginViewModel(private val repository: StaffRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(StaffLoginUiState())
    val uiState: StateFlow<StaffLoginUiState> = _uiState.asStateFlow()

    fun updateEmployeeNumber(value: String) = _uiState.update { it.copy(employeeNumber = value, error = null) }

    fun login(pin: CharArray) {
        val employeeNumber = _uiState.value.employeeNumber.trim()
        if (employeeNumber.isBlank()) {
            _uiState.update { it.copy(error = "Employee number is required") }
            return
        }
        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            try {
                val staff = repository.loginWithPin(employeeNumber, pin)
                _uiState.update { it.copy(isLoading = false, loggedInStaff = staff) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = UserFacingErrors.loginFailure(e)) }
            } finally {
                pin.fill('\u0000')
            }
        }
    }
}

data class FirstOwnerSetupUiState(
    val firstName: String = "",
    val lastName: String = "",
    val isSaving: Boolean = false,
    val createdOwner: StaffMember? = null,
    val error: String? = null
)

class FirstOwnerSetupViewModel(private val repository: StaffRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(FirstOwnerSetupUiState())
    val uiState: StateFlow<FirstOwnerSetupUiState> = _uiState.asStateFlow()

    fun updateFirstName(value: String) = _uiState.update { it.copy(firstName = value, error = null) }
    fun updateLastName(value: String) = _uiState.update { it.copy(lastName = value, error = null) }

    fun setup(pin: CharArray) {
        val state = _uiState.value
        if (state.firstName.isBlank()) {
            _uiState.update { it.copy(error = "First name is required") }
            return
        }
        _uiState.update { it.copy(isSaving = true, error = null) }
        viewModelScope.launch {
            try {
                val owner = repository.setupFirstOwner(state.firstName, state.lastName, pin)
                _uiState.update { it.copy(isSaving = false, createdOwner = owner) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isSaving = false, error = UserFacingErrors.loginFailure(e)) }
            } finally {
                pin.fill('\u0000')
            }
        }
    }
}

data class StaffListUiState(
    val staff: List<StaffMember> = emptyList(),
    val roles: List<Role> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

class StaffListViewModel(private val repository: StaffRepository) : ViewModel() {
    val uiState: StateFlow<StaffListUiState> = combine(repository.observeStaff(), repository.observeRoles()) { staff, roles ->
        StaffListUiState(staff = staff, roles = roles, isLoading = false)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StaffListUiState())
}

data class EditStaffUiState(
    val roles: List<Role> = emptyList(),
    val firstName: String = "",
    val lastName: String = "",
    val employeeNumber: String = "",
    val phone: String = "",
    val email: String = "",
    val roleId: UUID? = null,
    val pinMessage: String? = null,
    val isSaving: Boolean = false,
    val savedStaffId: UUID? = null,
    val error: String? = null
) {
    val canSave: Boolean get() = firstName.isNotBlank() && employeeNumber.isNotBlank() && roleId != null && !isSaving
}

class EditStaffViewModel(
    private val repository: StaffRepository,
    private val syncContextProvider: SyncContextProvider
) : ViewModel() {
    private val form = MutableStateFlow(EditStaffUiState())
    val uiState = combine(repository.observeRoles(), form) { roles, current ->
        current.copy(roles = roles, roleId = current.roleId ?: roles.firstOrNull()?.id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), EditStaffUiState())

    fun updateFirstName(value: String) = form.update { it.copy(firstName = value, error = null) }
    fun updateLastName(value: String) = form.update { it.copy(lastName = value, error = null) }
    fun updateEmployeeNumber(value: String) = form.update { it.copy(employeeNumber = value, error = null) }
    fun updatePhone(value: String) = form.update { it.copy(phone = value, error = null) }
    fun updateEmail(value: String) = form.update { it.copy(email = value, error = null) }
    fun selectRole(id: UUID) = form.update { it.copy(roleId = id, error = null) }

    fun create(pin: CharArray?) {
        val state = uiState.value
        if (!state.canSave) {
            form.update { it.copy(error = "First name, employee number, and role are required") }
            return
        }
        form.update { it.copy(isSaving = true, error = null) }
        viewModelScope.launch {
            try {
                val context = syncContextProvider.currentContextOrNull() ?: error("TENANT_SELECTION_REQUIRED")
                val now = LocalDateTime.now()
                val staffId = UUID.randomUUID()
                val staff = StaffMember(
                    id = staffId,
                    organizationId = context.organizationId,
                    branchId = UUID.fromString(context.branchId),
                    employeeNumber = state.employeeNumber.trim(),
                    firstName = state.firstName.trim(),
                    lastName = state.lastName.trim(),
                    fullName = listOf(state.firstName.trim(), state.lastName.trim()).filter { it.isNotBlank() }.joinToString(" "),
                    phone = state.phone.trim().takeIf { it.isNotBlank() },
                    email = state.email.trim().takeIf { it.isNotBlank() },
                    roleId = requireNotNull(state.roleId),
                    status = StaffStatus.ACTIVE,
                    jobTitle = null,
                    specialties = emptyList(),
                    canTakeAppointments = true,
                    canReceivePayments = false,
                    commissionEligible = false,
                    commissionRateBasisPoints = null,
                    hireDate = now.toLocalDate(),
                    terminationDate = null,
                    lastLoginAt = null,
                    createdAt = now,
                    updatedAt = now,
                    deletedAt = null,
                    createdBy = null,
                    updatedBy = null,
                    syncState = SyncStatus.PENDING,
                    version = 1L
                )
                repository.createStaff(staff)
                if (pin != null && pin.isNotEmpty()) repository.setStaffPin(staffId, pin)
                form.update { EditStaffUiState(savedStaffId = staffId, pinMessage = if (pin == null) "PIN not set" else "PIN set") }
            } catch (e: Exception) {
                form.update { it.copy(isSaving = false, error = UserFacingErrors.saveFailure(e)) }
            } finally {
                pin?.fill('\u0000')
            }
        }
    }
}

data class RoleListUiState(
    val roles: List<Role> = emptyList(),
    val isLoading: Boolean = true,
    val isSeeding: Boolean = false,
    val error: String? = null
)

class RoleListViewModel(
    private val repository: StaffRepository,
    private val syncContextProvider: SyncContextProvider
) : ViewModel() {
    private val local = MutableStateFlow(RoleListUiState())
    val uiState = combine(repository.observeRoles(), local) { roles, current ->
        current.copy(roles = roles, isLoading = false)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RoleListUiState())

    fun seedDefaultRoles() {
        local.update { it.copy(isSeeding = true, error = null) }
        viewModelScope.launch {
            try {
                val context = syncContextProvider.currentContextOrNull() ?: error("TENANT_SELECTION_REQUIRED")
                val existing = uiState.value.roles.map { it.type }.toSet()
                val now = LocalDateTime.now()
                val branchId = UUID.fromString(context.branchId)
                RoleType.entries.filterNot { it in existing }.forEach { type ->
                    repository.createRole(
                        Role(
                            id = UUID.randomUUID(),
                            organizationId = context.organizationId,
                            branchId = branchId,
                            name = type.name.lowercase().replaceFirstChar { it.uppercase() },
                            description = "Default ${type.name.lowercase()} permissions",
                            type = type,
                            isSystemRole = true,
                            permissions = DefaultRoleTemplates.permissionsFor(type),
                            status = StaffStatus.ACTIVE,
                            createdAt = now,
                            updatedAt = now,
                            deletedAt = null,
                            syncState = SyncStatus.PENDING,
                            version = 1L
                        )
                    )
                }
                local.update { it.copy(isSeeding = false) }
            } catch (e: Exception) {
                local.update { it.copy(isSeeding = false, error = UserFacingErrors.saveFailure(e)) }
            }
        }
    }
}

class ActiveSessionViewModel(repository: StaffRepository) : ViewModel() {
    val uiState: StateFlow<StaffSession?> = repository.observeActiveSession()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}
