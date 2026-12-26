package com.k90.performance

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import kotlin.math.roundToInt

class MainActivity : Activity() {
    private lateinit var info: TextView
    private var keepAwake = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
        refreshInfo()
    }

    private fun buildScreen() {
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 24)
            setBackgroundColor(0xFFF4F6FA.toInt())
        }
        page.addView(TextView(this).apply {
            text = "K90 Performance"
            textSize = 26f
            setTextColor(0xFF172033.toInt())
            gravity = Gravity.CENTER
        }, matchWrap())
        page.addView(TextView(this).apply {
            text = "设备状态监测 · 无 Root 模式"
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(0xFF667085.toInt())
            setPadding(0, 8, 0, 22)
        }, matchWrap())
        info = TextView(this).apply {
            textSize = 16f
            setTextColor(0xFF202939.toInt())
            setPadding(18, 18, 18, 18)
            setBackgroundColor(0xFFFFFFFF.toInt())
        }
        val scroll = ScrollView(this).apply { addView(info) }
        page.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        page.addView(makeButton("刷新设备状态") { refreshInfo() }, matchWrap())
        page.addView(makeButton("保持屏幕常亮：关闭") {
            keepAwake = !keepAwake
            if (keepAwake) window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            else window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            (it as Button).text = "保持屏幕常亮：" + if (keepAwake) "开启" else "关闭"
        }, matchWrap())
        page.addView(makeButton("打开系统电池设置") {
            startActivity(Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS))
        }, matchWrap())
        page.addView(makeButton("打开系统显示设置") {
            startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS))
        }, matchWrap())
        page.addView(TextView(this).apply {
            text = "说明：普通无 Root 应用不能强制锁定 CPU/GPU 最高频率，也不能绕过系统温控。本工具显示系统允许读取的信息。"
            textSize = 12f
            setTextColor(0xFF667085.toInt())
            setPadding(4, 16, 4, 0)
        }, matchWrap())
        setContentView(page)
    }

    private fun refreshInfo() {
        val am = getSystemService(Context.ACTIVITY_SERVICE) as android.app.ActivityManager
        val memory = android.app.ActivityManager.MemoryInfo()
        am.getMemoryInfo(memory)
        val totalMb = memory.totalMem / 1024 / 1024
        val availMb = memory.availMem / 1024 / 1024
        val batteryTemp = try {
            val intent = registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            val raw = intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1) ?: -1
            if (raw > 0) "${raw / 10.0} °C" else "系统未提供"
        } catch (_: Exception) { "暂不可读取" }
        val thermal = if (Build.VERSION.SDK_INT >= 29) {
            val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
            when (pm.currentThermalStatus) {
                PowerManager.THERMAL_STATUS_NONE -> "正常"
                PowerManager.THERMAL_STATUS_LIGHT -> "轻微"
                PowerManager.THERMAL_STATUS_MODERATE -> "中等"
                PowerManager.THERMAL_STATUS_SEVERE -> "严重"
                PowerManager.THERMAL_STATUS_CRITICAL -> "临界"
                PowerManager.THERMAL_STATUS_EMERGENCY -> "紧急"
                PowerManager.THERMAL_STATUS_SHUTDOWN -> "系统即将关机"
                else -> "未知"
            }
        } else "系统版本不支持"
        val refreshRate = try {
            val rate = if (Build.VERSION.SDK_INT >= 30) display?.refreshRate else windowManager.defaultDisplay.refreshRate
            rate?.let { "${it.roundToInt()} Hz" } ?: "未知"
        } catch (_: Exception) { "未知" }
        info.text = """
            设备：${Build.MODEL}
            Android 版本：${Build.VERSION.RELEASE}

            内存总量：${totalMb} MB
            当前可用内存：${availMb} MB

            电池温度：$batteryTemp
            系统热状态：$thermal
            当前屏幕刷新率：$refreshRate

            Root 状态：本工具按无 Root 模式运行
            性能模式：由系统和厂商策略管理
        """.trimIndent()
    }

    private fun makeButton(label: String, action: (View) -> Unit) = Button(this).apply {
        text = label
        textSize = 14f
        setOnClickListener(action)
    }

    private fun matchWrap() = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 10 }
}
