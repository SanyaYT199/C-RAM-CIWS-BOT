
package com.cram.ciwsbot

import android.graphics.Bitmap
import android.graphics.Color
import kotlin.math.abs

data class FrameAnalysisResult(
    val width: Int,
    val height: Int,
    val averageBrightness: Float,
    val frameValid: Boolean,
    val motionDetected: Boolean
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
                0, 0, 0f, false, false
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

                val red = Color.red(pixel)
                val green = Color.green(pixel)
                val blue = Color.blue(pixel)

                val brightness =
                    (red * 299L + green * 587L + blue * 114L) / 1000L

                brightnessSum += brightness
                currentFrame.add(brightness.toInt())
                samples++

                x += stepX
            }

            y += stepY
        }

        val brightness = if (samples > 0) {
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

        val motionDetected =
            comparedSamples > 0 &&
            changedSamples >= maxOf(3, comparedSamples / 100)

        previousFrame = currentFrame.toIntArray()
        previousWidth = bitmap.width
        previousHeight = bitmap.height

        return FrameAnalysisResult(
            width = bitmap.width,
            height = bitmap.height,
            averageBrightness = brightness,
            frameValid = samples > 0,
            motionDetected = motionDetected
        )
    }

    fun reset() {
        previousFrame = null
        previousWidth = 0
        previousHeight = 0
    }
}
