package com.tarsem.aradhanakirasoi;

import android.app.Activity;
import android.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;

/** मात्रा / रेट बदलने का डायलॉग। qtyHint = null हो तो मात्रा वाला खाना नहीं दिखता (सिर्फ़ रेट)। */
public final class EditDialog {

    public interface OnSave {
        void save(double qty, double rate);
    }

    public static void show(Activity a, String title, String qtyHint, double qty, String rateHint, double rate,
                            final OnSave onSave, final Runnable onDelete) {
        View v = LayoutInflater.from(a).inflate(R.layout.dialog_edit_item, null);
        final EditText eq = (EditText) v.findViewById(R.id.ed_qty);
        final EditText er = (EditText) v.findViewById(R.id.ed_rate);
        if (qtyHint == null) {
            eq.setVisibility(View.GONE);
        } else {
            eq.setHint(qtyHint);
            if (qty > 0) eq.setText(Ui.fmt(qty));
        }
        er.setHint(rateHint);
        if (rate > 0) er.setText(Ui.fmt(rate));

        AlertDialog.Builder b = new AlertDialog.Builder(a)
                .setTitle(title)
                .setView(v)
                .setPositiveButton("सेव", (d, w) -> onSave.save(Ui.parse(eq.getText().toString()), Ui.parse(er.getText().toString())))
                .setNegativeButton("रद्द", null);
        if (onDelete != null) b.setNeutralButton("हटाएँ", (d, w) -> onDelete.run());
        b.show();
    }

    private EditDialog() {}
}
