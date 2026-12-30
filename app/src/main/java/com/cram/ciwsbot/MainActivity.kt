
package com.cram.ciwsbot

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    private lateinit var root: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.rgb(5, 12, 9)
        window.navigationBarColor = Color.rgb(5, 12, 9)

        createInterface()
    }

    private fun createInterface() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(20, 30, 20, 20)
            setBackgroundColor(Color.rgb(5, 12, 9))
        }

        val title = TextView(this).apply {
            text = "C-RAM CIWS BOT"
            textSize = 25f
            setTextColor(Color.rgb(70, 235, 135))
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "AUTOMATIC AIRSPACE MONITORING"
            textSize = 11f
            setTextColor(Color.rgb(100, 160, 120))
            gravity = Gravity.CENTER
        }

        val status = TextView(this).apply {
            text = "SYSTEM STATUS: STANDBY"
            textSize = 14f
            setTextColor(Color.rgb(70, 235, 135))
            gravity = Gravity.CENTER
            setPadding(10, 25, 10, 25)
        }

        root.addView(title)
        root.addView(subtitle)
        root.addView(status)

        setContentView(root)
    }
}
