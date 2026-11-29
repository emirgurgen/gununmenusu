package com.gununmenusu.app

import android.app.Activity
import android.content.Context
import android.content.res.Configuration
import android.graphics.drawable.ColorDrawable
import android.os.Bundle

/** Tema ve dil değişimlerini tüm ekranlarda uygulayan temel sınıf. */
abstract class BaseActivity : Activity() {
    private var uiKey = ""

    private fun key(): String =
        Prefs.theme(this) + "|" + Prefs.lang(this) + "|" +
            (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK)

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        UiColors.dark = Prefs.isDark(this)
        super.onCreate(savedInstanceState)
        uiKey = key()
        window.setBackgroundDrawable(ColorDrawable(UiColors.BG))
    }

    override fun onResume() {
        super.onResume()
        if (key() != uiKey) recreate()
    }
}
