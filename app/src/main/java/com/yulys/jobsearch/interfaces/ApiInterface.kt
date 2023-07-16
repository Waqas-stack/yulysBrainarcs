package com.yulys.jobsearch.interfaces

import com.yulys.jobsearch.model.apiParams.SignUpParams
import com.yulys.jobsearch.model.apiResponse.*
import com.yulys.jobsearch.utils.Constants
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

interface ApiInterface {

    @Headers("Accept: application/json")
    @POST("users")
    suspend fun signUp(@Body signUpParams: SignUpParams): Response<SignUpResponse>

    @Headers("Accept: application/json")
    @POST("users/sign_in")
    suspend fun login(@Body loginParams: RequestBody): Response<LoginResponse>

    @Headers("Accept: application/json")
    @DELETE("users/sign_out")
    suspend fun logout(@Header("Authorization") auth: String): Response<LoginResponse>

    @Headers("Accept: application/json")
    @POST("${Constants.apiV1}user/verify_otp")
    suspend fun verifyOtp(@Header("Authorization") auth: String,
                          @Body otpParam: RequestBody): Response<LoginResponse>

    @Headers("Accept: application/json")
    @GET("${Constants.apiV1}user/resend_otp")
    suspend fun resendOtp(@Header("Authorization") auth: String): Response<LoginResponse>

    @Headers("Accept: application/json")
    @POST("social")
    suspend fun socialLogin(@Body socialParam: RequestBody): Response<LoginResponse>

    @Headers("Accept: application/json")
    @GET("${Constants.apiV1}jobs")
    suspend fun search(@Header("Authorization") auth: String,
                       @QueryMap paramsMap: Map<String, String>): Response<SearchJobModel>

    @Headers("Accept: application/json")
    @GET("${Constants.apiV1}user/saved_job")
    suspend fun savedJobs(@Header("Authorization") auth: String, @Query("page") page: Int): Response<SavedJobsModel>

    @Headers("Accept: application/json")
    @GET("${Constants.apiV1}user/saved_job/{slug}/create_save_job")
    suspend fun bookMarkJob(@Header("Authorization") auth: String,
                            @Path("slug") slug: String): Response<SavedJobsModel>

    @Headers("Accept: application/json")
    @DELETE("${Constants.apiV1}user/saved_job/{id}")
    suspend fun removeBookMarkJob(@Header("Authorization") auth: String,
                            @Path("id") id: String): Response<SavedJobsModel>

    @Headers("Accept: application/json")
    @PUT("${Constants.apiV1}user/users/{userID}")
    suspend fun editProfile(@Header("Authorization") auth: String,
                            @Path("userID") id: String,
                            @Body profileBody: RequestBody): Response<LoginResponse>

//    @Headers("Accept: application/json")
//    @Multipart
//    @PUT("${Constants.apiV1}user/users/{userID}")
//    suspend fun editProfile(@Header("Authorization") auth: String,
//                            @Path("userID") id: String,
//                            @Part("profileBody") profileBody: RequestBody,
//                            @Part pdf: MultipartBody.Part): Response<LoginResponse>

    @Headers("Accept: application/json")
    @POST("${Constants.apiV1}employer/jobs")
    suspend fun postJob(@Header("Authorization") auth: String,
                        @Body postBody: RequestBody): Response<PostJobModel>

    @Headers("Accept: application/json")
    @GET("${Constants.apiV1}employer/jobs")
    suspend fun postedJobs(@Header("Authorization") auth: String, @Query("page") page: Int): Response<PostJobModel>

    @Headers("Accept: application/json")
    @PATCH("${Constants.apiV1}employer/jobs/{slug}")
    suspend fun updateJob(@Header("Authorization") auth: String,
                          @Body postBody: RequestBody,
                          @Path("slug") id: String): Response<PostJobModel>

    @Headers("Accept: application/json")
    @DELETE("${Constants.apiV1}employer/jobs/{slug}")
    suspend fun deletePostedJobs(@Header("Authorization") auth: String,
                                 @Path("slug") id: String): Response<PostJobModel>

    @Headers("Accept: application/json")
    @GET("${Constants.apiV1}employer/jobs/country")
    suspend fun getCountries(@Header("Authorization") auth: String): Response<CountryModel>

    @Headers("Accept: application/json")
    @GET("${Constants.apiV1}employer/jobs/state")
    suspend fun getStates(@Header("Authorization") auth: String,
                          @Query("country") countryCode: String): Response<CountryModel>

    @Headers("Accept: application/json")
    @GET("${Constants.apiV1}employer/jobs/questions_industries")
    suspend fun industryAndQuestion(@Header("Authorization") auth: String): Response<IndustryAndQuestion>

    @Headers("Accept: application/json")
    @GET("${Constants.apiV1}employer/applied_job/{jobID}/user_applied_job")
    suspend fun jobApplicants(@Header("Authorization") auth: String,
                              @Path("jobID") id: Int,
                              @Query("page") page: Int): Response<JobApplicantsModel>

    @Headers("Accept: application/json")
    @PATCH("${Constants.apiV1}employer/applied_job/{jobID}")
    suspend fun applicantsStatus(@Header("Authorization") auth: String,
                                 @Path("jobID") id: Int,
                                 @Body postBody: RequestBody): Response<JobApplicantsModel>
}