package com.tarsem.aradhanakirasoi

import android.app.Activity
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ListView
import android.widget.Spinner
import android.widget.TextView
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.roundToLong

/** ⛺ टेंट हाउस कैलकुलेटर Activity (अलग फाइल — TentActivity.kt) */
class TentActivity : Activity() {

    private lateinit var store: LineStore
    private lateinit var wIn: EditText
    private lateinit var lIn: EditText
    private lateinit var totalTxt: TextView
    private lateinit var summary: TextView
    private val shown = mutableListOf<Any>()
    private lateinit var adapter: RowAdapter
    private var lastTotal = 0.0

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        try {
            setContentView(R.layout.activity_tent)
            store = LineStore(this, LineStore.TENT)

            Ui.setupTop(this, "⛺ टेंट हाउस कैलकुलेटर", "＋ नया") { addItem() }

            wIn = findViewById(R.id.tent_w)
            lIn = findViewById(R.id.tent_l)
            totalTxt = findViewById(R.id.txt_total)
            summary = findViewById(R.id.txt_summary)
            findViewById<View>(R.id.btn_clear)?.visibility = View.GONE

            val tw = object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, a: Int, c: Int, d: Int) {}
                override fun onTextChanged(s: CharSequence?, a: Int, c: Int, d: Int) {}
                override fun afterTextChanged(s: Editable?) { rebuild() }
            }
            wIn.addTextChangedListener(tw)
            lIn.addTextChangedListener(tw)

            val preset = findViewById<Spinner>(R.id.preset)
            val spAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, TentData.PRESET_LABELS)
            spAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            preset.adapter = spAdapter
            preset.setSelection(TentData.DEFAULT_PRESET, false)
            preset.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(p: AdapterView<*>?, v: View?, pos: Int, id: Long) {
                    if (pos in TentData.PRESET_W.indices) {
                        wIn.setText(TentData.PRESET_W[pos].toString())
                        lIn.setText(TentData.PRESET_L[pos].toString())
                    }
                }
                override fun onNothingSelected(p: AdapterView<*>?) {}
            }
            wIn.setText(TentData.PRESET_W[TentData.DEFAULT_PRESET].toString())
            lIn.setText(TentData.PRESET_L[TentData.DEFAULT_PRESET].toString())

            adapter = RowAdapter(this, shown) { o, v -> bindRow(o as LineItem, v) }
            val lv = findViewById<ListView>(R.id.list)
            lv.adapter = adapter
            lv.setOnItemClickListener { _, _, pos, _ ->
                val o = shown.getOrNull(pos)
                if (o is LineItem) edit(o)
            }

            findViewById<View>(R.id.btn_share)?.setOnClickListener { share() }
            rebuild()
        } catch (e: Exception) {
            Ui.toast(this, "Tent error: ${e.message}")
            finish()
        }
    }

    private fun width(): Double = max(5.0, orDefault(Ui.parse(wIn.text.toString()), 10.0))
    private fun length(): Double = max(5.0, orDefault(Ui.parse(lIn.text.toString()), 10.0))
    private fun orDefault(v: Double, d: Double): Double = if (v > 0) v else d
    private fun factor(): Double = (width() * length()) / 100.0
    private fun qtyOf(it: LineItem): Long = max(1L, ceil(it.baseQty * factor()).toLong())

    private fun bindRow(item: LineItem, v: RowAdapter.Views) {
        val q = qtyOf(item)
        val amt = q * item.rate
        v.check.visibility = View.GONE
        v.card.setBackgroundResource(R.drawable.bg_card)
        v.name.text = item.name
        var line = "$q ${item.unit}" + if (item.rate > 0) "  ×  ₹" + Ui.fmt(item.rate) else "  •  किराया भरें"
        if (amt > 0) line += "  =  ₹" + amt.roundToLong()
        v.sub.text = line
        v.edit.setOnClickListener { edit(item) }
    }

    private fun rebuild() {
        if (!::adapter.isInitialized) return
        shown.clear()
        var last: String? = null
        var total = 0.0
        for (it in store.items) {
            if (it.cat != last) {
                shown.add(it.cat)
                last = it.cat
            }
            shown.add(it)
            total += qtyOf(it) * it.rate
        }
        lastTotal = total
        val area = width() * length()
        totalTxt.text = "टेंट साइज: ${Ui.fmt(width())}x${Ui.fmt(length())} ft (${area.roundToLong()} वर्ग फुट) • कुल किराया: ₹${total.roundToLong()}"
        summary.text = "कुल किराया: ₹${total.roundToLong()}"
        adapter.notifyDataSetChanged()
    }

    private fun edit(it: LineItem) {
        EditDialog.show(
            this, it.name, null, 0.0, "किराया ₹ प्रति ${it.unit}", it.rate,
            onSave = { _, rate ->
                it.rate = rate
                store.save()
                rebuild()
            },
            onDelete = if (it.custom) { { store.removeCustom(it); rebuild() } } else null
        )
    }

    private fun addItem() {
        AddItemDialog.show(this, "अन्य सामान", "नग") { cat, name, unit, qty, rate ->
            store.addCustom(cat, name, qty, unit, rate)
            rebuild()
        }
    }

    private fun share() {
        val area = width() * length()
        val sb = StringBuilder("*⛺ टेंट हाउस सामान लिस्ट — आराधना की रसोई*\n")
        sb.append("साइज: *${Ui.fmt(width())}x${Ui.fmt(length())} फीट (${area.roundToLong()} वर्ग फुट)*\n\n")
        for (it in store.items) {
            val q = qtyOf(it)
            val amt = q * it.rate
            sb.append("• ${it.name}: *$q ${it.unit}*")
            if (amt > 0) sb.append(" (₹${amt.roundToLong()})")
            sb.append("\n")
        }
        if (lastTotal > 0) sb.append("\n*कुल अनुमानित किराया: ₹${lastTotal.roundToLong()}*")
        Ui.shareWhatsApp(this, sb.toString())
    }
}
