package com.tarsem.aradhanakirasoi;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** पसंदीदा ❤️ और ऐप से जोड़ी गई रेसिपियाँ फ़ोन में सेव रखता है। बनी-बनाई रेसिपियाँ RecipeData.java में हैं। */
public final class RecipeStore {

    private final SharedPreferences sp;
    private final Set<String> favs = new HashSet<>();
    private final List<Recipe> custom = new ArrayList<>();

    public RecipeStore(Context ctx) {
        sp = ctx.getApplicationContext().getSharedPreferences("recipe_store_v1", Context.MODE_PRIVATE);
        try {
            JSONArray f = new JSONArray(sp.getString("favs", "[]"));
            for (int i = 0; i < f.length(); i++) favs.add(f.optString(i));
        } catch (Exception ignored) {}
        try {
            JSONArray c = new JSONArray(sp.getString("custom", "[]"));
            for (int i = 0; i < c.length(); i++) {
                JSONObject o = c.optJSONObject(i);
                if (o == null) continue;
                custom.add(new Recipe(o.optString("id"), o.optString("t"), o.optString("c", "नई रेसिपी"), o.optString("e", "🍽️"),
                        o.optString("tm", "30 मिनट"), o.optString("s", "4 लोग"), o.optString("i"), o.optString("st"), true));
            }
        } catch (Exception ignored) {}
    }

    private void save() {
        try {
            JSONArray f = new JSONArray();
            for (String s : favs) f.put(s);
            JSONArray c = new JSONArray();
            for (Recipe r : custom) {
                JSONObject o = new JSONObject();
                o.put("id", r.id); o.put("t", r.title); o.put("c", r.cat); o.put("e", r.emoji);
                o.put("tm", r.time); o.put("s", r.serves); o.put("i", r.ing); o.put("st", r.steps);
                c.put(o);
            }
            sp.edit().putString("favs", f.toString()).putString("custom", c.toString()).apply();
        } catch (Exception ignored) {}
    }

    /** अपनी जोड़ी रेसिपियाँ पहले, फिर बनी-बनाई */
    public List<Recipe> all() {
        List<Recipe> l = new ArrayList<>(custom);
        l.addAll(RecipeData.all());
        return l;
    }

    public Recipe find(String id) {
        for (Recipe r : all()) if (r.id.equals(id)) return r;
        return null;
    }

    public boolean isFav(String id) { return favs.contains(id); }

    public boolean toggleFav(String id) {
        boolean now;
        if (favs.contains(id)) { favs.remove(id); now = false; } else { favs.add(id); now = true; }
        save();
        return now;
    }

    public void addCustom(String title, String cat, String time, String serves, String ing, String steps) {
        custom.add(0, new Recipe("c_" + System.currentTimeMillis(), title, cat, "🍽️", time, serves, ing, steps, true));
        save();
    }

    public void deleteCustom(String id) {
        for (int i = 0; i < custom.size(); i++) {
            if (custom.get(i).id.equals(id)) { custom.remove(i); break; }
        }
        favs.remove(id);
        save();
    }
}
