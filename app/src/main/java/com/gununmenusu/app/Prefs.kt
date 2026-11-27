package com.gununmenusu.app

import android.content.Context

object Meals {
    val ALL = listOf("s", "o", "a")
    fun name(m: String) = when (m) {
        "s" -> "Sabah"
        "o" -> "Öğle"
        else -> "Akşam"
    }
    fun index(m: String) = ALL.indexOf(m)
}

object Prefs {
    private fun sp(c: Context) = c.getSharedPreferences("ayarlar", Context.MODE_PRIVATE)

    fun enabled(c: Context, m: String) = sp(c).getBoolean("en_$m", true)
    fun setEnabled(c: Context, m: String, v: Boolean) = sp(c).edit().putBoolean("en_$m", v).apply()

    /** Gün içindeki dakika (örn. 450 = 07:30) */
    fun time(c: Context, m: String): Int = sp(c).getInt(
        "t_$m",
        when (m) {
            "s" -> 7 * 60 + 30
            "o" -> 12 * 60
            else -> 18 * 60
        }
    )
    fun setTime(c: Context, m: String, minutes: Int) = sp(c).edit().putInt("t_$m", minutes).apply()

    fun weekend(c: Context) = sp(c).getBoolean("weekend", true)
    fun setWeekend(c: Context, v: Boolean) = sp(c).edit().putBoolean("weekend", v).apply()

    fun warnedMonth(c: Context): String = sp(c).getString("warned_ym", "") ?: ""
    fun setWarnedMonth(c: Context, v: String) = sp(c).edit().putString("warned_ym", v).apply()

    fun introShown(c: Context) = sp(c).getBoolean("intro_shown", false)
    fun setIntroShown(c: Context) = sp(c).edit().putBoolean("intro_shown", true).apply()
}
