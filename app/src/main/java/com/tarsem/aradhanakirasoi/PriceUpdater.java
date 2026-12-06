package com.tarsem.aradhanakirasoi;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;

import org.json.JSONObject;

/** 💰 नई प्राइस: GitHub की prices.json मँगाकर किराना, मैरिज, होम राशन, भोग और टेंट के रेट बदलता है। */
public final class PriceUpdater {

    public static final String URL = "https://raw.githubusercontent.com/tarsemji2024-alt/AradhanaKiRasoi/main/prices.json";

    public static void run(final Activity act) {
        Ui.toast(act, "नई प्राइस मँगा रहे हैं…");
        Net.get(act, URL + "?t=" + System.currentTimeMillis(), (text, err) -> {
            if (err != null || text == null) {
                Ui.alert(act, "नई प्राइस नहीं आ सकी", "इंटरनेट चालू करके दोबारा कोशिश करें।");
                return;
            }
            try {
                JSONObject root = new JSONObject(text);
                final JSONObject items = root.optJSONObject("items");
                if (items == null || items.length() == 0) {
                    Ui.alert(act, "नई प्राइस", "prices.json में कोई रेट नहीं है।");
                    return;
                }
                final String note = root.optString("note", "");
                new AlertDialog.Builder(act)
                        .setTitle("रेट अपडेट (" + root.optString("updated", "नया") + ")")
                        .setMessage(items.length() + " आइटम के नए रेट लगेंगे। आपके हाथ से भरे इन आइटमों के रेट बदल जाएँगे। आगे बढ़ें?")
                        .setPositiveButton("हाँ", (d, w) -> {
                            int n = apply(act, items);
                            Ui.alert(act, "✅ " + n + " रेट अपडेट हुए", note);
                        })
                        .setNegativeButton("रद्द", null)
                        .show();
            } catch (Exception e) {
                Ui.alert(act, "नई प्राइस", "prices.json पढ़ी नहीं जा सकी।");
            }
        });
    }

    /** सारी लिस्टों में नाम मिलाकर रेट लगाता है। कुल कितने बदले, वह लौटाता है। */
    public static int apply(Context c, JSONObject items) {
        int n = new KiranaStore(c).applyPricesJson(items.toString());
        for (String key : LineStore.KEYS) n += new LineStore(c, key).applyPrices(items);
        return n;
    }

    private PriceUpdater() {}
}
