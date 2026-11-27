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
    val ORANGE = Color.parseColor("#E8590C")
    val ORANGE_DARK = Color.parseColor("#C2410C")
    val BG = Color.parseColor("#FFF4E6")
    val DARK = Color.parseColor("#212529")
    val GRAY = Color.parseColor("#868E96")
    val GREEN = Color.parseColor("#2F9E44")
    val INDIGO = Color.parseColor("#5F3DC4")
    val YELLOW = Color.parseColor("#F59F00")
    val RED = Color.parseColor("#E03131")
    val TODAY = Color.parseColor("#FFE8CC")

    fun meal(m: String): Int = when (m) {
        "s" -> YELLOW
        "o" -> GREEN
        else -> INDIGO
    }
}

private val TR = Locale("tr", "TR")

fun trMonth(ym: YearMonth): String = ym.month.getDisplayName(TextStyle.FULL, TR) + " " + ym.year

fun trDay(d: LocalDate): String =
    d.dayOfMonth.toString() + " " + d.month.getDisplayName(TextStyle.FULL, TR) + " " +
        d.dayOfWeek.getDisplayName(TextStyle.FULL, TR)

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
    c.background = rounded(ctx, Color.WHITE, 16)
    c.elevation = ctx.dp(3).toFloat()
    c.setPadding(ctx.dp(16), ctx.dp(14), ctx.dp(16), ctx.dp(14))
    val lp = LinearLayout.LayoutParams(MATCH, WRAP)
    lp.setMargins(0, 0, 0, ctx.dp(12))
    c.layoutParams = lp
    return c
}

fun headerBar(act: Activity, title: String, subtitle: String?, left: View?, right: View?): LinearLayout {
    act.window.statusBarColor = UiColors.ORANGE_DARK
    val bar = LinearLayout(act)
    bar.orientation = LinearLayout.HORIZONTAL
    bar.gravity = Gravity.CENTER_VERTICAL
    bar.setBackgroundColor(UiColors.ORANGE)
    bar.setPadding(act.dp(16), act.dp(14), act.dp(16), act.dp(18))
    bar.elevation = act.dp(4).toFloat()
    if (left != null) bar.addView(left)
    val col = LinearLayout(act)
    col.orientation = LinearLayout.VERTICAL
    col.layoutParams = LinearLayout.LayoutParams(0, WRAP, 1f)
    col.addView(tv(act, title, 22f, Color.WHITE, true))
    if (subtitle != null) col.addView(tv(act, subtitle, 13f, UiColors.TODAY, false))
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
