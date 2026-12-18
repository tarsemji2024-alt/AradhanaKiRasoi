package com.tarsem.aradhanakirasoi

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.TextView
import org.json.JSONObject

/** ↻ ऐप अपडेट Activity (अलग फाइल — AppUpdateActivity.kt) */
class AppUpdateActivity : Activity() {

    companion object {
        const val URL = "https://raw.githubusercontent.com/tarsemji2024-alt/AradhanaKiRasoi/main/version.json"
    }

    private lateinit var txtCurrent: TextView
    private lateinit var txtStatus: TextView
    private lateinit var txtNotes: TextView
    private lateinit var txtLink: TextView
    private lateinit var btnDownload: TextView
    private var apkUrl: String = "https://github.com/tarsemji2024-alt/AradhanaKiRasoi/releases/latest"

    @Suppress("DEPRECATION")
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        setContentView(R.layout.activity_app_update)

        Ui.setupTop(this, "↻ ऐप अपडेट", null, null)

        txtCurrent = findViewById(R.id.txt_current_version)
        txtStatus = findViewById(R.id.txt_update_status)
        txtNotes = findViewById(R.id.txt_release_notes)
        txtLink = findViewById(R.id.txt_apk_link)
        btnDownload = findViewById(R.id.btn_download_apk)

        try {
            val pi = packageManager.getPackageInfo(packageName, 0)
            txtCurrent.text = "मौजूदा ऐप वर्ज़न: ${pi.versionName} (Code ${pi.versionCode})"
        } catch (_: Exception) {}

        findViewById<View>(R.id.btn_check_now).setOnClickListener { checkUpdate() }
        btnDownload.setOnClickListener {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(apkUrl)))
        }

        checkUpdate()
    }

    @Suppress("DEPRECATION")
    private fun checkUpdate() {
        txtStatus.text = "नया अपडेट चेक किया जा रहा है…"
        btnDownload.visibility = View.GONE
        txtNotes.visibility = View.GONE
        txtLink.visibility = View.GONE

        Net.get(this, "$URL?t=${System.currentTimeMillis()}") { text, err ->
            if (err != null || text == null) {
                txtStatus.text = "अपडेट चेक नहीं हो सका। इंटरनेट चालू करके दोबारा कोशिश करें।"
                return@get
            }
            try {
                val j = JSONObject(text)
                val remote = j.optInt("versionCode", 0)
                val name = j.optString("versionName", "")
                val notes = j.optString("releaseNotes", j.optString("notes", ""))
                apkUrl = j.optString("apkUrl", apkUrl)

                val pi = packageManager.getPackageInfo(packageName, 0)
                if (remote > pi.versionCode) {
                    txtStatus.text = "🎉 नया वर्ज़न $name (Code $remote) उपलब्ध है!"
                    if (notes.isNotEmpty()) {
                        txtNotes.text = notes
                        txtNotes.visibility = View.VISIBLE
                    }
                    txtLink.text = apkUrl
                    txtLink.visibility = View.VISIBLE
                    btnDownload.visibility = View.VISIBLE
                } else {
                    txtStatus.text = "✅ आप नवीनतम वर्ज़न (${pi.versionName}) पर हैं।"
                }
            } catch (_: Exception) {
                txtStatus.text = "वर्शन की जानकारी पढ़ी नहीं जा सकी।"
            }
        }
    }
}
