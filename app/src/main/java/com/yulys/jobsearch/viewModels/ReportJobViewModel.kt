package com.yulys.jobsearch.viewModels

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.yulys.jobsearch.model.apiResponse.ReportJobResponse
import com.yulys.jobsearch.model.apiResponse.ReportJobdata
import com.yulys.jobsearch.model.apiResponse.SkillsSearch
import com.yulys.jobsearch.repositories.ReportJobRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.RequestBody
import javax.inject.Inject

@HiltViewModel
class ReportJobViewModel  @Inject constructor(private val reportJobRepository: ReportJobRepository) : ViewModel() {

    val errorMessage = MutableLiveData<String>()
    val reportJobdata = MutableLiveData<ReportJobResponse>()
    val token = MutableLiveData<String>()
    var job: Job? = null
    val loading = MutableLiveData<Boolean>()

    fun reportJob(token: String, param: RequestBody) {
        job = viewModelScope.launch {
            loading.value = true
            try {
                val response = reportJobRepository.reportJob(token, param)
                withContext(Dispatchers.Main){
                    if (response.isSuccessful){
                        reportJobdata.postValue(response.body())
                        Log.d("View Model Search", response.toString())
                        loading.value = false
                    } else {
                        val gson = Gson()
                        val message = gson.fromJson(response.errorBody()!!.charStream(), ReportJobResponse::class.java)
                        onError(message.message.toString())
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

}