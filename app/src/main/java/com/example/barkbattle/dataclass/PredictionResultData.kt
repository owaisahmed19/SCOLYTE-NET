package com.example.barkbattle.dataclass

import com.google.gson.annotations.SerializedName

import androidx.annotation.Keep

@Keep
data class PredictionResultData(
    @SerializedName("filename")    val filename: String,
    @SerializedName("prediction")  val prediction: String,
    @SerializedName("confidence")  val confidence: Double,
    @SerializedName("top_5")       val top5: List<TopPrediction>
)

