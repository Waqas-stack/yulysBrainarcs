package com.yulys.jobsearch.viewModels

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yulys.jobsearch.model.apiResponse.LoginResponse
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

//    fun editProfile(token: String, userID: String, queryParam: MultipartBody.Part) {
    fun editProfile(token: String, userID: String,email: RequestBody,
                    first_name: RequestBody, last_name: RequestBody, gender: RequestBody,
                    country: RequestBody, state: RequestBody, city: RequestBody, address: RequestBody,
                    zipcode: RequestBody, race: RequestBody, vateran_status: RequestBody, disability: RequestBody,
                    mobile_code: RequestBody, mobile: RequestBody, current_password: RequestBody, password: RequestBody,
                    password_confirmation: RequestBody,
                    document_url: MultipartBody.Part?, fileUrl: MultipartBody.Part?) {
        loading.value = true
        job = viewModelScope.launch {
            try {
//                val response = profileRepository.editProfile23(token, userID, queryParam)
                val response = if (fileUrl != null && document_url != null){
                    profileRepository.editProfile(token, userID, email, first_name,
                        last_name, gender, country, state, city, address, zipcode, race, vateran_status, disability, mobile_code,
                        mobile, current_password, password, password_confirmation, document_url, fileUrl)
                }else if (fileUrl == null && document_url != null){
                    profileRepository.editProfile(token, userID, email, first_name,
                        last_name, gender, country, state, city, address, zipcode, race, vateran_status, disability, mobile_code,
                        mobile, current_password, password, password_confirmation, document_url)
                }else if (fileUrl != null && document_url == null){
                    profileRepository.editProfile2(token, userID, email, first_name,
                        last_name, gender, country, state, city, address, zipcode, race, vateran_status, disability, mobile_code,
                        mobile, current_password, password, password_confirmation, fileUrl)
                }else {
                    profileRepository.editProfile(token, userID, email, first_name,
                        last_name, gender, country, state, city, address, zipcode, race, vateran_status, disability, mobile_code,
                        mobile, current_password, password, password_confirmation)
                }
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

    fun editProfile(token: String, userID: String,email: RequestBody,
                    first_name: RequestBody, last_name: RequestBody,
                    current_password: RequestBody, password: RequestBody,
                    password_confirmation: RequestBody, file_url: MultipartBody.Part?) {
        loading.value = true
        job = viewModelScope.launch {
            try {
                val response = if (file_url != null){
                    profileRepository.editProfile(token, userID, email, first_name, last_name, current_password, password, password_confirmation, file_url)
                }else {
                    profileRepository.editProfile(token, userID, email, first_name, last_name, current_password, password, password_confirmation)
                }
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