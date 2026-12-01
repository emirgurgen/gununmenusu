package com.gununmenusu.app

import android.app.AlertDialog
import android.content.DialogInterface
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.ScrollView
import android.widget.Switch
import android.widget.Toast

class FilterActivity : BaseActivity() {
    private lateinit var listBox: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = pageRoot(this)
        root.addView(headerBar(this, getString(R.string.filters_title), null, backButton(this), null))

        val content = contentBox(this)

        // Bilgi notu: filtreler yalnızca öğle yemeği için
        val note = cardView(this)
        note.background = rounded(this, UiColors.TODAY, 16)
        note.addView(tv(this, getString(R.string.filters_note), 15f, UiColors.TEXT, true))
        val how = tv(this, getString(R.string.filters_how), 13f, UiColors.SUBTEXT, false)
        how.setPadding(0, dp(6), 0, 0)
        note.addView(how)
        content.addView(note)

        // Ana anahtar
        val mcard = cardView(this)
        val msw = Switch(this)
        msw.text = getString(R.string.filters_master)
        msw.textSize = 17f
        msw.setTextColor(UiColors.TEXT)
        msw.isChecked = FilterStore.masterOn(this)
        mcard.addView(msw)
        content.addView(mcard)

        listBox = LinearLayout(this)
        listBox.orientation = LinearLayout.VERTICAL
        listBox.alpha = if (msw.isChecked) 1f else 0.4f
        content.addView(listBox)

        msw.setOnCheckedChangeListener { _, checked ->
            FilterStore.setMasterOn(this, checked)
            listBox.alpha = if (checked) 1f else 0.4f
        }

        content.addView(pillButton(this, getString(R.string.filters_add), UiColors.ACCENT) { showEditor(null) })

        root.addView(scrollWith(this, content))
        setContentView(root)
        render()
    }

    private fun render() {
        listBox.removeAllViews()
        val rules = FilterStore.load(this)
        if (rules.isEmpty()) {
            val empty = tv(this, getString(R.string.filters_empty), 14f, UiColors.SUBTEXT, false)
            empty.setPadding(dp(4), 0, 0, dp(12))
            listBox.addView(empty)
            return
        }
        for (r in rules) listBox.addView(ruleCard(r))
    }

    private fun setEnabled(id: Long, v: Boolean) {
        FilterStore.save(this, FilterStore.load(this).map { if (it.id == id) it.copy(enabled = v) else it })
    }

    private fun ruleCard(r: FilterRule): LinearLayout {
        val card = cardView(this)
        card.orientation = LinearLayout.HORIZONTAL
        card.gravity = Gravity.CENTER_VERTICAL

        val info = LinearLayout(this)
        info.orientation = LinearLayout.VERTICAL
        info.layoutParams = LinearLayout.LayoutParams(0, WRAP, 1f)
        info.addView(tv(this, r.keys, 17f, UiColors.TEXT, true))
        val modeText = if (r.mode == "only") getString(R.string.filter_summary_only) else getString(R.string.filter_summary_extra)
        info.addView(tv(this, modeText, 13f, UiColors.ACCENT_TEXT, true))
        if (r.msg.isNotBlank()) {
            info.addView(tv(this, "\u201C" + r.msg + "\u201D", 14f, UiColors.SUBTEXT, false))
        }
        card.addView(info)

        val sw = Switch(this)
        sw.isChecked = r.enabled
        sw.setOnCheckedChangeListener { _, checked -> setEnabled(r.id, checked) }
        card.addView(sw)

        val del = tv(this, "\u2715", 18f, UiColors.RED, true)
        del.setPadding(dp(14), dp(6), dp(4), dp(6))
        del.setOnClickListener {
            AlertDialog.Builder(this, dialogTheme())
                .setMessage(R.string.filter_delete_confirm)
                .setPositiveButton(R.string.delete) { _, _ ->
                    FilterStore.save(this, FilterStore.load(this).filter { it.id != r.id })
                    render()
                }
                .setNegativeButton(R.string.cancel, null)
                .show()
        }
        card.addView(del)

        card.isClickable = true
        card.setOnClickListener { showEditor(r) }
        return card
    }

    /** Filtre ekleme / düzenleme penceresi. [existing] null ise yeni filtre eklenir. */
    private fun showEditor(existing: FilterRule?) {
        val cur: FilterRule? = if (existing != null) {
            FilterStore.load(this).firstOrNull { it.id == existing.id } ?: existing
        } else null

        val form = LinearLayout(this)
        form.orientation = LinearLayout.VERTICAL
        form.setPadding(dp(20), dp(8), dp(20), dp(4))

        form.addView(tv(this, getString(R.string.filter_field_keys), 14f, UiColors.SUBTEXT, true))
        val keysEdit = EditText(this)
        keysEdit.hint = getString(R.string.filter_hint_keys)
        keysEdit.setText(cur?.keys ?: "")
        keysEdit.setTextColor(UiColors.TEXT)
        keysEdit.setHintTextColor(UiColors.SUBTEXT)
        keysEdit.inputType = InputType.TYPE_CLASS_TEXT
        keysEdit.setSingleLine(true)
        form.addView(keysEdit)
        val keysHelp = tv(this, getString(R.string.filter_keys_help), 12f, UiColors.SUBTEXT, false)
        keysHelp.setPadding(0, dp(2), 0, dp(14))
        form.addView(keysHelp)

        form.addView(tv(this, getString(R.string.filter_field_msg), 14f, UiColors.SUBTEXT, true))
        val msgEdit = EditText(this)
        msgEdit.hint = getString(R.string.filter_hint_msg)
        msgEdit.setText(cur?.msg ?: "")
        msgEdit.setTextColor(UiColors.TEXT)
        msgEdit.setHintTextColor(UiColors.SUBTEXT)
        msgEdit.inputType = InputType.TYPE_CLASS_TEXT
        form.addView(msgEdit)
        val msgHelp = tv(this, getString(R.string.filter_msg_help), 12f, UiColors.SUBTEXT, false)
        msgHelp.setPadding(0, dp(2), 0, dp(14))
        form.addView(msgHelp)

        form.addView(tv(this, getString(R.string.filter_mode_label), 14f, UiColors.SUBTEXT, true))
        val group = RadioGroup(this)
        group.orientation = RadioGroup.VERTICAL
        val rbExtra = RadioButton(this)
        rbExtra.id = android.view.View.generateViewId()
        rbExtra.text = getString(R.string.filter_mode_extra)
        rbExtra.setTextColor(UiColors.TEXT)
        val rbOnly = RadioButton(this)
        rbOnly.id = android.view.View.generateViewId()
        rbOnly.text = getString(R.string.filter_mode_only)
        rbOnly.setTextColor(UiColors.TEXT)
        group.addView(rbExtra)
        group.addView(rbOnly)
        group.check(if (cur?.mode == "only") rbOnly.id else rbExtra.id)
        form.addView(group)

        val sv = ScrollView(this)
        sv.addView(form, ViewGroup.LayoutParams(MATCH, WRAP))

        val dlg = AlertDialog.Builder(this, dialogTheme())
            .setTitle(if (cur == null) R.string.filter_dialog_add else R.string.filter_dialog_edit)
            .setView(sv)
            .setPositiveButton(R.string.filter_save, null)
            .setNegativeButton(R.string.cancel, null)
            .create()
        dlg.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE)
        dlg.setOnShowListener {
            dlg.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener {
                val keys = keysEdit.text.toString().trim()
                if (keys.isEmpty()) {
                    Toast.makeText(this, R.string.filter_err_keys, Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                val mode = if (group.checkedRadioButtonId == rbOnly.id) "only" else "extra"
                val rule = FilterRule(
                    cur?.id ?: System.currentTimeMillis(),
                    keys,
                    mode,
                    msgEdit.text.toString().trim(),
                    cur?.enabled ?: true
                )
                val all = FilterStore.load(this).toMutableList()
                val idx = all.indexOfFirst { it.id == rule.id }
                if (idx >= 0) all[idx] = rule else all.add(rule)
                FilterStore.save(this, all)
                render()
                dlg.dismiss()
            }
        }
        dlg.show()
        keysEdit.requestFocus()
    }
}
