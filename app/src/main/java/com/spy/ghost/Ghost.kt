package com.spy.ghost

import android.annotation.SuppressLint
import android.content.Context
import android.os.BatteryManager
import android.os.Build
import android.provider.Settings
import org.json.JSONObject

object Ghost {
    lateinit var ctx: Context

    @SuppressLint("HardwareIds")
    val id: String by lazy {
        Settings.Secure.getString(ctx.contentResolver, Settings.Secure.ANDROID_ID) ?: "unknown"
    }

    fun battery(): Int {
        val bm = ctx.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        return bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
    }

    fun hello(): String = JSONObject()
        .put("t", "hello")
        .put("id", id)
        .put("model", Build.MODEL)
        .put("brand", Build.BRAND)
        .put("sdk", Build.VERSION.SDK_INT)
        .put("battery", battery())
        .toString()
}
