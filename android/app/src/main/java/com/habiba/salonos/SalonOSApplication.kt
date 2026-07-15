package com.habiba.salonos

import android.app.Application
import com.habiba.salonos.shared.di.AppContainer
import com.habiba.salonos.sync.worker.SalonSyncWorker

class SalonOSApplication : Application() {
    lateinit var appContainer: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        appContainer = AppContainer(this)
        SalonSyncWorker.schedulePeriodic(this)
    }
}
