package com.tarsem.aradhanakirasoi

/** मैरिज / होम राशन / भोग / टेंट की लिस्ट का एक आइटम। baseQty = आधार संख्या (जैसे 100 लोग) के लिए मात्रा। */
data class LineItem(
    var cat: String,
    var name: String,
    var baseQty: Double,
    var unit: String,
    var rate: Double,
    var custom: Boolean
)
