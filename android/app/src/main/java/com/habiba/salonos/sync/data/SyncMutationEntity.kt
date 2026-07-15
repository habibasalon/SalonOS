package com.habiba.salonos.sync.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.habiba.salonos.sync.domain.SyncEntityType
import com.habiba.salonos.sync.domain.SyncMutation
import com.habiba.salonos.sync.domain.SyncMutationStatus
import com.habiba.salonos.sync.domain.SyncOperation
import com.habiba.salonos.sync.domain.SyncPriority
import com.habiba.salonos.sync.domain.rank
import java.time.LocalDateTime
import java.util.UUID

@Entity(
    tableName = "sync_mutations",
    indices = [
        Index(value = ["status"]),
        Index(value = ["priorityRank", "createdAt"]),
        Index(value = ["entityType", "entityId"]),
        Index(value = ["idempotencyKey"], unique = true),
        Index(value = ["dependencyKey"]),
        Index(value = ["nextAttemptAt"]),
        Index(value = ["branchId"]),
        Index(value = ["organizationId"]),
        Index(value = ["createdAt"])
    ]
)
data class SyncMutationEntity(
    @PrimaryKey val id: UUID,
    val entityType: SyncEntityType,
    val entityId: String,
    val operation: SyncOperation,
    val priority: SyncPriority,
    val priorityRank: Int,
    val status: SyncMutationStatus,
    val payloadJson: String,
    val idempotencyKey: String,
    val dependencyKey: String?,
    val attemptCount: Int,
    val maxAttempts: Int,
    val lastAttemptAt: LocalDateTime?,
    val nextAttemptAt: LocalDateTime?,
    val lastError: String?,
    val lastErrorCode: String?,
    val remoteVersion: Long?,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime,
    val processedAt: LocalDateTime?,
    val branchId: String,
    val organizationId: String,
    val deviceId: String,
    val schemaVersion: Int,
    val entityVersion: Long
) {
    fun toDomain(): SyncMutation = SyncMutation(
        id = id,
        entityType = entityType,
        entityId = entityId,
        operation = operation,
        priority = priority,
        status = status,
        payloadJson = payloadJson,
        idempotencyKey = idempotencyKey,
        dependencyKey = dependencyKey,
        attemptCount = attemptCount,
        maxAttempts = maxAttempts,
        lastAttemptAt = lastAttemptAt,
        nextAttemptAt = nextAttemptAt,
        lastError = lastError,
        lastErrorCode = lastErrorCode,
        remoteVersion = remoteVersion,
        createdAt = createdAt,
        updatedAt = updatedAt,
        processedAt = processedAt,
        branchId = branchId,
        organizationId = organizationId,
        deviceId = deviceId,
        schemaVersion = schemaVersion,
        entityVersion = entityVersion
    )
}

fun SyncMutation.toEntity(): SyncMutationEntity = SyncMutationEntity(
    id = id,
    entityType = entityType,
    entityId = entityId,
    operation = operation,
    priority = priority,
    priorityRank = priority.rank(),
    status = status,
    payloadJson = payloadJson,
    idempotencyKey = idempotencyKey,
    dependencyKey = dependencyKey,
    attemptCount = attemptCount,
    maxAttempts = maxAttempts,
    lastAttemptAt = lastAttemptAt,
    nextAttemptAt = nextAttemptAt,
    lastError = lastError,
    lastErrorCode = lastErrorCode,
    remoteVersion = remoteVersion,
    createdAt = createdAt,
    updatedAt = updatedAt,
    processedAt = processedAt,
    branchId = branchId,
    organizationId = organizationId,
    deviceId = deviceId,
    schemaVersion = schemaVersion,
    entityVersion = entityVersion
)
