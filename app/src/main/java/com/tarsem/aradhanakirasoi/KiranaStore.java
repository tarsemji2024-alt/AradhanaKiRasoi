package com.tarsem.aradhanakirasoi;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/** किराना लिस्ट का सेव/लोड: चुनाव, मात्रा, रेट और अपने जोड़े आइटम फ़ोन में रखता है। */
public final class KiranaStore {

    public static final class Row {
        public String cat, name, unit;
        public double qty, rate;
        public boolean sel, custom;
    }

    private final SharedPreferences sp;
    public final List<Row> rows = new ArrayList<>();

    public KiranaStore(Context ctx) {
        sp = ctx.getApplicationContext().getSharedPreferences("kirana_store_v1", Context.MODE_PRIVATE);
        load();
    }

    private static String key(String cat, String name) { return cat + "|" + name; }

    private void load() {
        rows.clear();
        JSONObject vals = new JSONObject();
        JSONArray custom = new JSONArray();
        try { vals = new JSONObject(sp.getString("vals", "{}")); } catch (Exception ignored) {}
        try { custom = new JSONArray(sp.getString("custom", "[]")); } catch (Exception ignored) {}

        for (KiranaCatalog.Item it : KiranaCatalog.all()) {
            Row r = new Row();
            r.cat = it.cat; r.name = it.name; r.unit = it.unit; r.qty = it.qty; r.rate = it.rate;
            JSONObject v = vals.optJSONObject(key(it.cat, it.name));
            if (v != null) {
                r.sel = v.optBoolean("s", false);
                r.qty = v.optDouble("q", it.qty);
                r.rate = v.optDouble("r", it.rate);
            }
            rows.add(r);
        }
        for (int i = 0; i < custom.length(); i++) {
            JSONObject o = custom.optJSONObject(i);
            if (o == null) continue;
            Row r = new Row();
            r.cat = o.optString("c", "मेरे जोड़े आइटम");
            r.name = o.optString("n");
            r.unit = o.optString("u", "नग");
            r.qty = o.optDouble("q", 1);
            r.rate = o.optDouble("r", 0);
            r.sel = o.optBoolean("s", false);
            r.custom = true;
            if (!r.name.isEmpty()) rows.add(r);
        }
    }

    public void save() {
        try {
            JSONObject vals = new JSONObject();
            JSONArray custom = new JSONArray();
            for (Row r : rows) {
                if (r.custom) {
                    JSONObject o = new JSONObject();
                    o.put("c", r.cat); o.put("n", r.name); o.put("u", r.unit); o.put("q", r.qty); o.put("r", r.rate); o.put("s", r.sel);
                    custom.put(o);
                } else {
                    JSONObject v = new JSONObject();
                    v.put("s", r.sel); v.put("q", r.qty); v.put("r", r.rate);
                    vals.put(key(r.cat, r.name), v);
                }
            }
            sp.edit().putString("vals", vals.toString()).putString("custom", custom.toString()).apply();
        } catch (Exception ignored) {}
    }

    public void addCustom(String cat, String name, String unit, double qty, double rate) {
        Row r = new Row();
        r.cat = cat.isEmpty() ? "मेरे जोड़े आइटम" : cat;
        r.name = name; r.unit = unit; r.qty = qty; r.rate = rate;
        r.sel = true; r.custom = true;
        rows.add(r);
        save();
    }

    public void removeCustom(Row r) { rows.remove(r); save(); }

    public void clearSelection() {
        for (Row r : rows) r.sel = false;
        save();
    }

    /** prices.json के "items" वाले हिस्से से नाम मिलाकर रेट बदलता है। कितने बदले, गिनती लौटाता है। */
    public int applyPricesJson(String json) {
        int changed = 0;
        try {
            JSONObject map = new JSONObject(json);
            for (Row r : rows) {
                if (map.has(r.name)) {
                    double v = map.optDouble(r.name, 0);
                    if (v > 0 && r.rate != v) { r.rate = v; changed++; }
                }
            }
            if (changed > 0) save();
        } catch (Exception ignored) {}
        return changed;
    }
}
