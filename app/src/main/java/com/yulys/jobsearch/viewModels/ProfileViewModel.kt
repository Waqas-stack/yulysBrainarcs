package com.yulys.jobsearch.viewModels

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yulys.jobsearch.model.apiResponse.LoginResponse
import com.yulys.jobsearch.model.apiResponse.PostJobModel
import com.yulys.jobsearch.repositories.PostJobRepository
import com.yulys.jobsearch.repositories.ProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MultipartBody
import okhttp3.RequestBody
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(private val profileRepository: ProfileRepository) : ViewModel() {

    val errorMessage = MutableLiveData<String>()
    val editProfileResponse = MutableLiveData<LoginResponse>()
    var job: Job? = null
    val loading = MutableLiveData<Boolean>()

//    fun editProfile(token: String, userID: String, queryParam: RequestBody, pdf: MultipartBody.Part) {
    fun editProfile(token: String, userID: String, queryParam: RequestBody) {
        loading.value = true
        job = viewModelScope.launch {
            try {
//                val response = profileRepository.editProfile(token, userID, queryParam, pdf)
                val response = profileRepository.editProfile(token, userID, queryParam)
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        editProfileResponse.postValue(response.body())
                        loading.value = false
                    } else {
                        onError(response.message())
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