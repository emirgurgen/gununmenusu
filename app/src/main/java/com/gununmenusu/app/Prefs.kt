package com.gununmenusu.app

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

object Meals {
    val ALL = listOf("s", "o", "a")

    fun name(ctx: Context, m: String): String = ctx.getString(
        when (m) {
            "s" -> R.string.meal_s
            "o" -> R.string.meal_o
            else -> R.string.meal_a
        }
    )

    fun index(m: String) = ALL.indexOf(m)
}

object Prefs {
    private fun sp(c: Context) = c.getSharedPreferences("ayarlar", Context.MODE_PRIVATE)

    fun enabled(c: Context, m: String) = sp(c).getBoolean("en_$m", true)
    fun setEnabled(c: Context, m: String, v: Boolean) = sp(c).edit().putBoolean("en_$m", v).apply()

    private fun parse(s: String?): List<Int> =
        s?.split(",")?.mapNotNull { it.trim().toIntOrNull() }?.filter { it in 0..1439 } ?: emptyList()

    /** Varsayılan bildirim saati (gün içindeki dakika): sabah 07:00, öğle 10:00, akşam 18:00 */
    fun defaultTime(m: String): Int = when (m) {
        "s" -> 7 * 60
        "o" -> 10 * 60
        else -> 18 * 60
    }

    /** Bir öğün için tüm bildirim saatleri (dakika olarak, sıralı, en az bir tane). */
    fun times(c: Context, m: String): List<Int> {
        val l = parse(sp(c).getString("times_$m", null))
        return if (l.isEmpty()) listOf(defaultTime(m)) else l.distinct().sorted()
    }

    fun setTimes(c: Context, m: String, list: List<Int>) =
        sp(c).edit().putString("times_$m", list.distinct().sorted().joinToString(",")).apply()

    /** Şu an kurulu alarmların saatleri (eskileri iptal edebilmek için). */
    fun scheduled(c: Context, m: String): List<Int> = parse(sp(c).getString("sched_$m", null))
    fun setScheduled(c: Context, m: String, list: List<Int>) =
        sp(c).edit().putString("sched_$m", list.joinToString(",")).apply()

    fun weekend(c: Context) = sp(c).getBoolean("weekend", true)
    fun setWeekend(c: Context, v: Boolean) = sp(c).edit().putBoolean("weekend", v).apply()

    fun warnedMonth(c: Context): String = sp(c).getString("warned_ym", "") ?: ""
    fun setWarnedMonth(c: Context, v: String) = sp(c).edit().putString("warned_ym", v).apply()

    fun introShown(c: Context) = sp(c).getBoolean("intro_shown", false)
    fun setIntroShown(c: Context) = sp(c).edit().putBoolean("intro_shown", true).apply()

    // --- Güncelleme kontrolü ---
    fun lastCheck(c: Context): Long = sp(c).getLong("upd_last", 0L)
    fun setLastCheck(c: Context, v: Long) = sp(c).edit().putLong("upd_last", v).apply()
    fun updateVersion(c: Context): String = sp(c).getString("upd_ver", "") ?: ""
    fun updateNotes(c: Context): String = sp(c).getString("upd_notes", "") ?: ""
    fun updateUrl(c: Context): String = sp(c).getString("upd_url", "") ?: ""
    fun setUpdate(c: Context, v: String, notes: String, url: String) =
        sp(c).edit().putString("upd_ver", v).putString("upd_notes", notes).putString("upd_url", url).apply()
    fun clearUpdate(c: Context) =
        sp(c).edit().remove("upd_ver").remove("upd_notes").remove("upd_url").apply()
    /** Bildirimi gönderilmiş sürüm (aynı sürüm için bir kere bildirim). */
    fun notifiedVersion(c: Context): String = sp(c).getString("upd_notified", "") ?: ""
    fun setNotifiedVersion(c: Context, v: String) = sp(c).edit().putString("upd_notified", v).apply()
    /** Açılışta penceresi gösterilmiş sürüm (aynı sürüm için bir kere pencere). */
    fun dialogVersion(c: Context): String = sp(c).getString("upd_dialog", "") ?: ""
    fun setDialogVersion(c: Context, v: String) = sp(c).edit().putString("upd_dialog", v).apply()

    // --- Bir gün önceden "yarının kahvaltısı" hatırlatması ---
    fun eveEnabled(c: Context) = sp(c).getBoolean("eve_on", true)
    fun setEveEnabled(c: Context, v: Boolean) = sp(c).edit().putBoolean("eve_on", v).apply()
    /** Gün içindeki dakika. Varsayılan 20:00. */
    fun eveTime(c: Context): Int = sp(c).getInt("eve_time", 20 * 60)
    fun setEveTime(c: Context, v: Int) = sp(c).edit().putInt("eve_time", v).apply()

    /** "system", "light" veya "dark" */
    fun theme(c: Context): String = sp(c).getString("theme", "system") ?: "system"
    fun setTheme(c: Context, v: String) = sp(c).edit().putString("theme", v).apply()

    /** "tr" veya "en". Kayıtlı değer yoksa cihaz dili Türkçe ise tr, değilse en. */
    fun lang(c: Context): String {
        val s = sp(c).getString("lang", null)
        if (s != null) return s
        return if (Locale.getDefault().language == "tr") "tr" else "en"
    }
    fun setLang(c: Context, v: String) = sp(c).edit().putString("lang", v).apply()

    fun isDark(c: Context): Boolean = when (theme(c)) {
        "dark" -> true
        "light" -> false
        else -> (c.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
    }
}
