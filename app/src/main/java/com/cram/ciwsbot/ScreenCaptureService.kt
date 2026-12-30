
package com.cram.ciwsbot

import android.app.Service
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import android.os.IBinder
import android.os.Build
import android.content.pm.ServiceInfo
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.media.projection.MediaProjection.Callback
import android.media.ImageReader
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.util.DisplayMetrics
import android.view.WindowManager
import android.graphics.PixelFormat
import android.graphics.Bitmap
import java.util.concurrent.Executors

class ScreenCaptureService : Service() {

    private var mediaProjection: MediaProjection? = null
    private var virtualDisplay: VirtualDisplay? = null
    private var imageReader: ImageReader? = null

    private val frameProcessor = ScreenFrameProcessor()
    private val frameAnalysis = FrameAnalysis()
    private val analysisExecutor = Executors.newSingleThreadExecutor()

    private val channelId = "cram_capture"

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "C-RAM Screen Capture",
                NotificationManager.IMPORTANCE_LOW
            )

            getSystemService(
                NotificationManager::class.java
            ).createNotificationChannel(channel)
        }
    }

    private fun createNotification(): Notification {
        return Notification.Builder(this, channelId)
            .setContentTitle("C-RAM CIWS BOT")
            .setContentText("Screen monitoring active")
            .setSmallIcon(android.R.drawable.ic_menu_view)
            .setOngoing(true)
            .build()
    }

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        startForeground(
            1001,
            createNotification(),
            ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION
        )

        val resultCode = intent?.getIntExtra(
            "resultCode",
            0
        ) ?: return START_NOT_STICKY

        val data = if (Build.VERSION.SDK_INT >= 33) {
            intent.getParcelableExtra(
                "resultData",
                Intent::class.java
            )
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra<Intent>("resultData")
        } ?: return START_NOT_STICKY

        val manager = getSystemService(
            MEDIA_PROJECTION_SERVICE
        ) as MediaProjectionManager

        mediaProjection = manager.getMediaProjection(
            resultCode,
            data
        )

        MonitoringStateHolder.start()
        startCapture()

        return START_NOT_STICKY
    }

    private fun startCapture() {

        val metrics = DisplayMetrics()

        @Suppress("DEPRECATION")
        val windowManager =
            getSystemService(WINDOW_SERVICE) as WindowManager

        @Suppress("DEPRECATION")
        windowManager.defaultDisplay.getRealMetrics(metrics)

        val width = metrics.widthPixels
        val height = metrics.heightPixels
        val density = metrics.densityDpi

        imageReader = ImageReader.newInstance(
            width,
            height,
            PixelFormat.RGBA_8888,
            2
        )

        imageReader?.setOnImageAvailableListener({ reader ->

            val image = reader.acquireLatestImage()
                ?: return@setOnImageAvailableListener

            try {
                val bitmap: Bitmap? = frameProcessor.process(image)

                if (bitmap != null) {
                    analysisExecutor.execute {
                        try {
                            val result = frameAnalysis.analyze(bitmap)
                            MonitoringStateHolder.updateFrame(result)
                        } finally {
                            bitmap.recycle()
                        }
                    }
                }

            } finally {
                image.close()
            }

        }, null)

        mediaProjection?.registerCallback(
            object : Callback() {
                override fun onStop() {
                    MonitoringStateHolder.stop()
                    stopSelf()
                }
            },
            null
        )

        virtualDisplay = mediaProjection?.createVirtualDisplay(
            "CRAMScreenCapture",
            width,
            height,
            density,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
            imageReader?.surface,
            null,
            null
        )
    }

    override fun onDestroy() {
        MonitoringStateHolder.stop()

        virtualDisplay?.release()
        imageReader?.close()
        mediaProjection?.stop()

        analysisExecutor.shutdownNow()

        virtualDisplay = null
        imageReader = null
        mediaProjection = null

        super.onDestroy()
    }
}
