package com.tarsem.aradhanakirasoi

import android.app.Activity
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.ListView
import android.widget.TextView
import kotlin.math.roundToLong

/** 🛒 किराना लिस्ट Activity (अलग फाइल — KiranaActivity.kt) */
class KiranaActivity : Activity() {

    private lateinit var store: KiranaStore
    private val shown = mutableListOf<Any>()
    private lateinit var adapter: RowAdapter
    private lateinit var search: EditText
    private lateinit var summary: TextView

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        setContentView(R.layout.activity_kirana)
        store = KiranaStore(this)

        Ui.setupTop(this, "🛒 किराना लिस्ट", "＋ नया") { addItem() }

        search = findViewById(R.id.search)
        summary = findViewById(R.id.txt_summary)
        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, c: Int, d: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, c: Int, d: Int) {}
            override fun afterTextChanged(s: Editable?) { rebuild() }
        })

        adapter = RowAdapter(this, shown) { o, v -> bindRow(o as KiranaStore.Row, v) }
        val lv = findViewById<ListView>(R.id.list)
        lv.adapter = adapter
        lv.setOnItemClickListener { _, _, pos, _ ->
            val o = shown[pos]
            if (o is KiranaStore.Row) {
                o.sel = !o.sel
                store.save()
                refresh()
            }
        }

        findViewById<View>(R.id.btn_clear).setOnClickListener {
            store.clearSelection()
            refresh()
        }
        findViewById<View>(R.id.btn_share).setOnClickListener { share() }
        rebuild()
    }

    private fun bindRow(r: KiranaStore.Row, v: RowAdapter.Views) {
        v.check.visibility = View.VISIBLE
        v.check.text = if (r.sel) "✅" else "⬜"
        v.card.setBackgroundResource(if (r.sel) R.drawable.bg_card_selected else R.drawable.bg_card)
        v.name.text = r.name
        val sub = r.qty * r.rate
        var line = Ui.fmt(r.qty) + " " + r.unit + if (r.rate > 0) "  ×  ₹" + Ui.fmt(r.rate) else "  •  रेट भरें"
        if (sub > 0) line += "  =  ₹" + sub.roundToLong()
        v.sub.text = line
        v.edit.setOnClickListener { edit(r) }
    }

    private fun rebuild() {
        val q = search.text.toString().trim().lowercase()
        shown.clear()
        var last: String? = null
        for (r in store.rows) {
            if (q.isNotEmpty() && !r.name.lowercase().contains(q) && !r.cat.lowercase().contains(q)) continue
            if (r.cat != last) {
                shown.add(r.cat)
                last = r.cat
            }
            shown.add(r)
        }
        refresh()
    }

    private fun refresh() {
        var cnt = 0
        var amt = 0.0
        for (r in store.rows) {
            if (r.sel && r.qty > 0) {
                cnt++
                amt += r.qty * r.rate
            }
        }
        summary.text = "चुने: $cnt  •  ₹${amt.roundToLong()}"
        adapter.notifyDataSetChanged()
    }

    private fun edit(r: KiranaStore.Row) {
        EditDialog.show(
            this, r.name, "मात्रा (${r.unit})", r.qty, "रेट ₹ प्रति ${r.unit}", r.rate,
            onSave = { qty, rate ->
                r.qty = qty
                r.rate = rate
                if (qty > 0) r.sel = true
                store.save()
                refresh()
            },
            onDelete = if (r.custom) { { store.removeCustom(r); rebuild() } } else null
        )
    }

    private fun addItem() {
        AddItemDialog.show(this, "मेरे जोड़े आइटम", "किलो") { cat, name, unit, qty, rate ->
            store.addCustom(cat, name, unit, qty, rate)
            search.setText("")
            rebuild()
        }
    }

    private fun share() {
        val sb = StringBuilder("🛒 *किराना सामान लिस्ट — आराधना की रसोई*\n\n")
        var i = 0
        var total = 0.0
        for (r in store.rows) {
            if (!r.sel || r.qty <= 0) continue
            i++
            val amt = r.qty * r.rate
            total += amt
            sb.append("$i. ${r.name}: *${Ui.fmt(r.qty)} ${r.unit}*")
            if (r.rate > 0) sb.append(" (₹${Ui.fmt(r.rate)}/${r.unit} = ₹${amt.roundToLong()})")
            sb.append("\n")
        }
        if (i == 0) {
            Ui.toast(this, "पहले कम से कम एक आइटम टिक करें!")
            return
        }
        if (total > 0) sb.append("\n*कुल अनुमानित खर्च: ₹${total.roundToLong()}*")
        Ui.shareWhatsApp(this, sb.toString())
    }
}
