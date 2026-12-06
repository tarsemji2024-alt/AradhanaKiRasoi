package com.tarsem.aradhanakirasoi;

import java.util.ArrayList;
import java.util.List;

/**
 * होम राशन (मासिक) की लिस्ट। आधार मात्रा = 4 सदस्यों के लिए।
 * नया आइटम जोड़ना हो तो नीचे एक "add(l, ...)" लाइन जोड़ें:
 *   add(l, "श्रेणी", "नाम", आधार मात्रा, "इकाई", रेट);
 */
public final class HomeRationData {
    private static void add(List<LineItem> l, String cat, String name, double baseQty, String unit, double rate) {
        l.add(new LineItem(cat, name, baseQty, unit, rate, false));
    }

    public static List<LineItem> items() {
        List<LineItem> l = new ArrayList<>();
        add(l, "अनाज व दालें", "गेहूँ का आटा", 25, "किलो", 36);
        add(l, "अनाज व दालें", "चावल व दालें", 10, "किलो", 115);
        add(l, "चाय-चीनी व तेल", "चीनी", 4, "किलो", 44);
        add(l, "चाय-चीनी व तेल", "चाय पत्ती", 0.5, "किलो", 360);
        add(l, "चाय-चीनी व तेल", "तेल व घी", 5, "लीटर", 160);
        return l;
    }

    private HomeRationData() {}
}
