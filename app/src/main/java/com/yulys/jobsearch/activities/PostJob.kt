package com.yulys.jobsearch.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.View.OnClickListener
import android.view.inputmethod.EditorInfo
import android.widget.AdapterView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.flexbox.AlignItems
import com.google.android.flexbox.FlexDirection
import com.google.android.flexbox.FlexboxLayoutManager
import com.google.android.flexbox.JustifyContent
import com.google.gson.Gson
import com.yulys.jobsearch.R
import com.yulys.jobsearch.adapters.MySpinnerAdapter
import com.yulys.jobsearch.adapters.SkillsAdapter
import com.yulys.jobsearch.databinding.ActivityPostJobBinding
import com.yulys.jobsearch.importantFunctions.BookMarkClass
import com.yulys.jobsearch.importantFunctions.IndustryAndQuestionClass
import com.yulys.jobsearch.importantFunctions.LoadingDialog
import com.yulys.jobsearch.interfaces.IndustryAndQuestionListener
import com.yulys.jobsearch.interfaces.ItemClickListener
import com.yulys.jobsearch.interfaces.StatusListener
import com.yulys.jobsearch.model.apiResponse.IndustriesFull
import com.yulys.jobsearch.model.apiResponse.JobData
import com.yulys.jobsearch.model.apiResponse.Questions
import com.yulys.jobsearch.utils.Constants
import com.yulys.jobsearch.utils.SessionManager
import com.yulys.jobsearch.viewModels.PostJobViewModel
import dagger.hilt.android.AndroidEntryPoint
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody


@AndroidEntryPoint
class PostJob : AppCompatActivity(), OnClickListener {
    private var param1: String? = null
    private var param2: String? = null
    private lateinit var binding: ActivityPostJobBinding
    private lateinit var selectedWorkPlace: String
    private lateinit var selectedEmployment: String
    private lateinit var selectedIndustry: String
    private var selectedIndustryID = 0
    private lateinit var selectedCountry: String
    private lateinit var selectedStates: String
    private val viewModel: PostJobViewModel by viewModels()
    private val loadingDialog by lazy { LoadingDialog() }
    private lateinit var skillsList: MutableList<String>
    private lateinit var questionList: MutableList<String>
    private lateinit var industryList: MutableList<IndustriesFull>
    private lateinit var definedQuestionList: MutableList<Questions>
    private lateinit var skillsAdapter: SkillsAdapter
    private lateinit var previewSkillsAdapter: SkillsAdapter
    private lateinit var questionAdapter: SkillsAdapter
    private lateinit var previewQuestionAdapter: SkillsAdapter
    private val sessionManager by lazy { SessionManager(this) }
    private var jobData: JobData? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPostJobBinding.inflate(layoutInflater)
        setContentView(binding.root)

        intent?.let {
            jobData = it.getParcelableExtra("editModel") as JobData?
        }

        init()
        initViewModel()
        setOnClick()
        if (jobData != null){ // set old data for update
            binding.btnRight.text = resources.getString(R.string.update)
            setOldData()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        removeViewModelListeners()
    }

    private fun init(){
        binding.toolbar.title.text = resources.getString(R.string.postYulysJob)

        skillsList = mutableListOf()
        val layoutManager = FlexboxLayoutManager(this)
        layoutManager.flexDirection = FlexDirection.ROW
        layoutManager.justifyContent = JustifyContent.FLEX_START
        layoutManager.alignItems = AlignItems.FLEX_START
        binding.skillsRecycler.layoutManager = layoutManager
        skillsAdapter = SkillsAdapter(skillsList, true)
        binding.skillsRecycler.adapter = skillsAdapter
        skillsAdapter.itemListener = object : ItemClickListener{
            override fun onClick(position: Int) {
                skillsList.removeAt(position)
                skillsAdapter.notifyItemRemoved(position)
                skillsAdapter.notifyItemRangeChanged(position, skillsList.size)
                previewSkillsAdapter.notifyItemRemoved(position)
                previewSkillsAdapter.notifyItemRangeChanged(position, skillsList.size)
            }
        }

        val layoutManager2 = FlexboxLayoutManager(this)
        layoutManager2.flexDirection = FlexDirection.ROW
        layoutManager2.justifyContent = JustifyContent.FLEX_START
        layoutManager2.alignItems = AlignItems.FLEX_START
        binding.jobPreviewLay.skillRecycler.layoutManager = layoutManager2
        previewSkillsAdapter = SkillsAdapter(skillsList, false)
        binding.jobPreviewLay.skillRecycler.adapter = previewSkillsAdapter

        questionList = mutableListOf()
        binding.questionRecycler.layoutManager = LinearLayoutManager(this)
        questionAdapter = SkillsAdapter(questionList, true)
        binding.questionRecycler.adapter = questionAdapter
        questionAdapter.itemListener = object : ItemClickListener{
            override fun onClick(position: Int) {
                questionList.removeAt(position)
                questionAdapter.notifyItemRemoved(position)
                questionAdapter.notifyItemRangeChanged(position, questionList.size)
                previewQuestionAdapter.notifyItemRemoved(position)
                previewQuestionAdapter.notifyItemRangeChanged(position, questionList.size)
            }
        }

        binding.jobPreviewLay.previewQuestionRecycler.layoutManager = LinearLayoutManager(this)
        previewQuestionAdapter = SkillsAdapter(questionList, false)
        binding.jobPreviewLay.previewQuestionRecycler.adapter = previewQuestionAdapter


        setSpinners()
//        callIndustryAndQuestionApi()
    }

    private fun callIndustryAndQuestionApi(){
        val frags = IndustryAndQuestionClass(sessionManager.getValue(SessionManager.tokenKey),
            object : IndustryAndQuestionListener {
                override fun onStatus(industList: MutableList<IndustriesFull>, questionList: MutableList<Questions>) {
                    industryList = mutableListOf()
                    industryList = industList

                    definedQuestionList = mutableListOf()
                    definedQuestionList = questionList

                    binding.spinnerIndustry.adapter = MySpinnerAdapter(this@PostJob, Constants.getSpinnerModel("industry", industryList))
                    selectedIndustry = industryList[0].title.toString()
                    selectedIndustryID = industryList[0].id!!
                    binding.spinnerIndustry.onItemSelectedListener = object : AdapterView.OnItemSelectedListener{
                        override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) {

                            if(binding.spinnerIndustry.selectedItemPosition >= 0){
                                selectedIndustry = industryList[p2].title.toString()
                                selectedIndustryID = industryList[p2].id!!
                            }

                        }

                        override fun onNothingSelected(p0: AdapterView<*>?) {}
                    }
                }
            })
        frags.show(supportFragmentManager, "Industry&Question")
    }

    private fun setOnClick(){
        binding.btnLeft.setOnClickListener(this)
        binding.btnRight.setOnClickListener(this)
        binding.toolbar.backBtn.setOnClickListener(this)
        binding.jobPreviewLay.postJobPreview.setOnClickListener(this)
        binding.jobPreviewLay.editIcon.setOnClickListener(this)
        binding.jobPreviewLay.applicantEditIcon.setOnClickListener(this)

        binding.editSkill.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                if (binding.editSkill.text.isNotEmpty()) {
                    skillsList.add(binding.editSkill.text.trim().toString())
                    skillsAdapter.notifyItemInserted(skillsList.size)
                    previewSkillsAdapter.notifyItemInserted(skillsList.size)
                    binding.editSkill.setText("")
                }
                true
            }
            false
        }

        binding.editQuestion.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                if (binding.editQuestion.text.isNotEmpty()) {
                    questionList.add(binding.editQuestion.text.trim().toString())
                    questionAdapter.notifyItemInserted(questionList.size)
                    previewQuestionAdapter.notifyItemInserted(questionList.size)
                    binding.editQuestion.setText("")
                }
                true
            }
            false
        }
    }

    private fun setSpinners(){
        binding.spinnerWorkPlace.adapter = MySpinnerAdapter(this, Constants.getSpinnerModel("workplace", null))
        selectedWorkPlace = Constants.workPlaceTypes[0]
        binding.spinnerWorkPlace.onItemSelectedListener = object : AdapterView.OnItemSelectedListener{
            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) {

                if(binding.spinnerWorkPlace.selectedItemPosition >= 0){
                    when(Constants.workPlaceTypes[p2]){
                        "On Site" -> selectedWorkPlace = "on_site"
                        "Remote" -> selectedWorkPlace = "remote"
                        "Hybrid" -> selectedWorkPlace = "hybrid"
                    }
                }

            }

            override fun onNothingSelected(p0: AdapterView<*>?) {}
        }

        binding.spinnerEmployment.adapter = MySpinnerAdapter(this, Constants.getSpinnerModel("employment", null))
        selectedEmployment = Constants.employmentTypes[0]
        binding.spinnerEmployment.onItemSelectedListener = object : AdapterView.OnItemSelectedListener{
            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) {

                if(binding.spinnerEmployment.selectedItemPosition >= 0){
                    when(Constants.employmentTypes[p2]){
                        "Full Time" -> selectedEmployment = "full_time"
                        "Part Time" -> selectedEmployment = "part_time"
                        "Contract" -> selectedEmployment = "contract"
                        "Temporary" -> selectedEmployment = "temporary"
                        "Internship" -> selectedEmployment = "internship"
                        "Fresher" -> selectedEmployment = "fresher"
                    }
                }

            }

            override fun onNothingSelected(p0: AdapterView<*>?) {}
        }

        binding.spinnerIndustry.adapter = MySpinnerAdapter(this, Constants.getSpinnerModel("indus", null))
        selectedIndustry = Constants.industryTypes[0]
        binding.spinnerIndustry.onItemSelectedListener = object : AdapterView.OnItemSelectedListener{
            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) {

                if(binding.spinnerIndustry.selectedItemPosition >= 0){
                    selectedIndustry = Constants.industryTypes[p2]
                }

            }

            override fun onNothingSelected(p0: AdapterView<*>?) {}
        }

        binding.spinnerCountry.adapter = MySpinnerAdapter(this, Constants.getSpinnerModel("country", null))
        selectedCountry = Constants.country[0]
        binding.spinnerCountry.onItemSelectedListener = object : AdapterView.OnItemSelectedListener{
            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) {

                if(binding.spinnerCountry.selectedItemPosition >= 0){
                    selectedCountry = Constants.country[p2]
                }

            }

            override fun onNothingSelected(p0: AdapterView<*>?) {}
        }

        binding.spinnerState.adapter = MySpinnerAdapter(this, Constants.getSpinnerModel("states", null))
        selectedStates = Constants.states[0]
        binding.spinnerState.onItemSelectedListener = object : AdapterView.OnItemSelectedListener{
            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) {

                if(binding.spinnerState.selectedItemPosition >= 0){
                    selectedStates = Constants.states[p2]
                }

            }

            override fun onNothingSelected(p0: AdapterView<*>?) {}
        }
    }

    /**
     * function to set old data for edit
     * */
    private fun setOldData(){
        jobData?.let {
            binding.editJobTitle.setText(it.jobTitle)
            binding.editCompanyName.setText(it.jobCompany)
            binding.editMinSalary.setText(it.minSalary.toString())
            binding.editMaxSalary.setText(it.maxSalary.toString())
            binding.editMotiLetter.setText(it.jobDescription.toString())

            for (u in 0 until it.skills.size){
                skillsList.add(it.skills[u].title.toString())
            }
            skillsAdapter.updateList(skillsList)
            previewSkillsAdapter.updateList(skillsList)

            for (u in 0 until it.questions.size){
                questionList.add(it.questions[u].title.toString())
            }
            questionAdapter.updateList(questionList)
            previewQuestionAdapter.updateList(questionList)
        }
    }

    private fun postJobValidator(){

        if (binding.editJobTitle.text.isEmpty()){
            binding.editJobTitle.error = "Please Enter JobTitle"
            binding.editJobTitle.requestFocus()
            return
        }

        if (binding.editCompanyName.text.isEmpty()){
            binding.editCompanyName.error = "Please Enter Company Name"
            binding.editCompanyName.requestFocus()
            return
        }


        postJob()
    }

    private fun postJob(){
        val paramsMap: MutableMap<String, Any> = HashMap()
        val jobMap: MutableMap<String, Any> = HashMap()
        jobMap["job_title"] = binding.editJobTitle.text.trim().toString()
        jobMap["min_salary"] = if (binding.editMinSalary.text.isNotEmpty()) binding.editMinSalary.text.toString().toDouble() else 0.0
        jobMap["max_salary"] = if (binding.editMaxSalary.text.isNotEmpty()) binding.editMaxSalary.text.toString().toDouble() else 0.0
        jobMap["job_description"] = binding.editMotiLetter.text.trim().toString()
        jobMap["job_company"] = binding.editCompanyName.text.trim().toString()
        jobMap["country"] = selectedCountry
        jobMap["state"] = selectedStates
        jobMap["city"] = "Lahore"
        jobMap["industry_id"] = 1
        jobMap["employment_type"] = selectedEmployment
        jobMap["workplace_type"] = selectedWorkPlace
        var jobskills = ""
        if (skillsList.size > 0){
            for (u in 0 until skillsList.size){
                if (u == skillsList.size - 1){
                    jobskills += skillsList[u]
                }else {
                    jobskills += "${skillsList[u]}, "
                }
            }
        }
        jobMap["job_skills"] = jobskills

        val newQuestionsMap: MutableMap<String, Any> = HashMap()
        for (y in 0 until questionList.size){
            val questionsInnerMap: MutableMap<String, Any> = HashMap()
            questionsInnerMap["title"] = questionList[y]
            newQuestionsMap["$y"] = questionsInnerMap
        }

        paramsMap["job"] = jobMap
//        paramsMap["job_questions"] = jobQuestionsMap
        paramsMap["new_questions"] = newQuestionsMap
        val json = Gson().toJson(paramsMap)
        val requestBody: RequestBody = RequestBody.create("application/json".toMediaTypeOrNull(), json)
        if (jobData != null) { // set old data for update
            viewModel.updateJob(sessionManager.getValue(SessionManager.tokenKey), requestBody, jobData?.slug.toString())
        }else {
            viewModel.postJob(sessionManager.getValue(SessionManager.tokenKey), requestBody)
        }
    }

    /**
     * function to initialize view model listeners
     * */
    private fun initViewModel(){
        viewModel.postJobResponse.observe(this) {
            if (it.status == 200) {
                Toast.makeText(this, it.message, Toast.LENGTH_SHORT).show()
                if (jobData != null){ // for edit
                    val returnIntent = Intent()
                    returnIntent.putExtra("editedModel", it.data[0])
                    setResult(RESULT_OK, returnIntent)
                }
                finish()
            } else {
                Toast.makeText(this, it.message, Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.errorMessage.observe(this) {
            Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
        }

        viewModel.loading.observe(this) { isLoading ->
            if (isLoading) {
                loadingDialog.show(supportFragmentManager, "LoadingDialog")
            } else {
                loadingDialog.dismiss()
            }

        }
    }

    /**
     * function to remove view model callback listeners
     * */
    private fun removeViewModelListeners(){
        viewModel.postJobResponse.removeObservers(this)
        viewModel.errorMessage.removeObservers(this)
        viewModel.loading.removeObservers(this)
    }

    /**
     * function to show preview layout & set data from form
     * */
    private fun jobPreview(){
        binding.toolbar.title.text = resources.getString(R.string.jobPreview)
        binding.jobPreviewLay.jobPreview.visibility = View.VISIBLE
        binding.jobFormLay.visibility = View.GONE

        binding.jobPreviewLay.employmentType.text = selectedEmployment
        binding.jobPreviewLay.country.text = selectedCountry
        binding.jobPreviewLay.workPlaceType.text = selectedWorkPlace
        binding.jobPreviewLay.cityState.text = selectedStates
        binding.jobPreviewLay.industry.text = selectedIndustry
        binding.jobPreviewLay.salary.text = "$ ${binding.editMinSalary.text} - ${binding.editMaxSalary.text}"
        binding.jobPreviewLay.detail.text = binding.editMotiLetter.text.toString()
    }

    override fun onClick(p0: View?) {
        when(p0?.id){
            R.id.btnLeft -> {
                jobPreview()
            }
            R.id.btnRight -> {
                postJobValidator()
            }
            R.id.postJobPreview ->{
                postJobValidator()
            }
            R.id.editIcon ->{
                binding.toolbar.title.text = resources.getString(R.string.postYulysJob)
                binding.jobPreviewLay.jobPreview.visibility = View.GONE
                binding.jobFormLay.visibility = View.VISIBLE
            }
            R.id.applicantEditIcon ->{
                binding.toolbar.title.text = resources.getString(R.string.postYulysJob)
                binding.jobPreviewLay.jobPreview.visibility = View.GONE
                binding.jobFormLay.visibility = View.VISIBLE
            }
            R.id.backBtn -> {
                finish()
            }
        }
    }
}