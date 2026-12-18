package com.tarsem.aradhanakirasoi

import android.app.Activity
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.StandardCharsets

/** इंटरनेट से टेक्स्ट (JSON) मँगाने का सहायक — बैकग्राउंड में चलता है, नतीजा स्क्रीन के धागे पर देता है। */
object Net {
    fun get(act: Activity, url: String, cb: (text: String?, error: Exception?) -> Unit) {
        Thread {
            var text: String? = null
            var err: Exception? = null
            try {
                val c = (URL(url).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 10000
                    readTimeout = 15000
                    setRequestProperty("Cache-Control", "no-cache")
                }
                if (c.responseCode != 200) throw Exception("HTTP ${c.responseCode}")
                c.inputStream.use { input ->
                    val bos = ByteArrayOutputStream()
                    val buf = ByteArray(8192)
                    var n: Int
                    while (input.read(buf).also { n = it } != -1) {
                        bos.write(buf, 0, n)
                    }
                    text = String(bos.toByteArray(), StandardCharsets.UTF_8)
                }
            } catch (e: Exception) {
                err = e
            }
            act.runOnUiThread {
                if (!act.isFinishing) cb(text, err)
            }
        }.start()
    }
}
