package com.tarsem.aradhanakirasoi

import android.app.Activity
import android.app.AlertDialog
import android.view.LayoutInflater
import android.view.View
import android.widget.EditText

/** मात्रा / रेट बदलने का डायलॉग। qtyHint = null हो तो मात्रा वाला खाना नहीं दिखता (सिर्फ़ रेट)। */
object EditDialog {
    fun show(
        a: Activity,
        title: String,
        qtyHint: String?,
        qty: Double,
        rateHint: String,
        rate: Double,
        onSave: (qty: Double, rate: Double) -> Unit,
        onDelete: (() -> Unit)? = null
    ) {
        val v = LayoutInflater.from(a).inflate(R.layout.dialog_edit_item, null)
        val eq = v.findViewById<EditText>(R.id.ed_qty)
        val er = v.findViewById<EditText>(R.id.ed_rate)
        if (qtyHint == null) {
            eq.visibility = View.GONE
        } else {
            eq.hint = qtyHint
            if (qty > 0) eq.setText(Ui.fmt(qty))
        }
        er.hint = rateHint
        if (rate > 0) er.setText(Ui.fmt(rate))

        val b = AlertDialog.Builder(a)
            .setTitle(title)
            .setView(v)
            .setPositiveButton("सेव") { _, _ ->
                onSave(Ui.parse(eq.text.toString()), Ui.parse(er.text.toString()))
            }
            .setNegativeButton("रद्द", null)
        if (onDelete != null) {
            b.setNeutralButton("हटाएँ") { _, _ -> onDelete() }
        }
        b.show()
    }
}
