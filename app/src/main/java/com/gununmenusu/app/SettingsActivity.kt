package com.gununmenusu.app

import android.app.Activity
import android.app.TimePickerDialog
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.TextView

class SettingsActivity : Activity() {

    private fun fmt(min: Int) = String.format("%02d:%02d", min / 60, min % 60)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val ctx = this
        val root = pageRoot(ctx)
        root.addView(headerBar(ctx, "Bildirim ayarları", null, backButton(ctx), null))

        val content = contentBox(ctx)

        val sub = tv(ctx, "Hangi öğünler için, saat kaçta bildirim almak istediğini seç.", 14f, UiColors.GRAY, false)
        sub.setPadding(dp(4), 0, dp(4), dp(12))
        content.addView(sub)

        for (m in Meals.ALL) {
            val card = cardView(ctx)
            card.orientation = LinearLayout.HORIZONTAL
            card.gravity = Gravity.CENTER_VERTICAL

            val emoji = when (m) {
                "s" -> "\uD83C\uDF05 "
                "o" -> "\u2600\uFE0F "
                else -> "\uD83C\uDF19 "
            }
            val sw = Switch(ctx)
            sw.text = emoji + Meals.name(m) + " bildirimi"
            sw.textSize = 17f
            sw.setTextColor(UiColors.DARK)
            sw.isChecked = Prefs.enabled(ctx, m)
            sw.layoutParams = LinearLayout.LayoutParams(0, WRAP, 1f)

            val pill = tv(ctx, fmt(Prefs.time(ctx, m)), 16f, Color.WHITE, true)
            pill.background = rounded(ctx, UiColors.meal(m), 12)
            pill.setPadding(dp(16), dp(8), dp(16), dp(8))
            pill.alpha = if (sw.isChecked) 1f else 0.35f

            sw.setOnCheckedChangeListener { _, checked ->
                Prefs.setEnabled(ctx, m, checked)
                pill.alpha = if (checked) 1f else 0.35f
                Scheduler.schedule(ctx, m)
            }
            pill.setOnClickListener {
                if (!Prefs.enabled(ctx, m)) return@setOnClickListener
                val cur = Prefs.time(ctx, m)
                TimePickerDialog(ctx, { _, h, min ->
                    Prefs.setTime(ctx, m, h * 60 + min)
                    pill.text = fmt(h * 60 + min)
                    Scheduler.schedule(ctx, m)
                }, cur / 60, cur % 60, true).show()
            }
            card.addView(sw)
            card.addView(pill)
            content.addView(card)
        }

        val wcard = cardView(ctx)
        val wsw = Switch(ctx)
        wsw.text = "Hafta sonu da bildirim al"
        wsw.textSize = 17f
        wsw.setTextColor(UiColors.DARK)
        wsw.isChecked = Prefs.weekend(ctx)
        wsw.setOnCheckedChangeListener { _, checked ->
            Prefs.setWeekend(ctx, checked)
            Scheduler.scheduleAll(ctx)
        }
        wcard.addView(wsw)
        content.addView(wcard)

        val spacer = tv(ctx, "", 4f, Color.WHITE, false)
        content.addView(spacer)
        content.addView(pillButton(ctx, "Test bildirimi gönder", UiColors.ORANGE) {
            Notifier.show(ctx, 99, "Test bildirimi", "Bildirimler çalışıyor.")
        })
        content.addView(pillButton(ctx, "Pil optimizasyonu ayarlarını aç", UiColors.GRAY) {
            ctx.openBatterySettings()
        })

        root.addView(scrollWith(ctx, content))
        setContentView(root)
    }
}
