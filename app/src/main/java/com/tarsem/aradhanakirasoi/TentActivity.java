package com.tarsem.aradhanakirasoi;

import android.app.Activity;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/** ⛺ टेंट हाउस कैलकुलेटर — सामान TentData.java में, दिखावट activity_tent.xml में। */
public class TentActivity extends Activity {

    private LineStore store;
    private EditText wIn, lIn;
    private TextView totalTxt, summary;
    private final List<Object> shown = new ArrayList<>();
    private RowAdapter adapter;
    private double lastTotal = 0;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_tent);
        store = new LineStore(this, LineStore.TENT);

        Ui.setupTop(this, "⛺ टेंट हाउस कैलकुलेटर", "＋ नया", this::addItem);

        wIn = (EditText) findViewById(R.id.tent_w);
        lIn = (EditText) findViewById(R.id.tent_l);
        totalTxt = (TextView) findViewById(R.id.txt_total);
        summary = (TextView) findViewById(R.id.txt_summary);
        findViewById(R.id.btn_clear).setVisibility(View.GONE);

        TextWatcher tw = new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int c, int d) {}
            public void onTextChanged(CharSequence s, int a, int c, int d) {}
            public void afterTextChanged(Editable s) { rebuild(); }
        };
        wIn.addTextChangedListener(tw);
        lIn.addTextChangedListener(tw);

        Spinner preset = (Spinner) findViewById(R.id.preset);
        preset.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, TentData.PRESET_LABELS));
        preset.setSelection(TentData.DEFAULT_PRESET);
        preset.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
                wIn.setText(String.valueOf(TentData.PRESET_W[pos]));
                lIn.setText(String.valueOf(TentData.PRESET_L[pos]));
            }
            @Override public void onNothingSelected(AdapterView<?> p) {}
        });
        wIn.setText(String.valueOf(TentData.PRESET_W[TentData.DEFAULT_PRESET]));
        lIn.setText(String.valueOf(TentData.PRESET_L[TentData.DEFAULT_PRESET]));

        adapter = new RowAdapter(this, shown, this::bindRow);
        ListView lv = (ListView) findViewById(R.id.list);
        lv.setAdapter(adapter);
        lv.setOnItemClickListener((p, v, pos, id) -> {
            Object o = shown.get(pos);
            if (o instanceof LineItem) edit((LineItem) o);
        });

        findViewById(R.id.btn_share).setOnClickListener(v -> share());
        rebuild();
    }

    private double width() { return Math.max(5, orDefault(Ui.parse(wIn.getText().toString()), 10)); }
    private double length() { return Math.max(5, orDefault(Ui.parse(lIn.getText().toString()), 10)); }
    private static double orDefault(double v, double d) { return v > 0 ? v : d; }
    private double factor() { return (width() * length()) / 100.0; }
    private long qtyOf(LineItem it) { return Math.max(1, (long) Math.ceil(it.baseQty * factor())); }

    private void bindRow(Object o, RowAdapter.Views v) {
        final LineItem it = (LineItem) o;
        long q = qtyOf(it);
        double amt = q * it.rate;
        v.check.setVisibility(View.GONE);
        v.card.setBackgroundResource(R.drawable.bg_card);
        v.name.setText(it.name);
        String line = q + " " + it.unit + (it.rate > 0 ? "  ×  ₹" + Ui.fmt(it.rate) : "  •  किराया भरें");
        if (amt > 0) line += "  =  ₹" + Math.round(amt);
        v.sub.setText(line);
        v.edit.setOnClickListener(x -> edit(it));
    }

    private void rebuild() {
        shown.clear();
        String last = null;
        double total = 0;
        for (LineItem it : store.items) {
            if (!it.cat.equals(last)) { shown.add(it.cat); last = it.cat; }
            shown.add(it);
            total += qtyOf(it) * it.rate;
        }
        lastTotal = total;
        double area = width() * length();
        totalTxt.setText("टेंट साइज: " + Ui.fmt(width()) + "x" + Ui.fmt(length()) + " ft (" + Math.round(area) + " वर्ग फुट) • कुल किराया: ₹" + Math.round(total));
        summary.setText("कुल किराया: ₹" + Math.round(total));
        adapter.notifyDataSetChanged();
    }

    private void edit(final LineItem it) {
        EditDialog.show(this, it.name, null, 0, "किराया ₹ प्रति " + it.unit, it.rate,
                (qty, rate) -> { it.rate = rate; store.save(); rebuild(); },
                it.custom ? () -> { store.removeCustom(it); rebuild(); } : null);
    }

    private void addItem() {
        AddItemDialog.show(this, "अन्य सामान", "नग", (cat, name, unit, qty, rate) -> {
            store.addCustom(cat, name, qty, unit, rate);
            rebuild();
        });
    }

    private void share() {
        double area = width() * length();
        StringBuilder sb = new StringBuilder("*⛺ टेंट हाउस सामान लिस्ट — आराधना की रसोई*\n");
        sb.append("साइज: *").append(Ui.fmt(width())).append("x").append(Ui.fmt(length())).append(" फीट (").append(Math.round(area)).append(" वर्ग फुट)*\n\n");
        for (LineItem it : store.items) {
            long q = qtyOf(it);
            double amt = q * it.rate;
            sb.append("• ").append(it.name).append(": *").append(q).append(" ").append(it.unit).append("*");
            if (amt > 0) sb.append(" (₹").append(Math.round(amt)).append(")");
            sb.append("\n");
        }
        if (lastTotal > 0) sb.append("\n*कुल अनुमानित किराया: ₹").append(Math.round(lastTotal)).append("*");
        Ui.shareWhatsApp(this, sb.toString());
    }
}
