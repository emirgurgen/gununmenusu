package com.gununmenusu.app

import android.util.Xml
import org.xmlpull.v1.XmlPullParser
import java.nio.ByteBuffer
import java.nio.charset.Charset
import java.nio.charset.CodingErrorAction
import java.time.LocalDate
import java.util.TreeMap
import java.util.zip.ZipInputStream

data class DayMenu(val s: List<String>, val o: List<String>, val a: List<String>) {
    fun items(meal: String): List<String> = when (meal) {
        "s" -> s
        "o" -> o
        else -> a
    }
}

/** Desteklenmeyen dosya türü. [kind]: "xls", "pdf" veya "other". */
class UnsupportedFormat(val kind: String) : Exception(kind)

/**
 * Menü dosyalarını okur. Desteklenen biçimler:
 *  .xlsx / .xlsm (Excel), .ods (LibreOffice), .docx (Word tabloları), .csv / .tsv / .txt (ayraçlı metin).
 * Biçim, dosya uzantısına değil içeriğine bakılarak anlaşılır.
 */
object MenuParser {

    fun parse(bytes: ByteArray, fileName: String?): Map<LocalDate, DayMenu> {
        val grids: List<Grid> = when {
            isZip(bytes) -> readZip(bytes)
            isOle(bytes) -> throw UnsupportedFormat("xls")
            isPdf(bytes) -> throw UnsupportedFormat("pdf")
            else -> listOf(readCsv(bytes))
        }
        val result = HashMap<LocalDate, DayMenu>()
        for (g in grids) result.putAll(MenuLayout.interpret(g))
        return result
    }

    private fun isZip(b: ByteArray) = b.size > 4 && b[0] == 0x50.toByte() && b[1] == 0x4B.toByte()
    private fun isOle(b: ByteArray) = b.size > 8 && b[0] == 0xD0.toByte() && b[1] == 0xCF.toByte() &&
        b[2] == 0x11.toByte() && b[3] == 0xE0.toByte()
    private fun isPdf(b: ByteArray) = b.size > 5 && b[0] == '%'.code.toByte() && b[1] == 'P'.code.toByte() &&
        b[2] == 'D'.code.toByte() && b[3] == 'F'.code.toByte()

    // ---------------------------------------------------------------- ZIP tabanlı biçimler

    private fun readZip(bytes: ByteArray): List<Grid> {
        var shared: List<String> = emptyList()
        val sheets = TreeMap<String, ByteArray>()
        var content: ByteArray? = null
        var doc: ByteArray? = null
        ZipInputStream(bytes.inputStream()).use { zip ->
            var e = zip.nextEntry
            while (e != null) {
                val n = e.name
                if (n == "xl/sharedStrings.xml") {
                    shared = parseShared(zip.readBytes())
                } else if (n.startsWith("xl/worksheets/") && n.endsWith(".xml")) {
                    sheets[n] = zip.readBytes()
                } else if (n == "content.xml") {
                    content = zip.readBytes()
                } else if (n == "word/document.xml") {
                    doc = zip.readBytes()
                }
                e = zip.nextEntry
            }
        }
        val c = content
        val d = doc
        val sh = shared
        return when {
            sheets.isNotEmpty() -> sheets.values.map { parseSheet(it, sh) }
            c != null -> parseOds(c)
            d != null -> listOf(parseDocx(d))
            else -> throw UnsupportedFormat("other")
        }
    }

    // ---------------------------------------------------------------- Excel (.xlsx)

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

    private val epoch: LocalDate = LocalDate.of(1899, 12, 30)

    private fun fmtNum(n: Double): String =
        if (n == Math.floor(n) && Math.abs(n) < 1e15) n.toLong().toString() else n.toString()

    /** Yıl 2000-2099 aralığına düşen sayılar tarih kabul edilir. */
    private fun numCell(n: Double): Cell =
        if (n >= 36526.0 && n <= 73050.0) Cell("", epoch.plusDays(n.toLong())) else Cell(fmtNum(n), null)

    private fun parseSheet(bytes: ByteArray, shared: List<String>): Grid {
        val p = Xml.newPullParser()
        p.setInput(bytes.inputStream(), "UTF-8")
        val grid = Grid()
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
                    "s" -> shared.getOrNull(v?.toIntOrNull() ?: -1)?.let { Cell(it, null) }
                    "inlineStr" -> inl?.toString()?.let { Cell(it, null) }
                    "str" -> v?.let { Cell(it, null) }
                    "b", "e" -> null
                    else -> v?.toDoubleOrNull()?.let { numCell(it) }
                }
                if (cell != null) {
                    val (col, row) = colRow(ref)
                    grid.getOrPut(row) { HashMap() }[col] = cell
                }
            }
            ev = p.next()
        }
        return grid
    }

    // ---------------------------------------------------------------- LibreOffice (.ods)

    private fun parseOds(bytes: ByteArray): List<Grid> {
        val p = Xml.newPullParser()
        p.setInput(bytes.inputStream(), "UTF-8")
        val grids = ArrayList<Grid>()
        var grid = Grid()
        var row = 1
        var col = 1
        var rowRep = 1
        var colRep = 1
        var cells = HashMap<Int, Cell>()
        var inCell = false
        var dateVal: String? = null
        val sb = StringBuilder()
        var ev = p.eventType
        while (ev != XmlPullParser.END_DOCUMENT) {
            if (ev == XmlPullParser.START_TAG) {
                when (p.name) {
                    "table:table" -> {
                        grid = Grid()
                        row = 1
                    }
                    "table:table-row" -> {
                        rowRep = p.getAttributeValue(null, "table:number-rows-repeated")?.toIntOrNull() ?: 1
                        cells = HashMap()
                        col = 1
                    }
                    "table:table-cell", "table:covered-table-cell" -> {
                        inCell = true
                        colRep = p.getAttributeValue(null, "table:number-columns-repeated")?.toIntOrNull() ?: 1
                        dateVal = p.getAttributeValue(null, "office:date-value")
                        sb.setLength(0)
                    }
                    "text:p" -> if (inCell && sb.isNotEmpty()) sb.append('\n')
                    "text:s", "text:tab" -> if (inCell) sb.append(' ')
                    "text:line-break" -> if (inCell) sb.append('\n')
                }
            } else if (ev == XmlPullParser.TEXT) {
                if (inCell) sb.append(p.text)
            } else if (ev == XmlPullParser.END_TAG) {
                when (p.name) {
                    "table:table-cell", "table:covered-table-cell" -> {
                        inCell = false
                        val t = sb.toString().trim()
                        val dv = dateVal
                        val d: LocalDate? = if (dv != null) {
                            try {
                                LocalDate.parse(dv.take(10))
                            } catch (e: Exception) {
                                null
                            }
                        } else null
                        if (t.isNotEmpty() || d != null) cells[col] = Cell(t, d)
                        col += colRep
                    }
                    "table:table-row" -> {
                        if (cells.isNotEmpty()) grid[row] = cells
                        row += rowRep
                    }
                    "table:table" -> {
                        if (grid.isNotEmpty()) grids.add(grid)
                    }
                }
            }
            ev = p.next()
        }
        return grids
    }

    // ---------------------------------------------------------------- Word (.docx) tabloları

    private fun parseDocx(bytes: ByteArray): Grid {
        val p = Xml.newPullParser()
        p.setInput(bytes.inputStream(), "UTF-8")
        val grid = Grid()
        var depth = 0
        var row = 1
        var col = 1
        var span = 1
        var cells = HashMap<Int, Cell>()
        val sb = StringBuilder()
        var ev = p.eventType
        while (ev != XmlPullParser.END_DOCUMENT) {
            if (ev == XmlPullParser.START_TAG) {
                when (p.name) {
                    "w:tbl" -> depth++
                    "w:tr" -> if (depth == 1) {
                        cells = HashMap()
                        col = 1
                    }
                    "w:tc" -> if (depth == 1) {
                        sb.setLength(0)
                        span = 1
                    }
                    "w:gridSpan" -> if (depth == 1) span = p.getAttributeValue(null, "w:val")?.toIntOrNull() ?: 1
                    "w:t" -> if (depth >= 1) sb.append(p.nextText())
                    "w:tab" -> if (depth >= 1) sb.append(' ')
                    "w:br" -> if (depth >= 1) sb.append('\n')
                }
            } else if (ev == XmlPullParser.END_TAG) {
                when (p.name) {
                    "w:p" -> if (depth >= 1) sb.append('\n')
                    "w:tc" -> if (depth == 1) {
                        val t = sb.toString().trim()
                        if (t.isNotEmpty()) cells[col] = Cell(t, null)
                        col += span
                    }
                    "w:tr" -> if (depth == 1) {
                        if (cells.isNotEmpty()) grid[row] = cells
                        row++
                    }
                    "w:tbl" -> depth--
                }
            }
            ev = p.next()
        }
        return grid
    }

    // ---------------------------------------------------------------- CSV / TSV / TXT

    private fun decode(bytes: ByteArray): String {
        var b = bytes
        if (b.size >= 2 && ((b[0] == 0xFF.toByte() && b[1] == 0xFE.toByte()) || (b[0] == 0xFE.toByte() && b[1] == 0xFF.toByte()))) {
            return String(b, Charsets.UTF_16)
        }
        if (b.size >= 3 && b[0] == 0xEF.toByte() && b[1] == 0xBB.toByte() && b[2] == 0xBF.toByte()) {
            b = b.copyOfRange(3, b.size)
        }
        return try {
            Charsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT)
                .decode(ByteBuffer.wrap(b)).toString()
        } catch (e: Exception) {
            String(b, Charset.forName("windows-1254"))
        }
    }

    private fun detectDelim(text: String): Char {
        var semi = 0
        var tab = 0
        var comma = 0
        var lines = 0
        for (line in text.lineSequence()) {
            if (line.isBlank()) continue
            for (ch in line) {
                when (ch) {
                    ';' -> semi++
                    '\t' -> tab++
                    ',' -> comma++
                }
            }
            lines++
            if (lines >= 10) break
        }
        return when {
            semi >= tab && semi >= comma && semi > 0 -> ';'
            tab >= comma && tab > 0 -> '\t'
            else -> ','
        }
    }

    private fun readCsv(bytes: ByteArray): Grid {
        val text = decode(bytes)
        val delim = detectDelim(text)
        val grid = Grid()
        var row = 1
        var col = 1
        val sb = StringBuilder()
        var inQ = false
        val cells = HashMap<Int, Cell>()

        fun endCell() {
            val t = sb.toString()
            sb.setLength(0)
            if (t.isNotBlank()) cells[col] = Cell(t, null)
            col++
        }

        fun endRow() {
            endCell()
            if (cells.isNotEmpty()) grid[row] = HashMap(cells)
            cells.clear()
            row++
            col = 1
        }

        var i = 0
        while (i < text.length) {
            val ch = text[i]
            if (inQ) {
                if (ch == '"') {
                    if (i + 1 < text.length && text[i + 1] == '"') {
                        sb.append('"')
                        i++
                    } else {
                        inQ = false
                    }
                } else {
                    sb.append(ch)
                }
            } else if (ch == '"') {
                inQ = true
            } else if (ch == delim) {
                endCell()
            } else if (ch == '\n') {
                endRow()
            } else if (ch != '\r') {
                sb.append(ch)
            }
            i++
        }
        if (sb.isNotEmpty() || cells.isNotEmpty()) endRow()
        return grid
    }
}
