package com.yulys.jobsearch.repositories

import com.yulys.jobsearch.interfaces.ApiInterface
import com.yulys.jobsearch.model.apiResponse.CardList
import dagger.hilt.android.scopes.ActivityRetainedScoped
import retrofit2.Response
import javax.inject.Inject

class CardRepository @Inject constructor(private val apiInterface: ApiInterface) {

    suspend fun getCard(token: String, page: Int?): Response<CardList> {
        return apiInterface.getCard(token, page)
    }
    suspend fun deleteCard(token: String, cardId: String): Response<CardList> {
        return apiInterface.deleteCard(token, cardId)
    }
    suspend fun getCardForSelect(token: String): Response<CardList> {
        return apiInterface.getCardForSelect(token)
    }


}
