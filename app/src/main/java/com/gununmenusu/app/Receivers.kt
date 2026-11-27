package com.gununmenusu.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        val meal = intent.getStringExtra("meal") ?: return
        // Zinciri sürdür: ertesi gün için alarmı hemen kur
        Scheduler.schedule(ctx, meal)
        if (!Prefs.enabled(ctx, meal)) return

        val today = LocalDate.now()
        val weekend = today.dayOfWeek == DayOfWeek.SATURDAY || today.dayOfWeek == DayOfWeek.SUNDAY
        if (weekend && !Prefs.weekend(ctx)) return

        val menus = MenuStore.load(ctx)
        val ym = YearMonth.from(today)
        if (menus.keys.none { YearMonth.from(it) == ym }) {
            // Bu ayın menüsü yüklenmemiş: ay başına bir kere uyar
            if (Prefs.warnedMonth(ctx) != ym.toString()) {
                Prefs.setWarnedMonth(ctx, ym.toString())
                val ad = ym.month.getDisplayName(TextStyle.FULL, Locale("tr", "TR")) + " " + ym.year
                Notifier.show(ctx, 50, "Bu ayın menüsü yok", "$ad menüsü henüz yüklenmemiş. Uygulamadan yükleyebilirsin.")
            }
            return
        }
        val items = menus[today]?.items(meal) ?: return
        if (items.isEmpty()) return
        Notifier.show(
            ctx, Meals.index(meal),
            "Bugünün ${Meals.name(meal).lowercase(Locale("tr", "TR"))} menüsü",
            items.joinToString(" • ")
        )
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        Scheduler.scheduleAll(ctx)
    }
}
