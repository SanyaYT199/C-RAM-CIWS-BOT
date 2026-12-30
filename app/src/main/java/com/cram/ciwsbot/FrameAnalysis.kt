package com.cram.ciwsbot

import android.graphics.Bitmap
import android.graphics.Color
import kotlin.math.abs

data class FrameAnalysisResult(
    val width: Int,
    val height: Int,
    val averageBrightness: Float,
    val frameValid: Boolean,
    val motionDetected: Boolean,
    val motionPercent: Int = 0
)

class FrameAnalysis {

    private var previousFrame: IntArray? = null
    private var previousWidth = 0
    private var previousHeight = 0

    fun analyze(bitmap: Bitmap): FrameAnalysisResult {

        if (bitmap.isRecycled ||
            bitmap.width <= 0 ||
            bitmap.height <= 0
        ) {
            return FrameAnalysisResult(
                0, 0, 0f, false, false, 0
            )
        }

        val stepX = maxOf(1, bitmap.width / 100)
        val stepY = maxOf(1, bitmap.height / 100)

        val currentFrame = ArrayList<Int>()
        var brightnessSum = 0L
        var samples = 0

        var y = 0

        while (y < bitmap.height) {
            var x = 0

            while (x < bitmap.width) {
                val pixel = bitmap.getPixel(x, y)

                val brightness = (
                    Color.red(pixel) * 299L +
                    Color.green(pixel) * 587L +
                    Color.blue(pixel) * 114L
                ) / 1000L

                brightnessSum += brightness
                currentFrame.add(brightness.toInt())
                samples++

                x += stepX
            }

            y += stepY
        }

        val averageBrightness =
            if (samples > 0) {
                brightnessSum.toFloat() / samples
            } else {
                0f
            }

        val oldFrame = previousFrame

        var changedSamples = 0
        var comparedSamples = 0

        if (oldFrame != null &&
            oldFrame.size == currentFrame.size &&
            previousWidth == bitmap.width &&
            previousHeight == bitmap.height
        ) {
            for (i in currentFrame.indices) {
                if (abs(currentFrame[i] - oldFrame[i]) >= 25) {
                    changedSamples++
                }

                comparedSamples++
            }
        }

        val motionPercent =
            if (comparedSamples > 0) {
                changedSamples * 100 / comparedSamples
            } else {
                0
            }

        val motionDetected = motionPercent >= 1

        previousFrame = currentFrame.toIntArray()
        previousWidth = bitmap.width
        previousHeight = bitmap.height

        return FrameAnalysisResult(
            width = bitmap.width,
            height = bitmap.height,
            averageBrightness = averageBrightness,
            frameValid = samples > 0,
            motionDetected = motionDetected,
            motionPercent = motionPercent
        )
    }

    fun reset() {
        previousFrame = null
        previousWidth = 0
        previousHeight = 0
    }
}
