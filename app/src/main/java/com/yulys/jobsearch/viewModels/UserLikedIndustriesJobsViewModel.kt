package com.yulys.jobsearch.viewModels

import android.util.Log
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.yulys.jobsearch.model.apiResponse.Pagination
import com.yulys.jobsearch.model.apiResponse.SearchJobModel
import com.yulys.jobsearch.model.apiResponse.SkillsSearch
import com.yulys.jobsearch.repositories.IndustrySearchRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class UserLikedIndustriesJobsViewModel @Inject constructor(private val industrySearchRepository: IndustrySearchRepository): ViewModel() {
    val errorMessage = MutableLiveData<String>()
    val searchResponse = MutableLiveData<SearchJobModel>()
    val token = MutableLiveData<String>()
    var job: Job? = null
    val loading = MutableLiveData<Boolean>()

    fun userLikedIndustriesJobs(token: String, page: Int, industryID: Int?) {
        loading.value = true
        job = viewModelScope.launch {
            try {
                val response = industrySearchRepository.userLikedIndustriesJobs(token, page, industryID)
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        searchResponse.postValue(response.body())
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

    fun jobShow(token: String, id: String) {
        loading.value = true
        job = viewModelScope.launch {
            try {
                val response = industrySearchRepository.jobShow(token, id)
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        searchResponse.postValue(response.body())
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
    fun resetdata(owner: LifecycleOwner){
        errorMessage.removeObservers(owner)
        searchResponse.removeObservers(owner)
        searchResponse.postValue(SearchJobModel("",0, Pagination(),ArrayList()))
        loading.removeObservers(owner)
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