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

        fun showNormal() {
            Notifier.show(
                ctx, Scheduler.code(meal, minute),
                lc.getString(R.string.notif_title, Meals.name(lc, meal).lowercase(loc)),
                items.joinToString(" • ")
            )
        }

        // Gizli Tatlı Analizi: aktifse normal öğle bildirimlerinin yerine geçer ve yalnızca öğle yemeğinin son satırına bakar
        if (meal == "o" && DessertStore.enabled(ctx)) {
            val dessert = DessertAnalyzer.detectLunchDessert(ctx, items)
            if (dessert != null) {
                val custom = DessertStore.customMsg(ctx)
                val title = if (custom.isNotBlank()) custom else lc.getString(R.string.dessert_default_msg, dessert)
                val body = if (custom.isNotBlank()) dessert else items.joinToString(" • ")
                Notifier.show(ctx, 75000 + minute, title, body)
            }
            return
        }

        // Filtreler yalnızca öğle yemeği için geçerlidir
        if (meal == "o" && FilterStore.masterOn(ctx)) {
            val rules = FilterStore.load(ctx).filter { it.enabled }
            if (rules.isNotEmpty()) {
                // "Sadece bu olduğunda" kuralı varsa normal öğle bildirimi hiç gönderilmez
                if (rules.none { it.mode == "only" }) showNormal()
                for (r in rules) {
                    val hit = FilterEngine.matches(r, items)
                    if (hit.isEmpty()) continue
                    val names = hit.joinToString(", ")
                    val custom = r.msg.isNotBlank()
                    Notifier.show(
                        ctx, 70000 + (r.id % 10000).toInt(),
                        if (custom) r.msg else lc.getString(R.string.filter_default_msg, names),
                        if (custom) names else ""
                    )
                }
                return
            }
        }
        showNormal()
    }
}

/** Bir gün önceden: yarının kahvaltı (sabah) menüsünü bildirir. */
class EveAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        if (!Prefs.eveEnabled(ctx)) return
        // Zinciri sürdür: ertesi akşam için hemen kur
        Scheduler.scheduleEve(ctx)

        val tomorrow = LocalDate.now().plusDays(1)
        val weekend = tomorrow.dayOfWeek == DayOfWeek.SATURDAY || tomorrow.dayOfWeek == DayOfWeek.SUNDAY
        if (weekend && !Prefs.weekend(ctx)) return

        val items = MenuStore.load(ctx)[tomorrow]?.items("s") ?: return
        if (items.isEmpty()) return
        val lc = LocaleHelper.wrap(ctx)
        Notifier.show(ctx, 80001, lc.getString(R.string.eve_notif_title), items.joinToString(" \u2022 "))
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        Updater.schedule(ctx)
        Scheduler.scheduleAll(ctx)
        WidgetUpdater.updateAll(ctx)
        WidgetUpdater.scheduleMidnight(ctx)
    }
}
