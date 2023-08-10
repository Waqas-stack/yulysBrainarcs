package com.yulys.jobsearch.repositories

import com.yulys.jobsearch.interfaces.ApiInterface
import dagger.hilt.android.scopes.ActivityRetainedScoped
import okhttp3.RequestBody
import javax.inject.Inject

@ActivityRetainedScoped
class SearchRepository @Inject constructor(private val apiInterface: ApiInterface) {

    suspend fun search(token: String, queryMap: Map<String, String>) = apiInterface.search(token, queryMap)
}