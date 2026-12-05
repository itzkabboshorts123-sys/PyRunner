package com.example.pyrunner

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {

    // ====== EITA TUMI BODLAO ======
    private val repoZipUrl =
        "https://codeload.github.com/itzkabboshorts123-sys/my-test-script/zip/refs/heads/main"
    private val scriptName = "main.py"
    // ==============================

    private lateinit var out: TextView
    private lateinit var scroll: ScrollView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        }

        val green = Color.parseColor("#00FF88")
        val bg = Color.parseColor("#0B0F14")

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            setPadding(24, 48, 24, 24)
        }

        val title = TextView(this).apply {
            text = "[ PYRUNNER // CONSOLE ]"
            setTextColor(green)
            typeface = Typeface.MONOSPACE
            textSize = 16f
            gravity = Gravity.CENTER
        }
        root.addView(title)

        scroll = ScrollView(this)
        out = TextView(this).apply {
            setTextColor(Color.WHITE)
            typeface = Typeface.MONOSPACE
            textSize = 12f
            setTextIsSelectable(true)
            setPadding(8, 16, 8, 16)
        }
        scroll.addView(out)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        val input = EditText(this).apply {
            hint = "Type message here..."
            setHintTextColor(Color.GRAY)
            setTextColor(green)
            typeface = Typeface.MONOSPACE
            imeOptions = EditorInfo.IME_ACTION_SEND
            setSingleLine()
        }
        input.setOnEditorActionListener { _, _, _ ->
            val t = input.text.toString()
            if (t.isNotEmpty()) { Bridge.sendInput(t); input.setText("") }
            true
        }
        root.addView(input)

        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val run = Button(this).apply {
            text = "SYNC/RUN"
            setOnClickListener {
                val i = Intent(this@MainActivity, RunnerService::class.java)
                    .putExtra("url", repoZipUrl)
                    .putExtra("script", scriptName)
                startForegroundService(i)
            }
        }
        val clear = Button(this).apply {
            text = "CLEAR"
            setOnClickListener { Bridge.clear(); out.text = "" }
        }
        row.addView(run, LinearLayout.LayoutParams(0, -2, 1f))
        row.addView(clear, LinearLayout.LayoutParams(0, -2, 1f))
        root.addView(row)

        setContentView(root)
    }

    override fun onStart() {
        super.onStart()
        synchronized(Bridge.history) { out.text = Bridge.history.toString() }
        Bridge.listener = { s ->
            out.append(s)
            scroll.post { scroll.fullScroll(ScrollView.FOCUS_DOWN) }
        }
    }

    override fun onStop() {
        Bridge.listener = null
        super.onStop()
    }
}
