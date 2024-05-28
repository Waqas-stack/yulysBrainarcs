package com.yulys.jobsearch.repositories

import com.yulys.jobsearch.interfaces.ApiInterface
import dagger.hilt.android.scopes.ActivityRetainedScoped
import javax.inject.Inject

@ActivityRetainedScoped
class MatchingProfilesRepository @Inject constructor(private val apiInterface: ApiInterface){

    suspend fun matchingProfiles(token: String,id: String, page: Int) = apiInterface.matchingProfiles(token, id, page)
}