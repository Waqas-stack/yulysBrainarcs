package com.yulys.jobsearch.activities.resume

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.view.View.OnClickListener
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.flexbox.AlignItems
import com.google.android.flexbox.FlexDirection
import com.google.android.flexbox.FlexboxLayoutManager
import com.google.android.flexbox.JustifyContent
import com.yulys.jobsearch.R
import com.yulys.jobsearch.activities.JobDetail
import com.yulys.jobsearch.adapters.*
import com.yulys.jobsearch.databinding.ActivityBuildResumeBinding
import com.yulys.jobsearch.importantFunctions.LoadingDialog
import com.yulys.jobsearch.interfaces.ItemClickListener
import com.yulys.jobsearch.interfaces.StatusListener
import com.yulys.jobsearch.model.apiResponse.*
import com.yulys.jobsearch.utils.Constants
import com.yulys.jobsearch.utils.SessionManager
import com.yulys.jobsearch.viewModels.UserViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class BuildResume : AppCompatActivity(), OnClickListener {
    private lateinit var binding: ActivityBuildResumeBinding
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
    private lateinit var myUser: User
    @Inject
    lateinit var sessionManager: SessionManager
    @Inject
    lateinit var loadingDialog: LoadingDialog
    private val viewModel: UserViewModel by viewModels()
    private var jobData: JobData? = null

    val startForEdit = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()) { result: ActivityResult ->
        if (result.resultCode == Activity.RESULT_OK) {
            //  you will get result here in result.data
            result.data?.let {
                val user = it.getParcelableExtra("user") as User?
                val type = it.getStringExtra("type")
                user?.let { userData ->
                    when(type){
                        "education" -> {
                            educationList.clear()
                            educationList = userData.education as MutableList<Education>
                            educationAdapter.updateList(educationList)
                        }
                        "experience" ->{
                            experienceList.clear()
                            experienceList = userData.work_experience as MutableList<Experience>
                            experienceAdapter.updateList(experienceList)
                        }
                        "certificate" -> {
                            certificationList.clear()
                            certificationList = userData.certification as MutableList<Certification>
                            certificationAdapter.updateList(certificationList)
                        }
                        "project" -> {
                            projectList.clear()
                            projectList = userData.project as MutableList<Projects>
                            projectsAdapter.updateList(projectList)
                        }
                        "publication" ->{
                            awardsList.clear()
                            awardsList = userData.publication as MutableList<Publications>
                            awardsAndPublicationAdapter.updateList(awardsList)
                        }
                        "skills" ->{
                            myUser = userData
                            skillList.clear()
                            skillList = userData.userskill as MutableList<Skills>
                            skillsAdapter.updateList(skillList)
                        }
                        "language" ->{
                            myUser = userData
                            languageList.clear()
                            languageList = userData.language as MutableList<Languages>
                            languageAdapter.updateList(languageList)
                        }
                        "hobbies" ->{
                            myUser = userData
                            hobbiesList.clear()
                            hobbiesList = userData.hobby as MutableList<Hobbies>
                            hobbiesAdapter.updateList(hobbiesList)
                        }
                        "socialProfile" ->{
                            myUser = userData
                            socialProfileList.clear()
                            socialProfileList = userData.profile as MutableList<Profile>
                            if (socialProfileList.size > 0){
                                profileAdapter.updateList(mutableListOf(socialProfileList[socialProfileList.size -1]))
                            }else{
                                profileAdapter.updateList(socialProfileList)
                            }

                        }
                    }
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBuildResumeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        init()
        initViewModel()
        setOnClick()

        val showDownloadButton = intent.getStringExtra("downloadButton")
        jobData = intent.getParcelableExtra("jobData") as JobData?
        if (showDownloadButton == "hide") {
            val downloadButton = findViewById<TextView>(R.id.btnDownloadResume)
            downloadButton.text = "Submit"
//            downloadButton.isEnabled = false
        }


    }

    override fun onDestroy() {
        super.onDestroy()
        removeViewModelListeners()
    }

    private fun init(){
        binding.toolbar.title.text = resources.getString(R.string.buildProfessionalResume)
        educationList = mutableListOf()
        experienceList = mutableListOf()
        certificationList = mutableListOf()
        projectList = mutableListOf()
        awardsList = mutableListOf()
        skillList = mutableListOf()
        languageList = mutableListOf()
        hobbiesList = mutableListOf()
        socialProfileList = mutableListOf()

        binding.educationRecycler.layoutManager = LinearLayoutManager(this)
        educationAdapter = EducationAdapter(educationList, true)
        binding.educationRecycler.adapter = educationAdapter
        educationAdapter.itemClickListener = object : ItemClickListener{
            override fun onClick(position: Int) {
                val intent = Intent(this@BuildResume, EducationForm::class.java)
                intent.putExtra("education", educationList[position])
                startForEdit.launch(intent)
            }
        }

        binding.workExperienceRecycler.layoutManager = LinearLayoutManager(this)
        experienceAdapter = ExperienceAdapter(experienceList, true)
        binding.workExperienceRecycler.adapter = experienceAdapter
        experienceAdapter.itemClickListener = object : ItemClickListener{
            override fun onClick(position: Int) {
                val intent = Intent(this@BuildResume, ExperienceForm::class.java)
                intent.putExtra("experience", experienceList[position])
                startForEdit.launch(intent)
            }
        }

        binding.certificateRecycler.layoutManager = LinearLayoutManager(this)
        certificationAdapter = CertificateAdapter(certificationList, true)
        binding.certificateRecycler.adapter = certificationAdapter
        certificationAdapter.itemClickListener = object : ItemClickListener{
            override fun onClick(position: Int) {
                val intent = Intent(this@BuildResume, CertificateForm::class.java)
                intent.putExtra("certificate", certificationList[position])
                startForEdit.launch(intent)
            }
        }

        binding.projectRecycler.layoutManager = LinearLayoutManager(this)
        projectsAdapter = ProjectsAdapter(projectList, true)
        binding.projectRecycler.adapter = projectsAdapter
        projectsAdapter.itemClickListener = object : StatusListener{
            override fun onStatus(status: Pair<String, String>) {
                when(status.second){
                    "edit" -> {
                        val intent = Intent(this@BuildResume, ProjectForm::class.java)
                        intent.putExtra("project", projectList[status.first.toInt()])
                        startForEdit.launch(intent)
                    }
                    "showProject" -> {
                        val link = projectList[status.first.toInt()].project_url
                        link?.let {
                            if (it.contains("http")){
                                val uri: Uri = Uri.parse(it) // missing 'http://' will cause crashed
                                val intent = Intent(Intent.ACTION_VIEW, uri)
                                startActivity(intent)
                            }
                        }
                    }
                }
            }
        }

        binding.awardAndPublicationRecycler.layoutManager = LinearLayoutManager(this)
        awardsAndPublicationAdapter = AwardsAndPublicationAdapter(awardsList, true)
        binding.awardAndPublicationRecycler.adapter = awardsAndPublicationAdapter
        awardsAndPublicationAdapter.itemClickListener = object : ItemClickListener{
            override fun onClick(position: Int) {
                val intent = Intent(this@BuildResume, PublicationForm::class.java)
                intent.putExtra("publication", awardsList[position])
                startForEdit.launch(intent)
            }
        }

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

    private fun setOnClick(){
        binding.toolbar.backBtn.setOnClickListener(this)
        binding.educationAddBtn.setOnClickListener(this)
        binding.workExperienceAddBtn.setOnClickListener(this)
        binding.certificateAddBtn.setOnClickListener(this)
        binding.projectAddBtn.setOnClickListener(this)
        binding.awardAndPublicationAddBtn.setOnClickListener(this)
        binding.skillAddBtn.setOnClickListener(this)
        binding.languageAddBtn.setOnClickListener(this)
        binding.hobbiesAddBtn.setOnClickListener(this)
        binding.socialAddBtn.setOnClickListener(this)
        binding.btnDownloadResume.setOnClickListener(this)
    }

    /**
     * function to initialize view model listeners
     * */
    private fun initViewModel(){
        viewModel.userResponse.observe(this) {
            if (it.status == 200) {
                it.data?.let { data ->
                    if (data.isNotEmpty()) {
                        data[0].let { user ->
                            myUser = user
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
                            if (socialProfileList.size > 0){
                                profileAdapter.updateList(mutableListOf(socialProfileList[socialProfileList.size -1]))
                            }else{
                                profileAdapter.updateList(socialProfileList)
                            }
//                            profileAdapter.updateList(socialProfileList)
                        }
                    }else {
                        Toast.makeText(this, "user list is empty", Toast.LENGTH_SHORT).show()
                    }
                }

            } else {
                Toast.makeText(this, it.message, Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.errorMessage.observe(this) {
            Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
        }

        viewModel.loading.observe(this) { isLoading ->
            if (isLoading) {
                if (!loadingDialog.isAdded) {
                    loadingDialog.show(supportFragmentManager, "LoadingDialogChatBuilds")
                }
            } else {
                if (loadingDialog.isAdded) {
                    loadingDialog.dismiss()
                }
            }

        }

        viewModel.getUserDetail(sessionManager.getValue(SessionManager.tokenKey))
    }

    /**
     * function to remove view model callback listeners
     * */
    private fun removeViewModelListeners(){
        viewModel.userResponse.removeObservers(this)
        viewModel.errorMessage.removeObservers(this)
        viewModel.loading.removeObservers(this)
    }

    override fun onClick(p0: View?) {
        when(p0?.id){
            R.id.backBtn -> finish()
            R.id.educationAddBtn -> {
                val intent = Intent(this, EducationForm::class.java)
                startForEdit.launch(intent)
            }
            R.id.workExperienceAddBtn -> {
                val intent = Intent(this, ExperienceForm::class.java)
                startForEdit.launch(intent)
            }
            R.id.certificateAddBtn -> {
                val intent = Intent(this, CertificateForm::class.java)
                startForEdit.launch(intent)
            }
            R.id.projectAddBtn -> {
                val intent = Intent(this, ProjectForm::class.java)
                startForEdit.launch(intent)
            }
            R.id.awardAndPublicationAddBtn -> {
                val intent = Intent(this, PublicationForm::class.java)
                startForEdit.launch(intent)
            }
            R.id.skillAddBtn -> {
                if (this::myUser.isInitialized) {
                    val intent = Intent(this, SkillForm::class.java)
                    intent.putExtra("skills", myUser)
                    startForEdit.launch(intent)
                }else {
                    // Handle the case where myUser is not initialized
                    Toast.makeText(this, "User information not available", Toast.LENGTH_SHORT).show()
                }
            }
            R.id.languageAddBtn -> {
                if (this::myUser.isInitialized) {
                    val intent = Intent(this, LanguageForm::class.java)
                    intent.putExtra("language", myUser)
                    startForEdit.launch(intent)
                }else {
                    // Handle the case where myUser is not initialized
                    Toast.makeText(this, "User information not available", Toast.LENGTH_SHORT).show()
                }
            }
            R.id.hobbiesAddBtn -> {
                if (this::myUser.isInitialized) {
                    val intent = Intent(this, HobbiesForm::class.java)
                    intent.putExtra("hobbies", myUser)
                    startForEdit.launch(intent)
                }else {
                    // Handle the case where myUser is not initialized
                    Toast.makeText(this, "User information not available", Toast.LENGTH_SHORT).show()
                }
            }
            R.id.socialAddBtn -> {
                if (this::myUser.isInitialized) {
                    val intent = Intent(this, SocialProfileForm::class.java)
                    intent.putExtra("socialProfile", myUser)
                    startForEdit.launch(intent)
                }else {
                    // Handle the case where myUser is not initialized
                    Toast.makeText(this, "User information not available", Toast.LENGTH_SHORT).show()
                }
            }
            R.id.btnDownloadResume -> {
                val downloadButton = findViewById<TextView>(R.id.btnDownloadResume)
                if( downloadButton.text=="Submit"){
                    if (this::myUser.isInitialized) {
                        if(myUser.is_completed!! && this::educationList.isInitialized && this::experienceList.isInitialized && this::skillList.isInitialized && this::socialProfileList.isInitialized  && educationList.size>0 && experienceList.size>0 && skillList.size>0 && socialProfileList.size>0){
                            Toast.makeText(this, "Apply again", Toast.LENGTH_SHORT).show()
                            val intent = Intent(this, JobDetail::class.java)
                            intent.putExtra("jobData", jobData)
                            startForEdit.launch(intent)
                        }
                        else if (this::educationList.isInitialized && this::experienceList.isInitialized && this::skillList.isInitialized && this::socialProfileList.isInitialized  && educationList.size>0 && experienceList.size>0 && skillList.size>0 && socialProfileList.size>0){
                            Toast.makeText(this, "please complete your profile", Toast.LENGTH_SHORT).show()
                        }
                        else{
                            Toast.makeText(this, "please complete your resume", Toast.LENGTH_SHORT).show()

                        }
                    }
                    return
                }
                if (this::myUser.isInitialized) {
//                    val intent = Intent(Intent.ACTION_VIEW)
//                    intent.data = Uri.parse("${Constants.baseUrl}/yulys_resume/${myUser.id}")
//                    intent.setPackage("com.android.chrome") // Explicitly set Chrome package
//                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
//                    if (intent.resolveActivity(packageManager) != null) {
//                        startActivity(intent)
//                    } else {
//                        // If Chrome is not installed, open the link in the default browser
//                        intent.setPackage(null)
//                        startActivity(intent)
//                    }

                    val url = "${Constants.baseUrl}/yulys_resume/${myUser.id}"
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                    intent.setPackage("com.android.chrome")
//                    if (intent.resolveActivity(packageManager) != null) {
//                        startActivity(intent)
//                    } else {
//                        intent.setPackage(null)
//                        try {
//                            startActivity(intent)
//                        } catch (e: ActivityNotFoundException) {
//                            Toast.makeText(this, "No browser found to open the link", Toast.LENGTH_SHORT).show()
//                        }
//                    }
                    try {
                        if (intent.resolveActivity(packageManager) != null) {
                            startActivity(intent)
                        } else{
                            intent.setPackage(null)
                            startActivity(intent)
                        }
                    }catch (e: SecurityException) {
                        Toast.makeText(this, "Permission denied to open the link", Toast.LENGTH_SHORT).show()
                    } catch (e: IllegalArgumentException) {
                        Toast.makeText(this, "Invalid URL", Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        Toast.makeText(this, "Unable to open link", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    // Handle the case where myUser is not initialized
                    Toast.makeText(this, "User information not available", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}