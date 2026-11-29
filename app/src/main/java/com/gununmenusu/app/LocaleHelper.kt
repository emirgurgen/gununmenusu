package com.gununmenusu.app

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

object LocaleHelper {
    fun locale(c: Context): Locale =
        if (Prefs.lang(c) == "tr") Locale("tr", "TR") else Locale.ENGLISH

    /** Uygulama içinde seçilen dile göre yerelleştirilmiş bir Context döndürür. */
    fun wrap(base: Context): Context {
        val cfg = Configuration(base.resources.configuration)
        cfg.setLocale(locale(base))
        return base.createConfigurationContext(cfg)
    }
}
