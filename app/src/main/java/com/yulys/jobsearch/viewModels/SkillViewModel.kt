package com.yulys.jobsearch.viewModels

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.yulys.jobsearch.model.apiResponse.ForgotPasswordResponse
import com.yulys.jobsearch.model.apiResponse.SkillsSearch
import com.yulys.jobsearch.repositories.SkillRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.RequestBody
import javax.inject.Inject

@HiltViewModel
class SkillViewModel @Inject constructor(private val skillRepository: SkillRepository): ViewModel(){
    val errorMessage = MutableLiveData<String>()
    val skillsResponse = MutableLiveData<SkillsSearch>()
    val token = MutableLiveData<String>()
    var job: Job? = null
    val loading = MutableLiveData<Boolean>()

    fun skillSearch(token: String, param: String) {
        job = viewModelScope.launch {
            loading.value = true
            try {
                val response = skillRepository.skillSearch(token, param)
                withContext(Dispatchers.Main){
                    if (response.isSuccessful){
                        val skillsSearch = response.body()
                        if (skillsSearch?.status == 200) {
                            skillsResponse.postValue(response.body())
                            Log.d("View Model Search", skillsSearch.toString())
                        }
                        loading.value = false
                    } else {
                        val gson = Gson()
                        val message = gson.fromJson(response.errorBody()!!.charStream(), SkillsSearch::class.java)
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

    override fun onCleared() {
        super.onCleared()
        job?.cancel()
    }
}