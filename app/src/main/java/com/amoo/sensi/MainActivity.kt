package com.amoo.sensi

import android.app.ActivityManager
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.StatFs
import android.provider.Settings
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private val red = 0xFFE53935.toInt()
    private val white = 0xFFFFFFFF.toInt()
    private lateinit var info: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        info = TextView(this).apply {
            setTextColor(white)
            textSize = 15f
            setPadding(dp(16), dp(16), dp(16), dp(16))
            setBackgroundColor(0xFF141414.toInt())
        }

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(32), dp(16), dp(32))
            addView(TextView(this@MainActivity).apply {
                text = "3AMOO SENSI"
                textSize = 28f
                setTextColor(red)
            })
            addView(info)
            addView(button("Refresh info") { refreshInfo() })
            addView(button("Display settings") { open(Settings.ACTION_DISPLAY_SETTINGS) })
            addView(button("Battery settings") { open(Settings.ACTION_BATTERY_SAVER_SETTINGS) })
            addView(button("Manage apps") { open(Settings.ACTION_APPLICATION_SETTINGS) })
            addView(button("Storage settings") { open(Settings.ACTION_INTERNAL_STORAGE_SETTINGS) })
        }

        setContentView(ScrollView(this).apply {
            setBackgroundColor(0xFF000000.toInt())
            addView(page)
        })
        refreshInfo()
    }

    override fun onResume() {
        super.onResume()
        refreshInfo()
    }

    private fun refreshInfo() {
        val am = getSystemService(ACTIVITY_SERVICE) as ActivityManager
        val mi = ActivityManager.MemoryInfo()
        am.getMemoryInfo(mi)

        val stat = StatFs(Environment.getDataDirectory().path)

        val battery = registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = battery?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = battery?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val percent = if (scale > 0) level * 100 / scale else -1

        val hz = display?.refreshRate?.let { String.format("%.0f Hz", it) } ?: "unknown"

        info.text = listOf(
            "Device: ${Build.MANUFACTURER} ${Build.MODEL}",
            "Android: ${Build.VERSION.RELEASE}",
            "CPU cores: ${Runtime.getRuntime().availableProcessors()}",
            "RAM available: ${mb(mi.availMem)} of ${mb(mi.totalMem)}",
            "Low memory: ${if (mi.lowMemory) "YES" else "no"}",
            "Storage free: ${mb(stat.availableBytes)} of ${mb(stat.totalBytes)}",
            "Battery: $percent%",
            "Screen refresh rate: $hz"
        ).joinToString("\n")
    }

    private fun mb(bytes: Long): String = String.format("%.0f MB", bytes / 1048576.0)

    private fun button(label: String, onClick: () -> Unit): Button =
        Button(this).apply {
            text = label
            isAllCaps = false
            setTextColor(white)
            setBackgroundColor(red)
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
                .apply { topMargin = dp(8) }
            setOnClickListener { onClick() }
        }

    private fun open(action: String) {
        try {
            startActivity(Intent(action))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, "This screen is not available", Toast.LENGTH_SHORT).show()
        }
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()
}
