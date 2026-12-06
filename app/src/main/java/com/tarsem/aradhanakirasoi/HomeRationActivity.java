package com.tarsem.aradhanakirasoi;

/** 🏠 होम राशन (मासिक) लिस्ट — सामान HomeRationData.java में है। */
public class HomeRationActivity extends EventBaseActivity {
    @Override protected String key() { return LineStore.HOME; }
    @Override protected String title() { return "🏠 होम राशन लिस्ट (मासिक)"; }
    @Override protected int baseCount() { return 4; }
    @Override protected String unitLabel() { return "सदस्य"; }
    @Override protected int[] presets() { return new int[]{4, 6, 10}; }
}
