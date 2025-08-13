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
    @PATCH("${Constants.apiV1}role_select")
    suspend fun selectRole(
        @Header("Authorization") auth: String,
        @Body loginParams: RequestBody): Response<LoginResponse>

    @Headers("Accept: application/json")
    @HTTP(method = "DELETE", path = "users/sign_out", hasBody = true) // use this method because Body can't be send with delete method
    suspend fun logout(@Header("Authorization") auth: String,
                       @Body deviceID: RequestBody): Response<LoginResponse>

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
    @GET("${Constants.apiV1}user/users/details")
    suspend fun userDetail(@Header("Authorization") auth: String): Response<LoginResponse>

    @Headers("Accept: application/json")
    @DELETE("${Constants.apiV1}employer/users/{userId}")
    suspend fun deleteUserAccount(@Header("Authorization") auth: String,
                                  @Path("userId") slug: String): Response<LoginResponse>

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

//    @Headers("Accept: application/json")
//    @Multipart
//    @POST("${Constants.apiV1}jobs/{jobSlug}/create_job_answer")
//    suspend fun applyToJobWithCV(@Header("Authorization") auth: String,
//                                 @Path("jobSlug") slug: String,
//                                 @Part("id") id: RequestBody,
//                                 @Part pdf: MultipartBody.Part?,
//                                 @Part("answer[resume]") resume: RequestBody): Response<LoginResponse>

    @Headers("Accept: application/json")
    @Multipart
    @POST("${Constants.apiV1}jobs/{jobSlug}/create_job_answer")
    @JvmSuppressWildcards
    suspend fun applyToJobWithCV(@Header("Authorization") auth: String,
                                 @Path("jobSlug") slug: String,
                                 @Part pdf: MultipartBody.Part?,
                                 @PartMap params: Map<String, RequestBody>): Response<LoginResponse>

    @Headers("Accept: application/json")
    @POST("${Constants.apiV1}jobs/{jobSlug}/create_job_answer")
    suspend fun applyToJobWithYulysResume(@Header("Authorization") auth: String,
                                          @Path("jobSlug") slug: String,
                                          @Body postBody: RequestBody): Response<LoginResponse>

//    @Headers("Accept: application/json")
//    @Multipart
//    @POST("${Constants.apiV1}jobs/{jobSlug}/create_job_answer")
//    suspend fun applyToJobWithYulysResume(@Header("Authorization") auth: String,
//                                          @Path("jobSlug") slug: String,
//                                          @Part("id") id: RequestBody,
//                                          @Part("answer[resume]") resume: RequestBody): Response<LoginResponse>

    @Headers("Accept: application/json")
    @DELETE("${Constants.apiV1}user/saved_job/{id}")
    suspend fun removeBookMarkJob(@Header("Authorization") auth: String,
                            @Path("id") id: String): Response<SavedJobsModel>

//    @Headers("Accept: application/json")
//    @PUT("${Constants.apiV1}user/users/{userID}")
//    suspend fun editProfile(@Header("Authorization") auth: String,
//                            @Path("userID") id: String,
//                            @Body profileBody: RequestBody): Response<LoginResponse>

    @Headers("Accept: application/json")
    @Multipart
    @PUT("${Constants.apiV1}user/users/{userID}")
    suspend fun editProfile(@Header("Authorization") auth: String,
                            @Path("userID") id: String,
                            @Part("user[email]") email: RequestBody ,
                            @Part("user[first_name]") first_name: RequestBody ,
                            @Part("user[last_name]") last_name: RequestBody ,
                            @Part("user[gender]") gender: RequestBody ,
                            @Part("user[country]") country: RequestBody ,
                            @Part("user[state]") state: RequestBody ,
                            @Part("user[city]") city: RequestBody ,
                            @Part("user[address]") address: RequestBody ,
                            @Part("user[zipcode]") zipcode: RequestBody ,
                            @Part("user[race]") race: RequestBody ,
                            @Part("user[vateran_status]") vateran_status: RequestBody ,
                            @Part("user[disability]") disability: RequestBody ,
                            @Part("user[mobile_code]") mobile_code: RequestBody ,
                            @Part("user[mobile]") mobile: RequestBody ,
                            @Part("user[current_password]") current_password: RequestBody ,
                            @Part("user[password]") password: RequestBody ,
                            @Part("user[password_confirmation]") password_confirmation: RequestBody
    ): Response<LoginResponse>
    @Headers("Accept: application/json")
    @Multipart
    @PUT("${Constants.apiV1}user/users/{userID}")
    suspend fun editProfile(@Header("Authorization") auth: String,
                            @Path("userID") id: String,
                            @Part("user[email]") email: RequestBody ,
                            @Part("user[first_name]") first_name: RequestBody ,
                            @Part("user[last_name]") last_name: RequestBody ,
                            @Part("user[gender]") gender: RequestBody ,
                            @Part("user[country]") country: RequestBody ,
                            @Part("user[state]") state: RequestBody ,
                            @Part("user[city]") city: RequestBody ,
                            @Part("user[address]") address: RequestBody ,
                            @Part("user[zipcode]") zipcode: RequestBody ,
                            @Part("user[race]") race: RequestBody ,
                            @Part("user[vateran_status]") vateran_status: RequestBody ,
                            @Part("user[disability]") disability: RequestBody ,
                            @Part("user[mobile_code]") mobile_code: RequestBody ,
                            @Part("user[mobile]") mobile: RequestBody ,
                            @Part("user[current_password]") current_password: RequestBody ,
                            @Part("user[password]") password: RequestBody ,
                            @Part("user[password_confirmation]") password_confirmation: RequestBody ,
                            @Part pdf: MultipartBody.Part
    ): Response<LoginResponse>

    @Headers("Accept: application/json")
    @Multipart
    @PUT("${Constants.apiV1}user/users/{userID}")
    suspend fun editProfile(@Header("Authorization") auth: String,
                            @Path("userID") id: String,
                            @Part("user[email]") email: RequestBody ,
                            @Part("user[first_name]") first_name: RequestBody ,
                            @Part("user[last_name]") last_name: RequestBody ,
                            @Part("user[gender]") gender: RequestBody ,
                            @Part("user[country]") country: RequestBody ,
                            @Part("user[state]") state: RequestBody ,
                            @Part("user[city]") city: RequestBody ,
                            @Part("user[address]") address: RequestBody ,
                            @Part("user[zipcode]") zipcode: RequestBody ,
                            @Part("user[race]") race: RequestBody ,
                            @Part("user[vateran_status]") vateran_status: RequestBody ,
                            @Part("user[disability]") disability: RequestBody ,
                            @Part("user[mobile_code]") mobile_code: RequestBody ,
                            @Part("user[mobile]") mobile: RequestBody ,
                            @Part("user[current_password]") current_password: RequestBody ,
                            @Part("user[password]") password: RequestBody ,
                            @Part("user[password_confirmation]") password_confirmation: RequestBody ,
                            @Part pdf: MultipartBody.Part,
                            @Part image: MultipartBody.Part
    ): Response<LoginResponse>

    @Headers("Accept: application/json")
    @Multipart
    @PUT("${Constants.apiV1}user/users/{userID}")
    suspend fun editProfile(@Header("Authorization") auth: String,
                            @Path("userID") id: String,
                            @Part("user[first_name]") first_name: RequestBody ,
                            @Part("user[last_name]") last_name: RequestBody ,
                            @Part("user[email]") email: RequestBody ,
                            @Part("user[current_password]") current_password: RequestBody ,
                            @Part("user[password]") password: RequestBody ,
                            @Part("user[password_confirmation]") password_confirmation: RequestBody,
                            @Part image: MultipartBody.Part
    ): Response<LoginResponse>

    @Headers("Accept: application/json")
    @Multipart
    @PUT("${Constants.apiV1}user/users/{userID}")
    suspend fun editProfile(@Header("Authorization") auth: String,
                            @Path("userID") id: String,
                            @Part("user[first_name]") first_name: RequestBody ,
                            @Part("user[last_name]") last_name: RequestBody ,
                            @Part("user[email]") email: RequestBody ,
                            @Part("user[current_password]") current_password: RequestBody ,
                            @Part("user[password]") password: RequestBody ,
                            @Part("user[password_confirmation]") password_confirmation: RequestBody
    ): Response<LoginResponse>

    @Headers("Accept: application/json")
    @POST("${Constants.apiV1}employer/jobs")
    suspend fun postJob(@Header("Authorization") auth: String,
                        @Body postBody: RequestBody): Response<PostJobModel>

    @Headers("Accept: application/json")
    @GET("${Constants.apiV1}employer/jobs")
    suspend fun postedJobs(@Header("Authorization") auth: String, @Query("page") page: Int,  @Query("job_type") job_type: String): Response<PostJobModel>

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
    @GET("${Constants.apiV1}employer/jobs/city")
    suspend fun getCity(@Header("Authorization") auth: String,
                          @Query("country") countryCode: String,
                          @Query("state") stateCode: String): Response<CountryModel>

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
                                 @Body postBody: RequestBody): Response<JobApplicantsResponse>

    @Headers("Accept: application/json")
    @GET("${Constants.apiV1}employer/applied_job/{jobID}")
    suspend fun applicantDetail(@Header("Authorization") auth: String,
                                 @Path("jobID") id: Int): Response<LoginResponse>

    @Headers("Accept: application/json")
    @GET("${Constants.apiV1}user/applied_job")
    suspend fun userApplications(@Header("Authorization") auth: String,
                                 @Query("page") id: Int): Response<ApplicationModel>

    @Headers("Accept: application/json")
    @PATCH("${Constants.apiV1}user/users/{userID}/update_resume")
    suspend fun updateResumeEducation(@Header("Authorization") auth: String,
                                      @Path("userID") userID: Int,
                                      @Body param: RequestBody): Response<LoginResponse>

    @Headers("Accept: application/json")
    @POST("${Constants.apiV1}device_info")
    suspend fun sendFcmToken(@Header("Authorization") auth: String,
                             @Body param: RequestBody): Response<LoginResponse>

    @Headers("Accept: application/json")
    @GET("${Constants.apiV1}user/conversations")
    suspend fun messengerChat(@Header("Authorization") auth: String,
                                 @Query("page") id: Int): Response<MessengerChatModel>

    @Headers("Accept: application/json")
    @POST("${Constants.apiV1}user/conversations")
    suspend fun createConversation(@Header("Authorization") auth: String,
                                   @Body param: RequestBody): Response<CreateConversationResponse>

    @Headers("Accept: application/json")
    @GET("${Constants.apiV1}user/conversations/{conversationId}")
    suspend fun showConversation(@Header("Authorization") auth: String,
                                 @Path("conversationId") conversationId: Int,
                                 @Query("page") page: Int): Response<ConversationModel>

    @Headers("Accept: application/json")
    @Multipart
    @POST("${Constants.apiV1}user/messages")
    suspend fun sendMessage(@Header("Authorization") auth: String,
                            @Part("message[message]") message: RequestBody,
                            @Part("conversation_id") conversation_id: RequestBody): Response<MessageSendModel>

    @Headers("Accept: application/json")
    @Multipart
    @POST("${Constants.apiV1}user/messages")
    suspend fun sendMessageWithPdf(@Header("Authorization") auth: String,
                                   @Part("message[message]") message: RequestBody,
                                   @Part("conversation_id") conversation_id: RequestBody,
                                   @Part pdf: MultipartBody.Part?): Response<MessageSendModel>

    @Headers("Accept: application/json")
    @POST("forgot_password")
    suspend fun forgotpassword(@Body params: RequestBody): Response<ForgotPasswordResponse>

    @Headers("Accept: application/json")
    @GET("${Constants.apiV1}employer/jobs/search_skills")
    suspend fun skillSearch(
        @Header("Authorization") auth: String,
        @Query("query") query: String
    ): Response<SkillsSearch>

    @Headers("Accept: application/json")
    @GET("${Constants.apiV1}user/applied_job/{id}")
    suspend fun userAppliedJob(@Header("Authorization") auth: String,
                                @Path("id") id: Int): Response<ApplicationModel>

    @Headers("Accept: application/json")
    @GET("${Constants.apiV1}jobs/search_industries")
    suspend fun industrySearch(@Header("Authorization") auth: String,
                               @Query("query") query: String): Response<SkillsSearch>

    @Headers("Accept: application/json")
    @PATCH("${Constants.apiV1}user/saved_job/update_user_like_industry")
    suspend fun addLikedIndustries(@Header("Authorization") auth: String,
                           @Body industries: RequestBody): Response<SkillsSearch>

    @Headers("Accept: application/json")
    @GET("${Constants.apiV1}user/saved_job/user_liked_industries")
    suspend fun userLikedIndustries(@Header("Authorization") auth: String): Response<SkillsSearch>

    @Headers("Accept: application/json")
    @GET("${Constants.apiV1}user/saved_job/userlikedIndustriesJobs")
    suspend fun userLikedIndustriesJobs(@Header("Authorization") auth: String,
                                        @Query("page") page: Int,
                                        @Query("industryId") industryId: Int? = null): Response<SearchJobModel>

    @Headers("Accept: application/json")
    @GET("${Constants.apiV1}jobs/{id}")
    suspend fun jobShow(@Header("Authorization") auth: String,
                        @Path("id") id: String): Response<SearchJobModel>

    @Headers("Accept: application/json")
    @GET("${Constants.apiV1}user/meetings")
    suspend fun showMeetings(@Header("Authorization") auth: String,
                             @Query("page") page: Int): Response<MeetingModel>

    @Headers("Accept: application/json")
    @PATCH("${Constants.apiV1}user/applied_job/withdraw_application")
    suspend fun withdrawApplication(@Header("Authorization") auth: String,
                                 @Query("id") id: Int): Response<ApplicationModel>

    @Headers("Accept: application/json")
    @GET("${Constants.apiV1}employer/jobs/{id}")
    suspend fun matchingProfiles(@Header("Authorization") auth: String,
                        @Path("id") id: String, @Query("page") page: Int): Response<UsersResponse>

    @Headers("Accept: application/json")
    @POST("${Constants.apiV1}jobs/report_job")
    suspend fun reportJob(@Header("Authorization") auth: String,
                        @Body postBody: RequestBody): Response<ReportJobResponse>

    @Headers("Accept: application/json")
    @GET("${Constants.apiV1}employer/cards")
    suspend fun getCard(@Header("Authorization") auth: String, @Query("page") page: Int?): Response<CardList>

    @Headers("Accept: application/json")
    @GET("${Constants.apiV1}employer/cards/card_select")
    suspend fun getCardForSelect(@Header("Authorization") auth: String): Response<CardList>

    @Headers("Accept: application/json")
    @DELETE("${Constants.apiV1}employer/cards/{id}")
    suspend fun deleteCard(@Header("Authorization") auth: String,
                           @Path("id") cardId: String): Response<CardList>

    @GET("${Constants.apiV1}employer/cards/boost_job")
    suspend fun boostJob(
        @Header("Authorization") auth: String,
        @Query("date") dateRange: String,
        @Query("card_id") cardId: Int,
        @Query("job_id") jobId: Int
    ): Response<BoostJobList>

    @GET("${Constants.apiV1}employer/cards/boost_status")
    suspend fun boostJobStatus(
        @Header("Authorization") auth: String,
        @Query("status") status: String,
        @Query("job_id") jobId: Int
    ): Response<BoostJobList>

    @GET("${Constants.apiV1}employer/cards/payment_history")
    suspend fun getPaymentHistory(
        @Header("Authorization") auth: String,
        @Query("q") q: String?,
        @Query("page") page: Int
    ): Response<PaymentHistoryList>

    @GET("${Constants.apiV1}employer/is_defaulter")
    suspend fun checkIfUserIsDefaulter(
        @Header("Authorization") auth: String,
    ): Response<UserDefaulter>

    @FormUrlEncoded
    @POST("${Constants.apiV1}employer/cards")
    suspend fun createCard(
        @Header("Authorization") auth: String,
        @Field("payment_method_id") paymentMethodId: String,
        @Field("job_id") jobId: Int?,
        @Field("date") dateRange: String?
    ): Response<CardList>

    @GET("${Constants.apiV1}employer/cards/generate_client_token")
    suspend fun getClientToken(
        @Header("Authorization") auth: String,
    ): Response<ClientTokenResponse>

    @FormUrlEncoded
    @POST("${Constants.apiV1}employer/cards/save_billing_token")
    suspend fun createPaypal(
        @Header("Authorization") auth: String,
        @Field("payment_method_nonce") nonce: String,
        @Field("payer_id") payerId: String,
    ): Response<PaypalList>


    @GET("${Constants.apiV1}employer/cards/refund_request")
    suspend fun refundRequest(
        @Header("Authorization") auth: String,
        @Query("payment_history_id") paymentHistoryId: String,
        @Query("refund_reason") refundReason: String,
    ): Response<RefundPayment>


}