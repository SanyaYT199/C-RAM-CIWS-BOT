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
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    var contacts: List<RadarContact> = emptyList()
        set(value) {
            field = value
            invalidate()
        }

    var sweepAngle = 0f

    init {
        backgroundPaint.color = Color.rgb(5, 24, 16)

        gridPaint.color = Color.rgb(35, 115, 70)
        gridPaint.style = Paint.Style.STROKE
        gridPaint.strokeWidth = 1.5f

        sweepPaint.color = Color.argb(90, 50, 255, 130)
        sweepPaint.style = Paint.Style.FILL

        contactPaint.color = Color.RED
        contactPaint.style = Paint.Style.FILL

        textPaint.color = Color.rgb(90, 210, 140)
        textPaint.textSize = 25f
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val size = min(width, height).toFloat()
        val centerX = width / 2f
        val centerY = height / 2f
        val radius = size * 0.43f

        canvas.drawColor(Color.rgb(5, 12, 9))

        canvas.drawCircle(
            centerX,
            centerY,
            radius,
            backgroundPaint
        )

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

        val sweepRect = RectF(
            centerX - radius,
            centerY - radius,
            centerX + radius,
            centerY + radius
        )

        canvas.drawArc(
            sweepRect,
            sweepAngle,
            35f,
            true,
            sweepPaint
        )

        for (contact in contacts) {
            val x = centerX + contact.x * radius
            val y = centerY + contact.y * radius

            canvas.drawCircle(
                x,
                y,
                7f,
                contactPaint
            )

            canvas.drawCircle(
                x,
                y,
                13f,
                gridPaint
            )
        }

        canvas.drawCircle(
            centerX,
            centerY,
            5f,
            textPaint
        )

        canvas.drawText(
            "N",
            centerX - 7,
            centerY - radius - 12,
            textPaint
        )
    }

    fun setSweep(angle: Float) {
        sweepAngle = angle
        invalidate()
    }
}
