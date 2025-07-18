package com.yulys.jobsearch.activities

import android.app.AlertDialog
import android.app.AlertDialog.*
import android.content.Intent
import android.content.res.ColorStateList
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.view.View.GONE
import android.view.View.OnClickListener
import android.widget.Toast
import androidx.activity.addCallback
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.yulys.jobsearch.R
import com.yulys.jobsearch.adapters.ApplicationNotiViewHolder
import com.yulys.jobsearch.adapters.EmploymentTypeAdapter
import com.yulys.jobsearch.adapters.JobApplicantViewHolder
import com.yulys.jobsearch.databinding.ActivityApplicationStatusBinding
import com.yulys.jobsearch.databinding.ActivitySearchJobBinding
import com.yulys.jobsearch.importantFunctions.LoadingDialog
import com.yulys.jobsearch.model.ApplicationNotificationModel
import com.yulys.jobsearch.model.apiResponse.ApplicationData
import com.yulys.jobsearch.utils.SessionManager
import com.yulys.jobsearch.utils.Utils
import com.yulys.jobsearch.viewModels.ApplicantStatusViewModel
import com.yulys.jobsearch.viewModels.UserWithdrawApplicationViewModel
import dagger.hilt.android.AndroidEntryPoint
import java.text.NumberFormat
import java.util.Locale
import javax.inject.Inject

@AndroidEntryPoint
class ApplicationStatus : AppCompatActivity(), OnClickListener {
    private lateinit var binding: ActivityApplicationStatusBinding
    private var applicationData: ApplicationData? = null
    private var status: String? = null
    private var type: String? = ""
    private var jobID = 0
    private var jobApplicantID = 0
    private val viewModel: ApplicantStatusViewModel by viewModels()
    private val statusViewModel: UserWithdrawApplicationViewModel by viewModels()
    @Inject
    lateinit var sessionManager: SessionManager
    @Inject
    lateinit var loadingDialog: LoadingDialog
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityApplicationStatusBinding.inflate(layoutInflater)
        setContentView(binding.root)

        intent?.let {
            type = it.getStringExtra("type")
            if (type == "job_decision")
            {
                jobID = it.getIntExtra("jobId", 0)
                jobApplicantID = it.getIntExtra("job_applicant", 0)
                viewModel.userAppliedJob(sessionManager.getValue(SessionManager.tokenKey), jobApplicantID)
            }else{
                applicationData = it.getParcelableExtra("ApplicationData") as ApplicationData?
            }
        }

        init()
        setOnClick()
        initView()
    }

    private fun initView(){
        statusViewModel.userApplicationStatusResponse.observe(this) {
            if (it.status == 200) {
                Toast.makeText(this, "Status Change", Toast.LENGTH_SHORT).show()
                applicationData = it.data.first()
                changeStatus(applicationData?.status)
            }
        }
        statusViewModel.errorMessage.observe(this) {
            Toast.makeText(this, it.toString(), Toast.LENGTH_SHORT).show()
        }

        statusViewModel.loading.observe(this) {
            if (it) {
                if (!loadingDialog.isAdded()) {
                    loadingDialog.show(supportFragmentManager, "LoadingDialogStatusApplication")
                }
            } else if (loadingDialog.isAdded()){
                loadingDialog.dismiss()
            }
        }
    }

    private fun init(){
        if(type == "job_decision") {
            viewModel.userApplicationResponse.observe(this){
                if (it.status == 200){
                    binding.toolbar.title.text = resources.getString(R.string.applicationDetail)

                    binding.employmentTypeRecycler.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
                    applicationData = it.data.first()
                    it.data.first().jobs?.let {
                        val maxLength = 77
                        val truncatedTitle = it.jobTitle?.let {
                            if (it.length > maxLength) {
                                it.substring(0, maxLength) + "…"
                            } else {
                                it
                            }
                        } ?: ""
                        binding.jobTitle.text = truncatedTitle
//                        binding.jobTitle.text = it.jobTitle
                        binding.companyName.text = it.jobCompany
                        binding.city.text = "${it.state_name}, ${it.country_name}"
//            binding.salary.text = "$ ${it.minSalary} - $ ${it.maxSalary}/hr"
                        if(it.job_type=="boost"){
                            if(it.badgeStatus==true){
                                binding.boostpic.visibility = View.GONE
                                binding.urgenthiringpic.visibility = View.VISIBLE
                            }else{
//                                binding.boostpic.visibility = View.VISIBLE
                                binding.urgenthiringpic.visibility = View.GONE
                            }

                        }else{
                            binding.boostpic.visibility = View.GONE
                            binding.urgenthiringpic.visibility = View.GONE
                        }


                        if (it.minSalary != null && it.maxSalary != null) {
                            binding.salary.text = buildSalaryRangeText(it.currency, it.salary_type,
                                it.minSalary!!.toDouble(), it.maxSalary!!.toDouble()
                            )
                        } else if (it.minSalary == null && it.maxSalary != null) {
                            binding.salary.text = buildSalaryText(it.currency, it.salary_type)
                        } else if (it.minSalary != null && it.maxSalary == null) {
                            binding.salary.text = buildSalaryText(it.currency, it.salary_type, it.minSalary)
                        } else {
                            binding.salary.visibility = android.view.View.INVISIBLE
                        }

                        val diffInDays = Utils.printDateDifference(it.createdAt.toString(), Utils.getCurrentDate().toString())
                        if (diffInDays.first > 0){
                            binding.postedDateText.text = "Posted ${diffInDays.first} days ago"
                        }else {
                            binding.postedDateText.text = "Posted ${diffInDays.second} hours ago"
                        }

                        when(it.employmentType){
                            "full_time" -> binding.employmentTypeRecycler.adapter = EmploymentTypeAdapter(arrayListOf("Full Time"))
                            "part_time" -> binding.employmentTypeRecycler.adapter = EmploymentTypeAdapter(arrayListOf("Part Time"))
                            "contract" -> binding.employmentTypeRecycler.adapter = EmploymentTypeAdapter(arrayListOf("Contract"))
                            "temporary" -> binding.employmentTypeRecycler.adapter = EmploymentTypeAdapter(arrayListOf("Temporary"))
                            "internship" -> binding.employmentTypeRecycler.adapter = EmploymentTypeAdapter(arrayListOf("Internship"))
                            "fresher" -> binding.employmentTypeRecycler.adapter = EmploymentTypeAdapter(arrayListOf("Fresher"))
                            else -> binding.employmentTypeRecycler.adapter = EmploymentTypeAdapter(arrayListOf(it.employmentType.toString()))
                        }
                    }
                    changeStatus(applicationData?.status)
                }
            }
        }else{
            binding.toolbar.title.text = resources.getString(R.string.applicationDetail)

            binding.employmentTypeRecycler.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)

            applicationData?.jobs?.let {
                val maxLength = 77
                val truncatedTitle = it.jobTitle?.let {
                    if (it.length > maxLength) {
                        it.substring(0, maxLength) + "…"
                    } else {
                        it
                    }
                } ?: ""
                binding.jobTitle.text = truncatedTitle
//                binding.jobTitle.text = it.jobTitle
                binding.companyName.text = it.jobCompany
                binding.city.text = "${it.state_name}, ${it.country_name}"
//            binding.salary.text = "$ ${it.minSalary} - $ ${it.maxSalary}/hr"

                if(it.job_type=="boost"){
                    if(it.badgeStatus==true){
                        binding.boostpic.visibility = View.GONE
                        binding.urgenthiringpic.visibility = View.VISIBLE
                    }else{
//                        binding.boostpic.visibility = View.VISIBLE
                        binding.urgenthiringpic.visibility = View.GONE
                    }

                }else{
                    binding.boostpic.visibility = View.GONE
                    binding.urgenthiringpic.visibility = View.GONE
                }


                if (it.minSalary != null && it.maxSalary != null) {
                    binding.salary.text = buildSalaryRangeText(it.currency, it.salary_type,
                        it.minSalary!!.toDouble(), it.maxSalary!!.toDouble()
                    )
                } else if (it.minSalary == null && it.maxSalary != null) {
                    binding.salary.text = buildSalaryText(it.currency, it.salary_type)
                } else if (it.minSalary != null && it.maxSalary == null) {
                    binding.salary.text = buildSalaryText(it.currency, it.salary_type, it.minSalary)
                } else {
                    binding.salary.visibility = android.view.View.INVISIBLE
                }

                val diffInDays = Utils.printDateDifference(it.createdAt.toString(), Utils.getCurrentDate().toString())
                if (diffInDays.first > 0){
                    binding.postedDateText.text = "Posted ${diffInDays.first} days ago"
                }else {
                    binding.postedDateText.text = "Posted ${diffInDays.second} hours ago"
                }

                when(it.employmentType){
                    "full_time" -> binding.employmentTypeRecycler.adapter = EmploymentTypeAdapter(arrayListOf("Full Time"))
                    "part_time" -> binding.employmentTypeRecycler.adapter = EmploymentTypeAdapter(arrayListOf("Part Time"))
                    "contract" -> binding.employmentTypeRecycler.adapter = EmploymentTypeAdapter(arrayListOf("Contract"))
                    "temporary" -> binding.employmentTypeRecycler.adapter = EmploymentTypeAdapter(arrayListOf("Temporary"))
                    "internship" -> binding.employmentTypeRecycler.adapter = EmploymentTypeAdapter(arrayListOf("Internship"))
                    "fresher" -> binding.employmentTypeRecycler.adapter = EmploymentTypeAdapter(arrayListOf("Fresher"))
                    else -> binding.employmentTypeRecycler.adapter = EmploymentTypeAdapter(arrayListOf(it.employmentType.toString()))
                }
            }
            changeStatus(applicationData?.status)
        }

    }
    private fun setOnClick(){
        binding.toolbar.backBtn.setOnClickListener(this)
        binding.itemView.setOnClickListener(this)
        binding.withdrawApplication.setOnClickListener(this)
        onBackPressedDispatcher.addCallback(this /* lifecycle owner */) {
            if (type == "job_decision"){
                var resultIntent: Intent? = null
                resultIntent = Intent(this@ApplicationStatus, JobSeekerMain::class.java)
                startActivity(resultIntent)
            }
            finish()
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

    private fun changeStatus(status: String?){
        when(status){
            "selected" -> {
                binding.statusTv.text = "Shortlisted"
                binding.statusTv.setTextColor(ContextCompat.getColor(this, R.color.green_application_accepted))
                binding.statusTv.backgroundTintList = ColorStateList.valueOf(
                    ContextCompat.getColor(this, R.color.green_application_accepted))
                binding.withdrawApplication.visibility = GONE
            }
//            "pending_processing" -> {
//                binding.statusTv.text = "Awaiting Review"
//                binding.statusTv.setTextColor(ContextCompat.getColor(this, R.color.green_application_pending))
//                binding.statusTv.backgroundTintList = ColorStateList.valueOf(
//                    ContextCompat.getColor(this, R.color.green_application_pending))
//            }
            "not_selected" -> {
                binding.statusTv.text = "Declined"
                binding.statusTv.setTextColor(ContextCompat.getColor(this, R.color.green_application_rejected))
                binding.statusTv.backgroundTintList = ColorStateList.valueOf(
                    ContextCompat.getColor(this, R.color.green_application_rejected))
            }"withdrawn" -> {
                binding.statusTv.text = "Withdrawn"
                binding.statusTv.setTextColor(ContextCompat.getColor(this, R.color.green_application_rejected))
                binding.statusTv.backgroundTintList = ColorStateList.valueOf(
                    ContextCompat.getColor(this, R.color.green_application_rejected))
                binding.withdrawApplication.visibility = GONE
            }
            else -> {
                binding.statusTv.text = "Application Sent"
                binding.statusTv.setTextColor(ContextCompat.getColor(this, R.color.blue_btn))
                binding.statusTv.backgroundTintList = ColorStateList.valueOf(
                    ContextCompat.getColor(this, R.color.blue_btn))
//                when(status){
//                    "rejected" -> binding.statusTv.text = "Rejected"
//                    "completed" -> binding.statusTv.text = "Short Listed"
//                }
            }
        }
    }

    override fun onClick(p0: View?) {
        when(p0?.id){
            R.id.backBtn ->{
                if (type == "job_decision"){
                    var resultIntent: Intent? = null
                    resultIntent = Intent(this@ApplicationStatus, JobSeekerMain::class.java)
                    startActivity(resultIntent)
                }
                finish()
            }
            R.id.itemView ->{
                var resultIntent: Intent? = null
                resultIntent = Intent(this@ApplicationStatus, JobDetail::class.java)
                resultIntent!!.putExtra("type", "application_status")
                resultIntent!!.putExtra("jobId", applicationData!!.jobs!!.id)
                startActivity(resultIntent)
            }
            R.id.withdrawApplication -> {
                if (applicationData!!.status != "selected"){
                    val alertDialogBuilder = Builder(this)
                    alertDialogBuilder.apply {
                        setMessage("Are you sure you want to withdraw this Application")
                        setPositiveButton("Yes") { dialog, which ->
                            statusViewModel.withdrawApplication(
                                sessionManager.getValue(SessionManager.tokenKey),
                                applicationData?.id!!
                            )
                        }
                        setNegativeButton("No") { dialog, which ->

                        }
                        show()
                    }

                }else {
                      Toast.makeText(this, "You are Selected You don't withdraw Application", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}