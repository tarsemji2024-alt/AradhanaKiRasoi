package com.tarsem.aradhanakirasoi

import android.app.Activity
import android.app.AlertDialog
import android.view.LayoutInflater
import android.widget.EditText

/** "＋ नया आइटम" का डायलॉग (किराना, मैरिज, होम राशन, भोग, टेंट सबमें यही) */
object AddItemDialog {
    fun show(
        a: Activity,
        defaultCat: String,
        defaultUnit: String,
        onAdd: (cat: String, name: String, unit: String, qty: Double, rate: Double) -> Unit
    ) {
        val v = LayoutInflater.from(a).inflate(R.layout.dialog_add_item, null)
        val cat = v.findViewById<EditText>(R.id.add_cat)
        val name = v.findViewById<EditText>(R.id.add_name)
        val unit = v.findViewById<EditText>(R.id.add_unit)
        val qty = v.findViewById<EditText>(R.id.add_qty)
        val rate = v.findViewById<EditText>(R.id.add_rate)
        cat.setText(defaultCat)
        unit.setText(defaultUnit)

        AlertDialog.Builder(a)
            .setTitle("नया आइटम जोड़ें")
            .setView(v)
            .setPositiveButton("जोड़ें") { _, _ ->
                val n = name.text.toString().trim()
                if (n.isEmpty()) {
                    Ui.toast(a, "नाम लिखें")
                    return@setPositiveButton
                }
                val u = unit.text.toString().trim()
                val q = Ui.parse(qty.text.toString())
                onAdd(
                    cat.text.toString().trim(),
                    n,
                    u.ifEmpty { "नग" },
                    if (q > 0) q else 1.0,
                    Ui.parse(rate.text.toString())
                )
            }
            .setNegativeButton("रद्द", null)
            .show()
    }
}
