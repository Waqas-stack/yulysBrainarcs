package com.yulys.jobsearch.repositories

import com.yulys.jobsearch.interfaces.ApiInterface
import dagger.hilt.android.scopes.ActivityRetainedScoped
import javax.inject.Inject

@ActivityRetainedScoped
class IndustryAndQuestionRepository @Inject constructor(private val apiInterface: ApiInterface) {

    suspend fun industryAndQuestion(token: String) = apiInterface.industryAndQuestion(token)
}