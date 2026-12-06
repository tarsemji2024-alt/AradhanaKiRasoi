package com.tarsem.aradhanakirasoi;

import java.util.ArrayList;
import java.util.List;

/**
 * मैरिज (शादी) की राशन लिस्ट। आधार मात्रा = 100 लोगों के लिए।
 * नया आइटम जोड़ना हो तो नीचे एक "add(l, ...)" लाइन जोड़ें:
 *   add(l, "श्रेणी", "नाम", आधार मात्रा, "इकाई", रेट);
 */
public final class MarriageData {
    private static void add(List<LineItem> l, String cat, String name, double baseQty, String unit, double rate) {
        l.add(new LineItem(cat, name, baseQty, unit, rate, false));
    }

    public static List<LineItem> items() {
        List<LineItem> l = new ArrayList<>();
        add(l, "मिठाइयाँ (100 लोगों के अनुसार)", "लड्डू (बेसन / बूंदी)", 6, "किलो", 260);
        add(l, "मिठाइयाँ (100 लोगों के अनुसार)", "गुलाब जामुन", 5, "किलो", 280);
        add(l, "मिठाइयाँ (100 लोगों के अनुसार)", "खोया बर्फी", 5, "किलो", 380);
        add(l, "मिठाइयाँ (100 लोगों के अनुसार)", "जलेबी", 4, "किलो", 180);
        add(l, "सब्ज़ियाँ व छोले", "काबुली छोले", 5, "किलो", 135);
        add(l, "सब्ज़ियाँ व छोले", "पनीर", 5, "किलो", 360);
        add(l, "सब्ज़ियाँ व छोले", "आलू, टमाटर व प्याज़", 26, "किलो", 32);
        add(l, "चीनी, चायपत्ती व पूरा राशन", "चीनी", 8, "किलो", 44);
        add(l, "चीनी, चायपत्ती व पूरा राशन", "चाय पत्ती", 0.6, "किलो", 360);
        add(l, "चीनी, चायपत्ती व पूरा राशन", "दूध, तेल, आटा व चावल", 38, "किलो/लीटर", 75);
        return l;
    }

    private MarriageData() {}
}
