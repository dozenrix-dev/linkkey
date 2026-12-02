package com.linkkey.keyboard

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.inputmethodservice.InputMethodService
import android.view.View
import android.widget.*
import com.google.mlkit.nl.translate.*
import java.util.Locale

class TranslateKeyboard : InputMethodService() {
    private var src = TranslateLanguage.ENGLISH
    private var tgt = "roman-ur"
    private var shift = false
    private var symbols = false
    private var status: TextView? = null

    private val special = mapOf("roman-ur" to "Roman Urdu", "hinglish" to "Hinglish")
    private fun name(c: String) = special[c] ?: Locale(c).getDisplayLanguage(Locale.ENGLISH).ifEmpty { c }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun bg(color: Int) = GradientDrawable().apply { setColor(color); cornerRadius = dp(8).toFloat() }

    private fun btn(label: String, w: Float, color: Int = 0xFF343B4F.toInt(), fg: Int = Color.WHITE,
                    size: Float = 18f, onTap: () -> Unit) = Button(this).apply {
        text = label; isAllCaps = false; textSize = size; setTextColor(fg); background = bg(color)
        stateListAnimator = null; minHeight = 0; minimumHeight = 0; setPadding(0, 0, 0, 0)
        layoutParams = LinearLayout.LayoutParams(0, dp(46), w).apply { setMargins(dp(2), dp(3), dp(2), dp(3)) }
        setOnClickListener { onTap() }
    }
    private fun spacer(w: Float) = View(this).apply { layoutParams = LinearLayout.LayoutParams(0, 1, w) }
    private fun row(views: List<View>) = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        layoutParams = LinearLayout.LayoutParams(-1, -2)
        views.forEach { addView(it) }
    }
    private fun root() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL; setBackgroundColor(0xFF1B1F2A.toInt()); setPadding(dp(4), dp(4), dp(4), dp(6))
    }
    private fun refresh() = setInputView(buildKeys())

    override fun onCreateInputView(): View = buildKeys()

    private fun buildKeys(): View {
        val r = root()
        r.addView(row(listOf(
            btn(name(src), 1f, size = 14f) { showPicker(true) },
            btn(name(tgt), 1.3f, size = 14f) { showPicker(false) },
            btn("Translate", 1.3f, 0xFFFCA311.toInt(), 0xFF14213D.toInt(), 15f) { translate() })))
        status = TextView(this).apply {
            textSize = 12f; setTextColor(0xFF9AA4BF.toInt()); setPadding(dp(8), 0, 0, dp(2))
            text = "Type, pick the target language, tap Translate"
        }
        r.addView(status)

        fun letters(s: String): List<View> = s.map { c ->
            val ch = if (shift && !symbols) c.uppercaseChar().toString() else c.toString()
            btn(ch, 1f) { type(ch) }
        }
        val r1 = if (symbols) "1234567890" else "qwertyuiop"
        val r2 = if (symbols) "@#&_-+()/=" else "asdfghjkl"
        val r3 = if (symbols) ":;!?\"'*%" else "zxcvbnm"
        r.addView(row(letters(r1)))
        r.addView(row(if (symbols) letters(r2) else listOf(spacer(.5f)) + letters(r2) + spacer(.5f)))
        r.addView(row(
            listOf(btn(if (shift) "⬆" else "⇧", 1.5f) { shift = !shift; refresh() }) + letters(r3) +
                btn("⌫", 1.5f) { backspace() }))
        r.addView(row(listOf(
            btn(if (symbols) "ABC" else "123", 1.4f, size = 14f) { symbols = !symbols; refresh() },
            btn(",", 1f) { type(",") },
            btn("space", 5f, size = 14f) { type(" ") },
            btn(".", 1f) { type(".") },
            btn("⏎", 1.4f) { if (!sendDefaultEditorAction(true)) currentInputConnection?.commitText("\n", 1) })))
        return r
    }

    private fun showPicker(forSource: Boolean) {
        val codes = (if (forSource) emptyList() else special.keys.toList()) +
            TranslateLanguage.getAllLanguages().sortedBy { name(it) }
        val list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        codes.chunked(3).forEach { ch ->
            val views = ch.map { c ->
                btn(name(c), 1f, size = 14f) { if (forSource) src = c else tgt = c; refresh() }
            } + List(3 - ch.size) { spacer(1f) }
            list.addView(row(views))
        }
        val r = root()
        r.addView(btn("Back", 1f) { refresh() }.apply { layoutParams = LinearLayout.LayoutParams(-1, dp(44)) })
        r.addView(ScrollView(this).apply { addView(list); layoutParams = LinearLayout.LayoutParams(-1, dp(240)) })
        setInputView(r)
    }

    private fun type(s: String) {
        currentInputConnection?.commitText(s, 1)
        if (shift) { shift = false; refresh() }
    }

    private fun backspace() {
        val ic = currentInputConnection ?: return
        if (ic.getSelectedText(0).isNullOrEmpty()) ic.deleteSurroundingText(1, 0) else ic.commitText("", 1)
    }

    private fun translate() {
        val text = currentInputConnection?.getTextBeforeCursor(1000, 0)?.toString().orEmpty()
        if (text.isBlank()) { status?.text = "Type something first"; return }
        val roman = tgt in special
        val real = if (roman) TranslateLanguage.HINDI else tgt
        if (real == src) { status?.text = "Pick two different languages"; return }
        status?.text = "Translating… (first time per language downloads about 30 MB)"
        val t = Translation.getClient(TranslatorOptions.Builder().setSourceLanguage(src).setTargetLanguage(real).build())
        t.downloadModelIfNeeded()
            .addOnSuccessListener {
                t.translate(text).addOnSuccessListener { out ->
                    val ic = currentInputConnection
                    ic?.deleteSurroundingText(text.length, 0)
                    ic?.commitText(if (roman) Translit.roman(out) else out, 1)
                    status?.text = "Done. Works offline now for this language."
                    t.close()
                }.addOnFailureListener { status?.text = "Could not translate"; t.close() }
            }
            .addOnFailureListener { status?.text = "Connect to the internet once to download this language"; t.close() }
    }
}
