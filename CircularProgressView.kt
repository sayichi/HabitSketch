package com.habitsketch.ui.views

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.habitsketch.R
import kotlin.math.min

open class CircularProgressView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    // Измените private на protected чтобы дочерние классы могли доступть
    protected var progress = 0f
    protected var maxProgress = 100f
    protected var strokeWidth = 20f
    protected var startAngle = -90f

    protected val backgroundPaint = Paint().apply {
        style = Paint.Style.STROKE
        strokeWidth = this@CircularProgressView.strokeWidth
        color = ContextCompat.getColor(context, R.color.progress_background)
        isAntiAlias = true
        strokeCap = Paint.Cap.ROUND
    }

    protected val progressPaint = Paint().apply {
        style = Paint.Style.STROKE
        strokeWidth = this@CircularProgressView.strokeWidth
        color = ContextCompat.getColor(context, R.color.progress_primary)
        isAntiAlias = true
        strokeCap = Paint.Cap.ROUND
    }

    protected val textPaint = Paint().apply {
        color = ContextCompat.getColor(context, R.color.text_primary)
        textSize = 42f
        textAlign = Paint.Align.CENTER
        isAntiAlias = true
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
    }

    protected val subtitlePaint = Paint().apply {
        color = ContextCompat.getColor(context, R.color.text_secondary)
        textSize = 16f
        textAlign = Paint.Align.CENTER
        isAntiAlias = true
    }

    protected var animationProgress = 0f
    protected var isAnimating = false
    protected var animationStartTime = 0L
    protected val animationDuration = 1000L

    init {
        attrs?.let {
            val typedArray = context.obtainStyledAttributes(it, R.styleable.CircularProgressView)
            strokeWidth = typedArray.getDimension(R.styleable.CircularProgressView_strokeWidth, 20f)
            progress = typedArray.getFloat(R.styleable.CircularProgressView_progress, 0f)
            maxProgress = typedArray.getFloat(R.styleable.CircularProgressView_maxProgress, 100f)
            typedArray.recycle()
        }

        updatePaints()
    }

    fun setProgress(progress: Float, animate: Boolean = true) {
        val newProgress = progress.coerceIn(0f, maxProgress)

        if (animate) {
            startAnimation(newProgress)
        } else {
            this.progress = newProgress
            animationProgress = newProgress
            invalidate()
        }
    }

    private fun startAnimation(targetProgress: Float) {
        isAnimating = true
        animationStartTime = System.currentTimeMillis()
        val startProgress = animationProgress

        post(object : Runnable {
            override fun run() {
                val currentTime = System.currentTimeMillis()
                val elapsed = currentTime - animationStartTime
                val fraction = (elapsed.toFloat() / animationDuration).coerceIn(0f, 1f)

                // Используем интерполятор для плавности
                val interpolatedFraction = if (fraction < 0.5) {
                    2 * fraction * fraction
                } else {
                    val adjustedFraction = fraction * 2 - 2
                    -0.5f * (adjustedFraction * adjustedFraction - 2)
                }

                animationProgress = startProgress + (targetProgress - startProgress) * interpolatedFraction

                if (fraction < 1f) {
                    post(this)
                } else {
                    isAnimating = false
                    progress = targetProgress
                }
                invalidate()
            }
        })
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val centerX = width / 2f
        val centerY = height / 2f
        val radius = (min(width, height) / 2f) - strokeWidth

        // Рисуем фон
        canvas.drawCircle(centerX, centerY, radius, backgroundPaint)

        // Рисуем прогресс
        if (animationProgress > 0) {
            val sweepAngle = 360f * (animationProgress / maxProgress)
            canvas.drawArc(
                centerX - radius, centerY - radius,
                centerX + radius, centerY + radius,
                startAngle, sweepAngle, false, progressPaint
            )
        }

        // Рисуем текст
        val progressText = "${animationProgress.toInt()}%"
        val textY = centerY - (textPaint.descent() + textPaint.ascent()) / 2
        canvas.drawText(progressText, centerX, textY, textPaint)

        // Подпись
        val subtitle = "выполнено"
        val subtitleY = textY + textPaint.textSize + subtitlePaint.textSize
        canvas.drawText(subtitle, centerX, subtitleY, subtitlePaint)
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val desiredSize = 200 // минимальный размер в dp

        val widthMode = MeasureSpec.getMode(widthMeasureSpec)
        val widthSize = MeasureSpec.getSize(widthMeasureSpec)
        val heightMode = MeasureSpec.getMode(heightMeasureSpec)
        val heightSize = MeasureSpec.getSize(heightMeasureSpec)

        val width = when (widthMode) {
            MeasureSpec.EXACTLY -> widthSize
            MeasureSpec.AT_MOST -> min(desiredSize, widthSize)
            else -> desiredSize
        }

        val height = when (heightMode) {
            MeasureSpec.EXACTLY -> heightSize
            MeasureSpec.AT_MOST -> min(desiredSize, heightSize)
            else -> desiredSize
        }

        setMeasuredDimension(width, height)
    }

    private fun updatePaints() {
        backgroundPaint.strokeWidth = strokeWidth
        progressPaint.strokeWidth = strokeWidth
    }
}