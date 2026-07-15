package com.habiba.salonos.sync

/**
 * Represents a discrete operation that needs to be synchronized with the remote server.
 * This will eventually be mapped to a Room Entity (`sync_queue` table).
 */
data class SyncJob(
    val id: String,
    val entityType: String, // e.g., "CUSTOMER", "INVOICE"
    val entityId: String,
    val operation: String, // e.g., "INSERT", "UPDATE", "DELETE"
    val payloadJson: String,
    val status: SyncStatus = SyncStatus.PENDING,
    val createdAt: Long = System.currentTimeMillis(),
    val attemptCount: Int = 0,
    val lastAttemptAt: Long? = null,
    val errorMessage: String? = null
)
