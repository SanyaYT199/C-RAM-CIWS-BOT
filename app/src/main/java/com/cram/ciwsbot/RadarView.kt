
package com.cram.ciwsbot

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.view.View
import kotlin.math.min

data class RadarContact(
    val id: Int,
    val x: Float,
    val y: Float,
    val type: String,
    val status: String = "DETECTED"
)

class RadarView(context: Context) : View(context) {

    private val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val sweepPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val contactPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val centerPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    private var sweepAngle = 0f

    var contacts: List<RadarContact> = emptyList()
        set(value) {
            field = value
            invalidate()
        }

    private val animation = object : Runnable {
        override fun run() {
            sweepAngle = (sweepAngle + 2f) % 360f
            invalidate()
            postDelayed(this, 30)
        }
    }

    init {
        backgroundPaint.color = Color.rgb(5, 24, 16)

        gridPaint.color = Color.rgb(35, 115, 70)
        gridPaint.style = Paint.Style.STROKE
        gridPaint.strokeWidth = 1.5f

        sweepPaint.color = Color.argb(65, 50, 255, 130)
        sweepPaint.style = Paint.Style.FILL

        contactPaint.color = Color.RED
        contactPaint.style = Paint.Style.FILL

        centerPaint.color = Color.rgb(90, 255, 150)

        textPaint.color = Color.rgb(90, 210, 140)
        textPaint.textSize = 25f
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        removeCallbacks(animation)
        post(animation)
    }

    override fun onDetachedFromWindow() {
        removeCallbacks(animation)
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val size = min(width, height).toFloat()
        val centerX = width / 2f
        val centerY = height / 2f
        val radius = size * 0.43f

        canvas.drawColor(Color.rgb(5, 12, 9))

        canvas.drawCircle(centerX, centerY, radius, backgroundPaint)

        for (i in 1..4) {
            canvas.drawCircle(
                centerX,
                centerY,
                radius * i / 4f,
                gridPaint
            )
        }

        canvas.drawLine(
            centerX - radius,
            centerY,
            centerX + radius,
            centerY,
            gridPaint
        )

        canvas.drawLine(
            centerX,
            centerY - radius,
            centerX,
            centerY + radius,
            gridPaint
        )

        val rect = RectF(
            centerX - radius,
            centerY - radius,
            centerX + radius,
            centerY + radius
        )

        canvas.drawArc(
            rect,
            sweepAngle,
            35f,
            true,
            sweepPaint
        )

        for (contact in contacts) {
            val x = centerX + contact.x * radius
            val y = centerY + contact.y * radius

            canvas.drawCircle(x, y, 7f, contactPaint)
            canvas.drawCircle(x, y, 13f, gridPaint)
        }

        canvas.drawCircle(centerX, centerY, 5f, centerPaint)

        canvas.drawText(
            "N",
            centerX - 7,
            centerY - radius - 12,
            textPaint
        )
    }

    fun setSweep(angle: Float) {
        sweepAngle = angle % 360f
        invalidate()
    }
}
