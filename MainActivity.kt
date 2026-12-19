package com.renard.stop

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.webkit.JavascriptInterface
import android.webkit.WebView

class MainActivity : Activity() {
    private lateinit var wv: WebView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        wv = WebView(this)
        wv.settings.javaScriptEnabled = true
        wv.settings.domStorageEnabled = true
        wv.settings.allowUniversalAccessFromFileURLs = true
        wv.addJavascriptInterface(Bridge(), "Android")
        setContentView(wv)
        wv.loadUrl("file:///android_asset/index.html")
    }

    override fun onResume() { super.onResume(); wv.evaluateJavascript("if(window.start)start()", null) }

    override fun onBackPressed() { if (Store.gate(this).isNotEmpty()) Store.home(this) else super.onBackPressed() }

    inner class Bridge {
        @JavascriptInterface fun load(): String = Store.sp(this@MainActivity).getString("data", "") ?: ""
        @JavascriptInterface fun save(s: String) { Store.sp(this@MainActivity).edit().putString("data", s).apply() }
        @JavascriptInterface fun gate(): String = Store.gate(this@MainActivity)
        @JavascriptInterface fun allow(min: Int) { runOnUiThread { Store.allow(this@MainActivity, min) } }
        @JavascriptInterface fun home() { runOnUiThread { Store.home(this@MainActivity) } }
        @JavascriptInterface fun post(url: String, key: String, body: String, cb: String) {
            Thread {
                val out: String = try {
                    val c = java.net.URL(url).openConnection() as java.net.HttpURLConnection
                    c.requestMethod = "POST"; c.connectTimeout = 15000; c.readTimeout = 30000; c.doOutput = true
                    c.setRequestProperty("Content-Type", "application/json")
                    c.setRequestProperty("Authorization", "Bearer $key")
                    c.outputStream.use { it.write(body.toByteArray()) }
                    val st = if (c.responseCode < 400) c.inputStream else c.errorStream
                    st?.bufferedReader()?.use { it.readText() } ?: "{}"
                } catch (e: Exception) {
                    "{\"error\":{\"message\":\"" + (e.message ?: "réseau").replace("\"", "'") + "\"}}"
                }
                runOnUiThread { wv.evaluateJavascript(cb + "(" + org.json.JSONObject.quote(out) + ")", null) }
            }.start()
        }
        @JavascriptInterface fun access() { runOnUiThread { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) } }
    }
}
