package com.example.barkbattle.dataclass

import android.net.Uri
import androidx.annotation.Keep

@Keep
data class QuestionnaireState(
    val spotLocation: String = "",      // Q1: Where did you spot this insect
    val treeSpecies: String = "",       // Q2: On which tree species did you collect it
    val treePart: String = "",          // Q3: On which part of the tree
    val latitude: Double? = null,       // Q4: location
    val longitude: Double? = null,

    val localImageUri: Uri? = null,
    val uploadedImageUrl: String? = null,
    val isImageUploading: Boolean = false,
    val imageUploadError: String? = null,

    val isUploading: Boolean = false,
    val isUploadSuccess: Boolean = false,
    val uploadError: String? = null,
)
