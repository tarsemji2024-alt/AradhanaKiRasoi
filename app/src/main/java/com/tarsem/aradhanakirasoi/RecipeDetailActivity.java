package com.tarsem.aradhanakirasoi;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.widget.TextView;

import java.util.Locale;

/** एक रेसिपी की पूरी जानकारी: सामग्री, विधि, 🔊 बोलकर सुनना, ❤️ पसंदीदा और WhatsApp शेयर। */
public class RecipeDetailActivity extends Activity {

    private RecipeStore store;
    private Recipe recipe;
    private TextToSpeech tts;
    private boolean ttsReady = false;
    private TextView favBtn;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_recipe_detail);
        store = new RecipeStore(this);
        recipe = store.find(getIntent().getStringExtra("id"));
        if (recipe == null) { finish(); return; }

        Ui.setupTop(this, "रेसिपी", recipe.custom ? "🗑 हटाएँ" : null, this::confirmDelete);

        ((TextView) findViewById(R.id.d_emoji)).setText(recipe.emoji);
        ((TextView) findViewById(R.id.d_title)).setText(recipe.title);
        ((TextView) findViewById(R.id.d_meta)).setText(recipe.cat + " • " + recipe.time + " • " + recipe.serves);
        ((TextView) findViewById(R.id.d_ing)).setText(recipe.ing.isEmpty() ? "—" : recipe.ing);
        ((TextView) findViewById(R.id.d_steps)).setText(recipe.steps.isEmpty() ? "—" : recipe.steps);

        favBtn = (TextView) findViewById(R.id.btn_fav);
        showFav();
        favBtn.setOnClickListener(v -> { store.toggleFav(recipe.id); showFav(); });

        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                int r = tts.setLanguage(new Locale("hi", "IN"));
                ttsReady = (r != TextToSpeech.LANG_MISSING_DATA && r != TextToSpeech.LANG_NOT_SUPPORTED);
            }
        });
        findViewById(R.id.btn_speak).setOnClickListener(v -> speak());
        findViewById(R.id.btn_stop).setOnClickListener(v -> { if (tts != null) tts.stop(); });
        findViewById(R.id.btn_share).setOnClickListener(v -> Ui.shareWhatsApp(this,
                "*" + recipe.emoji + " " + recipe.title + "* — आराधना की रसोई\n" + recipe.cat + " • " + recipe.time + " • " + recipe.serves
                        + "\n\n*सामग्री:*\n" + recipe.ing + "\n\n*बनाने की विधि:*\n" + recipe.steps));
    }

    private void showFav() { favBtn.setText(store.isFav(recipe.id) ? "❤️" : "🤍"); }

    private void speak() {
        if (!ttsReady) {
            Ui.alert(this, "आवाज़ उपलब्ध नहीं", "फ़ोन में हिंदी बोलने वाली आवाज़ नहीं मिली। फ़ोन की सेटिंग → भाषा → टेक्स्ट-टू-स्पीच में हिंदी डाउनलोड करें।");
            return;
        }
        String text = recipe.title + ". सामग्री: " + recipe.ing + ". बनाने की विधि: " + recipe.steps;
        int max = TextToSpeech.getMaxSpeechInputLength();
        if (text.length() > max) text = text.substring(0, max - 1);
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "recipe");
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("रेसिपी हटाएँ?")
                .setMessage(recipe.title)
                .setPositiveButton("हटाएँ", (d, w) -> { store.deleteCustom(recipe.id); finish(); })
                .setNegativeButton("रद्द", null)
                .show();
    }

    @Override
    protected void onDestroy() {
        if (tts != null) { tts.stop(); tts.shutdown(); }
        super.onDestroy();
    }
}
