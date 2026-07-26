package com.habiba.salonos.sync.worker

import com.habiba.salonos.sync.data.SyncDao
import com.habiba.salonos.sync.domain.SyncRetryPolicy
import java.time.LocalDateTime

class SyncProcessor(
    private val syncDao: SyncDao,
    private val remoteGateway: SyncRemoteGateway,
    private val retryPolicy: SyncRetryPolicy = SyncRetryPolicy()
) {
    suspend fun processDueMutations(batchSize: Int = 25, now: LocalDateTime = LocalDateTime.now()): SyncProcessorResult {
        val recoveredStaleProcessing = syncDao.recoverStaleProcessing(
            now = now,
            olderThan = now.minusMinutes(STALE_PROCESSING_MINUTES),
            message = "Recovered abandoned processing mutation after app restart"
        )
        val due = syncDao.pendingDueMutations(now, batchSize)
        var pushed = 0
        var retried = 0
        var permanentFailures = 0
        var conflicts = 0
        var skippedForDependency = 0
        val handledDependencyKeys = mutableSetOf<String>()

        due.forEach { entity ->
            if (syncDao.unresolvedConflictCountForEntity(entity.entityType, entity.entityId) > 0) {
                skippedForDependency += 1
                return@forEach
            }

            val dependencyKey = entity.dependencyKey
            if (dependencyKey != null && (dependencyKey in handledDependencyKeys || syncDao.oldestUnfinishedDependency(dependencyKey)?.id != entity.id)) {
                skippedForDependency += 1
                return@forEach
            }

            val claimed = syncDao.markInProgress(entity.id, now)
            if (claimed == 0) return@forEach

            val claimedMutation = requireNotNull(syncDao.getMutation(entity.id)).toDomain()
            dependencyKey?.let(handledDependencyKeys::add)
            when (val result = remoteGateway.pushMutation(claimedMutation)) {
                is SyncPushResult.Success -> {
                    syncDao.markSucceeded(entity.id, LocalDateTime.now(), result.remoteVersion)
                    pushed += 1
                }
                is SyncPushResult.DuplicateAcknowledged -> {
                    syncDao.markSucceeded(entity.id, LocalDateTime.now(), result.remoteVersion)
                    pushed += 1
                }
                is SyncPushResult.RetryableError -> {
                    if (retryPolicy.shouldBecomePermanent(claimedMutation.attemptCount, claimedMutation.maxAttempts)) {
                        syncDao.markFailedPermanent(entity.id, LocalDateTime.now(), result.message, result.errorCode)
                        permanentFailures += 1
                    } else {
                        val failureTime = LocalDateTime.now()
                        syncDao.markFailedRetryable(
                            id = entity.id,
                            now = failureTime,
                            nextAttemptAt = retryPolicy.nextAttemptAt(failureTime, claimedMutation.attemptCount),
                            error = result.message,
                            errorCode = result.errorCode
                        )
                        retried += 1
                    }
                }
                is SyncPushResult.PermanentError -> {
                    syncDao.markFailedPermanent(entity.id, LocalDateTime.now(), result.message, result.errorCode)
                    permanentFailures += 1
                }
                is SyncPushResult.AuthenticationRequired -> {
                    syncDao.markFailedRetryable(entity.id, LocalDateTime.now(), retryPolicy.nextAttemptAt(LocalDateTime.now(), claimedMutation.attemptCount), result.message, "AUTH_REQUIRED")
                    retried += 1
                }
                is SyncPushResult.Conflict -> {
                    syncDao.markConflict(entity.id, LocalDateTime.now(), result.message, "VERSION_CONFLICT", result.remoteVersion)
                    conflicts += 1
                }
            }
        }

        return SyncProcessorResult(
            loaded = due.size,
            pushed = pushed,
            retried = retried,
            permanentFailures = permanentFailures,
            conflicts = conflicts,
            skippedForDependency = skippedForDependency,
            recoveredStaleProcessing = recoveredStaleProcessing
        )
    }

    private companion object {
        const val STALE_PROCESSING_MINUTES = 15L
    }
}

data class SyncProcessorResult(
    val loaded: Int,
    val pushed: Int,
    val retried: Int,
    val permanentFailures: Int,
    val conflicts: Int,
    val skippedForDependency: Int,
    val recoveredStaleProcessing: Int = 0
)
