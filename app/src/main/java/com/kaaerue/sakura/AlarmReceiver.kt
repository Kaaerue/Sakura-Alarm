package com.kaaerue.sakura

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getIntExtra("alarm_id", 0)
        val label = intent.getStringExtra("label") ?: "Sakura Alarm"
        val hour = intent.getIntExtra("hour", 7)
        val minute = intent.getIntExtra("minute", 0)
        val days = intent.getStringExtra("days") ?: ""

        val serviceIntent = Intent(context, AlarmService::class.java).apply {
            putExtra("alarm_id", id)
            putExtra("label", label)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(serviceIntent)
        } else {
            context.startService(serviceIntent)
        }

        // Re-arm repeating alarms for their next selected day.
        if (days.isNotBlank()) {
            AlarmScheduler(context).scheduleNext(id, hour, minute, days, label)
        } else {
            context.getSharedPreferences("sakura_alarms", Context.MODE_PRIVATE)
                .edit().remove("alarm_$id").apply()
        }
    }
}
