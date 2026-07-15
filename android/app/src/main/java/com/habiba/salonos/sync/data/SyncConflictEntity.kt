package com.habiba.salonos.sync.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.habiba.salonos.sync.conflict.ConflictResolution
import com.habiba.salonos.sync.conflict.SyncConflict
import com.habiba.salonos.sync.conflict.SyncConflictStatus
import com.habiba.salonos.sync.domain.SyncEntityType
import java.time.LocalDateTime
import java.util.UUID

@Entity(
    tableName = "sync_conflicts",
    indices = [
        Index(value = ["organizationId", "status"]),
        Index(value = ["entityType", "entityId"]),
        Index(value = ["createdAt"])
    ]
)
data class SyncConflictEntity(
    @PrimaryKey val id: UUID,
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
) {
    fun toDomain(): SyncConflict = SyncConflict(
        id = id,
        organizationId = organizationId,
        branchId = branchId,
        entityType = entityType,
        entityId = entityId,
        localVersion = localVersion,
        remoteVersion = remoteVersion,
        localSnapshot = localSnapshot,
        remoteSnapshot = remoteSnapshot,
        reason = reason,
        status = status,
        createdAt = createdAt,
        resolvedAt = resolvedAt,
        resolution = resolution
    )
}

fun SyncConflict.toEntity(): SyncConflictEntity = SyncConflictEntity(
    id = id,
    organizationId = organizationId,
    branchId = branchId,
    entityType = entityType,
    entityId = entityId,
    localVersion = localVersion,
    remoteVersion = remoteVersion,
    localSnapshot = localSnapshot,
    remoteSnapshot = remoteSnapshot,
    reason = reason,
    status = status,
    createdAt = createdAt,
    resolvedAt = resolvedAt,
    resolution = resolution
)
