package com.khedemti.app

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class CrashActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val trace = intent.getStringExtra(EXTRA_TRACE) ?: "Unknown error"

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#F8FAFC"))
            setPadding(40, 64, 40, 40)
        }

        val title = TextView(this).apply {
            text = "Khedemti — Rapport d'erreur"
            textSize = 20f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#1B3A5C"))
        }

        val subtitle = TextView(this).apply {
            text = "Une erreur inattendue s'est produite. Copiez le message ci-dessous pour le support ou redémarrez l'application."
            textSize = 13f
            setTextColor(Color.parseColor("#475569"))
            setPadding(0, 12, 0, 20)
        }

        val btnRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 0, 0, 16)
        }

        val copyBtn = Button(this).apply {
            text = "Copier l'erreur"
            setOnClickListener {
                val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                cm.setPrimaryClip(ClipData.newPlainText("Khedemti Crash", trace))
                Toast.makeText(this@CrashActivity, "Erreur copiée", Toast.LENGTH_SHORT).show()
            }
        }

        val restartBtn = Button(this).apply {
            text = "Redémarrer"
            setOnClickListener {
                val launch = Intent(this@CrashActivity, MainActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                }
                startActivity(launch)
                finish()
            }
        }

        btnRow.addView(copyBtn, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        btnRow.addView(restartBtn, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))

        val traceView = TextView(this).apply {
            text = trace
            textSize = 11f
            typeface = Typeface.MONOSPACE
            setTextColor(Color.parseColor("#991B1B"))
            setBackgroundColor(Color.WHITE)
            setPadding(24, 24, 24, 24)
            setTextIsSelectable(true)
        }

        val scroll = ScrollView(this).apply {
            addView(traceView)
        }

        root.addView(title)
        root.addView(subtitle)
        root.addView(btnRow)
        root.addView(scroll, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))

        setContentView(root)
    }

    companion object {
        const val EXTRA_TRACE = "extra_crash_trace"
    }
}
