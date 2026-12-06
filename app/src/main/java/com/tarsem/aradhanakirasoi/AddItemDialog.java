package com.tarsem.aradhanakirasoi;

import android.app.Activity;
import android.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;

/** "＋ नया आइटम" का डायलॉग (किराना, मैरिज, होम राशन, भोग, टेंट सबमें यही) */
public final class AddItemDialog {

    public interface OnAdd {
        void add(String cat, String name, String unit, double qty, double rate);
    }

    public static void show(final Activity a, String defaultCat, String defaultUnit, final OnAdd cb) {
        View v = LayoutInflater.from(a).inflate(R.layout.dialog_add_item, null);
        final EditText cat = (EditText) v.findViewById(R.id.add_cat);
        final EditText name = (EditText) v.findViewById(R.id.add_name);
        final EditText unit = (EditText) v.findViewById(R.id.add_unit);
        final EditText qty = (EditText) v.findViewById(R.id.add_qty);
        final EditText rate = (EditText) v.findViewById(R.id.add_rate);
        cat.setText(defaultCat);
        unit.setText(defaultUnit);

        new AlertDialog.Builder(a)
                .setTitle("नया आइटम जोड़ें")
                .setView(v)
                .setPositiveButton("जोड़ें", (d, w) -> {
                    String n = name.getText().toString().trim();
                    if (n.isEmpty()) { Ui.toast(a, "नाम लिखें"); return; }
                    String u = unit.getText().toString().trim();
                    double q = Ui.parse(qty.getText().toString());
                    cb.add(cat.getText().toString().trim(), n, u.isEmpty() ? "नग" : u, q > 0 ? q : 1, Ui.parse(rate.getText().toString()));
                })
                .setNegativeButton("रद्द", null)
                .show();
    }

    private AddItemDialog() {}
}
