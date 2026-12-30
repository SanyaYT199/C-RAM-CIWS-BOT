package com.cram.ciwsbot

import android.graphics.Bitmap
import android.graphics.Color
import kotlin.math.abs

data class DetectedObject(
    val id: Int,
    val centerX: Float,
    val centerY: Float,
    val width: Float,
    val height: Float,
    val confidence: Float
)

class ObjectDetection {

    private var nextId = 1

    fun detect(bitmap: Bitmap): List<DetectedObject> {

        if (bitmap.isRecycled ||
            bitmap.width <= 0 ||
            bitmap.height <= 0
        ) {
            return emptyList()
        }

        val sampleStep = 6
        val regions = mutableListOf<DetectedObject>()

        val gridWidth = bitmap.width / sampleStep
        val gridHeight = bitmap.height / sampleStep

        if (gridWidth < 3 || gridHeight < 3) {
            return emptyList()
        }

        val visited = Array(
            gridHeight
        ) {
            BooleanArray(gridWidth)
        }

        fun isInteresting(x: Int, y: Int): Boolean {

            val color = bitmap.getPixel(
                x * sampleStep,
                y * sampleStep
            )

            val red = Color.red(color)
            val green = Color.green(color)
            val blue = Color.blue(color)

            val maxChannel = maxOf(red, green, blue)
            val minChannel = minOf(red, green, blue)

            return maxChannel - minChannel > 45 ||
                maxChannel > 205
        }

        for (y in 0 until gridHeight) {

            for (x in 0 until gridWidth) {

                if (visited[y][x]) continue

                if (!isInteresting(x, y)) {
                    visited[y][x] = true
                    continue
                }

                val queue = ArrayDeque<Pair<Int, Int>>()
                queue.add(x to y)

                visited[y][x] = true

                var minX = x
                var maxX = x
                var minY = y
                var maxY = y
                var count = 0

                while (queue.isNotEmpty()) {

                    val (cx, cy) = queue.removeFirst()

                    count++

                    minX = minOf(minX, cx)
                    maxX = maxOf(maxX, cx)
                    minY = minOf(minY, cy)
                    maxY = maxOf(maxY, cy)

                    val neighbors = arrayOf(
                        cx - 1 to cy,
                        cx + 1 to cy,
                        cx to cy - 1,
                        cx to cy + 1
                    )

                    for ((nx, ny) in neighbors) {

                        if (nx !in 0 until gridWidth ||
                            ny !in 0 until gridHeight
                        ) continue

                        if (visited[ny][nx]) continue

                        visited[ny][nx] = true

                        if (isInteresting(nx, ny)) {
                            queue.add(nx to ny)
                        }
                    }
                }

                if (count < 4) continue

                val objectWidth = (maxX - minX + 1) *
                    sampleStep.toFloat()

                val objectHeight = (maxY - minY + 1) *
                    sampleStep.toFloat()

                regions.add(
                    DetectedObject(
                        id = nextId++,
                        centerX = (
                            (minX + maxX + 1) *
                                sampleStep.toFloat()
                            ) / bitmap.width,
                        centerY = (
                            (minY + maxY + 1) *
                                sampleStep.toFloat()
                            ) / bitmap.height,
                        width = objectWidth / bitmap.width,
                        height = objectHeight / bitmap.height,
                        confidence = minOf(
                            1f,
                            count / 40f
                        )
                    )
                )
            }
        }

        return regions
            .sortedByDescending { it.confidence }
            .take(20)
    }
}
