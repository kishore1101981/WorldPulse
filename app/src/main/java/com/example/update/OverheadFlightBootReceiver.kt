package com.example.update

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Re-schedules periodic overhead flight alert checks after device reboot.
 */
class OverheadFlightBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            OverheadFlightAlertManager.schedulePeriodicChecks(context)
        }
    }
}
