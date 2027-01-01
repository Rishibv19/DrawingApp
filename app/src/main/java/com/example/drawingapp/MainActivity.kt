package com.example.drawingapp

import android.widget.ImageView
import android.app.Dialog
import android.content.ContentValues
import android.graphics.Bitmap
import android.graphics.Canvas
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
import android.widget.Button
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import com.github.dhaval2404.colorpicker.ColorPickerDialog
import android.graphics.RectF
import android.net.Uri
import android.provider.MediaStore
import android.widget.FrameLayout

class MainActivity : AppCompatActivity(), View.OnClickListener {
    private lateinit var drawingView: DrawingView
    private lateinit var brushButton: ImageButton
    // Retains the selected brush size
    private var currentBrushSize = 10f
    private lateinit var galleryButton: ImageButton
    private lateinit var galleryImage: ImageView
    private var selectedImageUri: Uri? = null
    private val pickImage =
        registerForActivityResult(
            ActivityResultContracts.PickVisualMedia()
        ) { uri ->

            if (uri != null) {

                selectedImageUri = uri
                galleryImage.setImageURI(uri)

                galleryImage.post {

                    val drawable = galleryImage.drawable ?: return@post

                    val imageWidth = drawable.intrinsicWidth.toFloat()
                    val imageHeight = drawable.intrinsicHeight.toFloat()

                    val scale = minOf(
                        galleryImage.width / imageWidth,
                        galleryImage.height / imageHeight
                    )

                    val displayedWidth = imageWidth * scale
                    val displayedHeight = imageHeight * scale

                    val left = (galleryImage.width - displayedWidth) / 2f
                    val top = (galleryImage.height - displayedHeight) / 2f

                    val bounds = RectF(
                        left,
                        top,
                        left + displayedWidth,
                        top + displayedHeight
                    )

                    drawingView.setImageBounds(bounds)
                }

            } else {
                Log.d("PhotoPicker", "No image selected")
            }
        }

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
        val saveButton = findViewById<ImageButton>(R.id.save_button)

        brushButton = findViewById(R.id.brush_button)
        drawingView = findViewById(R.id.drawing_view)
        galleryImage = findViewById(R.id.gallery_image)
        galleryButton = findViewById(R.id.gallery_button)
        brushButton.setOnClickListener {
            showBrushChooseDialog()
        }
        purpleButton.setOnClickListener(this)
        redButton.setOnClickListener(this)
        greenButton.setOnClickListener(this)
        blueButton.setOnClickListener(this)
        undoButton.setOnClickListener(this)
        colorPickerButton.setOnClickListener(this)
        galleryButton.setOnClickListener(this)
        saveButton.setOnClickListener(this)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun saveImage() {

        val drawingArea = findViewById<FrameLayout>(R.id.drawing_area)
        val galleryImage = findViewById<ImageView>(R.id.gallery_image)

        if (galleryImage.drawable == null) {
            Toast.makeText(this, "Please select an image first", Toast.LENGTH_SHORT).show()
            return
        }

        // Create a Bitmap with the FrameLayout's dimensions
        val bitmap = Bitmap.createBitmap(
            drawingArea.width,
            drawingArea.height,
            Bitmap.Config.ARGB_8888
        )

        // Create a Canvas associated with this Bitmap
        val canvas = Canvas(bitmap)

        // Draw the entire FrameLayout onto the Bitmap
        drawingArea.draw(canvas)

        // Save the Bitmap to the gallery
        saveBitmapToGallery(bitmap)
    }

    private fun saveBitmapToGallery(bitmap: Bitmap) {

        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "Drawing_${System.currentTimeMillis()}.png")
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/DrawingApp")
        }

        val uri = contentResolver.insert(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            values
        )

        if (uri != null) {
            contentResolver.openOutputStream(uri)?.use { outputStream ->

                bitmap.compress(
                    Bitmap.CompressFormat.PNG,
                    100,
                    outputStream
                )

                Toast.makeText(this, "Image saved successfully!", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(this, "Failed to save image", Toast.LENGTH_SHORT).show()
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
            .setColorListener { _, colorHex ->
                Log.d("Color Picker Hexcode", colorHex)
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
            R.id.gallery_button -> {
                pickImage.launch(
                    PickVisualMediaRequest(
                        ActivityResultContracts.PickVisualMedia.ImageOnly
                    )
                )
            }
            R.id.save_button -> saveImage()
        }
    }
}