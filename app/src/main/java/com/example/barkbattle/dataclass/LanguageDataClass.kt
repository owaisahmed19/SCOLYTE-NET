package com.example.barkbattle.dataclass

import androidx.annotation.Keep

@Keep
data class LanguageDataClass(
    var languageName: String,
    var languageCode: String,
    var languageSelected: Boolean = false,
)
