package com.habitsketch.ui.views

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import androidx.appcompat.widget.AppCompatButton
import androidx.core.content.ContextCompat
import com.habitsketch.R
import android.content.res.Configuration

class SketchButton @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : AppCompatButton(context, attrs, defStyleAttr) {

    private val sketchPaint = Paint().apply {
        style = Paint.Style.STROKE
        strokeWidth = 4f
        color = ContextCompat.getColor(context, R.color.sketch_line)
        isAntiAlias = true
        pathEffect = CornerPathEffect(10f)
    }

    private val fillPaint = Paint().apply {
        style = Paint.Style.FILL
        color = ContextCompat.getColor(context, R.color.sketch_fill)
        isAntiAlias = true
    }

    private var isPressedState = false
    private val sketchPath = Path()
    private val random = java.util.Random()

    init {
        setBackgroundColor(Color.TRANSPARENT)
        setTextColor(ContextCompat.getColor(context, R.color.sketch_text))
        setSketchTypeface()
    }

    private fun setSketchTypeface() {
        // Можно использовать кастомный шрифт, имитирующий рукописный
        // typeface = ResourcesCompat.getFont(context, R.font.sketch_font)
    }

    override fun onDraw(canvas: Canvas) {
        drawSketchBackground(canvas)
        super.onDraw(canvas)
    }

    private fun drawSketchBackground(canvas: Canvas) {
        sketchPath.reset()

        val padding = 8f
        val left = padding
        val top = padding
        val right = width - padding
        val bottom = height - padding

        // Рисуем скетч-прямоугольник с неровными краями
        sketchPath.moveTo(left + getRandomOffset(), top + getRandomOffset())
        sketchPath.lineTo(right - getRandomOffset(), top + getRandomOffset())
        sketchPath.lineTo(right - getRandomOffset(), bottom - getRandomOffset())
        sketchPath.lineTo(left + getRandomOffset(), bottom - getRandomOffset())
        sketchPath.close()

        // Заливка
        if (isPressedState) {
            fillPaint.alpha = 100
            canvas.drawPath(sketchPath, fillPaint)
        } else {
            fillPaint.alpha = 50
            canvas.drawPath(sketchPath, fillPaint)
        }

        // Обводка
        sketchPaint.strokeWidth = if (isPressedState) 6f else 4f
        canvas.drawPath(sketchPath, sketchPaint)

        // Добавляем "дрожащие" линии для эффекта ручной работы
        drawSketchLines(canvas, left, top, right, bottom)
    }

    private fun drawSketchLines(canvas: Canvas, left: Float, top: Float, right: Float, bottom: Float) {
        val shakyPaint = Paint(sketchPaint).apply {
            strokeWidth = 1f
            alpha = 80
        }

        // Верхняя линия с дрожанием
        for (i in 0..2) {
            val offsetY = top + i * 0.5f
            canvas.drawLine(
                left + getRandomOffset(), offsetY,
                right - getRandomOffset(), offsetY,
                shakyPaint
            )
        }
    }
    private fun updateColors() {
        val isDarkTheme = isDarkTheme()
        sketchPaint.color = ContextCompat.getColor(context,
            if (isDarkTheme) R.color.sketch_line_dark else R.color.sketch_line)
        fillPaint.color = ContextCompat.getColor(context,
            if (isDarkTheme) R.color.sketch_fill_dark else R.color.sketch_fill)
        setTextColor(ContextCompat.getColor(context,
            if (isDarkTheme) R.color.sketch_text_dark else R.color.sketch_text))
    }

    private fun isDarkTheme(): Boolean {
        return when (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) {
            Configuration.UI_MODE_NIGHT_YES -> true
            else -> false
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        updateColors()
    }

    private fun getRandomOffset(): Float = random.nextFloat() * 6f - 3f

    override fun setPressed(pressed: Boolean) {
        super.setPressed(pressed)
        isPressedState = pressed
        invalidate()
    }
}