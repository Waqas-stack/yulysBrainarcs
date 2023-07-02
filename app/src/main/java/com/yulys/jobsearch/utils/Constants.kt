package com.yulys.jobsearch.utils

import android.util.Log
import com.yulys.jobsearch.model.SpinnerModel
import com.yulys.jobsearch.model.apiResponse.IndustriesFull

object Constants {

    const val baseUrl = "https://yulys-apis-mobile-apis-wh1fktf.herokuapp.com/"
    const val apiV1 = "api/v1/"

    val roleList by lazy { listOf("employer", "job seeker") }
    val workPlaceTypes by lazy { listOf("On Site", "Remote","Hybrid") }
    val employmentTypes by lazy { listOf("Full Time","Part Time", "Contract", "Temporary", "Internship", "Fresher") }
    val industryTypes by lazy { listOf("IT") }
    val country by lazy { listOf("Pakistan") }
    val states by lazy { listOf("Lahore, Punjab") }
    val socialLoginProvider by lazy { listOf("Google", "Facebook") }


    fun getSpinnerModel(type: String, industryList: MutableList<IndustriesFull>?): List<SpinnerModel>{
        var spinnerList = mutableListOf<SpinnerModel>()
        when(type){
            "roleList" ->{
                for (u in roleList.indices){
                    spinnerList.add(SpinnerModel(u, roleList[u]))
                }
            }
            "workplace" ->{
                for (u in workPlaceTypes.indices){
                    spinnerList.add(SpinnerModel(u, workPlaceTypes[u]))
                }
            }
            "employment" ->{
                for (u in employmentTypes.indices){
                    spinnerList.add(SpinnerModel(u, employmentTypes[u]))
                }
            }
            "country" ->{
                for (u in country.indices){
                    spinnerList.add(SpinnerModel(u, country[u]))
                }
            }
            "states" ->{
                for (u in states.indices){
                    spinnerList.add(SpinnerModel(u, states[u]))
                }
            }
            "indus" ->{
                for (u in industryTypes.indices){
                    spinnerList.add(SpinnerModel(u, industryTypes[u]))
                }
            }
            "industry" ->{
                industryList?.let {
                    for (u in it.indices){
                        val id = it[u].id.toString()
                        Log.d("asdads", id)
                        spinnerList.add(SpinnerModel(id.toInt(), it[u].title.toString()))
                    }
                }
            }
        }
        return spinnerList

    }
}