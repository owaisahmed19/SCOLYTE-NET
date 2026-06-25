package com.example.barkbattle.ui.customView

import android.content.Context
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PointF
import android.graphics.RectF
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import com.example.barkbattle.R

class TreePartSelectionView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : View(context, attrs, defStyleAttr) {

    // ── Callback ──────────────────────────────────────────────────────────────
    var onPartSelected: ((TreePart) -> Unit)? = null

    enum class TreePart { Branch, Trunk, Collar, Ground, Trap }

    // ── State ─────────────────────────────────────────────────────────────────
    private var selectedPart: TreePart? = null
    private var pressedPart: TreePart? = null

    // ── Colors ────────────────────────────────────────────────────────────────
    private val colorTeal = Color.parseColor("#4A7C6F")
    private val colorTealDark = Color.parseColor("#2E5A50")
    private val colorTealLight = Color.parseColor("#6AAF9F")
    private val colorSelected = Color.parseColor("#2E5A50")
    private val colorTreeBark = Color.parseColor("#7B4A2D")
    private val colorRootBeige = Color.parseColor("#D4C4A8")
    private val colorWhite = Color.WHITE
    private val colorShadow = Color.parseColor("#44000000")
    private val colorLeaf = Color.parseColor("#2D5A27")

    // ── Paints ────────────────────────────────────────────────────────────────
    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val treePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorTreeBark
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val rootPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorRootBeige
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val trapBodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#2B2B2B")
        style = Paint.Style.FILL
    }
    private val trapRingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#1A1A1A")
        style = Paint.Style.FILL
    }
    private val btnFillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val btnStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f
        color = colorWhite
    }
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorWhite
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    private val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorTealDark
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.LEFT
    }
    private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorShadow
        maskFilter = BlurMaskFilter(8f, BlurMaskFilter.Blur.NORMAL)
    }
    private val leafPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorLeaf
        style = Paint.Style.FILL
    }

    // ── Button hit-rects (filled in onSizeChanged) ───────────────────────────
    private val btnRects = mutableMapOf<TreePart, RectF>()

    // ── Layout proportions (relative to view size) ───────────────────────────
    private data class BtnDef(val cx: Float, val cy: Float, val part: TreePart)

    private val btnDefs = listOf(
        BtnDef(0.68f, 0.35f, TreePart.Branch),
        BtnDef(0.52f, 0.60f, TreePart.Trunk),
        BtnDef(0.44f, 0.72f, TreePart.Collar),
        BtnDef(0.62f, 0.85f, TreePart.Ground), // Moved down from 0.72
        BtnDef(0.22f, 0.42f, TreePart.Trap),   // Moved up from 0.55
    )

    private var w = 0f
    private var h = 0f

    override fun onSizeChanged(newW: Int, newH: Int, oldW: Int, oldH: Int) {
        super.onSizeChanged(newW, newH, oldW, oldH)
        w = newW.toFloat()
        h = newH.toFloat()

        val btnW = w * 0.22f
        val btnH = h * 0.055f

        btnRects.clear()
        btnDefs.forEach { def ->
            val cx = def.cx * w
            val cy = def.cy * h
            btnRects[def.part] = RectF(cx - btnW / 2, cy - btnH / 2, cx + btnW / 2, cy + btnH / 2)
        }

        labelPaint.textSize = h * 0.030f
        titlePaint.textSize = h * 0.038f
        treePaint.strokeWidth = w * 0.045f
        rootPaint.strokeWidth = w * 0.030f
    }

    fun selectPart(part: TreePart) {
        selectedPart = part
        invalidate()
    }

    // ── Draw ──────────────────────────────────────────────────────────────────
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        drawBackground(canvas)
        drawRoots(canvas)
        drawTree(canvas)
        drawTrap(canvas)
        drawButtons(canvas)
        drawTitle(canvas)
    }

    private fun drawBackground(canvas: Canvas) {
        // Background color removed as requested (view is now transparent)
    }

    private fun drawRoots(canvas: Canvas) {
        rootPaint.strokeWidth = w * 0.035f
        rootPaint.color = colorRootBeige
        val trunkCx = w * 0.50f
        val groundY = h * 0.78f

        // Left roots
        val pathL = Path().apply {
            moveTo(trunkCx - w * 0.04f, groundY)
            cubicTo(
                trunkCx - w * 0.10f, groundY + h * 0.03f,
                trunkCx - w * 0.22f, groundY + h * 0.02f,
                trunkCx - w * 0.35f, groundY + h * 0.06f
            )
        }
        canvas.drawPath(pathL, rootPaint)

        val pathL2 = Path().apply {
            moveTo(trunkCx - w * 0.04f, groundY + h * 0.01f)
            cubicTo(
                trunkCx - w * 0.08f, groundY + h * 0.06f,
                trunkCx - w * 0.18f, groundY + h * 0.08f,
                trunkCx - w * 0.30f, groundY + h * 0.14f
            )
        }
        canvas.drawPath(pathL2, rootPaint)

        // Right roots
        val pathR = Path().apply {
            moveTo(trunkCx + w * 0.04f, groundY)
            cubicTo(
                trunkCx + w * 0.10f, groundY + h * 0.03f,
                trunkCx + w * 0.22f, groundY + h * 0.02f,
                trunkCx + w * 0.35f, groundY + h * 0.06f
            )
        }
        canvas.drawPath(pathR, rootPaint)

        val pathR2 = Path().apply {
            moveTo(trunkCx + w * 0.04f, groundY + h * 0.01f)
            cubicTo(
                trunkCx + w * 0.08f, groundY + h * 0.06f,
                trunkCx + w * 0.18f, groundY + h * 0.08f,
                trunkCx + w * 0.30f, groundY + h * 0.14f
            )
        }
        canvas.drawPath(pathR2, rootPaint)
    }

    private fun drawTree(canvas: Canvas) {
        treePaint.color = colorTreeBark
        val cx = w * 0.50f
        val trunkBottom = h * 0.75f
        val trunkTop = h * 0.42f

        // ── Trunk ──
        treePaint.strokeWidth = w * 0.055f
        val trunk = Path().apply {
            moveTo(cx, trunkBottom)
            lineTo(cx, trunkTop)
        }
        canvas.drawPath(trunk, treePaint)

        // ── Level 1 Branches ──
        treePaint.strokeWidth = w * 0.030f
        val b1L = PointF(cx - w * 0.10f, trunkTop - h * 0.08f)
        val b1C = PointF(cx + w * 0.02f, trunkTop - h * 0.12f)
        val b1R = PointF(cx + w * 0.12f, trunkTop - h * 0.07f)
        drawBranch(canvas, cx, trunkTop, b1L.x, b1L.y)
        drawBranch(canvas, cx, trunkTop, b1C.x, b1C.y)
        drawBranch(canvas, cx, trunkTop, b1R.x, b1R.y)

        // ── Level 2 Branches ──
        treePaint.strokeWidth = w * 0.018f
        val b2L1 = PointF(b1L.x - w * 0.15f, b1L.y - h * 0.08f); drawBranch(
            canvas,
            b1L.x,
            b1L.y,
            b2L1.x,
            b2L1.y
        )
        val b2L2 = PointF(b1L.x + w * 0.02f, b1L.y - h * 0.12f); drawBranch(
            canvas,
            b1L.x,
            b1L.y,
            b2L2.x,
            b2L2.y
        )
        val b2C1 = PointF(b1C.x - w * 0.05f, b1C.y - h * 0.10f); drawBranch(
            canvas,
            b1C.x,
            b1C.y,
            b2C1.x,
            b2C1.y
        )
        val b2C2 = PointF(b1C.x + w * 0.08f, b1C.y - h * 0.08f); drawBranch(
            canvas,
            b1C.x,
            b1C.y,
            b2C2.x,
            b2C2.y
        )
        val b2R1 = PointF(b1R.x - w * 0.02f, b1R.y - h * 0.12f); drawBranch(
            canvas,
            b1R.x,
            b1R.y,
            b2R1.x,
            b2R1.y
        )
        val b2R2 = PointF(b1R.x + w * 0.15f, b1R.y - h * 0.08f); drawBranch(
            canvas,
            b1R.x,
            b1R.y,
            b2R2.x,
            b2R2.y
        )

        // ── Level 3 (Fine) & Leaves ──
        treePaint.strokeWidth = w * 0.008f
        val fineEnds = listOf(
            PointF(b2L1.x - w * 0.08f, b2L1.y - h * 0.06f),
            PointF(b2L1.x + w * 0.02f, b2L1.y - h * 0.08f),
            PointF(b2L2.x - w * 0.03f, b2L2.y - h * 0.10f),
            PointF(b2L2.x + w * 0.05f, b2L2.y - h * 0.07f),
            PointF(b2C1.x - w * 0.06f, b2C1.y - h * 0.08f),
            PointF(b2C1.x + w * 0.03f, b2C1.y - h * 0.09f),
            PointF(b2C2.x - w * 0.02f, b2C2.y - h * 0.12f),
            PointF(b2C2.x + w * 0.06f, b2C2.y - h * 0.08f),
            PointF(b2R1.x - w * 0.05f, b2R1.y - h * 0.08f),
            PointF(b2R1.x + w * 0.04f, b2R1.y - h * 0.10f),
            PointF(b2R2.x - w * 0.02f, b2R2.y - h * 0.09f),
            PointF(b2R2.x + w * 0.08f, b2R2.y - h * 0.06f)
        )

        val level2Starts =
            listOf(b2L1, b2L1, b2L2, b2L2, b2C1, b2C1, b2C2, b2C2, b2R1, b2R1, b2R2, b2R2)
        fineEnds.forEachIndexed { i, end ->
            drawBranch(canvas, level2Starts[i].x, level2Starts[i].y, end.x, end.y)
            drawLeafCluster(canvas, end.x, end.y)
        }
    }

    private fun drawLeafCluster(canvas: Canvas, x: Float, y: Float) {
        val leafSizeW = w * 0.025f
        val leafSizeH = h * 0.015f
        canvas.drawOval(x - leafSizeW, y - leafSizeH, x + leafSizeW, y + leafSizeH, leafPaint)
        canvas.drawOval(
            x - leafSizeW * 0.8f,
            y - leafSizeH * 2.2f,
            x + leafSizeW * 0.8f,
            y - leafSizeH * 0.2f,
            leafPaint
        )
        canvas.drawOval(
            x + leafSizeW * 0.2f,
            y - leafSizeH * 1.5f,
            x + leafSizeW * 1.5f,
            y + leafSizeH * 0.5f,
            leafPaint
        )
    }

    private fun drawBranch(canvas: Canvas, x1: Float, y1: Float, x2: Float, y2: Float) {
        val path = Path().apply {
            moveTo(x1, y1)
            val mx = (x1 + x2) / 2 + (y2 - y1) * 0.15f
            val my = (y1 + y2) / 2 - (x2 - x1) * 0.10f
            quadTo(mx, my, x2, y2)
        }
        canvas.drawPath(path, treePaint)
    }

    private fun drawTrap(canvas: Canvas) {
        val trapCx = w * 0.22f
        val trapTopY = h * 0.30f // Moved up towards the branch

        // Hanging wire - starts from a higher point
        trapBodyPaint.color = Color.parseColor("#555555")
        trapBodyPaint.strokeWidth = w * 0.008f
        trapBodyPaint.style = Paint.Style.STROKE
        canvas.drawLine(trapCx, h * 0.22f, trapCx, trapTopY, trapBodyPaint)
        trapBodyPaint.style = Paint.Style.FILL

        // Top cap
        trapBodyPaint.color = Color.parseColor("#222222")
        canvas.drawOval(
            trapCx - w * 0.055f, trapTopY - h * 0.012f,
            trapCx + w * 0.055f, trapTopY + h * 0.012f,
            trapBodyPaint
        )

        // Body segments
        val segCount = 5
        val segH = h * 0.026f
        val segW0 = w * 0.045f
        for (i in 0 until segCount) {
            val taper = 1f - i * 0.05f
            val segW = segW0 * taper
            val sy = trapTopY + h * 0.012f + i * segH
            trapBodyPaint.color =
                if (i % 2 == 0) Color.parseColor("#2B2B2B") else Color.parseColor("#3D3D3D")
            canvas.drawRoundRect(
                trapCx - segW, sy,
                trapCx + segW, sy + segH - h * 0.003f,
                w * 0.008f, w * 0.008f,
                trapBodyPaint
            )
            trapRingPaint.color = Color.parseColor("#1A1A1A")
            canvas.drawRect(
                trapCx - segW - w * 0.005f, sy - h * 0.003f,
                trapCx + segW + w * 0.005f, sy, trapRingPaint
            )
        }

        // Bottom tip
        val bodyBottom = trapTopY + h * 0.012f + segCount * segH
        val tipPath = Path().apply {
            moveTo(trapCx - segW0 * 0.7f, bodyBottom)
            lineTo(trapCx + segW0 * 0.7f, bodyBottom)
            lineTo(trapCx, bodyBottom + h * 0.018f)
            close()
        }
        trapBodyPaint.color = Color.parseColor("#1A1A1A")
        canvas.drawPath(tipPath, trapBodyPaint)
    }

    private fun drawButtons(canvas: Canvas) {
        btnDefs.forEach { def ->
            val rect = btnRects[def.part] ?: return@forEach
            val isSelected = selectedPart == def.part
            val isPressed = pressedPart == def.part
            val radius = rect.height() / 2f

            canvas.drawRoundRect(
                rect.left + 2f, rect.top + 3f,
                rect.right + 2f, rect.bottom + 3f,
                radius, radius, shadowPaint
            )

            btnFillPaint.color = when {
                isSelected -> colorSelected
                isPressed -> colorTealDark
                else -> colorTeal
            }
            canvas.drawRoundRect(rect, radius, radius, btnFillPaint)

            btnStrokePaint.alpha = if (isSelected) 255 else 160
            canvas.drawRoundRect(rect, radius, radius, btnStrokePaint)

            // Localize the label instead of using the raw Enum name
            val label = when (def.part) {
                TreePart.Branch -> context.getString(R.string.tree_part_branch)
                TreePart.Trunk -> context.getString(R.string.tree_part_trunk)
                TreePart.Collar -> context.getString(R.string.tree_part_collar)
                TreePart.Ground -> context.getString(R.string.tree_part_ground)
                TreePart.Trap -> context.getString(R.string.tree_part_trap)
            }

            val textY = rect.centerY() - (labelPaint.descent() + labelPaint.ascent()) / 2
            canvas.drawText(label, rect.centerX(), textY, labelPaint)
        }
    }

    private fun drawTitle(canvas: Canvas) {
        val titleText = context.getString(R.string.title_on_which_part)
        canvas.drawText(titleText, w * 0.05f, h * 0.06f, titlePaint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val x = event.x;
        val y = event.y
        return when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                pressedPart = hitTest(x, y)
                invalidate()
                pressedPart != null
            }

            MotionEvent.ACTION_UP -> {
                val hit = hitTest(x, y)
                if (hit != null && hit == pressedPart) {
                    selectedPart = hit
                    onPartSelected?.invoke(hit)
                }
                pressedPart = null
                invalidate()
                true
            }

            MotionEvent.ACTION_CANCEL -> {
                pressedPart = null
                invalidate()
                false
            }

            else -> false
        }
    }

    private fun hitTest(x: Float, y: Float): TreePart? =
        btnRects.entries.firstOrNull { (_, rect) -> rect.contains(x, y) }?.key

    fun getSelectedPart(): TreePart? = selectedPart

    fun clearSelection() {
        selectedPart = null
        invalidate()
    }
}