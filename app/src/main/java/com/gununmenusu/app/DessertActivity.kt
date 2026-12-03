package com.gununmenusu.app

import android.os.Bundle
import android.view.Gravity
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.Toast

class DessertActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = pageRoot(this)
        root.addView(headerBar(this, getString(R.string.dessert_title), null, backButton(this), null))

        val content = contentBox(this)

        val note = cardView(this)
        note.background = rounded(this, UiColors.TODAY, 16)
        val noteTv = tv(this, getString(R.string.dessert_note), 14f, UiColors.TEXT, false)
        noteTv.setLineSpacing(0f, 1.15f)
        note.addView(noteTv)
        content.addView(note)

        val mcard = cardView(this)
        val msw = Switch(this)
        msw.text = getString(R.string.dessert_master)
        msw.textSize = 17f
        msw.setTextColor(UiColors.TEXT)
        msw.isChecked = DessertStore.enabled(this)
        mcard.addView(msw)
        content.addView(mcard)

        val autoCard = cardView(this)
        autoCard.addView(tv(this, getString(R.string.dessert_auto_title), 15f, UiColors.ACCENT_TEXT, true))
        val autoDesc = tv(this, getString(R.string.dessert_auto_desc), 13f, UiColors.TEXT, false)
        autoDesc.setPadding(0, dp(4), 0, 0)
        autoDesc.setLineSpacing(0f, 1.15f)
        autoCard.addView(autoDesc)
        content.addView(autoCard)

        val kwCard = cardView(this)
        kwCard.addView(tv(this, getString(R.string.dessert_keywords_title), 15f, UiColors.ACCENT_TEXT, true))
        val kwHelp = tv(this, getString(R.string.dessert_keywords_help), 12f, UiColors.SUBTEXT, false)
        kwHelp.setPadding(0, dp(2), 0, dp(8))
        kwCard.addView(kwHelp)

        val kwEdit = EditText(this)
        kwEdit.setText(DessertStore.keywords(this))
        kwEdit.setTextColor(UiColors.TEXT)
        kwEdit.textSize = 14f
        kwEdit.inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE
        kwEdit.minLines = 3
        kwEdit.gravity = Gravity.TOP or Gravity.START
        kwCard.addView(kwEdit)

        val resetTv = tv(this, getString(R.string.dessert_reset), 13f, UiColors.ACCENT_TEXT, true)
        resetTv.setPadding(0, dp(6), 0, 0)
        resetTv.setOnClickListener {
            kwEdit.setText(DessertStore.DEFAULT_KEYWORDS)
        }
        kwCard.addView(resetTv)
        content.addView(kwCard)

        val exCard = cardView(this)
        exCard.addView(tv(this, getString(R.string.dessert_exclude_title), 15f, UiColors.ACCENT_TEXT, true))
        val exHelp = tv(this, getString(R.string.dessert_exclude_help), 12f, UiColors.SUBTEXT, false)
        exHelp.setPadding(0, dp(2), 0, dp(8))
        exCard.addView(exHelp)

        val exEdit = EditText(this)
        exEdit.setText(DessertStore.excludes(this))
        exEdit.setTextColor(UiColors.TEXT)
        exEdit.textSize = 14f
        exEdit.inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE
        exEdit.minLines = 2
        exEdit.gravity = Gravity.TOP or Gravity.START
        exCard.addView(exEdit)
        content.addView(exCard)

        val msgCard = cardView(this)
        msgCard.addView(tv(this, getString(R.string.dessert_msg_title), 15f, UiColors.ACCENT_TEXT, true))
        val msgHelp = tv(this, getString(R.string.dessert_msg_help), 12f, UiColors.SUBTEXT, false)
        msgHelp.setPadding(0, dp(2), 0, dp(8))
        msgCard.addView(msgHelp)

        val msgEdit = EditText(this)
        msgEdit.setText(DessertStore.customMsg(this))
        msgEdit.setTextColor(UiColors.TEXT)
        msgEdit.textSize = 14f
        msgEdit.inputType = android.text.InputType.TYPE_CLASS_TEXT
        msgEdit.setSingleLine(true)
        msgCard.addView(msgEdit)
        content.addView(msgCard)

        content.addView(pillButton(this, getString(R.string.dessert_save), UiColors.ACCENT) {
            DessertStore.setEnabled(this, msw.isChecked)
            DessertStore.setKeywords(this, kwEdit.text.toString())
            DessertStore.setExcludes(this, exEdit.text.toString())
            DessertStore.setCustomMsg(this, msgEdit.text.toString())
            Toast.makeText(this, R.string.dessert_saved, Toast.LENGTH_SHORT).show()
        })

        msw.setOnCheckedChangeListener { _, checked ->
            DessertStore.setEnabled(this, checked)
        }

        root.addView(scrollWith(this, content))
        setContentView(root)
    }
}
