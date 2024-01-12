package com.yulys.jobsearch.viewModels

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yulys.jobsearch.model.apiResponse.ApplicationModel
import com.yulys.jobsearch.model.apiResponse.JobApplicantsModel
import com.yulys.jobsearch.model.apiResponse.JobApplicantsResponse
import com.yulys.jobsearch.model.apiResponse.LoginResponse
import com.yulys.jobsearch.repositories.ApplicantsStatusRepository
import com.yulys.jobsearch.repositories.ProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.RequestBody
import javax.inject.Inject

@HiltViewModel
class ApplicantStatusViewModel @Inject constructor(private val applicantsStatusRepository: ApplicantsStatusRepository) : ViewModel() {

    val errorMessage = MutableLiveData<String>()
    val applicantResponse = MutableLiveData<JobApplicantsResponse>()
    val applicantDetailResponse = MutableLiveData<LoginResponse>()
    val userApplicationResponse = MutableLiveData<ApplicationModel>()
    var job: Job? = null
    val loading = MutableLiveData<Boolean>()

    fun applicantStatus(token: String, jobID: Int, queryParam: RequestBody) {
        loading.value = true
        job = viewModelScope.launch {
            try {
                val response = applicantsStatusRepository.applicantStatus(token, jobID, queryParam)
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        applicantResponse.postValue(response.body())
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

    fun applicantDetail(token: String, jobID: Int) {
        loading.value = true
        job = viewModelScope.launch {
            try {
                val response = applicantsStatusRepository.applicantDetail(token, jobID)
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        applicantDetailResponse.postValue(response.body())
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

    fun userApplications(token: String, page: Int) {
        loading.value = true
        job = viewModelScope.launch {
            try {
                val response = applicantsStatusRepository.userApplications(token, page)
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        userApplicationResponse.postValue(response.body())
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

    fun userAppliedJob(token: String, id: Int) {
        loading.value = true
        job = viewModelScope.launch {
            try {
                val response = applicantsStatusRepository.userAppliedJob(token, id)
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        userApplicationResponse.postValue(response.body())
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