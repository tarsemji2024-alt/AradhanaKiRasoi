package com.tarsem.aradhanakirasoi;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.GridView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/** 🍲 आराधना की रसोई — सारी रेसिपियाँ, खोज, श्रेणी, पसंदीदा और नई रेसिपी जोड़ना। */
public class RecipesActivity extends Activity {

    private static final String ALL = "सभी";
    private static final String FAV = "पसंदीदा ❤️";

    private RecipeStore store;
    private String activeCat = ALL;
    private EditText search;
    private LinearLayout chips;
    private TextView count;
    private final List<Recipe> shown = new ArrayList<>();
    private BaseAdapter adapter;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_recipes);
        store = new RecipeStore(this);

        Ui.setupTop(this, "🍲 आराधना की रसोई", "+ नई रेसिपी", this::addRecipeDialog);

        search = (EditText) findViewById(R.id.search);
        chips = (LinearLayout) findViewById(R.id.chips);
        count = (TextView) findViewById(R.id.txt_count);
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int c, int d) {}
            public void onTextChanged(CharSequence s, int a, int c, int d) {}
            public void afterTextChanged(Editable s) { refresh(); }
        });

        adapter = new BaseAdapter() {
            @Override public int getCount() { return shown.size(); }
            @Override public Object getItem(int i) { return shown.get(i); }
            @Override public long getItemId(int i) { return i; }
            @Override public View getView(int pos, View cv, ViewGroup parent) {
                if (cv == null) cv = LayoutInflater.from(RecipesActivity.this).inflate(R.layout.item_recipe, parent, false);
                final Recipe r = shown.get(pos);
                ((TextView) cv.findViewById(R.id.r_emoji)).setText(r.emoji);
                ((TextView) cv.findViewById(R.id.r_tag)).setText(r.cat);
                ((TextView) cv.findViewById(R.id.r_title)).setText(r.title);
                ((TextView) cv.findViewById(R.id.r_foot)).setText("⏱ " + r.time + "  |  👥 " + r.serves);
                TextView fav = (TextView) cv.findViewById(R.id.r_fav);
                fav.setText(store.isFav(r.id) ? "❤️" : "🤍");
                fav.setOnClickListener(v -> { store.toggleFav(r.id); refresh(); });
                return cv;
            }
        };
        GridView grid = (GridView) findViewById(R.id.grid);
        grid.setAdapter(adapter);
        grid.setOnItemClickListener((p, v, pos, id) -> {
            Intent i = new Intent(this, RecipeDetailActivity.class);
            i.putExtra("id", shown.get(pos).id);
            startActivity(i);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        store = new RecipeStore(this); // विवरण स्क्रीन पर बदले पसंदीदा/हटाई रेसिपी यहाँ दिखें
        refresh();
    }

    private void buildChips(List<Recipe> all) {
        List<String> cats = new ArrayList<>();
        cats.add(ALL);
        cats.add(FAV);
        for (String c : RecipeData.CATEGORIES) cats.add(c);
        for (Recipe r : all) if (!cats.contains(r.cat)) cats.add(r.cat);

        chips.removeAllViews();
        for (final String c : cats) {
            TextView chip = (TextView) LayoutInflater.from(this).inflate(R.layout.item_chip, chips, false);
            chip.setText(c);
            boolean on = c.equals(activeCat);
            chip.setBackgroundResource(on ? R.drawable.bg_chip_active : R.drawable.bg_chip);
            chip.setTextColor(on ? 0xFFFFFFFF : 0xFF1E222D);
            chip.setOnClickListener(v -> { activeCat = c; refresh(); });
            chips.addView(chip);
        }
    }

    private void refresh() {
        List<Recipe> all = store.all();
        buildChips(all);
        String q = search.getText().toString().trim().toLowerCase();
        shown.clear();
        for (Recipe r : all) {
            if (activeCat.equals(FAV) && !store.isFav(r.id)) continue;
            if (!activeCat.equals(ALL) && !activeCat.equals(FAV) && !r.cat.equals(activeCat)) continue;
            if (!q.isEmpty() && !(r.title.toLowerCase().contains(q) || r.ing.toLowerCase().contains(q) || r.cat.toLowerCase().contains(q))) continue;
            shown.add(r);
        }
        count.setText("कुल रेसिपी: " + shown.size() + "   •   बोलकर सुनने के लिए रेसिपी खोलें 🔊");
        adapter.notifyDataSetChanged();
    }

    private void addRecipeDialog() {
        View v = LayoutInflater.from(this).inflate(R.layout.dialog_add_recipe, null);
        final EditText title = (EditText) v.findViewById(R.id.in_title);
        final EditText cat = (EditText) v.findViewById(R.id.in_cat);
        final EditText time = (EditText) v.findViewById(R.id.in_time);
        final EditText serves = (EditText) v.findViewById(R.id.in_serves);
        final EditText ing = (EditText) v.findViewById(R.id.in_ing);
        final EditText steps = (EditText) v.findViewById(R.id.in_steps);

        new AlertDialog.Builder(this)
                .setTitle("+ नई रेसिपी जोड़ें")
                .setView(v)
                .setPositiveButton("सेव", (d, w) -> {
                    String t = title.getText().toString().trim();
                    if (t.isEmpty()) { Ui.toast(this, "रेसिपी का नाम लिखें"); return; }
                    String c = cat.getText().toString().trim();
                    String tm = time.getText().toString().trim();
                    String sv = serves.getText().toString().trim();
                    store.addCustom(t, c.isEmpty() ? "नई रेसिपी" : c, tm.isEmpty() ? "30 मिनट" : tm, sv.isEmpty() ? "4 लोग" : sv,
                            ing.getText().toString().trim(), steps.getText().toString().trim());
                    activeCat = ALL;
                    search.setText("");
                    refresh();
                    Ui.toast(this, "✅ रेसिपी जुड़ गई");
                })
                .setNegativeButton("रद्द", null)
                .show();
    }
}
