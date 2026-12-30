package com.cram.ciwsbot

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.util.Log
import android.view.accessibility.AccessibilityEvent

class GameCameraAccessibilityService : AccessibilityService() {

    companion object {
        @Volatile
        var instance: GameCameraAccessibilityService? = null
            private set
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        Log.d("CRAM", "Camera control connected")
    }

    fun moveCamera(deltaX: Float, deltaY: Float): Boolean {
        val width = resources.displayMetrics.widthPixels.toFloat()
        val height = resources.displayMetrics.heightPixels.toFloat()

        // Правая область экрана — зона поворота камеры.
        val startX = width * 0.78f
        val startY = height * 0.55f

        val maxMoveX = width * 0.12f
        val maxMoveY = height * 0.12f

        val endX = (startX + deltaX.coerceIn(-1f, 1f) * maxMoveX)
            .coerceIn(width * 0.60f, width * 0.96f)

        val endY = (startY + deltaY.coerceIn(-1f, 1f) * maxMoveY)
            .coerceIn(height * 0.20f, height * 0.85f)

        val path = Path().apply {
            moveTo(startX, startY)
            lineTo(endX, endY)
        }

        val gesture = GestureDescription.Builder()
            .addStroke(
                GestureDescription.StrokeDescription(
                    path,
                    0L,
                    100L
                )
            )
            .build()

        return dispatchGesture(gesture, null, null)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
    }

    override fun onInterrupt() {
    }

    override fun onDestroy() {
        if (instance === this) {
            instance = null
        }
        super.onDestroy()
    }
}
