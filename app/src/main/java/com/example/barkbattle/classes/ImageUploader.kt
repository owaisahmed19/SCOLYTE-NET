package com.example.barkbattle.classes

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.example.barkbattle.R
import com.example.barkbattle.interfaces.RetrofitClient
import com.example.barkbattle.sealedclass.PredictionResult
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.ByteArrayOutputStream

class ImageUploader(private val context: Context) {
    suspend fun uploadImage(imageUri: Uri): PredictionResult {
        try {
            val contentResolver = context.contentResolver

            // 1. Read the image from the Uri into a Bitmap
            val inputStream = contentResolver.openInputStream(imageUri)
                ?: return PredictionResult.Error(context.getString(R.string.could_not_open_image))
            val originalBitmap = BitmapFactory.decodeStream(inputStream)
            inputStream.close()

            if (originalBitmap == null) return PredictionResult.Error(context.getString(R.string.could_not_decode_image))

            // 2. Resize the image (Max dimension: 640px)
            val maxDimension = 640
            val width = originalBitmap.width
            val height = originalBitmap.height
            val ratio = width.toFloat() / height.toFloat()

            var newWidth = maxDimension
            var newHeight = maxDimension

            // Maintain the aspect ratio
            if (width > height) {
                newHeight = (maxDimension / ratio).toInt()
            } else {
                newWidth = (maxDimension * ratio).toInt()
            }

            val resizedBitmap = Bitmap.createScaledBitmap(originalBitmap, newWidth, newHeight, true)

            // 3. Compress the resized image to a JPEG byte array
            val outputStream = ByteArrayOutputStream()
            // 80 is a great balance: high enough quality for ML, small enough file size for fast upload
            resizedBitmap.compress(Bitmap.CompressFormat.JPEG, 80, outputStream)
            val imageByteArray = outputStream.toByteArray()

            // Clean up memory
            if (originalBitmap != resizedBitmap) {
                originalBitmap.recycle()
            }
            resizedBitmap.recycle()

            // 4. Create the RequestBody directly from the compressed byte array
            val requestBody = imageByteArray.toRequestBody(
                "image/jpeg".toMediaTypeOrNull(),
                0,
                imageByteArray.size
            )

            val imagePart = MultipartBody.Part.createFormData(
                name = "file",
                filename = "insect_${System.currentTimeMillis()}.jpg",
                body = requestBody
            )


            val response = RetrofitClient.apiService.uploadImage(imagePart)

            return if (response.isSuccessful) {
                val prediction = response.body()?.string() ?: ""
                PredictionResult.Success(prediction)
            } else {
                PredictionResult.Error("${context.getString(R.string.server_error)}: ${response.code()}")
            }

        } catch (e: Exception) {
            return PredictionResult.Error(e.message ?: context.getString(R.string.unknown_error))
        }
    }


}