package com.tarsem.aradhanakirasoi

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.EditText
import android.widget.GridView
import android.widget.LinearLayout
import android.widget.TextView

/** 🍲 आराधना की रसोई — रेसिपी लिस्ट Activity (अलग फाइल — RecipesActivity.kt) */
class RecipesActivity : Activity() {

    companion object {
        private const val ALL = "सभी"
        private const val FAV = "पसंदीदा ❤️"
    }

    private lateinit var store: RecipeStore
    private var activeCat = ALL
    private lateinit var search: EditText
    private lateinit var chips: LinearLayout
    private lateinit var count: TextView
    private val shown = mutableListOf<Recipe>()
    private lateinit var adapter: BaseAdapter

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        setContentView(R.layout.activity_recipes)
        store = RecipeStore(this)

        Ui.setupTop(this, "🍲 आराधना की रसोई", "+ नई रेसिपी") { addRecipeDialog() }

        search = findViewById(R.id.search)
        chips = findViewById(R.id.chips)
        count = findViewById(R.id.txt_count)
        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, c: Int, d: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, c: Int, d: Int) {}
            override fun afterTextChanged(s: Editable?) { refresh() }
        })

        adapter = object : BaseAdapter() {
            override fun getCount(): Int = shown.size
            override fun getItem(i: Int): Any = shown[i]
            override fun getItemId(i: Int): Long = i.toLong()
            override fun getView(pos: Int, cv: View?, parent: ViewGroup): View {
                val view = cv ?: LayoutInflater.from(this@RecipesActivity).inflate(R.layout.item_recipe, parent, false)
                val r = shown[pos]
                view.findViewById<TextView>(R.id.r_emoji).text = r.emoji
                view.findViewById<TextView>(R.id.r_tag).text = r.cat
                view.findViewById<TextView>(R.id.r_title).text = r.title
                view.findViewById<TextView>(R.id.r_foot).text = "⏱ ${r.time}  |  👥 ${r.serves}"
                val fav = view.findViewById<TextView>(R.id.r_fav)
                fav.text = if (store.isFav(r.id)) "❤️" else "🤍"
                fav.setOnClickListener {
                    store.toggleFav(r.id)
                    refresh()
                }
                return view
            }
        }
        val grid = findViewById<GridView>(R.id.grid)
        grid.adapter = adapter
        grid.setOnItemClickListener { _, _, pos, _ ->
            val i = Intent(this, RecipeDetailActivity::class.java).apply {
                putExtra("id", shown[pos].id)
            }
            startActivity(i)
        }
    }

    override fun onResume() {
        super.onResume()
        store = RecipeStore(this)
        refresh()
    }

    private fun buildChips(all: List<Recipe>) {
        val cats = mutableListOf(ALL, FAV)
        cats.addAll(RecipeData.CATEGORIES)
        for (r in all) if (!cats.contains(r.cat)) cats.add(r.cat)

        chips.removeAllViews()
        for (c in cats) {
            val chip = LayoutInflater.from(this).inflate(R.layout.item_chip, chips, false) as TextView
            chip.text = c
            val on = c == activeCat
            chip.setBackgroundResource(if (on) R.drawable.bg_chip_active else R.drawable.bg_chip)
            chip.setTextColor(if (on) -0x1 else -0xe1ddd3)
            chip.setOnClickListener {
                activeCat = c
                refresh()
            }
            chips.addView(chip)
        }
    }

    private fun refresh() {
        val all = store.all()
        buildChips(all)
        val q = search.text.toString().trim().lowercase()
        shown.clear()
        for (r in all) {
            if (activeCat == FAV && !store.isFav(r.id)) continue
            if (activeCat != ALL && activeCat != FAV && r.cat != activeCat) continue
            if (q.isNotEmpty() && !(r.title.lowercase().contains(q) || r.ing.lowercase().contains(q) || r.cat.lowercase().contains(q))) continue
            shown.add(r)
        }
        count.text = "कुल रेसिपी: ${shown.size}   •   बोलकर सुनने के लिए रेसिपी खोलें 🔊"
        adapter.notifyDataSetChanged()
    }

    private fun addRecipeDialog() {
        val v = LayoutInflater.from(this).inflate(R.layout.dialog_add_recipe, null)
        val title = v.findViewById<EditText>(R.id.in_title)
        val cat = v.findViewById<EditText>(R.id.in_cat)
        val time = v.findViewById<EditText>(R.id.in_time)
        val serves = v.findViewById<EditText>(R.id.in_serves)
        val ing = v.findViewById<EditText>(R.id.in_ing)
        val steps = v.findViewById<EditText>(R.id.in_steps)

        AlertDialog.Builder(this)
            .setTitle("+ नई रेसिपी जोड़ें")
            .setView(v)
            .setPositiveButton("सेव") { _, _ ->
                val t = title.text.toString().trim()
                if (t.isEmpty()) {
                    Ui.toast(this, "रेसिपी का नाम लिखें")
                    return@setPositiveButton
                }
                val c = cat.text.toString().trim()
                val tm = time.text.toString().trim()
                val sv = serves.text.toString().trim()
                store.addCustom(
                    t,
                    c.ifEmpty { "नई रेसिपी" },
                    tm.ifEmpty { "30 मिनट" },
                    sv.ifEmpty { "4 लोग" },
                    ing.text.toString().trim(),
                    steps.text.toString().trim()
                )
                activeCat = ALL
                search.setText("")
                refresh()
                Ui.toast(this, "✅ रेसिपी जुड़ गई")
            }
            .setNegativeButton("रद्द", null)
            .show()
    }
}
