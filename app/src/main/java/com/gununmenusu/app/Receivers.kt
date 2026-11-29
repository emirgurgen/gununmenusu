package com.gununmenusu.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        val meal = intent.getStringExtra("meal") ?: return
        val minute = intent.getIntExtra("minute", -1)
        if (minute < 0) return
        // Ayar değişmişse (öğün kapalı veya bu saat silinmiş) bildirim gönderme, zinciri bitir
        if (!Prefs.enabled(ctx, meal) || !Prefs.times(ctx, meal).contains(minute)) return

        // Zinciri sürdür: ertesi gün için bu saati hemen kur
        Scheduler.scheduleOne(ctx, meal, minute)

        val today = LocalDate.now()
        val weekend = today.dayOfWeek == DayOfWeek.SATURDAY || today.dayOfWeek == DayOfWeek.SUNDAY
        if (weekend && !Prefs.weekend(ctx)) return

        val lc = LocaleHelper.wrap(ctx)
        val loc = LocaleHelper.locale(ctx)

        val menus = MenuStore.load(ctx)
        val ym = YearMonth.from(today)
        if (menus.keys.none { YearMonth.from(it) == ym }) {
            // Bu ayın menüsü yüklenmemiş: ay başına bir kere uyar
            if (Prefs.warnedMonth(ctx) != ym.toString()) {
                Prefs.setWarnedMonth(ctx, ym.toString())
                Notifier.show(
                    ctx, 50000,
                    lc.getString(R.string.no_menu_title),
                    lc.getString(R.string.no_menu_text, fmtMonth(loc, ym))
                )
            }
            return
        }
        val items = menus[today]?.items(meal) ?: return
        if (items.isEmpty()) return
        Notifier.show(
            ctx, Scheduler.code(meal, minute),
            lc.getString(R.string.notif_title, Meals.name(lc, meal).lowercase(loc)),
            items.joinToString(" • ")
        )
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        Scheduler.scheduleAll(ctx)
        WidgetUpdater.updateAll(ctx)
        WidgetUpdater.scheduleMidnight(ctx)
    }
}
