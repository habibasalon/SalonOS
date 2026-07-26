package com.habiba.salonos.sync.repository

import com.habiba.salonos.sync.data.SyncDao
import com.habiba.salonos.sync.data.toEntity
import com.habiba.salonos.sync.domain.IdempotencyKeyFactory
import com.habiba.salonos.sync.domain.SyncContext
import com.habiba.salonos.sync.domain.SyncEntityType
import com.habiba.salonos.sync.domain.SyncMutation
import com.habiba.salonos.sync.domain.SyncMutationStatus
import com.habiba.salonos.sync.domain.SyncOperation
import com.habiba.salonos.sync.domain.SyncPriority
import com.habiba.salonos.sync.domain.SyncRetryPolicy
import com.habiba.salonos.sync.domain.SyncSchema
import com.habiba.salonos.sync.serializer.CanonicalSyncPayload
import com.habiba.salonos.sync.serializer.CanonicalSyncPayload.stringValue
import com.habiba.salonos.sync.serializer.SyncPayloadSerializer
import kotlinx.serialization.json.JsonObject
import java.time.LocalDateTime
import java.util.UUID

class RoomSyncRepository(
    private val syncDao: SyncDao,
    private val payloadSerializer: SyncPayloadSerializer = SyncPayloadSerializer(),
    private val retryPolicy: SyncRetryPolicy = SyncRetryPolicy()
) : SyncRepository {
    override suspend fun enqueueMutation(
        entityType: SyncEntityType,
        entityId: String,
        operation: SyncOperation,
        priority: SyncPriority,
        payloadJson: String,
        context: SyncContext,
        dependencyKey: String?,
        entityVersion: Long,
        now: LocalDateTime
    ): EnqueueMutationResult {
        return enqueueMutationAttempt(entityType, entityId, operation, priority, payloadJson, context, dependencyKey, entityVersion, now, 0)
    }

    private suspend fun enqueueMutationAttempt(
        entityType: SyncEntityType,
        entityId: String,
        operation: SyncOperation,
        priority: SyncPriority,
        payloadJson: String,
        context: SyncContext,
        dependencyKey: String?,
        entityVersion: Long,
        now: LocalDateTime,
        bumpCount: Int
    ): EnqueueMutationResult {
        payloadSerializer.requireValidMutationPayload(
            payloadJson = payloadJson,
            entityType = entityType,
            entityId = entityId,
            operation = operation
        )
        val key = IdempotencyKeyFactory.create(
            organizationId = context.organizationId,
            branchId = context.branchId,
            deviceId = context.deviceId,
            entityType = entityType,
            entityId = entityId,
            operation = operation,
            entityVersion = entityVersion
        )

        val mutation = SyncMutation(
            id = UUID.randomUUID(),
            entityType = entityType,
            entityId = entityId,
            operation = operation,
            priority = priority,
            status = SyncMutationStatus.PENDING,
            payloadJson = payloadJson,
            idempotencyKey = key,
            dependencyKey = dependencyKey,
            attemptCount = 0,
            maxAttempts = retryPolicy.maxAttempts,
            lastAttemptAt = null,
            nextAttemptAt = null,
            lastError = null,
            lastErrorCode = null,
            remoteVersion = null,
            createdAt = now,
            updatedAt = now,
            processedAt = null,
            branchId = context.branchId,
            organizationId = context.organizationId,
            deviceId = context.deviceId,
            schemaVersion = SyncSchema.CURRENT_VERSION,
            entityVersion = entityVersion
        )

        val inserted = syncDao.insertMutation(mutation.toEntity())
        if (inserted == -1L) {
            val existing = requireNotNull(syncDao.getMutationByIdempotencyKey(key)) {
                "Sync mutation duplicate was detected but existing idempotency row was not found"
            }
            if (existing.status == SyncMutationStatus.CANCELLED && bumpCount < 10) {
                val nextVersion = existing.entityVersion + 1
                return enqueueMutationAttempt(
                    entityType = entityType,
                    entityId = entityId,
                    operation = operation,
                    priority = priority,
                    payloadJson = rewritePayloadVersion(payloadJson, nextVersion, now, context),
                    context = context,
                    dependencyKey = dependencyKey,
                    entityVersion = nextVersion,
                    now = now,
                    bumpCount = bumpCount + 1
                )
            }
            return EnqueueMutationResult.Duplicate(existing.toDomain())
        }
        return EnqueueMutationResult.Enqueued(mutation)
    }

    private fun rewritePayloadVersion(payloadJson: String, entityVersion: Long, now: LocalDateTime, context: SyncContext): String {
        val payload = CanonicalSyncPayload.requireValidPayload(payloadJson)
        return CanonicalSyncPayload.encode(
            entityType = SyncEntityType.valueOf(requireNotNull(payload.stringValue("entityType"))),
            entityId = requireNotNull(payload.stringValue("entityId")),
            operation = SyncOperation.UPDATE,
            entityVersion = entityVersion,
            organizationId = context.organizationId,
            branchId = context.branchId,
            updatedAt = now.toString(),
            deletedAt = payload.stringValue("deletedAt"),
            data = payload["data"] as? JsonObject
        )
    }
}
