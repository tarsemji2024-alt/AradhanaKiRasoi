package com.tarsem.aradhanakirasoi

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.TextView
import android.widget.Toast
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.roundToLong

/** छोटे-छोटे सहायक काम जो हर स्क्रीन में लगते हैं। */
object Ui {

    fun dp(c: Context, v: Int): Int =
        (v * c.resources.displayMetrics.density).roundToInt()

    /** 5.0 -> "5", 2.5 -> "2.5" */
    fun fmt(v: Double): String {
        val n = (v * 100).roundToLong() / 100.0
        return if (n == floor(n)) n.toLong().toString() else n.toString()
    }

    fun parse(s: String?): Double =
        try {
            s?.trim()?.toDouble() ?: 0.0
        } catch (_: Exception) {
            0.0
        }

    fun toast(c: Context, m: String) {
        Toast.makeText(c, m, Toast.LENGTH_SHORT).show()
    }

    fun alert(c: Context, title: String, msg: String) {
        AlertDialog.Builder(c)
            .setTitle(title)
            .setMessage(msg)
            .setPositiveButton("ठीक है", null)
            .show()
    }

    /** ऊपर की नारंगी पट्टी: ← बटन, शीर्षक, और दाईं तरफ़ का एक्शन बटन */
    fun setupTop(a: Activity, title: String, actionText: String?, action: (() -> Unit)?) {
        a.findViewById<TextView>(R.id.top_title).text = title
        a.findViewById<View>(R.id.btn_back).setOnClickListener { a.finish() }
        val btn = a.findViewById<TextView>(R.id.btn_top_action)
        if (actionText == null) {
            btn.visibility = View.GONE
        } else {
            btn.visibility = View.VISIBLE
            btn.text = actionText
            btn.setOnClickListener { action?.invoke() }
        }
    }

    /** WhatsApp पर लिस्ट भेजना (WhatsApp न हो तो कोई भी शेयर ऐप) */
    fun shareWhatsApp(a: Activity, text: String) {
        try {
            val s = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
                setPackage("com.whatsapp")
            }
            a.startActivity(s)
        } catch (_: Exception) {
            try {
                val s2 = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, text)
                }
                a.startActivity(Intent.createChooser(s2, "शेयर करें"))
            } catch (_: Exception) {
                toast(a, "शेयर नहीं हो सका")
            }
        }
    }
}
