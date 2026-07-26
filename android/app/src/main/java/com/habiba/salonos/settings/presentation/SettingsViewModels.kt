package com.habiba.salonos.settings.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.habiba.salonos.settings.domain.model.*
import com.habiba.salonos.settings.domain.repository.SettingsRepository
import com.habiba.salonos.shared.di.LocalAppIdentity
import com.habiba.salonos.shared.presentation.UserFacingErrors
import com.habiba.salonos.staff.domain.model.Permission
import com.habiba.salonos.staff.domain.permission.requireOrAllowDevelopment
import com.habiba.salonos.staff.domain.repository.StaffRepository
import com.habiba.salonos.sync.SyncStatus
import com.habiba.salonos.sync.repository.SyncContextProvider
import com.habiba.salonos.sync.tenant.TenantSelectionRequiredException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.util.UUID

data class SettingsHomeUiState(val profile: BusinessProfile? = null, val branch: Branch? = null, val isLoading: Boolean = true, val error: String? = null)

class SettingsHomeViewModel(private val repository: SettingsRepository) : ViewModel() {
    val uiState = combine(repository.observeBusinessProfile(), repository.observePrimaryBranch()) { profile, branch ->
        SettingsHomeUiState(profile, branch, isLoading = false)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsHomeUiState())

    init { viewModelScope.launch { runCatching { repository.ensureDefaultSettings() } } }
}

data class BusinessProfileUiState(val profile: BusinessProfile? = null, val businessName: String = "", val phone: String = "", val email: String = "", val isSaving: Boolean = false, val error: String? = null)

class BusinessProfileViewModel(private val repository: SettingsRepository, private val staffRepository: StaffRepository?) : ViewModel() {
    private val form = MutableStateFlow(BusinessProfileUiState())
    val uiState = combine(repository.observeBusinessProfile(), form) { profile, current ->
        if (current.profile == null && profile != null) current.copy(profile = profile, businessName = profile.businessName, phone = profile.phone.orEmpty(), email = profile.email.orEmpty()) else current
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BusinessProfileUiState())
    fun updateName(value: String) = form.update { it.copy(businessName = value, error = null) }
    fun updatePhone(value: String) = form.update { it.copy(phone = value, error = null) }
    fun updateEmail(value: String) = form.update { it.copy(email = value, error = null) }
    fun save() {
        val state = uiState.value; val base = state.profile ?: return
        form.update { it.copy(isSaving = true, error = null) }
        viewModelScope.launch {
            try {
                staffRepository.requireOrAllowDevelopment(Permission.MANAGE_SETTINGS)
                repository.saveBusinessProfile(base.copy(businessName = state.businessName.trim(), phone = state.phone.takeIf { it.isNotBlank() }, email = state.email.takeIf { it.isNotBlank() }))
                form.update { it.copy(isSaving = false) }
            } catch (e: Exception) { form.update { it.copy(isSaving = false, error = UserFacingErrors.saveFailure(e)) } }
        }
    }
}

data class BranchListUiState(val branches: List<Branch> = emptyList(), val isLoading: Boolean = true, val error: String? = null)
class BranchListViewModel(repository: SettingsRepository) : ViewModel() {
    val uiState = repository.observeBranches().map { BranchListUiState(it, isLoading = false) }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BranchListUiState())
}

data class BranchEditUiState(val branch: Branch? = null, val code: String = "", val name: String = "", val phone: String = "", val city: String = "", val isSaving: Boolean = false, val error: String? = null)
class BranchEditViewModel(
    private val repository: SettingsRepository,
    private val staffRepository: StaffRepository?,
    private val syncContextProvider: SyncContextProvider
) : ViewModel() {
    private val form = MutableStateFlow(BranchEditUiState())
    val uiState = form.asStateFlow()
    fun load(id: String?) { viewModelScope.launch { repository.ensureDefaultSettings(); val branchId = id?.let { UUID.fromString(it) } ?: selectedBranchId(); val branch = repository.currentBranchSettings(branchId).branch; branch?.let { form.value = BranchEditUiState(it, it.branchCode, it.branchName, it.phone.orEmpty(), it.city.orEmpty()) } } }
    fun updateCode(value: String) = form.update { it.copy(code = value, error = null) }
    fun updateName(value: String) = form.update { it.copy(name = value, error = null) }
    fun updatePhone(value: String) = form.update { it.copy(phone = value, error = null) }
    fun updateCity(value: String) = form.update { it.copy(city = value, error = null) }
    fun save() {
        val state = form.value
        val now = LocalDateTime.now()
        val context = syncContextProvider.currentContextOrNull()
        val branch = state.branch ?: Branch(UUID.randomUUID(), context?.organizationId ?: throw TenantSelectionRequiredException(), state.code, state.name, state.phone.takeIf { it.isNotBlank() }, null, null, null, state.city.takeIf { it.isNotBlank() }, null, "Pakistan", null, "Asia/Karachi", "PKR", false, BranchStatus.ACTIVE, now, now, null, SyncStatus.PENDING, 1)
        form.update { it.copy(isSaving = true, error = null) }
        viewModelScope.launch { try { staffRepository.requireOrAllowDevelopment(Permission.MANAGE_SETTINGS); repository.saveBranch(branch.copy(branchCode = state.code.trim(), branchName = state.name.trim(), phone = state.phone.takeIf { it.isNotBlank() }, city = state.city.takeIf { it.isNotBlank() })); form.update { it.copy(isSaving = false) } } catch (e: Exception) { form.update { it.copy(isSaving = false, error = UserFacingErrors.saveFailure(e)) } } }
    }

    private fun selectedBranchId(): UUID = syncContextProvider.currentContextOrNull()?.branchId?.let(UUID::fromString) ?: throw TenantSelectionRequiredException()
}

class BranchSettingsViewModel(
    private val repository: SettingsRepository,
    private val staffRepository: StaffRepository?,
    private val syncContextProvider: SyncContextProvider
) : ViewModel() {
    val snapshot = MutableStateFlow<BranchSettingsSnapshot?>(null)
    val error = MutableStateFlow<String?>(null)
    init { viewModelScope.launch { repository.ensureDefaultSettings(); snapshot.value = repository.currentBranchSettings(selectedBranchId()) } }
    fun saveReceipt(characters: String, copies: String) = save { current ->
        val receipt = requireNotNull(current.receiptSettings).copy(charactersPerLine = characters.toIntOrNull() ?: 0, defaultCopies = copies.toIntOrNull() ?: 0)
        repository.saveReceiptSettings(receipt)
    }
    fun saveInvoice(prefix: String, sequence: String) = save { current ->
        repository.saveInvoiceSettings(requireNotNull(current.invoiceSettings).copy(invoicePrefix = prefix.trim(), nextInvoiceSequence = sequence.toLongOrNull() ?: 0))
    }
    fun saveAppointment(slot: String, duration: String) = save { current ->
        repository.saveAppointmentSettings(requireNotNull(current.appointmentSettings).copy(slotDurationMinutes = slot.toIntOrNull() ?: 0, defaultAppointmentDurationMinutes = duration.toIntOrNull() ?: 0))
    }
    fun saveTax(name: String, rate: String, enabled: Boolean) = save { current ->
        repository.saveTaxSettings(requireNotNull(current.taxSettings).copy(taxName = name.trim(), taxRateBasisPoints = rate.toIntOrNull() ?: -1, taxEnabled = enabled))
    }
    fun saveDevice(name: String) = save { current ->
        repository.saveDeviceSettings(requireNotNull(current.deviceSettings).copy(deviceName = name.trim()))
    }
    private fun save(block: suspend (BranchSettingsSnapshot) -> Unit) {
        viewModelScope.launch {
            try { staffRepository.requireOrAllowDevelopment(Permission.MANAGE_SETTINGS); block(requireNotNull(snapshot.value)); snapshot.value = repository.currentBranchSettings(selectedBranchId()); error.value = null }
            catch (e: Exception) { error.value = UserFacingErrors.saveFailure(e) }
        }
    }

    private fun selectedBranchId(): UUID = syncContextProvider.currentContextOrNull()?.branchId?.let(UUID::fromString) ?: throw TenantSelectionRequiredException()
}
