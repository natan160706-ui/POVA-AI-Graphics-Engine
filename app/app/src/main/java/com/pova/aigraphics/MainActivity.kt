
package com.pova.aigraphics

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.rgb(10, 15, 30)
        window.navigationBarColor = Color.rgb(10, 15, 30)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 28, 28, 28)
            setBackgroundColor(Color.rgb(10, 15, 30))
        }

        val title = TextView(this).apply {
            text = "POVA AI"
            textSize = 34f
            setTextColor(Color.rgb(0, 200, 255))
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "GRAPHICS ENGINE"
            textSize = 20f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        val description = TextView(this).apply {
            text = "\nWelcome to POVA AI Graphics Engine\n\n" +
                "Game Performance Dashboard\n" +
                "Graphics Optimization\n" +
                "FPS Monitoring\n" +
                "Device Information\n\n" +
                "Select your game to get started."
            textSize = 15f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }

        root.addView(title)
        root.addView(subtitle)
        root.addView(description)

        setContentView(root)
    }
}
