package com.example.nophish

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import android.view.animation.LinearInterpolator

class WaveView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val wavePaint1 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#2A3A7C")
        style = Paint.Style.FILL
        alpha = 180
    }

    private val wavePaint2 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#1E2D6E")
        style = Paint.Style.FILL
        alpha = 140
    }

    private var waveOffset1 = 0f
    private var waveOffset2 = 0f
    private var animator: ValueAnimator? = null
    private var isAnimating = false

    private val path1 = Path()
    private val path2 = Path()

    fun startAnimation() {
        isAnimating = true
        animator = ValueAnimator.ofFloat(0f, 2f * Math.PI.toFloat()).apply {
            duration = 2000
            repeatCount = ValueAnimator.INFINITE
            interpolator = LinearInterpolator()
            addUpdateListener {
                val value = it.animatedValue as Float
                waveOffset1 = value
                waveOffset2 = value + 1f
                invalidate()
            }
            start()
        }
    }

    fun stopAnimation() {
        isAnimating = false
        animator?.cancel()
        animator = null
        waveOffset1 = 0f
        waveOffset2 = 0f
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (!isAnimating) return

        val w = width.toFloat()
        val h = height.toFloat()
        val midH = h * 0.5f

        drawWave(canvas, path1, wavePaint1, w, midH, waveOffset1, amplitude = h * 0.3f)
        drawWave(canvas, path2, wavePaint2, w, midH + 10f, waveOffset2, amplitude = h * 0.25f)
    }

    private fun drawWave(canvas: Canvas, path: Path, paint: Paint,
                         w: Float, baseY: Float, offset: Float, amplitude: Float) {
        path.reset()
        path.moveTo(0f, baseY)

        val steps = 60
        for (i in 0..steps) {
            val x = w * i / steps
            val angle = (x / w * 2 * Math.PI + offset).toFloat()
            val y = baseY + (amplitude * Math.sin(angle.toDouble())).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }

        path.lineTo(w, height.toFloat())
        path.lineTo(0f, height.toFloat())
        path.close()

        canvas.drawPath(path, paint)
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        animator?.cancel()
    }
}