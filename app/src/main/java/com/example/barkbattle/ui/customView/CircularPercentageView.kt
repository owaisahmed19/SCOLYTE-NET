package com.example.barkbattle.ui.customView

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.example.barkbattle.R

class CircularPercentageView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var percentage = 0

    private val strokeWidth = dpToPx(2f)

    private val circlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = this@CircularPercentageView.strokeWidth
    }

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.WHITE
    }

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        textSize = dpToPx(18f)
        typeface = Typeface.DEFAULT_BOLD
    }

    fun setPercentage(value: Int) {
        percentage = value.coerceIn(0, 100)
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val centerX = width / 2f
        val centerY = height / 2f

        val radius = (width.coerceAtMost(height) / 2f) - strokeWidth

        val currentColor = getColorByPercentage(percentage)

        // White fill
        canvas.drawCircle(centerX, centerY, radius, fillPaint)

        // Stroke
        circlePaint.color = currentColor
        canvas.drawCircle(centerX, centerY, radius, circlePaint)

        // Text
        textPaint.color = currentColor

        val text = "$percentage%"

        val textY = centerY - ((textPaint.descent() + textPaint.ascent()) / 2)

        canvas.drawText(text, centerX, textY, textPaint)
    }

    private fun getColorByPercentage(value: Int): Int {
        return when {
            value >= 90 -> Color.parseColor("#3DDC84") // Green
            value >= 60 -> Color.parseColor("#FFA500") // Orange
            else -> Color.parseColor("#FF3B30") // Red
        }
    }

    private fun dpToPx(dp: Float): Float {
        return dp * resources.displayMetrics.density
    }
}