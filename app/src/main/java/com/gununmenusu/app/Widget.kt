package com.gununmenusu.app

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Typeface
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.view.View
import android.widget.RemoteViews
import java.time.LocalDate
import java.time.ZoneId

class TodayWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        WidgetUpdater.update(context, appWidgetManager, appWidgetIds)
        WidgetUpdater.scheduleMidnight(context)
    }

    override fun onEnabled(context: Context) {
        WidgetUpdater.scheduleMidnight(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == WidgetUpdater.ACTION_REFRESH) {
            WidgetUpdater.updateAll(context)
            WidgetUpdater.scheduleMidnight(context)
        }
    }
}

object WidgetUpdater {
    const val ACTION_REFRESH = "com.gununmenusu.app.WIDGET_REFRESH"

    fun updateAll(ctx: Context) {
        val mgr = AppWidgetManager.getInstance(ctx)
        val ids = mgr.getAppWidgetIds(ComponentName(ctx, TodayWidget::class.java))
        if (ids.isNotEmpty()) update(ctx, mgr, ids)
    }

    fun update(ctx: Context, mgr: AppWidgetManager, ids: IntArray) {
        val lc = LocaleHelper.wrap(ctx)
        val loc = LocaleHelper.locale(ctx)
        UiColors.dark = Prefs.isDark(lc)

        val today = LocalDate.now()
        val menu = MenuStore.load(ctx)[today]
        val v = RemoteViews(ctx.packageName, R.layout.widget_today)

        v.setInt(
            R.id.widget_root, "setBackgroundResource",
            if (UiColors.dark) R.drawable.widget_bg_dark else R.drawable.widget_bg_light
        )
        v.setTextViewText(R.id.w_title, fmtDay(loc, today))
        v.setTextColor(R.id.w_title, UiColors.ACCENT_TEXT)

        val lines = listOf(R.id.w_s to "s", R.id.w_o to "o", R.id.w_a to "a")
        var any = false
        for ((viewId, meal) in lines) {
            val items = menu?.items(meal) ?: emptyList()
            if (items.isEmpty()) {
                v.setViewVisibility(viewId, View.GONE)
                continue
            }
            any = true
            val label = Meals.name(lc, meal)
            val sb = SpannableStringBuilder(label + "  " + items.joinToString(", "))
            sb.setSpan(StyleSpan(Typeface.BOLD), 0, label.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            sb.setSpan(ForegroundColorSpan(UiColors.meal(meal)), 0, label.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            v.setViewVisibility(viewId, View.VISIBLE)
            v.setTextViewText(viewId, sb)
            v.setTextColor(viewId, UiColors.TEXT)
        }
        if (!any) {
            v.setViewVisibility(R.id.w_s, View.VISIBLE)
            v.setTextViewText(R.id.w_s, lc.getString(R.string.widget_empty))
            v.setTextColor(R.id.w_s, UiColors.SUBTEXT)
        }

        val open = PendingIntent.getActivity(
            ctx, 200, Intent(ctx, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        v.setOnClickPendingIntent(R.id.widget_root, open)

        for (id in ids) mgr.updateAppWidget(id, v)
    }

    /** Gece yarısından hemen sonra widget'ı yenilemek için alarm kurar. */
    fun scheduleMidnight(ctx: Context) {
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pi = PendingIntent.getBroadcast(
            ctx, 7001,
            Intent(ctx, TodayWidget::class.java).setAction(ACTION_REFRESH),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val ids = AppWidgetManager.getInstance(ctx).getAppWidgetIds(ComponentName(ctx, TodayWidget::class.java))
        if (ids.isEmpty()) {
            am.cancel(pi)
            return
        }
        val at = LocalDate.now().plusDays(1).atTime(0, 1)
            .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
    }
}
