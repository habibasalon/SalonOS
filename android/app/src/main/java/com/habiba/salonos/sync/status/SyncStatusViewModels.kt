package com.habiba.salonos.sync.status

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.habiba.salonos.sync.conflict.SyncConflict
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
    private val cloudAuthRepository: com.habiba.salonos.sync.remote.CloudAuthRepository
) : ViewModel() {
    private val _state = MutableStateFlow("Checking cloud session")
    val state: StateFlow<String> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            _state.value = if (cloudAuthRepository.currentAccessToken().isNullOrBlank()) {
                "Needs cloud login"
            } else {
                "Cloud session restored"
            }
        }
    }
}
