package com.yulys.jobsearch.utils

import android.util.Log
import com.yulys.jobsearch.model.SpinnerModel
import com.yulys.jobsearch.model.apiResponse.CountryData
import com.yulys.jobsearch.model.apiResponse.IndustriesFull

object Constants {
//    const val baseUrl =  "https://apis-pipline-pr-366.herokuapp.com/"
//    const val actionCableUrl = "https://apis-pipline-pr-366.herokuapp.com/cable"
//    const val publishableKey = "pk_test_51QgopUGCdnjrlQXiNjAnezrGxQjTtnvpyXbtc7GRRQCCPLKGELpgEIha4R2br3oPvX7poetIhSFUJ2RYMOxdMMxz00BQXuF4HQ"
//    const val baseUrl = "http://192.168.18.35:3000/"
//    const val actionCableUrl = "ws://192.168.18.35:3000/cable"
    const val baseUrl = "https://yulys-backend.herokuapp.com/"  // staging
    const val actionCableUrl = "wss://yulys-backend.herokuapp.com/cable"   // staging

    const val publishableKey = "pk_live_51QgopUGCdnjrlQXiZ86yfav4vT67sBYUpwRiLS04WrYuiPKYzjoAOiNv02r3CH1DbrCYJ2JjmxpWTkC8ysasmK7s00Nv0NZ60v"
//    const val baseUrl = "https://yulys.com/"   // live
//    const val actionCableUrl = "wss://yulys.com/cable"   // live
    const val apiV1 = "api/v1/"
    const val blogUrl = "https://yulys.com/blog"
    const val contactUsUrl = "https://yulys.com/contact-us"
    const val dateFormat = "yyyy-MM-dd'T'HH:mm:ss.SSSX"
    var appliedJobID = 0
    var notificationCount = 0
    var NotificationAction = "notificationAction"
    // chat view types
    const val VIEW_TYPE_MESSAGE_SENT = 1
    const val VIEW_TYPE_MESSAGE_RECEIVED = 2
    const val VIEW_TYPE_PDF_SENT = 3
    const val VIEW_TYPE_PDF_RECEIVED = 4

    val roleList by lazy { listOf("Select Role","job seeker", "employer") }
    val genderList by lazy { listOf("Male", "Female","None Binary") }
    val workPlaceTypes by lazy { listOf("On Site", "Remote","Hybrid") }
    val salaryTypes by lazy { listOf("Hourly", "Monthly","Yearly") }
    val raceTypes by lazy { listOf("Asian", "American","African American","African","European","Other","I don't wish to answer") }
    val veteranStatusTypes by lazy { listOf("None", "Yes", "No","I don't wish to answer") }
    val disabilityTypes by lazy { listOf("None", "Yes", "No","I don't wish to answer") }
    val employmentTypes by lazy { listOf("Full Time","Part Time", "Contract", "Temporary", "Internship", "Fresher") }
    val currency by lazy { listOf("USD","EURO", "POUND") }
    val industryTypes by lazy { listOf("IT") }
    val contractPeriod by lazy { listOf("Select Period","Days", "Weeks", "Months") }
    val country by lazy { listOf("Pakistan") }
    val states by lazy { listOf("Lahore, Punjab") }
    val applicantStatus by lazy { listOf("Select Applicant Status", "Awaiting Review", "Shortlist", "Decline") }
    val degreeType by lazy { listOf("None", "Middle School","High School", "Intermediate", "Bachelor's", "Master's", "Doctorate") }
    val socialLoginProvider by lazy { listOf("Google", "Facebook", "Apple") }
    val imageSelectOptionsList by lazy { listOf("Camera", "Choose from gallery", "View Image") }
    val resumeType by lazy { listOf("yulys_resume", "update_resume") }


    fun getSpinnerModel(type: String, industryList: MutableList<IndustriesFull>?,
                        countriesList: MutableList<CountryData>?): List<SpinnerModel>{
        var spinnerList = mutableListOf<SpinnerModel>()
        when(type){
            "roleList" ->{
                for (u in roleList.indices){
                    spinnerList.add(SpinnerModel(u.toString(), roleList[u]))
                }
            }
            "degreeType" ->{
                for (u in degreeType.indices){
                    spinnerList.add(SpinnerModel(u.toString(), degreeType[u]))
                }
            }
            "contractPeriod" ->{
                for (u in contractPeriod.indices){
                    spinnerList.add(SpinnerModel(u.toString(), contractPeriod[u]))
                }
            }
            "applicantStatus" ->{
                for (u in applicantStatus.indices){
                    spinnerList.add(SpinnerModel(u.toString(), applicantStatus[u]))
                }
            }
            "genderList" ->{
                for (u in genderList.indices){
                    spinnerList.add(SpinnerModel(u.toString(), genderList[u]))
                }
            }
            "raceTypes" ->{
                for (u in raceTypes.indices){
                    spinnerList.add(SpinnerModel(u.toString(), raceTypes[u]))
                }
            }
            "veteranStatusTypes" ->{
                for (u in veteranStatusTypes.indices){
                    spinnerList.add(SpinnerModel(u.toString(), veteranStatusTypes[u]))
                }
            }
            "disabilityTypes" ->{
                for (u in disabilityTypes.indices){
                    spinnerList.add(SpinnerModel(u.toString(), disabilityTypes[u]))
                }
            }
            "workplace" ->{
                for (u in workPlaceTypes.indices){
                    spinnerList.add(SpinnerModel(u.toString(), workPlaceTypes[u]))
                }
            }
            "salaryType" ->{
                for (u in salaryTypes.indices){
                    spinnerList.add(SpinnerModel(u.toString(), salaryTypes[u]))
                }
            }
            "employment" ->{
                for (u in employmentTypes.indices){
                    spinnerList.add(SpinnerModel(u.toString(), employmentTypes[u]))
                }
            }
            "currency" ->{
                for (u in currency.indices){
                    spinnerList.add(SpinnerModel(u.toString(), currency[u]))
                }
            }
            "country", "states", "city" ->{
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