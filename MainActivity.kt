package com.suaraspotify

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.TextView

class MainActivity : Activity() {

    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("cfg", MODE_PRIVATE)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(48, 48, 48, 48)
        }
        status = TextView(this).apply {
            text = "Aktifkan, lalu keluar dari app. Tombol 🎤 mengambang akan muncul di atas aplikasi lain."
            textSize = 16f
            gravity = Gravity.CENTER
        }
        val always = Switch(this).apply {
            text = "Mode selalu dengar (awali dengan \"putar ...\")"
            isChecked = prefs.getBoolean("always", false)
            setOnCheckedChangeListener { _, on -> prefs.edit().putBoolean("always", on).apply() }
        }
        val start = Button(this).apply {
            text = "Aktifkan"
            setOnClickListener { activate() }
        }
        val stop = Button(this).apply {
            text = "Matikan"
            setOnClickListener {
                startService(Intent(this@MainActivity, VoiceService::class.java).setAction(VoiceService.ACTION_STOP))
                status.text = "Dimatikan"
            }
        }
        root.addView(status)
        root.addView(always)
        root.addView(start)
        root.addView(stop)
        setContentView(root)
    }

    private fun activate() {
        if (!Settings.canDrawOverlays(this)) {
            status.text = "Izinkan \"Tampil di atas aplikasi lain\" untuk Suara Spotify, lalu kembali dan tekan Aktifkan lagi."
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            return
        }
        val needed = mutableListOf<String>()
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED)
            needed.add(Manifest.permission.RECORD_AUDIO)
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
            needed.add(Manifest.permission.POST_NOTIFICATIONS)
        if (needed.isNotEmpty()) {
            requestPermissions(needed.toTypedArray(), 1)
            return
        }
        startForegroundService(Intent(this, VoiceService::class.java))
        status.text = "Aktif. Sekarang kamu bisa keluar dari app."
    }

    override fun onRequestPermissionsResult(code: Int, perms: Array<out String>, res: IntArray) {
        super.onRequestPermissionsResult(code, perms, res)
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) activate()
        else status.text = "Izin mikrofon diperlukan"
    }
}
