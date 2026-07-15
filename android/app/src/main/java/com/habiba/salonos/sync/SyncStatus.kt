package com.habiba.salonos.sync

/**
 * Represents the current state of a synchronization job in the local queue.
 */
enum class SyncStatus {
    PENDING,
    IN_PROGRESS,
    SUCCESS,
    FAILED,
    CONFLICT
}
