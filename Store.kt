package com.renard.stop

import android.content.Context
import android.content.Intent
import org.json.JSONObject

object Store {
    fun sp(c: Context) = c.getSharedPreferences("p", Context.MODE_PRIVATE)
    fun data(c: Context): JSONObject = try { JSONObject(sp(c).getString("data", "{}") ?: "{}") } catch (e: Exception) { JSONObject() }
    fun gate(c: Context): String = sp(c).getString("gate", "") ?: ""
    fun allowUntil(c: Context, pkg: String) = sp(c).getLong("a_$pkg", 0L)
    fun allow(c: Context, min: Int) {
        val pkg = JSONObject(gate(c)).getString("pkg")
        sp(c).edit().putLong("a_$pkg", System.currentTimeMillis() + min * 60_000L).remove("gate").apply()
        c.packageManager.getLaunchIntentForPackage(pkg)?.let { c.startActivity(it) }
    }
    fun home(c: Context) {
        sp(c).edit().remove("gate").apply()
        c.startActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}
