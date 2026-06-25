package com.example.barkbattle.interfaces

import okhttp3.MultipartBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface UploadApiService {

    @Multipart
    @POST("/predict")
    // Use 'suspend' and return Retrofit's Response for direct Coroutine handling
    suspend fun uploadImage(
        @Part image: MultipartBody.Part,
    ): Response<ResponseBody>
}