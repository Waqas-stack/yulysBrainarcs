package com.yulys.jobsearch.activities

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.view.View.OnClickListener
import android.widget.AdapterView
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.flexbox.AlignItems
import com.google.android.flexbox.FlexDirection
import com.google.android.flexbox.FlexboxLayoutManager
import com.google.android.flexbox.JustifyContent
import com.google.gson.Gson
import com.yulys.jobsearch.R
import com.yulys.jobsearch.adapters.*
import com.yulys.jobsearch.databinding.ActivityJobApplicantDetailBinding
import com.yulys.jobsearch.databinding.ActivityJobApplicantsBinding
import com.yulys.jobsearch.importantFunctions.ApplicantStatus
import com.yulys.jobsearch.importantFunctions.BookMarkClass
import com.yulys.jobsearch.interfaces.StatusListener
import com.yulys.jobsearch.model.apiResponse.*
import com.yulys.jobsearch.utils.Constants
import com.yulys.jobsearch.utils.SessionManager
import dagger.hilt.android.AndroidEntryPoint
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody
import javax.inject.Inject

@AndroidEntryPoint
class JobApplicantDetail : AppCompatActivity(), OnClickListener {
    private lateinit var binding: ActivityJobApplicantDetailBinding
    private lateinit var selectedStatus: String
    private var jobData: JobApplicantsData? = null
    private var jobID = 0
    private lateinit var educationAdapter: EducationAdapter
    private lateinit var educationList: MutableList<Education>
    private lateinit var experienceAdapter: ExperienceAdapter
    private lateinit var experienceList: MutableList<Experience>
    private lateinit var certificationAdapter: CertificateAdapter
    private lateinit var certificationList: MutableList<Certification>
    private lateinit var projectsAdapter: ProjectsAdapter
    private lateinit var projectList: MutableList<Projects>
    private lateinit var awardsAndPublicationAdapter: AwardsAndPublicationAdapter
    private lateinit var awardsList: MutableList<Publications>
    private lateinit var skillsAdapter: UserSkillsAdapter
    private lateinit var skillList: MutableList<Skills>
    private lateinit var languageAdapter: LanguageAdapter
    private lateinit var languageList: MutableList<Languages>
    private lateinit var hobbiesAdapter: HobbiesAdapter
    private lateinit var hobbiesList: MutableList<Hobbies>
    private lateinit var profileAdapter: SocialProfileAdapter
    private lateinit var socialProfileList: MutableList<Profile>
    @Inject
    lateinit var sessionManager: SessionManager
    private var isSettingPrevious = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityJobApplicantDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        intent?.let {
            jobData = it.getParcelableExtra("userModel") as JobApplicantsData?
            jobID = jobData?.let { jobData -> jobData.id }!!
        }
        init()
        setOnClick()
    }

    private fun init(){
        educationList = mutableListOf()
        experienceList = mutableListOf()
        certificationList = mutableListOf()
        projectList = mutableListOf()
        awardsList = mutableListOf()
        skillList = mutableListOf()
        languageList = mutableListOf()
        hobbiesList = mutableListOf()
        socialProfileList = mutableListOf()
        setStatusSpinner()
        jobData?.let { job ->
            job.users?.let { user ->
                binding.email.text = user.email
                binding.phone.text = "${user.mobile_code} ${user.mobile}"
                binding.location.text = "${user.city} ${user.country}"
                binding.gender.text = user.gender
                educationList = user.education as MutableList<Education>
                experienceList = user.work_experience as MutableList<Experience>
                certificationList = user.certification as MutableList<Certification>
                projectList = user.project as MutableList<Projects>
                awardsList = user.publication as MutableList<Publications>
                skillList = user.userskill as MutableList<Skills>
                languageList = user.language as MutableList<Languages>
                hobbiesList = user.hobby as MutableList<Hobbies>
                socialProfileList = user.profile as MutableList<Profile>
            }

            /** function to set already selected applicant status*/
            job.status?.let {
                isSettingPrevious = true
                when(it){
                    "pending_processing" -> binding.spinnerStatus.setSelection(1)
                    "processing" -> binding.spinnerStatus.setSelection(2)
                    "completed" -> binding.spinnerStatus.setSelection(3)
                    "selected" -> binding.spinnerStatus.setSelection(4)
                    "not_selected" -> binding.spinnerStatus.setSelection(5)
                }
                isSettingPrevious = false
            }
        }

        binding.educationRecycler.layoutManager = LinearLayoutManager(this)
        educationAdapter = EducationAdapter(educationList, false)
        binding.educationRecycler.adapter = educationAdapter

        binding.workExperienceRecycler.layoutManager = LinearLayoutManager(this)
        experienceAdapter = ExperienceAdapter(experienceList, false)
        binding.workExperienceRecycler.adapter = experienceAdapter

        binding.certificateRecycler.layoutManager = LinearLayoutManager(this)
        certificationAdapter = CertificateAdapter(certificationList, false)
        binding.certificateRecycler.adapter = certificationAdapter

        binding.projectRecycler.layoutManager = LinearLayoutManager(this)
        projectsAdapter = ProjectsAdapter(projectList, false)
        binding.projectRecycler.adapter = projectsAdapter

        binding.awardAndPublicationRecycler.layoutManager = LinearLayoutManager(this)
        awardsAndPublicationAdapter = AwardsAndPublicationAdapter(awardsList, false)
        binding.awardAndPublicationRecycler.adapter = awardsAndPublicationAdapter

        val layoutManager = FlexboxLayoutManager(this)
        layoutManager.flexDirection = FlexDirection.ROW
        layoutManager.justifyContent = JustifyContent.FLEX_START
        layoutManager.alignItems = AlignItems.FLEX_START
        binding.skillRecycler.layoutManager = layoutManager
        skillsAdapter = UserSkillsAdapter(skillList)
        binding.skillRecycler.adapter = skillsAdapter

        val layoutManager2 = FlexboxLayoutManager(this)
        layoutManager2.flexDirection = FlexDirection.ROW
        layoutManager2.justifyContent = JustifyContent.FLEX_START
        layoutManager2.alignItems = AlignItems.FLEX_START
        binding.languageRecycler.layoutManager = layoutManager2
        languageAdapter = LanguageAdapter(languageList)
        binding.languageRecycler.adapter = languageAdapter

        val layoutManager3 = FlexboxLayoutManager(this)
        layoutManager3.flexDirection = FlexDirection.ROW
        layoutManager3.justifyContent = JustifyContent.FLEX_START
        layoutManager3.alignItems = AlignItems.FLEX_START
        binding.hobbiesRecycler.layoutManager = layoutManager3
        hobbiesAdapter = HobbiesAdapter(hobbiesList)
        binding.hobbiesRecycler.adapter = hobbiesAdapter

        binding.socialProfilesRecycler.layoutManager = LinearLayoutManager(this)
        profileAdapter = SocialProfileAdapter(socialProfileList)
        binding.socialProfilesRecycler.adapter = profileAdapter
    }

    private fun setStatusSpinner(){
        binding.spinnerStatus.adapter = MySpinnerAdapter(this, Constants.getSpinnerModel("applicantStatus", null, null))
        selectedStatus = Constants.applicantStatus[0]
        binding.spinnerStatus.onItemSelectedListener = object : AdapterView.OnItemSelectedListener{
            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) {

                if(binding.spinnerStatus.selectedItemPosition >= 0){
                    when(Constants.applicantStatus[p2]){
                        "Pending Processing" -> setApplicantStatus("pending_processing")
                        "Processing" -> setApplicantStatus("processing")
                        "Completed" -> setApplicantStatus("completed")
                        "Selected" -> setApplicantStatus("selected")
                        "Not Selected" -> setApplicantStatus("not_selected")
                    }


                }

            }

            override fun onNothingSelected(p0: AdapterView<*>?) {}
        }
    }

    private fun setApplicantStatus(status: String){
        if (!isSettingPrevious){
            val paramsMap: MutableMap<String, Any> = HashMap()
            val jobMap: MutableMap<String, Any> = HashMap()
            jobMap["status"] = status
            paramsMap["applied_job"] = jobMap
            val json = Gson().toJson(paramsMap)
            val requestBody: RequestBody = RequestBody.create("application/json".toMediaTypeOrNull(), json)

            ApplicantStatus(sessionManager.getValue(SessionManager.tokenKey),
                jobID,
                requestBody,
                object : StatusListener {
                    override fun onStatus(status: String) {
                        Toast.makeText(this@JobApplicantDetail, "$status", Toast.LENGTH_SHORT).show()
                    }
                }).show(supportFragmentManager, "ApplicantStatus")
        }
    }

    private fun setOnClick(){
        binding.backBtn.setOnClickListener(this)
    }

    override fun onClick(p0: View?) {
        when(p0?.id){
            R.id.backBtn -> {
                finish()
            }
        }
    }
}