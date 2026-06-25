package com.example.barkbattle.ui.customView

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View

class CustomProgressBar @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = 0,
) : View(context, attrs, defStyle) {

    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF404347.toInt()
        style = Paint.Style.FILL
    }

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF3F635C.toInt()
        style = Paint.Style.FILL
    }

    var progress: Float = 0f
        set(value) {
            field = value.coerceIn(0f, 1f)
            invalidate()
        }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val width = width.toFloat()
        val height = height.toFloat()
        val radius = height / 2f

        val bgRect = RectF(0f, 0f, width, height)
        canvas.drawRoundRect(bgRect, radius, radius, bgPaint)

        val progressWidth = width * progress
        if (progressWidth > radius) {
            val fillRect = RectF(0f, 0f, progressWidth, height)
            canvas.drawRoundRect(fillRect, radius, radius, fillPaint)
        } else {
            val circleX = progressWidth / 2
            canvas.drawCircle(circleX, radius, progressWidth / 2, fillPaint)
        }
    }

    fun setProgressWithAnimation(targetProgress: Float, duration: Long) {
        val start = progress
        val end = targetProgress.coerceIn(0f, 1f)

        ValueAnimator.ofFloat(start, end).apply {
            this.duration = duration
            addUpdateListener { animation ->
                progress = animation.animatedValue as Float
            }
            start()
        }
    }

    fun setProgressPercent(percent: Int) {
        progress = percent / 100f
    }
}