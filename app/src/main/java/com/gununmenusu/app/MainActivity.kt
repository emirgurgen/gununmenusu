package com.gununmenusu.app

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

class MainActivity : Activity() {
    private lateinit var todayView: TextView
    private lateinit var monthsBox: LinearLayout
    private val PICK = 1

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun fmt(min: Int) = String.format("%02d:%02d", min / 60, min % 60)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Notifier.ensureChannel(this)
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 2)
        }
        setContentView(buildUi())
        Scheduler.scheduleAll(this)
        refresh()
    }

    override fun onResume() {
        super.onResume()
        if (::todayView.isInitialized) refresh()
    }

    private fun label(text: String, size: Float, bold: Boolean = false, color: Int = Color.parseColor("#212529")): TextView =
        TextView(this).apply {
            this.text = text
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
        }

    private fun header(text: String): TextView =
        label(text, 18f, true, Color.parseColor("#E8590C")).apply { setPadding(0, dp(24), 0, dp(8)) }

    private fun buildUi(): ScrollView {
        val ctx = this
        val root = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(40), dp(20), dp(32))
        }
        root.addView(label("Günün Menüsü", 28f, true))

        root.addView(header("Bugün"))
        todayView = label("", 16f).apply { setLineSpacing(0f, 1.2f) }
        root.addView(todayView)

        root.addView(header("Menüler"))
        root.addView(Button(ctx).apply {
            text = "Menü dosyası yükle (.xlsx)"
            setOnClickListener {
                val i = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "*/*"
                    putExtra(
                        Intent.EXTRA_MIME_TYPES,
                        arrayOf(
                            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                            "application/octet-stream"
                        )
                    )
                }
                startActivityForResult(i, PICK)
            }
        })
        monthsBox = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL }
        root.addView(monthsBox)

        root.addView(header("Bildirim ayarları"))
        for (m in Meals.ALL) {
            val row = LinearLayout(ctx).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            val timeBtn = Button(ctx).apply { text = fmt(Prefs.time(ctx, m)) }
            val sw = Switch(ctx).apply {
                text = Meals.name(m) + " bildirimi"
                textSize = 16f
                isChecked = Prefs.enabled(ctx, m)
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            }
            timeBtn.isEnabled = sw.isChecked
            sw.setOnCheckedChangeListener { _, checked ->
                Prefs.setEnabled(ctx, m, checked)
                timeBtn.isEnabled = checked
                Scheduler.schedule(ctx, m)
            }
            timeBtn.setOnClickListener {
                val cur = Prefs.time(ctx, m)
                TimePickerDialog(ctx, { _, h, min ->
                    Prefs.setTime(ctx, m, h * 60 + min)
                    timeBtn.text = fmt(h * 60 + min)
                    Scheduler.schedule(ctx, m)
                }, cur / 60, cur % 60, true).show()
            }
            row.addView(sw)
            row.addView(timeBtn)
            root.addView(row)
        }
        root.addView(Switch(ctx).apply {
            text = "Hafta sonu da bildirim al"
            textSize = 16f
            isChecked = Prefs.weekend(ctx)
            setPadding(0, dp(12), 0, dp(12))
            setOnCheckedChangeListener { _, checked ->
                Prefs.setWeekend(ctx, checked)
                Scheduler.scheduleAll(ctx)
            }
        })
        root.addView(Button(ctx).apply {
            text = "Test bildirimi gönder"
            setOnClickListener { Notifier.show(ctx, 99, "Test bildirimi", "Bildirimler çalışıyor.") }
        })
        root.addView(label(
            "Not: Bazı telefonlarda (Xiaomi, Huawei, Samsung vb.) bildirimlerin zamanında gelmesi için " +
                "uygulamanın pil optimizasyonunu kapatman gerekebilir.",
            13f, false, Color.GRAY
        ).apply { setPadding(0, dp(16), 0, 0) })

        return ScrollView(ctx).apply { addView(root) }
    }

    private fun monthName(ym: YearMonth) =
        ym.month.getDisplayName(TextStyle.FULL, Locale("tr", "TR")) + " " + ym.year

    private fun refresh() {
        val menus = MenuStore.load(this)
        val today = menus[LocalDate.now()]
        todayView.text = if (today == null) {
            "Bugün için menü bulunamadı."
        } else {
            Meals.ALL.joinToString("\n\n") { m ->
                val items = today.items(m)
                Meals.name(m) + ": " + (if (items.isEmpty()) "-" else items.joinToString(", "))
            }
        }

        monthsBox.removeAllViews()
        val months = MenuStore.months(this)
        if (months.isEmpty()) {
            monthsBox.addView(label("Henüz menü yüklenmedi.", 14f, false, Color.GRAY))
        }
        for ((ym, count) in months) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            row.addView(label("${monthName(ym)} • $count gün", 15f).apply {
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            })
            row.addView(Button(this).apply {
                text = "Sil"
                setOnClickListener {
                    AlertDialog.Builder(this@MainActivity)
                        .setMessage("${monthName(ym)} menüsü silinsin mi?")
                        .setPositiveButton("Sil") { _, _ ->
                            MenuStore.removeMonth(this@MainActivity, ym)
                            refresh()
                        }
                        .setNegativeButton("Vazgeç", null)
                        .show()
                }
            })
            monthsBox.addView(row)
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != PICK || resultCode != RESULT_OK) return
        val uri = data?.data ?: return
        Toast.makeText(this, "Menü okunuyor...", Toast.LENGTH_SHORT).show()
        Thread {
            val result = try {
                contentResolver.openInputStream(uri)?.use { MenuParser.parse(it) } ?: emptyMap()
            } catch (e: Exception) {
                null
            }
            runOnUiThread {
                if (result == null) {
                    Toast.makeText(this, "Dosya okunamadı. .xlsx dosyası seçtiğinden emin ol.", Toast.LENGTH_LONG).show()
                } else if (result.isEmpty()) {
                    Toast.makeText(this, "Dosyada menü bulunamadı. Format aynı olmalı.", Toast.LENGTH_LONG).show()
                } else {
                    MenuStore.merge(this, result)
                    Scheduler.scheduleAll(this)
                    refresh()
                    Toast.makeText(this, "${result.size} günlük menü yüklendi.", Toast.LENGTH_LONG).show()
                }
            }
        }.start()
    }
}
