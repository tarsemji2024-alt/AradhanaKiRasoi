package com.tarsem.aradhanakirasoi;

/** मैरिज / होम राशन / भोग / टेंट की लिस्ट का एक आइटम। baseQty = आधार संख्या (जैसे 100 लोग) के लिए मात्रा। */
public final class LineItem {
    public String cat, name, unit;
    public double baseQty, rate;
    public boolean custom;

    public LineItem(String cat, String name, double baseQty, String unit, double rate, boolean custom) {
        this.cat = cat; this.name = name; this.baseQty = baseQty; this.unit = unit; this.rate = rate; this.custom = custom;
    }
}
