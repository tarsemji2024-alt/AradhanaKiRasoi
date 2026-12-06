package com.tarsem.aradhanakirasoi;

/** 🙏 भोग कार्यक्रम राशन लिस्ट — सामान BhogData.java में है। */
public class BhogActivity extends EventBaseActivity {
    @Override protected String key() { return LineStore.BHOG; }
    @Override protected String title() { return "🙏 भोग कार्यक्रम राशन लिस्ट"; }
    @Override protected int baseCount() { return 100; }
    @Override protected String unitLabel() { return "संगत"; }
    @Override protected int[] presets() { return new int[]{100, 250}; }
}
