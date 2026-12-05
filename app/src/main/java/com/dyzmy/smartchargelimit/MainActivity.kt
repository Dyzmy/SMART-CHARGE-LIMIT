package com.dyzmy.smartchargelimit

import android.app.Activity
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var percentView: TextView
    private lateinit var stateView: TextView
    private lateinit var limitView: TextView
    private var limit = 50

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("settings", MODE_PRIVATE)
        limit = prefs.getInt("limit", 50)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(28, 48, 28, 28)
        }

        val title = TextView(this).apply {
            text = "SMART CHARGE LIMIT"
            textSize = 24f
            gravity = Gravity.CENTER
        }
        percentView = TextView(this).apply {
            textSize = 48f
            gravity = Gravity.CENTER
        }
        stateView = TextView(this).apply {
            textSize = 16f
            gravity = Gravity.CENTER
        }
        limitView = TextView(this).apply {
            textSize = 18f
            gravity = Gravity.CENTER
        }

        val slider = SeekBar(this).apply {
            max = 90
            progress = limit - 10
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    limit = progress + 10
                    limitView.text = "Had sasaran: $limit%"
                    if (fromUser) prefs.edit().putInt("limit", limit).apply()
                    refreshBattery()
                }
                override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: SeekBar?) {}
            })
        }

        val refresh = Button(this).apply {
            text = "Semak bateri"
            setOnClickListener { refreshBattery() }
        }
        val note = TextView(this).apply {
            text = "\nMod prototaip: pemantauan sahaja. Aplikasi belum mengaktifkan Bypass Charging atau memutuskan arus pengecasan. Kawalan itu memerlukan API XOS yang boleh disahkan."
            textSize = 14f
        }

        root.addView(title)
        root.addView(percentView)
        root.addView(stateView)
        root.addView(limitView)
        root.addView(slider)
        root.addView(refresh)
        root.addView(note)
        setContentView(root)
        refreshBattery()
    }

    private fun refreshBattery() {
        val battery = registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = battery?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = battery?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val status = battery?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val percent = if (level >= 0 && scale > 0) (level * 100) / scale else -1

        percentView.text = if (percent >= 0) "$percent%" else "--%"
        limitView.text = "Had sasaran: $limit%"
        stateView.text = when {
            percent < 0 -> "Status bateri tidak tersedia"
            percent >= limit && status == BatteryManager.BATTERY_STATUS_CHARGING ->
                "Had dicapai — pengecasan masih dikawal oleh sistem telefon"
            status == BatteryManager.BATTERY_STATUS_CHARGING -> "Sedang mengecas"
            status == BatteryManager.BATTERY_STATUS_FULL -> "Bateri penuh"
            else -> "Tidak mengecas"
        }
    }
}
