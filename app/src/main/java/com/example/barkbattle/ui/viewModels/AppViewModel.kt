package com.example.barkbattle.ui.viewModels

import android.location.Location
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.barkbattle.repositery.DataRespository
import com.example.barkbattle.utils.extensions.notifyObserver
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class AppViewModel @Inject constructor(
    private val dataRepository: DataRespository,
) : ViewModel() {

    private val _requestSend = MutableLiveData<Boolean>()
    val requestSend: LiveData<Boolean>
        get() = _requestSend

    private val _requestReceivedData = MutableLiveData<String>()
    val requestReceivedData: LiveData<String>
        get() = _requestReceivedData

    fun setRequestSend(boolean: Boolean) {
        _requestSend.value = boolean
    }

    fun getRequestSend(): Boolean {
        return _requestSend.value ?: false
    }

    init {
        _requestSend.value = false
    }

    fun setRequestReceivedData(string: String) {
        _requestReceivedData.value = string
    }

    fun getRequestReceivedData(): String {
        return _requestReceivedData.value ?: ""
    }


    private val _location = MutableLiveData<Location>()
    val location: LiveData<Location>
        get() = _location

    fun notifyLocation() {
        _location.notifyObserver()
    }

    fun setLocation(location: Location) {
        _location.value = location
    }


    private val _locationChange = MutableLiveData<Location>()
    val locationChange: LiveData<Location>
        get() = _locationChange

    fun notifyLocationChange() {
        _locationChange.notifyObserver()
    }


    fun putLanguageCode(string: String) {
        dataRepository.putLanguageCode(string)
    }

    fun getLanguageCode() = dataRepository.getLanguageCode()


    fun putLanguageONBoarding(bool: Boolean) {
        dataRepository.putLanguageONBoarding(bool)
    }

    fun getLanguageONBoarding() = dataRepository.getLanguageONBoarding()


    fun setUserCategory(int: Int) {
        dataRepository.setUserCategory(int)
    }

    fun getUserCategory() = dataRepository.getUserCategory()
}