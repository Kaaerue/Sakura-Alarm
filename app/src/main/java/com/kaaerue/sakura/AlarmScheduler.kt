package com.kaaerue.sakura

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.Calendar

class AlarmScheduler(private val context: Context) {
    private val alarmManager = context.getSystemService(AlarmManager::class.java)
    private val prefs = context.getSharedPreferences("sakura_alarms", Context.MODE_PRIVATE)

    fun schedule(id: Int, hour: Int, minute: Int, daysCsv: String, label: String) {
        require(hour in 0..23 && minute in 0..59) { "Invalid time" }
        prefs.edit().putString("alarm_$id", "$hour|$minute|$daysCsv|$label").apply()
        scheduleNext(id, hour, minute, daysCsv, label)
    }

    fun scheduleNext(id: Int, hour: Int, minute: Int, daysCsv: String, label: String) {
        val days = daysCsv.split(",").mapNotNull { it.toIntOrNull() }.toSet()
        val now = Calendar.getInstance()
        var next: Calendar? = null

        for (offset in 0..7) {
            val candidate = Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, offset)
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val day = candidate.get(Calendar.DAY_OF_WEEK) // Sunday=1 ... Saturday=7
            val matches = days.isEmpty() || days.contains(day)
            if (matches && candidate.after(now)) {
                next = candidate
                break
            }
        }

        val triggerAt = next?.timeInMillis ?: return
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra("alarm_id", id)
            putExtra("label", label)
            putExtra("hour", hour)
            putExtra("minute", minute)
            putExtra("days", daysCsv)
        }
        val pending = PendingIntent.getBroadcast(
            context, id, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
            throw IllegalStateException("Izinkan Alarms & reminders di pengaturan Android terlebih dahulu.")
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
        } else {
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerAt, pending)
        }
    }

    fun cancel(id: Int) {
        val intent = Intent(context, AlarmReceiver::class.java)
        val pending = PendingIntent.getBroadcast(
            context, id, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pending)
        pending.cancel()
        prefs.edit().remove("alarm_$id").apply()
    }

    fun restoreAll() {
        prefs.all.forEach { (key, value) ->
            if (key.startsWith("alarm_") && value is String) {
                val parts = value.split("|", limit = 4)
                if (parts.size == 4) {
                    val id = key.removePrefix("alarm_").toIntOrNull() ?: return@forEach
                    scheduleNext(id, parts[0].toInt(), parts[1].toInt(), parts[2], parts[3])
                }
            }
        }
    }
}
