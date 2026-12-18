package com.tarsem.aradhanakirasoi

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.widget.ListView
import android.widget.TextView
import org.json.JSONObject

/** 💰 नई प्राइस Activity (अलग फाइल — NewPriceActivity.kt) */
class NewPriceActivity : Activity() {

    companion object {
        const val URL = "https://raw.githubusercontent.com/tarsemji2024-alt/AradhanaKiRasoi/main/prices.json"
    }

    data class PriceRow(val name: String, val rate: Double)

    private lateinit var txtUpdated: TextView
    private lateinit var txtNote: TextView
    private val shown = mutableListOf<Any>()
    private lateinit var adapter: RowAdapter
    private var fetchedItems: JSONObject? = null
    private var fetchedNote: String = ""

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        setContentView(R.layout.activity_new_price)

        Ui.setupTop(this, "💰 नई प्राइस लिस्ट", null, null)

        txtUpdated = findViewById(R.id.txt_price_updated)
        txtNote = findViewById(R.id.txt_price_note)

        adapter = RowAdapter(this, shown) { o, v ->
            val item = o as PriceRow
            v.check.visibility = View.GONE
            v.edit.visibility = View.GONE
            v.card.setBackgroundResource(R.drawable.bg_card)
            v.name.text = item.name
            v.sub.text = "नया सरकारी / बाजार रेट: ₹${Ui.fmt(item.rate)}"
        }
        findViewById<ListView>(R.id.list_prices).adapter = adapter

        findViewById<View>(R.id.btn_fetch_prices).setOnClickListener { fetchPrices() }
        findViewById<View>(R.id.btn_apply_prices).setOnClickListener { applyPrices() }

        fetchPrices()
    }

    private fun fetchPrices() {
        txtNote.text = "GitHub से नई रेट लिस्ट मँगा रहे हैं…"
        Net.get(this, "$URL?t=${System.currentTimeMillis()}") { text, err ->
            if (err != null || text == null) {
                txtNote.text = "नई प्राइस नहीं आ सकी। इंटरनेट चालू करके दोबारा कोशिश करें।"
                return@get
            }
            try {
                val root = JSONObject(text)
                val items = root.optJSONObject("items")
                if (items == null || items.length() == 0) {
                    txtNote.text = "prices.json में कोई नया रेट नहीं मिला।"
                    return@get
                }
                fetchedItems = items
                fetchedNote = root.optString("note", "")
                txtUpdated.text = "रेट अपडेट (${root.optString("updated", "नया")}) • ${items.length()} आइटम"
                txtNote.text = fetchedNote.ifEmpty { "नीचे दिए गए नए रेट सभी लिस्ट में लगाने के लिए हरा बटन दबाएँ।" }

                shown.clear()
                shown.add("नए अपडेटेड रेट (${items.length()} आइटम)")
                val keys = items.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    shown.add(PriceRow(k, items.optDouble(k, 0.0)))
                }
                adapter.notifyDataSetChanged()
            } catch (_: Exception) {
                txtNote.text = "prices.json पढ़ी नहीं जा सकी।"
            }
        }
    }

    private fun applyPrices() {
        val items = fetchedItems
        if (items == null) {
            Ui.toast(this, "पहले रेट लोड करें!")
            return
        }
        var n = KiranaStore(this).applyPricesJson(items.toString())
        for (key in LineStore.KEYS) {
            n += LineStore(this, key).applyPrices(items)
        }
        Ui.alert(this, "✅ $n आइटम के रेट अपडेट हुए", fetchedNote.ifEmpty { "सभी लिस्ट में नए रेट लागू कर दिए गए हैं।" })
    }
}
