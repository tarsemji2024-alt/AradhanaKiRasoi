package com.tarsem.aradhanakirasoi

/** होम राशन (मासिक) की लिस्ट। आधार मात्रा = 4 सदस्यों के लिए। */
object HomeRationData {
    private fun add(l: MutableList<LineItem>, cat: String, name: String, baseQty: Double, unit: String, rate: Double) {
        l.add(LineItem(cat, name, baseQty, unit, rate, false))
    }

    fun items(): List<LineItem> {
        val l = mutableListOf<LineItem>()
        add(l, "अनाज व दालें", "गेहूँ का आटा", 25.0, "किलो", 36.0)
        add(l, "अनाज व दालें", "चावल व दालें", 10.0, "किलो", 115.0)
        add(l, "चाय-चीनी व तेल", "चीनी", 4.0, "किलो", 44.0)
        add(l, "चाय-चीनी व तेल", "चाय पत्ती", 0.5, "किलो", 360.0)
        add(l, "चाय-चीनी व तेल", "तेल व घी", 5.0, "लीटर", 160.0)
        return l
    }
}
