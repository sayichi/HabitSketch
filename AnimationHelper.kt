package com.habitsketch.util

import android.animation.*
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.OvershootInterpolator
import androidx.interpolator.view.animation.FastOutSlowInInterpolator

object AnimationHelper {

    /**
     * Анимация появления с fade in
     */
    fun fadeIn(view: View, duration: Long = 300) {
        view.alpha = 0f
        view.visibility = View.VISIBLE
        view.animate()
            .alpha(1f)
            .setDuration(duration)
            .setInterpolator(FastOutSlowInInterpolator())
            .start()
    }

    /**
     * Анимация исчезновения с fade out
     */
    fun fadeOut(view: View, duration: Long = 300, onEnd: (() -> Unit)? = null) {
        view.animate()
            .alpha(0f)
            .setDuration(duration)
            .setInterpolator(FastOutSlowInInterpolator())
            .withEndAction {
                view.visibility = View.GONE
                onEnd?.invoke()
            }
            .start()
    }

    /**
     * Анимация появления снизу (slide up)
     */
    fun slideUp(view: View, duration: Long = 400) {
        view.visibility = View.VISIBLE
        view.translationY = view.height.toFloat()
        view.animate()
            .translationY(0f)
            .setDuration(duration)
            .setInterpolator(FastOutSlowInInterpolator())
            .start()
    }

    /**
     * Анимация ухода вниз (slide down)
     */
    fun slideDown(view: View, duration: Long = 400, onEnd: (() -> Unit)? = null) {
        view.animate()
            .translationY(view.height.toFloat())
            .setDuration(duration)
            .setInterpolator(FastOutSlowInInterpolator())
            .withEndAction {
                view.visibility = View.GONE
                onEnd?.invoke()
            }
            .start()
    }

    /**
     * Анимация масштабирования (scale)
     */
    fun scale(view: View, fromScale: Float = 0.8f, toScale: Float = 1f, duration: Long = 300) {
        view.scaleX = fromScale
        view.scaleY = fromScale
        view.visibility = View.VISIBLE

        view.animate()
            .scaleX(toScale)
            .scaleY(toScale)
            .setDuration(duration)
            .setInterpolator(OvershootInterpolator())
            .start()
    }

    /**
     * Анимация встряхивания (shake)
     */
    fun shake(view: View, amplitude: Float = 10f) {
        val animator = ObjectAnimator.ofFloat(
            view,
            "translationX",
            0f, amplitude, -amplitude, amplitude, -amplitude, 0f
        )
        animator.duration = 500
        animator.interpolator = AccelerateDecelerateInterpolator()
        animator.start()
    }

    /**
     * Пульсирующая анимация
     */
    fun pulse(view: View, duration: Long = 600, repeatCount: Int = 1) {
        val scaleX = PropertyValuesHolder.ofFloat(View.SCALE_X, 1f, 1.1f, 1f)
        val scaleY = PropertyValuesHolder.ofFloat(View.SCALE_Y, 1f, 1.1f, 1f)

        val animator = ObjectAnimator.ofPropertyValuesHolder(view, scaleX, scaleY)
        animator.duration = duration
        animator.repeatCount = repeatCount
        animator.interpolator = AccelerateDecelerateInterpolator()
        animator.start()
    }

    /**
     * Анимация вращения
     */
    fun rotate(view: View, from: Float = 0f, to: Float = 360f, duration: Long = 500) {
        view.animate()
            .rotation(to)
            .setDuration(duration)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .withEndAction {
                view.rotation = from
            }
            .start()
    }

    /**
     * Анимация заполнения прогресс бара
     */
    fun animateProgress(
        progressView: View,
        from: Int,
        to: Int,
        duration: Long = 1000,
        onUpdate: (Int) -> Unit
    ) {
        val animator = ValueAnimator.ofInt(from, to)
        animator.duration = duration
        animator.interpolator = FastOutSlowInInterpolator()
        animator.addUpdateListener { animation ->
            val progress = animation.animatedValue as Int
            onUpdate(progress)
        }
        animator.start()
    }

    /**
     * Комбинированная анимация появления (fade + scale)
     */
    fun popIn(view: View, duration: Long = 300) {
        view.alpha = 0f
        view.scaleX = 0.8f
        view.scaleY = 0.8f
        view.visibility = View.VISIBLE

        view.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(duration)
            .setInterpolator(OvershootInterpolator())
            .start()
    }

    /**
     * Комбинированная анимация исчезновения (fade + scale)
     */
    fun popOut(view: View, duration: Long = 300, onEnd: (() -> Unit)? = null) {
        view.animate()
            .alpha(0f)
            .scaleX(0.8f)
            .scaleY(0.8f)
            .setDuration(duration)
            .setInterpolator(FastOutSlowInInterpolator())
            .withEndAction {
                view.visibility = View.GONE
                onEnd?.invoke()
            }
            .start()
    }

    /**
     * Анимация успешного выполнения (галочка)
     */
    fun successAnimation(view: View) {
        // Короткое сжатие
        val shrink = ObjectAnimator.ofPropertyValuesHolder(
            view,
            PropertyValuesHolder.ofFloat(View.SCALE_X, 1f, 0.9f),
            PropertyValuesHolder.ofFloat(View.SCALE_Y, 1f, 0.9f)
        ).apply {
            duration = 100
        }

        // Быстрое увеличение (overshoot)
        val expand = ObjectAnimator.ofPropertyValuesHolder(
            view,
            PropertyValuesHolder.ofFloat(View.SCALE_X, 0.9f, 1.1f),
            PropertyValuesHolder.ofFloat(View.SCALE_Y, 0.9f, 1.1f)
        ).apply {
            duration = 200
            interpolator = OvershootInterpolator()
        }

        // Возврат к нормальному размеру
        val normalize = ObjectAnimator.ofPropertyValuesHolder(
            view,
            PropertyValuesHolder.ofFloat(View.SCALE_X, 1.1f, 1f),
            PropertyValuesHolder.ofFloat(View.SCALE_Y, 1.1f, 1f)
        ).apply {
            duration = 150
        }

        AnimatorSet().apply {
            playSequentially(shrink, expand, normalize)
            start()
        }
    }

    /**
     * Анимация ошибки
     */
    fun errorAnimation(view: View) {
        shake(view, 15f)
    }

    /**
     * Анимация монетки падающей в копилку
     */
    fun coinDrop(
        coinView: View,
        fromY: Float = 0f,
        toY: Float = 300f,
        duration: Long = 500,
        onEnd: (() -> Unit)? = null
    ) {
        coinView.visibility = View.VISIBLE
        coinView.translationY = fromY
        coinView.alpha = 1f
        coinView.rotation = 0f

        // Падение с вращением
        val translateAnimator = ObjectAnimator.ofFloat(coinView, "translationY", fromY, toY)
        val rotateAnimator = ObjectAnimator.ofFloat(coinView, "rotation", 0f, 720f)
        val fadeAnimator = ObjectAnimator.ofFloat(coinView, "alpha", 1f, 0f).apply {
            startDelay = (duration * 0.7).toLong()
        }

        AnimatorSet().apply {
            playTogether(translateAnimator, rotateAnimator, fadeAnimator)
            setDuration(duration)
            interpolator = AccelerateDecelerateInterpolator()
            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    coinView.visibility = View.GONE
                    onEnd?.invoke()
                }
            })
            start()
        }
    }

    /**
     * Анимация прогресс бара с "заливкой"
     */
    fun fillProgressBar(
        view: View,
        fromWidth: Int,
        toWidth: Int,
        duration: Long = 800
    ) {
        val animator = ValueAnimator.ofInt(fromWidth, toWidth)
        animator.duration = duration
        animator.interpolator = FastOutSlowInInterpolator()
        animator.addUpdateListener { animation ->
            val layoutParams = view.layoutParams
            layoutParams.width = animation.animatedValue as Int
            view.layoutParams = layoutParams
        }
        animator.start()
    }

    /**
     * Анимация появления списка элементов с задержкой
     */
    fun staggeredFadeIn(views: List<View>, delayBetween: Long = 50, duration: Long = 300) {
        views.forEachIndexed { index, view ->
            view.alpha = 0f
            view.translationY = 20f
            view.visibility = View.VISIBLE

            view.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(index * delayBetween)
                .setDuration(duration)
                .setInterpolator(FastOutSlowInInterpolator())
                .start()
        }
    }
}