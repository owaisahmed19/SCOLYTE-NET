package com.example.barkbattle.utils.commons

import android.graphics.Color
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

const val CLICK_DELAY = 200L
var LAST_CLICK_TIME = 0L

const val TIME_BETWEEN_UPDATES: Long = 5000
const val DISTANCE_BETWEEN_UPDATES = 500.0f
const val LANGUAGE_CODE = "LanguageCode"
const val LANGUAGE_ONBOARDING = "LanguageOnboarding"

const val USER_CATEGORY="UserCategory"

val FILE_FORMAT = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date()) + ".jpg"

val strokeColor = Color.parseColor("#918485") // Replace with your actual hex code
val fillColor = Color.parseColor("#855D5D")   // Replace with your actual hex code
val black = Color.parseColor("#1A3D31")   // Replace with your actual hex code
val fillColor3 = Color.parseColor("#918485")   // Replace with your actual hex code

val emptyColor = Color.WHITE