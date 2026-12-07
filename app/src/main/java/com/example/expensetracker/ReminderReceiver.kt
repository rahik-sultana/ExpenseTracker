package com.example.expensetracker

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat

/**
 * Handles daily expense reminder alarms and notification dismiss actions.
 */
class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACTION_DISMISS -> {
                val id = intent.getIntExtra(EXTRA_NOTIF_ID, -1)
                if (id != -1) {
                    NotificationManagerCompat.from(context).cancel(id)
                }
            }
            ACTION_DAILY_REMINDER -> {
                if (!UserManager.isDailyReminderEnabled(context)) return
                val todayStart = Format.startOfDay(System.currentTimeMillis())
                val loggedToday = TransactionRepository.getAll(context).any { it.timeMillis >= todayStart }
                if (!loggedToday) {
                    NotificationHelper.showDailyReminder(context)
                }
            }
        }
    }

    companion object {
        const val ACTION_DAILY_REMINDER = "com.example.expensetracker.ACTION_DAILY_REMINDER"
        const val ACTION_DISMISS = "com.example.expensetracker.ACTION_DISMISS"
        const val EXTRA_NOTIF_ID = "extra_notif_id"
    }
}
