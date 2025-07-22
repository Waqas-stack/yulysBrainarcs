package com.yulys.jobsearch.activities

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.text.Html
import android.view.View
import android.view.View.OnClickListener
import android.widget.Toast
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import com.google.android.flexbox.AlignItems
import com.google.android.flexbox.FlexDirection
import com.google.android.flexbox.FlexboxLayoutManager
import com.google.android.flexbox.JustifyContent
import com.google.gson.Gson
import com.yulys.jobsearch.R
import com.yulys.jobsearch.adapters.UserSkillsAdapter
import com.yulys.jobsearch.databinding.ActivityJobDetailBinding
import com.yulys.jobsearch.fragments.CustomReportJobFragment
import com.yulys.jobsearch.importantFunctions.BookMarkClass
import com.yulys.jobsearch.importantFunctions.LoadingDialog
import com.yulys.jobsearch.interfaces.StatusListener
import com.yulys.jobsearch.model.apiParams.LanguageParam
import com.yulys.jobsearch.model.apiResponse.*
import com.yulys.jobsearch.utils.Constants
import com.yulys.jobsearch.utils.SessionManager
import com.yulys.jobsearch.utils.Utils
import com.yulys.jobsearch.viewModels.MessengerViewModel
import com.yulys.jobsearch.viewModels.ReportJobViewModel
import com.yulys.jobsearch.viewModels.UserLikedIndustriesJobsViewModel
import dagger.hilt.android.AndroidEntryPoint
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.text.NumberFormat
import java.util.Locale
import javax.inject.Inject

@AndroidEntryPoint
class JobDetail : AppCompatActivity(), OnClickListener, CustomReportJobFragment.DialogListener {
    private lateinit var binding: ActivityJobDetailBinding
    private lateinit var skillsAdapter: UserSkillsAdapter
    private lateinit var skillsList: MutableList<Skills>
    private var jobData: JobData? = null
    @Inject
    lateinit var sessionManager: SessionManager
    @Inject
    lateinit var loadingDialog: LoadingDialog
    private val viewModel: UserLikedIndustriesJobsViewModel by viewModels()
    private val reportJobviewModel: ReportJobViewModel by viewModels()
    var type: String? = ""
    private var jobID = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityJobDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        intent?.let {
            type = it.getStringExtra("type")
            if (type != "industry_job" && type != "application_status") {
                jobData = it.getParcelableExtra("jobData") as JobData?
            }else{
                jobID = it.getIntExtra("jobId", 0)
                viewModel.jobShow(sessionManager.getValue(SessionManager.tokenKey), jobID.toString())
            }
        }
        init()
        setOnClick()
        initViewModel()
    }

    override fun onResume() {
        super.onResume()
        if (Constants.appliedJobID == jobData?.id){
            jobData?.apply {
                this.isApplied = true
            }

            binding.btnApply.text = "Already applied"
            Constants.appliedJobID = 0
        }
        if(jobData?.expired ==true){
            binding.btnApply.visibility= View.INVISIBLE
            binding.expireJobBtn.visibility= View.VISIBLE

        }
    }

    private fun init(){
        binding.toolbar.title.text = "Detail"

        if (sessionManager.getValue(SessionManager.roleKey) == "employer"){
            binding.btnApply.visibility = View.GONE
            binding.btnReport.visibility = View.GONE
        }

        skillsList = mutableListOf()
        if (type == "industry_job" || type == "application_status") {
            viewModel.searchResponse.observe(this){
                if (it.status == 200){
                    it.data.also { jobData = it.first() }
                    it.data.first()?.let { jobData ->
//                        val boostJob = jobData?.boostJob
                        if (jobData.job_type=="boost" && jobData.job_status==true) {

                            if (jobData.badgeStatus == true){
                                binding.badgeIcon.visibility = View.VISIBLE
                            }
                            else{
//                                binding.boostIcon.visibility = View.VISIBLE
                            }
                        }
                        binding.jobTitle.text = jobData.jobTitle
                        binding.companyName.text = jobData.jobCompany
                        if (jobData.state_name != null) {
                            binding.city.text =
                                "${(jobData.state_name ?: "")},  ${(jobData.country_name ?: "")}"
                        } else {
                            binding.city.text =
                                "${(jobData.state_name ?: "")}  ${(jobData.country_name ?: "")}"
                        }
                        binding.jobCity.text = (jobData.city ?: "")
                        if (jobData.no_of_employees == null) {
                            binding.noOfEmployees.visibility = View.INVISIBLE
                            binding.noOfEmployeesTitle.visibility = View.INVISIBLE
                        }
                        binding.noOfEmployees.text = jobData.no_of_employees
//            binding.salary.text = "$ ${jobData.minSalary} - $ ${jobData.maxSalary}/hr"
                        if (jobData.minSalary != null && jobData.maxSalary != null) {
                            binding.salary.text = buildSalaryRangeText(
                                jobData.currency, jobData.salary_type,
                                jobData.minSalary!!.toDouble(), jobData.maxSalary!!.toDouble()
                            )
                        } else if (jobData.minSalary == null && jobData.maxSalary != null) {
                            binding.salary.text = buildSalaryText(
                                jobData.currency,
                                jobData.salary_type
                            )
                        } else if (jobData.minSalary != null && jobData.maxSalary == null) {
                            binding.salary.text = buildSalaryText(
                                jobData.currency,
                                jobData.salary_type,
                                jobData.minSalary
                            )
                        } else {
                            binding.salary.visibility = android.view.View.INVISIBLE
                        }
                        binding.btnApply.text = if (jobData.isApplied!!) "Already applied" else "Apply"

                        val diffInDays = Utils.printDateDifference(
                            jobData.createdAt.toString(),
                            Utils.getCurrentDate().toString()
                        )
                        if (diffInDays.first > 0) {
                            binding.postedDateText.text = "Posted ${diffInDays.first} days ago"
                        } else {
                            binding.postedDateText.text = "Posted ${diffInDays.second} hours ago"
                        }

                        when (jobData.employmentType) {
                            "full_time" -> {
                                binding.employmentType.text = "Full Time"
                                binding.employmentType2.text = "Full Time"
                            }

                            "part_time" -> {
                                binding.employmentType.text = "Part Time"
                                binding.employmentType2.text = "Part Time"
                                binding.hourPerWeekLay.visibility = View.VISIBLE
                                binding.hoursPerWeek.text = "${jobData.hours} Hours"
                            }

                            "contract" -> {
                                binding.employmentType.text = "Contract"
                                binding.employmentType2.text = "Contract"

                                binding.contractLay.visibility = View.VISIBLE
                                binding.contractPeriod.text =
                                    "${jobData.contract_length} ${jobData.contract_period}"
                            }

                            "temporary" -> {
                                binding.employmentType.text = "Temporary"
                                binding.employmentType2.text = "Temporary"
                            }

                            "internship" -> {
                                binding.employmentType.text = "Internship"
                                binding.employmentType2.text = "Internship"
                            }

                            "fresher" -> {
                                binding.employmentType.text = "Fresher"
                                binding.employmentType2.text = "Fresher"
                            }

                            else -> {
                                binding.employmentType.text = jobData.employmentType.toString()
                                binding.employmentType2.text = jobData.employmentType.toString()
                            }
                        }
                        skillsList = jobData.skills

                        jobData.jobDescription?.let {
                            if (it.isNotEmpty() && it.contains("<p>")) {
                                binding.jobDesc.text =
                                    Html.fromHtml(jobData.jobDescription, Html.FROM_HTML_MODE_COMPACT)
                            } else {
                                binding.jobDesc.text = jobData.jobDescription
                            }
                        }
                        when (jobData.workplaceType) {
                            "on_site" -> {
                                binding.workPlace.text = "On Site"
                            }

                            else -> {
                                binding.workPlace.text = jobData.workplaceType?.capitalize() ?: ""
                            }
                        }

                        binding.industry.text = jobData.industries.title
                        if(jobData.isReported == true){
                            binding.btnReport.visibility = View.GONE
                            binding.btnalreadyReport.visibility = View.VISIBLE
                            binding.btnApply.visibility = View.GONE
                        }
                    }
                }
            }
        }else{
            jobData?.let { jobData ->
//                val boostJob = jobData?.boostJob
//                if (boostJob != null && boostJob.status=="resume") {
                if (jobData.job_type=="boost" && jobData.job_status==true) {
                    if (jobData.badgeStatus == true){
                        binding.badgeIcon.visibility = View.VISIBLE
                    }
                    else{
//                        binding.boostIcon.visibility = View.VISIBLE
                    }
                }
                binding.jobTitle.text = jobData.jobTitle
                binding.companyName.text = jobData.jobCompany
                if (jobData.state_name != null) {
                    binding.city.text =
                        "${(jobData.state_name ?: "")},  ${(jobData.country_name ?: "")}"
                } else {
                    binding.city.text =
                        "${(jobData.state_name ?: "")}  ${(jobData.country_name ?: "")}"
                }
                binding.jobCity.text = (jobData.city ?: "")
                if (jobData.no_of_employees == null) {
                    binding.noOfEmployees.visibility = View.INVISIBLE
                    binding.noOfEmployeesTitle.visibility = View.INVISIBLE
                }
                binding.noOfEmployees.text = jobData.no_of_employees
//            binding.salary.text = "$ ${jobData.minSalary} - $ ${jobData.maxSalary}/hr"
                if (jobData.minSalary != null && jobData.maxSalary != null) {
                    binding.salary.text = buildSalaryRangeText(
                        jobData.currency, jobData.salary_type,
                        jobData.minSalary!!.toDouble(), jobData.maxSalary!!.toDouble()
                    )
                } else if (jobData.minSalary == null && jobData.maxSalary != null) {
                    binding.salary.text = buildSalaryText(
                        jobData.currency,
                        jobData.salary_type
                    )
                } else if (jobData.minSalary != null && jobData.maxSalary == null) {
                    binding.salary.text = buildSalaryText(
                        jobData.currency,
                        jobData.salary_type,
                        jobData.minSalary
                    )
                } else {
                    binding.salary.visibility = android.view.View.INVISIBLE
                }
                binding.btnApply.text = if (jobData.isApplied!!) "Already applied" else "Apply"

                val diffInDays = Utils.printDateDifference(
                    jobData.createdAt.toString(),
                    Utils.getCurrentDate().toString()
                )
                if (diffInDays.first > 0) {
                    binding.postedDateText.text = "Posted ${diffInDays.first} days ago"
                } else {
                    binding.postedDateText.text = "Posted ${diffInDays.second} hours ago"
                }

                when (jobData.employmentType) {
                    "full_time" -> {
                        binding.employmentType.text = "Full Time"
                        binding.employmentType2.text = "Full Time"
                    }

                    "part_time" -> {
                        binding.employmentType.text = "Part Time"
                        binding.employmentType2.text = "Part Time"
                        binding.hourPerWeekLay.visibility = View.VISIBLE
                        binding.hoursPerWeek.text = "${jobData.hours} Hours"
                    }

                    "contract" -> {
                        binding.employmentType.text = "Contract"
                        binding.employmentType2.text = "Contract"

                        binding.contractLay.visibility = View.VISIBLE
                        binding.contractPeriod.text =
                            "${jobData.contract_length} ${jobData.contract_period}"
                    }

                    "temporary" -> {
                        binding.employmentType.text = "Temporary"
                        binding.employmentType2.text = "Temporary"
                    }

                    "internship" -> {
                        binding.employmentType.text = "Internship"
                        binding.employmentType2.text = "Internship"
                    }

                    "fresher" -> {
                        binding.employmentType.text = "Fresher"
                        binding.employmentType2.text = "Fresher"
                    }

                    else -> {
                        binding.employmentType.text = jobData.employmentType.toString()
                        binding.employmentType2.text = jobData.employmentType.toString()
                    }
                }
                skillsList = jobData.skills

                jobData.jobDescription?.let {
                    if (it.isNotEmpty() && it.contains("<p>")) {
                        binding.jobDesc.text =
                            Html.fromHtml(jobData.jobDescription, Html.FROM_HTML_MODE_COMPACT)
                    } else {
                        binding.jobDesc.text = jobData.jobDescription
                    }
                }
                when (jobData.workplaceType) {
                    "on_site" -> {
                        binding.workPlace.text = "On Site"
                    }

                    else -> {
                        binding.workPlace.text = jobData.workplaceType?.capitalize() ?: ""
                    }
                }

                binding.industry.text = jobData.industries.title

                if(jobData.isReported == true){
                    binding.btnReport.visibility = View.GONE
                    binding.btnalreadyReport.visibility = View.VISIBLE
                    binding.btnApply.visibility = View.GONE
                }
            }
        }

//        binding.jobDesc.text = Html.fromHtml(
//            "<p>This is the test of bulets</p>\r\n\r\n<ol>\r\n\t<li>first bullet</li>\r\n\t<li>second bullet</li>\r\n</ol>\r\n\r\n<p>this is second bullets</p>\r\n\r\n<ul>\r\n\t<li>first&nbsp;</li>\r\n\t<li>second&nbsp;</li>\r\n\t<li>third</li>\r\n</ul>\r\n",
//            Html.FROM_HTML_MODE_COMPACT
//        )
        binding.miniQualification.text = Html.fromHtml(
            "<p>This is the test of bulets</p>\r\n\r\n<ol>\r\n\t<li>first bullet</li>\r\n\t<li>second bullet</li>\r\n</ol>\r\n\r\n<p>this is second bullets</p>\r\n\r\n<ul>\r\n\t<li>first&nbsp;</li>\r\n\t<li>second&nbsp;</li>\r\n\t<li>third</li>\r\n</ul>\r\n",
            Html.FROM_HTML_MODE_COMPACT
        )

        val layoutManager = FlexboxLayoutManager(this)
        layoutManager.flexDirection = FlexDirection.ROW
        layoutManager.justifyContent = JustifyContent.FLEX_START
        layoutManager.alignItems = AlignItems.FLEX_START
        binding.skillsRecycler.layoutManager = layoutManager
        skillsAdapter = UserSkillsAdapter(skillsList, false)
        binding.skillsRecycler.adapter = skillsAdapter
    }

    private fun setOnClick(){
        binding.toolbar.backBtn.setOnClickListener(this)
        binding.btnApply.setOnClickListener(this)
        binding.btnReport.setOnClickListener(this)
    }

    override fun onClick(p0: View?) {
        when(p0?.id){
            R.id.backBtn -> {
                if (type == "industry_job") {
                    var resultIntent: Intent? = null
                    resultIntent = Intent(this, JobSeekerMain::class.java)
                    startActivity(resultIntent)
                }
                finish()
            }
            R.id.btnApply -> {
//                if (jobData?.isApplied!!) {
//                    Toast.makeText(this, "Already applied to this job", Toast.LENGTH_SHORT).show()
//                    return
//                }
//                val intent = Intent(this, ApplyJob::class.java)
//                intent.putExtra("jobId", jobData?.id)
//                intent.putExtra("jobSlug", jobData?.slug)
//                startActivity(intent)

//                val intent = Intent(this, ApplyJob::class.java)
//                intent.putExtra("jobData", jobData)
//                startActivity(intent)

                jobData?.let {// crasher report firebase
                    if (it.isApplied == true) {
                        Toast.makeText(this, "Already applied to this job", Toast.LENGTH_SHORT).show()
                        return
                    }

                    if (it.expired == true) {
                        Toast.makeText(this, "Job Is Expired", Toast.LENGTH_SHORT).show()
                        return
                    }


                    val intent = Intent(this, ApplyJob::class.java)
                    intent.putExtra("jobData", it)
                    startActivity(intent)
                } ?: run {
                    Toast.makeText(this, "Job data is unavailable", Toast.LENGTH_SHORT).show()
                }

            }
            R.id.btnReport -> {
                val dialog = CustomReportJobFragment.newInstance("${jobData!!.jobTitle}", "${jobData!!.jobCompany}")
                dialog.show(supportFragmentManager, "CustomDialog")
            }
        }
    }

    override fun onDialogConfirmed(input: String, reasons: String) {
        val paramsMap: MutableMap<String, Any> = HashMap()
        val reportJobs: MutableMap<String, Any> = HashMap()

        reportJobs["report_type"] = "$reasons"
        reportJobs["comments"] = "$input"
        paramsMap["job_id"] = jobData!!.id.toString()
        paramsMap["report_jobs"] = reportJobs

        val json = Gson().toJson(paramsMap)
        val request: RequestBody = RequestBody.create("application/json".toMediaTypeOrNull(), json)

        reportJobviewModel.reportJob(sessionManager.getValue(SessionManager.tokenKey), request)
    }

    fun initViewModel(){
        reportJobviewModel.reportJobdata.observe(this) {

            if (it.status == 200) {
                Toast.makeText(this, it.message, Toast.LENGTH_SHORT).show()
                binding.btnReport.visibility = View.GONE
                binding.btnalreadyReport.visibility = View.VISIBLE
                binding.btnApply.visibility = View.GONE
            }
        }

        reportJobviewModel.errorMessage.observe(this) {
            Toast.makeText(this, "$it", Toast.LENGTH_SHORT).show()
        }

        reportJobviewModel.loading.observe(this) {
            if (it) {
                if (!loadingDialog.isAdded()) {
                    loadingDialog.show(supportFragmentManager, "LoadingDialogReportJob")
                }
            } else if (loadingDialog.isAdded()){
                loadingDialog.dismiss()
            }
        }
    }

    private fun buildSalaryRangeText(currency: String?, salaryType: String?, minSalary: Double, maxSalary: Double): String {
        val numberFormat = NumberFormat.getNumberInstance(Locale.getDefault())

        val formattedMinSalary = numberFormat.format(minSalary)
        val formattedMaxSalary = numberFormat.format(maxSalary)

        if (salaryType!=null){
            return "${currency?: ""}$formattedMinSalary.00 - ${currency?: ""}$formattedMaxSalary.00 / ${salaryType?.capitalize() ?: ""}"
        }else{
            return "${currency?: ""}$formattedMinSalary.00 - ${currency?: ""}$formattedMaxSalary.00"
        }

    }

    private fun buildSalaryText(currency: String?, salaryType: String?, salary: Double? = null): String {
        val numberFormat = NumberFormat.getNumberInstance(Locale.getDefault())

        val formattedSalary = salary?.let { numberFormat.format(it) } ?: ""

        if (salaryType != null) {
            return "${currency ?: ""}$formattedSalary.00 / ${salaryType?.capitalize() ?: ""}"
        }else{
            return "${currency ?: ""}$formattedSalary.00"
        }
    }
}