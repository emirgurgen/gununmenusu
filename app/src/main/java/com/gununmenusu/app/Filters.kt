package com.gununmenusu.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * Öğle yemeği filtresi.
 * [keys]: virgülle ayrılmış yemek adları, [mode]: "only" (sadece olduğunda bildir) veya "extra" (ek bildirim),
 * [msg]: kullanıcının yazdığı bildirim mesajı (boşsa varsayılan mesaj kullanılır).
 */
data class FilterRule(val id: Long, val keys: String, val mode: String, val msg: String, val enabled: Boolean)

object FilterStore {
    private fun sp(c: Context) = c.getSharedPreferences("ayarlar", Context.MODE_PRIVATE)

    fun masterOn(c: Context): Boolean = sp(c).getBoolean("filters_on", true)
    fun setMasterOn(c: Context, v: Boolean) = sp(c).edit().putBoolean("filters_on", v).apply()

    fun load(c: Context): List<FilterRule> {
        val s = sp(c).getString("filters", null) ?: return emptyList()
        return try {
            val a = JSONArray(s)
            (0 until a.length()).map { i ->
                val o = a.getJSONObject(i)
                FilterRule(
                    o.getLong("id"),
                    o.getString("keys"),
                    o.optString("mode", "extra"),
                    o.optString("msg", ""),
                    o.optBoolean("enabled", true)
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun save(c: Context, list: List<FilterRule>) {
        val a = JSONArray()
        for (r in list) {
            val o = JSONObject()
            o.put("id", r.id)
            o.put("keys", r.keys)
            o.put("mode", r.mode)
            o.put("msg", r.msg)
            o.put("enabled", r.enabled)
            a.put(o)
        }
        sp(c).edit().putString("filters", a.toString()).apply()
    }
}

object FilterEngine {
    private fun norm(s: String): String = Text.fold(s).replace(Regex("\\s+"), " ").trim()

    /**
     * Menüdeki yemeklerden filtreyle eşleşenleri döndürür.
     * Büyük/küçük harf ve Türkçe karakter farkı yok sayılır, yemek adının bir parçası yeterlidir.
     */
    fun matches(rule: FilterRule, items: List<String>): List<String> {
        val keys = rule.keys.split(',', ';', '\n').map { norm(it) }.filter { it.isNotEmpty() }
        if (keys.isEmpty()) return emptyList()
        return items.filter { item ->
            val f = norm(item)
            keys.any { f.contains(it) }
        }
    }
}
