package com.example.barkbattle.ui.customView

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View

class StepIndicatorView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val dotCount = 3
    private var filledCount = 0

    // Dimensions
    private val dotRadius = 4f.dpToPx() // 8dp diameter
    private val dotSpacing = 2f.dpToPx() // 2dp space between dots as requested
    private val strokeThickness = 1.5f.dpToPx()

    // Paints
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = strokeThickness
    }
    
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    
    private val emptyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.WHITE // Default inside color for unfilled dots
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val desiredWidth = ((dotRadius * 2 * dotCount) + (dotSpacing * (dotCount - 1)) + 
                             paddingLeft + paddingRight + strokeThickness).toInt()
        val desiredHeight = ((dotRadius * 2) + paddingTop + paddingBottom + strokeThickness).toInt()

        setMeasuredDimension(
            resolveSize(desiredWidth, widthMeasureSpec),
            resolveSize(desiredHeight, heightMeasureSpec)
        )
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        var cx = paddingLeft + dotRadius + (strokeThickness / 2)
        val cy = paddingTop + dotRadius + (strokeThickness / 2)

        for (i in 0 until dotCount) {
            // Draw inside fill (either the filled color or the empty color)
            val currentFillPaint = if (i < filledCount) fillPaint else emptyPaint
            canvas.drawCircle(cx, cy, dotRadius, currentFillPaint)

            // Draw the stroke around it
            canvas.drawCircle(cx, cy, dotRadius, strokePaint)

            // Move X position to the right for the next dot
            cx += (dotRadius * 2) + dotSpacing
        }
    }


    fun updateDots(filled: Int, strokeCol: Int, fillCol: Int, emptyCol: Int = Color.WHITE) {
        this.filledCount = filled.coerceIn(0, dotCount)
        
        strokePaint.color = strokeCol
        fillPaint.color = fillCol
        emptyPaint.color = emptyCol

        // Tells Android to redraw the view with the new values
        invalidate() 
    }

    // Helper to convert DP to Pixels
    private fun Float.dpToPx(): Float {
        return this * context.resources.displayMetrics.density
    }
}