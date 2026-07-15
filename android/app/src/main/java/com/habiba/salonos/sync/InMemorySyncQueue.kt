package com.habiba.salonos.sync

class InMemorySyncQueue : SyncQueue {
    private val jobs = mutableListOf<SyncJob>()

    override suspend fun enqueue(job: SyncJob) {
        jobs += job
    }

    override suspend fun getPendingJobs(limit: Int): List<SyncJob> {
        return jobs.filter { it.status == SyncStatus.PENDING }.take(limit)
    }

    override suspend fun updateStatus(id: String, status: SyncStatus, errorMessage: String?) {
        jobs.replaceAll { job ->
            if (job.id == id) job.copy(status = status, errorMessage = errorMessage) else job
        }
    }

    override suspend fun markCompleted(id: String) {
        updateStatus(id, SyncStatus.SUCCESS)
    }

    override suspend fun incrementAttempt(id: String) {
        jobs.replaceAll { job ->
            if (job.id == id) job.copy(attemptCount = job.attemptCount + 1) else job
        }
    }
}
