package com.cram.ciwsbot

import android.content.Intent
import android.graphics.Color
import android.media.projection.MediaProjectionManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts

class MainActivity : ComponentActivity() {

    private lateinit var root: LinearLayout
    private lateinit var radar: RadarView
    private lateinit var contactsContainer: LinearLayout
    private lateinit var status: TextView
    private lateinit var statistics: TextView
    private lateinit var projectionManager: MediaProjectionManager

    private val handler = Handler(Looper.getMainLooper())

    private val updateStatistics = object : Runnable {
        override fun run() {
            val state = MonitoringStateHolder.getState()

            status.text = "SYSTEM STATUS: ${state.message}"

            statistics.text = """
                PROCESSED FRAMES: ${state.framesProcessed}
                SCREEN: ${state.lastFrameWidth} × ${state.lastFrameHeight}
                BRIGHTNESS: ${"%.1f".format(state.averageBrightness)}
            """.trimIndent()

            handler.postDelayed(this, 500)
        }
    }

    private val screenCaptureLauncher =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->

            if (result.resultCode == RESULT_OK && result.data != null) {

                val serviceIntent = Intent(
                    this,
                    ScreenCaptureService::class.java
                ).apply {
                    putExtra("resultCode", result.resultCode)
                    putExtra("resultData", result.data)
                }

                startForegroundService(serviceIntent)

            } else {
                status.text = "SCREEN CAPTURE: PERMISSION DENIED"
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.rgb(5, 12, 9)
        window.navigationBarColor = Color.rgb(5, 12, 9)

        projectionManager = getSystemService(
            MEDIA_PROJECTION_SERVICE
        ) as MediaProjectionManager

        createInterface()
    }

    override fun onResume() {
        super.onResume()
        handler.removeCallbacks(updateStatistics)
        handler.post(updateStatistics)
    }

    override fun onPause() {
        handler.removeCallbacks(updateStatistics)
        super.onPause()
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
            text = "AIRSPACE MONITORING SYSTEM"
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

        val startButton = Button(this).apply {
            text = "START SCREEN MONITORING"
            setOnClickListener {
                screenCaptureLauncher.launch(
                    projectionManager.createScreenCaptureIntent()
                )
            }
        }

        val stopButton = Button(this).apply {
            text = "STOP MONITORING"
            setOnClickListener {
                stopService(
                    Intent(
                        this@MainActivity,
                        ScreenCaptureService::class.java
                    )
                )
                MonitoringStateHolder.stop()
            }
        }

        statistics = TextView(this).apply {
            text = "PROCESSED FRAMES: 0"
            textSize = 12f
            setTextColor(Color.rgb(90, 210, 140))
            gravity = Gravity.CENTER
            setPadding(5, 12, 5, 12)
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
            text = "NO CONTACTS"
            textSize = 13f
            setTextColor(Color.rgb(110, 140, 120))
            gravity = Gravity.CENTER
            setPadding(10, 15, 10, 15)
        }

        contactsContainer.addView(empty)

        root.addView(title)
        root.addView(subtitle)
        root.addView(status)
        root.addView(startButton)
        root.addView(stopButton)
        root.addView(statistics)
        root.addView(radar, radarParams)
        root.addView(contactsTitle)
        root.addView(contactsContainer)

        setContentView(root)
    }
}

