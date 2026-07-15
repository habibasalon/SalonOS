package com.habiba.salonos.sync.conflict

import com.habiba.salonos.sync.domain.ConflictStrategy
import com.habiba.salonos.sync.domain.SyncEntityType
import java.time.LocalDateTime
import java.util.UUID

data class SyncConflict(
    val id: UUID,
    val organizationId: String,
    val branchId: String?,
    val entityType: SyncEntityType,
    val entityId: String,
    val localVersion: Long?,
    val remoteVersion: Long?,
    val localSnapshot: String?,
    val remoteSnapshot: String,
    val reason: String,
    val status: SyncConflictStatus,
    val createdAt: LocalDateTime,
    val resolvedAt: LocalDateTime?,
    val resolution: ConflictResolution?
)

enum class SyncConflictStatus {
    UNRESOLVED,
    KEEP_LOCAL,
    KEEP_REMOTE,
    RESOLVED
}

enum class ConflictResolution {
    KEEP_LOCAL,
    KEEP_REMOTE
}
