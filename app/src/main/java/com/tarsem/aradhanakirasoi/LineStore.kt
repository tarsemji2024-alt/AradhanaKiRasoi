package com.tarsem.aradhanakirasoi

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** मैरिज / होम / भोग / टेंट — चारों के रेट और जोड़े हुए आइटम फ़ोन में सेव रखता है। */
class LineStore(ctx: Context, private val key: String) {

    companion object {
        const val MARRIAGE = "marriage"
        const val HOME = "home"
        const val BHOG = "bhog"
        const val TENT = "tent"
        val KEYS = arrayOf(MARRIAGE, HOME, BHOG, TENT)

        private fun defaults(key: String): List<LineItem> = when (key) {
            MARRIAGE -> MarriageData.items()
            HOME -> HomeRationData.items()
            BHOG -> BhogData.items()
            else -> TentData.items()
        }
    }

    private val sp = ctx.applicationContext.getSharedPreferences("line_store_$key", Context.MODE_PRIVATE)
    val items = mutableListOf<LineItem>()

    init {
        load()
    }

    private fun k(cat: String, name: String): String = "$cat|$name"

    private fun load() {
        items.clear()
        val rates = try { JSONObject(sp.getString("rates", "{}") ?: "{}") } catch (_: Exception) { JSONObject() }
        val custom = try { JSONArray(sp.getString("custom", "[]") ?: "[]") } catch (_: Exception) { JSONArray() }

        for (it in defaults(key)) {
            if (rates.has(k(it.cat, it.name))) {
                it.rate = rates.optDouble(k(it.cat, it.name), it.rate)
            }
            items.add(it)
        }
        for (i in 0 until custom.length()) {
            val o = custom.optJSONObject(i) ?: continue
            val name = o.optString("n")
            if (name.isEmpty()) continue
            items.add(
                LineItem(
                    cat = o.optString("c", "अन्य"),
                    name = name,
                    baseQty = o.optDouble("q", 1.0),
                    unit = o.optString("u", "नग"),
                    rate = o.optDouble("r", 0.0),
                    custom = true
                )
            )
        }
    }

    fun save() {
        try {
            val rates = JSONObject()
            val custom = JSONArray()
            for (it in items) {
                if (it.custom) {
                    val o = JSONObject().apply {
                        put("c", it.cat); put("n", it.name); put("q", it.baseQty)
                        put("u", it.unit); put("r", it.rate)
                    }
                    custom.put(o)
                } else {
                    rates.put(k(it.cat, it.name), it.rate)
                }
            }
            sp.edit().putString("rates", rates.toString()).putString("custom", custom.toString()).apply()
        } catch (_: Exception) {}
    }

    fun addCustom(cat: String, name: String, qty: Double, unit: String, rate: Double) {
        items.add(LineItem(cat.ifEmpty { "अन्य" }, name, qty, unit, rate, true))
        save()
    }

    fun removeCustom(it: LineItem) {
        items.remove(it)
        save()
    }

    /** नाम मिलाकर रेट बदलता है; कितने बदले, गिनती लौटाता है */
    fun applyPrices(map: JSONObject): Int {
        var changed = 0
        for (it in items) {
            if (map.has(it.name)) {
                val v = map.optDouble(it.name, 0.0)
                if (v > 0 && it.rate != v) {
                    it.rate = v
                    changed++
                }
            }
        }
        if (changed > 0) save()
        return changed
    }
}
