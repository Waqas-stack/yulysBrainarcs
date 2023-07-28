package com.yulys.jobsearch.viewModels

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.yulys.jobsearch.model.apiResponse.CountryModel
import com.yulys.jobsearch.model.apiResponse.SavedJobsModel
import com.yulys.jobsearch.repositories.BookMarkRepository
import com.yulys.jobsearch.repositories.CountryAndStateRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.*
import javax.inject.Inject


@HiltViewModel
class CountryAndStateViewModel @Inject constructor(private val countryAndStateRepository: CountryAndStateRepository) : ViewModel() {

    val errorMessage = MutableLiveData<String>()
    val countryResponse = MutableLiveData<CountryModel>()
    val statesResponse = MutableLiveData<CountryModel>()
    val cityResponse = MutableLiveData<CountryModel>()
    val token = MutableLiveData<String>()
    var job: Job? = null
    val loading = MutableLiveData<Boolean>()

    fun getCountries(token: String) {
        loading.value = true
        job = viewModelScope.launch {
            try {
                val response = countryAndStateRepository.getCountries(token)
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        countryResponse.postValue(response.body())
                        loading.value = false
                    } else {
                        onError(response.message().toString())
                    }
                }
            }catch (e: Exception){
                onError("Exception handled: ${e.message}")
            }
        }

    }

    fun getStates(token: String, countryCode: String) {
        loading.value = true
        job = viewModelScope.launch {
            try {
                val response = countryAndStateRepository.getStates(token, countryCode)
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        statesResponse.postValue(response.body())
                        loading.value = false
                    } else {
                        onError(response.message().toString())
                    }
                }
            }catch (e: Exception){
                onError("Exception handled: ${e.message}")
            }
        }

    }

    fun getCity(token: String, countryCode: String, stateCode: String) {
        loading.value = true
        job = viewModelScope.launch {
            try {
                val response = countryAndStateRepository.getCity(token, countryCode, stateCode)
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        cityResponse.postValue(response.body())
                        loading.value = false
                    } else {
                        onError(response.message().toString())
                    }
                }
            }catch (e: Exception){
                onError("Exception handled: ${e.message}")
            }
        }

    }

    private fun onError(message: String) {
        errorMessage.value = message
        loading.value = false
    }

    override fun onCleared() {
        super.onCleared()
        job?.cancel()
    }

}