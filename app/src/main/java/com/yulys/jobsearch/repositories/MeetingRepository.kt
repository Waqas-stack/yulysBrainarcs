package com.yulys.jobsearch.repositories

import com.yulys.jobsearch.interfaces.ApiInterface
import dagger.hilt.android.scopes.ActivityRetainedScoped
import javax.inject.Inject

@ActivityRetainedScoped
class MeetingRepository @Inject constructor(private val apiInterface: ApiInterface) {

    suspend fun showMeeting(token: String, page: Int) = apiInterface.showMeetings(token, page)
}