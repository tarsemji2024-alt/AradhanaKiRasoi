package com.tarsem.aradhanakirasoi

/** 🏠 होम राशन (मासिक) लिस्ट Activity (अलग फाइल — HomeRationActivity.kt) */
class HomeRationActivity : EventBaseActivity() {
    override fun key(): String = LineStore.HOME
    override fun title(): String = "🏠 होम राशन लिस्ट (मासिक)"
    override fun baseCount(): Int = 4
    override fun unitLabel(): String = "सदस्य"
    override fun presets(): IntArray = intArrayOf(4, 6, 10)
}
