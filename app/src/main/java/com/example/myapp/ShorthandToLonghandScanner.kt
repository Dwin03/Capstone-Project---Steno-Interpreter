package com.example.myapp

import android.annotation.SuppressLint
import android.content.res.AssetManager
import android.graphics.Bitmap
import android.util.Log
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel

@SuppressLint("LongLogTag")
class ShorthandToLonghandScanner(assetManager: AssetManager, modelPath: String) {
    private var interpreter: Interpreter? = null

    init {
        try {
            val model = loadModelFile(assetManager, modelPath)
            interpreter = Interpreter(model)
        } catch (e: Exception) {
            Log.e(TAG, "Error initializing model: ${e.message}", e)
        }
    }

    @SuppressLint("LongLogTag")
    fun translate(bitmap: Bitmap): String {
        // Preprocess the bitmap and run inference
        val input = preprocessImage(bitmap)
        val output = Array(1) { FloatArray(OUTPUT_SIZE) } // Adjust size based model's output

        Log.d(TAG, "Input shape: ${input.size} x ${input[0].size} x ${input[0][0].size}")
        Log.d(TAG, "Output shape: ${output.size} x ${output[0].size}")

        interpreter?.run(input, output)
        return postProcessOutput(output)
    }

    private fun preprocessImage(bitmap: Bitmap): Array<Array<Array<FloatArray>>> {
        val inputSize = 128 // Adjust based model's input size
        val resizedBitmap = Bitmap.createScaledBitmap(bitmap, inputSize, inputSize, true)
        val input = Array(1) { Array(inputSize) { Array(inputSize) { FloatArray(3) } } } // 3 for RGB channels

        for (x in 0 until inputSize) {
            for (y in 0 until inputSize) {
                val pixel = resizedBitmap.getPixel(x, y)
                input[0][x][y][0] = (pixel shr 16 and 0xFF) / 255.0f // Red channel
                input[0][x][y][1] = (pixel shr 8 and 0xFF) / 255.0f  // Green channel
                input[0][x][y][2] = (pixel and 0xFF) / 255.0f       // Blue channel
            }
        }
        return input
    }

    private fun postProcessOutput(output: Array<FloatArray>): String {
        // Convert model output to text
        val maxIndex = output[0].indices.maxByOrNull { output[0][it] } ?: -1
        return if (maxIndex != -1) {
            dictionary[maxIndex] ?: "Unrecognized stroke"
        } else {
            "Low confidence, unable to translate"
        }
    }

    private fun loadModelFile(assetManager: AssetManager, modelPath: String): MappedByteBuffer {
        // Load the model file from assets
        val fileDescriptor = assetManager.openFd(modelPath)
        val inputStream = FileInputStream(fileDescriptor.fileDescriptor)
        val fileChannel = inputStream.channel
        val startOffset = fileDescriptor.startOffset
        val declaredLength = fileDescriptor.declaredLength
        return fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength)
    }

    companion object {
        private const val TAG = "ShorthandToLonghandScanner"
        const val OUTPUT_SIZE = 10 // Model's output size
        val dictionary = mapOf(
            0 to "word1",
            1 to "word2",
            2 to "word3",
        )
    }
}