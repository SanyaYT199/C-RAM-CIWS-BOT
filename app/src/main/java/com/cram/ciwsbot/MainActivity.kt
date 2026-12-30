
package com.cram.ciwsbot

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    private lateinit var root: LinearLayout
    private lateinit var radar: RadarView
    private lateinit var contactsContainer: LinearLayout
    private lateinit var status: TextView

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
            setPadding(16, 25, 16, 15)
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

        status = TextView(this).apply {
            text = "SYSTEM STATUS: STANDBY"
            textSize = 13f
            setTextColor(Color.rgb(70, 235, 135))
            gravity = Gravity.CENTER
            setPadding(10, 15, 10, 15)
        }

        radar = RadarView(this)

        val radarParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            330
        )

        val contactsTitle = TextView(this).apply {
            text = "DETECTED CONTACTS"
            textSize = 17f
            setTextColor(Color.rgb(70, 235, 135))
            setPadding(5, 20, 5, 12)
        }

        contactsContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val empty = TextView(this).apply {
            text = "NO TARGETS DETECTED"
            textSize = 13f
            setTextColor(Color.rgb(110, 140, 120))
            gravity = Gravity.CENTER
            setPadding(10, 15, 10, 15)
        }

        contactsContainer.addView(empty)

        root.addView(title)
        root.addView(subtitle)
        root.addView(status)
        root.addView(radar, radarParams)
        root.addView(contactsTitle)
        root.addView(contactsContainer)

        setContentView(root)
    }
}
