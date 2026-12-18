package com.tarsem.aradhanakirasoi

/** 💍 मैरिज (शादी) राशन लिस्ट Activity (अलग फाइल — MarriageActivity.kt) */
class MarriageActivity : EventBaseActivity() {
    override fun key(): String = LineStore.MARRIAGE
    override fun title(): String = "💍 मैरिज (शादी) राशन लिस्ट"
    override fun baseCount(): Int = 100
    override fun unitLabel(): String = "लोग"
    override fun presets(): IntArray = intArrayOf(100, 200, 500)
}
