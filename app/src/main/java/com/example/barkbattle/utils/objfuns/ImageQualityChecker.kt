package com.example.barkbattle.utils.objfuns

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri

object ImageQualityChecker {

    data class Result(
        val isBlurry: Boolean,
        val isAllWhite: Boolean,
        val isAllBlack: Boolean,
        val blurScore: Double  // higher = sharper
    )

    // Tweak these thresholds to your use case
    private const val BLUR_THRESHOLD = 100.0
    private const val BRIGHTNESS_THRESHOLD = 240   // avg pixel value for "all white"
    private const val DARKNESS_THRESHOLD = 15      // avg pixel value for "all black"

    fun check(bitmap: Bitmap): Result {
        // Work on a scaled-down copy to save memory/time
        val scaled = Bitmap.createScaledBitmap(bitmap, 400, 400, true)

        val width = scaled.width
        val height = scaled.height
        val pixels = IntArray(width * height)
        scaled.getPixels(pixels, 0, width, 0, 0, width, height)

        // Convert to grayscale float array
        val gray = FloatArray(width * height) { i ->
            val p = pixels[i]
            val r = (p shr 16 and 0xFF)
            val g = (p shr 8 and 0xFF)
            val b = (p and 0xFF)
            (0.299f * r + 0.587f * g + 0.114f * b)
        }

        // --- Check 1 & 2: All White / All Black ---
        val avgBrightness = gray.average()
        val isAllWhite = avgBrightness >= BRIGHTNESS_THRESHOLD
        val isAllBlack = avgBrightness <= DARKNESS_THRESHOLD

        // --- Check 3: Blur via Laplacian Variance ---
        val blurScore = laplacianVariance(gray, width, height)
        val isBlurry = blurScore < BLUR_THRESHOLD

        scaled.recycle()
        return Result(isBlurry, isAllWhite, isAllBlack, blurScore)
    }

    private fun laplacianVariance(gray: FloatArray, width: Int, height: Int): Double {
        val laplacian = mutableListOf<Float>()

        for (y in 1 until height - 1) {
            for (x in 1 until width - 1) {
                val value =
                    gray[(y - 1) * width + x] +
                    gray[(y + 1) * width + x] +
                    gray[y * width + (x - 1)] +
                    gray[y * width + (x + 1)] -
                    4 * gray[y * width + x]
                laplacian.add(value)
            }
        }

        val mean = laplacian.average()
        return laplacian.sumOf { (it - mean) * (it - mean) } / laplacian.size
    }

    fun decodeSampledBitmap(context: Context, uri: Uri, reqWidth: Int, reqHeight: Int): Bitmap {
        val options = BitmapFactory.Options().apply {
            inJustDecodeBounds = true  // decode size only, no pixels yet
        }

        context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, options)
        }

        // Calculate the sample size
        options.inSampleSize = calculateInSampleSize(options, reqWidth, reqHeight)
        options.inJustDecodeBounds = false

        return context.contentResolver.openInputStream(uri)!!.use {
            BitmapFactory.decodeStream(it, null, options)!!
        }
    }

    fun calculateInSampleSize(options: BitmapFactory.Options, reqWidth: Int, reqHeight: Int): Int {
        val (height, width) = options.run { outHeight to outWidth }
        var inSampleSize = 1

        if (height > reqHeight || width > reqWidth) {
            val halfHeight = height / 2
            val halfWidth = width / 2
            while (halfHeight / inSampleSize >= reqHeight && halfWidth / inSampleSize >= reqWidth) {
                inSampleSize *= 2
            }
        }
        return inSampleSize
    }
}