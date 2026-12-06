package com.tarsem.aradhanakirasoi;

import android.app.Activity;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/** इंटरनेट से टेक्स्ट (JSON) मँगाने का सहायक — बैकग्राउंड में चलता है, नतीजा स्क्रीन के धागे पर देता है। */
public final class Net {

    public interface Callback {
        /** सफल हो तो text भरा होगा, वरना error */
        void done(String text, Exception error);
    }

    public static void get(final Activity act, final String url, final Callback cb) {
        new Thread(() -> {
            String text = null;
            Exception err = null;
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
                text = new String(bos.toByteArray(), StandardCharsets.UTF_8);
            } catch (Exception e) {
                err = e;
            }
            final String ft = text;
            final Exception fe = err;
            act.runOnUiThread(() -> {
                if (!act.isFinishing()) cb.done(ft, fe);
            });
        }).start();
    }

    private Net() {}
}
