package com.example.barkbattle.dataclass

import com.google.gson.annotations.SerializedName

import androidx.annotation.Keep

@Keep
data class TopPrediction(
    @SerializedName("class")       val className: String,
    @SerializedName("confidence")  val confidence: Double
) {
    // Returns confidence as a readable percentage e.g. "84.11%"
    val confidencePercent: String
        get() = String.format("%.2f%%", confidence * 100)
}