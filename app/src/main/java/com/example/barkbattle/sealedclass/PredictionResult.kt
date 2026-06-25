package com.example.barkbattle.sealedclass

sealed class PredictionResult {
    data class Success(val prediction: String) : PredictionResult()
    data class Error(val message: String) : PredictionResult()
}