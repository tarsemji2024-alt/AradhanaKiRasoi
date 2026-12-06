package com.tarsem.aradhanakirasoi;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.os.Bundle;
import android.widget.TextView;

/**
 * आराधना की रसोई — मुख्य स्क्रीन। यहाँ से हर आइकन अपनी अलग स्क्रीन (Activity) खोलता है:
 *   🛒 KiranaActivity   💍 MarriageActivity   🏠 HomeRationActivity
 *   🙏 BhogActivity     ⛺ TentActivity        🍲 RecipesActivity
 */
public class MainActivity extends Activity {

    @SuppressWarnings("deprecation")
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_main);

        try {
            PackageInfo pi = getPackageManager().getPackageInfo(getPackageName(), 0);
            ((TextView) findViewById(R.id.txt_version)).setText("संपूर्ण भारतीय रेसिपी बुक • वर्ज़न " + pi.versionName);
            ((TextView) findViewById(R.id.txt_hint_title)).setText("आराधना की रसोई • वर्ज़न " + pi.versionName);
        } catch (Exception ignored) {}

        open(R.id.tile_kirana, KiranaActivity.class);
        open(R.id.tile_marriage, MarriageActivity.class);
        open(R.id.tile_home, HomeRationActivity.class);
        open(R.id.tile_bhog, BhogActivity.class);
        open(R.id.tile_tent, TentActivity.class);
        open(R.id.tile_rasoi, RecipesActivity.class);

        findViewById(R.id.btn_update).setOnClickListener(v -> UpdateChecker.run(this));
        findViewById(R.id.btn_prices).setOnClickListener(v -> PriceUpdater.run(this));
    }

    private void open(int tileId, final Class<? extends Activity> screen) {
        findViewById(tileId).setOnClickListener(v -> startActivity(new Intent(this, screen)));
    }
}
