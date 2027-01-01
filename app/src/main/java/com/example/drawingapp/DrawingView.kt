package com.example.drawingapp

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.util.TypedValue
import android.view.MotionEvent
import android.view.View
import androidx.core.graphics.createBitmap
import android.graphics.RectF

class DrawingView(context: Context, attrs: AttributeSet): View(context, attrs){
    //drawing path
    private lateinit var drawPath: FingerPath
    //defines what to draw
    private lateinit var canvasPaint: Paint
    //defines how to draw
    private lateinit var drawPaint: Paint

    private var color = Color.BLACK
    private lateinit var canvas: Canvas
    private lateinit var canvasBitmap: Bitmap
    private var brushSize: Float = 0.toFloat()
    private val paths = mutableListOf<FingerPath>()
    private var imageBounds: RectF? = null

    init{
        setUpDrawing()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)

        canvasBitmap = createBitmap(w, h, Bitmap.Config.ARGB_8888)
        canvas = Canvas(canvasBitmap)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val bounds = imageBounds ?: return

        canvas.save()

        canvas.clipRect(bounds)

        canvas.drawBitmap(canvasBitmap, 0f, 0f, drawPaint)

        for (path in paths) {
            drawPaint.strokeWidth = path.brushThickness
            drawPaint.color = path.color
            canvas.drawPath(path, drawPaint)
        }

        if (!drawPath.isEmpty) {
            drawPaint.strokeWidth = drawPath.brushThickness
            drawPaint.color = drawPath.color
            canvas.drawPath(drawPath, drawPaint)
        }

        canvas.restore()
    }

    override fun onTouchEvent(event: MotionEvent?): Boolean {
        val touchx = event?.x
        val touchy = event?.y

        when(event?.action){
            //event fired when we put the finger on the screen
            MotionEvent.ACTION_DOWN -> {

                val bounds = imageBounds ?: return false

                if (!bounds.contains(touchx!!, touchy!!)) {
                    return false
                }

                drawPath.color = color
                drawPath.brushThickness = brushSize
                drawPath.reset()
                drawPath.moveTo(touchx, touchy)
            }

            //event keeps firing continuously when the user keeps moving his fingers on the screen
            //until they don't pick it up or remove
            MotionEvent.ACTION_MOVE -> {
                drawPath.lineTo(touchx!!, touchy!!)
            }

            //event will fire when the user stop and picks up their finger from the screen
            MotionEvent.ACTION_UP -> {
                paths.add(drawPath)
                //canvas.drawPath(drawPath, drawPaint) //you can use for bitmap based saving
                drawPath = FingerPath(color, brushSize)
            }
            else -> return false
        }
        invalidate() // refreshing the layout in order to update the drawing changes
        return true
    }

    fun changeBrushSize(newSize: Float){
        brushSize = TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            newSize, resources.displayMetrics
        )
        //drawPaint.strokeWidth = brushSize
    }

    fun setImageBounds(bounds: RectF) {
        imageBounds = RectF(bounds)
        invalidate()
    }

    private fun setUpDrawing(){
        brushSize = 10.toFloat()
        drawPaint = Paint()
        drawPath = FingerPath(color, brushSize)
        drawPaint.color = color
        drawPaint.style = Paint.Style.STROKE
        drawPaint.strokeJoin = Paint.Join.ROUND
        drawPaint.strokeCap = Paint.Cap.ROUND
        canvasPaint = Paint(Paint.DITHER_FLAG)
    }

    fun setColor(newColor: String) {
        color = Color.parseColor(newColor)
        drawPath.color = color
    }

    fun undoPath() {
        if (paths.isNotEmpty()) {
            paths.removeAt(paths.lastIndex)
            invalidate()
        }
    }
    internal inner class FingerPath(var color: Int, var brushThickness: Float): Path()
}