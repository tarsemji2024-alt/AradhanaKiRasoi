package com.tarsem.aradhanakirasoi;

/** 💍 मैरिज (शादी) राशन लिस्ट — सामान MarriageData.java में है। */
public class MarriageActivity extends EventBaseActivity {
    @Override protected String key() { return LineStore.MARRIAGE; }
    @Override protected String title() { return "💍 मैरिज (शादी) राशन लिस्ट"; }
    @Override protected int baseCount() { return 100; }
    @Override protected String unitLabel() { return "लोग"; }
    @Override protected int[] presets() { return new int[]{100, 200, 500}; }
}
