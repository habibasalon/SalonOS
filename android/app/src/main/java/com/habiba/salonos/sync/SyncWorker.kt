package com.habiba.salonos.sync

/**
 * The core synchronizer that will later be implemented by Android's WorkManager.
 * It is responsible for draining the SyncQueue and pushing to Supabase.
 */
interface SyncWorker {
    /**
     * Triggers a one-off sync operation.
     */
    suspend fun syncNow()
    
    /**
     * Schedules a periodic background sync.
     */
    fun schedulePeriodicSync()
    
    /**
     * Listens to realtime updates from Supabase and applies them to Room.
     */
    suspend fun startRealtimeListener()
}
