package com.tarsem.aradhanakirasoi;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/** मैरिज / होम / भोग / टेंट — चारों के रेट और जोड़े हुए आइटम फ़ोन में सेव रखता है। */
public final class LineStore {

    public static final String MARRIAGE = "marriage", HOME = "home", BHOG = "bhog", TENT = "tent";
    public static final String[] KEYS = {MARRIAGE, HOME, BHOG, TENT};

    private final SharedPreferences sp;
    private final String key;
    public final List<LineItem> items = new ArrayList<>();

    public LineStore(Context ctx, String key) {
        this.key = key;
        sp = ctx.getApplicationContext().getSharedPreferences("line_store_" + key, Context.MODE_PRIVATE);
        load();
    }

    private static List<LineItem> defaults(String key) {
        switch (key) {
            case MARRIAGE: return MarriageData.items();
            case HOME: return HomeRationData.items();
            case BHOG: return BhogData.items();
            default: return TentData.items();
        }
    }

    private static String k(String cat, String name) { return cat + "|" + name; }

    private void load() {
        items.clear();
        JSONObject rates = new JSONObject();
        JSONArray custom = new JSONArray();
        try { rates = new JSONObject(sp.getString("rates", "{}")); } catch (Exception ignored) {}
        try { custom = new JSONArray(sp.getString("custom", "[]")); } catch (Exception ignored) {}

        for (LineItem it : defaults(key)) {
            if (rates.has(k(it.cat, it.name))) it.rate = rates.optDouble(k(it.cat, it.name), it.rate);
            items.add(it);
        }
        for (int i = 0; i < custom.length(); i++) {
            JSONObject o = custom.optJSONObject(i);
            if (o == null) continue;
            String name = o.optString("n");
            if (name.isEmpty()) continue;
            items.add(new LineItem(o.optString("c", "अन्य"), name, o.optDouble("q", 1), o.optString("u", "नग"), o.optDouble("r", 0), true));
        }
    }

    public void save() {
        try {
            JSONObject rates = new JSONObject();
            JSONArray custom = new JSONArray();
            for (LineItem it : items) {
                if (it.custom) {
                    JSONObject o = new JSONObject();
                    o.put("c", it.cat); o.put("n", it.name); o.put("q", it.baseQty); o.put("u", it.unit); o.put("r", it.rate);
                    custom.put(o);
                } else {
                    rates.put(k(it.cat, it.name), it.rate);
                }
            }
            sp.edit().putString("rates", rates.toString()).putString("custom", custom.toString()).apply();
        } catch (Exception ignored) {}
    }

    public void addCustom(String cat, String name, double qty, String unit, double rate) {
        items.add(new LineItem(cat.isEmpty() ? "अन्य" : cat, name, qty, unit, rate, true));
        save();
    }

    public void removeCustom(LineItem it) { items.remove(it); save(); }

    /** नाम मिलाकर रेट बदलता है; कितने बदले, गिनती लौटाता है */
    public int applyPrices(JSONObject map) {
        int changed = 0;
        for (LineItem it : items) {
            if (map.has(it.name)) {
                double v = map.optDouble(it.name, 0);
                if (v > 0 && it.rate != v) { it.rate = v; changed++; }
            }
        }
        if (changed > 0) save();
        return changed;
    }
}
