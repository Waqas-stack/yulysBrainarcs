package com.yulys.jobsearch.viewModels

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yulys.jobsearch.model.apiResponse.ApplicationModel
import com.yulys.jobsearch.repositories.ApplicantsStatusRepository
import com.yulys.jobsearch.repositories.UserWithdrawApplicationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class UserWithdrawApplicationViewModel @Inject constructor(private val userWithdrawApplicationRepository: UserWithdrawApplicationRepository) : ViewModel() {

    val errorMessage = MutableLiveData<String>()
    val userApplicationStatusResponse = MutableLiveData<ApplicationModel>()
    var job: Job? = null
    val loading = MutableLiveData<Boolean>()

    fun withdrawApplication(token: String, id: Int) {
        loading.value = true
        job = viewModelScope.launch {
            try {
                val response = userWithdrawApplicationRepository.withdrawApplication(token, id)
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        userApplicationStatusResponse.postValue(response.body())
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