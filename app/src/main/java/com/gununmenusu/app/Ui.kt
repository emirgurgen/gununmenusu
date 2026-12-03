package com.gununmenusu.app

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

const val MATCH = ViewGroup.LayoutParams.MATCH_PARENT
const val WRAP = ViewGroup.LayoutParams.WRAP_CONTENT

object UiColors {
    var dark = false

    private fun pick(l: String, d: String): Int = Color.parseColor(if (dark) d else l)

    val BG: Int get() = pick("#FFF4E6", "#14110F")
    val CARD: Int get() = pick("#FFFFFF", "#26201B")
    val TEXT: Int get() = pick("#212529", "#F1EDE9")
    val SUBTEXT: Int get() = pick("#868E96", "#A39B93")
    val TODAY: Int get() = pick("#FFE8CC", "#4A2A14")
    val HEADER: Int get() = pick("#E8590C", "#9A3412")
    val HEADER_DARK: Int get() = pick("#C2410C", "#7C2D12")
    val ACCENT: Int get() = pick("#E8590C", "#F76707")
    val ACCENT_TEXT: Int get() = pick("#C2410C", "#FFA94D")
    val RED: Int get() = pick("#E03131", "#FF6B6B")
    val GRAY_BTN: Int get() = pick("#868E96", "#5C534B")

    val BLUE: Int = Color.parseColor("#1971C2")
    val GREEN: Int = Color.parseColor("#2F9E44")
    val INDIGO: Int = Color.parseColor("#5F3DC4")
    val YELLOW: Int = Color.parseColor("#F59F00")
    val ON_HEADER_SUB: Int = Color.parseColor("#FFE8CC")

    fun meal(m: String): Int = when (m) {
        "s" -> YELLOW
        "o" -> GREEN
        else -> INDIGO
    }
}

fun dialogTheme(): Int =
    if (UiColors.dark) android.R.style.Theme_Material_Dialog_Alert
    else android.R.style.Theme_Material_Light_Dialog_Alert

fun fmtMonth(l: Locale, ym: YearMonth): String =
    ym.month.getDisplayName(TextStyle.FULL, l) + " " + ym.year

fun fmtDay(l: Locale, d: LocalDate): String {
    val m = d.month.getDisplayName(TextStyle.FULL, l)
    val w = d.dayOfWeek.getDisplayName(TextStyle.FULL, l)
    return if (l.language == "tr") "${d.dayOfMonth} $m $w" else "$w, ${d.dayOfMonth} $m"
}

fun Context.dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

fun rounded(ctx: Context, color: Int, radiusDp: Int): GradientDrawable {
    val g = GradientDrawable()
    g.setColor(color)
    g.cornerRadius = ctx.dp(radiusDp).toFloat()
    return g
}

fun tv(ctx: Context, str: String, size: Float, color: Int, bold: Boolean): TextView {
    val t = TextView(ctx)
    t.text = str
    t.textSize = size
    t.setTextColor(color)
    if (bold) t.setTypeface(t.typeface, android.graphics.Typeface.BOLD)
    return t
}

fun pageRoot(ctx: Context): LinearLayout {
    val r = LinearLayout(ctx)
    r.orientation = LinearLayout.VERTICAL
    r.setBackgroundColor(UiColors.BG)
    return r
}

fun cardView(ctx: Context): LinearLayout {
    val c = LinearLayout(ctx)
    c.orientation = LinearLayout.VERTICAL
    c.background = rounded(ctx, UiColors.CARD, 16)
    c.elevation = ctx.dp(3).toFloat()
    c.setPadding(ctx.dp(16), ctx.dp(14), ctx.dp(16), ctx.dp(14))
    val lp = LinearLayout.LayoutParams(MATCH, WRAP)
    lp.setMargins(0, 0, 0, ctx.dp(12))
    c.layoutParams = lp
    return c
}

fun sectionHeader(ctx: Context, text: String): TextView {
    val h = tv(ctx, text, 17f, UiColors.ACCENT_TEXT, true)
    h.setPadding(ctx.dp(4), ctx.dp(12), 0, ctx.dp(10))
    return h
}

fun headerBar(act: Activity, title: String, subtitle: String?, left: View?, right: View?): LinearLayout {
    act.window.statusBarColor = UiColors.HEADER_DARK
    val bar = LinearLayout(act)
    bar.orientation = LinearLayout.HORIZONTAL
    bar.gravity = Gravity.CENTER_VERTICAL
    bar.setBackgroundColor(UiColors.HEADER)
    bar.setPadding(act.dp(16), act.dp(14), act.dp(16), act.dp(18))
    bar.elevation = act.dp(4).toFloat()
    if (left != null) bar.addView(left)
    val col = LinearLayout(act)
    col.orientation = LinearLayout.VERTICAL
    col.layoutParams = LinearLayout.LayoutParams(0, WRAP, 1f)
    col.addView(tv(act, title, 22f, Color.WHITE, true))
    if (subtitle != null) col.addView(tv(act, subtitle, 13f, UiColors.ON_HEADER_SUB, false))
    bar.addView(col)
    if (right != null) bar.addView(right)
    return bar
}

fun backButton(act: Activity): TextView {
    val b = tv(act, "\u2039", 36f, Color.WHITE, true)
    b.setPadding(0, 0, act.dp(14), act.dp(4))
    b.setOnClickListener { act.finish() }
    return b
}

fun scrollWith(act: Activity, content: View): ScrollView {
    val s = ScrollView(act)
    s.layoutParams = LinearLayout.LayoutParams(MATCH, 0, 1f)
    s.addView(content)
    return s
}

fun contentBox(ctx: Context): LinearLayout {
    val c = LinearLayout(ctx)
    c.orientation = LinearLayout.VERTICAL
    c.setPadding(ctx.dp(16), ctx.dp(16), ctx.dp(16), ctx.dp(24))
    return c
}

fun tile(ctx: Context, emoji: String, title: String, sub: String, color: Int, onClick: () -> Unit): LinearLayout {
    val t = LinearLayout(ctx)
    t.orientation = LinearLayout.VERTICAL
    t.background = rounded(ctx, color, 20)
    t.elevation = ctx.dp(4).toFloat()
    t.setPadding(ctx.dp(20), ctx.dp(18), ctx.dp(20), ctx.dp(18))
    val lp = LinearLayout.LayoutParams(MATCH, WRAP)
    lp.setMargins(0, 0, 0, ctx.dp(14))
    t.layoutParams = lp
    t.addView(tv(ctx, emoji, 30f, Color.WHITE, false))
    t.addView(tv(ctx, title, 20f, Color.WHITE, true))
    t.addView(tv(ctx, sub, 13f, Color.parseColor("#F1F3F5"), false))
    t.isClickable = true
    t.setOnClickListener { onClick() }
    return t
}

fun pillButton(ctx: Context, label: String, color: Int, onClick: () -> Unit): TextView {
    val b = tv(ctx, label, 15f, Color.WHITE, true)
    b.gravity = Gravity.CENTER
    b.background = rounded(ctx, color, 14)
    b.setPadding(ctx.dp(16), ctx.dp(13), ctx.dp(16), ctx.dp(13))
    val lp = LinearLayout.LayoutParams(MATCH, WRAP)
    lp.setMargins(0, 0, 0, ctx.dp(10))
    b.layoutParams = lp
    b.isClickable = true
    b.setOnClickListener { onClick() }
    return b
}

fun Context.openBatterySettings() {
    try {
        startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (e: Exception) {
        try {
            startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (e2: Exception) {
        }
    }
}

/** Başlık (ve isteğe bağlı alt yazı) solda, ok sağda; dokununca [onClick] çalışır. */
fun rowCard(ctx: Context, title: String, sub: String?, onClick: () -> Unit): LinearLayout {
    val card = cardView(ctx)
    card.orientation = LinearLayout.HORIZONTAL
    card.gravity = Gravity.CENTER_VERTICAL
    val col = LinearLayout(ctx)
    col.orientation = LinearLayout.VERTICAL
    col.layoutParams = LinearLayout.LayoutParams(0, WRAP, 1f)
    col.addView(tv(ctx, title, 17f, UiColors.TEXT, false))
    if (sub != null) col.addView(tv(ctx, sub, 13f, UiColors.SUBTEXT, false))
    card.addView(col)
    card.addView(tv(ctx, "\u203A", 26f, UiColors.SUBTEXT, true))
    card.isClickable = true
    card.setOnClickListener { onClick() }
    return card
}

fun Context.openUrl(url: String) {
    try {
        startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (e: Exception) {
    }
}
