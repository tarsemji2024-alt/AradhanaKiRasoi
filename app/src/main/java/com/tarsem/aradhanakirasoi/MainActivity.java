package com.tarsem.aradhanakirasoi;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {

    private static final int REQ_PICK_HTML = 901;
    private WebView webView;

    @SuppressLint({"SetJavaScriptEnabled", "AddJavascriptInterface"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        webView = new WebView(this);
        webView.setBackgroundColor(0xFF1A1B26);

        WebSettings ws = webView.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        ws.setAllowFileAccess(true);
        ws.setBuiltInZoomControls(false);

        webView.setWebViewClient(new WebViewClient());
        webView.setWebChromeClient(new WebChromeClient());
        webView.addJavascriptInterface(new AndroidBridge(), "AndroidApp");

        setContentView(webView);
        webView.loadUrl("file:///android_asset/index.html");
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_PICK_HTML && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri uri = data.getData();
            try (InputStream in = getContentResolver().openInputStream(uri)) {
                if (in == null) return;
                ByteArrayOutputStream bos = new ByteArrayOutputStream();
                byte[] buf = new byte[8192];
                int n;
                while ((n = in.read(buf)) != -1) bos.write(buf, 0, n);
                String htmlContent = new String(bos.toByteArray(), StandardCharsets.UTF_8);
                String b64 = Base64.encodeToString(htmlContent.getBytes(StandardCharsets.UTF_8), Base64.NO_WRAP);
                String name = uri.getLastPathSegment();
                if (name == null) name = "custom_recipes.html";
                final String safeName = name.replace("'", "\\'");
                webView.post(() -> webView.evaluateJavascript(
                        "if (window.onExternalHtmlLoaded) window.onExternalHtmlLoaded('" + safeName + "', '" + b64 + "');",
                        null));
                Toast.makeText(this, "✅ HTML रेसिपी फ़ाइल लोड हो गई", Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                Toast.makeText(this, "फ़ाइल पढ़ी नहीं जा सकी: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    private final class AndroidBridge {
        @JavascriptInterface
        public void pickHtmlFile() {
            runOnUiThread(() -> {
                Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                i.addCategory(Intent.CATEGORY_OPENABLE);
                i.setType("*/*");
                startActivityForResult(i, REQ_PICK_HTML);
            });
        }

        @JavascriptInterface
        public void fetchPrices(final String url) {
            new Thread(() -> {
                try {
                    HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
                    c.setConnectTimeout(10000);
                    c.setReadTimeout(15000);
                    c.setRequestProperty("Cache-Control", "no-cache");
                    if (c.getResponseCode() != 200) throw new Exception("HTTP " + c.getResponseCode());
                    InputStream in = c.getInputStream();
                    ByteArrayOutputStream bos = new ByteArrayOutputStream();
                    byte[] buf = new byte[8192];
                    int n;
                    while ((n = in.read(buf)) != -1) bos.write(buf, 0, n);
                    in.close();
                    final String b64 = Base64.encodeToString(bos.toByteArray(), Base64.NO_WRAP);
                    webView.post(() -> webView.evaluateJavascript(
                            "if (window.onPricesLoaded) window.onPricesLoaded('" + b64 + "');", null));
                } catch (Exception e) {
                    webView.post(() -> webView.evaluateJavascript(
                            "if (window.onPricesFailed) window.onPricesFailed();", null));
                }
            }).start();
        }

        @JavascriptInterface
        public void shareWhatsApp(String text) {
            runOnUiThread(() -> {
                try {
                    Intent send = new Intent(Intent.ACTION_SEND);
                    send.setType("text/plain");
                    send.putExtra(Intent.EXTRA_TEXT, text);
                    send.setPackage("com.whatsapp");
                    startActivity(send);
                } catch (Exception e) {
                    try {
                        Intent send2 = new Intent(Intent.ACTION_SEND);
                        send2.setType("text/plain");
                        send2.putExtra(Intent.EXTRA_TEXT, text);
                        startActivity(Intent.createChooser(send2, "लिस्ट शेयर करें"));
                    } catch (Exception ex) {
                        Toast.makeText(MainActivity.this, "शेयर नहीं हो सका", Toast.LENGTH_SHORT).show();
                    }
                }
            });
        }

        @JavascriptInterface
        public void copyText(String text) {
            runOnUiThread(() -> {
                ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null) {
                    cm.setPrimaryClip(ClipData.newPlainText("AradhanaKiRasoi", text));
                    Toast.makeText(MainActivity.this, "✅ कॉपी हो गया है!", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }
}
