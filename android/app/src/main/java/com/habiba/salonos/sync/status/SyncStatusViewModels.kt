package com.habiba.salonos.sync.status

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.habiba.salonos.BuildConfig
import com.habiba.salonos.sync.remote.CloudConnectionDiagnostic
import com.habiba.salonos.sync.conflict.SyncConflict
import com.habiba.salonos.sync.tenant.CloudTenantContextRepository
import com.habiba.salonos.sync.tenant.CloudTenantRefreshResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class SyncStatusViewModel(
    private val repository: SyncStatusRepository
) : ViewModel() {
    private val _state = MutableStateFlow(SyncStatusSnapshot("Needs cloud login", 0, 0, null, null))
    val state: StateFlow<SyncStatusSnapshot> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _state.value = repository.snapshot()
        }
    }

    fun syncNow() {
        repository.syncNow()
        refresh()
    }
}

class SyncConflictListViewModel(
    private val repository: SyncStatusRepository
) : ViewModel() {
    val conflicts = repository.observeConflicts()

    fun keepLocal(id: UUID) {
        viewModelScope.launch { repository.resolveKeepLocal(id) }
    }

    fun keepRemote(id: UUID) {
        viewModelScope.launch { repository.resolveKeepRemote(id) }
    }
}

class CloudAccountViewModel(
    private val cloudAuthRepository: com.habiba.salonos.sync.remote.CloudAuthRepository,
    private val cloudTenantContextRepository: CloudTenantContextRepository,
    private val cloudConnectionDiagnostic: CloudConnectionDiagnostic = CloudConnectionDiagnostic()
) : ViewModel() {
    private val _state = MutableStateFlow(CloudAccountUiState(status = "Checking cloud session"))
    val state: StateFlow<CloudAccountUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            _state.value = if (cloudAuthRepository.currentAccessToken().isNullOrBlank()) {
                _state.value.copy(status = "Needs cloud login", safeMessage = "Use a dedicated non-production Supabase owner account.")
            } else {
                when (val tenant = cloudTenantContextRepository.refresh(cloudAuthRepository.currentAccessToken())) {
                    is CloudTenantRefreshResult.Selected ->
                        _state.value.copy(status = "Cloud session restored", safeMessage = "Cloud tenant selected.")
                    CloudTenantRefreshResult.TenantSelectionRequired ->
                        _state.value.copy(status = "TENANT_SELECTION_REQUIRED", safeMessage = "Cloud account must have exactly one active organization and branch.")
                    CloudTenantRefreshResult.AuthRequired ->
                        _state.value.copy(status = "Needs cloud login", safeMessage = "Use a dedicated non-production Supabase owner account.")
                    is CloudTenantRefreshResult.Error ->
                        _state.value.copy(status = "TENANT_SELECTION_REQUIRED", safeMessage = tenant.safeMessage)
                }
            }
        }
    }

    fun updateEmail(email: String) {
        _state.value = _state.value.copy(email = email, safeMessage = null)
    }

    fun updatePassword(password: String) {
        _state.value = _state.value.copy(password = password, safeMessage = null)
    }

    fun signIn() {
        val email = _state.value.email.trim()
        val password = _state.value.password
        if (email.isBlank() || password.isBlank()) return
        viewModelScope.launch {
            _state.value = _state.value.copy(isBusy = true, safeMessage = null)
            _state.value = when (val result = cloudAuthRepository.signInOwner(email, password)) {
                is com.habiba.salonos.sync.remote.CloudAuthResult.Authenticated -> {
                    when (val tenant = cloudTenantContextRepository.refresh(result.accessToken)) {
                        is CloudTenantRefreshResult.Selected ->
                            _state.value.copy(status = "Cloud session restored", password = "", isBusy = false, safeMessage = "Cloud tenant selected.")
                        CloudTenantRefreshResult.TenantSelectionRequired ->
                            _state.value.copy(status = "TENANT_SELECTION_REQUIRED", password = "", isBusy = false, safeMessage = "Cloud account must have exactly one active organization and branch.")
                        CloudTenantRefreshResult.AuthRequired ->
                            _state.value.copy(status = "Needs cloud login", password = "", isBusy = false, safeMessage = "Cloud login required.")
                        is CloudTenantRefreshResult.Error ->
                            _state.value.copy(status = "TENANT_SELECTION_REQUIRED", password = "", isBusy = false, safeMessage = tenant.safeMessage)
                    }
                }
                is com.habiba.salonos.sync.remote.CloudAuthResult.Error ->
                    _state.value.copy(status = "Needs cloud login", isBusy = false, safeMessage = result.safeMessage)
                com.habiba.salonos.sync.remote.CloudAuthResult.NeedsLogin ->
                    _state.value.copy(status = "Needs cloud login", isBusy = false, safeMessage = "Cloud login failed.")
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isBusy = true, safeMessage = null)
            cloudAuthRepository.signOut()
            cloudTenantContextRepository.clear()
            _state.value = CloudAccountUiState(status = "Needs cloud login", safeMessage = "Signed out.")
        }
    }

    fun testCloudConnection() {
        if (!BuildConfig.DEBUG) return
        viewModelScope.launch {
            _state.value = _state.value.copy(isTestingConnection = true, diagnosticText = "Testing cloud connection...")
            val result = cloudConnectionDiagnostic.test()
            _state.value = _state.value.copy(
                isTestingConnection = false,
                diagnosticText = result.toSafeDisplayText()
            )
        }
    }
}

data class CloudAccountUiState(
    val status: String,
    val email: String = "",
    val password: String = "",
    val isBusy: Boolean = false,
    val safeMessage: String? = null,
    val isTestingConnection: Boolean = false,
    val diagnosticText: String? = null,
    val showDebugConnectionTest: Boolean = BuildConfig.DEBUG
)
