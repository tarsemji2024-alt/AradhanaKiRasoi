package com.tarsem.aradhanakirasoi;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.net.Uri;

import org.json.JSONObject;

/** ↻ अपडेट चेक: GitHub की version.json से नया वर्शन देखता है और डाउनलोड का लिंक खोलता है। */
public final class UpdateChecker {

    public static final String URL = "https://raw.githubusercontent.com/tarsemji2024-alt/AradhanaKiRasoi/main/version.json";

    @SuppressWarnings("deprecation")
    public static void run(final Activity act) {
        Ui.toast(act, "अपडेट देख रहे हैं…");
        Net.get(act, URL + "?t=" + System.currentTimeMillis(), (text, err) -> {
            if (err != null || text == null) {
                Ui.alert(act, "अपडेट चेक", "इंटरनेट चालू करके दोबारा कोशिश करें।");
                return;
            }
            try {
                JSONObject j = new JSONObject(text);
                int remote = j.optInt("versionCode", 0);
                String name = j.optString("versionName", "");
                String notes = j.optString("releaseNotes", j.optString("notes", ""));
                final String apk = j.optString("apkUrl", "https://github.com/tarsemji2024-alt/AradhanaKiRasoi/releases/latest");
                PackageInfo pi = act.getPackageManager().getPackageInfo(act.getPackageName(), 0);
                if (remote > pi.versionCode) {
                    new AlertDialog.Builder(act)
                            .setTitle("🎉 नया वर्शन " + name + " मौजूद है")
                            .setMessage(notes)
                            .setPositiveButton("डाउनलोड करें", (d, w) -> act.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(apk))))
                            .setNegativeButton("बाद में", null)
                            .show();
                } else {
                    Ui.alert(act, "अपडेट चेक", "आप नवीनतम वर्शन (" + pi.versionName + ") पर हैं। ✅");
                }
            } catch (Exception e) {
                Ui.alert(act, "अपडेट चेक", "वर्शन की जानकारी पढ़ी नहीं जा सकी।");
            }
        });
    }

    private UpdateChecker() {}
}
