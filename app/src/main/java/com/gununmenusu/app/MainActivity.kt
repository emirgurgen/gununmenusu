package com.gununmenusu.app

import android.Manifest
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.Toast
import java.time.LocalDate
import java.time.YearMonth

class MainActivity : BaseActivity() {
    private lateinit var monthsBox: LinearLayout
    private lateinit var updateBox: LinearLayout
    private val PICK = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Notifier.ensureChannel(this)
        setContentView(buildUi())
        Scheduler.scheduleAll(this)
        WidgetUpdater.updateAll(this)
        WidgetUpdater.scheduleMidnight(this)
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 2)
        }
    }

    override fun onResume() {
        super.onResume()
        if (::monthsBox.isInitialized) refresh()
        checkUpdates()
    }

    /**
     * Güncelleme kontrolü: ağa en fazla 6 saatte bir çıkılır, aradaki açılışlarda kayıtlı bilgi kullanılır.
     * Yeni sürüm için "güncelleme var" penceresi yalnızca bir kere gösterilir.
     */
    private fun checkUpdates() {
        Updater.schedule(this)
        val now = System.currentTimeMillis()
        if (now - Prefs.lastCheck(this) > 6L * 60 * 60 * 1000) {
            Thread {
                Updater.refresh(applicationContext)
                runOnUiThread { afterUpdateCheck() }
            }.start()
        } else {
            afterUpdateCheck()
        }
    }

    private fun afterUpdateCheck() {
        if (isFinishing || isDestroyed) return
        renderUpdate()
        val v = Updater.available(this) ?: return
        if (Prefs.dialogVersion(this) == v) return
        Prefs.setDialogVersion(this, v)
        Prefs.setNotifiedVersion(this, v) // pencereyi gördü, ayrıca bildirim gelmesin
        Updater.showDialog(this)
    }

    private fun renderUpdate() {
        updateBox.removeAllViews()
        val v = Updater.available(this) ?: return
        updateBox.addView(
            tile(this, "\u2B07\uFE0F", getString(R.string.upd_button_title, v), getString(R.string.upd_button_sub), UiColors.BLUE) {
                openUrl(Updater.downloadUrl(this))
            }
        )
    }

    private fun buildUi(): LinearLayout {
        val root = pageRoot(this)
        val loc = LocaleHelper.locale(this)

        val gear = tv(this, "\u2699\uFE0E", 30f, Color.WHITE, false)
        gear.setPadding(dp(10), 0, dp(4), 0)
        gear.setOnClickListener { startActivity(Intent(this, SettingsActivity::class.java)) }
        val today = LocalDate.now()
        root.addView(headerBar(this, getString(R.string.app_name), fmtDay(loc, today) + " " + today.year, null, gear))

        val content = contentBox(this)
        updateBox = LinearLayout(this)
        updateBox.orientation = LinearLayout.VERTICAL
        content.addView(updateBox)
        content.addView(
            tile(this, "\uD83D\uDCC5", getString(R.string.tile_monthly), getString(R.string.tile_monthly_sub), UiColors.GREEN) {
                startActivity(Intent(this, MonthlyActivity::class.java))
            }
        )
        content.addView(
            tile(this, "\uD83D\uDCE4", getString(R.string.tile_upload), getString(R.string.tile_upload_sub), UiColors.INDIGO) {
                val i = Intent(Intent.ACTION_OPEN_DOCUMENT)
                i.addCategory(Intent.CATEGORY_OPENABLE)
                i.type = "*/*"
                i.putExtra(
                    Intent.EXTRA_MIME_TYPES,
                    arrayOf(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                        "application/vnd.oasis.opendocument.spreadsheet",
                        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                        "application/vnd.ms-excel",
                        "text/csv",
                        "text/comma-separated-values",
                        "text/tab-separated-values",
                        "text/plain",
                        "application/octet-stream"
                    )
                )
                startActivityForResult(i, PICK)
            }
        )

        content.addView(
            tile(this, "\uD83D\uDD0D", getString(R.string.tile_filters), getString(R.string.tile_filters_sub), UiColors.ACCENT) {
                startActivity(Intent(this, FilterActivity::class.java))
            }
        )

        content.addView(sectionHeader(this, getString(R.string.loaded_menus)))
        monthsBox = LinearLayout(this)
        monthsBox.orientation = LinearLayout.VERTICAL
        content.addView(monthsBox)

        val about = tv(this, getString(R.string.main_footer, Updater.currentVersion(this)), 12f, UiColors.SUBTEXT, false)
        about.gravity = Gravity.CENTER
        about.layoutParams = LinearLayout.LayoutParams(MATCH, WRAP)
        about.setPadding(0, dp(22), 0, dp(6))
        about.setOnClickListener { startActivity(Intent(this, AboutActivity::class.java)) }
        content.addView(about)

        val privacy = tv(this, getString(R.string.about_privacy), 12f, UiColors.ACCENT_TEXT, true)
        privacy.gravity = Gravity.CENTER
        privacy.layoutParams = LinearLayout.LayoutParams(MATCH, WRAP)
        privacy.setPadding(0, dp(6), 0, dp(6))
        privacy.setOnClickListener { startActivity(Intent(this, PrivacyActivity::class.java)) }
        content.addView(privacy)

        root.addView(scrollWith(this, content))
        return root
    }

    private fun refresh() {
        val loc = LocaleHelper.locale(this)
        monthsBox.removeAllViews()
        val months = MenuStore.months(this)
        if (months.isEmpty()) {
            monthsBox.addView(tv(this, getString(R.string.none_loaded), 14f, UiColors.SUBTEXT, false))
            return
        }
        for ((ym, count) in months) {
            val card = cardView(this)
            card.orientation = LinearLayout.HORIZONTAL
            card.gravity = Gravity.CENTER_VERTICAL

            val info = LinearLayout(this)
            info.orientation = LinearLayout.VERTICAL
            info.layoutParams = LinearLayout.LayoutParams(0, WRAP, 1f)
            info.addView(tv(this, fmtMonth(loc, ym), 17f, UiColors.TEXT, true))
            info.addView(tv(this, getString(R.string.days_count, count), 13f, UiColors.SUBTEXT, false))
            card.addView(info)

            val del = tv(this, getString(R.string.delete), 15f, UiColors.RED, true)
            del.setPadding(dp(14), dp(8), dp(4), dp(8))
            del.setOnClickListener { confirmDelete(ym) }
            card.addView(del)
            monthsBox.addView(card)
        }
    }

    private fun confirmDelete(ym: YearMonth) {
        val name = fmtMonth(LocaleHelper.locale(this), ym)
        AlertDialog.Builder(this, dialogTheme())
            .setMessage(getString(R.string.delete_confirm, name))
            .setPositiveButton(R.string.delete) { _, _ ->
                MenuStore.removeMonth(this, ym)
                WidgetUpdater.updateAll(this)
                refresh()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun displayName(uri: android.net.Uri): String? {
        return try {
            contentResolver.query(uri, null, null, null, null)?.use { c ->
                val i = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (i >= 0 && c.moveToFirst()) c.getString(i) else null
            }
        } catch (e: Exception) {
            null
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != PICK || resultCode != RESULT_OK) return
        val uri = data?.data ?: return
        Toast.makeText(this, R.string.reading, Toast.LENGTH_SHORT).show()
        val fileName = displayName(uri)
        Thread {
            var kind: String? = null
            var parsed: Map<LocalDate, DayMenu>? = null
            try {
                val bytes = contentResolver.openInputStream(uri)?.use { it.readBytes() }
                if (bytes != null) parsed = MenuParser.parse(bytes, fileName)
            } catch (e: UnsupportedFormat) {
                kind = e.kind
            } catch (e: Exception) {
            }
            val result = parsed
            val k = kind
            runOnUiThread {
                if (k != null) {
                    val msg = when (k) {
                        "xls" -> R.string.err_xls
                        "pdf" -> R.string.err_pdf
                        else -> R.string.err_format
                    }
                    Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
                } else if (result == null) {
                    Toast.makeText(this, R.string.err_read, Toast.LENGTH_LONG).show()
                } else if (result.isEmpty()) {
                    Toast.makeText(this, R.string.err_no_menu, Toast.LENGTH_LONG).show()
                } else {
                    MenuStore.merge(this, result)
                    Scheduler.scheduleAll(this)
                    WidgetUpdater.updateAll(this)
                    refresh()
                    Toast.makeText(this, getString(R.string.loaded_ok, result.size), Toast.LENGTH_LONG).show()
                }
            }
        }.start()
    }
}
