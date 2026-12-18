package com.tarsem.aradhanakirasoi

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** किराना लिस्ट का सेव/लोड: चुनाव, मात्रा, रेट और अपने जोड़े आइटम फ़ोन में रखता है। */
class KiranaStore(ctx: Context) {

    data class Row(
        var cat: String,
        var name: String,
        var unit: String,
        var qty: Double,
        var rate: Double,
        var sel: Boolean = false,
        var custom: Boolean = false
    )

    private val sp = ctx.applicationContext.getSharedPreferences("kirana_store_v1", Context.MODE_PRIVATE)
    val rows = mutableListOf<Row>()

    init {
        load()
    }

    private fun key(cat: String, name: String): String = "$cat|$name"

    private fun load() {
        rows.clear()
        val vals = try { JSONObject(sp.getString("vals", "{}") ?: "{}") } catch (_: Exception) { JSONObject() }
        val custom = try { JSONArray(sp.getString("custom", "[]") ?: "[]") } catch (_: Exception) { JSONArray() }

        for (it in KiranaCatalog.all()) {
            val r = Row(it.cat, it.name, it.unit, it.qty, it.rate)
            val v = vals.optJSONObject(key(it.cat, it.name))
            if (v != null) {
                r.sel = v.optBoolean("s", false)
                r.qty = v.optDouble("q", it.qty)
                r.rate = v.optDouble("r", it.rate)
            }
            rows.add(r)
        }
        for (i in 0 until custom.length()) {
            val o = custom.optJSONObject(i) ?: continue
            val name = o.optString("n")
            if (name.isEmpty()) continue
            rows.add(
                Row(
                    cat = o.optString("c", "मेरे जोड़े आइटम"),
                    name = name,
                    unit = o.optString("u", "नग"),
                    qty = o.optDouble("q", 1.0),
                    rate = o.optDouble("r", 0.0),
                    sel = o.optBoolean("s", false),
                    custom = true
                )
            )
        }
    }

    fun save() {
        try {
            val vals = JSONObject()
            val custom = JSONArray()
            for (r in rows) {
                if (r.custom) {
                    val o = JSONObject().apply {
                        put("c", r.cat); put("n", r.name); put("u", r.unit)
                        put("q", r.qty); put("r", r.rate); put("s", r.sel)
                    }
                    custom.put(o)
                } else {
                    val v = JSONObject().apply {
                        put("s", r.sel); put("q", r.qty); put("r", r.rate)
                    }
                    vals.put(key(r.cat, r.name), v)
                }
            }
            sp.edit().putString("vals", vals.toString()).putString("custom", custom.toString()).apply()
        } catch (_: Exception) {}
    }

    fun addCustom(cat: String, name: String, unit: String, qty: Double, rate: Double) {
        rows.add(Row(cat.ifEmpty { "मेरे जोड़े आइटम" }, name, unit, qty, rate, sel = true, custom = true))
        save()
    }

    fun removeCustom(r: Row) {
        rows.remove(r)
        save()
    }

    fun clearSelection() {
        rows.forEach { it.sel = false }
        save()
    }

    /** prices.json के "items" वाले हिस्से से नाम मिलाकर रेट बदलता है। कितने बदले, गिनती लौटाता है। */
    fun applyPricesJson(json: String): Int {
        var changed = 0
        try {
            val map = JSONObject(json)
            for (r in rows) {
                if (map.has(r.name)) {
                    val v = map.optDouble(r.name, 0.0)
                    if (v > 0 && r.rate != v) {
                        r.rate = v
                        changed++
                    }
                }
            }
            if (changed > 0) save()
        } catch (_: Exception) {}
        return changed
    }
}
