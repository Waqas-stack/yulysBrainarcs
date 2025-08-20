package com.yulys.jobsearch.viewModels

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yulys.jobsearch.model.apiResponse.BoostJobList
import com.yulys.jobsearch.model.apiResponse.Card
import com.yulys.jobsearch.model.apiResponse.CardList
import com.yulys.jobsearch.repositories.BoostJobRepository
import com.yulys.jobsearch.repositories.CardRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import org.json.JSONObject
import javax.inject.Inject

@HiltViewModel
class BoostJobViewModel @Inject constructor(
    private val repository: BoostJobRepository
) : ViewModel() {
    private val boostJobs = MutableLiveData<BoostJobList?>()
    val boostJobsResponse: LiveData<BoostJobList?> = boostJobs
    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    fun boostJob(auth: String, dateRange: String, cardId: Int, jobId: Int) {
        viewModelScope.launch {
            try {
                val response = repository.boostJob(auth, dateRange, cardId, jobId)
                if (response.isSuccessful) {
                    boostJobs.postValue(response.body())
                } else {
                    val errorBody = response.errorBody()?.string()
                    val message = try {
                        JSONObject(errorBody).getString("message")
                    } catch (e: Exception) {
                        "Unknown error"
                    }
                    _errorMessage.postValue(message)
                }
            } catch (e: Exception) {
                _errorMessage.postValue("Error: ${e.localizedMessage}")
            }
        }
    }

    fun boostJobStatus(auth: String, status: String, jobId: Int) {
        viewModelScope.launch {
            try {
                val response = repository.boostJobStatus(auth, status, jobId)
                if (response.isSuccessful) {
                    boostJobs.postValue(response.body())
                } else {
                    val errorBody = response.errorBody()?.string()
                    val statusCode = response.code()
                    val message = try {
                        JSONObject(errorBody).getString("message")
                    } catch (e: Exception) {
//                        "Unknown error"
                        "you can't close your boost job.Kindly check your card's issue"
                    }
                    Log.d("BoostJobStatus", "Error response: $errorBody")
                    Log.d("BoostJobStatus", "Error response statusCode: $statusCode")

                    _errorMessage.postValue(message)
                }
            } catch (e: Exception) {
                _errorMessage.postValue("Error: ${e.localizedMessage}")
            }
        }
    }

    fun clearBoostResponse() {
        boostJobs.value = null
    }

    fun clearErrorMessage() {
        _errorMessage.value = null
    }
}
