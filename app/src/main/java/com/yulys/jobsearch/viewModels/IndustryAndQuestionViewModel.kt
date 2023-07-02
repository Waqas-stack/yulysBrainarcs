package com.yulys.jobsearch.viewModels

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.yulys.jobsearch.model.apiResponse.IndustryAndQuestion
import com.yulys.jobsearch.model.apiResponse.LoginResponse
import com.yulys.jobsearch.repositories.IndustryAndQuestionRepository
import com.yulys.jobsearch.repositories.LoginRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.*
import okhttp3.RequestBody
import javax.inject.Inject

@HiltViewModel
class IndustryAndQuestionViewModel @Inject constructor(private val industryAndQuestionRepository: IndustryAndQuestionRepository) : ViewModel() {

    val errorMessage = MutableLiveData<String>()
    val industryResponse = MutableLiveData<IndustryAndQuestion>()
    val token = MutableLiveData<String>()
    var job: Job? = null
    val loading = MutableLiveData<Boolean>()

    private val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        onError("Exception handled: ${throwable.localizedMessage}")
    }

    fun industryAndQuestion(token: String) {
        loading.value = true
        job = viewModelScope.launch {
            try {
                val response = industryAndQuestionRepository.industryAndQuestion(token)
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        industryResponse.postValue(response.body())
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