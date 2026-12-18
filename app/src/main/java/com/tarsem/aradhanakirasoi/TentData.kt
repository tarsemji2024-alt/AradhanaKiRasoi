package com.tarsem.aradhanakirasoi

/** टेंट हाउस का सामान। आधार मात्रा = 100 वर्ग फुट के टेंट के लिए। */
object TentData {
    private fun add(l: MutableList<LineItem>, cat: String, name: String, baseQty: Double, unit: String, rate: Double) {
        l.add(LineItem(cat, name, baseQty, unit, rate, false))
    }

    val PRESET_LABELS = arrayOf(
        "10 x 10 फीट टेंट (25-30 लोग)",
        "15 x 15 फीट टेंट (50-60 लोग)",
        "20 x 30 फीट टेंट (100-150 लोग)",
        "30 x 45 फीट टेंट (250-300 लोग)",
        "40 x 60 फीट टेंट (500+ लोग)"
    )
    val PRESET_W = intArrayOf(10, 15, 20, 30, 40)
    val PRESET_L = intArrayOf(10, 15, 30, 45, 60)
    const val DEFAULT_PRESET = 2

    fun items(): List<LineItem> {
        val l = mutableListOf<LineItem>()
        add(l, "टेंट व गद्दे", "टेंट पाइप व तिरपाल सेट", 1.0, "सेट", 800.0)
        add(l, "टेंट व गद्दे", "गद्दे (Mattresses)", 4.0, "गद्दे", 80.0)
        add(l, "टेंट व गद्दे", "चादरें व कनात (पर्दे)", 6.0, "नग", 60.0)
        add(l, "कुर्सियाँ व मेज", "कुर्सियाँ (Chairs)", 15.0, "कुर्सी", 15.0)
        add(l, "कुर्सियाँ व मेज", "मेज व मेज कवर", 2.0, "सेट", 140.0)
        add(l, "लाइट व पंखे", "LED लाइट व स्टैंड पंखे", 3.0, "नग", 150.0)
        return l
    }
}
