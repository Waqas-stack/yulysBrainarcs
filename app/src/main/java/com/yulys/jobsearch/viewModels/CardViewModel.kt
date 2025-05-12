package com.yulys.jobsearch.viewModels

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yulys.jobsearch.model.apiResponse.Card
import com.yulys.jobsearch.model.apiResponse.CardList
import com.yulys.jobsearch.repositories.CardRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CardViewModel @Inject constructor(
    private val cardRepository: CardRepository
) : ViewModel() {

    val errorMessage = MutableLiveData<String>()
    val card = MutableLiveData<CardList>()
    val deleteResult = MutableLiveData<CardList>()

    fun fetchCard(token: String) {
        viewModelScope.launch {
            try {
                val response = cardRepository.getCard(token)
                if (response.isSuccessful) {
                    card.postValue(response.body())
                } else {
                    errorMessage.value = "Error: ${response.code()} ${response.message()}"
//                    errors.value = "Error: ${response.code()} ${response.message()}"
                }
            } catch (e: Exception) {
                errorMessage.value = "Exception: ${e.message}"
            }
        }
    }

    fun deleteCard(token: String, cardId: String) {
        viewModelScope.launch {
            try {
                val response = cardRepository.deleteCard(token, cardId)
                if (response.isSuccessful) {
                    deleteResult.postValue(response.body())
                } else {
                    errorMessage.value = "Delete failed: ${response.code()} ${response.message()}"
                }
            } catch (e: Exception) {
                errorMessage.value = "Exception: ${e.message}"
            }
        }
    }


}
