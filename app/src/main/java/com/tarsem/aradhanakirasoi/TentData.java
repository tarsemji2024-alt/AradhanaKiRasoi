package com.tarsem.aradhanakirasoi;

import java.util.ArrayList;
import java.util.List;

/**
 * टेंट हाउस का सामान। आधार मात्रा = 100 वर्ग फुट के टेंट के लिए (साइज़ के अनुपात में बढ़ती है)।
 * नया आइटम जोड़ना हो तो नीचे एक "add(l, ...)" लाइन जोड़ें:
 *   add(l, "श्रेणी", "नाम", आधार मात्रा, "इकाई", रेट);
 */
public final class TentData {
    private static void add(List<LineItem> l, String cat, String name, double baseQty, String unit, double rate) {
        l.add(new LineItem(cat, name, baseQty, unit, rate, false));
    }

    /** ड्रॉपडाउन में दिखने वाले साइज़ (चौड़ाई, लंबाई फीट में) */
    public static final String[] PRESET_LABELS = {
        "10 x 10 फीट टेंट (25-30 लोग)",
        "15 x 15 फीट टेंट (50-60 लोग)",
        "20 x 30 फीट टेंट (100-150 लोग)",
        "30 x 45 फीट टेंट (250-300 लोग)",
        "40 x 60 फीट टेंट (500+ लोग)"
    };
    public static final int[] PRESET_W = {10, 15, 20, 30, 40};
    public static final int[] PRESET_L = {10, 15, 30, 45, 60};
    public static final int DEFAULT_PRESET = 2;

    public static List<LineItem> items() {
        List<LineItem> l = new ArrayList<>();
        add(l, "टेंट व गद्दे", "टेंट पाइप व तिरपाल सेट", 1, "सेट", 800);
        add(l, "टेंट व गद्दे", "गद्दे (Mattresses)", 4, "गद्दे", 80);
        add(l, "टेंट व गद्दे", "चादरें व कनात (पर्दे)", 6, "नग", 60);
        add(l, "कुर्सियाँ व मेज", "कुर्सियाँ (Chairs)", 15, "कुर्सी", 15);
        add(l, "कुर्सियाँ व मेज", "मेज व मेज कवर", 2, "सेट", 140);
        add(l, "लाइट व पंखे", "LED लाइट व स्टैंड पंखे", 3, "नग", 150);
        return l;
    }

    private TentData() {}
}
