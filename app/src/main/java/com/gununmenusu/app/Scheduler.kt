package com.gununmenusu.app

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

object Scheduler {
    private fun pending(ctx: Context, meal: String): PendingIntent {
        val i = Intent(ctx, AlarmReceiver::class.java).putExtra("meal", meal)
        return PendingIntent.getBroadcast(
            ctx, Meals.index(meal), i,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    fun scheduleAll(ctx: Context) {
        for (m in Meals.ALL) schedule(ctx, m)
    }

    /** Bir öğün için bir sonraki bildirim alarmını kurar (kapalıysa alarmı iptal eder). */
    fun schedule(ctx: Context, meal: String) {
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pi = pending(ctx, meal)
        am.cancel(pi)
        if (!Prefs.enabled(ctx, meal)) return

        val minutes = Prefs.time(ctx, meal)
        var t = LocalDate.now().atTime(minutes / 60, minutes % 60)
        if (!t.isAfter(LocalDateTime.now())) t = t.plusDays(1)
        if (!Prefs.weekend(ctx)) {
            while (t.dayOfWeek == DayOfWeek.SATURDAY || t.dayOfWeek == DayOfWeek.SUNDAY) t = t.plusDays(1)
        }
        val at = t.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        if (Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms()) {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
        } else {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
        }
    }
}
