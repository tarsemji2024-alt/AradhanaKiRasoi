package com.tarsem.aradhanakirasoi

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** पसंदीदा ❤️ और ऐप से जोड़ी गई रेसिपियाँ फ़ोन में सेव रखता है। */
class RecipeStore(ctx: Context) {

    private val sp = ctx.applicationContext.getSharedPreferences("recipe_store_v1", Context.MODE_PRIVATE)
    private val favs = mutableSetOf<String>()
    private val custom = mutableListOf<Recipe>()

    init {
        try {
            val f = JSONArray(sp.getString("favs", "[]") ?: "[]")
            for (i in 0 until f.length()) favs.add(f.optString(i))
        } catch (_: Exception) {}
        try {
            val c = JSONArray(sp.getString("custom", "[]") ?: "[]")
            for (i in 0 until c.length()) {
                val o = c.optJSONObject(i) ?: continue
                custom.add(
                    Recipe(
                        id = o.optString("id"),
                        title = o.optString("t"),
                        cat = o.optString("c", "नई रेसिपी"),
                        emoji = o.optString("e", "🍽️"),
                        time = o.optString("tm", "30 मिनट"),
                        serves = o.optString("s", "4 लोग"),
                        ing = o.optString("i"),
                        steps = o.optString("st"),
                        custom = true
                    )
                )
            }
        } catch (_: Exception) {}
    }

    private fun save() {
        try {
            val f = JSONArray().apply { favs.forEach { put(it) } }
            val c = JSONArray().apply {
                custom.forEach { r ->
                    put(JSONObject().apply {
                        put("id", r.id); put("t", r.title); put("c", r.cat); put("e", r.emoji)
                        put("tm", r.time); put("s", r.serves); put("i", r.ing); put("st", r.steps)
                    })
                }
            }
            sp.edit().putString("favs", f.toString()).putString("custom", c.toString()).apply()
        } catch (_: Exception) {}
    }

    fun all(): List<Recipe> = custom + RecipeData.all()

    fun find(id: String?): Recipe? = all().firstOrNull { it.id == id }

    fun isFav(id: String): Boolean = favs.contains(id)

    fun toggleFav(id: String): Boolean {
        val now = if (favs.contains(id)) {
            favs.remove(id)
            false
        } else {
            favs.add(id)
            true
        }
        save()
        return now
    }

    fun addCustom(title: String, cat: String, time: String, serves: String, ing: String, steps: String) {
        custom.add(0, Recipe("c_${System.currentTimeMillis()}", title, cat, "🍽️", time, serves, ing, steps, true))
        save()
    }

    fun deleteCustom(id: String) {
        custom.removeAll { it.id == id }
        favs.remove(id)
        save()
    }
}
