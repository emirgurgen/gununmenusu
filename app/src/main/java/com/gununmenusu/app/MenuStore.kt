package com.gununmenusu.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.time.LocalDate
import java.time.YearMonth

object MenuStore {
    private const val FILE = "menu.json"

    private fun arr(o: JSONObject, k: String): List<String> {
        val a = o.optJSONArray(k) ?: return emptyList()
        return (0 until a.length()).map { a.getString(it) }
    }

    fun load(ctx: Context): Map<LocalDate, DayMenu> {
        val f = File(ctx.filesDir, FILE)
        if (!f.exists()) return emptyMap()
        return try {
            val o = JSONObject(f.readText())
            val m = HashMap<LocalDate, DayMenu>()
            for (k in o.keys()) {
                val d = o.getJSONObject(k)
                m[LocalDate.parse(k)] = DayMenu(arr(d, "s"), arr(d, "o"), arr(d, "a"))
            }
            m
        } catch (e: Exception) {
            emptyMap()
        }
    }

    private fun save(ctx: Context, m: Map<LocalDate, DayMenu>) {
        val o = JSONObject()
        for ((d, menu) in m) {
            val j = JSONObject()
            j.put("s", JSONArray(menu.s))
            j.put("o", JSONArray(menu.o))
            j.put("a", JSONArray(menu.a))
            o.put(d.toString(), j)
        }
        File(ctx.filesDir, FILE).writeText(o.toString())
    }

    /** Yeni menüyü mevcutlara ekler (aynı tarih varsa üzerine yazar). */
    fun merge(ctx: Context, incoming: Map<LocalDate, DayMenu>) {
        val m = HashMap(load(ctx))
        m.putAll(incoming)
        save(ctx, m)
    }

    fun removeMonth(ctx: Context, ym: YearMonth) {
        val m = load(ctx).filterKeys { YearMonth.from(it) != ym }
        save(ctx, m)
    }

    fun months(ctx: Context): Map<YearMonth, Int> =
        load(ctx).keys.groupingBy { YearMonth.from(it) }.eachCount().toSortedMap()
}
