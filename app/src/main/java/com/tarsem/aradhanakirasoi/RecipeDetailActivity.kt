package com.tarsem.aradhanakirasoi

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.View
import android.widget.TextView
import java.util.Locale

/** एक रेसिपी की पूरी जानकारी, विधि व TTS बोलकर सुनना (Kotlin)। */
class RecipeDetailActivity : Activity() {

    private lateinit var store: RecipeStore
    private lateinit var recipe: Recipe
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private lateinit var favBtn: TextView

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        setContentView(R.layout.activity_recipe_detail)
        store = RecipeStore(this)
        val found = store.find(intent.getStringExtra("id"))
        if (found == null) {
            finish()
            return
        }
        recipe = found

        Ui.setupTop(this, "रेसिपी", if (recipe.custom) "🗑 हटाएँ" else null) { confirmDelete() }

        findViewById<TextView>(R.id.d_emoji).text = recipe.emoji
        findViewById<TextView>(R.id.d_title).text = recipe.title
        findViewById<TextView>(R.id.d_meta).text = "${recipe.cat} • ${recipe.time} • ${recipe.serves}"
        findViewById<TextView>(R.id.d_ing).text = recipe.ing.ifEmpty { "—" }
        findViewById<TextView>(R.id.d_steps).text = recipe.steps.ifEmpty { "—" }

        favBtn = findViewById(R.id.btn_fav)
        showFav()
        favBtn.setOnClickListener {
            store.toggleFav(recipe.id)
            showFav()
        }

        tts = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val r = tts?.setLanguage(Locale("hi", "IN")) ?: TextToSpeech.LANG_NOT_SUPPORTED
                ttsReady = (r != TextToSpeech.LANG_MISSING_DATA && r != TextToSpeech.LANG_NOT_SUPPORTED)
            }
        }
        findViewById<View>(R.id.btn_speak).setOnClickListener { speak() }
        findViewById<View>(R.id.btn_stop).setOnClickListener { tts?.stop() }
        findViewById<View>(R.id.btn_share).setOnClickListener {
            Ui.shareWhatsApp(
                this,
                "*${recipe.emoji} ${recipe.title}* — आराधना की रसोई\n${recipe.cat} • ${recipe.time} • ${recipe.serves}" +
                        "\n\n*सामग्री:*\n${recipe.ing}\n\n*बनाने की विधि:*\n${recipe.steps}"
            )
        }
    }

    private fun showFav() {
        favBtn.text = if (store.isFav(recipe.id)) "❤️" else "🤍"
    }

    private fun speak() {
        if (!ttsReady) {
            Ui.alert(
                this,
                "आवाज़ उपलब्ध नहीं",
                "फ़ोन में हिंदी बोलने वाली आवाज़ नहीं मिली। फ़ोन की सेटिंग → भाषा → टेक्स्ट-टू-स्पीच में हिंदी डाउनलोड करें।"
            )
            return
        }
        var text = "${recipe.title}. सामग्री: ${recipe.ing}. बनाने की विधि: ${recipe.steps}"
        val max = TextToSpeech.getMaxSpeechInputLength()
        if (text.length > max) text = text.substring(0, max - 1)
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "recipe")
    }

    private fun confirmDelete() {
        AlertDialog.Builder(this)
            .setTitle("रेसिपी हटाएँ?")
            .setMessage(recipe.title)
            .setPositiveButton("हटाएँ") { _, _ ->
                store.deleteCustom(recipe.id)
                finish()
            }
            .setNegativeButton("रद्द", null)
            .show()
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
