package com.cram.ciwsbot

import android.graphics.Bitmap
import android.media.Image
import java.nio.ByteBuffer

class ScreenFrameProcessor {

    fun process(image: Image): Bitmap? {

        if (image.format != android.graphics.ImageFormat.PRIVATE &&
            image.planes.isEmpty()
        ) {
            return null
        }

        val plane = image.planes.firstOrNull() ?: return null

        val buffer: ByteBuffer = plane.buffer
        val pixelStride = plane.pixelStride
        val rowStride = plane.rowStride

        val rowPadding =
            rowStride - pixelStride * image.width

        val bitmapWidth =
            image.width + rowPadding / pixelStride

        val bitmap = Bitmap.createBitmap(
            bitmapWidth,
            image.height,
            Bitmap.Config.ARGB_8888
        )

        buffer.rewind()

        bitmap.copyPixelsFromBuffer(buffer)

        val cropped = Bitmap.createBitmap(
            bitmap,
            0,
            0,
            image.width,
            image.height
        )

        if (cropped !== bitmap) {
            bitmap.recycle()
        }

        return cropped
    }
}
