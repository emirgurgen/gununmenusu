package com.gununmenusu.app

import android.util.Xml
import org.xmlpull.v1.XmlPullParser
import java.io.InputStream
import java.time.LocalDate
import java.util.Locale
import java.util.zip.ZipInputStream

data class DayMenu(val s: List<String>, val o: List<String>, val a: List<String>) {
    fun items(meal: String): List<String> = when (meal) {
        "s" -> s
        "o" -> o
        else -> a
    }
}

/**
 * Menü dosyası formatı: haftalık bloklar. Her blokta bir tarih satırı (B..H sütunları),
 * altında A sütununda SABAH / ÖĞLE / AKŞAM etiketleri ve yemek satırları bulunur.
 */
object MenuParser {
    private class Cell(val text: String?, val num: Double?)

    fun parse(input: InputStream): Map<LocalDate, DayMenu> {
        var shared: List<String> = emptyList()
        val sheets = java.util.TreeMap<String, ByteArray>()
        ZipInputStream(input).use { zip ->
            var e = zip.nextEntry
            while (e != null) {
                val name = e.name
                if (name == "xl/sharedStrings.xml") {
                    shared = parseShared(zip.readBytes())
                } else if (name.startsWith("xl/worksheets/") && name.endsWith(".xml")) {
                    sheets[name] = zip.readBytes()
                }
                e = zip.nextEntry
            }
        }
        val first = sheets.values.firstOrNull() ?: return emptyMap()
        return interpret(parseSheet(first, shared))
    }

    private fun parseShared(bytes: ByteArray): List<String> {
        val p = Xml.newPullParser()
        p.setInput(bytes.inputStream(), "UTF-8")
        val out = ArrayList<String>()
        var sb: StringBuilder? = null
        var ev = p.eventType
        while (ev != XmlPullParser.END_DOCUMENT) {
            if (ev == XmlPullParser.START_TAG) {
                if (p.name == "si") sb = StringBuilder()
                else if (p.name == "t") sb?.append(p.nextText())
            } else if (ev == XmlPullParser.END_TAG && p.name == "si") {
                out.add(sb?.toString() ?: "")
                sb = null
            }
            ev = p.next()
        }
        return out
    }

    private fun colRow(ref: String): Pair<Int, Int> {
        var col = 0
        var i = 0
        while (i < ref.length && ref[i].isLetter()) {
            col = col * 26 + (ref[i].uppercaseChar() - 'A' + 1)
            i++
        }
        return Pair(col, ref.substring(i).toIntOrNull() ?: 0)
    }

    private fun parseSheet(bytes: ByteArray, shared: List<String>): Map<Int, Map<Int, Cell>> {
        val p = Xml.newPullParser()
        p.setInput(bytes.inputStream(), "UTF-8")
        val rows = java.util.TreeMap<Int, HashMap<Int, Cell>>()
        var ref = ""
        var type = ""
        var v: String? = null
        var inl: StringBuilder? = null
        var inCell = false
        var ev = p.eventType
        while (ev != XmlPullParser.END_DOCUMENT) {
            if (ev == XmlPullParser.START_TAG) {
                when (p.name) {
                    "c" -> {
                        ref = p.getAttributeValue(null, "r") ?: ""
                        type = p.getAttributeValue(null, "t") ?: ""
                        v = null
                        inl = null
                        inCell = true
                    }
                    "v" -> if (inCell) v = p.nextText()
                    "t" -> if (inCell && type == "inlineStr") {
                        val b = inl ?: StringBuilder().also { inl = it }
                        b.append(p.nextText())
                    }
                }
            } else if (ev == XmlPullParser.END_TAG && p.name == "c") {
                inCell = false
                val cell: Cell? = when (type) {
                    "s" -> Cell(shared.getOrNull(v?.toIntOrNull() ?: -1), null)
                    "inlineStr" -> Cell(inl?.toString(), null)
                    "str" -> Cell(v, null)
                    "b", "e" -> null
                    else -> v?.toDoubleOrNull()?.let { Cell(null, it) }
                }
                if (cell != null) {
                    val (col, row) = colRow(ref)
                    rows.getOrPut(row) { HashMap() }[col] = cell
                }
            }
            ev = p.next()
        }
        return rows
    }

    private val TR = Locale("tr", "TR")

    fun pretty(s: String): String {
        val sb = StringBuilder()
        var up = true
        for (ch in s.trim().replace(Regex("\\s+"), " ")) {
            if (ch.isLetter()) {
                sb.append(if (up) ch.toString().uppercase(TR) else ch.toString().lowercase(TR))
                up = false
            } else {
                sb.append(ch)
                up = true
            }
        }
        return sb.toString()
    }

    private fun interpret(rows: Map<Int, Map<Int, Cell>>): Map<LocalDate, DayMenu> {
        val epoch = LocalDate.of(1899, 12, 30)
        val dates = arrayOfNulls<LocalDate>(9) // index 2..8 = B..H
        val s = HashMap<LocalDate, MutableList<String>>()
        val o = HashMap<LocalDate, MutableList<String>>()
        val a = HashMap<LocalDate, MutableList<String>>()
        var section: String? = null

        for ((_, cells) in rows) {
            val label = cells[1]?.text?.trim()?.uppercase(TR) ?: ""
            val b = cells[2]
            if (label.isEmpty() && b?.num != null) {
                for (col in 2..8) {
                    val n = cells[col]?.num
                    dates[col] = if (n != null) epoch.plusDays(n.toLong())
                    else if (col == 2) dates[8]?.plusDays(1)
                    else dates[col - 1]?.plusDays(1)
                }
                section = null
                continue
            }
            if (label.isNotEmpty()) {
                section = when {
                    label.startsWith("SABAH") -> "s"
                    label.startsWith("ÖĞLE") || label.startsWith("OGLE") -> "o"
                    label.startsWith("AKŞAM") || label.startsWith("AKSAM") -> "a"
                    else -> null
                }
            }
            val target = when (section) {
                "s" -> s
                "o" -> o
                "a" -> a
                else -> continue
            }
            for (col in 2..8) {
                val t = cells[col]?.text?.trim() ?: continue
                if (t.isEmpty()) continue
                val d = dates[col] ?: continue
                target.getOrPut(d) { ArrayList() }.add(pretty(t))
            }
        }
        val all = HashSet<LocalDate>().apply { addAll(s.keys); addAll(o.keys); addAll(a.keys) }
        return all.associateWith { DayMenu(s[it] ?: emptyList(), o[it] ?: emptyList(), a[it] ?: emptyList()) }
    }
}
