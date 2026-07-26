package com.habiba.salonos.sync.worker

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.habiba.salonos.SalonOSApplication
import com.habiba.salonos.sync.remote.SupabaseAuthDataSource
import com.habiba.salonos.sync.remote.SupabaseRemoteDataSource
import com.habiba.salonos.sync.remote.RemoteToLocalSyncRepository
import java.time.Duration
import java.util.concurrent.TimeUnit

class SalonSyncWorker(
    appContext: Context,
    workerParameters: WorkerParameters
) : CoroutineWorker(appContext, workerParameters) {
    override suspend fun doWork(): Result {
        val app = applicationContext as SalonOSApplication
        val authRepository = SupabaseAuthDataSource(applicationContext)
        val remoteDataSource = SupabaseRemoteDataSource(authRepository = authRepository)
        val pullRepository = RemoteToLocalSyncRepository(
            database = app.appContainer.database,
            customerDao = app.appContainer.customerDao,
            catalogDao = app.appContainer.catalogDao,
            appointmentDao = app.appContainer.appointmentDao,
            invoiceDao = app.appContainer.invoiceDao,
            paymentDao = app.appContainer.paymentDao,
            syncDao = app.appContainer.syncDao,
            remoteGateway = remoteDataSource
        )
        app.appContainer.cloudTenantContextStore.currentSelection()?.let { selection ->
            pullRepository.pullFirstWave(
                com.habiba.salonos.sync.domain.SyncContext(
                    organizationId = selection.organizationId,
                    branchId = selection.branchId,
                    deviceId = selection.deviceId
                ),
                entityTypes = RemoteToLocalSyncRepository.firstWavePullTypes + RemoteToLocalSyncRepository.phase21_2PullTypes
            )
        }
        val processor = SyncProcessor(app.appContainer.syncDao, remoteDataSource)
        val result = processor.processDueMutations()

        return when {
            result.permanentFailures > 0 || result.conflicts > 0 -> Result.success()
            result.retried > 0 -> Result.retry()
            else -> Result.success()
        }
    }

    companion object {
        const val UNIQUE_SYNC_WORK_NAME = "salonos-cloud-sync"
        const val UNIQUE_PERIODIC_SYNC_WORK_NAME = "salonos-periodic-cloud-sync"

        private val networkConstraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .setRequiresBatteryNotLow(true)
            .setRequiresStorageNotLow(true)
            .build()

        fun enqueueSyncNow(context: Context) {
            val request = OneTimeWorkRequestBuilder<SalonSyncWorker>()
                .setConstraints(networkConstraints)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
                .build()

            WorkManager.getInstance(context.applicationContext).enqueueUniqueWork(
                UNIQUE_SYNC_WORK_NAME,
                ExistingWorkPolicy.KEEP,
                request
            )
        }

        fun schedulePeriodic(context: Context) {
            val request = PeriodicWorkRequestBuilder<SalonSyncWorker>(Duration.ofMinutes(30))
                .setConstraints(networkConstraints)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
                .build()

            WorkManager.getInstance(context.applicationContext).enqueueUniquePeriodicWork(
                UNIQUE_PERIODIC_SYNC_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}
