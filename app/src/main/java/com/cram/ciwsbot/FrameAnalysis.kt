
package com.cram.ciwsbot

import android.graphics.Bitmap
import android.graphics.Color

data class FrameAnalysisResult(
    val width: Int,
    val height: Int,
    val averageBrightness: Float,
    val frameValid: Boolean
)

class FrameAnalysis {

    fun analyze(bitmap: Bitmap): FrameAnalysisResult {

        if (bitmap.isRecycled ||
            bitmap.width <= 0 ||
            bitmap.height <= 0
        ) {
            return FrameAnalysisResult(
                width = 0,
                height = 0,
                averageBrightness = 0f,
                frameValid = false
            )
        }

        val stepX = maxOf(1, bitmap.width / 80)
        val stepY = maxOf(1, bitmap.height / 80)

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
                    (red * 299L +
                     green * 587L +
                     blue * 114L) / 1000L

                brightnessSum += brightness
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

        return FrameAnalysisResult(
            width = bitmap.width,
            height = bitmap.height,
            averageBrightness = averageBrightness,
            frameValid = samples > 0
        )
    }
}
