package com.gununmenusu.app

import java.time.LocalDate
import java.util.Locale

object Text {
    private const val TR_CHARS = "ğüşıöçĞÜŞİÖÇ"

    fun hasTurkish(s: String): Boolean = s.any { TR_CHARS.indexOf(it) >= 0 }

    /** Türkçe harfleri ASCII'ye çevirip büyük harfe dönüştürür (karşılaştırma için). */
    fun fold(s: String): String {
        val sb = StringBuilder()
        for (ch in s) {
            sb.append(
                when (ch) {
                    'ö', 'Ö' -> 'O'
                    'ğ', 'Ğ' -> 'G'
                    'ş', 'Ş' -> 'S'
                    'ı', 'İ' -> 'I'
                    'ü', 'Ü' -> 'U'
                    'ç', 'Ç' -> 'C'
                    else -> ch.uppercaseChar()
                }
            )
        }
        return sb.toString()
    }

    private val MEAL_KEYS: List<Pair<String, List<String>>> = listOf(
        "s" to listOf("SABAH", "KAHVALTI", "BREAKFAST", "MORNING"),
        "o" to listOf("OGLE", "LUNCH", "NOON"),
        "a" to listOf("AKSAM", "DINNER", "SUPPER", "EVENING")
    )

    /** Hücre bir öğün başlığıysa ("s", "o" veya "a"), değilse null. */
    fun mealOf(raw: String): String? {
        val f = fold(raw).trim().trimEnd(':', '-', '.', ' ')
        if (f.isEmpty() || f.length > 24) return null
        for ((meal, keys) in MEAL_KEYS) {
            for (k in keys) if (f.startsWith(k)) return meal
        }
        return null
    }

    /** "TAVUK SUYU ÇORBA" -> "Tavuk Suyu Çorba" */
    fun pretty(s: String, turkish: Boolean): String {
        val loc = if (turkish) Locale("tr", "TR") else Locale.ROOT
        val sb = StringBuilder()
        var up = true
        for (ch in s.trim().replace(Regex("\\s+"), " ")) {
            if (ch == '\'' || ch == '\u2019') {
                sb.append(ch)
            } else if (ch.isLetter()) {
                sb.append(if (up) ch.toString().uppercase(loc) else ch.toString().lowercase(loc))
                up = false
            } else {
                sb.append(ch)
                up = true
            }
        }
        return sb.toString()
    }
}

object TextDates {
    private val iso = Regex("^(\\d{4})-(\\d{1,2})-(\\d{1,2})")
    private val numeric = Regex("^(\\d{1,2})[./-](\\d{1,2})[./-](\\d{2,4})")
    private val dayMonth = Regex("^(\\d{1,2})[./](\\d{1,2})\\.?$")
    private val named = Regex("^(\\d{1,2})(?:st|nd|rd|th)?\\.?\\s+(\\p{L}+)\\.?(?:,?\\s+(\\d{4}))?")

    private val months: Map<String, Int> = buildMap {
        val names = listOf(
            listOf("OCAK", "JANUARY"), listOf("SUBAT", "FEBRUARY"), listOf("MART", "MARCH"),
            listOf("NISAN", "APRIL"), listOf("MAYIS", "MAY"), listOf("HAZIRAN", "JUNE"),
            listOf("TEMMUZ", "JULY"), listOf("AGUSTOS", "AUGUST"), listOf("EYLUL", "SEPTEMBER"),
            listOf("EKIM", "OCTOBER"), listOf("KASIM", "NOVEMBER"), listOf("ARALIK", "DECEMBER")
        )
        for ((i, pair) in names.withIndex()) {
            for (n in pair) {
                put(n, i + 1)
                put(n.take(3), i + 1)
            }
        }
    }

    private fun monthOf(word: String): Int? = months[Text.fold(word)]

    /** Metin biçimindeki tarihleri tanır (27.11.2026, 2026-11-27, 27 Kasım, 27 November 2026 ...). */
    fun parse(raw: String, hintYear: Int): LocalDate? {
        val s = raw.trim()
        if (s.isEmpty() || s.length > 40 || !s.any { it.isDigit() }) return null
        try {
            val m1 = iso.find(s)
            if (m1 != null) {
                return LocalDate.of(m1.groupValues[1].toInt(), m1.groupValues[2].toInt(), m1.groupValues[3].toInt())
            }
            val m2 = numeric.find(s)
            if (m2 != null) {
                val a = m2.groupValues[1].toInt()
                val b = m2.groupValues[2].toInt()
                var y = m2.groupValues[3].toInt()
                if (y < 100) y += 2000
                var day = a
                var mon = b
                if (b > 12 && a <= 12) {
                    day = b
                    mon = a
                }
                return LocalDate.of(y, mon, day)
            }
            val m3 = dayMonth.find(s)
            if (m3 != null) {
                return LocalDate.of(hintYear, m3.groupValues[2].toInt(), m3.groupValues[1].toInt())
            }
            val m4 = named.find(s)
            if (m4 != null) {
                val mon = monthOf(m4.groupValues[2]) ?: return null
                val y = m4.groupValues[3].toIntOrNull() ?: hintYear
                return LocalDate.of(y, mon, m4.groupValues[1].toInt())
            }
        } catch (e: Exception) {
            return null
        }
        return null
    }
}
