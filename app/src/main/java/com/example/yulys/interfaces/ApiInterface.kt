package com.example.yulys.interfaces

import com.example.yulys.model.apiParams.SignUpParams
import com.example.yulys.model.apiResponse.LoginResponse
import com.example.yulys.model.apiResponse.SignUpResponse
import okhttp3.RequestBody
import org.json.JSONObject
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST

interface ApiInterface {

    @Headers("Accept: application/json")
    @POST("users")
    suspend fun signUp(@Body signUpParams: SignUpParams): Response<SignUpResponse>

    @Headers("Accept: application/json")
    @POST("users/sign_in")
    suspend fun login(@Body loginParams: RequestBody): Response<LoginResponse>
}