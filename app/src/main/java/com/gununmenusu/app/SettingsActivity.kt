package com.gununmenusu.app

import android.app.AlertDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import java.util.Locale

class SettingsActivity : BaseActivity() {

    private fun fmt(min: Int) = String.format(Locale.US, "%02d:%02d", min / 60, min % 60)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val ctx = this
        val root = pageRoot(ctx)
        root.addView(headerBar(ctx, getString(R.string.settings_title), null, backButton(ctx), null))

        val content = contentBox(ctx)

        // --- Görünüm ---
        content.addView(sectionHeader(ctx, getString(R.string.section_appearance)))

        val themeKeys = listOf("system", "light", "dark")
        val themeLabels = listOf(
            getString(R.string.theme_system),
            getString(R.string.theme_light),
            getString(R.string.theme_dark)
        )
        content.addView(
            choiceCard(getString(R.string.theme), themeLabels, themeKeys.indexOf(Prefs.theme(ctx)).coerceAtLeast(0)) { i ->
                Prefs.setTheme(ctx, themeKeys[i])
                WidgetUpdater.updateAll(ctx)
                recreate()
            }
        )

        val langKeys = listOf("tr", "en")
        val langLabels = listOf("Türkçe", "English")
        content.addView(
            choiceCard(getString(R.string.language), langLabels, langKeys.indexOf(Prefs.lang(ctx)).coerceAtLeast(0)) { i ->
                Prefs.setLang(ctx, langKeys[i])
                WidgetUpdater.updateAll(ctx)
                recreate()
            }
        )

        // --- Bildirimler ---
        content.addView(sectionHeader(ctx, getString(R.string.section_notifications)))
        val hint = tv(ctx, getString(R.string.notif_hint), 14f, UiColors.SUBTEXT, false)
        hint.setPadding(dp(4), 0, dp(4), dp(12))
        content.addView(hint)

        for (m in Meals.ALL) content.addView(mealCard(m))
        content.addView(eveCard())

        val wcard = cardView(ctx)
        val wsw = Switch(ctx)
        wsw.text = getString(R.string.weekend)
        wsw.textSize = 17f
        wsw.setTextColor(UiColors.TEXT)
        wsw.isChecked = Prefs.weekend(ctx)
        wsw.setOnCheckedChangeListener { _, checked ->
            Prefs.setWeekend(ctx, checked)
            Scheduler.scheduleAll(ctx)
        }
        wcard.addView(wsw)
        content.addView(wcard)

        // --- Bilgi ---
        content.addView(sectionHeader(ctx, getString(R.string.section_info)))
        content.addView(rowCard(ctx, getString(R.string.about_title), null) {
            startActivity(Intent(ctx, AboutActivity::class.java))
        })
        content.addView(rowCard(ctx, getString(R.string.about_privacy), null) {
            startActivity(Intent(ctx, PrivacyActivity::class.java))
        })

        val chkBtn = pillButton(ctx, getString(R.string.about_check), UiColors.ACCENT) { checkNow() }
        val clp = LinearLayout.LayoutParams(MATCH, WRAP)
        clp.setMargins(0, dp(8), 0, dp(10))
        chkBtn.layoutParams = clp
        content.addView(chkBtn)

        root.addView(scrollWith(ctx, content))
        setContentView(root)
    }

    /** Başlık solda, seçili değer sağda; dokununca seçenek listesi açılır. */
    private fun choiceCard(title: String, labels: List<String>, selected: Int, onPick: (Int) -> Unit): LinearLayout {
        val card = cardView(this)
        card.orientation = LinearLayout.HORIZONTAL
        card.gravity = Gravity.CENTER_VERTICAL

        val t = tv(this, title, 17f, UiColors.TEXT, false)
        t.layoutParams = LinearLayout.LayoutParams(0, WRAP, 1f)
        card.addView(t)

        val pill = tv(this, labels[selected], 15f, Color.WHITE, true)
        pill.background = rounded(this, UiColors.ACCENT, 12)
        pill.setPadding(dp(16), dp(8), dp(16), dp(8))
        card.addView(pill)

        card.isClickable = true
        card.setOnClickListener {
            AlertDialog.Builder(this, dialogTheme())
                .setTitle(title)
                .setSingleChoiceItems(labels.toTypedArray(), selected) { d, which ->
                    d.dismiss()
                    onPick(which)
                }
                .setNegativeButton(R.string.cancel, null)
                .show()
        }
        return card
    }

    /** Bir gün önceden "yarının kahvaltısı" hatırlatması: anahtar ve saat seçici. */
    private fun eveCard(): LinearLayout {
        val ctx = this
        val card = cardView(ctx)

        val sw = Switch(ctx)
        sw.text = "\uD83C\uDF06 " + getString(R.string.eve_title)
        sw.textSize = 17f
        sw.setTextColor(UiColors.TEXT)
        sw.isChecked = Prefs.eveEnabled(ctx)
        card.addView(sw)

        val sub = tv(ctx, getString(R.string.eve_sub), 13f, UiColors.SUBTEXT, false)
        sub.setPadding(0, dp(4), 0, dp(8))
        card.addView(sub)

        val row = LinearLayout(ctx)
        row.orientation = LinearLayout.HORIZONTAL
        row.gravity = Gravity.CENTER_VERTICAL

        val label = tv(ctx, getString(R.string.eve_time_label), 15f, UiColors.SUBTEXT, false)
        label.layoutParams = LinearLayout.LayoutParams(0, WRAP, 1f)
        row.addView(label)

        val pill = tv(ctx, fmt(Prefs.eveTime(ctx)), 16f, Color.WHITE, true)
        pill.background = rounded(ctx, UiColors.YELLOW, 12)
        pill.setPadding(dp(16), dp(8), dp(16), dp(8))
        pill.setOnClickListener {
            if (!sw.isChecked) return@setOnClickListener
            val t = Prefs.eveTime(ctx)
            TimePickerDialog(ctx, dialogTheme(), { _, h, min ->
                Prefs.setEveTime(ctx, h * 60 + min)
                pill.text = fmt(h * 60 + min)
                Scheduler.scheduleEve(ctx)
            }, t / 60, t % 60, true).show()
        }
        row.addView(pill)
        row.alpha = if (sw.isChecked) 1f else 0.35f
        card.addView(row)

        sw.setOnCheckedChangeListener { _, checked ->
            Prefs.setEveEnabled(ctx, checked)
            Scheduler.scheduleEve(ctx)
            row.alpha = if (checked) 1f else 0.35f
        }
        return card
    }

    private fun mealCard(m: String): LinearLayout {
        val ctx = this
        val card = cardView(ctx)

        val emoji = when (m) {
            "s" -> "\uD83C\uDF05 "
            "o" -> "\u2600\uFE0F "
            else -> "\uD83C\uDF19 "
        }
        val sw = Switch(ctx)
        sw.text = emoji + getString(R.string.meal_notifs, Meals.name(ctx, m))
        sw.textSize = 17f
        sw.setTextColor(UiColors.TEXT)
        sw.isChecked = Prefs.enabled(ctx, m)
        card.addView(sw)

        val box = LinearLayout(ctx)
        box.orientation = LinearLayout.VERTICAL
        box.setPadding(0, dp(6), 0, 0)
        card.addView(box)

        val add = tv(ctx, getString(R.string.add_time), 15f, UiColors.meal(m), true)
        add.setPadding(dp(4), dp(12), dp(4), dp(4))
        add.setOnClickListener {
            if (!Prefs.enabled(ctx, m)) return@setOnClickListener
            val cur = Prefs.times(ctx, m)
            val start = ((cur.maxOrNull() ?: Prefs.defaultTime(m)) + 120) % 1440
            TimePickerDialog(ctx, dialogTheme(), { _, h, min ->
                Prefs.setTimes(ctx, m, cur + (h * 60 + min))
                Scheduler.schedule(ctx, m)
                render(m, box, add, sw.isChecked)
            }, start / 60, start % 60, true).show()
        }
        card.addView(add)

        sw.setOnCheckedChangeListener { _, checked ->
            Prefs.setEnabled(ctx, m, checked)
            Scheduler.schedule(ctx, m)
            render(m, box, add, checked)
        }
        render(m, box, add, sw.isChecked)
        return card
    }

    /** Öğünün saat satırlarını yeniden çizer. */
    private fun render(m: String, box: LinearLayout, add: TextView, enabled: Boolean) {
        val ctx = this
        box.removeAllViews()
        val times = Prefs.times(ctx, m)
        for ((i, t) in times.withIndex()) {
            val row = LinearLayout(ctx)
            row.orientation = LinearLayout.HORIZONTAL
            row.gravity = Gravity.CENTER_VERTICAL
            row.setPadding(0, dp(4), 0, dp(4))

            val label = tv(ctx, getString(R.string.notif_n, i + 1), 15f, UiColors.SUBTEXT, false)
            label.layoutParams = LinearLayout.LayoutParams(0, WRAP, 1f)
            row.addView(label)

            val pill = tv(ctx, fmt(t), 16f, Color.WHITE, true)
            pill.background = rounded(ctx, UiColors.meal(m), 12)
            pill.setPadding(dp(16), dp(8), dp(16), dp(8))
            pill.setOnClickListener {
                if (!Prefs.enabled(ctx, m)) return@setOnClickListener
                TimePickerDialog(ctx, dialogTheme(), { _, h, min ->
                    val newList = Prefs.times(ctx, m).filter { it != t } + (h * 60 + min)
                    Prefs.setTimes(ctx, m, newList)
                    Scheduler.schedule(ctx, m)
                    render(m, box, add, true)
                }, t / 60, t % 60, true).show()
            }
            row.addView(pill)

            if (times.size > 1) {
                val del = tv(ctx, "\u2715", 18f, UiColors.RED, true)
                del.setPadding(dp(14), dp(6), dp(4), dp(6))
                del.setOnClickListener {
                    if (!Prefs.enabled(ctx, m)) return@setOnClickListener
                    Prefs.setTimes(ctx, m, Prefs.times(ctx, m).filter { it != t })
                    Scheduler.schedule(ctx, m)
                    render(m, box, add, true)
                }
                row.addView(del)
            }
            box.addView(row)
        }
        val a = if (enabled) 1f else 0.35f
        box.alpha = a
        add.alpha = a
    }

    private fun checkNow() {
        Toast.makeText(this, R.string.upd_checking, Toast.LENGTH_SHORT).show()
        Thread {
            val ok = Updater.refresh(applicationContext)
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                if (!ok) {
                    Toast.makeText(this, R.string.upd_failed, Toast.LENGTH_LONG).show()
                } else if (Updater.available(this) != null) {
                    Updater.showDialog(this)
                } else {
                    Toast.makeText(this, R.string.upd_up_to_date, Toast.LENGTH_LONG).show()
                }
            }
        }.start()
    }
}