package com.tarsem.aradhanakirasoi;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.List;

/** किराना / इवेंट / टेंट की सूची दिखाने वाला साझा एडाप्टर। data में String = सेक्शन का शीर्षक, बाक़ी = आइटम। */
public final class RowAdapter extends BaseAdapter {

    public static final class Views {
        public View card;
        public TextView check, name, sub, edit;
    }

    public interface Binder {
        void bind(Object item, Views v);
    }

    private final Activity act;
    private final List<Object> data;
    private final Binder binder;

    public RowAdapter(Activity act, List<Object> data, Binder binder) {
        this.act = act; this.data = data; this.binder = binder;
    }

    @Override public int getCount() { return data.size(); }
    @Override public Object getItem(int i) { return data.get(i); }
    @Override public long getItemId(int i) { return i; }
    @Override public int getViewTypeCount() { return 2; }
    @Override public int getItemViewType(int i) { return data.get(i) instanceof String ? 0 : 1; }

    @Override
    public View getView(int pos, View cv, ViewGroup parent) {
        Object o = data.get(pos);
        if (o instanceof String) {
            if (cv == null) cv = LayoutInflater.from(act).inflate(R.layout.item_section, parent, false);
            ((TextView) cv.findViewById(R.id.section_title)).setText((String) o);
            return cv;
        }
        Views v;
        if (cv == null) {
            cv = LayoutInflater.from(act).inflate(R.layout.item_row, parent, false);
            v = new Views();
            v.card = cv.findViewById(R.id.row_card);
            v.check = (TextView) cv.findViewById(R.id.row_check);
            v.name = (TextView) cv.findViewById(R.id.row_name);
            v.sub = (TextView) cv.findViewById(R.id.row_sub);
            v.edit = (TextView) cv.findViewById(R.id.row_edit);
            cv.setTag(v);
        } else {
            v = (Views) cv.getTag();
        }
        binder.bind(o, v);
        return cv;
    }
}
