package com.tarsem.aradhanakirasoi

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.TextView

/**
 * आराधना की रसोई — मुख्य स्क्रीन (Kotlin)। यहाँ से हर आइकन अपनी अलग Activity खोलता है:
 *   🛒 KiranaActivity      💍 MarriageActivity    🏠 HomeRationActivity
 *   🙏 BhogActivity        ⛺ TentActivity        🍲 RecipesActivity
 *   💰 NewPriceActivity    ↻ AppUpdateActivity
 */
class MainActivity : Activity() {

    @Suppress("DEPRECATION")
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        setContentView(R.layout.activity_main)

        try {
            val pi = packageManager.getPackageInfo(packageName, 0)
            findViewById<TextView>(R.id.txt_version).text = "संपूर्ण भारतीय रेसिपी बुक • वर्ज़न ${pi.versionName}"
            findViewById<TextView>(R.id.txt_hint_title).text = "आराधना की रसोई • वर्ज़न ${pi.versionName}"
        } catch (_: Exception) {}

        open(R.id.tile_kirana, KiranaActivity::class.java)
        open(R.id.tile_marriage, MarriageActivity::class.java)
        open(R.id.tile_home, HomeRationActivity::class.java)
        open(R.id.tile_bhog, BhogActivity::class.java)
        open(R.id.tile_tent, TentActivity::class.java)
        open(R.id.tile_rasoi, RecipesActivity::class.java)
        open(R.id.btn_prices, NewPriceActivity::class.java)
        open(R.id.btn_update, AppUpdateActivity::class.java)
    }

    private fun open(viewId: Int, screen: Class<out Activity>) {
        findViewById<android.view.View>(viewId).setOnClickListener {
            startActivity(Intent(this, screen))
        }
    }
}
