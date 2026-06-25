package com.example.barkbattle.ui.viewModels

import android.app.Activity
import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.barkbattle.R
import com.example.barkbattle.dataclass.QuestionnaireState
import com.example.barkbattle.repositery.DataRespository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class QuestionnaireSharedViewModel @Inject constructor(
    private val dataRepository: DataRespository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(QuestionnaireState())
    val uiState: StateFlow<QuestionnaireState> = _uiState.asStateFlow()

    private val _questionProgress = MutableLiveData<Int>()
    val questionProgress: LiveData<Int> get() = _questionProgress

    fun setQuestionProgress(int: Int) {
        _questionProgress.value = int
    }

    fun getQuestionProgress(): Int = _questionProgress.value ?: 0


    private val _spotOfTree = MutableLiveData<Int>()
    val spotOfTree: LiveData<Int> get() = _spotOfTree

    fun setspotOfTre(int: Int) {
        _spotOfTree.value = int
    }

    fun getspotOfTre(): Int = _spotOfTree.value ?: 6


    private val _treeSpecies = MutableLiveData<Int>()
    val treeSpecies: LiveData<Int> get() = _treeSpecies

    fun setTreeSpecies(int: Int) {
        _treeSpecies.value = int
    }

    fun getTreeSpecies(): Int = _treeSpecies.value ?: 14

    private val _placeOfTree = MutableLiveData<Int>()
    val placeOfTree: LiveData<Int> get() = _placeOfTree

    fun setPLaceOfTree(int: Int) {
        _placeOfTree.value = int
    }

    fun getPLaceOfTree(): Int = _placeOfTree.value ?: 5


    init {
        _spotOfTree.value = 6
        _treeSpecies.value = 14
        _placeOfTree.value = 5
    }

    fun setSpotLocation(value: String) {
        _uiState.update { it.copy(spotLocation = value) }
    }

    fun setTreeSpecies(value: String) {
        _uiState.update { it.copy(treeSpecies = value) }
    }

    fun setTreePart(value: String) {
        _uiState.update { it.copy(treePart = value) }
    }

    fun updateLocation(lat: Double, lon: Double) {
        _uiState.update { it.copy(latitude = lat, longitude = lon) }
    }


    fun setLocalImage(uri: Uri) {

        uploadImage(uri)
    }

    private fun uploadImage(uri: Uri) {
        _uiState.update { it.copy(isImageUploading = true, imageUploadError = null) }

        viewModelScope.launch {
            val result = dataRepository.uploadImage(uri)
            result.fold(
                onSuccess = { url ->
                    _uiState.update { it.copy(isImageUploading = false, uploadedImageUrl = url) }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isImageUploading = false,
                            imageUploadError = error.message
                        )
                    }
                }
            )
        }
    }

    fun submitDataToFirebase(activity: Activity) {
        val currentState = _uiState.value
        val imageUrl = currentState.uploadedImageUrl

        if (imageUrl == null) {
            _uiState.update { it.copy(uploadError = activity.getString(R.string.please_wait_for_the_image_to_finish_uploading)) }
            return
        }

        _uiState.update { it.copy(isUploading = true, uploadError = null) }

        viewModelScope.launch {
            val result = dataRepository.uploadFeedbackData(
                spotLocation = currentState.spotLocation,
                treeSpecies = currentState.treeSpecies,
                treePart = currentState.treePart,
                latitude = currentState.latitude,
                longitude = currentState.longitude,
                imageUrl = imageUrl,
            )

            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(isUploading = false, isUploadSuccess = true) }
                },
                onFailure = { error ->
                    _uiState.update { it.copy(isUploading = false, uploadError = error.message) }
                }
            )
        }
    }

    fun clearData() {
        _uiState.value = QuestionnaireState()
    }
}