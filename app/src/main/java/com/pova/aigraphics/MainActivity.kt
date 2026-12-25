package com.pova.aigraphics

import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.BatteryManager
import android.os.Bundle
import android.os.Environment
import android.os.StatFs
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.util.Locale

class MainActivity : Activity() {
    private val bg = Color.rgb(8, 13, 25)
    private val panel = Color.rgb(19, 29, 49)
    private val cyan = Color.rgb(0, 210, 255)
    private val muted = Color.rgb(177, 192, 213)
    private lateinit var stats: TextView
    private lateinit var profileText: TextView
    private lateinit var prefs: android.content.SharedPreferences
    private var profile = "Balanced"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        prefs = getSharedPreferences("pova_settings", Context.MODE_PRIVATE)
        profile = prefs.getString("profile", "Balanced") ?: "Balanced"

        val scroll = ScrollView(this)
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(22), dp(18), dp(30))
            setBackgroundColor(bg)
        }

        page.addView(text("POVA AI", 32, cyan, true))
        page.addView(text("GRAPHICS ENGINE  •  v1.1", 16, Color.WHITE, true))
        page.addView(text("ANDROID GAMING OPTIMIZER & DEVICE COMPANION", 10, muted, true).apply {
            letterSpacing = 0.08f
            setPadding(0, dp(5), 0, dp(18))
        })

        val device = card()
        device.addView(text("DEVICE PROFILE", 12, cyan, true))
        device.addView(text("${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}", 17, Color.WHITE, true))
        device.addView(text("Android ${android.os.Build.VERSION.RELEASE}  •  API ${android.os.Build.VERSION.SDK_INT}", 12, muted, false))
        device.addView(text("CPU: ${android.os.Build.HARDWARE}  •  ABI: ${android.os.Build.SUPPORTED_ABIS.firstOrNull() ?: "Unknown"}", 11, muted, false))
        page.addView(device)

        page.addView(section("LIVE DEVICE MONITOR"))
        stats = text("", 13, Color.WHITE, false)
        val monitor = card()
        monitor.addView(stats)
        val refresh = Button(this).apply {
            text = "Refresh device status"
            isAllCaps = false
            setOnClickListener { updateStats() }
        }
        monitor.addView(refresh)
        page.addView(monitor)
        updateStats()

        page.addView(section("GAMING PROFILES"))
        profileText = text("", 15, Color.WHITE, true)
        val profileCard = card()
        profileCard.addView(profileText)
        profileCard.addView(text("Profiles save your preferred in-app recommendations. Android does not allow this app to overclock the GPU or force another game's FPS.", 12, muted, false))
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        listOf("Battery", "Balanced", "Performance").forEach { name ->
            row.addView(Button(this).apply {
                text = name
                textSize = 10f
                isAllCaps = false
                setOnClickListener { setProfile(name) }
            }, LinearLayout.LayoutParams(0, dp(48), 1f).apply { setMargins(dp(2), dp(8), dp(2), 0) })
        }
        profileCard.addView(row)
        profileCard.addView(text("Current recommendation:", 12, cyan, true).apply { setPadding(0, dp(12), 0, dp(3)) })
        val advice = text("", 12, muted, false)
        profileCard.addView(advice)
        page.addView(profileCard)
        setProfile(profile, advice)

        page.addView(section("QUICK SYSTEM SHORTCUTS"))
        val shortcuts = card()
        shortcuts.addView(actionButton("Display settings", Settings.ACTION_DISPLAY_SETTINGS))
        shortcuts.addView(actionButton("Battery settings", Settings.ACTION_BATTERY_SAVER_SETTINGS))
        shortcuts.addView(actionButton("App information", Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            setOnClickListener {
                val i = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = android.net.Uri.parse("package:$packageName")
                }
                startActivity(i)
            }
        })
        page.addView(shortcuts)

        page.addView(section("GAME-READY CHECKLIST"))
        val checklist = card()
        listOf(
            "Close apps you are not using",
            "Keep at least 15–20% storage free",
            "Avoid charging while playing demanding games if the phone gets hot",
            "Use the game's stable graphics preset",
            "Lower shadows and effects before lowering resolution",
            "Allow the phone to cool if performance drops from heat"
        ).forEach { label ->
            val cb = android.widget.CheckBox(this).apply {
                text = label
                textSize = 12f
                setTextColor(Color.WHITE)
                buttonTintList = android.content.res.ColorStateList.valueOf(cyan)
                setPadding(0, dp(3), 0, dp(3))
            }
            checklist.addView(cb)
        }
        page.addView(checklist)

        page.addView(section("WHAT THIS APP CAN AND CANNOT DO"))
        page.addView(infoCard("Available now", "Live battery, memory and storage readings; display refresh-rate information; device details; saved usage profiles; Android settings shortcuts; and a practical gaming checklist."))
        page.addView(infoCard("Honest limitation", "This app does not inject into games, replace GPU drivers, unlock hidden refresh rates, render DLSS/FSR, generate AI frames, or universally upscale other apps. Those features require game/driver-level support or privileged system access."))
        page.addView(text("Designed as a safe Android companion • No root required • No background service", 10, muted, false).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(22), 0, 0)
        })

        scroll.addView(page)
        setContentView(scroll)
    }

    private fun setProfile(name: String, advice: TextView? = null) {
        profile = name
        prefs.edit().putString("profile", name).apply()
        profileText.text = "$name profile selected"
        val recommendation = when (name) {
            "Battery" -> "Use medium graphics, cap FPS to a stable value, reduce brightness, and enable your phone's battery saver when needed."
            "Performance" -> "Use the highest stable in-game preset, close background apps, keep the phone cool, and avoid unstable maximum FPS."
            else -> "Start with the game's recommended preset. Prioritize stable frame pacing over peak FPS."
        }
        advice?.text = recommendation
    }

    private fun updateStats() {
        val bm = getSystemService(BATTERY_SERVICE) as BatteryManager
        val battery = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        val am = getSystemService(ACTIVITY_SERVICE) as ActivityManager
        val mi = ActivityManager.MemoryInfo()
        am.getMemoryInfo(mi)
        val totalRam = mi.totalMem / (1024.0 * 1024.0 * 1024.0)
        val freeRam = mi.availMem / (1024.0 * 1024.0 * 1024.0)
        val stat = StatFs(Environment.getDataDirectory().path)
        val totalStorage = stat.totalBytes / (1024.0 * 1024.0 * 1024.0)
        val freeStorage = stat.availableBytes / (1024.0 * 1024.0 * 1024.0)
        val displayHz = if (android.os.Build.VERSION.SDK_INT >= 23) windowManager.defaultDisplay.refreshRate else 0f
        stats.text = String.format(Locale.US,
            "Battery: %s\nRAM available: %.1f GB / %.1f GB\nInternal storage free: %.1f GB / %.1f GB\nDisplay refresh rate: %.0f Hz\n\nValues are read from standard Android APIs; available RAM changes as apps run.",
            if (battery in 0..100) "$battery%" else "Unavailable", freeRam, totalRam, freeStorage, totalStorage, displayHz)
    }

    private fun actionButton(label: String, action: String): Button = Button(this).apply {
        text = label
        isAllCaps = false
        setOnClickListener {
            try { startActivity(Intent(action)) } catch (_: Exception) { }
        }
    }

    private fun section(label: String): TextView =
        text(label, 12, cyan, true).apply { setPadding(0, dp(20), 0, dp(8)) }

    private fun infoCard(title: String, body: String): LinearLayout =
        card().apply {
            addView(text(title, 15, Color.WHITE, true))
            addView(text(body, 12, muted, false))
        }

    private fun card(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(15), dp(14), dp(15), dp(14))
        setBackgroundColor(panel)
        layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(9) }
    }

    private fun text(value: String, size: Int, color: Int, bold: Boolean): TextView =
        TextView(this).apply {
            text = value
            textSize = size.toFloat()
            setTextColor(color)
            if (bold) setTypeface(null, Typeface.BOLD)
            setPadding(0, dp(3), 0, dp(5))
        }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
