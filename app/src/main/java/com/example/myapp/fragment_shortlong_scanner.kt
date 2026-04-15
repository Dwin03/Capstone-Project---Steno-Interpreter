package com.example.myapp

import ImageUtils
import android.graphics.Bitmap
import android.graphics.Matrix
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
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
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel
import java.util.concurrent.Executor

class fragment_shortlong_scanner : Fragment(R.layout.desfrag_shortlong_scanner) {

    private lateinit var cameraView: PreviewView
    private lateinit var captureButton: Button
    private lateinit var flashlightBtn: ImageButton
    private lateinit var results: EditText
    private var imageCapture: ImageCapture? = null
    private var cameraControl: CameraControl? = null
    private var isFlashlightOn = false
    private val mainExecutor: Executor by lazy { ContextCompat.getMainExecutor(requireContext()) }
    private lateinit var interpreter: Interpreter

    // For this example, we hardcode a label list.
    // IMPORTANT: The number of labels here should match your expected output.
    // If your model outputs more classes than these, we use a modulus to pick one.
    private val labelNames = arrayOf(
        "afraid",
        "again",
        "aim",
        "aid",
        "birthday"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Use the model file that you converted (ensure the filename matches your asset)
        interpreter = Interpreter(loadModelFile("by_level_shorthand_model_cnn_lstm.tflite"))
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.desfrag_shortlong_scanner, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        cameraView = view.findViewById(R.id.cameraPreviewView)
        captureButton = view.findViewById(R.id.shandCapBtn)
        flashlightBtn = view.findViewById(R.id.shortScanFlashlightBtn)

        results = view.findViewById(R.id.results)

        captureButton.setOnClickListener { captureImage() }
        flashlightBtn.setOnClickListener { toggleFlashlight() }

        startCamera()
    }

    private fun captureImage() {
        imageCapture?.takePicture(
            mainExecutor,
            object : ImageCapture.OnImageCapturedCallback() {
                override fun onCaptureSuccess(image: ImageProxy) {
                    // Convert the captured image to Bitmap using your ImageUtils helper.
                    val bitmap = ImageUtils.toBitmap(image)
                    image.close() // Always close the ImageProxy.
                    if (bitmap != null) {
                        handleCapturedImage(bitmap)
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
     * Processes the captured Bitmap:
     * - Resizes it to the model’s expected input size.
     * - Rotates it (if needed) to match the training orientation.
     * - Converts it to a ByteBuffer.
     * - Runs inference to obtain a probability distribution.
     * - Returns the label with the highest probability.
     */
    private fun handleCapturedImage(bitmap: Bitmap) {
        val label = getLabelFromImage(bitmap)
        results.setText(label)
        // showToast("Scanned label: $label")
        // Optionally update your UI with the recognized label.
    }

    private fun getLabelFromImage(bitmap: Bitmap): String {
        // Get the model's expected input shape: [1, height, width, 3]
        val inputShape = interpreter.getInputTensor(0).shape()
        val inputHeight = inputShape[1]
        val inputWidth = inputShape[2]
        val channels = inputShape[3]
        if (channels != 3) {
            Log.e(TAG, "Model expects 3 channels but got $channels")
            return "Unknown"
        }
        // Resize the bitmap to match the model's input dimensions.
        val resizedBitmap = Bitmap.createScaledBitmap(bitmap, inputWidth, inputHeight, false)
        // Rotate the image if necessary (adjust rotation angle as needed).
        val orientedBitmap = rotateBitmap(resizedBitmap, 90f)
        val inputBuffer = bitmapToByteBuffer(orientedBitmap)

        // Prepare an output buffer. Expected output shape: [1, numClasses]
        val outputShape = interpreter.getOutputTensor(0).shape()
        val numClasses = outputShape[1]
        val outputArray = Array(1) { FloatArray(numClasses) }

        // Run inference.
        interpreter.run(inputBuffer, outputArray)

        // Log output probabilities for debugging.
        Log.d(TAG, "Model output probabilities: ${outputArray[0].contentToString()}")

        // Find the index with the highest probability.
        var maxIndex = 0
        var maxProb = outputArray[0][0]
        for (i in 1 until numClasses) {
            if (outputArray[0][i] > maxProb) {
                maxProb = outputArray[0][i]
                maxIndex = i
            }
        }
        // If maxIndex is out-of-range of our labelNames array, use modulus.
        val safeIndex = maxIndex % labelNames.size
        return labelNames[safeIndex]
    }

    /**
     * Rotates a Bitmap by the specified degrees.
     */
    private fun rotateBitmap(bitmap: Bitmap, rotationDegrees: Float): Bitmap {
        val matrix = Matrix()
        matrix.postRotate(rotationDegrees)
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    /**
     * Converts a Bitmap into a normalized ByteBuffer.
     * The model expects input values in the range [0, 1].
     */
    private fun bitmapToByteBuffer(bitmap: Bitmap): ByteBuffer {
        val inputShape = interpreter.getInputTensor(0).shape() // [1, height, width, 3]
        val height = inputShape[1]
        val width = inputShape[2]
        val channels = inputShape[3]
        val byteBuffer = ByteBuffer.allocateDirect(width * height * channels * 4)
        byteBuffer.order(ByteOrder.nativeOrder())

        val intValues = IntArray(width * height)
        bitmap.getPixels(intValues, 0, width, 0, 0, width, height)
        for (pixel in intValues) {
            val r = ((pixel shr 16) and 0xFF) / 255.0f
            val g = ((pixel shr 8) and 0xFF) / 255.0f
            val b = (pixel and 0xFF) / 255.0f
            byteBuffer.putFloat(r)
            byteBuffer.putFloat(g)
            byteBuffer.putFloat(b)
        }
        byteBuffer.rewind()
        return byteBuffer
    }

    private fun toggleFlashlight() {
        isFlashlightOn = !isFlashlightOn
        cameraControl?.enableTorch(isFlashlightOn)
        val status = if (isFlashlightOn) "ON" else "OFF"
        showToast("Flashlight is $status")
    }

    private fun showToast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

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

    private fun loadModelFile(fileName: String): MappedByteBuffer {
        val assetFileDescriptor = requireContext().assets.openFd(fileName)
        val fileInputStream = FileInputStream(assetFileDescriptor.fileDescriptor)
        val fileChannel = fileInputStream.channel
        return fileChannel.map(
            FileChannel.MapMode.READ_ONLY,
            assetFileDescriptor.startOffset,
            assetFileDescriptor.declaredLength
        )
    }

    companion object {
        private const val TAG = "LongShortScanner"
    }
}
