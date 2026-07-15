package com.habiba.salonos.sync.repository

import com.habiba.salonos.sync.domain.SyncContext
import com.habiba.salonos.sync.domain.SyncEntityType
import com.habiba.salonos.sync.domain.SyncMutation
import com.habiba.salonos.sync.domain.SyncOperation
import com.habiba.salonos.sync.domain.SyncPriority
import java.time.LocalDateTime

interface SyncRepository {
    suspend fun enqueueMutation(
        entityType: SyncEntityType,
        entityId: String,
        operation: SyncOperation,
        priority: SyncPriority,
        payloadJson: String,
        context: SyncContext,
        dependencyKey: String? = null,
        entityVersion: Long,
        now: LocalDateTime = LocalDateTime.now()
    ): EnqueueMutationResult
}

sealed interface EnqueueMutationResult {
    data class Enqueued(val mutation: SyncMutation) : EnqueueMutationResult
    data class Duplicate(val existing: SyncMutation) : EnqueueMutationResult
}
