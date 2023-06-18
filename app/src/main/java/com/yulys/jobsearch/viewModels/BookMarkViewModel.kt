package com.yulys.jobsearch.viewModels

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.yulys.jobsearch.model.apiResponse.LoginResponse
import com.yulys.jobsearch.model.apiResponse.SavedJobsModel
import com.yulys.jobsearch.repositories.BookMarkRepository
import com.yulys.jobsearch.repositories.LoginRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.*
import okhttp3.RequestBody
import javax.inject.Inject

@HiltViewModel
class BookMarkViewModel @Inject constructor(private val bookMarkRepository: BookMarkRepository) : ViewModel() {

    val errorMessage = MutableLiveData<String>()
    val bookMarkResponse = MutableLiveData<SavedJobsModel>()
    val token = MutableLiveData<String>()
    var job: Job? = null
    val loading = MutableLiveData<Boolean>()

    private val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        onError("Exception handled: ${throwable.localizedMessage}")
    }

    fun bookMark(token: String, slug: String) {
        loading.value = true
        job = viewModelScope.launch {
            try {
                val response = bookMarkRepository.bookMark(token, slug)
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        bookMarkResponse.postValue(response.body())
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

    fun removeBookMark(token: String, id: String) {
        loading.value = true
        job = viewModelScope.launch {
            try {
                val response = bookMarkRepository.removeBookMark(token, id)
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        bookMarkResponse.postValue(response.body())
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