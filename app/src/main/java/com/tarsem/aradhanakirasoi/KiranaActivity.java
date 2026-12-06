package com.tarsem.aradhanakirasoi;

import android.app.Activity;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/** 🛒 किराना लिस्ट। सामान की सूची KiranaCatalog.java में, सेव KiranaStore.java में, दिखावट activity_kirana.xml में। */
public class KiranaActivity extends Activity {

    private KiranaStore store;
    private final List<Object> shown = new ArrayList<>(); // String = श्रेणी का नाम, Row = आइटम
    private RowAdapter adapter;
    private EditText search;
    private TextView summary;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_kirana);
        store = new KiranaStore(this);

        Ui.setupTop(this, "🛒 किराना लिस्ट", "＋ नया", this::addItem);

        search = (EditText) findViewById(R.id.search);
        summary = (TextView) findViewById(R.id.txt_summary);
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int c, int d) {}
            public void onTextChanged(CharSequence s, int a, int c, int d) {}
            public void afterTextChanged(Editable s) { rebuild(); }
        });

        adapter = new RowAdapter(this, shown, this::bindRow);
        ListView lv = (ListView) findViewById(R.id.list);
        lv.setAdapter(adapter);
        lv.setOnItemClickListener((p, v, pos, id) -> {
            Object o = shown.get(pos);
            if (o instanceof KiranaStore.Row) {
                KiranaStore.Row r = (KiranaStore.Row) o;
                r.sel = !r.sel;
                store.save();
                refresh();
            }
        });

        findViewById(R.id.btn_clear).setOnClickListener(v -> { store.clearSelection(); refresh(); });
        findViewById(R.id.btn_share).setOnClickListener(v -> share());
        rebuild();
    }

    private void bindRow(Object o, RowAdapter.Views v) {
        final KiranaStore.Row r = (KiranaStore.Row) o;
        v.check.setVisibility(android.view.View.VISIBLE);
        v.check.setText(r.sel ? "✅" : "⬜");
        v.card.setBackgroundResource(r.sel ? R.drawable.bg_card_selected : R.drawable.bg_card);
        v.name.setText(r.name);
        double sub = r.qty * r.rate;
        String line = Ui.fmt(r.qty) + " " + r.unit + (r.rate > 0 ? "  ×  ₹" + Ui.fmt(r.rate) : "  •  रेट भरें");
        if (sub > 0) line += "  =  ₹" + Math.round(sub);
        v.sub.setText(line);
        v.edit.setOnClickListener(x -> edit(r));
    }

    private void rebuild() {
        String q = search.getText().toString().trim().toLowerCase();
        shown.clear();
        String last = null;
        for (KiranaStore.Row r : store.rows) {
            if (!q.isEmpty() && !r.name.toLowerCase().contains(q) && !r.cat.toLowerCase().contains(q)) continue;
            if (!r.cat.equals(last)) { shown.add(r.cat); last = r.cat; }
            shown.add(r);
        }
        refresh();
    }

    private void refresh() {
        int cnt = 0;
        double amt = 0;
        for (KiranaStore.Row r : store.rows) {
            if (r.sel && r.qty > 0) { cnt++; amt += r.qty * r.rate; }
        }
        summary.setText("चुने: " + cnt + "  •  ₹" + Math.round(amt));
        adapter.notifyDataSetChanged();
    }

    private void edit(final KiranaStore.Row r) {
        EditDialog.show(this, r.name, "मात्रा (" + r.unit + ")", r.qty, "रेट ₹ प्रति " + r.unit, r.rate,
                (qty, rate) -> {
                    r.qty = qty;
                    r.rate = rate;
                    if (qty > 0) r.sel = true;
                    store.save();
                    refresh();
                },
                r.custom ? () -> { store.removeCustom(r); rebuild(); } : null);
    }

    private void addItem() {
        AddItemDialog.show(this, "मेरे जोड़े आइटम", "किलो", (cat, name, unit, qty, rate) -> {
            store.addCustom(cat, name, unit, qty, rate);
            search.setText("");
            rebuild();
        });
    }

    private void share() {
        StringBuilder sb = new StringBuilder("🛒 *किराना सामान लिस्ट — आराधना की रसोई*\n\n");
        int i = 0;
        double total = 0;
        for (KiranaStore.Row r : store.rows) {
            if (!r.sel || r.qty <= 0) continue;
            i++;
            double amt = r.qty * r.rate;
            total += amt;
            sb.append(i).append(". ").append(r.name).append(": *").append(Ui.fmt(r.qty)).append(" ").append(r.unit).append("*");
            if (r.rate > 0) sb.append(" (₹").append(Ui.fmt(r.rate)).append("/").append(r.unit).append(" = ₹").append(Math.round(amt)).append(")");
            sb.append("\n");
        }
        if (i == 0) { Ui.toast(this, "पहले कम से कम एक आइटम टिक करें!"); return; }
        if (total > 0) sb.append("\n*कुल अनुमानित खर्च: ₹").append(Math.round(total)).append("*");
        Ui.shareWhatsApp(this, sb.toString());
    }
}
