package com.yulys.jobsearch.viewModels

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yulys.jobsearch.model.apiResponse.MeetingModel
import com.yulys.jobsearch.repositories.MeetingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class MeetingViewModel @Inject constructor(private val meetingRepository: MeetingRepository) : ViewModel() {

    val errorMessage = MutableLiveData<String>()
    val meetingResponse = MutableLiveData<MeetingModel>()
    var job: Job? = null
    val loading = MutableLiveData<Boolean>()

    fun showMeetings(token: String, page: Int) {
        loading.value = true
        job = viewModelScope.launch {
            try {
                val response = meetingRepository.showMeeting(token, page)
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        meetingResponse.postValue(response.body())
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