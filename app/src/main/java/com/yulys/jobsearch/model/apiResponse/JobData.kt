package com.yulys.jobsearch.model.apiResponse

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class JobData (

    @SerializedName("id") var id: Int? = 0,
    @SerializedName("job_title") var jobTitle: String? = null,
    @SerializedName("min_salary") var minSalary: Double? = null,
    @SerializedName("max_salary") var maxSalary: Double? = null,
    @SerializedName("job_description") var jobDescription: String? = null,
    @SerializedName("job_company") var jobCompany: String? = null,
    @SerializedName("country") var country: String? = null,
    @SerializedName("country_name") var country_name: String? = null,
    @SerializedName("state") var state: String? = null,
    @SerializedName("state_name") var state_name: String? = null,
    @SerializedName("city") var city: String? = null,
    @SerializedName("job_location") var jobLocation: String? = null,
    @SerializedName("company_email") var companyEmail: String? = null,
    @SerializedName("industry_id") var industryId: Int? = null,
    @SerializedName("employment_type") var employmentType: String? = null,
    @SerializedName("currency") var currency: String? = null,
    @SerializedName("workplace_type") var workplaceType: String? = null,
    @SerializedName("created_at") var createdAt: String? = null,
    @SerializedName("slug") var slug: String? = null,
    @SerializedName("hours") var hours: String? = null,
    @SerializedName("contract_length") var contract_length: String? = null,
    @SerializedName("contract_period") var contract_period: String? = null,
    @SerializedName("applicants") var applicants: Int? = null,
    @SerializedName("is_applied") var isApplied: Boolean? = false,
    @SerializedName("is_reported") var isReported: Boolean? = false,
    @SerializedName("expired") var expired: Boolean? = false,
    @SerializedName("is_saved") var isSaved: Boolean? = false,
    @SerializedName("industries") var industries: Industries = Industries(),
    @SerializedName("skills") var skills: ArrayList<Skills> = arrayListOf(),
    @SerializedName("questions") var questions: ArrayList<Questions> = arrayListOf(),
    @SerializedName("no_of_employees") var no_of_employees: String? = null,
    @SerializedName("salary_type") var salary_type: String? = null,

    @SerializedName("job_status") var job_status: Boolean? = false,
    @SerializedName("job_type") var job_type: String? = null,
    @SerializedName("spam_status") var spamstatus: String? = null,
    @SerializedName("spam_reason") var spamreason: String? = null,
    @SerializedName("user_defaulter") var userDefaulter: Boolean? = false,
    @SerializedName("badge_status") var badgeStatus: Boolean? = false,
    @SerializedName("close_confirmation") var closeConfirmation: Boolean? = false,
    @SerializedName("card") var card: Boolean? = false,
    @SerializedName("future_boost") var futureBoost: Boolean? = false,
//    @SerializedName("boost_job") var boostJob: BoostJob? = null,


    ): Parcelable {

    val jobTitletrun: String
        get() = jobTitle?.let {
            if (it.length > 80) it.take(77) + "..." else it
        } ?: ""
}
