package com.yulys.jobsearch.repositories

import com.yulys.jobsearch.interfaces.ApiInterface
import dagger.hilt.android.scopes.ActivityRetainedScoped
import okhttp3.MultipartBody
import okhttp3.RequestBody
import javax.inject.Inject

@ActivityRetainedScoped
class ProfileRepository @Inject constructor(private val apiInterface: ApiInterface) {

//    suspend fun editProfile(token: String, userID: String, queryMap: RequestBody,
//                            pdf: MultipartBody.Part) = apiInterface.editProfile(token, userID, queryMap, pdf)

    suspend fun editProfile(token: String, userID: String, queryMap: RequestBody) = apiInterface.editProfile(token, userID, queryMap)
}