package com.tarsem.aradhanakirasoi;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

/** छोटे-छोटे सहायक काम जो हर स्क्रीन में लगते हैं। */
public final class Ui {

    public static int dp(Context c, int v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    /** 5.0 -> "5", 2.5 -> "2.5" */
    public static String fmt(double v) {
        double n = Math.round(v * 100) / 100.0;
        return (n == Math.floor(n)) ? String.valueOf((long) n) : String.valueOf(n);
    }

    public static double parse(String s) {
        try { return Double.parseDouble(s.trim()); } catch (Exception e) { return 0; }
    }

    public static void toast(Context c, String m) {
        Toast.makeText(c, m, Toast.LENGTH_SHORT).show();
    }

    public static void alert(Context c, String title, String msg) {
        new AlertDialog.Builder(c).setTitle(title).setMessage(msg).setPositiveButton("ठीक है", null).show();
    }

    /** ऊपर की नारंगी पट्टी: ← बटन, शीर्षक, और दाईं तरफ़ का एक्शन बटन (actionText = null हो तो छुप जाता है) */
    public static void setupTop(final Activity a, String title, String actionText, final Runnable action) {
        ((TextView) a.findViewById(R.id.top_title)).setText(title);
        a.findViewById(R.id.btn_back).setOnClickListener(v -> a.finish());
        TextView btn = (TextView) a.findViewById(R.id.btn_top_action);
        if (actionText == null) {
            btn.setVisibility(View.GONE);
        } else {
            btn.setText(actionText);
            btn.setOnClickListener(v -> action.run());
        }
    }

    /** WhatsApp पर लिस्ट भेजना (WhatsApp न हो तो कोई भी शेयर ऐप) */
    public static void shareWhatsApp(Activity a, String text) {
        try {
            Intent s = new Intent(Intent.ACTION_SEND);
            s.setType("text/plain");
            s.putExtra(Intent.EXTRA_TEXT, text);
            s.setPackage("com.whatsapp");
            a.startActivity(s);
        } catch (Exception e) {
            try {
                Intent s2 = new Intent(Intent.ACTION_SEND);
                s2.setType("text/plain");
                s2.putExtra(Intent.EXTRA_TEXT, text);
                a.startActivity(Intent.createChooser(s2, "शेयर करें"));
            } catch (Exception ex) {
                toast(a, "शेयर नहीं हो सका");
            }
        }
    }

    private Ui() {}
}
