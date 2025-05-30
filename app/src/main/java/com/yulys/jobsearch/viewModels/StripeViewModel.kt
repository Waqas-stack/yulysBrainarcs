package com.yulys.jobsearch.viewModels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yulys.jobsearch.model.apiResponse.Card
import com.yulys.jobsearch.model.apiResponse.CardList
import com.yulys.jobsearch.model.apiResponse.PaymentHistoryList
import com.yulys.jobsearch.repositories.CardRepository
import com.yulys.jobsearch.repositories.StripeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import org.json.JSONObject
import javax.inject.Inject

@HiltViewModel
class StripeViewModel @Inject constructor(private val repository: StripeRepository) : ViewModel() {

    private val _cardResponse = MutableLiveData<CardList>()
    val cardResponse: LiveData<CardList> = _cardResponse
    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage
    val loading = MutableLiveData<Boolean>()

    fun createCard(token: String, paymentMethodId: String, jobId: Int?,  dateRange: String?) {
        loading.value = true
        viewModelScope.launch {
            try {
                val response = repository.createCard(token,paymentMethodId, jobId, dateRange)
                if (response.isSuccessful) {
                    _cardResponse.postValue(response.body())
                    loading.value = false
                } else {
                    val errorBody = response.errorBody()?.string()
                    val message = try {
                        JSONObject(errorBody).getString("message")
                    } catch (e: Exception) {
                        "Unknown error"
                    }
                    _errorMessage.postValue(message)
                    loading.value = false
                }
            } catch (e: Exception) {
                _errorMessage.postValue("Error: ${e.localizedMessage}")
            }
        }
    }
}

