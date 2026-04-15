package com.example.myapp

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View

class CustomStrokeView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val paint = Paint().apply {
        color = Color.BLACK
        strokeWidth = 5f
        style = Paint.Style.STROKE
    }
    private var strokePoints: List<Float>? = null

    fun setStrokes(strokes: FloatArray) {
        strokePoints = strokes.asList()
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (strokePoints != null && canvas != null) {
            // Draw strokes as lines (example logic, adapt to your data format)
            for (i in strokePoints!!.indices step 4) {
                if (i + 3 < strokePoints!!.size) {
                    canvas.drawLine(
                        strokePoints!![i],
                        strokePoints!![i + 1],
                        strokePoints!![i + 2],
                        strokePoints!![i + 3],
                        paint
                    )
                }
            }
        }
    }
}
