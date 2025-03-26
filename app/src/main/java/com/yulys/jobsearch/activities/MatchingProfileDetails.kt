package com.yulys.jobsearch.activities

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import android.view.View.OnClickListener
import android.widget.Toast
import androidx.activity.addCallback
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.google.android.flexbox.AlignItems
import com.google.android.flexbox.FlexDirection
import com.google.android.flexbox.FlexboxLayoutManager
import com.google.android.flexbox.JustifyContent
import com.google.gson.Gson
import com.yulys.jobsearch.R
import com.yulys.jobsearch.adapters.AnswersAdapter
import com.yulys.jobsearch.adapters.AwardsAndPublicationAdapter
import com.yulys.jobsearch.adapters.CertificateAdapter
import com.yulys.jobsearch.adapters.EducationAdapter
import com.yulys.jobsearch.adapters.ExperienceAdapter
import com.yulys.jobsearch.adapters.HobbiesAdapter
import com.yulys.jobsearch.adapters.LanguageAdapter
import com.yulys.jobsearch.adapters.ProjectsAdapter
import com.yulys.jobsearch.adapters.SocialProfileAdapter
import com.yulys.jobsearch.adapters.UserSkillsAdapter
import com.yulys.jobsearch.databinding.ActivityMatchingProfileDetailsBinding
import com.yulys.jobsearch.importantFunctions.CreateChatClass
import com.yulys.jobsearch.importantFunctions.DownLoadFunction
import com.yulys.jobsearch.importantFunctions.LoadingDialog
import com.yulys.jobsearch.interfaces.TripleStatusListener
import com.yulys.jobsearch.model.apiResponse.Answers
import com.yulys.jobsearch.model.apiResponse.Certification
import com.yulys.jobsearch.model.apiResponse.Education
import com.yulys.jobsearch.model.apiResponse.Experience
import com.yulys.jobsearch.model.apiResponse.Hobbies
import com.yulys.jobsearch.model.apiResponse.JobApplicantsData
import com.yulys.jobsearch.model.apiResponse.Languages
import com.yulys.jobsearch.model.apiResponse.Profile
import com.yulys.jobsearch.model.apiResponse.Projects
import com.yulys.jobsearch.model.apiResponse.Publications
import com.yulys.jobsearch.model.apiResponse.Skills
import com.yulys.jobsearch.model.apiResponse.User
import com.yulys.jobsearch.utils.Constants
import com.yulys.jobsearch.utils.SessionManager
import com.yulys.jobsearch.utils.Utils
import com.yulys.jobsearch.viewModels.ApplicantStatusViewModel
import dagger.hilt.android.AndroidEntryPoint
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import javax.inject.Inject

@AndroidEntryPoint
class MatchingProfileDetails : AppCompatActivity(), OnClickListener {
    private lateinit var binding: ActivityMatchingProfileDetailsBinding
    private lateinit var selectedStatus: String
    private var jobData: User? = null
    private var jobID = 0
    private var jobApplicantID = 0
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
    private lateinit var answerList: MutableList<Answers>
    private lateinit var answerAdapter: AnswersAdapter
    private val viewModel: ApplicantStatusViewModel by viewModels()
    private val viewModelforNotification: ApplicantStatusViewModel by viewModels()
    @Inject
    lateinit var sessionManager: SessionManager
    @Inject
    lateinit var loadingDialog: LoadingDialog
    private lateinit var downLoad: DownLoadFunction
    private var isSettingPrevious = false
    private var previousApplicantStatus = ""
    private var applicantStatus = ""
    private var resume = ""
    private lateinit var downLoadedResume: File
    private var applicantPosition = 0
    var type: String? = ""
    private var previousPosition = 0
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMatchingProfileDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        intent?.let {
            type = it.getStringExtra("type")
            if (type != "job") {
                jobData = it.getParcelableExtra("userModel") as User?
                applicantPosition = it.getIntExtra("applicantPosition", 0)
                jobID = it.getIntExtra("jobId", 0)
//                jobApplicantID = jobData?.let { jobData -> jobData.id }!!
                jobApplicantID = jobData?.id ?: 0

            }
        }
        init()
        setOnClick()
    }

    override fun onDestroy() {
        super.onDestroy()
        removeViewModelListeners()
    }

    @SuppressLint("SuspiciousIndentation")
    private fun init(){
//        downLoad = DownLoadFunction()
        educationList = mutableListOf()
        experienceList = mutableListOf()
        certificationList = mutableListOf()
        projectList = mutableListOf()
        awardsList = mutableListOf()
        skillList = mutableListOf()
        languageList = mutableListOf()
        hobbiesList = mutableListOf()
        socialProfileList = mutableListOf()

        answerList = mutableListOf()


        jobData?.let { job ->
            job?.let { user ->
                if (user.file_url != null){
                    Glide.with(this)
                        .load(user.file_url)
                        .placeholder(R.drawable.profile)
                        .into(binding.applicantPic)
                }
//                    binding.applicantName.text = "${user.first_name} ${user.last_name}"
                if (user?.last_name == null){
                    binding.applicantName.text = "${user?.first_name}"
                }else{
                    binding.applicantName.text = "${user?.first_name} ${user?.last_name}"
                }
                binding.email.text = user.email
                binding.phone.text =
                    if (user.mobile_code != null && user.mobile != null) "${user.mobile_code} ${user.mobile}" else "N/A"

                if (user.city != null && user.country != null) {
                    binding.location.text = "${user.city} ${user.country}"
                } else if (user.city == null && user.country != null){
                    binding.location.text = user.country
                } else if (user.city != null && user.country == null){
                    binding.location.text = user.country
                } else {
                    binding.location.text = "N/A"
                }
                if (user.is_verified_profile == true) {
                    binding.badgeIcon.visibility = View.VISIBLE
                }


                binding.gender.text = if (user.gender != null) "${user.gender}" else "N/A"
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

            when (resume) {
                Constants.resumeType[0] -> {
                    binding.yulysResumeLay.visibility = View.VISIBLE
                }

                Constants.resumeType[1] -> {
                    binding.yulysResumeLay.visibility = View.GONE
                }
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
        skillsAdapter = UserSkillsAdapter(skillList, false)
        binding.skillRecycler.adapter = skillsAdapter

        val layoutManager2 = FlexboxLayoutManager(this)
        layoutManager2.flexDirection = FlexDirection.ROW
        layoutManager2.justifyContent = JustifyContent.FLEX_START
        layoutManager2.alignItems = AlignItems.FLEX_START
        binding.languageRecycler.layoutManager = layoutManager2
        languageAdapter = LanguageAdapter(languageList, false)
        binding.languageRecycler.adapter = languageAdapter

        val layoutManager3 = FlexboxLayoutManager(this)
        layoutManager3.flexDirection = FlexDirection.ROW
        layoutManager3.justifyContent = JustifyContent.FLEX_START
        layoutManager3.alignItems = AlignItems.FLEX_START
        binding.hobbiesRecycler.layoutManager = layoutManager3
        hobbiesAdapter = HobbiesAdapter(hobbiesList, false)
        binding.hobbiesRecycler.adapter = hobbiesAdapter

        binding.socialProfilesRecycler.layoutManager = LinearLayoutManager(this)
        profileAdapter = SocialProfileAdapter(socialProfileList, false)
        binding.socialProfilesRecycler.adapter = profileAdapter

    }

    private fun removeViewModelListeners(){
        viewModel.applicantDetailResponse.removeObservers(this)
        viewModel.errorMessage.removeObservers(this)
        viewModel.loading.removeObservers(this)
    }

    private fun setOnClick(){
        binding.backBtn.setOnClickListener(this)
        binding.btnRight.setOnClickListener(this)
        binding.btnLeft.setOnClickListener(this)

        onBackPressedDispatcher.addCallback(this /* lifecycle owner */) {
             if (applicantStatus.isNotEmpty()) {
                val returnIntent = Intent()
                returnIntent.putExtra("status", applicantStatus)
                returnIntent.putExtra("position", applicantPosition)
                setResult(RESULT_OK, returnIntent)
            }
            finish()
        }
    }

    private fun callCreateConversationApi(users: User?) {
        users?.let {
            val paramsMap: MutableMap<String, Any> = HashMap()
            paramsMap["user_id"] = users?.id.toString()
            paramsMap["job_id"] = jobID.toString()
            paramsMap["name"] = users?.first_name.toString()

            val json = Gson().toJson(paramsMap)
            val requestBody: RequestBody = json.toRequestBody("application/json".toMediaTypeOrNull())
            CreateChatClass(sessionManager.getValue(SessionManager.tokenKey),
                requestBody,
                object : TripleStatusListener {
                    override fun onStatus(status: Triple<String, String, String>) {
                        if (status.first == "200"){
                            val intent = Intent(this@MatchingProfileDetails, ChatScreen::class.java)
                            intent.putExtra("title", status.third)
                            intent.putExtra("conversationId", status.second.toInt())
                            startActivity(intent)
                        }else {
                            Toast.makeText(this@MatchingProfileDetails, status.second, Toast.LENGTH_SHORT).show()
                        }
                    }
                }).show(supportFragmentManager, "ApplicantStatus")
        }
    }

    override fun onClick(p0: View?) {
        when(p0?.id){
            R.id.backBtn -> {
                if (applicantStatus.isNotEmpty()) {
                    val returnIntent = Intent()
                    returnIntent.putExtra("status", applicantStatus)
                    returnIntent.putExtra("position", applicantPosition)
                    setResult(RESULT_OK, returnIntent)
                }
                finish()
            }
            R.id.btnRight -> {
                val resume = jobData?.let {
                    it.let { user -> user.yulys_resume }
                }
                if (resume != null){ // open link
                    val intent = Intent(Intent.ACTION_VIEW)
                    intent.data = Uri.parse(resume)
                    intent.setPackage("com.android.chrome") // Explicitly set Chrome package
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK

                    // Verify that there is a browser app that can handle the intent
                    try {
                        if (intent.resolveActivity(packageManager) != null) {
                            startActivity(intent)
                        } else {
                            // If Chrome is not installed, open the link in the default browser
                            intent.setPackage(null)
                            startActivity(intent)
                        }
                    }catch (e: SecurityException) {
                        Toast.makeText(this@MatchingProfileDetails, "Permission denied to open the link", Toast.LENGTH_SHORT).show()
                    } catch (e: IllegalArgumentException) {
                        Toast.makeText(this@MatchingProfileDetails, "Invalid URL", Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        Toast.makeText(this@MatchingProfileDetails, "Unable to open link", Toast.LENGTH_SHORT).show()
                    }

                }else {
                    Toast.makeText(this@MatchingProfileDetails, "resume link not found", Toast.LENGTH_SHORT).show()
                }
            }

            R.id.btnLeft -> {
                callCreateConversationApi(jobData)
            }
        }
    }
}