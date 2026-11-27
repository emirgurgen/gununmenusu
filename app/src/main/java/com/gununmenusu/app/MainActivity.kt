package com.gununmenusu.app

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import java.time.LocalDate

class MainActivity : Activity() {
    private lateinit var monthsBox: LinearLayout
    private val PICK = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Notifier.ensureChannel(this)
        setContentView(buildUi())
        Scheduler.scheduleAll(this)
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 2)
        } else {
            maybeShowIntro()
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        maybeShowIntro()
    }

    override fun onResume() {
        super.onResume()
        if (::monthsBox.isInitialized) refresh()
    }

    private fun maybeShowIntro() {
        if (Prefs.introShown(this)) return
        Prefs.setIntroShown(this)
        AlertDialog.Builder(this)
            .setTitle("En iyi deneyim için")
            .setMessage("Bildirimlerin zamanında gelmesi için pil optimizasyonunu kapatın. Bu zorunlu değildir, istediğinizde Ayarlar'dan da yapabilirsiniz.")
            .setPositiveButton("Ayarları aç") { _, _ -> openBatterySettings() }
            .setNegativeButton("Şimdi değil", null)
            .show()
    }

    private fun buildUi(): LinearLayout {
        val root = pageRoot(this)

        val gear = tv(this, "\u2699\uFE0E", 30f, Color.WHITE, false)
        gear.setPadding(dp(10), 0, dp(4), 0)
        gear.setOnClickListener { startActivity(Intent(this, SettingsActivity::class.java)) }
        val today = LocalDate.now()
        root.addView(headerBar(this, "Günün Menüsü", trDay(today) + " " + today.year, null, gear))

        val content = contentBox(this)
        content.addView(tile(this, "\uD83D\uDCC5", "Aylık Menü", "Ay ay menüye göz at", UiColors.GREEN) {
            startActivity(Intent(this, MonthlyActivity::class.java))
        })
        content.addView(tile(this, "\uD83D\uDCE4", "Menü Yükle", "Yeni ayın .xlsx dosyasını ekle", UiColors.INDIGO) {
            val i = Intent(Intent.ACTION_OPEN_DOCUMENT)
            i.addCategory(Intent.CATEGORY_OPENABLE)
            i.type = "*/*"
            i.putExtra(
                Intent.EXTRA_MIME_TYPES,
                arrayOf(
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                    "application/octet-stream"
                )
            )
            startActivityForResult(i, PICK)
        })

        val head = tv(this, "Yüklü menüler", 17f, UiColors.ORANGE_DARK, true)
        head.setPadding(dp(4), dp(8), 0, dp(10))
        content.addView(head)
        monthsBox = LinearLayout(this)
        monthsBox.orientation = LinearLayout.VERTICAL
        content.addView(monthsBox)

        root.addView(scrollWith(this, content))
        return root
    }

    private fun refresh() {
        monthsBox.removeAllViews()
        val months = MenuStore.months(this)
        if (months.isEmpty()) {
            monthsBox.addView(tv(this, "Henüz menü yüklenmedi.", 14f, UiColors.GRAY, false))
            return
        }
        for ((ym, count) in months) {
            val card = cardView(this)
            card.orientation = LinearLayout.HORIZONTAL
            card.gravity = Gravity.CENTER_VERTICAL

            val info = LinearLayout(this)
            info.orientation = LinearLayout.VERTICAL
            info.layoutParams = LinearLayout.LayoutParams(0, WRAP, 1f)
            info.addView(tv(this, trMonth(ym), 17f, UiColors.DARK, true))
            info.addView(tv(this, count.toString() + " günlük menü", 13f, UiColors.GRAY, false))
            card.addView(info)

            val del = tv(this, "Sil", 15f, UiColors.RED, true)
            del.setPadding(dp(14), dp(8), dp(4), dp(8))
            del.setOnClickListener {
                AlertDialog.Builder(this)
                    .setMessage(trMonth(ym) + " menüsü silinsin mi?")
                    .setPositiveButton("Sil") { _, _ ->
                        MenuStore.removeMonth(this, ym)
                        refresh()
                    }
                    .setNegativeButton("Vazgeç", null)
                    .show()
            }
            card.addView(del)
            monthsBox.addView(card)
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
                    Toast.makeText(this, result.size.toString() + " günlük menü yüklendi.", Toast.LENGTH_LONG).show()
                }
            }
        }.start()
    }
}
