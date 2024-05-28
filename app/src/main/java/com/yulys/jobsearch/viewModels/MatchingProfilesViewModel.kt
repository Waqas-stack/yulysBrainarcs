package com.yulys.jobsearch.viewModels

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yulys.jobsearch.model.apiResponse.UsersResponse
import com.yulys.jobsearch.repositories.MatchingProfilesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class MatchingProfilesViewModel @Inject constructor(private val matchingProfilesRepository:
                                                    MatchingProfilesRepository) : ViewModel(){
    val errorMessage = MutableLiveData<String>()
    val usersResponse = MutableLiveData<UsersResponse>()
    var job: Job? = null
    val loading = MutableLiveData<Boolean>()

    fun matchingProfiles(token: String, id: String, page: Int) {
        loading.value = true
        job = viewModelScope.launch {
            try {
                val response = matchingProfilesRepository.matchingProfiles(token, id, page)
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        usersResponse.postValue(response.body())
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