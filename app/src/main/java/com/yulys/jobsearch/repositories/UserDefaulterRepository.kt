package com.yulys.jobsearch.repositories

import com.yulys.jobsearch.interfaces.ApiInterface
import com.yulys.jobsearch.model.apiResponse.CardList
import com.yulys.jobsearch.model.apiResponse.UserDefaulter
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.scopes.ActivityRetainedScoped
import okhttp3.RequestBody
import retrofit2.Response
import javax.inject.Inject

class UserDefaulterRepository @Inject constructor(private val apiInterface: ApiInterface) {

    suspend fun checkIfUserIsDefaulter(token: String) = apiInterface.checkIfUserIsDefaulter(token)

}
