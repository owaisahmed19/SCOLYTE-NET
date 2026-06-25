package com.example.barkbattle.repositery

import android.content.Context
import android.net.Uri
import android.util.Log
import com.example.barkbattle.classes.MYSharedPreferences
import com.example.barkbattle.utils.commons.LANGUAGE_CODE
import com.example.barkbattle.utils.commons.LANGUAGE_ONBOARDING
import com.example.barkbattle.utils.commons.USER_CATEGORY
import com.example.barkbattle.utils.objfuns.ObjFun.returnCategory
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import javax.inject.Inject


class DataRespository @Inject constructor(
    val applicationClass: Context,
    val mySharedPreferences: MYSharedPreferences,
    val firebaseDatabase: FirebaseDatabase,
    val firebaseStorage: FirebaseStorage,
) {

    private val dbRef = firebaseDatabase.getReference("users_feedback")
    private val storageRef = firebaseStorage.getReference("users_feedback_images")


    fun putLanguageCode(string: String) {
        mySharedPreferences.putString(LANGUAGE_CODE, string)
    }

    fun getLanguageCode() = mySharedPreferences.getString(LANGUAGE_CODE, "en") ?: "en"

    fun putLanguageONBoarding(bool: Boolean) {
        mySharedPreferences.putBoolean(LANGUAGE_ONBOARDING, bool)
    }

    fun getLanguageONBoarding() = mySharedPreferences.getBoolean(LANGUAGE_ONBOARDING, false)

    suspend fun uploadImage(localImageUri: Uri): Result<String> {
        return withContext(Dispatchers.IO) {
            try {
                val fileName = "img_${System.currentTimeMillis()}.jpg"
                val imageRef = storageRef.child(fileName)
                imageRef.putFile(localImageUri).await()
                val downloadUrl = imageRef.downloadUrl.await().toString()
                Result.success(downloadUrl)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun uploadFeedbackData(
        spotLocation: String,
        treeSpecies: String,
        treePart: String,
        latitude: Double?,
        longitude: Double?,
        imageUrl: String,
    ): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val feedbackId = dbRef.push().key ?: "unknown_id_${System.currentTimeMillis()}"
                val feedbackDataMap = mapOf(
                    "id" to feedbackId,
                    "user_category" to returnCategory(applicationClass,mySharedPreferences.getInt(USER_CATEGORY, 3)),
                    "spotLocation" to spotLocation,
                    "treeSpecies" to treeSpecies,
                    "treePart" to treePart,
                    "latitude" to latitude,
                    "longitude" to longitude,
                    "imageUrl" to imageUrl,
                    "timestamp" to System.currentTimeMillis()
                )

                dbRef.child(feedbackId).setValue(feedbackDataMap).await()
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }


    fun setUserCategory(int: Int) {
        mySharedPreferences.putInt(USER_CATEGORY, int)
    }

    fun getUserCategory() = mySharedPreferences.getInt(USER_CATEGORY, 3)

}