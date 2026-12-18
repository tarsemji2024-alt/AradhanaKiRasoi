package com.tarsem.aradhanakirasoi

/** 🙏 भोग कार्यक्रम राशन लिस्ट Activity (अलग फाइल — BhogActivity.kt) */
class BhogActivity : EventBaseActivity() {
    override fun key(): String = LineStore.BHOG
    override fun title(): String = "🙏 भोग कार्यक्रम राशन लिस्ट"
    override fun baseCount(): Int = 100
    override fun unitLabel(): String = "संगत"
    override fun presets(): IntArray = intArrayOf(100, 250)
}
