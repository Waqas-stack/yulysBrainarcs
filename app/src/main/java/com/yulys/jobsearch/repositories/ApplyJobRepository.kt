package com.yulys.jobsearch.repositories

import com.yulys.jobsearch.interfaces.ApiInterface
import dagger.hilt.android.scopes.ActivityRetainedScoped
import okhttp3.MultipartBody
import okhttp3.RequestBody
import javax.inject.Inject

@ActivityRetainedScoped
class ApplyJobRepository @Inject constructor(private val apiInterface: ApiInterface) {

//    suspend fun applyToJobWithCV(token: String, slug: String, id: RequestBody, fileUrl: MultipartBody.Part?, updateResume: RequestBody) = apiInterface.applyToJobWithCV(token, slug, id, fileUrl, updateResume)
    suspend fun applyToJobWithCV(token: String, slug: String, fileUrl: MultipartBody.Part?, params: Map<String, RequestBody>) = apiInterface.applyToJobWithCV(token, slug, fileUrl, params)

    suspend fun applyToJobWithYulysResume(token: String, slug: String, request: RequestBody) = apiInterface.applyToJobWithYulysResume(token, slug, request)

}