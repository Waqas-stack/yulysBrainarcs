package com.yulys.jobsearch.utils

import android.util.Log
import com.yulys.jobsearch.model.SpinnerModel
import com.yulys.jobsearch.model.apiResponse.CountryData
import com.yulys.jobsearch.model.apiResponse.IndustriesFull

object Constants {

    const val baseUrl = "https://yulys-apis-mobile-apis-wh1fktf.herokuapp.com/"
    const val apiV1 = "api/v1/"

    // chat view types
    const val VIEW_TYPE_MESSAGE_SENT = 1
    const val VIEW_TYPE_MESSAGE_RECEIVED = 2

    val roleList by lazy { listOf("employer", "job seeker") }
    val workPlaceTypes by lazy { listOf("On Site", "Remote","Hybrid") }
    val employmentTypes by lazy { listOf("Full Time","Part Time", "Contract", "Temporary", "Internship", "Fresher") }
    val industryTypes by lazy { listOf("IT") }
    val country by lazy { listOf("Pakistan") }
    val states by lazy { listOf("Lahore, Punjab") }
    val socialLoginProvider by lazy { listOf("Google", "Facebook") }


    fun getSpinnerModel(type: String, industryList: MutableList<IndustriesFull>?,
                        countriesList: MutableList<CountryData>?): List<SpinnerModel>{
        var spinnerList = mutableListOf<SpinnerModel>()
        when(type){
            "roleList" ->{
                for (u in roleList.indices){
                    spinnerList.add(SpinnerModel(u.toString(), roleList[u]))
                }
            }
            "workplace" ->{
                for (u in workPlaceTypes.indices){
                    spinnerList.add(SpinnerModel(u.toString(), workPlaceTypes[u]))
                }
            }
            "employment" ->{
                for (u in employmentTypes.indices){
                    spinnerList.add(SpinnerModel(u.toString(), employmentTypes[u]))
                }
            }
            "country", "states" ->{
                spinnerList = countriesList?.map { SpinnerModel(it.code, it.name) } as MutableList<SpinnerModel>
            }
            "indus" ->{
                for (u in industryTypes.indices){
                    spinnerList.add(SpinnerModel(u.toString(), industryTypes[u]))
                }
            }
            "industry" ->{
                industryList?.let {
                    for (u in it.indices){
                        spinnerList.add(SpinnerModel(it[u].id.toString(), it[u].title.toString()))
                    }
                }
            }
        }
        return spinnerList

    }
}