package com.yulys.jobsearch.repositories

import com.yulys.jobsearch.interfaces.ApiInterface
import dagger.hilt.android.scopes.ActivityRetainedScoped
import okhttp3.RequestBody
import javax.inject.Inject

@ActivityRetainedScoped
class BookMarkRepository @Inject constructor(private val apiInterface: ApiInterface) {

    suspend fun bookMark(token: String, slug: String) = apiInterface.bookMarkJob(token, slug)

    suspend fun removeBookMark(token: String, id: String) = apiInterface.removeBookMarkJob(token, id)
}