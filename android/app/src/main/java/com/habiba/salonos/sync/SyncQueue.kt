package com.habiba.salonos.sync

/**
 * Interface representing the Room DAO for the sync queue.
 * Handles queuing, retrieving pending jobs, and updating statuses.
 */
interface SyncQueue {
    suspend fun enqueue(job: SyncJob)
    
    suspend fun getPendingJobs(limit: Int = 50): List<SyncJob>
    
    suspend fun updateStatus(id: String, status: SyncStatus, errorMessage: String? = null)
    
    suspend fun markCompleted(id: String)
    
    suspend fun incrementAttempt(id: String)
}
