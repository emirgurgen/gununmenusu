package com.gununmenusu.app

import android.content.Context
import java.security.MessageDigest

object DessertStore {
    private fun sp(c: Context) = c.getSharedPreferences("ayarlar", Context.MODE_PRIVATE)

    // Açık kaynak kodda PIN'in düz metin görünmemesi için tuzlanmış (salted) SHA-256 özeti saklanır
    private const val PIN_SALT = "GununMenusu_Secret_Salt_v1#"
    private const val PIN_HASH = "e7908f90c3f63a84f3620778f90f452d265a6e4c0631954621116c218377c97a"

    const val DEFAULT_KEYWORDS = "sütlaç, puding, baklava, kazandibi, revani, şekerpare, kadayıf, helva, aşure, kek, brownie, profiterol, trileçe, tiramisu, güllaç, muhallebi, keşkül, supangle, tulumba, lokma, künefe, irmik, ekler, waffle, dondurma, komposto, hoşaf"
    const val DEFAULT_EXCLUDES = ""

    fun isUnlocked(c: Context): Boolean = sp(c).getBoolean("dessert_unlocked", false)
    fun setUnlocked(c: Context, v: Boolean) = sp(c).edit().putBoolean("dessert_unlocked", v).apply()

    fun verifyPin(rawPin: String): Boolean {
        val clean = rawPin.trim()
        if (clean.isEmpty()) return false
        val bytes = MessageDigest.getInstance("SHA-256")
            .digest((PIN_SALT + clean).toByteArray(Charsets.UTF_8))
        val hex = bytes.joinToString("") { "%02x".format(it) }
        return hex == PIN_HASH
    }

    fun enabled(c: Context): Boolean = sp(c).getBoolean("dessert_on", false)
    fun setEnabled(c: Context, v: Boolean) = sp(c).edit().putBoolean("dessert_on", v).apply()

    fun keywords(c: Context): String = sp(c).getString("dessert_keys", DEFAULT_KEYWORDS) ?: DEFAULT_KEYWORDS
    fun setKeywords(c: Context, v: String) = sp(c).edit().putString("dessert_keys", v.trim()).apply()

    fun excludes(c: Context): String = sp(c).getString("dessert_excl", DEFAULT_EXCLUDES) ?: DEFAULT_EXCLUDES
    fun setExcludes(c: Context, v: String) = sp(c).edit().putString("dessert_excl", v.trim()).apply()

    fun customMsg(c: Context): String = sp(c).getString("dessert_msg", "") ?: ""
    fun setCustomMsg(c: Context, v: String) = sp(c).edit().putString("dessert_msg", v.trim()).apply()
}

object DessertAnalyzer {
    private fun norm(s: String): String =
        Text.fold(s).replace(Regex("[^A-Z0-9\\s]"), " ").replace(Regex("\\s+"), " ").trim()

    private fun tokenize(normStr: String): List<String> =
        if (normStr.isEmpty()) emptyList() else normStr.split(" ")

    private fun parseList(raw: String): List<String> =
        raw.split(',', ';', '\n').map { norm(it) }.filter { it.isNotEmpty() }

    /**
     * Yalnızca öğle yemeği listesinin en son satırına bakar.
     * Tatlı tespit edilirse o satırın metnini döner; tespit edilmezse null döner.
     */
    fun detectLunchDessert(ctx: Context, lunchItems: List<String>): String? {
        if (lunchItems.isEmpty()) return null
        val lastLine = lunchItems.last().trim()
        if (lastLine.isEmpty()) return null

        val normLine = norm(lastLine)
        if (normLine.isEmpty()) return null

        // 3. Hariç tutulanlar kontrolü (ifade satırda geçiyorsa tatlı sayılmaz)
        val excludes = parseList(DessertStore.excludes(ctx))
        for (ex in excludes) {
            if (normLine.contains(ex)) return null
        }

        // 1. Otomatik liste: içinde "tatlı" veya "pasta" geçenler (büyük/küçük harf ve Türkçe karakter duyarsız)
        if (normLine.contains("TATLI") || normLine.contains("PASTA")) {
            return lastLine
        }

        // 2. Düzenlenebilir liste: tam kelime veya tam kelime grubu eşleşmesi ("kek", "kekik" ile eşleşmez)
        val lineTokens = tokenize(normLine)
        val keywords = parseList(DessertStore.keywords(ctx))
        for (kw in keywords) {
            val kwTokens = tokenize(kw)
            if (kwTokens.isEmpty()) continue
            if (kwTokens.size == 1) {
                if (lineTokens.contains(kwTokens[0])) return lastLine
            } else {
                for (i in 0..(lineTokens.size - kwTokens.size)) {
                    var ok = true
                    for (j in kwTokens.indices) {
                        if (lineTokens[i + j] != kwTokens[j]) {
                            ok = false
                            break
                        }
                    }
                    if (ok) return lastLine
                }
            }
        }

        return null
    }
}
