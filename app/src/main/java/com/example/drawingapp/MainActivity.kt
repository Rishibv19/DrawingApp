package com.example.drawingapp

import android.app.Dialog
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.SeekBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.graphics.Color
import android.util.Log
import com.github.dhaval2404.colorpicker.ColorPickerDialog

class MainActivity : AppCompatActivity(), View.OnClickListener {
    private lateinit var drawingView: DrawingView
    private lateinit var brushButton: ImageButton
    // Retains the selected brush size
    private var currentBrushSize = 10f
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        val purpleButton = findViewById<ImageButton>(R.id.purple_button)
        val redButton = findViewById<ImageButton>(R.id.red_button)
        val greenButton = findViewById<ImageButton>(R.id.green_button)
        val blueButton = findViewById<ImageButton>(R.id.blue_button)
        val undoButton = findViewById<ImageButton>(R.id.undo_button)
        val colorPickerButton = findViewById<ImageButton>(R.id.color_picker_button)

        brushButton = findViewById(R.id.brush_button)
        drawingView = findViewById(R.id.drawing_view)
        brushButton.setOnClickListener {
            showBrushChooseDialog()
        }
        purpleButton.setOnClickListener(this)
        redButton.setOnClickListener(this)
        greenButton.setOnClickListener(this)
        blueButton.setOnClickListener(this)
        undoButton.setOnClickListener(this)
        colorPickerButton.setOnClickListener(this)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun showBrushChooseDialog(){
        val brushDialog = Dialog(this@MainActivity)
        brushDialog.setContentView(R.layout.layout_brush)
        val seekBarProgress = brushDialog.findViewById<SeekBar>(R.id.dialog_seekbar)
        val seekBarTextView = brushDialog.findViewById<TextView>(R.id.dialog_textview)

        seekBarProgress.progress = currentBrushSize.toInt()
        seekBarTextView.text = currentBrushSize.toInt().toString()

        seekBarProgress.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                currentBrushSize = progress.toFloat()
                drawingView.changeBrushSize(currentBrushSize)
                seekBarTextView.text = progress.toString()
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
        brushDialog.show()
    }

    private fun showColorPickerDialog() {

        ColorPickerDialog
            .Builder(this)
            .setTitle("Choose Color")
            .setDefaultColor(R.color.black)
            .setColorListener { color, colorHex ->
                Log.d("Color Picker Some", colorHex)
                drawingView.setColor(colorHex)

            }
            .show()
    }

    override fun onClick(view: View?) {
        when(view?.id){
            R.id.purple_button -> {
                drawingView.setColor("#CE93D8")
            }
            R.id.red_button -> {
                drawingView.setColor("#F8BBD0")
            }
            R.id.blue_button -> {
                drawingView.setColor("#90CAF9")
            }
            R.id.green_button -> {
                drawingView.setColor("#A5D6A7")
            }
            R.id.undo_button -> {
                drawingView.undoPath()
            }
            R.id.color_picker_button -> showColorPickerDialog()
        }
    }
}