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
    /** Öğün + saat için benzersiz kod (dakika 0..1439 olduğundan çakışmaz). */
    fun code(meal: String, minute: Int): Int = Meals.index(meal) * 2000 + minute

    private fun pending(ctx: Context, meal: String, minute: Int): PendingIntent {
        val i = Intent(ctx, AlarmReceiver::class.java)
            .putExtra("meal", meal)
            .putExtra("minute", minute)
        return PendingIntent.getBroadcast(
            ctx, code(meal, minute), i,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    fun scheduleAll(ctx: Context) {
        for (m in Meals.ALL) schedule(ctx, m)
        scheduleEve(ctx)
    }

    private const val EVE_CODE = 9001

    private fun evePending(ctx: Context): PendingIntent =
        PendingIntent.getBroadcast(
            ctx, EVE_CODE, Intent(ctx, EveAlarmReceiver::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

    private fun isWeekend(t: LocalDateTime) =
        t.dayOfWeek == DayOfWeek.SATURDAY || t.dayOfWeek == DayOfWeek.SUNDAY

    /** "Yarının kahvaltısı" hatırlatması için bir sonraki alarmı kurar (kapalıysa iptal eder). */
    fun scheduleEve(ctx: Context) {
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pi = evePending(ctx)
        am.cancel(pi)
        if (!Prefs.eveEnabled(ctx)) return
        val minute = Prefs.eveTime(ctx)
        var t = LocalDate.now().atTime(minute / 60, minute % 60)
        if (!t.isAfter(LocalDateTime.now())) t = t.plusDays(1)
        // Hafta sonu kapalıysa, ertesi günü cumartesi/pazar olan akşamlar atlanır
        if (!Prefs.weekend(ctx)) {
            while (isWeekend(t.plusDays(1))) t = t.plusDays(1)
        }
        val at = t.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        if (Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms()) {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
        } else {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
        }
    }

    /** Bir öğünün tüm alarmlarını baştan kurar (kapalıysa hepsini iptal eder). */
    fun schedule(ctx: Context, meal: String) {
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        for (mm in Prefs.scheduled(ctx, meal)) am.cancel(pending(ctx, meal, mm))
        if (!Prefs.enabled(ctx, meal)) {
            Prefs.setScheduled(ctx, meal, emptyList())
            return
        }
        val times = Prefs.times(ctx, meal)
        for (mm in times) scheduleOne(ctx, meal, mm)
        Prefs.setScheduled(ctx, meal, times)
    }

    /** Tek bir saat için bir sonraki bildirimi kurar. */
    fun scheduleOne(ctx: Context, meal: String, minute: Int) {
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pi = pending(ctx, meal, minute)
        am.cancel(pi)

        var t = LocalDate.now().atTime(minute / 60, minute % 60)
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
