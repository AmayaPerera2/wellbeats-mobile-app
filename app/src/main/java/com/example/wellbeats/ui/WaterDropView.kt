package com.example.wellbeats.ui

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.example.wellbeats.R
import kotlin.math.PI
import kotlin.math.sin

class WaterDropView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private var percent = 0f                    // 0f..1f
    var goalMl = 2000
        set(value) { field = value; invalidate() }
    var currentMl = 0
        set(value) { field = value; setPercent(value / goalMl.toFloat()) }

    private val dropPath = Path()
    private val fillPath = Path()

    private var bgDropColor = (ContextCompat.getColor(context, R.color.wb_on_surface_dim) and 0x33FFFFFF)
    private var fillStartColor = ContextCompat.getColor(context, R.color.colorPrimary)
    private var fillEndColor   = ContextCompat.getColor(context, R.color.colorPrimary)
    private var borderColor    = ContextCompat.getColor(context, R.color.colorPrimary)

    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }

    private var wavePhase = 0f
    private val waveAnimator = ValueAnimator.ofFloat(0f, (2 * PI).toFloat()).apply {
        duration = 1800
        repeatCount = ValueAnimator.INFINITE
        addUpdateListener { wavePhase = it.animatedValue as Float; invalidate() }
    }

    init {
        // 🔐 Crucial for reliable clipPath rendering (fixes grey box issue on some devices/editors)
        setLayerType(LAYER_TYPE_SOFTWARE, null)

        attrs?.let {
            val a = context.obtainStyledAttributes(it, R.styleable.WaterDropView)
            percent       = (a.getInt(R.styleable.WaterDropView_progressPercent, 0) / 100f).coerceIn(0f, 1f)
            bgDropColor   = a.getColor(R.styleable.WaterDropView_dropBackgroundColor, bgDropColor)
            fillStartColor= a.getColor(R.styleable.WaterDropView_fillStartColor, fillStartColor)
            fillEndColor  = a.getColor(R.styleable.WaterDropView_fillEndColor, fillEndColor)
            borderColor   = a.getColor(R.styleable.WaterDropView_borderColor, borderColor)
            a.recycle()
        }
        bgPaint.color = bgDropColor
        borderPaint.color = borderColor
        borderPaint.strokeWidth = resources.displayMetrics.density * 2f
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (!waveAnimator.isStarted) waveAnimator.start()
    }
    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        waveAnimator.cancel()
    }

    fun animateToAmounts(current: Int, goal: Int = goalMl) {
        goalMl = goal
        val target = (current / goal.toFloat()).coerceIn(0f, 1f)
        val start = percent
        ValueAnimator.ofFloat(start, target).apply {
            duration = 500
            addUpdateListener { setPercent(it.animatedValue as Float) }
        }.start()
        currentMl = current
    }

    private fun setPercent(p: Float) {
        percent = p.coerceIn(0f, 1f)
        invalidate()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (w > 0 && h > 0) {
            buildDropPath(w.toFloat(), h.toFloat())
            fillPaint.shader = LinearGradient(0f, 0f, 0f, h.toFloat(),
                fillStartColor, fillEndColor, Shader.TileMode.CLAMP)
        }
    }

    private fun buildDropPath(w: Float, h: Float) {
        val topY = 0.06f * h
        val leftX = 0.18f * w
        val rightX = 0.82f * w
        val bottomY = 0.94f * h

        dropPath.reset()
        dropPath.moveTo(w / 2f, topY)
        dropPath.cubicTo(0.35f * w, 0.16f * h, 0.10f * w, 0.45f * h, leftX, 0.70f * h)
        dropPath.cubicTo(0.24f * w, 0.92f * h, 0.40f * w, bottomY, w / 2f, bottomY)
        dropPath.cubicTo(0.60f * w, bottomY, 0.76f * w, 0.92f * h, rightX, 0.70f * h)
        dropPath.cubicTo(0.90f * w, 0.45f * h, 0.65f * w, 0.16f * h, w / 2f, topY)
        dropPath.close()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (width <= 0 || height <= 0) return
        if (dropPath.isEmpty) buildDropPath(width.toFloat(), height.toFloat())

        // background drop
        canvas.drawPath(dropPath, bgPaint)

        // clip + water
        val save = canvas.save()
        canvas.clipPath(dropPath)

        val bounds = RectF().also { dropPath.computeBounds(it, true) }
        val waterTop = bounds.bottom - (bounds.height() * percent)

        val amp = 6f * resources.displayMetrics.density
        val waveLen = width / 1.2f

        fillPath.reset()
        fillPath.moveTo(bounds.left, height.toFloat())
        fillPath.lineTo(bounds.left, waterTop)

        var x = bounds.left
        while (x <= bounds.right + 2f) {
            val y = waterTop + amp * sin((2f * PI * (x - bounds.left) / waveLen) + wavePhase).toFloat()
            fillPath.lineTo(x, y)
            x += 6f
        }
        fillPath.lineTo(bounds.right, height.toFloat())
        fillPath.close()
        canvas.drawPath(fillPath, fillPaint)

        canvas.restoreToCount(save)

        // border
        canvas.drawPath(dropPath, borderPaint)
    }
}
