package com.example.barkbattle.dataclass

import androidx.annotation.Keep

@Keep
data class BarkBeetle(
    val genus: String,
    val species: String,
    val author: String,
    val abundance: Double?,
    val aggressive: Double?,
    val impact: Double?,
    val shortDescription: String,
    val images: List<Int>

)