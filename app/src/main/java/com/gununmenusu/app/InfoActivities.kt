package com.gununmenusu.app

import android.app.AlertDialog
import android.content.DialogInterface
import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.WindowManager
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

private fun centered(t: TextView): TextView {
    t.gravity = Gravity.CENTER
    t.layoutParams = LinearLayout.LayoutParams(MATCH, WRAP)
    return t
}

/** Güvenlik açıklaması kartı (Hakkında ve Gizlilik ekranlarında ortak). */
private fun safeCard(act: BaseActivity): LinearLayout {
    val card = cardView(act)
    card.background = rounded(act, UiColors.TODAY, 16)
    card.addView(tv(act, "\u2705 " + act.getString(R.string.about_safe_title), 17f, UiColors.TEXT, true))
    val body = tv(act, act.getString(R.string.about_safe_text), 14f, UiColors.TEXT, false)
    body.setPadding(0, act.dp(6), 0, 0)
    body.setLineSpacing(0f, 1.15f)
    card.addView(body)
    return card
}

class AboutActivity : BaseActivity() {
    private var tapCount = 0
    private var lastTapMs = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = pageRoot(this)
        root.addView(headerBar(this, getString(R.string.about_title), null, backButton(this), null))
        val content = contentBox(this)

        val logo = ImageView(this)
        logo.setImageResource(R.drawable.ic_launcher_logo)
        val lp = LinearLayout.LayoutParams(dp(96), dp(96))
        lp.gravity = Gravity.CENTER_HORIZONTAL
        lp.setMargins(0, dp(4), 0, dp(10))
        logo.layoutParams = lp
        content.addView(logo)

        content.addView(centered(tv(this, getString(R.string.app_name), 24f, UiColors.TEXT, true)))
        val ver = centered(tv(this, getString(R.string.about_version, Updater.currentVersion(this)), 14f, UiColors.SUBTEXT, false))
        ver.setPadding(0, dp(2), 0, dp(16))
        ver.isClickable = true
        ver.setOnClickListener { onVersionTap() }
        content.addView(ver)

        val dev = cardView(this)
        dev.addView(tv(this, getString(R.string.about_dev_title), 13f, UiColors.SUBTEXT, true))
        val name = tv(this, getString(R.string.about_dev), 20f, UiColors.TEXT, true)
        name.setPadding(0, dp(2), 0, dp(6))
        dev.addView(name)
        dev.addView(tv(this, getString(R.string.about_made), 14f, UiColors.TEXT, false))
        content.addView(dev)

        val desc = cardView(this)
        val d = tv(this, getString(R.string.about_desc), 14f, UiColors.TEXT, false)
        d.setLineSpacing(0f, 1.15f)
        desc.addView(d)
        content.addView(desc)

        content.addView(safeCard(this))

        content.addView(rowCard(this, getString(R.string.about_privacy), null) {
            startActivity(Intent(this, PrivacyActivity::class.java))
        })
        content.addView(rowCard(this, getString(R.string.about_website), null) { openUrl(Updater.SITE) })
        content.addView(rowCard(this, getString(R.string.about_github), null) { openUrl(Updater.REPO_URL) })
        content.addView(rowCard(this, getString(R.string.about_report), null) { openUrl(Updater.ISSUES_URL) })

        val c = centered(tv(this, getString(R.string.about_copyright), 12f, UiColors.SUBTEXT, false))
        c.setPadding(0, dp(12), 0, 0)
        content.addView(c)

        root.addView(scrollWith(this, content))
        setContentView(root)
    }

    private fun onVersionTap() {
        val now = System.currentTimeMillis()
        if (now - lastTapMs > 1500L) {
            tapCount = 0
        }
        lastTapMs = now
        tapCount++
        if (tapCount >= 7) {
            tapCount = 0
            openSecretDessertScreen()
        }
    }

    private fun openSecretDessertScreen() {
        val isSetup = !DessertStore.hasPin(this)
        val box = LinearLayout(this)
        box.orientation = LinearLayout.VERTICAL
        box.setPadding(dp(20), dp(12), dp(20), dp(4))

        val input = EditText(this)
        input.hint = getString(R.string.dessert_pin_hint)
        input.inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
        input.setTextColor(UiColors.TEXT)
        box.addView(input)

        val dlg = AlertDialog.Builder(this, dialogTheme())
            .setTitle(if (isSetup) R.string.dessert_pin_setup_title else R.string.dessert_pin_enter_title)
            .setMessage(if (isSetup) R.string.dessert_pin_setup_msg else R.string.dessert_pin_enter_msg)
            .setView(box)
            .setPositiveButton(R.string.filter_save, null)
            .setNegativeButton(R.string.cancel, null)
            .create()
        dlg.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE)
        dlg.setOnShowListener {
            dlg.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener {
                val entered = input.text.toString().trim()
                if (isSetup) {
                    if (entered.length < 4) {
                        Toast.makeText(this, R.string.dessert_pin_err_short, Toast.LENGTH_SHORT).show()
                        return@setOnClickListener
                    }
                    DessertStore.setPin(this, entered)
                    dlg.dismiss()
                    startActivity(Intent(this, DessertActivity::class.java))
                } else {
                    if (entered == DessertStore.pin(this)) {
                        dlg.dismiss()
                        startActivity(Intent(this, DessertActivity::class.java))
                    } else {
                        Toast.makeText(this, R.string.dessert_pin_err_wrong, Toast.LENGTH_SHORT).show()
                        input.setText("")
                    }
                }
            }
        }
        dlg.show()
        input.requestFocus()
    }
}

class PrivacyActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = pageRoot(this)
        root.addView(headerBar(this, getString(R.string.about_privacy), null, backButton(this), null))
        val content = contentBox(this)

        content.addView(safeCard(this))

        val date = tv(this, getString(R.string.priv_updated), 12f, UiColors.SUBTEXT, false)
        date.setPadding(dp(4), dp(4), 0, dp(8))
        content.addView(date)

        val intro = tv(this, getString(R.string.priv_intro), 14f, UiColors.TEXT, false)
        intro.setPadding(dp(4), 0, dp(4), dp(4))
        intro.setLineSpacing(0f, 1.15f)
        content.addView(intro)

        val parts = listOf(
            R.string.priv_h1 to R.string.priv_p1,
            R.string.priv_h2 to R.string.priv_p2,
            R.string.priv_h3 to R.string.priv_p3,
            R.string.priv_h4 to R.string.priv_p4,
            R.string.priv_h5 to R.string.priv_p5,
            R.string.priv_h6 to R.string.priv_p6,
            R.string.priv_h7 to R.string.priv_p7,
            R.string.priv_h8 to R.string.priv_p8
        )
        for ((h, p) in parts) {
            content.addView(sectionHeader(this, getString(h)))
            val body = tv(this, getString(p), 14f, UiColors.TEXT, false)
            body.setPadding(dp(4), 0, dp(4), 0)
            body.setLineSpacing(0f, 1.15f)
            content.addView(body)
        }

        val web = pillButton(this, getString(R.string.priv_web), UiColors.ACCENT) {
            openUrl(Updater.SITE + "gizlilik.html")
        }
        val wlp = LinearLayout.LayoutParams(MATCH, WRAP)
        wlp.setMargins(0, dp(20), 0, dp(10))
        web.layoutParams = wlp
        content.addView(web)

        root.addView(scrollWith(this, content))
        setContentView(root)
    }
}
