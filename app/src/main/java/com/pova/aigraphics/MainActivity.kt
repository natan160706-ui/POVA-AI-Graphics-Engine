package com.pova.aigraphics

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.content.Context
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private val bg = Color.rgb(9, 14, 27)
    private val panel = Color.rgb(19, 29, 49)
    private val cyan = Color.rgb(0, 200, 255)
    private val muted = Color.rgb(180, 192, 210)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg

        val scroll = ScrollView(this)
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(28))
            setBackgroundColor(bg)
        }

        page.addView(text("POVA AI", 34, cyan, true))
        page.addView(text("GRAPHICS ENGINE", 18, Color.WHITE, true))
        page.addView(text("ANDROID GAME COMPANION", 11, muted, true).apply {
            letterSpacing = 0.12f
            setPadding(0, dp(4), 0, dp(20))
        })

        val status = card()
        status.addView(text("DEVICE DASHBOARD", 13, cyan, true))
        status.addView(text("Device: ${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}", 15, Color.WHITE, true))
        status.addView(text("Android ${android.os.Build.VERSION.RELEASE}  •  API ${android.os.Build.VERSION.SDK_INT}", 13, muted, false))
        page.addView(status)

        page.addView(section("PERFORMANCE PROFILE"))
        val profileText = text("Balanced profile selected", 16, Color.WHITE, true)
        val profileCard = card()
        profileCard.addView(profileText)
        profileCard.addView(text("Choose a usage profile. These buttons only change the app's saved preference; they do not overclock the GPU or modify another game's internal graphics.", 12, muted, false))
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val prefs = getSharedPreferences("pova_settings", Context.MODE_PRIVATE)
        val profiles = listOf("Balanced", "Battery", "Performance")
        fun selectProfile(name: String) {
            prefs.edit().putString("profile", name).apply()
            profileText.text = "$name profile selected"
        }
        profiles.forEach { name ->
            val b = Button(this).apply {
                text = name
                textSize = 10f
                isAllCaps = false
                setOnClickListener { selectProfile(name) }
            }
            row.addView(b, LinearLayout.LayoutParams(0, dp(48), 1f).apply {
                setMargins(dp(2), dp(8), dp(2), 0)
            })
        }
        profileCard.addView(row)
        page.addView(profileCard)
        selectProfile(prefs.getString("profile", "Balanced") ?: "Balanced")

        page.addView(section("QUICK GUIDANCE"))
        page.addView(infoCard("Before gaming", "Close unused apps, keep at least 15–20% storage free, and avoid playing while the phone is overheating."))
        page.addView(infoCard("Graphics settings", "Start with the game's recommended preset. Reduce shadows or effects first if frame rate is unstable."))
        page.addView(infoCard("Refresh rate", "Use the display refresh-rate option available in your phone settings. The game must also support the selected rate."))
        page.addView(infoCard("Temperature", "If the device becomes uncomfortably hot, pause the game and let it cool. This app does not read hidden thermal sensors."))

        page.addView(section("IMPORTANT LIMITATIONS"))
        page.addView(infoCard("No fake AI / DLSS claims", "This starter version is a companion dashboard. It does not inject into games, change GPU drivers, force FPS, or provide DLSS-style frame generation. Android normally restricts those operations for other apps."))

        page.addView(text("POVA AI Graphics Engine  •  Version 1.0", 11, muted, false).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(24), 0, 0)
        })

        scroll.addView(page)
        setContentView(scroll)
    }

    private fun section(label: String): TextView =
        text(label, 13, cyan, true).apply { setPadding(0, dp(22), 0, dp(8)) }

    private fun infoCard(title: String, body: String): LinearLayout {
        return card().apply {
            addView(text(title, 16, Color.WHITE, true))
            addView(text(body, 13, muted, false))
        }
    }

    private fun card(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(16), dp(16), dp(16), dp(16))
        setBackgroundColor(panel)
        val lp = LinearLayout.LayoutParams(-1, -2)
        lp.bottomMargin = dp(10)
        layoutParams = lp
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
