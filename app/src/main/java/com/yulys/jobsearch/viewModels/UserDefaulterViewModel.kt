package com.yulys.jobsearch.viewModels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yulys.jobsearch.model.apiResponse.PaymentHistory
import com.yulys.jobsearch.model.apiResponse.PaymentHistoryList
import com.yulys.jobsearch.model.apiResponse.UserDefaulter
import com.yulys.jobsearch.repositories.PaymentHistoryRepository
import com.yulys.jobsearch.repositories.UserDefaulterRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import org.json.JSONObject
import javax.inject.Inject

@HiltViewModel
class UserDefaulterViewModel @Inject constructor(
    private val repository: UserDefaulterRepository
) : ViewModel() {
    private val _userDeaulter= MutableLiveData<UserDefaulter>()
    val userDeaulter: LiveData<UserDefaulter> = _userDeaulter
    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage
    val loading = MutableLiveData<Boolean>()

    fun checkIfUserIsDefaulter(auth: String) {
        loading.value = true
        viewModelScope.launch {
            try {
                val response = repository.checkIfUserIsDefaulter(auth)
                if (response.isSuccessful) {
                    _userDeaulter.postValue(response.body())
                    loading.value = false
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

}
