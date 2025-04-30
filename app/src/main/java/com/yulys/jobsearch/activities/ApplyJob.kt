package com.yulys.jobsearch.activities

import android.R.attr.description
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.View.OnClickListener
import android.widget.EditText
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.flexbox.AlignItems
import com.google.android.flexbox.FlexDirection
import com.google.android.flexbox.FlexboxLayoutManager
import com.google.android.flexbox.JustifyContent
import com.google.gson.Gson
import com.yulys.jobsearch.R
import com.yulys.jobsearch.activities.resume.BuildResume
import com.yulys.jobsearch.adapters.AwardsAndPublicationAdapter
import com.yulys.jobsearch.adapters.CertificateAdapter
import com.yulys.jobsearch.adapters.EducationAdapter
import com.yulys.jobsearch.adapters.ExperienceAdapter
import com.yulys.jobsearch.adapters.HobbiesAdapter
import com.yulys.jobsearch.adapters.LanguageAdapter
import com.yulys.jobsearch.adapters.ProjectsAdapter
import com.yulys.jobsearch.adapters.QuestionAnswerAdapter
import com.yulys.jobsearch.adapters.SocialProfileAdapter
import com.yulys.jobsearch.adapters.UserSkillsAdapter
import com.yulys.jobsearch.databinding.ActivityApplyJobBinding
import com.yulys.jobsearch.dialogs.MyAlertDialogs
import com.yulys.jobsearch.importantFunctions.LoadingDialog
import com.yulys.jobsearch.interfaces.AlertDialogListener
import com.yulys.jobsearch.model.apiResponse.Certification
import com.yulys.jobsearch.model.apiResponse.Education
import com.yulys.jobsearch.model.apiResponse.Experience
import com.yulys.jobsearch.model.apiResponse.Hobbies
import com.yulys.jobsearch.model.apiResponse.JobData
import com.yulys.jobsearch.model.apiResponse.Languages
import com.yulys.jobsearch.model.apiResponse.Profile
import com.yulys.jobsearch.model.apiResponse.Projects
import com.yulys.jobsearch.model.apiResponse.Publications
import com.yulys.jobsearch.model.apiResponse.Questions
import com.yulys.jobsearch.model.apiResponse.Skills
import com.yulys.jobsearch.utils.Constants
import com.yulys.jobsearch.utils.SessionManager
import com.yulys.jobsearch.utils.Utils
import com.yulys.jobsearch.viewModels.ApplyJobViewModel
import com.yulys.jobsearch.viewModels.UserViewModel
import dagger.hilt.android.AndroidEntryPoint
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import javax.inject.Inject


@AndroidEntryPoint
class ApplyJob : AppCompatActivity(), OnClickListener {
    private lateinit var binding: ActivityApplyJobBinding
    private var myPdfPath: String = ""
    private var isPdfResume = false
    private var showUserDetailLay = false
    private var isProfileCompleted = false
//    private var jobId = 0
//    private var jobSlug = ""
    private var jobData: JobData? = null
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

    private lateinit var questionList: MutableList<Questions>
    private lateinit var questionAnswerAdapter: QuestionAnswerAdapter
    @Inject
    lateinit var sessionManager: SessionManager
    @Inject
    lateinit var loadingDialog: LoadingDialog
    private val viewModel: ApplyJobViewModel by viewModels()
    private val userViewModel: UserViewModel by viewModels()

    private val pdfLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.let {
                val pdfUri: Uri? = it.data
                pdfUri?.let { uri ->
                    val fileName = Utils.getPdfFileName(this, uri)
                    val fileExtension = Utils.getFileExtension(fileName)
                    if (fileExtension == "doc" || fileExtension == "docx" || fileExtension == "pdf") {
                        binding.optionLay.visibility = View.GONE
                        binding.pdfLay.visibility = View.VISIBLE
                        binding.btnSubmit.visibility = View.VISIBLE
                        binding.toolbar.title.text = resources.getText(R.string.continueApplyForThisJob)
                        binding.pdfName.text = fileName
                        myPdfPath = Utils.getPathFromUri(this, uri, fileExtension).toString()
                    }else {
                        Toast.makeText(this, "please select document only", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    private val requestStoragePermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                selectPDF()
            } else {
                Toast.makeText(this, "Permission denied", Toast.LENGTH_SHORT).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityApplyJobBinding.inflate(layoutInflater)
        setContentView(binding.root)

//        intent.extras?.let {
//            jobId = it.getInt("jobId")
//            jobSlug = it.getString("jobSlug", "")
//        }
        intent?.let {
            jobData = it.getParcelableExtra("jobData") as JobData?
        }
        init()
        initViewModel()
        initUserDetailViewModel()
        setOnClick()
    }

    override fun onDestroy() {
        super.onDestroy()
        removeViewModelListener()
        removeUserViewModelListeners()
    }

    private fun init(){
        binding.toolbar.title.text = resources.getText(R.string.howWouldYouLikeToApply)

        educationList = mutableListOf()
        experienceList = mutableListOf()
        certificationList = mutableListOf()
        projectList = mutableListOf()
        awardsList = mutableListOf()
        skillList = mutableListOf()
        languageList = mutableListOf()
        hobbiesList = mutableListOf()
        socialProfileList = mutableListOf()

        questionList = mutableListOf()
        questionList = jobData?.questions as MutableList<Questions>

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

        jobData?.let { job ->
            if (job.questions.size > 0) {
                binding.questionRecycler.visibility = View.VISIBLE
                binding.questionRecycler.layoutManager = LinearLayoutManager(this)
                questionAnswerAdapter = QuestionAnswerAdapter(job.questions)
                binding.questionRecycler.adapter = questionAnswerAdapter
            }
        }
    }

    private fun setOnClick(){
        binding.toolbar.backBtn.setOnClickListener(this)
        binding.uploadCVImg.setOnClickListener(this)
        binding.crossIcon.setOnClickListener(this)
        binding.btnSubmit.setOnClickListener(this)
        binding.buildCVImg.setOnClickListener(this)
    }

    private fun selectPDF() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT)
        intent.type = "application/*"
        pdfLauncher.launch(intent)
    }

    private fun requestStoragePermission() {
        if (Utils.shouldShowRequestPermissionRational(this)) {
            MyAlertDialogs.showDialog(this,
                "Permission Needed",
                "Storage Permission is needed to get pdf document from your phone",
                "ok", "", object : AlertDialogListener{
                    override fun onNegativeClick() {}
                    override fun onPositiveClick() {
                        requestStoragePermissionLauncher.launch(Utils.storagePermissions()[0])
                    }
                })

        } else {
            requestStoragePermissionLauncher.launch(Utils.storagePermissions()[0])
        }
    }

    private fun applyToJob(){

        Constants.appliedJobID = jobData?.id!!
        val jobId: RequestBody = jobData?.id.toString().toRequestBody("text/plain".toMediaTypeOrNull())

        if (isPdfResume) {
            val updateResume: RequestBody = "update_resume".toRequestBody("text/plain".toMediaTypeOrNull())

            val params: HashMap<String, RequestBody> = HashMap()
            params["answer[resume]"] = updateResume
            params["id"] = jobId
            if (questionList.size > 0){
//                for (i in 0 until questionList.size) {
//                    val view: View = binding.questionRecycler.getChildAt(i)
//                    val editAnswer = view.findViewById(R.id.editAnswer) as EditText
//                    val answer = editAnswer.text.toString()
//                    Log.d("afafvafvaf", "$i: $answer")
//
//                    val id = questionList[i].id
//
//                    params["job_questions[{$id}}][question_id]"] = id.toString().toRequestBody("text/plain".toMediaTypeOrNull())
//                    params["job_questions[{$id}}][body]"] = answer.toRequestBody("text/plain".toMediaTypeOrNull())
//                }
                val adapter = binding.questionRecycler.adapter
                if (adapter != null) {
                    for (i in questionList.indices) {
                        // Check if the position is valid and the view is not null
                        val viewHolder = binding.questionRecycler.findViewHolderForAdapterPosition(i)
                        if (viewHolder != null) {
                            val itemView = viewHolder.itemView
                            val editAnswer = itemView.findViewById<EditText>(R.id.editAnswer)
                            val answer = editAnswer?.text.toString()
                            Log.d("answer ", "$i: $answer")

                            val id = questionList[i].id

                            params["job_questions[{$id}}][question_id]"] = id.toString().toRequestBody("text/plain".toMediaTypeOrNull())
                            params["job_questions[{$id}}][body]"] = answer.toRequestBody("text/plain".toMediaTypeOrNull())
                        } else {
                            Log.e("ApplyJob", "ViewHolder at position $i is null")
                        }
                    }
                } else {
                    Log.e("ApplyJob", "Adapter is null")
                }
            }

            var filePart: MultipartBody.Part? = null
            if (myPdfPath != "") {
                val fileRequestBody = File(myPdfPath).asRequestBody("application/*".toMediaTypeOrNull())
                filePart = MultipartBody.Part.createFormData("answer[updated_cv]", File(myPdfPath).name, fileRequestBody)
            }
            viewModel.applyToJobWithCV(sessionManager.getValue(SessionManager.tokenKey), jobData?.slug.toString(), filePart, params)
        }else {
            val paramsMap: MutableMap<String, Any> = HashMap()
            val answer: MutableMap<String, Any> = HashMap()
            answer["resume"] = "yulys_resume"

            paramsMap["answer"] = answer
            paramsMap["id"] = jobData?.id.toString()
            paramsMap["job_questions"] = getAnswerFromQuestionAdapter()

            val json = Gson().toJson(paramsMap)
            val request: RequestBody = RequestBody.create("application/json".toMediaTypeOrNull(), json)
            viewModel.applyToJobWithYulysResume(sessionManager.getValue(SessionManager.tokenKey), jobData?.slug.toString(), request)
        }

    }

    /**
     * function to initialize view model listeners
     * */
    fun initViewModel(){
        viewModel.applyJobResponse.observe(this) {
            Toast.makeText(this, it.message, Toast.LENGTH_SHORT).show()
            if (it.status == 200) {
                finish()
            }
        }

        viewModel.errorMessage.observe(this) {
            Toast.makeText(this, "$it", Toast.LENGTH_SHORT).show()
        }

        viewModel.loading.observe(this) {
            if (it) {
                if (!loadingDialog.isAdded()) {
                    loadingDialog.show(supportFragmentManager, "LoadingDialogApplyChat")
                }
            } else if (loadingDialog.isAdded()){
                loadingDialog.dismiss()
            }
        }
    }

    /**
     * function to remove view model listeners
     * */
    fun removeViewModelListener(){
        viewModel.applyJobResponse.removeObservers(this)
        viewModel.errorMessage.removeObservers(this)
        viewModel.loading.removeObservers(this)
    }

    /**
     * function to initialize user detail view model listeners
     * */
    private fun initUserDetailViewModel(){
        userViewModel.userResponse.observe(this) {
            if (it.status == 200) {
                it.data?.let { data ->
                    if (data.isNotEmpty()) {
                        data[0].let { user ->

                            binding.email.text = user.email
                            binding.phone.text = "${user.mobile_code} ${user.mobile}"
                            binding.location.text = "${user.city} ${user.country}"
                            binding.gender.text = user.gender
                            isProfileCompleted = user.is_completed!!
                            educationList = user.education as MutableList<Education>
                            experienceList = user.work_experience as MutableList<Experience>
                            certificationList = user.certification as MutableList<Certification>
                            projectList = user.project as MutableList<Projects>
                            awardsList = user.publication as MutableList<Publications>
                            skillList = user.userskill as MutableList<Skills>
                            languageList = user.language as MutableList<Languages>
                            hobbiesList = user.hobby as MutableList<Hobbies>
                            socialProfileList = user.profile as MutableList<Profile>

                            educationAdapter.updateList(educationList)
                            experienceAdapter.updateList(experienceList)
                            certificationAdapter.updateList(certificationList)
                            projectsAdapter.updateList(projectList)
                            awardsAndPublicationAdapter.updateList(awardsList)
                            skillsAdapter.updateList(skillList)
                            languageAdapter.updateList(languageList)
                            hobbiesAdapter.updateList(hobbiesList)
                            profileAdapter.updateList(socialProfileList)
                        }
                    }else {
                        Toast.makeText(this, "user list is empty", Toast.LENGTH_SHORT).show()
                    }
                }

            } else {
                Toast.makeText(this, it.message, Toast.LENGTH_SHORT).show()
            }
        }

        userViewModel.errorMessage.observe(this) {
            Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
        }

        userViewModel.loading.observe(this) { isLoading ->
//            if (isLoading) {
//                loadingDialog.show(supportFragmentManager, "LoadingDialogApplyChat")
//            } else {
//                loadingDialog.dismiss()
//            }
            if (isLoading) {
                if (!loadingDialog.isAdded()) {
                    loadingDialog.show(supportFragmentManager, "LoadingDialogApplyJob")
                }
            } else if (loadingDialog.isAdded()){
                loadingDialog.dismiss()
            }
        }

        userViewModel.getUserDetail(sessionManager.getValue(SessionManager.tokenKey))
    }

    /**
     * function to remove user detail view model callback listeners
     * */
    private fun removeUserViewModelListeners(){
        userViewModel.userResponse.removeObservers(this)
        userViewModel.errorMessage.removeObservers(this)
        userViewModel.loading.removeObservers(this)
    }

    /**
     * function to show user detail layout & hide apply options
     * */
    private fun showNestedDetailLay(){
        showUserDetailLay = true
        binding.toolbar.title.text = resources.getText(R.string.reviewYourApplication)
        binding.optionLay.visibility = View.GONE
        binding.pdfLay.visibility = View.GONE
        binding.nestedDetailLay.visibility = View.VISIBLE
        binding.btnSubmit.visibility = View.VISIBLE
    }

    /**
     * function to hide user detail layout & show apply options
     * */
    private fun hideNestedDetailLay(){
        showUserDetailLay = false
        binding.toolbar.title.text = resources.getText(R.string.howWouldYouLikeToApply)
        binding.optionLay.visibility = View.VISIBLE
        binding.pdfLay.visibility = View.GONE
        binding.nestedDetailLay.visibility = View.GONE
        binding.btnSubmit.visibility = View.GONE
    }

    private fun getAnswerFromQuestionAdapter(): MutableMap<String, Any>{
        val newQuestionsMap: MutableMap<String, Any> = HashMap()
        if (questionList.size > 0){
            for (i in 0 until questionList.size-1) {
                val view: View = binding.questionRecycler.getChildAt(i)
                val editAnswer = view.findViewById(R.id.editAnswer) as EditText
                val answer = editAnswer.text.toString()
                Log.d("afafvafvaf", "$i: $answer")

                val questionsInnerMap: MutableMap<String, Any> = HashMap()
                questionsInnerMap["question_id"] = questionList[i].id.toString()
                questionsInnerMap["body"] = answer
                newQuestionsMap["{${questionList[i].id}}"] = questionsInnerMap
            }
        }
        return newQuestionsMap

    }

    override fun onClick(p0: View?) {
        when(p0?.id){
            R.id.backBtn -> {
                if (showUserDetailLay){
                    hideNestedDetailLay()
                }else {
                    finish()
                }
            }
            R.id.crossIcon -> {
                binding.toolbar.title.text = resources.getText(R.string.howWouldYouLikeToApply)
                binding.optionLay.visibility = View.VISIBLE
                binding.pdfLay.visibility = View.GONE
                binding.btnSubmit.visibility = View.GONE
            }
            R.id.btnSubmit -> {
                applyToJob()
            }
            R.id.buildCVImg -> {
                if (isProfileCompleted) {
                    isPdfResume = false
                    showNestedDetailLay()
                }else {
                    val intent = Intent(this, BuildResume::class.java)
                    intent.putExtra("downloadButton", "hide")
                    intent.putExtra("jobData", jobData)
                    startActivity(intent)
                }
            }
            R.id.uploadCVImg -> {
                if (Utils.checkStoragePermissions(this)) {
                    isPdfResume = true
                    selectPDF()
                }else {
                    requestStoragePermission()
                }
            }
        }
    }
}