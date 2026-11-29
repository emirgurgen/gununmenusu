package com.gununmenusu.app

import java.time.LocalDate

/** Tablodaki bir hücre. Tarih hücreleriyse [date] doludur. */
class Cell(val text: String, val date: LocalDate?)

/** satır numarası -> (sütun numarası -> hücre). Numaralar 1'den başlar. */
typealias Grid = java.util.TreeMap<Int, HashMap<Int, Cell>>

private class RC(val col: Int, val text: String, val date: LocalDate?, val meal: String?)

/**
 * Esnek yerleşim çözümleyici. Desteklenen düzenler:
 *  1) Haftalık bloklar: bir tarih satırı, solda SABAH/ÖĞLE/AKŞAM başlıkları, altlarında yemekler.
 *  2) Günler satır, öğünler sütun: "Tarih | Sabah | Öğle | Akşam".
 *  3) Uzun liste: her satırda tarih, öğün ve yemekler ("2026-11-02; Öğle; Çorba; Pilav").
 *  4) Öğün bilgisi olmayan "Tarih | Menü" tabloları (yemekler öğle sayılır).
 */
object MenuLayout {

    private fun yearHint(grid: Grid): Int {
        val counts = HashMap<Int, Int>()
        for ((_, cells) in grid) for ((_, c) in cells) {
            val d = c.date
            if (d != null) counts[d.year] = (counts[d.year] ?: 0) + 1
        }
        if (counts.isEmpty()) {
            val re = Regex("\\b(20\\d{2})\\b")
            for ((_, cells) in grid) for ((_, c) in cells) {
                for (m in re.findAll(c.text)) {
                    val y = m.groupValues[1].toInt()
                    counts[y] = (counts[y] ?: 0) + 1
                }
            }
        }
        return counts.entries.maxByOrNull { it.value }?.key ?: LocalDate.now().year
    }

    fun interpret(grid: Grid): Map<LocalDate, DayMenu> {
        val hint = yearHint(grid)

        // 1) Hücreleri çöz: tarih mi, öğün başlığı mı, yemek mi?
        val rows = ArrayList<List<RC>>()
        var tr = false
        for ((_, cells) in grid) {
            val list = ArrayList<RC>()
            for (col in cells.keys.sorted()) {
                val c = cells[col] ?: continue
                val text = c.text.trim()
                val date = c.date ?: TextDates.parse(text, hint)
                if (text.isEmpty() && date == null) continue
                if (!tr && Text.hasTurkish(text)) tr = true
                val meal = if (date == null) Text.mealOf(text) else null
                list.add(RC(col, text, date, meal))
            }
            if (list.isNotEmpty()) rows.add(list)
        }
        val turkish = tr

        val acc = HashMap<String, HashMap<LocalDate, MutableList<String>>>()
        acc["s"] = HashMap()
        acc["o"] = HashMap()
        acc["a"] = HashMap()

        fun add(meal: String, d: LocalDate, text: String) {
            val target = acc[meal] ?: return
            for (line in text.split('\n')) {
                val t = line.trim()
                if (t.isEmpty()) continue
                target.getOrPut(d) { ArrayList() }.add(Text.pretty(t, turkish))
            }
        }

        fun addRow(row: List<RC>, cols: Map<Int, LocalDate>, meal: String) {
            for ((c, d) in cols) {
                val cell = row.firstOrNull { it.col == c } ?: continue
                if (cell.date != null || cell.meal != null) continue
                add(meal, d, cell.text)
            }
        }

        // 2) Satır satır yorumla
        var dateCols: Map<Int, LocalDate> = emptyMap()
        var mealCols: Map<Int, String> = emptyMap()
        var section: String? = null

        for (row in rows) {
            val dates = row.filter { it.date != null }
            val meals = row.filter { it.meal != null }
            val others = row.filter { it.date == null && it.meal == null }

            // Tarih başlık satırı (haftalık blok)
            if (dates.size >= 2 && meals.isEmpty()) {
                dateCols = dates.associate { it.col to it.date!! }
                mealCols = emptyMap()
                section = null
                continue
            }

            if (dates.isEmpty()) {
                // Haftalık blokta öğün etiketi (soldaki sütunda)
                if (dateCols.isNotEmpty() && meals.size == 1 && meals[0].col < dateCols.keys.min()) {
                    val m = meals[0].meal!!
                    section = m
                    addRow(row, dateCols, m)
                    continue
                }
                // "Tarih | Sabah | Öğle | Akşam" başlık satırı
                if (meals.isNotEmpty()) {
                    mealCols = meals.associate { it.col to it.meal!! }
                    dateCols = emptyMap()
                    section = null
                    continue
                }
                // Haftalık bloğun devam satırları
                val sec = section
                if (sec != null && dateCols.isNotEmpty()) addRow(row, dateCols, sec)
                continue
            }

            // Tek tarihli satır
            val d = dates[0]
            val day = d.date!!
            if (others.isEmpty() && meals.isEmpty()) {
                // Yalnızca tarih var: tek günlük bir haftalık blok başlığı olabilir
                if (mealCols.isEmpty()) {
                    dateCols = mapOf(d.col to day)
                    section = null
                }
                continue
            }
            if (meals.isNotEmpty()) {
                val m = meals[0].meal!!
                for (o in others) add(m, day, o.text)
                continue
            }
            if (mealCols.isNotEmpty()) {
                for (o in others) {
                    val m = mealCols[o.col] ?: continue
                    add(m, day, o.text)
                }
                continue
            }
            for (o in others) add("o", day, o.text)
        }

        val all = HashSet<LocalDate>()
        all.addAll(acc["s"]!!.keys)
        all.addAll(acc["o"]!!.keys)
        all.addAll(acc["a"]!!.keys)
        val out = HashMap<LocalDate, DayMenu>()
        for (d in all) {
            out[d] = DayMenu(
                acc["s"]!![d] ?: emptyList(),
                acc["o"]!![d] ?: emptyList(),
                acc["a"]!![d] ?: emptyList()
            )
        }
        return out
    }
}
