package com.gununmenusu.app

import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.time.LocalDate
import java.time.YearMonth

class MonthlyActivity : BaseActivity() {
    private var ym: YearMonth = YearMonth.now()
    private lateinit var monthLabel: TextView
    private lateinit var list: LinearLayout
    private lateinit var scroll: ScrollView
    private var todayCard: View? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = pageRoot(this)
        root.addView(headerBar(this, getString(R.string.monthly_title), null, backButton(this), null))

        // Ay seçici
        val nav = LinearLayout(this)
        nav.orientation = LinearLayout.HORIZONTAL
        nav.gravity = Gravity.CENTER_VERTICAL
        nav.background = rounded(this, UiColors.CARD, 0)
        nav.elevation = dp(2).toFloat()
        nav.setPadding(dp(8), dp(6), dp(8), dp(6))

        val prev = tv(this, "\u2039", 34f, UiColors.ACCENT, true)
        prev.setPadding(dp(18), 0, dp(18), dp(4))
        prev.setOnClickListener {
            ym = ym.minusMonths(1)
            show()
        }
        val next = tv(this, "\u203A", 34f, UiColors.ACCENT, true)
        next.setPadding(dp(18), 0, dp(18), dp(4))
        next.setOnClickListener {
            ym = ym.plusMonths(1)
            show()
        }
        monthLabel = tv(this, "", 18f, UiColors.TEXT, true)
        monthLabel.gravity = Gravity.CENTER
        monthLabel.layoutParams = LinearLayout.LayoutParams(0, WRAP, 1f)
        nav.addView(prev)
        nav.addView(monthLabel)
        nav.addView(next)
        root.addView(nav)

        list = contentBox(this)
        scroll = scrollWith(this, list)
        root.addView(scroll)
        setContentView(root)
        show()
    }

    private fun show() {
        val loc = LocaleHelper.locale(this)
        val menus = MenuStore.load(this)
        monthLabel.text = fmtMonth(loc, ym)
        list.removeAllViews()
        todayCard = null
        val days = menus.entries.filter { YearMonth.from(it.key) == ym }.sortedBy { it.key }
        if (days.isEmpty()) {
            val empty = tv(this, getString(R.string.no_menu_month), 16f, UiColors.SUBTEXT, false)
            empty.gravity = Gravity.CENTER
            empty.setPadding(0, dp(48), 0, 0)
            list.addView(empty)
        } else {
            for (e in days) list.addView(dayCard(e.key, e.value))
        }
        scroll.scrollTo(0, 0)
        val tc = todayCard
        if (tc != null) {
            scroll.post { scroll.scrollTo(0, tc.top) }
        }
    }

    private fun dayCard(d: LocalDate, m: DayMenu): LinearLayout {
        val loc = LocaleHelper.locale(this)
        val isToday = d == LocalDate.now()
        val card = cardView(this)
        if (isToday) {
            card.background = rounded(this, UiColors.TODAY, 16)
            todayCard = card
        }
        val head = LinearLayout(this)
        head.orientation = LinearLayout.HORIZONTAL
        head.gravity = Gravity.CENTER_VERTICAL
        head.addView(tv(this, fmtDay(loc, d), 16f, UiColors.TEXT, true))
        if (isToday) {
            val pill = tv(this, getString(R.string.today_badge), 11f, Color.WHITE, true)
            pill.background = rounded(this, UiColors.ACCENT, 8)
            pill.setPadding(dp(8), dp(2), dp(8), dp(2))
            val lp = LinearLayout.LayoutParams(WRAP, WRAP)
            lp.leftMargin = dp(10)
            pill.layoutParams = lp
            head.addView(pill)
        }
        card.addView(head)

        for (meal in Meals.ALL) {
            val items = m.items(meal)
            if (items.isEmpty()) continue
            val row = LinearLayout(this)
            row.orientation = LinearLayout.HORIZONTAL
            row.setPadding(0, dp(10), 0, 0)

            val chip = tv(this, Meals.name(this, meal), 12f, Color.WHITE, true)
            chip.gravity = Gravity.CENTER
            chip.background = rounded(this, UiColors.meal(meal), 8)
            chip.setPadding(dp(4), dp(3), dp(4), dp(3))
            val clp = LinearLayout.LayoutParams(dp(72), WRAP)
            clp.topMargin = dp(1)
            chip.layoutParams = clp

            val txt = tv(this, items.joinToString(", "), 15f, UiColors.TEXT, false)
            val tlp = LinearLayout.LayoutParams(0, WRAP, 1f)
            tlp.leftMargin = dp(10)
            txt.layoutParams = tlp

            row.addView(chip)
            row.addView(txt)
            card.addView(row)
        }
        return card
    }
}
