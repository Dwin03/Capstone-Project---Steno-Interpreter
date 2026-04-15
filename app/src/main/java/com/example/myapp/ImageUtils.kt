import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageFormat
import android.graphics.Rect
import android.graphics.YuvImage
import android.util.Log
import androidx.camera.core.ImageProxy
import java.io.ByteArrayOutputStream

object ImageUtils {

    fun toBitmap(image: ImageProxy): Bitmap? {
        return try {
            Log.d("ImageUtils", "Image format: ${image.format}, Dimensions: ${image.width}x${image.height}")

            when (image.format) {
                ImageFormat.YUV_420_888 -> processYUV420888(image)
                ImageFormat.NV21 -> processNV21(image)
                256 -> processFormat256(image)
                ImageFormat.PRIVATE -> {
                    Log.e("ImageUtils", "Image format PRIVATE is not directly supported.")
                    null
                }
                else -> {
                    Log.e("ImageUtils", "Unsupported image format: ${image.format}")
                    null
                }
            }
        } catch (e: Exception) {
            Log.e("ImageUtils", "Error converting ImageProxy to Bitmap", e)
            null
        } finally {
            image.close()
        }
    }

    private fun processYUV420888(image: ImageProxy): Bitmap? {
        if (image.planes.size < 3) {
            Log.e("ImageUtils", "Insufficient planes in ImageProxy for YUV_420_888")
            return null
        }

        val yPlane = image.planes[0]
        val uPlane = image.planes[1]
        val vPlane = image.planes[2]

        val yBuffer = yPlane.buffer
        val uBuffer = uPlane.buffer
        val vBuffer = vPlane.buffer

        val ySize = yBuffer.remaining()
        val uSize = uBuffer.remaining()
        val vSize = vBuffer.remaining()

        val nv21 = ByteArray(ySize + uSize + vSize)

        // Copy Y, U, and V buffers to NV21 byte array
        yBuffer.get(nv21, 0, ySize)
        vBuffer.get(nv21, ySize, vSize)
        uBuffer.get(nv21, ySize + vSize, uSize)

        return createBitmapFromNV21(nv21, image.width, image.height)
    }

    private fun processNV21(image: ImageProxy): Bitmap? {
        val yBuffer = image.planes[0].buffer
        val uvBuffer = image.planes[1].buffer

        val nv21 = ByteArray(yBuffer.remaining() + uvBuffer.remaining())
        yBuffer.get(nv21, 0, yBuffer.remaining())
        uvBuffer.get(nv21, yBuffer.remaining(), uvBuffer.remaining())

        return createBitmapFromNV21(nv21, image.width, image.height)
    }

    private fun processFormat256(image: ImageProxy): Bitmap? {
        Log.d("ImageUtils", "Processing custom format 256")

        val plane = image.planes[0]
        val buffer = plane.buffer
        val bytes = ByteArray(buffer.remaining())
        buffer.get(bytes)

        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    }

    private fun createBitmapFromNV21(nv21: ByteArray, width: Int, height: Int): Bitmap? {
        return try {
            val yuvImage = YuvImage(nv21, ImageFormat.NV21, width, height, null)
            val out = ByteArrayOutputStream()
            yuvImage.compressToJpeg(Rect(0, 0, width, height), 100, out)
            val imageBytes = out.toByteArray()
            out.close()

            BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
        } catch (e: Exception) {
            Log.e("ImageUtils", "Error creating Bitmap from NV21", e)
            null
        }
    }
}
