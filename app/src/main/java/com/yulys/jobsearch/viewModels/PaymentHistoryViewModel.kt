package com.yulys.jobsearch.viewModels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yulys.jobsearch.model.apiResponse.PaymentHistory
import com.yulys.jobsearch.model.apiResponse.PaymentHistoryList
import com.yulys.jobsearch.repositories.PaymentHistoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import org.json.JSONObject
import javax.inject.Inject

@HiltViewModel
class PaymentHistoryViewModel @Inject constructor(
    private val repository: PaymentHistoryRepository
) : ViewModel() {
    private val _paymentHistory = MutableLiveData<PaymentHistoryList>()
    val paymentHistory: LiveData<PaymentHistoryList> = _paymentHistory
    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage
    val loading = MutableLiveData<Boolean>()

    fun getPaymentHistory(auth: String, q: String?, page: Int) {
        loading.value = true
        viewModelScope.launch {
            try {
                val response = repository.getPaymentHistory(auth, q, page)
                if (response.isSuccessful) {
                    _paymentHistory.postValue(response.body())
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
