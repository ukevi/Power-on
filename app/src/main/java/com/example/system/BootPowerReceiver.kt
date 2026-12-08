package com.example.system

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.UserManager
import com.example.data.PowerOnRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Records verified Android OS boot completion events after the Bootloader/Firmware
 * has already powered on the device. Does NOT run while the device is powered off.
 */
class BootPowerReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        val userManager = context.getSystemService(Context.USER_SERVICE) as? UserManager
        if (action == Intent.ACTION_BOOT_COMPLETED && userManager?.isUserUnlocked != false) {
            val pendingResult = goAsync()
            val reason = SystemPropertyReader.get("ro.boot.bootreason", "")
                .ifBlank { SystemPropertyReader.get("sys.boot.reason", "power_on") }
            val repository = PowerOnRepository(context.applicationContext)
            CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                try {
                    repository.recordBootCompleted(System.currentTimeMillis(), reason)
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
