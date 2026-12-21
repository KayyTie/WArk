package com.winterarc101.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.winterarc101.app.data.local.WinterArcDatabase
import com.winterarc101.app.data.local.entity.AppSettingsEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val dao = WinterArcDatabase.getInstance(context).winterArcDao()
                val settings = dao.getSettingsOnce() ?: AppSettingsEntity()
                NotificationScheduler.scheduleAll(context, settings)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
