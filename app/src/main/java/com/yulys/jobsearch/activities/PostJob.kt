package com.yulys.jobsearch.activities

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.Editable
import android.text.Spannable
import android.text.SpannableString
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.TextWatcher
import android.text.style.BulletSpan
import android.text.style.StyleSpan
import android.view.View
import android.view.View.OnClickListener
import android.view.inputmethod.EditorInfo
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.CheckBox
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.flexbox.AlignItems
import com.google.android.flexbox.FlexDirection
import com.google.android.flexbox.FlexboxLayoutManager
import com.google.android.flexbox.JustifyContent
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.DateValidatorPointForward
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.gson.Gson
import com.yulys.jobsearch.R
import com.yulys.jobsearch.adapters.MySpinnerAdapter
import com.yulys.jobsearch.adapters.PreDefinedQuestionAdapter
import com.yulys.jobsearch.adapters.SearchDropdownAdapter
import com.yulys.jobsearch.adapters.SkillsAdapter
import com.yulys.jobsearch.databinding.ActivityPostJobBinding
import com.yulys.jobsearch.importantFunctions.CountryAndStateClass
import com.yulys.jobsearch.importantFunctions.LoadingDialog
import com.yulys.jobsearch.interfaces.CountryListener
import com.yulys.jobsearch.interfaces.ItemClickListener
import com.yulys.jobsearch.model.apiResponse.CountryData
import com.yulys.jobsearch.model.apiResponse.IndustriesFull
import com.yulys.jobsearch.model.apiResponse.JobData
import com.yulys.jobsearch.model.apiResponse.Questions
import com.yulys.jobsearch.utils.Constants
import com.yulys.jobsearch.utils.Countries
import com.yulys.jobsearch.utils.SessionManager
import com.yulys.jobsearch.viewModels.BoostJobViewModel
import com.yulys.jobsearch.viewModels.CardViewModel
import com.yulys.jobsearch.viewModels.IndustryAndQuestionViewModel
import com.yulys.jobsearch.viewModels.PostJobViewModel
import com.yulys.jobsearch.viewModels.SkillViewModel
import com.yulys.jobsearch.viewModels.UserDefaulterViewModel
import dagger.hilt.android.AndroidEntryPoint
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject


@AndroidEntryPoint
class PostJob : AppCompatActivity(), OnClickListener, CountryListener {
    private var param1: String? = null
    private var param2: String? = null
    private lateinit var binding: ActivityPostJobBinding
    private lateinit var selectedWorkPlace: String
    private lateinit var selectedEmployment: String
    private lateinit var selectedCurrency: String
    private lateinit var selectedSalaryType: String
    private var selectedContractPeriod = ""
    private lateinit var selectedIndustry: String
    private var selectedIndustryID = 0
    private lateinit var selectedCountry: String
    private lateinit var selectedCountryName: String
    private lateinit var selectedStates: String
    private lateinit var selectedStatesName: String
    private lateinit var selectedCity: String
    private val viewModel: PostJobViewModel by viewModels()
    private val skillViewModel: SkillViewModel by viewModels()
    private val industryViewModel: IndustryAndQuestionViewModel by viewModels()
    private val userDefaulterViewModel: UserDefaulterViewModel by viewModels()
    @Inject
    lateinit var loadingDialog: LoadingDialog
    private val csLoadingDialog by lazy { LoadingDialog() }
    private lateinit var skillsList: MutableList<String>
    private lateinit var questionList: MutableList<String>
    private lateinit var industryList: MutableList<IndustriesFull>
    private lateinit var definedQuestionList: MutableList<Questions>
    private lateinit var skillsAdapter: SkillsAdapter
    private lateinit var previewSkillsAdapter: SkillsAdapter
    private lateinit var questionAdapter: SkillsAdapter
    private lateinit var preDefinedQuestionAdapter: PreDefinedQuestionAdapter
    private lateinit var previewQuestionAdapter: SkillsAdapter
    @Inject
    lateinit var sessionManager: SessionManager
    private val countriesAndState by lazy { CountryAndStateClass(this, this) }
    private var jobData: JobData? = null
    private lateinit var searchDropdownAdapter: SearchDropdownAdapter



    private val carModel: CardViewModel by viewModels()
    private var token: String =""
    val cardList = mutableListOf("Select Card")
    val cardIdMap = mutableMapOf<String, Int>()
    private var isCardLoaded = false
    var userDeafulter: Boolean? = null
    var spamjob: Boolean? = null
    private lateinit var adapter: ArrayAdapter<String>

    private var boost_on = "off"
    private var date_4_boost = ""
    private var cardId_4_boost: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPostJobBinding.inflate(layoutInflater)
        setContentView(binding.root)
        selectedStates = "State1"
        intent?.let {
            jobData = it.getParcelableExtra("editModel") as JobData?
        }

        showCardListInSelectOption()

        binding.boostCheckBox.setOnCheckedChangeListener { _, isChecked ->
            if (userDeafulter == true){
                binding.boostCheckBox.isChecked = false
                Toast.makeText(this, "You can't Boost your job. kindly check your card's issue", Toast.LENGTH_SHORT).show()
            }
            else if (isChecked) {
                boost_on = "on"
                binding.filterRowLayout.visibility = View.VISIBLE
            } else {
                boost_on = "off"
                binding.filterRowLayout.visibility = View.GONE
            }
        }

        init()
        initViewModel()
        initViewModel2()
        initIndustryViewModel()

        industryViewModel.industryAndQuestion(sessionManager.getValue(SessionManager.tokenKey))
        setOnClick()
        if (jobData != null){ // set old data for update
            binding.btnRight.text = resources.getString(R.string.update)
            setOldData()
        }
        binding.editJobTitle.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (s != null && s.length > 79) {
                    binding.editJobTitle.error = "Maximum 80 characters allowed"
                }
                else {
                    binding.editJobTitle.error = null
                }
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        userDefaulterViewModel.checkIfUserIsDefaulter(sessionManager.getValue(SessionManager.tokenKey))
//        userDefaulterViewModel.userDeaulter.observe(this) { response ->
//            response?.let {
//                userDeafulter = it.isDefaulter?: false
//                spamjob = it.spam?: false
//
//
//                if (it.spam == true) {
//                    binding.jobLimitWarning.visibility = View.VISIBLE
//                } else {
//                    binding.jobLimitWarning.visibility = View.GONE
//                }
//
//            }
//        }

        userDefaulterViewModel.userDeaulter.observe(this) { response ->
            response?.let {
                binding.jobLimitWarning.visibility = if (it.spam == true) View.VISIBLE else View.GONE
                userDeafulter = it.isDefaulter ?: false
                spamjob = it.spam ?: false
            }
        }



    }





    override fun onResume() {
        super.onResume()

        if (spamjob == true) {
            binding.jobLimitWarning.visibility = View.VISIBLE
        } else {
            binding.jobLimitWarning.visibility = View.GONE
        }
    }



    fun initViewModel2() {
        skillViewModel.skillsResponse.observe(this) {
            if (it.status == 200) {
                val skills = it.data.map { skill ->
                    skill.title ?: ""
                }
                searchDropdownAdapter.clear()
                searchDropdownAdapter.addAll(skills)
                searchDropdownAdapter.notifyDataSetChanged()
            }
        }
    }

    fun initUserDefaulterViewModel(hideBoostCheckbox: Boolean){
        userDefaulterViewModel.checkIfUserIsDefaulter(sessionManager.getValue(SessionManager.tokenKey))
        userDefaulterViewModel.userDeaulter.observe(this) { response ->
            response?.let {
                userDeafulter = it.isDefaulter?: false
                spamjob = it.spam?: false


                if (spamjob == true) {
                    binding.jobLimitWarning.visibility = View.VISIBLE
                } else {
                    binding.jobLimitWarning.visibility = View.GONE
                }

                if (it.isDefaulter == true){
                    binding.boostCheckBox.visibility = View.VISIBLE
                    binding.boostCheckBoxTitle.visibility = View.VISIBLE
                }else if(jobData?.job_type=="boost"|| jobData?.card==false || hideBoostCheckbox==true){
                    binding.boostCheckBox.visibility = View.GONE
                    binding.boostCheckBoxTitle.visibility = View.GONE
                }else{
                    binding.boostCheckBox.visibility = View.VISIBLE
                    binding.boostCheckBoxTitle.visibility = View.VISIBLE
                }
            }
        }
        viewModel.errorMessage.observe(this) {
            Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        removeViewModelListeners()
        countriesAndState.removeViewModelListener()
    }

    private fun init(){
        binding.toolbar.title.text = resources.getString(R.string.postAFreeJob)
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

        binding.hireUrgrntlyButton.setOnClickListener {
            showBoostJobTermsDialog()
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
        questionAdapter.itemListener = object : ItemClickListener {
            override fun onClick(position: Int) {
                val removedItem = questionList.removeAt(position)
                questionAdapter.notifyItemRemoved(position)
                questionAdapter.notifyItemRangeChanged(position, questionList.size)
                previewQuestionAdapter.notifyItemRemoved(position)
                previewQuestionAdapter.notifyItemRangeChanged(position, questionList.size)

                // Create a Questions object with the removedItem (assuming title is the property)
                val questionsObject = Questions(title = removedItem)

                // Add the item to definedQuestionList
                if (questionsObject != null) {
                    definedQuestionList.add(questionsObject!!)
                    preDefinedQuestionAdapter.notifyItemInserted(definedQuestionList.size)
                }
            }
        }

        definedQuestionList = mutableListOf()
        binding.preDefinedQRecycler.layoutManager = LinearLayoutManager(this)
        preDefinedQuestionAdapter = PreDefinedQuestionAdapter(definedQuestionList)
        binding.preDefinedQRecycler.adapter = preDefinedQuestionAdapter
        preDefinedQuestionAdapter.itemListener = object : ItemClickListener {
            override fun onClick(position: Int) {
                val clickedItem = definedQuestionList[position]

                // Add the item to questionList
                questionList.add(clickedItem.title.toString())
                questionAdapter.notifyItemInserted(questionList.size)
                previewQuestionAdapter.notifyItemInserted(questionList.size)

                // Remove the item from definedQuestionList
                definedQuestionList.removeAt(position)
                preDefinedQuestionAdapter.notifyItemRemoved(position)
            }
        }

        binding.jobPreviewLay.previewQuestionRecycler.layoutManager = LinearLayoutManager(this)
        previewQuestionAdapter = SkillsAdapter(questionList, false)
        binding.jobPreviewLay.previewQuestionRecycler.adapter = previewQuestionAdapter


        setSpinners()
        callCountriesApi()

        val items = listOf("Item1", "Item2", "Item3", "Item4", "Item5")
        searchDropdownAdapter = SearchDropdownAdapter(
            this,
            android.R.layout.simple_dropdown_item_1line, items
        )
        binding.editSkill.setAdapter(searchDropdownAdapter)
    }

    /**
     * function to call country api if the singleton country list is empty
     * */
    private fun callCountriesApi(){
        if (Countries.countriesList!!.isEmpty()){ // call countries api
            countriesAndState.callFor("country", sessionManager.getValue(SessionManager.tokenKey), null, null)
        }else {
            setCountrySpinner()
        }
    }

    private fun setOnClick(){
        binding.btnLeft.setOnClickListener(this)
        binding.btnRight.setOnClickListener(this)
        binding.toolbar.backBtn.setOnClickListener(this)
        binding.jobPreviewLay.postJobPreview.setOnClickListener(this)
        binding.jobPreviewLay.editIcon.setOnClickListener(this)
        binding.jobPreviewLay.applicantEditIcon.setOnClickListener(this)
        binding.addPreDefinedQTitle.setOnClickListener(this)
        binding.addSkillBtn.setOnClickListener(this)
        binding.addQuestionBtn.setOnClickListener(this)

        binding.editSkill.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(charSequence: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(charSequence: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(editable: Editable?) {
                val query = editable.toString().trim()
                if (query.length >= 1) {
                    skillViewModel.skillSearch(
                        sessionManager.getValue(SessionManager.tokenKey),
                        query
                    )
                } else {
                    searchDropdownAdapter.clear()
//                    searchDropdownAdapter.addAll(items)
                    searchDropdownAdapter.notifyDataSetChanged()
                }
            }
        })

        binding.editSkill.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                if (binding.editSkill.text.isNotEmpty()) {
                    addSkillAndQuestionFunction("skill")
                }
                true
            }
            false
        }

        binding.editQuestion.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                addSkillAndQuestionFunction("question")
                true
            }
            false
        }
    }

    /**
     * function to add skill & question in list from edit texts
     * @param type to identify if it is skill or question
     * */
    private fun addSkillAndQuestionFunction(type: String){
        when(type){
            "skill" -> {
                if (binding.editSkill.text.isNotEmpty()) {
                    val searchPredicate: (String) -> Boolean = { it.lowercase() == binding.editSkill.text.trim().toString().lowercase() }
                    val found = skillsList.any(searchPredicate)
                    if (!found) {
                        skillsList.add(binding.editSkill.text.trim().toString())
                        skillsAdapter.notifyItemInserted(skillsList.size)
                        previewSkillsAdapter.notifyItemInserted(skillsList.size)
                        binding.editSkill.setText("")
                    }else {
                        Toast.makeText(this, "already added", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            "question" -> {
                if (binding.editQuestion.text.isNotEmpty()) {
                    val searchPredicate: (String) -> Boolean = { it.lowercase() == binding.editQuestion.text.trim().toString().lowercase() }
                    val found = questionList.any(searchPredicate)
//                    val found2 = definedQuestionList.filter { question ->
//                        searchPredicate(question.title.toString())
//                        }
                    definedQuestionList = definedQuestionList.filter { question ->
                        !searchPredicate(question.title.toString())
                    }.toMutableList()
                    preDefinedQuestionAdapter.updateList(definedQuestionList)
                    if (!found) {
                        questionList.add(binding.editQuestion.text.trim().toString())
                        questionAdapter.notifyItemInserted(questionList.size)
                        previewQuestionAdapter.notifyItemInserted(questionList.size)
                        binding.editQuestion.setText("")
                    }else {
                        Toast.makeText(this, "already added", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

    }

    private fun setSpinners(){
        binding.spinnerWorkPlace.adapter = MySpinnerAdapter(this, Constants.getSpinnerModel("workplace", null, null))
        selectedWorkPlace = Constants.workPlaceTypes[0]
        binding.spinnerWorkPlace.onItemSelectedListener = object : AdapterView.OnItemSelectedListener{
            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) {

                if(binding.spinnerWorkPlace.selectedItemPosition >= 0){
                    when(Constants.workPlaceTypes[p2]){
                        "On Site" -> selectedWorkPlace = "on_site"
                        "Remote" -> selectedWorkPlace = "remote"
                        "Hybrid" -> selectedWorkPlace = "hybrid"
                    }
                    handleUI(Constants.workPlaceTypes[p2])
                }

            }

            override fun onNothingSelected(p0: AdapterView<*>?) {}
        }

        binding.spinnerEmployment.adapter = MySpinnerAdapter(this, Constants.getSpinnerModel("employment", null, null))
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
                    handleUI(Constants.employmentTypes[p2])
                }

            }

            override fun onNothingSelected(p0: AdapterView<*>?) {}
        }

        binding.spinnerCurrency.adapter = MySpinnerAdapter(this, Constants.getSpinnerModel("currency", null, null))
        selectedCurrency = Constants.currency[0]
        binding.spinnerCurrency.onItemSelectedListener = object : AdapterView.OnItemSelectedListener{
            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) {

                if(binding.spinnerCurrency.selectedItemPosition >= 0){
                    when(Constants.currency[p2]){
                        "EURO" -> selectedCurrency = "€"
                        "POUND" -> selectedCurrency = "£"
                        "USD" -> selectedCurrency = "$"
                    }
                    handleUI(Constants.currency[p2])
                }

            }

            override fun onNothingSelected(p0: AdapterView<*>?) {}
        }

        binding.spinnerContractPeriod.adapter = MySpinnerAdapter(this, Constants.getSpinnerModel("contractPeriod", null, null))
        binding.spinnerContractPeriod.onItemSelectedListener = object : AdapterView.OnItemSelectedListener{
            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) {

                if(binding.spinnerContractPeriod.selectedItemPosition >= 0){
                    when(Constants.contractPeriod[p2]){
                        "Select Period" -> selectedContractPeriod = ""
                        "Days" -> selectedContractPeriod = "days(s)"
                        "Weeks" -> selectedContractPeriod = "week(s)"
                        "Months" -> selectedContractPeriod = "month(s)"
                    }
                }

            }

            override fun onNothingSelected(p0: AdapterView<*>?) {}
        }


        binding.spinnerSalaryType.adapter = MySpinnerAdapter(this, Constants.getSpinnerModel("salaryType", null, null))
        selectedSalaryType = Constants.salaryTypes[0]
        binding.spinnerSalaryType.onItemSelectedListener = object : AdapterView.OnItemSelectedListener{
            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) {

                if(binding.spinnerSalaryType.selectedItemPosition >= 0){
                    when(Constants.salaryTypes[p2]){
                        "Hourly" -> selectedSalaryType = "hourly"
                        "Monthly" -> selectedSalaryType = "monthly"
                        "Yearly" -> selectedSalaryType = "yearly"
                    }
                    handleUI(Constants.salaryTypes[p2])
                }

            }

            override fun onNothingSelected(p0: AdapterView<*>?) {}
        }

    }

    private fun handleUI(type: String){
        when(type){
            "Full Time", "Temporary", "Internship", "Fresher" -> {
                binding.hourPerWeekLay.visibility = View.GONE
                binding.contractLay.visibility = View.GONE
            }
            "Part Time" -> {
                binding.hourPerWeekLay.visibility = View.VISIBLE
                binding.contractLay.visibility = View.GONE
            }
            "Contract" -> {
                binding.hourPerWeekLay.visibility = View.GONE
                binding.contractLay.visibility = View.VISIBLE
            }
            "On Site", "Hybrid" -> {
                binding.cityLay.visibility = View.VISIBLE
            }
            "Remote" -> {
                binding.cityLay.visibility = View.GONE
            }
        }

    }

    /**
     * function to set country spinner after api call
     * */
    private fun setCountrySpinner(){
        binding.spinnerCountry.adapter = MySpinnerAdapter(this@PostJob, Constants.getSpinnerModel("country", null, Countries.countriesList))
        selectedCountry = Countries.countriesList!![0].code
        selectedCountryName = Countries.countriesList!![0].name
        binding.spinnerCountry.onItemSelectedListener = object : AdapterView.OnItemSelectedListener{
            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) {

                if(binding.spinnerCountry.selectedItemPosition >= 0){
                    selectedCountry = Countries.countriesList!![p2].code
                    selectedCountryName = Countries.countriesList!![p2].name
                    callStatesApi()
                }

            }

            override fun onNothingSelected(p0: AdapterView<*>?) {}
        }
        if (jobData != null) { // set old data for update when coming from edit
            jobData?.let { jobData ->
                selectedCountry = jobData.country.toString()
                val selectedCountryIndex: Int = Countries.countriesList!!.indexOfFirst { it.code.lowercase() == jobData.country.toString().lowercase() }
                if (selectedCountryIndex > -1) {
                    selectedCountryName = Countries.countriesList!![selectedCountryIndex].name
                    binding.spinnerCountry.setSelection(selectedCountryIndex)
                }
            }
        }else {
            callStatesApi()
        }
    }

    /**
     * function to call states api
     * */
    private fun callStatesApi(){
        countriesAndState.callFor("state", sessionManager.getValue(SessionManager.tokenKey), selectedCountry, null)
    }

    /**
     * function to set states spinner after selecting country
     * */
    private fun setStatesSpinner(){
        binding.spinnerState.adapter = MySpinnerAdapter(this, Constants.getSpinnerModel("states", null, Countries.statesList))
        if (Countries.statesList!!.size > 0){
            selectedStates = Countries.statesList!![0].code
            selectedStatesName = Countries.statesList!![0].name
            binding.spinnerState.onItemSelectedListener = object : AdapterView.OnItemSelectedListener{
                override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) {

                    if(binding.spinnerState.selectedItemPosition >= 0){
                        selectedStates = Countries.statesList!![p2].code
                        selectedStatesName = Countries.statesList!![p2].name
                        if (Countries.statesList!![p2].code != "00"
                            && Countries.statesList!![p2].name != "Select State") {
                            callCityApi()
                        }
                    }

                }

                override fun onNothingSelected(p0: AdapterView<*>?) {}
            }
        }

        if (jobData != null) { // set old data for update when coming from edit
            jobData?.let { jobData ->
                selectedStates = jobData.state.toString()
                val selectedStateIndex: Int = Countries.statesList!!.indexOfFirst { it.code.lowercase() == jobData.state.toString().lowercase() }
                if (selectedStateIndex > -1) {
                    binding.spinnerState.setSelection(selectedStateIndex)
                }
            }
            if (::selectedStates.isInitialized && selectedStates == "N/A"){
                Countries.cityList?.clear()
                Countries.cityList?.add(0, CountryData("00","Select City"))
                setCitySpinner()
            }
        }else {
            if (Countries.statesList!!.size > 1) {
                selectedStates = Countries.statesList!![1].code
                callCityApi()
            }else {
                Toast.makeText(this, "states not found", Toast.LENGTH_SHORT).show()
                Countries.cityList?.clear()
                Countries.cityList?.add(0, CountryData("00","Select City"))
                setCitySpinner()
            }
            selectedStates = Countries.statesList!![0].code // set this method to handle first option of spinner as select state
        }
    }

    /**
     * function to call city api
     * */
    private fun callCityApi(){
        countriesAndState.callFor("city", sessionManager.getValue(SessionManager.tokenKey), selectedCountry, selectedStates)
    }

    /**
     * function to set city spinner after selecting state
     * */
    private fun setCitySpinner(){
        binding.spinnerCity.adapter = MySpinnerAdapter(this, Constants.getSpinnerModel("city", null, Countries.cityList))
        if (Countries.cityList!!.size > 0){
            selectedCity = Countries.cityList!![0].name
            binding.spinnerCity.onItemSelectedListener = object : AdapterView.OnItemSelectedListener{
                override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) {

                    if(binding.spinnerCity.selectedItemPosition >= 0){
                        selectedCity = Countries.cityList!![p2].name

                    }

                }

                override fun onNothingSelected(p0: AdapterView<*>?) {}
            }
        }
    }

    /**
     * function to set old data for edit
     * */
    private fun setOldData(){
        jobData?.let {
            binding.editJobTitle.setText(it.jobTitle)
            binding.editCompanyName.setText(it.jobCompany)
            binding.noOfEmployees.setText(it.no_of_employees)
            binding.editMinSalary.setText(it.minSalary.toString())
            binding.editMaxSalary.setText(it.maxSalary.toString())
            binding.editMotiLetter.setText(it.jobDescription.toString())

            /** function to set already selected employment type*/
            when(it.employmentType.toString()){
                "full_time" -> binding.spinnerEmployment.setSelection(0)
                "part_time" -> {
                    binding.spinnerEmployment.setSelection(1)
                    binding.editHourPerWeek.setText(it.hours)
                }
                "contract" -> {
                    binding.spinnerEmployment.setSelection(2)
                    binding.editContractLength.setText(it.contract_length)
                    setSelectedContractPeriod(it.contract_period.toString())
                }
                "temporary" -> binding.spinnerEmployment.setSelection(3)
                "internship" -> binding.spinnerEmployment.setSelection(4)
                "fresher" -> binding.spinnerEmployment.setSelection(5)
            }

            /** function to set already selected employment type*/
            when(it.workplaceType.toString()){
                "on_site" -> binding.spinnerWorkPlace.setSelection(0)
                "remote" -> binding.spinnerWorkPlace.setSelection(1)
                "hybrid" -> binding.spinnerWorkPlace.setSelection(2)
            }

            when(it.currency.toString()) {
                "€" -> binding.spinnerCurrency.setSelection(0)
                "£" -> binding.spinnerCurrency.setSelection(1)
                "$" -> binding.spinnerCurrency.setSelection(2)
            }
            when(it.salary_type.toString()){
                "hourly" -> binding.spinnerSalaryType.setSelection(0)
                "monthly" -> binding.spinnerSalaryType.setSelection(1)
                "yearly" -> binding.spinnerSalaryType.setSelection(2)
            }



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

    /**
     * function to set already selected contract period
     * @param contractPeriod selected period from posted jobs
     * */
    private fun setSelectedContractPeriod(contractPeriod: String){
        when(contractPeriod){
            "days(s)" -> binding.spinnerContractPeriod.setSelection(1)
            "week(s)" -> binding.spinnerContractPeriod.setSelection(2)
            "month(s)" -> binding.spinnerContractPeriod.setSelection(3)
        }

    }

//    private fun postJobValidator(){
//
//        if (binding.editJobTitle.text.isEmpty()){
//            binding.editJobTitle.error = "Please Enter JobTitle"
//            binding.editJobTitle.requestFocus()
//            return
//        }
//
//        if (binding.editJobTitle.text.length>79){
//            binding.editJobTitle.error = "Maximum 80 characters allowed"
//            binding.editJobTitle.requestFocus()
//            return
//        }
//
//
//        if (binding.editCompanyName.text.isEmpty()){
//            binding.editCompanyName.error = "Please Enter Company Name"
//            binding.editCompanyName.requestFocus()
//            return
//        }
//
//        if (selectedEmployment == "part_time"){
//            if (binding.editHourPerWeek.text.trim().toString().isEmpty()){
//                binding.editHourPerWeek.error = "please enter hour per week"
//                binding.editHourPerWeek.requestFocus()
//                return
//            }
//        }else if(selectedEmployment == "contract"){
//            if (binding.editContractLength.text.trim().toString().isEmpty()){
//                binding.editContractLength.error = "please enter contract Length"
//                binding.editContractLength.requestFocus()
//                return
//            }
//            if (selectedContractPeriod.isEmpty()){
//                Toast.makeText(this, "please select contract Period", Toast.LENGTH_SHORT).show()
//                return
//            }
//        }
//
//        if (binding.editMotiLetter.text.isEmpty()){
//            binding.editMotiLetter.error = "Please Enter Job Description"
//            binding.editMotiLetter.requestFocus()
//            return
//        }
//
////        if (!::selectedStates.isInitialized || !::selectedCity.isInitialized) {
////            Toast.makeText(this, "please select State & City", Toast.LENGTH_SHORT).show()
////            return
////        }
//
//        if (selectedStates == "00"){
//            selectedStates = "N/A"
//        }
//        if (selectedCity == "Select City"){
//            selectedCity = "N/A"
//        }
//
//
//        postJob()
//    }

    private fun postJobValidator() {
        if (spamjob == true) {   // yeh boolean aapko server ya session se milega

            binding.jobLimitWarning.visibility=View.VISIBLE
            AlertDialog.Builder(this)
                .setTitle("Job Limit Reached")
                .setMessage("Only 3 jobs can be posted per hour.Please try again later")
                .setPositiveButton("OK") { dialog, _ ->
                    dialog.dismiss()
                }
                .setCancelable(false)
                .show()
            return
        }

        if (binding.editJobTitle.text.isEmpty()) {
            binding.editJobTitle.error = "Please Enter JobTitle"
            binding.editJobTitle.requestFocus()
            return
        }

        if (binding.editJobTitle.text.length > 79) {
            binding.editJobTitle.error = "Maximum 80 characters allowed"
            binding.editJobTitle.requestFocus()
            return
        }

        if (binding.editCompanyName.text.isEmpty()) {
            binding.editCompanyName.error = "Please Enter Company Name"
            binding.editCompanyName.requestFocus()
            return
        }

        if (selectedEmployment == "part_time") {
            if (binding.editHourPerWeek.text.trim().toString().isEmpty()) {
                binding.editHourPerWeek.error = "please enter hour per week"
                binding.editHourPerWeek.requestFocus()
                return
            }
        } else if (selectedEmployment == "contract") {
            if (binding.editContractLength.text.trim().toString().isEmpty()) {
                binding.editContractLength.error = "please enter contract Length"
                binding.editContractLength.requestFocus()
                return
            }
            if (selectedContractPeriod.isEmpty()) {
                Toast.makeText(this, "please select contract Period", Toast.LENGTH_SHORT).show()
                return
            }
        }

        if (binding.editMotiLetter.text.isEmpty()) {
            binding.editMotiLetter.error = "Please Enter Job Description"
            binding.editMotiLetter.requestFocus()
            return
        }

        if (selectedStates == "00") {
            selectedStates = "N/A"
        }
        if (selectedCity == "Select City") {
            selectedCity = "N/A"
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
        jobMap["no_of_employees"] = binding.noOfEmployees.text.toString()
        jobMap["country"] = selectedCountry
        jobMap["state"] = selectedStates



        if (selectedWorkPlace == "remote"){
            jobMap["city"] = ""
        }else {
            jobMap["city"] = selectedCity
        }
        jobMap["industry_id"] = selectedIndustryID
        jobMap["employment_type"] = selectedEmployment
        jobMap["currency"] = selectedCurrency
        if (selectedEmployment == "part_time"){
            jobMap["hours"] = binding.editHourPerWeek.text.trim().toString()
        }else if(selectedEmployment == "contract"){
            jobMap["contract_length"] = binding.editContractLength.text.trim().toString()
            jobMap["contract_period"] = selectedContractPeriod
        }
        jobMap["workplace_type"] = selectedWorkPlace
        if(selectedSalaryType == "Hourly"){
            jobMap["salary_type"] = "hourly"
        }else{
            jobMap["salary_type"] = selectedSalaryType
        }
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
        paramsMap["job_questions"] = newQuestionsMap
        paramsMap["card_id"]= cardId_4_boost
        paramsMap["boost"]= boost_on
        paramsMap["date"]= date_4_boost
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
                if (!loadingDialog.isAdded()) {
                    loadingDialog.show(supportFragmentManager, "LoadingDialogPostJobResponse")
                }
            } else if (loadingDialog.isAdded()){
                loadingDialog.dismiss()
            }

        }

    }

    private fun initIndustryViewModel(){
        industryViewModel.industryResponse.observe(this) {
            if (it.status == 200){
                industryList = mutableListOf()
                industryList = it.data.industry

                definedQuestionList.clear()
//                definedQuestionList = it.data.question
                // to not add question which is already select
                definedQuestionList = it.data.question.filter { question ->
                    question.title.toString() !in questionList
                }.toMutableList()
                preDefinedQuestionAdapter.updateList(definedQuestionList)

//                Log.d("asfafdbafbaf", ""+it.data.industry.size)

                binding.spinnerIndustry.adapter = MySpinnerAdapter(this@PostJob, Constants.getSpinnerModel("industry", industryList, null))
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

                if (jobData != null) { // set old data for update when coming from edit
                    jobData?.let { jobData ->
                        selectedIndustryID = jobData.industryId!!
                        val selectedIndustryIndex: Int = industryList.indexOfFirst { it.id == jobData.industryId }
                        if (selectedIndustryIndex > -1) {
                            selectedIndustry = industryList[selectedIndustryIndex].title.toString()
                            binding.spinnerIndustry.setSelection(selectedIndustryIndex)
                        }
                    }
                }
            }else {
                Toast.makeText(this, "${it.message}", Toast.LENGTH_SHORT).show()
            }
        }
        industryViewModel.errorMessage.observe(this) {
            Toast.makeText(this, "$it", Toast.LENGTH_SHORT).show()
        }

        industryViewModel.loading.observe(this) {
            if (it) {
                if (!loadingDialog.isAdded()) {
                    loadingDialog.show(supportFragmentManager, "LoadingDialogIndustryPostJob")
                }
            } else if (loadingDialog.isAdded()){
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
        industryViewModel.industryResponse.removeObservers(this)
        industryViewModel.errorMessage.removeObservers(this)
        industryViewModel.loading.removeObservers(this)
    }

    /**
     * function to show preview layout & set data from form
     * */
    private fun jobPreview(){
        binding.toolbar.title.text = resources.getString(R.string.jobPreview)
        binding.jobPreviewLay.jobPreview.visibility = View.VISIBLE
        binding.jobFormLay.visibility = View.GONE

        binding.jobPreviewLay.employmentType.text = selectedEmployment ?: ""
        binding.jobPreviewLay.noOfEmployeesView.text = binding.noOfEmployees.text
        binding.jobPreviewLay.country.text = selectedCountryName ?: ""
        binding.jobPreviewLay.workPlaceType.text = selectedWorkPlace ?: ""
        binding.jobPreviewLay.cityState.text = selectedStatesName ?: ""
        binding.jobPreviewLay.industry.text = selectedIndustry ?: ""
        if (selectedCurrency == "EURO") {
            binding.jobPreviewLay.salary.text = "€${binding.editMinSalary.text} - €${binding.editMaxSalary.text}" +
                    " ${selectedSalaryType?.capitalize() ?: ""}"
        } else {
            binding.jobPreviewLay.salary.text = "${selectedCurrency ?: ""}${binding.editMinSalary.text} - ${selectedCurrency ?: ""}${binding.editMaxSalary.text}" +
                    " ${selectedSalaryType?.capitalize() ?: ""}"
        }
        binding.jobPreviewLay.detail.text = binding.editMotiLetter.text.toString()

        if(boost_on=="on"){
            binding.jobPreviewLay.badgeId.visibility = View.VISIBLE
            binding.jobPreviewLay.duratiobSection.visibility = View.VISIBLE
            if(date_4_boost.isNotEmpty()){
                binding.jobPreviewLay.DurationLabel2.text = date_4_boost
            }
            else{
                val today = Calendar.getInstance().time
                val dateFormat = SimpleDateFormat("YYYY-MM-dd", Locale.getDefault())
                val formattedDate = dateFormat.format(today)
                binding.jobPreviewLay.DurationLabel2.text ="${formattedDate} - continue"
            }
        }
        else{
            binding.jobPreviewLay.badgeId.visibility = View.GONE
            binding.jobPreviewLay.duratiobSection.visibility = View.GONE
        }


    }

    override fun onClick(p0: View?) {
        if (!::selectedStates.isInitialized || !::selectedCity.isInitialized) {
            Toast.makeText(this, "please select State & City", Toast.LENGTH_SHORT).show()
            return
        }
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
                if (binding.toolbar.title.text == resources.getString(R.string.jobPreview)){ // if job preview screen is shown then show form on back press
                    binding.toolbar.title.text = resources.getString(R.string.postYulysJob)
                    binding.jobPreviewLay.jobPreview.visibility = View.GONE
                    binding.jobFormLay.visibility = View.VISIBLE
                }else {
                    finish()
                }
            }

            R.id.addPreDefinedQTitle -> {
                for(u in 0 until definedQuestionList.size){
                    questionList.add(definedQuestionList[u].title.toString())
                }
                questionAdapter.notifyItemInserted(questionList.size)
                previewQuestionAdapter.notifyItemInserted(questionList.size)
            }
            R.id.addSkillBtn ->{
                addSkillAndQuestionFunction("skill")
            }
            R.id.addQuestionBtn ->{
                addSkillAndQuestionFunction("question")
            }
        }
    }

    /**
     * callback function to for country & state listener
     * @param status api status parameter along with type (country or state)
     * */
    override fun onStatus(status: String) {
        when(status){
            "200 country" -> setCountrySpinner()
            "200 state" -> setStatesSpinner()
            "200 city" -> {
                setCitySpinner()
                jobData?.let { jobData ->
                    selectedCity = jobData.city.toString()
                    val selectedCityIndex: Int = Countries.cityList!!.indexOfFirst { it.name.lowercase() == jobData.city.toString().lowercase() }
                    if (selectedCityIndex > -1) {
                        selectedCity = Countries.cityList!![selectedCityIndex].name
                        binding.spinnerCity.setSelection(selectedCityIndex)
                    }
                    if (selectedStates == "N/A"){
                        binding.spinnerState.setSelection(0)
                    }
                }
            }
            else -> Toast.makeText(this@PostJob, "$status", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onLoading(isLoading: Boolean){
        if (isLoading) {
            if (!csLoadingDialog.isAdded()) {
                csLoadingDialog.show(supportFragmentManager, "LoadingDialogCountryPostJob")
            }
        } else if (csLoadingDialog.isAdded()){
            csLoadingDialog.dismiss()
        }
    }

    private fun showCardListInSelectOption(){
        val sessionManager = SessionManager(this)
        token = sessionManager.getValue(SessionManager.tokenKey)
        cardList.clear()
        cardIdMap.clear()
        // Set up Spinner adapter
        val spinner: Spinner = findViewById(R.id.selectCardOption)
        adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            cardList
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter

        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                val selectedLabel = parent.getItemAtPosition(position) as String
                cardId_4_boost = cardIdMap[selectedLabel] ?: 0

//                Toast.makeText(this@PostJob, "Selected: $selectedLabel (ID: $cardId_4_boost)",Toast.LENGTH_SHORT).show()

            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                // Optional: handle when no item is selected
            }
        }


        carModel.getCardForSelect(token)
        carModel.card.observe(this, Observer { response ->
            response?.let {
                cardList.clear()
                val uniqueLabels = mutableSetOf<String>()
                it.data.forEach { card ->
                    var cardLabel = ""
                    if (card.cardType=="paypal"){
                        if(card.paypalType=="" || card.paypalType==null){
//                            cardLabel = "${card.last4} (${card.cardType?.replaceFirstChar { it.uppercase() }})"
                            cardLabel = "${card.last4} (Paypal)"
//                            cardLabel = "Paypal"
                        }
                        else{
//                            cardLabel = " ${card.last4}  (${card.paypalType?.replaceFirstChar { it.uppercase() }} - ${card.cardType?.replaceFirstChar { it.uppercase() }})"
//                            cardLabel = "Paypal"
                            cardLabel = "${card.last4} (Paypal)"

                        }
                    }else{
                        cardLabel = "**** **** **** ${card.last4}  (${card.cardType?.replaceFirstChar { it.uppercase() }})"
                    }


                    if (!cardIdMap.containsKey(cardLabel)) {
                        uniqueLabels.add(cardLabel)
                        cardIdMap[cardLabel] = card.id ?: 0
                    }
                    uniqueLabels.add(cardLabel)
                    isCardLoaded = true
                    setupDateRangePicker()
                }

                cardList.clear()
                cardList.addAll(uniqueLabels)
                adapter.notifyDataSetChanged()
                var hideBoostCheckbox = false
                if (uniqueLabels.isEmpty() || uniqueLabels.size == 0) {
                    hideBoostCheckbox=true
                    initUserDefaulterViewModel(hideBoostCheckbox)
                }
                else{
                    hideBoostCheckbox=false
                    initUserDefaulterViewModel(hideBoostCheckbox)
                }
            }
        })



//

    }

    private fun setupDateRangePicker() {
        val constraintsBuilder = CalendarConstraints.Builder()
            .setValidator(DateValidatorPointForward.now()) // disables all dates before today

        val dateRangePicker = MaterialDatePicker.Builder.dateRangePicker()
            .setTitleText("Start date - End date")
            .setCalendarConstraints(constraintsBuilder.build())
            .build()

        val dateRangePickerText: TextView = findViewById(R.id.dateRangePicker)
        dateRangePickerText.setOnClickListener {
            if (!dateRangePicker.isAdded) {
                dateRangePicker.show(supportFragmentManager, "date_range_picker")
            }
        }

        dateRangePicker.addOnPositiveButtonClickListener { selection ->
            val formatter = SimpleDateFormat("YYYY-MM-dd", Locale.US)
            val startDate = formatter.format(Date(selection.first))
            val endDate = formatter.format(Date(selection.second))
            dateRangePickerText.text = "$startDate to $endDate"
            date_4_boost = "$startDate to $endDate"
        }
    }

    private fun showBoostJobTermsDialog() {
        val introText = "Sponsor your job to quickly find and hire the right fit for your organization. " +
                "Boosting your job means your job listing will get better visibility and show up more often in search results, " +
                "making it easier for job seekers to find and apply.\n\n"

        val boldHeader = "Quickly review our terms for a sponsored job:\n\n"

        val bulletPoints = listOf(
            "Boosting a job puts your opening at the top of relevant job search pages.",
            "You can boost a job for a minimum of 2 days.",
            "We charge a minimal amount of \$3 per day for a job boost.",
            "You can use “Urgently Hiring” badge for free for the first 2 days.",
            "We will charge only \$1 per day after 2 days of continuous usage of “Urgently Hiring” badge.",
            "You can always update amount, pause or close your boosted job from your employer dashboard.",
            "Adding a valid credit card or PayPal is mandatory before boosting a job."
        )

        val builder = SpannableStringBuilder()

        // Add intro paragraph
        builder.append(introText)

        // Add bold header
        val startBold = builder.length
        builder.append(boldHeader)
        builder.setSpan(
            StyleSpan(Typeface.BOLD),
            startBold,
            builder.length,
            Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
        )

        // Bold keywords logic
        val boldOnce = mutableSetOf<String>() // for one-time-bold phrases
        val phrasesToBoldOnce = listOf("2 days")
        val phrasesToBoldAlways = listOf("\$3 per day", "Urgently Hiring")

        bulletPoints.forEach { point ->
            val bulletText = SpannableString("$point\n")

            // Custom bold bullet
            bulletText.setSpan(
                BulletSpan(20, Color.BLACK, 6), // gap = 20px, bullet = black, radius = 12px
                0,
                bulletText.length,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )

            // Bold "once" phrases (like "2 days") only first time
            phrasesToBoldOnce.forEach { phrase ->
                if (!boldOnce.contains(phrase)) {
                    val start = point.indexOf(phrase)
                    if (start >= 0) {
                        bulletText.setSpan(
                            StyleSpan(Typeface.BOLD),
                            start,
                            start + phrase.length,
                            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                        )
                        boldOnce.add(phrase)
                    }
                }
            }

            // Bold "always" phrases
            phrasesToBoldAlways.forEach { phrase ->
                var searchStart = 0
                while (true) {
                    val start = point.indexOf(phrase, searchStart)
                    if (start == -1) break
                    bulletText.setSpan(
                        StyleSpan(Typeface.BOLD),
                        start,
                        start + phrase.length,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                    )
                    searchStart = start + phrase.length
                }
            }

            builder.append(bulletText)
        }

        // Scrollable TextView
        val scrollView = ScrollView(this)
        val textView = TextView(this).apply {
            text = builder
            textSize = 15f
            typeface = Typeface.SANS_SERIF
            setLineSpacing(10f, 1.1f)
            textAlignment = View.TEXT_ALIGNMENT_VIEW_START
            setPadding(48, 48, 48, 48)
        }
        scrollView.addView(textView)

        // Show the AlertDialog
        AlertDialog.Builder(this)
            .setTitle("Boost Job Terms")
            .setView(scrollView)
            .setPositiveButton("Okay") { dialog, _ -> dialog.dismiss() }
            .show()
    }


}