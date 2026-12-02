package com.linkkey.keyboard

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import android.widget.*

class MainActivity : Activity() {
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val p = (24 * resources.displayMetrics.density).toInt()
        val l = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(p, p * 2, p, p) }
        l.addView(TextView(this).apply { text = "LinkKey"; textSize = 32f })
        l.addView(TextView(this).apply {
            text = "A keyboard that translates what you type. Works in WhatsApp, Instagram, X, Threads, Snapchat and every other app.\n\n" +
                "Step 1: turn LinkKey on.\nStep 2: switch to it.\nStep 3: type, pick a language, tap Translate."
            textSize = 16f; setPadding(0, p / 2, 0, p / 2)
        })
        l.addView(Button(this).apply { text = "1. Turn on LinkKey"
            setOnClickListener { startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) } })
        l.addView(Button(this).apply { text = "2. Switch to LinkKey"
            setOnClickListener { (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager).showInputMethodPicker() } })
        l.addView(EditText(this).apply { hint = "3. Test typing here" })
        setContentView(ScrollView(this).apply { addView(l) })
    }
}
