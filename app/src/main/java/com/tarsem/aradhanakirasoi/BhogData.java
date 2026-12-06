package com.tarsem.aradhanakirasoi;

import java.util.ArrayList;
import java.util.List;

/**
 * भोग कार्यक्रम की राशन लिस्ट। आधार मात्रा = 100 संगत के लिए।
 * नया आइटम जोड़ना हो तो नीचे एक "add(l, ...)" लाइन जोड़ें:
 *   add(l, "श्रेणी", "नाम", आधार मात्रा, "इकाई", रेट);
 */
public final class BhogData {
    private static void add(List<LineItem> l, String cat, String name, double baseQty, String unit, double rate) {
        l.add(new LineItem(cat, name, baseQty, unit, rate, false));
    }

    public static List<LineItem> items() {
        List<LineItem> l = new ArrayList<>();
        add(l, "कड़ाह प्रसाद व मिठाई", "आटा / सूजी (प्रसाद)", 4, "किलो", 42);
        add(l, "कड़ाह प्रसाद व मिठाई", "देसी घी", 4.5, "किलो", 620);
        add(l, "कड़ाह प्रसाद व मिठाई", "चीनी व भोग मिठाई", 14, "किलो", 110);
        add(l, "लंगर (छोले-पूरी-चाय)", "छोले, आलू-टमाटर व आटा", 35, "किलो", 55);
        add(l, "लंगर (छोले-पूरी-चाय)", "चाय पत्ती, दूध व पत्तल", 12, "लीटर/पैकेट", 65);
        return l;
    }

    private BhogData() {}
}
