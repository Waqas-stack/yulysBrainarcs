package com.yulys.jobsearch.viewModels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yulys.jobsearch.model.apiResponse.ClientTokenResponse
import com.yulys.jobsearch.model.apiResponse.PaypalList
import com.yulys.jobsearch.repositories.PaypalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import org.json.JSONObject
import javax.inject.Inject

@HiltViewModel
class PaypalViewModel @Inject constructor(
    private val repo: PaypalRepository
) : ViewModel() {

    private val _clientToken = MutableLiveData<PaypalList>()
    val paypalCreate: LiveData<PaypalList> = _clientToken
    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage
    val loading = MutableLiveData<Boolean>()

    fun createPaypal(auth: String, nonce: String, payerId: String) {
        loading.value = true
        viewModelScope.launch {
            try {
                val response = repo.createPaypal(auth, nonce, payerId)
                if (response.isSuccessful) {
                    _clientToken.postValue(response.body())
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
