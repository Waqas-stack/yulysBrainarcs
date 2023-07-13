package com.yulys.jobsearch.viewModels

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.yulys.jobsearch.model.apiResponse.JobApplicantsModel
import com.yulys.jobsearch.model.apiResponse.SavedJobsModel
import com.yulys.jobsearch.repositories.BookMarkRepository
import com.yulys.jobsearch.repositories.JobApplicantsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.*
import javax.inject.Inject


@HiltViewModel
class JobApplicantsViewModel @Inject constructor(private val jobApplicantsRepository: JobApplicantsRepository) : ViewModel() {

    val errorMessage = MutableLiveData<String>()
    val jobApplicantResponse = MutableLiveData<JobApplicantsModel>()
    val token = MutableLiveData<String>()
    var job: Job? = null
    val loading = MutableLiveData<Boolean>()

    private val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        onError("Exception handled: ${throwable.localizedMessage}")
    }

    fun getJobApplicants(token: String, jobId: Int, page: Int) {
        loading.value = true
        job = viewModelScope.launch {
            try {
                val response = jobApplicantsRepository.jobApplicants(token, jobId, page)
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        jobApplicantResponse.postValue(response.body())
                        loading.value = false
                    } else {
                        when(response.code()){
                            500 -> onError(response.message().toString())
                            else -> {
                                val gson = Gson()
                                val message = gson.fromJson(response.errorBody()!!.charStream(), SavedJobsModel::class.java)
                                onError(message.message.toString())
                            }
                        }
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