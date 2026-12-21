package com.winterarc101.app

import android.app.Application
import com.winterarc101.app.data.local.WinterArcDatabase
import com.winterarc101.app.data.local.entity.AppSettingsEntity
import com.winterarc101.app.data.repository.WinterArcRepository
import com.winterarc101.app.health.HealthConnectSyncWorker
import com.winterarc101.app.notifications.NotificationHelper
import com.winterarc101.app.notifications.NotificationScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class WinterArcApp : Application() {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: WinterArcDatabase by lazy {
        WinterArcDatabase.getInstance(this)
    }

    val repository: WinterArcRepository by lazy {
        WinterArcRepository(this, database.winterArcDao())
    }

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.ensureChannels(this)
        HealthConnectSyncWorker.schedulePeriodicSync(this)
        appScope.launch {
            repository.ensureSeeded()
            val settings = database.winterArcDao().getSettingsOnce() ?: AppSettingsEntity()
            NotificationScheduler.scheduleAll(this@WinterArcApp, settings)
            repository.refreshWidgets()
        }
    }
}
