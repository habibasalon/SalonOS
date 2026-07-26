package com.habiba.salonos.sync.worker

import com.habiba.salonos.sync.domain.SyncMutation

interface SyncRemoteGateway {
    suspend fun pushMutation(mutation: SyncMutation): SyncPushResult
    suspend fun fetchRemoteChanges(request: RemoteChangeRequest): RemoteChangeResult = RemoteChangeResult.NotImplemented
    suspend fun fetchRemoteChildRows(request: RemoteChildRowsRequest): RemoteChangeResult = RemoteChangeResult.NotImplemented
}

sealed interface SyncPushResult {
    data class Success(val remoteVersion: Long? = null) : SyncPushResult
    data class DuplicateAcknowledged(val remoteVersion: Long? = null) : SyncPushResult
    data class RetryableError(val message: String, val errorCode: String? = null, val cause: Throwable? = null) : SyncPushResult
    data class PermanentError(val message: String, val errorCode: String? = null, val cause: Throwable? = null) : SyncPushResult
    data class AuthenticationRequired(val message: String = "Cloud login required") : SyncPushResult
    data class Conflict(val message: String, val remoteVersion: Long? = null, val remotePayloadJson: String? = null) : SyncPushResult
}

data class RemoteChangeRequest(
    val organizationId: String,
    val branchId: String?,
    val entityType: String,
    val lastPulledAt: String?,
    val lastRemoteVersion: Long?,
    val cursorToken: String?,
    val limit: Int = 100
)

data class RemoteChildRowsRequest(
    val organizationId: String,
    val branchId: String,
    val table: String,
    val parentColumn: String,
    val parentId: String,
    val limit: Int = 500
)

sealed interface RemoteChangeResult {
    data class Page(
        val rows: List<String>,
        val nextCursorToken: String?,
        val lastRemoteVersion: Long?
    ) : RemoteChangeResult

    data object NotImplemented : RemoteChangeResult
    data class RetryableError(val message: String, val errorCode: String? = null) : RemoteChangeResult
    data class PermanentError(val message: String, val errorCode: String? = null) : RemoteChangeResult
    data class AuthenticationRequired(val message: String = "Cloud login required") : RemoteChangeResult
}
