package com.habiba.salonos.sync.status

import android.content.Context
import com.habiba.salonos.sync.conflict.ConflictResolution
import com.habiba.salonos.sync.conflict.SyncConflict
import com.habiba.salonos.sync.conflict.SyncConflictStatus
import com.habiba.salonos.sync.data.SyncDao
import com.habiba.salonos.sync.worker.SalonSyncWorker
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDateTime
import java.util.UUID

class SyncStatusRepository(
    private val appContext: Context,
    private val syncDao: SyncDao
) {
    suspend fun snapshot(): SyncStatusSnapshot {
        val pending = syncDao.activeMutationCount()
        val conflicts = syncDao.unresolvedConflictCount()
        val lastSuccess = syncDao.lastSuccessfulSyncAt()
        return SyncStatusSnapshot(
            pendingCount = pending,
            conflictCount = conflicts,
            lastSuccessfulSync = lastSuccess,
            state = when {
                conflicts > 0 -> "Conflict"
                pending > 0 -> "Pending"
                lastSuccess == null -> "Needs cloud login"
                else -> "Up to date"
            },
            safeMessage = if (lastSuccess == null) "Cloud sync is waiting for a test owner login." else null
        )
    }

    fun observeConflicts(): Flow<List<SyncConflict>> {
        return syncDao.observeUnresolvedConflicts().map { rows -> rows.map { it.toDomain() } }
    }

    fun syncNow() {
        SalonSyncWorker.enqueueSyncNow(appContext)
    }

    suspend fun resolveKeepLocal(conflictId: UUID) {
        syncDao.resolveConflict(conflictId, SyncConflictStatus.KEEP_LOCAL, ConflictResolution.KEEP_LOCAL, LocalDateTime.now())
    }

    suspend fun resolveKeepRemote(conflictId: UUID) {
        syncDao.resolveConflict(conflictId, SyncConflictStatus.KEEP_REMOTE, ConflictResolution.KEEP_REMOTE, LocalDateTime.now())
    }
}

data class SyncStatusSnapshot(
    val state: String,
    val pendingCount: Int,
    val conflictCount: Int,
    val lastSuccessfulSync: LocalDateTime?,
    val safeMessage: String?
)
