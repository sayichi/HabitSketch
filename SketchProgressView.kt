package com.habitsketch.ui.views

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import androidx.core.content.ContextCompat
import com.habitsketch.R
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

class SketchProgressView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : CircularProgressView(context, attrs, defStyleAttr) {

    private val sketchEffectPaint = Paint().apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f
        color = ContextCompat.getColor(context, R.color.sketch_line)
        isAntiAlias = true
        alpha = 60
    }

    private val random = java.util.Random()

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        drawSketchEffect(canvas)
    }

    private fun drawSketchEffect(canvas: Canvas) {
        val centerX = width / 2f
        val centerY = height / 2f
        val radius = (min(width, height) / 2f) - progressPaint.strokeWidth

        // Рисуем неровный контур вокруг прогресса
        for (i in 0..360 step 5) {
            val angle = Math.toRadians(i.toDouble())
            val offset = getRandomOffset() * 2
            val x = centerX + (radius + offset) * cos(angle).toFloat()
            val y = centerY + (radius + offset) * sin(angle).toFloat()

            if (random.nextBoolean()) {
                canvas.drawPoint(x, y, sketchEffectPaint)
            }
        }
    }

    private fun getRandomOffset(): Float = random.nextFloat() * 4f - 2f
}