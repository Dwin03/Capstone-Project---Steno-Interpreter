package com.example.myapp

import ImageUtils
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.Toast
import androidx.camera.core.CameraControl
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.util.concurrent.Executor

class fragment_longshort_scanner : Fragment(R.layout.desfrag_longshort_scanner) {

    private lateinit var cameraView: PreviewView
    private lateinit var captureButton: Button
    // private lateinit var resultEditText: EditText
    private lateinit var flashlightBtn: ImageButton
    private lateinit var animationContainer: ImageView
    private var imageCapture: ImageCapture? = null
    private var cameraControl: CameraControl? = null
    private var isFlashlightOn = false
    private val mainExecutor: Executor by lazy { ContextCompat.getMainExecutor(requireContext()) }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        cameraView = view.findViewById(R.id.cameraPreviewView)
        captureButton = view.findViewById(R.id.shandCapBtn)
        // resultEditText = view.findViewById(R.id.results)
        flashlightBtn = view.findViewById(R.id.shortScanFlashlightBtn)

        animationContainer = view.findViewById(R.id.longshortAnimationContainer)

        captureButton.setOnClickListener { captureImage() }
        flashlightBtn.setOnClickListener { toggleFlashlight() }

        // Start the camera preview
        startCamera()
    }

    private fun captureImage() {
        imageCapture?.takePicture(
            mainExecutor,
            object : ImageCapture.OnImageCapturedCallback() {
                override fun onCaptureSuccess(image: ImageProxy) {
                    // Convert the captured image to Bitmap using your ImageUtils helper.
                    val bitmap = ImageUtils.toBitmap(image) // Make sure ImageUtils is implemented.
                    image.close() // Always close the ImageProxy.
                    if (bitmap != null) {
                        processCapturedImage(bitmap)
                    } else {
                        showToast("Failed to capture image")
                    }
                }

                override fun onError(exception: ImageCaptureException) {
                    Log.e(TAG, "Capture failed: ${exception.message}", exception)
                }
            }
        )
    }

    /**
     * Process the captured image using ML Kit Text Recognition.
     */
    private fun processCapturedImage(bitmap: Bitmap) {
        extractTextWithMLKit(bitmap)
    }

    /**
     * Use ML Kit to extract text from the given bitmap.
     */
    private fun extractTextWithMLKit(bitmap: Bitmap) {
        // Create an InputImage from the Bitmap.
        val image = InputImage.fromBitmap(bitmap, 0)
        // Get an instance of TextRecognizer.
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        recognizer.process(image)
            .addOnSuccessListener { visionText ->
                showToast("Processing...")
                val extractedText = visionText.text
                if (extractedText.isNotEmpty()) {
                    // showToast("Extracted text: $extractedText")
                    // resultEditText.setText(extractedText)
                    // Assume the folder name is the extracted text in lowercase, no spaces:
                    val folderName = extractedText.lowercase().replace(" ", "")
                    val assetPath = "dataset/$folderName/img1.png"
                    try {
                        // Load the stroke image from assets.
                        val bitmap = BitmapFactory.decodeStream(requireContext().assets.open(assetPath))
                        // Display the image on the StrokeAnimationView.
                        animationContainer.setImageBitmap(bitmap)
                    } catch (e: Exception) {
                        Log.e(TAG, "Failed to load stroke image from: $assetPath", e)
                        showToast("No matching stroke image found for \"$extractedText\"")
                    }
                } else {
                    showToast("No text found")
                }
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Text recognition failed: ${e.message}", e)
                showToast("Error extracting text")
            }
    }

    /**
     * Optionally, convert a bitmap to grayscale.
     */
    fun convertToGrayscale(src: Bitmap): Bitmap {
        val width = src.width
        val height = src.height
        val bmpGrayscale = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(bmpGrayscale)
        val paint = android.graphics.Paint()
        val colorMatrix = android.graphics.ColorMatrix().apply { setSaturation(0f) }
        val filter = android.graphics.ColorMatrixColorFilter(colorMatrix)
        paint.colorFilter = filter
        canvas.drawBitmap(src, 0f, 0f, paint)
        return bmpGrayscale
    }

    /**
     * Optionally, binarize the bitmap if needed.
     */
    fun binarizeBitmap(src: Bitmap, threshold: Int = 128): Bitmap {
        val width = src.width
        val height = src.height
        val binarized = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        for (x in 0 until width) {
            for (y in 0 until height) {
                val pixel = src.getPixel(x, y)
                val r = android.graphics.Color.red(pixel)
                val luminance = (0.299 * r + 0.587 * android.graphics.Color.green(pixel) +
                        0.114 * android.graphics.Color.blue(pixel)).toInt()
                val newColor = if (luminance < threshold) android.graphics.Color.BLACK else android.graphics.Color.WHITE
                binarized.setPixel(x, y, newColor)
            }
        }
        return binarized
    }

    /**
     * Toggle the device's flashlight.
     */
    private fun toggleFlashlight() {
        isFlashlightOn = !isFlashlightOn
        cameraControl?.enableTorch(isFlashlightOn)
        val status = if (isFlashlightOn) "ON" else "OFF"
        showToast("Flashlight is $status")
    }

    private fun showToast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    /**
     * Set up CameraX to display the camera preview and capture images.
     */
    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(requireContext())
        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()
            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(cameraView.surfaceProvider)
            }
            imageCapture = ImageCapture.Builder().build()
            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

            cameraProvider.unbindAll()
            val camera = cameraProvider.bindToLifecycle(this, cameraSelector, preview, imageCapture)
            cameraControl = camera.cameraControl
        }, mainExecutor)
    }

    companion object {
        private const val TAG = "ScannerFragment"
    }
}
