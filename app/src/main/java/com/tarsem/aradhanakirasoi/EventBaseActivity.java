package com.tarsem.aradhanakirasoi;

import android.app.Activity;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * मैरिज / होम राशन / भोग — तीनों का साझा ढाँचा।
 * हर स्क्रीन की अपनी छोटी फ़ाइल है (MarriageActivity, HomeRationActivity, BhogActivity)
 * और अपना डेटा (MarriageData, HomeRationData, BhogData)।
 */
public abstract class EventBaseActivity extends Activity {

    protected abstract String key();          // LineStore की चाबी
    protected abstract String title();        // ऊपर की पट्टी का शीर्षक
    protected abstract int baseCount();       // आधार संख्या (जैसे 100)
    protected abstract String unitLabel();    // "लोग" / "सदस्य" / "संगत"
    protected abstract int[] presets();       // जल्दी वाले बटन (जैसे 100, 200, 500)

    private LineStore store;
    private EditText guests;
    private TextView totalTxt, summary;
    private final List<Object> shown = new ArrayList<>();
    private RowAdapter adapter;
    private double lastTotal = 0;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_event);
        store = new LineStore(this, key());

        Ui.setupTop(this, title(), "＋ नया", this::addItem);

        ((TextView) findViewById(R.id.txt_count_label)).setText(unitLabel() + ":");
        totalTxt = (TextView) findViewById(R.id.txt_total);
        summary = (TextView) findViewById(R.id.txt_summary);
        findViewById(R.id.btn_clear).setVisibility(View.GONE);

        guests = (EditText) findViewById(R.id.guests);
        guests.setText(String.valueOf(baseCount()));
        guests.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int c, int d) {}
            public void onTextChanged(CharSequence s, int a, int c, int d) {}
            public void afterTextChanged(Editable s) { rebuild(); }
        });

        LinearLayout box = (LinearLayout) findViewById(R.id.presets);
        for (final int p : presets()) {
            TextView chip = (TextView) LayoutInflater.from(this).inflate(R.layout.item_chip, box, false);
            chip.setText(p + " " + unitLabel());
            chip.setOnClickListener(v -> guests.setText(String.valueOf(p)));
            box.addView(chip);
        }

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

    private double count() {
        double g = Ui.parse(guests.getText().toString());
        return g >= 1 ? g : baseCount();
    }

    private double factor() { return count() / baseCount(); }

    private void bindRow(Object o, RowAdapter.Views v) {
        final LineItem it = (LineItem) o;
        double q = it.baseQty * factor();
        double amt = q * it.rate;
        v.check.setVisibility(View.GONE);
        v.card.setBackgroundResource(R.drawable.bg_card);
        v.name.setText(it.name);
        String line = Ui.fmt(q) + " " + it.unit + (it.rate > 0 ? "  ×  ₹" + Ui.fmt(it.rate) : "  •  रेट भरें");
        if (amt > 0) line += "  =  ₹" + Math.round(amt);
        v.sub.setText(line);
        v.edit.setOnClickListener(x -> edit(it));
    }

    private void rebuild() {
        Map<String, List<LineItem>> groups = new LinkedHashMap<>();
        double total = 0;
        double f = factor();
        for (LineItem it : store.items) {
            if (!groups.containsKey(it.cat)) groups.put(it.cat, new ArrayList<LineItem>());
            groups.get(it.cat).add(it);
            total += it.baseQty * f * it.rate;
        }
        shown.clear();
        for (Map.Entry<String, List<LineItem>> e : groups.entrySet()) {
            shown.add(e.getKey());
            shown.addAll(e.getValue());
        }
        lastTotal = total;
        totalTxt.setText(Ui.fmt(count()) + " " + unitLabel() + " का अनुमानित कुल खर्च: ₹" + Math.round(total));
        summary.setText("कुल खर्च: ₹" + Math.round(total));
        adapter.notifyDataSetChanged();
    }

    private void edit(final LineItem it) {
        EditDialog.show(this, it.name, null, 0, "रेट ₹ प्रति " + it.unit, it.rate,
                (qty, rate) -> { it.rate = rate; store.save(); rebuild(); },
                it.custom ? () -> { store.removeCustom(it); rebuild(); } : null);
    }

    private void addItem() {
        AddItemDialog.show(this, "अन्य", "किलो", (cat, name, unit, qty, rate) -> {
            store.addCustom(cat, name, qty, unit, rate);
            rebuild();
        });
    }

    private void share() {
        double f = factor();
        StringBuilder sb = new StringBuilder();
        sb.append("*").append(title()).append(" — आराधना की रसोई*\n");
        sb.append("संख्या: *").append(Ui.fmt(count())).append(" ").append(unitLabel()).append("*\n\n");
        for (LineItem it : store.items) {
            double q = it.baseQty * f;
            double amt = q * it.rate;
            sb.append("• ").append(it.name).append(": *").append(Ui.fmt(q)).append(" ").append(it.unit).append("*");
            if (amt > 0) sb.append(" (₹").append(Math.round(amt)).append(")");
            sb.append("\n");
        }
        if (lastTotal > 0) sb.append("\n*कुल अनुमानित खर्च: ₹").append(Math.round(lastTotal)).append("*");
        Ui.shareWhatsApp(this, sb.toString());
    }
}
