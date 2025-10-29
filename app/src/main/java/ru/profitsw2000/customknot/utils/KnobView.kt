package ru.profitsw2000.customknot.utils

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import kotlin.math.*

class KnobView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var knobValue: Float = 0f // Current value of the knob (0 to 1)
    private var angle: Float = 0f // Current rotation angle in degrees
    private var listener: OnKnobChangeListener? = null

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.GRAY
    }
    private val indicatorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.BLUE
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.BLACK
        textSize = 40f
        textAlign = Paint.Align.CENTER
    }

    private val knobBounds = RectF()
    private var centerX: Float = 0f
    private var centerY: Float = 0f
    private var radius: Float = 0f

    init {
        // You can customize attributes here if needed
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        centerX = w / 2f
        centerY = h / 2f
        radius = min(w, h) / 2f * 0.8f // 80% of the smaller dimension
        knobBounds.set(centerX - radius, centerY - radius, centerX + radius, centerY + radius)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // Draw knob background
        canvas.drawCircle(centerX, centerY, radius, paint)

        // Draw indicator
        val indicatorRadius = radius * 0.1f
        val indicatorX = centerX + (radius - indicatorRadius * 2) * cos(Math.toRadians(angle.toDouble())).toFloat()
        val indicatorY = centerY + (radius - indicatorRadius * 2) * sin(Math.toRadians(angle.toDouble())).toFloat()
        canvas.drawCircle(indicatorX, indicatorY, indicatorRadius, indicatorPaint)

        // Draw value text
        canvas.drawText("${(knobValue * 100).toInt()}%", centerX, centerY + textPaint.textSize / 3, textPaint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                val touchX = event.x
                val touchY = event.y

                // Calculate angle from touch position
                val dx = touchX - centerX
                val dy = touchY - centerY
                angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()

                // Normalize angle to be between 0 and 360 degrees
                if (angle < 0) angle += 360f

                // Map angle to knob value (0 to 1)
                knobValue = angle / 360f

                listener?.onKnobChanged(knobValue)
                invalidate() // Redraw the view
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    fun setOnKnobChangeListener(listener: OnKnobChangeListener) {
        this.listener = listener
    }

    interface OnKnobChangeListener {
        fun onKnobChanged(value: Float)
    }
}