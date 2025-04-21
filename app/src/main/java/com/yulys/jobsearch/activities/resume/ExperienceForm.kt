package com.yulys.jobsearch.activities.resume

import android.app.DatePickerDialog
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.text.Editable
import android.text.Html
import android.view.View
import android.view.View.OnClickListener
import android.widget.AdapterView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.core.text.parseAsHtml
import com.yulys.jobsearch.R
import com.yulys.jobsearch.databinding.ActivityExperienceFormBinding
import com.google.gson.Gson
import com.yulys.jobsearch.adapters.MySpinnerAdapter
import com.yulys.jobsearch.dialogs.MyAlertDialogs
import com.yulys.jobsearch.fragments.BottomSheetFragment
import com.yulys.jobsearch.importantFunctions.CountryAndStateClass
import com.yulys.jobsearch.importantFunctions.LoadingDialog
import com.yulys.jobsearch.interfaces.AlertDialogListener
import com.yulys.jobsearch.interfaces.CountryListener
import com.yulys.jobsearch.interfaces.StatusListener
import com.yulys.jobsearch.model.apiParams.EducationParam
import com.yulys.jobsearch.model.apiParams.ExperienceParam
import com.yulys.jobsearch.model.apiResponse.CountryData
import com.yulys.jobsearch.model.apiResponse.Education
import com.yulys.jobsearch.model.apiResponse.Experience
import com.yulys.jobsearch.utils.Constants
import com.yulys.jobsearch.utils.Countries
import com.yulys.jobsearch.utils.SessionManager
import com.yulys.jobsearch.viewModels.UpdateResumeViewModel
import dagger.hilt.android.AndroidEntryPoint
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.*
import javax.inject.Inject
import kotlin.collections.HashMap

@AndroidEntryPoint
class ExperienceForm : AppCompatActivity(), OnClickListener, CountryListener {
    private lateinit var binding: ActivityExperienceFormBinding
    private var experience: Experience? = null
    private val viewModel: UpdateResumeViewModel by viewModels()
    private val countriesAndState by lazy { CountryAndStateClass(this, this) }
    private lateinit var selectedCountry: String
    private lateinit var selectedCountryName: String
    private lateinit var selectedState: String
    private lateinit var selectedStatesName: String
    private lateinit var selectedCity: String
    private lateinit var selectedJobType: String
    private var isCurrentlyWorking = "0"
    @Inject
    lateinit var sessionManager: SessionManager
    @Inject
    lateinit var loadingDialog: LoadingDialog
    private val csLoadingDialog by lazy { LoadingDialog() }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityExperienceFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        intent?.let {
            experience = it.getParcelableExtra("experience") as Experience?
        }
        init()
        callCountriesApi()
        initViewModel()
        setOnClick()
        if (experience != null){ // set old data for update
            binding.addBtn.text = "Update"
            setEditData()
        }else{
            binding.deleteBtn.visibility = View.GONE
            binding.cancelBtn.visibility = View.GONE
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        removeViewModelListeners()
    }

    private fun init(){
        binding.toolbar.title.text = resources.getString(R.string.workExperience)

        binding.spinnerJobType.adapter = MySpinnerAdapter(this, Constants.getSpinnerModel("employment", null, null))
        selectedJobType = Constants.employmentTypes[0]
        binding.spinnerJobType.onItemSelectedListener = object : AdapterView.OnItemSelectedListener{
            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) {

                if(binding.spinnerJobType.selectedItemPosition >= 0){
                    when(Constants.employmentTypes[p2]){
                        "Full Time" -> selectedJobType = "full_time"
                        "Part Time" -> selectedJobType = "part_time"
                        "Contract" -> selectedJobType = "contract"
                        "Temporary" -> selectedJobType = "temporary"
                        "Internship" -> selectedJobType = "internship"
                        "Fresher" -> selectedJobType = "fresher"
                    }
                }

            }

            override fun onNothingSelected(p0: AdapterView<*>?) {}
        }

        binding.currentlyWorkingCheckBox.setOnCheckedChangeListener{ buttonView, isChecked ->
            if (isChecked){
                isCurrentlyWorking = "1"
                binding.endDateLay.visibility = View.GONE
            }else {
                isCurrentlyWorking = "0"
                binding.endDateLay.visibility = View.VISIBLE
            }
        }

    }

    private fun setEditData(){
        experience?.let {
            binding.editCompanyName.setText(it.company_name)
            val descriptionHtml = it.description ?: ""
            binding.editJobDescription.text = Html.fromHtml(descriptionHtml,Html.FROM_HTML_MODE_COMPACT) as Editable?
            binding.editJobTitle.setText(it.job_title)
            binding.startDateText.text = it.starting
            binding.endDateText.text = it.ending

            /** if currentWork = 0 set checkbox false else true*/
            it.current_work?.let { currentWork ->
                binding.currentlyWorkingCheckBox.isChecked = currentWork
                if (currentWork){
                    isCurrentlyWorking = "1"
                    binding.endDateLay.visibility = View.GONE
                }else {
                    isCurrentlyWorking = "0"
                    binding.endDateLay.visibility = View.VISIBLE
                }
            }

            /** function to set already selected employment type*/
            when(it.job_type.toString()){
                "full_time" -> binding.spinnerJobType.setSelection(0)
                "part_time" -> binding.spinnerJobType.setSelection(1)
                "contract" -> binding.spinnerJobType.setSelection(2)
                "temporary" -> binding.spinnerJobType.setSelection(3)
                "internship" -> binding.spinnerJobType.setSelection(4)
                "fresher" -> binding.spinnerJobType.setSelection(5)
            }
            if (it.submitted_for_verification && (it.decision == "pending" || it.decision == "accepted")){
                binding.editCompanyName.setEnabled(false)
                binding.editJobTitle.setEnabled(false)
                binding.startDateText.setEnabled(false)
                binding.endDateText.setEnabled(false)
                binding.currentlyWorkingCheckBox.setEnabled(false)
                binding.addBtn.visibility = View.GONE
                binding.spinnerJobType.setEnabled(false)
                binding.spinnerCountry.setEnabled(false)
                binding.spinnerState.setEnabled(false)
                binding.spinnerCity.setEnabled(false)
                binding.cancelBtn.visibility = View.GONE
            }

            if (it.decision == "accepted"){
                binding.deleteBtn.visibility = View.VISIBLE
                binding.cancelBtn.visibility = View.GONE
            }else if (it.submitted_for_verification && it.decision == "pending"){
                binding.deleteBtn.visibility = View.GONE
                binding.cancelBtn.visibility = View.GONE
            }
        }
    }

    private fun setOnClick(){
        binding.toolbar.backBtn.setOnClickListener(this)
        binding.addBtn.setOnClickListener(this)
        binding.cancelBtn.setOnClickListener(this)
        binding.deleteBtn.setOnClickListener(this)
        binding.startDateText.setOnClickListener(this)
        binding.endDateText.setOnClickListener(this)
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

    /**
     * function to set country spinner after api call
     * */
    private fun setCountrySpinner(){
        binding.spinnerCountry.adapter = MySpinnerAdapter(this@ExperienceForm, Constants.getSpinnerModel("country", null, Countries.countriesList))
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
        if (experience != null) { // set old data for update when coming from edit
            experience?.let { experienceData ->
                selectedCountry = experienceData.country.toString()
                val selectedCountryIndex: Int = Countries.countriesList!!.indexOfFirst { it.code.lowercase() == experienceData.country.toString().lowercase() }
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
            selectedState = Countries.statesList!![0].code
            selectedStatesName = Countries.statesList!![0].name
            binding.spinnerState.onItemSelectedListener = object : AdapterView.OnItemSelectedListener{
                override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) {

                    if(binding.spinnerState.selectedItemPosition >= 0){
                        selectedState = Countries.statesList!![p2].code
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
        if (experience != null) { // set old data for update when coming from edit
            experience?.let { experienceData ->
                selectedState = experienceData.state.toString()
                val selectedStateIndex: Int = Countries.statesList!!.indexOfFirst { it.code.lowercase() == experienceData.state.toString().lowercase() }
                if (selectedStateIndex > -1) {
                    selectedStatesName = Countries.statesList!![selectedStateIndex].name
                    binding.spinnerState.setSelection(selectedStateIndex)
                }
                if (::selectedState.isInitialized && selectedState == "N/A"){
//                if (selectedState == "N/A"){
                    Countries.cityList?.clear()
                    Countries.cityList?.add(0, CountryData("00","Select City"))
                    setCitySpinner()
                }
            }
        }else {
            if (Countries.statesList!!.size > 1){
                selectedState = Countries.statesList!![1].code
                callCityApi()
            }else {
                Toast.makeText(this, "states not found", Toast.LENGTH_SHORT).show()
                Countries.cityList?.clear()
                Countries.cityList?.add(0, CountryData("00","Select City"))
                setCitySpinner()
            }
            selectedState = Countries.statesList!![0].code // set this method to handle first option of spinner as select state
        }
    }

    /**
     * function to call city api
     * */
    private fun callCityApi(){
        countriesAndState.callFor("city", sessionManager.getValue(SessionManager.tokenKey), selectedCountry, selectedState)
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
     * function to initialize view model listeners
     * */
    private fun initViewModel(){
        viewModel.updateResResponse.observe(this) {
            if (it.status == 200) {
                Toast.makeText(this, it.message, Toast.LENGTH_SHORT).show()
                it.data?.let {list ->
                    if (list.isNotEmpty()){
                        val returnIntent = Intent()
                        returnIntent.putExtra("user", list[0])
                        returnIntent.putExtra("type", "experience")
                        setResult(RESULT_OK, returnIntent)
                        finish()
                    }else {
                        Toast.makeText(this, "data list is empty", Toast.LENGTH_SHORT).show()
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
                val existingDialog = supportFragmentManager.findFragmentByTag("LoadingDialogUpdateResume")
                if (existingDialog == null) {
                    loadingDialog.show(supportFragmentManager, "LoadingDialogUpdateResume")
                }
//                loadingDialog.show(supportFragmentManager, "LoadingDialogUpdateResume")
            } else {
                if (loadingDialog.isAdded) {
                    loadingDialog.dismiss()
                }
            }

        }

    }
    /**
     * function to remove view model callback listeners
     * */
    private fun removeViewModelListeners(){
        viewModel.updateResResponse.removeObservers(this)
        viewModel.errorMessage.removeObservers(this)
        viewModel.loading.removeObservers(this)
    }

    private fun updateExperience(isDelete: Boolean){

        if (isDelete == false){
            if (binding.editCompanyName.text.isEmpty()){
                binding.editCompanyName.error = "Please Enter Company Name"
                binding.editCompanyName.requestFocus()
                return
            }

            if (binding.editJobDescription.text.isEmpty()){
                binding.editJobDescription.error = "Please Enter Description"
                binding.editJobDescription.requestFocus()
                return
            }

            if (binding.jobTitle.text.isEmpty()){
                binding.jobTitle.error = "Please Enter job Title"
                binding.jobTitle.requestFocus()
                return
            }

            if (binding.startDateText.text.isEmpty()){
                binding.startDateText.error = "Please enter Start Date"
                binding.startDateText.requestFocus()
                return
            }

            if (isCurrentlyWorking == "0") { // if currently working is not selected
                if (binding.endDateText.text.isEmpty()) {
                    binding.endDateText.error = "Please enter end Date"
                    binding.endDateText.requestFocus()
                    return
                }
            }
            if (!::selectedState.isInitialized || !::selectedCity.isInitialized) {
                Toast.makeText(this, "please select State & City", Toast.LENGTH_SHORT).show()
                return
            }

            if (selectedState == "00"){
                selectedState = "N/A"
            }
            if (selectedCity == "Select City"){
                selectedCity = "N/A"
            }
        }else{
            selectedState = "N/A"
            selectedCity = "N/A"
        }


        val list = mutableListOf<ExperienceParam>()

        val paramsMap: MutableMap<String, Any> = HashMap()
        val userMap: MutableMap<String, Any> = HashMap()
        list.add(
            ExperienceParam(if (experience != null) experience?.id.toString() else "",
                binding.editCompanyName.text.toString(),
                binding.editJobTitle.text.toString(),
                binding.editJobDescription.text.toString(),
                selectedCountry,
                selectedState,
                selectedCity,
                selectedJobType,
                isCurrentlyWorking,
                binding.startDateText.text.toString(),
                binding.endDateText.text.toString(),
                if (isDelete) "1" else "")
        )

        userMap["work_experiences_attributes"] = list
        paramsMap["user"] = userMap

        val json = Gson().toJson(paramsMap)
        val requestBody: RequestBody = json.toRequestBody("application/json".toMediaTypeOrNull())
        viewModel.updateResume(sessionManager.getValue(SessionManager.tokenKey),
            sessionManager.getIntValue(SessionManager.userIdKey),requestBody)
    }

    override fun onClick(p0: View?) {
        when(p0?.id){
            R.id.backBtn -> {
                finish()
            }
            R.id.addBtn -> {
                updateExperience(false)
            }
            R.id.startDateText -> {
                val newCalendar: Calendar = Calendar.getInstance()
                DatePickerDialog(this, { view, year, monthOfYear, dayOfMonth ->
                    val newDate: Calendar = Calendar.getInstance()
                    newDate.set(year, monthOfYear, dayOfMonth)
                    binding.startDateText.text = "$year-${monthOfYear+1}-$dayOfMonth"
                },
                    newCalendar.get(Calendar.YEAR),
                    newCalendar.get(Calendar.MONTH),
                    newCalendar.get(Calendar.DAY_OF_MONTH)).show()

            }
            R.id.endDateText -> {
                val newCalendar: Calendar = Calendar.getInstance()
                DatePickerDialog(this, { view, year, monthOfYear, dayOfMonth ->
                    val newDate: Calendar = Calendar.getInstance()
                    newDate.set(year, monthOfYear, dayOfMonth)
                    binding.endDateText.text = "$year-${monthOfYear+1}-$dayOfMonth"
                },
                    newCalendar.get(Calendar.YEAR),
                    newCalendar.get(Calendar.MONTH),
                    newCalendar.get(Calendar.DAY_OF_MONTH)).show()

            }
            R.id.deleteBtn -> {
                MyAlertDialogs.showDialog(this,
                    "Alert",
                    "Are you sure you want to delete",
                    "Yes", "Cancel", object : AlertDialogListener {
                        override fun onNegativeClick() {}
                        override fun onPositiveClick() {
                            updateExperience(true)
                        }
                    }) }
            R.id.cancelBtn -> {
//                finish()
                val bottomSheetFragment = BottomSheetFragment()
                val bundle = Bundle()
                bundle.putString("action", "verification")
                bottomSheetFragment.arguments = bundle
                bottomSheetFragment.show(supportFragmentManager, bottomSheetFragment.tag)
            }
        }
    }

    override fun onStatus(status: String) {
        when(status){
            "200 country" -> setCountrySpinner()
            "200 state" -> setStatesSpinner()
            "200 city" -> {
                setCitySpinner()
                if (experience != null) { // set old data for update when coming from edit
                    experience?.let { experienceData ->
                        selectedCity = experienceData.city.toString()
                        val selectedCityIndex: Int = Countries.cityList!!.indexOfFirst { it.name.lowercase() == experienceData.city.toString().lowercase() }
                        if (selectedCityIndex > -1) {
                            selectedCity = Countries.cityList!![selectedCityIndex].name
                            binding.spinnerCity.setSelection(selectedCityIndex)
                        }
                    }
                }
            }
            else -> Toast.makeText(this@ExperienceForm, "$status", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onLoading(isLoading: Boolean) {
//        if (isLoading) {
//            csLoadingDialog.show(supportFragmentManager, "LoadingDialogCountryExperience")
//        } else {
//            csLoadingDialog.dismiss()
//        }

        val tag = "LoadingDialogCountryExperience"
        val existing = supportFragmentManager.findFragmentByTag(tag)

        if (isLoading) {
            if (existing == null && !supportFragmentManager.isStateSaved) {
                csLoadingDialog.show(supportFragmentManager, tag)
            }
        } else {
            if (csLoadingDialog.isAdded) {
                csLoadingDialog.dismiss()
            }
        }
    }

}