package com.tarsem.aradhanakirasoi

import android.app.Activity
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.TextView
import kotlin.math.roundToLong

/** मैरिज / होम राशन / भोग — तीनों का साझा बेस ढाँचा (Kotlin)। */
abstract class EventBaseActivity : Activity() {

    protected abstract fun key(): String
    protected abstract fun title(): String
    protected abstract fun baseCount(): Int
    protected abstract fun unitLabel(): String
    protected abstract fun presets(): IntArray

    private lateinit var store: LineStore
    private lateinit var guests: EditText
    private lateinit var totalTxt: TextView
    private lateinit var summary: TextView
    private val shown = mutableListOf<Any>()
    private lateinit var adapter: RowAdapter
    private var lastTotal = 0.0

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        setContentView(R.layout.activity_event)
        store = LineStore(this, key())

        Ui.setupTop(this, title(), "＋ नया") { addItem() }

        findViewById<TextView>(R.id.txt_count_label).text = "${unitLabel()}:"
        totalTxt = findViewById(R.id.txt_total)
        summary = findViewById(R.id.txt_summary)
        findViewById<View>(R.id.btn_clear).visibility = View.GONE

        guests = findViewById(R.id.guests)
        guests.setText(baseCount().toString())
        guests.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, c: Int, d: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, c: Int, d: Int) {}
            override fun afterTextChanged(s: Editable?) { rebuild() }
        })

        val box = findViewById<LinearLayout>(R.id.presets)
        for (p in presets()) {
            val chip = LayoutInflater.from(this).inflate(R.layout.item_chip, box, false) as TextView
            chip.text = "$p ${unitLabel()}"
            chip.setOnClickListener { guests.setText(p.toString()) }
            box.addView(chip)
        }

        adapter = RowAdapter(this, shown) { o, v -> bindRow(o as LineItem, v) }
        val lv = findViewById<ListView>(R.id.list)
        lv.adapter = adapter
        lv.setOnItemClickListener { _, _, pos, _ ->
            val o = shown[pos]
            if (o is LineItem) edit(o)
        }

        findViewById<View>(R.id.btn_share).setOnClickListener { share() }
        rebuild()
    }

    private fun count(): Double {
        val g = Ui.parse(guests.text.toString())
        return if (g >= 1) g else baseCount().toDouble()
    }

    private fun factor(): Double = count() / baseCount()

    private fun bindRow(item: LineItem, v: RowAdapter.Views) {
        val q = item.baseQty * factor()
        val amt = q * item.rate
        v.check.visibility = View.GONE
        v.card.setBackgroundResource(R.drawable.bg_card)
        v.name.text = item.name
        var line = Ui.fmt(q) + " " + item.unit + if (item.rate > 0) "  ×  ₹" + Ui.fmt(item.rate) else "  •  रेट भरें"
        if (amt > 0) line += "  =  ₹" + amt.roundToLong()
        v.sub.text = line
        v.edit.setOnClickListener { edit(item) }
    }

    private fun rebuild() {
        val groups = linkedMapOf<String, MutableList<LineItem>>()
        var total = 0.0
        val f = factor()
        for (it in store.items) {
            groups.getOrPut(it.cat) { mutableListOf() }.add(it)
            total += it.baseQty * f * it.rate
        }
        shown.clear()
        for ((cat, list) in groups) {
            shown.add(cat)
            shown.addAll(list)
        }
        lastTotal = total
        totalTxt.text = "${Ui.fmt(count())} ${unitLabel()} का अनुमानित कुल खर्च: ₹${total.roundToLong()}"
        summary.text = "कुल खर्च: ₹${total.roundToLong()}"
        adapter.notifyDataSetChanged()
    }

    private fun edit(it: LineItem) {
        EditDialog.show(
            this, it.name, null, 0.0, "रेट ₹ प्रति ${it.unit}", it.rate,
            onSave = { _, rate ->
                it.rate = rate
                store.save()
                rebuild()
            },
            onDelete = if (it.custom) { { store.removeCustom(it); rebuild() } } else null
        )
    }

    private fun addItem() {
        AddItemDialog.show(this, "अन्य", "किलो") { cat, name, unit, qty, rate ->
            store.addCustom(cat, name, qty, unit, rate)
            rebuild()
        }
    }

    private fun share() {
        val f = factor()
        val sb = StringBuilder("*${title()} — आराधना की रसोई*\n")
        sb.append("संख्या: *${Ui.fmt(count())} ${unitLabel()}*\n\n")
        for (it in store.items) {
            val q = it.baseQty * f
            val amt = q * it.rate
            sb.append("• ${it.name}: *${Ui.fmt(q)} ${it.unit}*")
            if (amt > 0) sb.append(" (₹${amt.roundToLong()})")
            sb.append("\n")
        }
        if (lastTotal > 0) sb.append("\n*कुल अनुमानित खर्च: ₹${lastTotal.roundToLong()}*")
        Ui.shareWhatsApp(this, sb.toString())
    }
}
