package com.habiba.salonos.sync.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.habiba.salonos.sync.conflict.ConflictResolution
import com.habiba.salonos.sync.conflict.SyncConflictStatus
import com.habiba.salonos.sync.domain.SyncEntityType
import com.habiba.salonos.sync.domain.SyncMutationStatus
import kotlinx.coroutines.flow.Flow
import java.time.LocalDateTime
import java.util.UUID

@Dao
@JvmSuppressWildcards
interface SyncDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insertMutation(mutation: SyncMutationEntity): Long

    @Query("SELECT * FROM sync_mutations WHERE id = :id")
    suspend fun getMutation(id: UUID): SyncMutationEntity?

    @Query("SELECT * FROM sync_mutations WHERE idempotencyKey = :idempotencyKey LIMIT 1")
    suspend fun getMutationByIdempotencyKey(idempotencyKey: String): SyncMutationEntity?

    @Query(
        """
        SELECT * FROM sync_mutations
        WHERE status IN ('PENDING', 'FAILED_RETRYABLE')
        AND (nextAttemptAt IS NULL OR nextAttemptAt <= :now)
        ORDER BY priorityRank ASC, createdAt ASC
        LIMIT :limit
        """
    )
    suspend fun pendingDueMutations(now: LocalDateTime, limit: Int): List<SyncMutationEntity>

    @Query(
        """
        SELECT * FROM sync_mutations
        WHERE entityType = :entityType AND entityId = :entityId
        ORDER BY createdAt ASC
        """
    )
    suspend fun pendingMutationsByEntity(entityType: SyncEntityType, entityId: String): List<SyncMutationEntity>

    @Query(
        """
        SELECT * FROM sync_mutations
        WHERE status = 'FAILED_RETRYABLE'
        ORDER BY nextAttemptAt ASC, priorityRank ASC, createdAt ASC
        LIMIT :limit
        """
    )
    suspend fun failedRetryable(limit: Int): List<SyncMutationEntity>

    @Query("SELECT COUNT(*) FROM sync_mutations WHERE dependencyKey = :dependencyKey AND status NOT IN ('SUCCEEDED', 'SYNCED', 'CANCELLED')")
    suspend fun unfinishedDependencyCount(dependencyKey: String): Int

    @Query("SELECT * FROM sync_mutations WHERE dependencyKey = :dependencyKey AND status NOT IN ('SUCCEEDED', 'SYNCED', 'CANCELLED') ORDER BY createdAt ASC LIMIT 1")
    suspend fun oldestUnfinishedDependency(dependencyKey: String): SyncMutationEntity?

    @Query(
        """
        UPDATE sync_mutations
        SET status = 'PROCESSING', attemptCount = attemptCount + 1, lastAttemptAt = :now, updatedAt = :now, lastError = NULL, lastErrorCode = NULL
        WHERE id = :id AND status IN ('PENDING', 'FAILED_RETRYABLE')
        """
    )
    suspend fun markInProgress(id: UUID, now: LocalDateTime): Int

    @Query("UPDATE sync_mutations SET status = 'SUCCEEDED', processedAt = :now, updatedAt = :now, lastError = NULL, lastErrorCode = NULL, remoteVersion = :remoteVersion WHERE id = :id")
    suspend fun markSucceeded(id: UUID, now: LocalDateTime, remoteVersion: Long?): Int

    @Query(
        """
        UPDATE sync_mutations
        SET status = 'FAILED_RETRYABLE', nextAttemptAt = :nextAttemptAt, updatedAt = :now, lastError = :error, lastErrorCode = :errorCode
        WHERE id = :id
        """
    )
    suspend fun markFailedRetryable(id: UUID, now: LocalDateTime, nextAttemptAt: LocalDateTime, error: String, errorCode: String?): Int

    @Query("UPDATE sync_mutations SET status = 'FAILED_PERMANENT', updatedAt = :now, lastError = :error, lastErrorCode = :errorCode WHERE id = :id")
    suspend fun markFailedPermanent(id: UUID, now: LocalDateTime, error: String, errorCode: String?): Int

    @Query("UPDATE sync_mutations SET status = 'CONFLICT', updatedAt = :now, lastError = :error, lastErrorCode = :errorCode, remoteVersion = :remoteVersion WHERE id = :id")
    suspend fun markConflict(id: UUID, now: LocalDateTime, error: String, errorCode: String?, remoteVersion: Long?): Int

    @Query("UPDATE sync_mutations SET status = 'CANCELLED', updatedAt = :now, lastError = :reason WHERE id = :id AND status NOT IN ('SUCCEEDED', 'SYNCED')")
    suspend fun cancelMutation(id: UUID, now: LocalDateTime, reason: String?): Int

    @Query("UPDATE sync_mutations SET nextAttemptAt = :nextAttemptAt, updatedAt = :now WHERE id = :id")
    suspend fun updateNextAttemptAt(id: UUID, now: LocalDateTime, nextAttemptAt: LocalDateTime): Int

    @Query("DELETE FROM sync_mutations WHERE status IN ('SUCCEEDED', 'SYNCED', 'CANCELLED') AND updatedAt < :olderThan")
    suspend fun deleteSafeProcessedOlderThan(olderThan: LocalDateTime): Int

    @Query("SELECT COUNT(*) FROM sync_mutations WHERE status IN ('PENDING', 'FAILED_RETRYABLE', 'PROCESSING', 'IN_PROGRESS')")
    suspend fun activeMutationCount(): Int

    @Query("SELECT COUNT(*) FROM sync_mutations WHERE status = 'CONFLICT'")
    suspend fun conflictCount(): Int

    @Query("SELECT processedAt FROM sync_mutations WHERE status IN ('SUCCEEDED', 'SYNCED') AND processedAt IS NOT NULL ORDER BY processedAt DESC LIMIT 1")
    suspend fun lastSuccessfulSyncAt(): LocalDateTime?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun upsertConflict(conflict: SyncConflictEntity)

    @Query("SELECT * FROM sync_conflicts WHERE status = 'UNRESOLVED' ORDER BY createdAt DESC")
    fun observeUnresolvedConflicts(): Flow<List<SyncConflictEntity>>

    @Query("SELECT COUNT(*) FROM sync_conflicts WHERE status = 'UNRESOLVED'")
    suspend fun unresolvedConflictCount(): Int

    @Query(
        """
        UPDATE sync_conflicts
        SET status = :status, resolution = :resolution, resolvedAt = :resolvedAt
        WHERE id = :id AND status = 'UNRESOLVED'
        """
    )
    suspend fun resolveConflict(id: UUID, status: SyncConflictStatus, resolution: ConflictResolution, resolvedAt: LocalDateTime): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun upsertCursor(cursor: SyncCursorEntity)

    @Query("SELECT * FROM sync_cursors WHERE entityType = :entityType AND branchId = :branchId AND organizationId = :organizationId LIMIT 1")
    suspend fun getCursor(entityType: SyncEntityType, branchId: String, organizationId: String): SyncCursorEntity?
}
