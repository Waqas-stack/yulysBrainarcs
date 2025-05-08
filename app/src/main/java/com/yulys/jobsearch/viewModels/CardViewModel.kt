package com.yulys.jobsearch.viewModels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yulys.jobsearch.model.apiResponse.Card
import com.yulys.jobsearch.repositories.CardRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CardViewModel @Inject constructor(private val cardRepository: CardRepository) : ViewModel() {

    private val _cards = MutableLiveData<List<Card>>()
    val cards: LiveData<List<Card>> get() = _cards

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> get() = _error

    fun getCards(token: String) {
        viewModelScope.launch {
            try {
                val response = cardRepository.getCards(token)
                if (response.isSuccessful && response.body() != null) {
                    _cards.postValue(response.body())
                } else {
                    _error.postValue("Error fetching cards")
                }
            } catch (e: Exception) {
                _error.postValue("Exception: ${e.message}")
            }
        }
    }
}
