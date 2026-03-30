package com.prithwishdas.chrono

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.prithwishdas.chrono.data.settings.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action !in supportedActions) {
            return
        }

        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            runCatching {
                val settings = SettingsRepository(context.applicationContext).settings.first()
                if (settings.autoStartOnBootEnabled) {
                    val launchIntent = Intent(context, MainActivity::class.java).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                        putExtra(EXTRA_STARTED_FROM_BOOT, true)
                    }
                    context.startActivity(launchIntent)
                }
            }
            pendingResult.finish()
        }
    }

    companion object {
        const val EXTRA_STARTED_FROM_BOOT = "started_from_boot"

        private val supportedActions = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_LOCKED_BOOT_COMPLETED
        )
    }
}