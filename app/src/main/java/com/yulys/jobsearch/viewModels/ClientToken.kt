package com.yulys.jobsearch.viewModels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yulys.jobsearch.model.apiResponse.ClientTokenResponse
import com.yulys.jobsearch.repositories.ClientToken
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import org.json.JSONObject
import javax.inject.Inject

@HiltViewModel
class ClientToken @Inject constructor(
    private val repo: ClientToken
) : ViewModel() {

    private val _clientToken = MutableLiveData<ClientTokenResponse>()
    val paypalToken: LiveData<ClientTokenResponse> = _clientToken
    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage
    val loading = MutableLiveData<Boolean>()

    fun getClientToken(auth: String) {
        loading.value = true
        viewModelScope.launch {
            try {
                val response = repo.getClientToken(auth)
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
