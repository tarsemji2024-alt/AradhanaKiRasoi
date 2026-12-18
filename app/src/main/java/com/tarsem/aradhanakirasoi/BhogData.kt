package com.tarsem.aradhanakirasoi

/** भोग कार्यक्रम की राशन लिस्ट। आधार मात्रा = 100 संगत के लिए। */
object BhogData {
    private fun add(l: MutableList<LineItem>, cat: String, name: String, baseQty: Double, unit: String, rate: Double) {
        l.add(LineItem(cat, name, baseQty, unit, rate, false))
    }

    fun items(): List<LineItem> {
        val l = mutableListOf<LineItem>()
        add(l, "कड़ाह प्रसाद व मिठाई", "आटा / सूजी (प्रसाद)", 4.0, "किलो", 42.0)
        add(l, "कड़ाह प्रसाद व मिठाई", "देसी घी", 4.5, "किलो", 620.0)
        add(l, "कड़ाह प्रसाद व मिठाई", "चीनी व भोग मिठाई", 14.0, "किलो", 110.0)
        add(l, "लंगर (छोले-पूरी-चाय)", "छोले, आलू-टमाटर व आटा", 35.0, "किलो", 55.0)
        add(l, "लंगर (छोले-पूरी-चाय)", "चाय पत्ती, दूध व पत्तल", 12.0, "लीटर/पैकेट", 65.0)
        return l
    }
}
