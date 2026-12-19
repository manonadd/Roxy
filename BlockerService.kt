package com.renard.stop

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import org.json.JSONObject

class BlockerService : AccessibilityService() {
    private val h = Handler(Looper.getMainLooper())
    private var last = 0L
    private val tick = object : Runnable {
        override fun run() { verify(rootInActiveWindow?.packageName?.toString()); h.postDelayed(this, 2000) }
    }

    override fun onServiceConnected() { h.post(tick) }
    override fun onAccessibilityEvent(e: AccessibilityEvent) {
        if (e.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) verify(e.packageName?.toString())
    }

    private fun hit(n: AccessibilityNodeInfo?, kws: List<String>): Boolean {
        if (n == null) return false
        val d = (n.contentDescription ?: n.text)?.toString() ?: ""
        if (n.isSelected && kws.any { d.contains(it, true) }) return true
        for (i in 0 until n.childCount) if (hit(n.getChild(i), kws)) return true
        return false
    }

    private fun verify(pkg: String?) {
        if (pkg == null || pkg == packageName) return
        val rules = Store.data(this).optJSONArray("rules") ?: return
        var found: JSONObject? = null
        for (i in 0 until rules.length()) {
            val r = rules.getJSONObject(i)
            if (!r.optBoolean("on", true) || r.optString("pkg") != pkg) continue
            val kws = r.optString("kw").split(",").map { it.trim() }.filter { it.isNotEmpty() }
            if (kws.isEmpty() || hit(rootInActiveWindow, kws)) { found = r; break }
        }
        val r = found ?: return
        val now = System.currentTimeMillis()
        val until = Store.allowUntil(this, pkg)
        if (now < until || now - last < 2500) return
        last = now
        val g = JSONObject().put("pkg", pkg).put("app", r.optString("app")).put("tab", r.optString("tab"))
            .put("exp", until > 0 && now - until < 30_000)
        Store.sp(this).edit().putString("gate", g.toString()).apply()
        startActivity(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP))
    }

    override fun onInterrupt() {}
    override fun onDestroy() { h.removeCallbacksAndMessages(null); super.onDestroy() }
}
