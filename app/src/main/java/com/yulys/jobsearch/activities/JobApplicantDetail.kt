package com.yulys.jobsearch.activities

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.util.Log
import android.view.View
import android.view.View.GONE
import android.view.View.OnClickListener
import android.view.View.VISIBLE
import android.widget.AdapterView
import android.widget.Toast
import androidx.activity.addCallback
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.google.android.flexbox.AlignItems
import com.google.android.flexbox.FlexDirection
import com.google.android.flexbox.FlexboxLayoutManager
import com.google.android.flexbox.JustifyContent
import com.google.gson.Gson
import com.yulys.jobsearch.R
import com.yulys.jobsearch.adapters.*
import com.yulys.jobsearch.databinding.ActivityJobApplicantDetailBinding
import com.yulys.jobsearch.dialogs.MyAlertDialogs
import com.yulys.jobsearch.importantFunctions.ApplicantStatus
import com.yulys.jobsearch.importantFunctions.CreateChatClass
import com.yulys.jobsearch.importantFunctions.DownLoadFunction
import com.yulys.jobsearch.importantFunctions.LoadingDialog
import com.yulys.jobsearch.interfaces.AlertDialogListener
import com.yulys.jobsearch.interfaces.StatusListener
import com.yulys.jobsearch.interfaces.TripleStatusListener
import com.yulys.jobsearch.model.apiResponse.*
import com.yulys.jobsearch.utils.Constants
import com.yulys.jobsearch.utils.SessionManager
import com.yulys.jobsearch.utils.Utils
import com.yulys.jobsearch.viewModels.ApplicantStatusViewModel
import com.yulys.jobsearch.viewModels.JobApplicantsViewModel
import dagger.hilt.android.AndroidEntryPoint
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import javax.inject.Inject


@AndroidEntryPoint
class JobApplicantDetail : AppCompatActivity(), OnClickListener {
    private lateinit var binding: ActivityJobApplicantDetailBinding
    private lateinit var selectedStatus: String
    private var jobData: JobApplicantsData? = null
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

//    private val requestStoragePermissionLauncher =
//        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
//            if (isGranted) {
//                Toast.makeText(this, "Permission granted", Toast.LENGTH_SHORT).show()
//            } else {
//                Toast.makeText(this, "Permission denied", Toast.LENGTH_SHORT).show()
//            }
//        }

    val allFileManageResult = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()) { result: ActivityResult ->
        if (result.resultCode == Activity.RESULT_OK) {
            //  you will get result here in result.data
            result.data?.let {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    if (Environment.isExternalStorageManager()) {
                        // perform action when allow permission success
                    } else {
                        Toast.makeText(this, "Allow permission for storage access!", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        }
    }

    private val requestStoragePermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
            var allGranted = false
            for (permission in permissions) {
                if (!permission.value) {
                    allGranted = false
                }
            }
            if (allGranted){
                Toast.makeText(this, "permission granted", Toast.LENGTH_SHORT).show()
            }else {
                Toast.makeText(this, "permission denied", Toast.LENGTH_SHORT).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityJobApplicantDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        intent?.let {
            type = it.getStringExtra("type")
            if (type != "job") {
                jobData = it.getParcelableExtra("userModel") as JobApplicantsData?
                applicantPosition = it.getIntExtra("applicantPosition", 0)
                jobID = it.getIntExtra("jobId", 0)
                jobApplicantID = jobData?.let { jobData -> jobData.id }!!
            }else{
                jobID = it.getIntExtra("jobId", 0)
                jobApplicantID = it.getIntExtra("job_applicant", 0)
                val jobMap: MutableMap<String, Any> = HashMap()
                jobMap["status"] = "New Job"
                val json = Gson().toJson(jobMap)
                val requestBody: RequestBody = json.toRequestBody("application/json".toMediaTypeOrNull())
                viewModelforNotification.applicantStatus(sessionManager.getValue(SessionManager.tokenKey), jobApplicantID, requestBody)
            }
        }
        init()
        initViewModel()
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
        setStatusSpinner()
        if (type == "job"){
            viewModelforNotification.applicantResponse.observe(this) {
                if (it.status == 200){
                    jobData = it.data
                    Log.d("User Applicant Response", it.data.toString())
                    resume = it.data.resume?.let { it }.toString()
                        it.data.users?.let { user ->
                            if (user.file_url != null){
                                Glide.with(this)
                                    .load(user.file_url)
                                    .placeholder(R.drawable.profile)
                                    .into(binding.applicantPic)
                            }
                            binding.applicantName.text = "${user.first_name} ${user.last_name}"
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

                    /** function to set already selected applicant status*/
                    it.data.status?.let {
                        isSettingPrevious = true
                        when (it) {
                            "pending_processing" -> binding.spinnerStatus.setSelection(1)
//                            "completed" -> binding.spinnerStatus.setSelection(2)
                            "selected" -> binding.spinnerStatus.setSelection(2)
                            "not_selected" -> binding.spinnerStatus.setSelection(3)
                            "withdrawn" ->{
                                binding.spinnerStatus.visibility = GONE
                                binding.dropDownIcon.visibility = GONE
                                binding.aboveSpinnerText.visibility = VISIBLE
                                binding.btnLeft.visibility = GONE
                                binding.btnRight.visibility = GONE

                            }
                        }
                        previousApplicantStatus = it
                        isSettingPrevious = false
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

                    binding.answerRecycler.layoutManager = LinearLayoutManager(this)
                    answerAdapter = AnswersAdapter(answerList)
                    binding.answerRecycler.adapter = answerAdapter
                }
            }
        } else {
            jobData?.let { job ->
                resume = job.resume?.let { it }.toString()
                job.users?.let { user ->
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

                /** function to set already selected applicant status*/
                job.status?.let {
                    isSettingPrevious = true
                    when (it) {
                        "pending_processing" -> binding.spinnerStatus.setSelection(1)
//                        "completed" -> binding.spinnerStatus.setSelection(2)
                        "selected" -> binding.spinnerStatus.setSelection(2)
                        "not_selected" -> binding.spinnerStatus.setSelection(3)
                        "withdrawn" ->{
                            binding.spinnerStatus.visibility = GONE
                            binding.dropDownIcon.visibility = GONE
                            binding.aboveSpinnerText.visibility = VISIBLE
                            binding.btnLeft.visibility = GONE
                            binding.btnRight.visibility = GONE

                        }
                    }
                    previousApplicantStatus = it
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

            binding.answerRecycler.layoutManager = LinearLayoutManager(this)
            answerAdapter = AnswersAdapter(answerList)
            binding.answerRecycler.adapter = answerAdapter
        }
    }

    private fun setStatusSpinner(){
        binding.spinnerStatus.adapter = MySpinnerAdapter(this, Constants.getSpinnerModel("applicantStatus", null, null))
        selectedStatus = Constants.applicantStatus[0]
        binding.spinnerStatus.onItemSelectedListener = object : AdapterView.OnItemSelectedListener{
            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) {

                if(binding.spinnerStatus.selectedItemPosition >= 0){
                    if (!isSettingPrevious){
                        val newStatus = Constants.applicantStatus[p2]
                        showConfirmationDialog(newStatus)
                    }

                }

            }

            override fun onNothingSelected(p0: AdapterView<*>?) {}
        }
    }
    private fun showConfirmationDialog(newStatus: String) {
        Log.d("Shopify", newStatus)
        if (newStatus != "Select Applicant Status"){
            val alertDialogBuilder = AlertDialog.Builder(this)
            alertDialogBuilder.apply {
                setMessage("Are you sure you want to set applicant status to $newStatus?")
                setPositiveButton("Yes") { dialog, which ->
                    when (newStatus) {
                        "Awaiting Review" -> setApplicantStatus("pending_processing")
//                        "Shortlist" -> setApplicantStatus("completed")
                        "Shortlist" -> setApplicantStatus("selected")
                        "Decline" -> setApplicantStatus("not_selected")
                    }
                }
                setNegativeButton("No") { dialog, which ->
                    isSettingPrevious = true
                    when (previousApplicantStatus) {
                        "pending_processing" -> binding.spinnerStatus.setSelection(1)
//                        "completed" -> binding.spinnerStatus.setSelection(2)
                        "selected" -> binding.spinnerStatus.setSelection(2)
                        "not_selected" -> binding.spinnerStatus.setSelection(3)
                    }
                    if (previousApplicantStatus.isEmpty()){
                        binding.spinnerStatus.setSelection(0)
                    }
                    isSettingPrevious = false
                }
                show()
            }
        }else{
            isSettingPrevious = true
            when (previousApplicantStatus) {
                "pending_processing" -> binding.spinnerStatus.setSelection(1)
//                "completed" -> binding.spinnerStatus.setSelection(2)
                "selected" -> binding.spinnerStatus.setSelection(2)
                "not_selected" -> binding.spinnerStatus.setSelection(3)
                else->{
                    binding.spinnerStatus.setSelection(0)
                }
            }
            isSettingPrevious = false
            Toast.makeText(this@JobApplicantDetail, "Please Select Application status", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setApplicantStatus(status: String){
        if (!isSettingPrevious){
            val paramsMap: MutableMap<String, Any> = HashMap()
            val jobMap: MutableMap<String, Any> = HashMap()
            jobMap["status"] = status
            paramsMap["applied_job"] = jobMap
            val json = Gson().toJson(paramsMap)
            val requestBody: RequestBody = json.toRequestBody("application/json".toMediaTypeOrNull())

            ApplicantStatus(sessionManager.getValue(SessionManager.tokenKey),
                jobApplicantID,
                requestBody,
                object : StatusListener {
                    override fun onStatus(status: Pair<String, String>) {
                        if (status.first == "200"){
                            applicantStatus = status.second
                            previousApplicantStatus = status.second
                        }else {
                            Toast.makeText(this@JobApplicantDetail, status.second, Toast.LENGTH_SHORT).show()
                        }
                    }
                }).show(supportFragmentManager, "ApplicantStatus")
        }
    }

    private fun setOnClick(){
        binding.backBtn.setOnClickListener(this)
        binding.btnRight.setOnClickListener(this)
        binding.btnLeft.setOnClickListener(this)
        binding.applicantPic.setOnClickListener(this)

        onBackPressedDispatcher.addCallback(this /* lifecycle owner */) {
            if (type == "job"){
                var resultIntent: Intent? = null
                resultIntent = Intent(this@JobApplicantDetail, EmployerMain::class.java)
                startActivity(resultIntent)
            } else if (applicantStatus.isNotEmpty()) {
                val returnIntent = Intent()
                returnIntent.putExtra("status", applicantStatus)
                returnIntent.putExtra("position", applicantPosition)
                setResult(RESULT_OK, returnIntent)
            }
            finish()
        }
    }

//    private fun checkPermission(): Boolean {
//        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
//            ContextCompat.checkSelfPermission(this,
//                Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED
//        }else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
//            Environment.isExternalStorageManager()
//        } else {
//            val result = ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
//            val result1 = ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
//            result == PackageManager.PERMISSION_GRANTED && result1 == PackageManager.PERMISSION_GRANTED
//        }
//    }
//
//    private fun requestStoragePermission() {
//        if (shouldShowRequestPermissionRational()) {
//            MyAlertDialogs.showDialog(this,
//                "Permission Needed",
//                "Storage Permission is needed to get download document in your phone",
//                "ok", "", object : AlertDialogListener {
//                    override fun onNegativeClick() {}
//                    override fun onPositiveClick() {
//                        val permission = storagePermissions()
//                        if (permission != null)
//                            requestStoragePermissionLauncher.launch(permission)
//                    }
//                })
//        } else {
//            val permission = storagePermissions()
//            if (permission != null)
//                requestStoragePermissionLauncher.launch(permission)
//        }
//    }
//
//    private fun shouldShowRequestPermissionRational(): Boolean {
//        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
//            ActivityCompat.shouldShowRequestPermissionRationale(this,
//                Manifest.permission.READ_MEDIA_IMAGES)
//        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
//            ActivityCompat.shouldShowRequestPermissionRationale(this,
//                Manifest.permission.MANAGE_EXTERNAL_STORAGE)
//        } else {
//            ActivityCompat.shouldShowRequestPermissionRationale(this,
//                Manifest.permission.READ_EXTERNAL_STORAGE)
//                    && ActivityCompat.shouldShowRequestPermissionRationale(this,
//                Manifest.permission.WRITE_EXTERNAL_STORAGE)
//        }
//    }
//
//    private fun storagePermissions(): Array<String>? {
//        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
//            arrayOf(Manifest.permission.READ_MEDIA_IMAGES)
//        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
//            try {
//                val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
//                intent.addCategory("android.intent.category.DEFAULT")
//                intent.data = Uri.parse(String.format("package:%s", applicationContext.packageName))
//                allFileManageResult.launch(intent)
//            } catch (e: Exception) {
//                val intent = Intent()
//                intent.action = Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION
//                allFileManageResult.launch(intent)
//            }
//            return null
//        } else {
//            //below android 11
//            arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE)
//        }
//    }

    /**
     * function to initialize view model listeners
     * */
    private fun initViewModel(){
        viewModel.applicantDetailResponse.observe(this) {
            if (it.status == 200) {

                it.data?.let { data ->
                    if (data.isNotEmpty() && data[0].answers != null) {
                        if (data[0].answers!!.isNotEmpty()){
                            binding.answerRecycler.layoutManager = LinearLayoutManager(this)
                            answerAdapter = AnswersAdapter(data[0].answers as MutableList<Answers>)
                            binding.answerRecycler.adapter = answerAdapter
                            binding.answerRecycler.visibility = View.VISIBLE
//                            answerAdapter.updateList(data[0].answers as MutableList<Answers>)
                        }else {
                            binding.answerRecycler.visibility = View.GONE
                        }
                    }else {
                        Toast.makeText(this, "data is empty or answer is null", Toast.LENGTH_SHORT).show()
                    }
                }
            }else {
                Toast.makeText(this, it.message, Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.errorMessage.observe(this) {
            Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
        }

        viewModel.loading.observe(this) {
            if (it) {
                if (!loadingDialog.isAdded()) {
                    loadingDialog.show(supportFragmentManager, "LoadingDialogJobApplicantDetails")
                }
            } else if (loadingDialog.isAdded()){
                loadingDialog.dismiss()
            }
        }

        viewModel.applicantDetail(sessionManager.getValue(SessionManager.tokenKey), jobApplicantID)
    }

    /**
     * function to remove view model callback listeners
     * */
    private fun removeViewModelListeners(){
        viewModel.applicantDetailResponse.removeObservers(this)
        viewModel.errorMessage.removeObservers(this)
        viewModel.loading.removeObservers(this)
    }

    /**
     * function to call create conversation Api
     * */
    private fun callCreateConversationApi(jobApplicantsData: JobApplicantsData?) {
        jobApplicantsData?.let {
            val paramsMap: MutableMap<String, Any> = HashMap()
            paramsMap["user_id"] = jobApplicantsData.users?.id.toString()
            paramsMap["job_id"] = jobID.toString()
            paramsMap["name"] = jobApplicantsData.users?.first_name.toString()

            val json = Gson().toJson(paramsMap)
            val requestBody: RequestBody = json.toRequestBody("application/json".toMediaTypeOrNull())
            CreateChatClass(sessionManager.getValue(SessionManager.tokenKey),
                requestBody,
                object : TripleStatusListener {
                    override fun onStatus(status: Triple<String, String, String>) {
                        if (status.first == "200"){
                            val intent = Intent(this@JobApplicantDetail, ChatScreen::class.java)
                            intent.putExtra("title", status.third)
                            intent.putExtra("conversationId", status.second.toInt())
                            startActivity(intent)
                        }else {
                            Toast.makeText(this@JobApplicantDetail, status.second, Toast.LENGTH_SHORT).show()
                        }
                    }
                }).show(supportFragmentManager, "ApplicantStatus")
        }
    }


    override fun onClick(p0: View?) {
        when(p0?.id){
            R.id.backBtn -> {
                if (type == "job"){
                    var resultIntent: Intent? = null
                    resultIntent = Intent(this@JobApplicantDetail, EmployerMain::class.java)
                    startActivity(resultIntent)
                }else if (applicantStatus.isNotEmpty()) {
                    val returnIntent = Intent()
                    returnIntent.putExtra("status", applicantStatus)
                    returnIntent.putExtra("position", applicantPosition)
                    setResult(RESULT_OK, returnIntent)
                }
                finish()
            }
            R.id.btnRight -> {
                if (resume.isNotEmpty()){
                    when(resume){
                        Constants.resumeType[0] ->{ // show yulys resume on web
                            val resume = jobData?.let {
                                it.users?.let { user -> user.yulys_resume }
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
                                }
                                catch (e: SecurityException) {
                                    Toast.makeText(this@JobApplicantDetail, "Permission denied to open the link", Toast.LENGTH_SHORT).show()
                                } catch (e: IllegalArgumentException) {
                                    Toast.makeText(this@JobApplicantDetail, "Invalid URL", Toast.LENGTH_SHORT).show()
                                } catch (e: Exception) {
                                    Toast.makeText(this@JobApplicantDetail, "Unable to open link", Toast.LENGTH_SHORT).show()
                                }
                            }else {
                                Toast.makeText(this@JobApplicantDetail, "resume link not found", Toast.LENGTH_SHORT).show()
                            }
                        }
                        Constants.resumeType[1] ->{ // download resume in phone
                            val resume = jobData?.let { it.cv_url }
                            resume?.let {
                                Toast.makeText(this@JobApplicantDetail, "downloading started", Toast.LENGTH_SHORT).show()
                                Utils.downloadFile(this, resume)
                            }
                        }
                        else -> {
                            Toast.makeText(this@JobApplicantDetail, "getting different resume type or resume is null", Toast.LENGTH_SHORT).show()
                        }
                    }
                }else {
                    Toast.makeText(this@JobApplicantDetail, "empty resume", Toast.LENGTH_SHORT).show()
                }
            }

            R.id.btnLeft -> {
                callCreateConversationApi(jobData)
            }
            R.id.applicantPic ->{
                jobData!!.users?.let { user ->
                    if (user.file_url != null) {
                        val intent = Intent(this, FullSizeImage::class.java)
                        intent.putExtra("imageUri", Uri.parse(user.file_url))
                        startActivity(intent)
                    }
                }
            }
        }
    }
}