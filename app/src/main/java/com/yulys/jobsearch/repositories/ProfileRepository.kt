package com.yulys.jobsearch.repositories

import com.yulys.jobsearch.interfaces.ApiInterface
import dagger.hilt.android.scopes.ActivityRetainedScoped
import okhttp3.MultipartBody
import okhttp3.RequestBody
import javax.inject.Inject

@ActivityRetainedScoped
class ProfileRepository @Inject constructor(private val apiInterface: ApiInterface) {

    suspend fun editProfile(token: String, userID: String, email: RequestBody ,
                            first_name: RequestBody, last_name: RequestBody, gender: RequestBody,
                            country: RequestBody, state: RequestBody, city: RequestBody, address: RequestBody,
                            zipcode: RequestBody, race: RequestBody, vateran_status: RequestBody, disability: RequestBody,
                            mobile_code: RequestBody, mobile: RequestBody, current_password: RequestBody, password: RequestBody,
                            password_confirmation: RequestBody,
                            document_url: MultipartBody.Part) = apiInterface.editProfile(token, userID, email, first_name,
        last_name, gender, country, state, city, address, zipcode, race, vateran_status, disability, mobile_code,
        mobile, current_password, password, password_confirmation, document_url)
    suspend fun editProfile(token: String, userID: String, email: RequestBody ,
                            first_name: RequestBody, last_name: RequestBody, gender: RequestBody,
                            country: RequestBody, state: RequestBody, city: RequestBody, address: RequestBody,
                            zipcode: RequestBody, race: RequestBody, vateran_status: RequestBody, disability: RequestBody,
                            mobile_code: RequestBody, mobile: RequestBody, current_password: RequestBody, password: RequestBody,
                            password_confirmation: RequestBody, document_url: MultipartBody.Part,
                            fileUrl: MultipartBody.Part) = apiInterface.editProfile(token, userID, email, first_name,
        last_name, gender, country, state, city, address, zipcode, race, vateran_status, disability, mobile_code,
        mobile, current_password, password, password_confirmation, document_url, fileUrl)

    suspend fun editProfile2(token: String, userID: String, email: RequestBody ,
                            first_name: RequestBody, last_name: RequestBody, gender: RequestBody,
                            country: RequestBody, state: RequestBody, city: RequestBody, address: RequestBody,
                            zipcode: RequestBody, race: RequestBody, vateran_status: RequestBody, disability: RequestBody,
                            mobile_code: RequestBody, mobile: RequestBody, current_password: RequestBody, password: RequestBody,
                            password_confirmation: RequestBody,
                            fileUrl: MultipartBody.Part) = apiInterface.editProfile(token, userID, email, first_name,
        last_name, gender, country, state, city, address, zipcode, race, vateran_status, disability, mobile_code,
        mobile, current_password, password, password_confirmation, fileUrl)

    suspend fun editProfile(token: String, userID: String, email: RequestBody ,
                             first_name: RequestBody, last_name: RequestBody, gender: RequestBody,
                             country: RequestBody, state: RequestBody, city: RequestBody, address: RequestBody,
                             zipcode: RequestBody, race: RequestBody, vateran_status: RequestBody, disability: RequestBody,
                             mobile_code: RequestBody, mobile: RequestBody, current_password: RequestBody, password: RequestBody,
                             password_confirmation: RequestBody) = apiInterface.editProfile(token, userID, email, first_name,
        last_name, gender, country, state, city, address, zipcode, race, vateran_status, disability, mobile_code,
        mobile, current_password, password, password_confirmation)

    suspend fun editProfile(token: String, userID: String, email: RequestBody ,
                            first_name: RequestBody, last_name: RequestBody,
                            current_password: RequestBody, password: RequestBody,
                            password_confirmation: RequestBody,
                            file_url: MultipartBody.Part) = apiInterface.editProfile(token, userID, email,
        first_name, last_name, current_password, password, password_confirmation, file_url)

    suspend fun editProfile(token: String, userID: String, email: RequestBody ,
                            first_name: RequestBody, last_name: RequestBody,
                            current_password: RequestBody, password: RequestBody,
                            password_confirmation: RequestBody) = apiInterface.editProfile(token, userID, email,
        first_name, last_name, current_password, password, password_confirmation)

//    suspend fun editProfile23(token: String, userID: String, queryMap: MultipartBody.Part) = apiInterface.editProfile23(token, userID, queryMap)
}