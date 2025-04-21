package com.yulys.jobsearch.activities.resume

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.View.OnClickListener
import android.view.inputmethod.EditorInfo
import android.widget.AdapterView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.google.android.flexbox.AlignItems
import com.google.android.flexbox.FlexDirection
import com.google.android.flexbox.FlexboxLayoutManager
import com.google.android.flexbox.JustifyContent
import com.google.gson.Gson
import com.yulys.jobsearch.R
import com.yulys.jobsearch.adapters.MySpinnerAdapter
import com.yulys.jobsearch.adapters.SkillsAdapter
import com.yulys.jobsearch.databinding.ActivityAddEducationBinding
import com.yulys.jobsearch.dialogs.MyAlertDialogs
import com.yulys.jobsearch.fragments.BottomSheetFragment
import com.yulys.jobsearch.importantFunctions.LoadingDialog
import com.yulys.jobsearch.interfaces.AlertDialogListener
import com.yulys.jobsearch.interfaces.ItemClickListener
import com.yulys.jobsearch.model.apiParams.EducationParam
import com.yulys.jobsearch.model.apiResponse.Education
import com.yulys.jobsearch.model.apiResponse.User
import com.yulys.jobsearch.utils.Constants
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
class EducationForm : AppCompatActivity(), OnClickListener {
    private lateinit var binding: ActivityAddEducationBinding
    private lateinit var selectedDegreeType: String
    private var education: Education? = null
    private val viewModel: UpdateResumeViewModel by viewModels()
    @Inject
    lateinit var loadingDialog: LoadingDialog
    private var isCurrentlyStudying = "0"
    @Inject
    lateinit var sessionManager: SessionManager
    private lateinit var skillsList: MutableList<String>
    private lateinit var skillsAdapter: SkillsAdapter
    private var check = "0"
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEducationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        intent?.let {
            education = it.getParcelableExtra("education") as Education?
        }
        init()
        initViewModel()
        setOnClick()
        if (education != null){ // set old data for update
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
        binding.toolbar.title.text = resources.getString(R.string.education)

        binding.spinnerDegreeType.adapter = MySpinnerAdapter(this, Constants.getSpinnerModel("degreeType", null, null))
        selectedDegreeType = Constants.degreeType[0]
        binding.spinnerDegreeType.onItemSelectedListener = object : AdapterView.OnItemSelectedListener{
            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) {

                if(binding.spinnerDegreeType.selectedItemPosition >= 0){
                    when(Constants.degreeType[p2]){
                        "None" -> selectedDegreeType = "none"
                        "Middle School" -> selectedDegreeType = "middle_school"
                        "High School" -> selectedDegreeType = "high_school"
                        "Intermediate" -> selectedDegreeType = "intermediate"
                        "Bachelor's" -> selectedDegreeType = "bachelor(s)"
                        "Master's" -> selectedDegreeType = "master(s)"
                        "Doctorate" -> selectedDegreeType = "doctorate"
                    }
                }

            }

            override fun onNothingSelected(p0: AdapterView<*>?) {}
        }

        binding.currentlyWorkingCheckBox.setOnCheckedChangeListener{ buttonView, isChecked ->
            if (isChecked){
                isCurrentlyStudying = "1"
                binding.endDateLay.visibility = View.GONE
            }else {
                isCurrentlyStudying = "0"
                binding.endDateLay.visibility = View.VISIBLE
            }
        }
        skillsList = mutableListOf()
        val layoutManager = FlexboxLayoutManager(this)
        layoutManager.flexDirection = FlexDirection.ROW
        layoutManager.justifyContent = JustifyContent.FLEX_START
        layoutManager.alignItems = AlignItems.FLEX_START
        binding.majorsRecycler.layoutManager = layoutManager
        skillsAdapter = SkillsAdapter(skillsList, true)
        binding.majorsRecycler.adapter = skillsAdapter
        skillsAdapter.itemListener = object : ItemClickListener {
            override fun onClick(position: Int) {
                if (check == "0"){
                    skillsList.removeAt(position)
                    skillsAdapter.notifyItemRemoved(position)
                    skillsAdapter.notifyItemRangeChanged(position, skillsList.size)
                }
            }
        }
    }

    private fun setEditData(){
        education?.let {
            binding.editInstitution.setText(it.institution)
            binding.editDegree.setText(it.degree)
//            binding.editMajor.setText(it.major)

            skillsList = it.major?.split(", ")!!.toMutableList()

            skillsAdapter.updateList(skillsList)
            binding.studyFromText.text = it.study_from
            binding.studyToText.text = it.study_to

            it.continues?.let { continues ->
                binding.currentlyWorkingCheckBox.isChecked = continues
                if (continues){
                    isCurrentlyStudying = "1"
                    binding.endDateLay.visibility = View.GONE
                }else {
                    isCurrentlyStudying = "0"
                    binding.endDateLay.visibility = View.VISIBLE
                }
            }

            /** function to set already selected employment type*/
            when(it.degree_type.toString()){
                "middle_school" -> binding.spinnerDegreeType.setSelection(1)
                "high_school" -> binding.spinnerDegreeType.setSelection(2)
                "intermediate" -> binding.spinnerDegreeType.setSelection(3)
                "bachelor(s)" -> binding.spinnerDegreeType.setSelection(4)
                "master(s)" -> binding.spinnerDegreeType.setSelection(5)
                "doctorate" -> binding.spinnerDegreeType.setSelection(6)
            }
            if (it.submitted_for_verification && (it.decision == "pending" || it.decision == "accepted")){
                binding.editInstitution.setEnabled(false)
                binding.editDegree.setEnabled(false)
                binding.editMajor1.setEnabled(false)
                check = "1"
                binding.studyFromText.setEnabled(false)
                binding.cancelBtn.visibility = View.GONE
                binding.studyToText.setEnabled(false)
                binding.spinnerDegreeType.setEnabled(false)
                binding.currentlyWorkingCheckBox.setEnabled(false)
                binding.addBtn.visibility = View.GONE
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
        binding.studyFromText.setOnClickListener(this)
        binding.studyToText.setOnClickListener(this)
        binding.addMajorBtn.setOnClickListener(this)

        binding.editMajor1.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                if (binding.editMajor1.text.isNotEmpty()) {
                    addSkillFunction()
                }
                true
            }
            false
        }
    }
    private fun addSkillFunction(){
        if (binding.editMajor1.text.isNotEmpty()) {
            val searchPredicate: (String) -> Boolean = { it.lowercase() == binding.editMajor1.text.trim().toString().lowercase() }
            val found = skillsList.any(searchPredicate)
            if (!found) {
                skillsList.add(binding.editMajor1.text.trim().toString())
                skillsAdapter.notifyItemInserted(skillsList.size)

                binding.editMajor1.setText("")
            }else {
                Toast.makeText(this, "already added", Toast.LENGTH_SHORT).show()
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
                        returnIntent.putExtra("type", "education")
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

    private fun updateEducation(isDelete: Boolean){
        var jobskills = ""
        if (isDelete == false){
            if (binding.editInstitution.text.isEmpty()){
                binding.editInstitution.error = "Please Enter Institution"
                binding.editInstitution.requestFocus()
                return
            }

            if (binding.editDegree.text.isEmpty()){
                binding.editDegree.error = "Please Enter Degree"
                binding.editDegree.requestFocus()
                return
            }

            if (binding.studyFromText.text.isEmpty()){
                binding.studyFromText.error = "Please From Date"
                binding.studyFromText.requestFocus()
                return
            }

            if (isCurrentlyStudying == "0") { // if currently Studying is not selected
                if (binding.studyToText.text.isEmpty()) {
                    binding.studyToText.error = "Please To Date"
                    binding.studyToText.requestFocus()
                    return
                }
            }

//        if (binding.studyToText.text.isEmpty()){
//            binding.studyToText.error = "Please To Date"
//            binding.studyToText.requestFocus()
//            return
//        }

//            if (binding.editMajor.text.isEmpty()){
//                binding.editMajor.error = "Please Enter Major"
//                binding.editMajor.requestFocus()
//                return
//            }


            if (selectedDegreeType == "none"){
                Toast.makeText(this, "please select degree type", Toast.LENGTH_SHORT).show()
                return
            }
        }
        if (skillsList.size > 0){
            for (u in 0 until skillsList.size){
                if (u == skillsList.size - 1){
                    jobskills += skillsList[u]
                }else {
                    jobskills += "${skillsList[u]}, "
                }
            }
        }

        val list = mutableListOf<EducationParam>()

        val paramsMap: MutableMap<String, Any> = HashMap()
        val userMap: MutableMap<String, Any> = HashMap()
        list.add(EducationParam(if (education != null) education?.id.toString() else "",
            binding.editInstitution.text.toString(),
            binding.editDegree.text.toString(),
            selectedDegreeType,
            isCurrentlyStudying,
            binding.studyFromText.text.toString(),
            binding.studyToText.text.toString(),
            jobskills,
            if (isDelete) "1" else "")
        )

        userMap["educations_attributes"] = list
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
                updateEducation(false)
            }
            R.id.studyFromText -> {
                val newCalendar: Calendar = Calendar.getInstance()
                DatePickerDialog(this, { view, year, monthOfYear, dayOfMonth ->
                        val newDate: Calendar = Calendar.getInstance()
                        newDate.set(year, monthOfYear, dayOfMonth)
                        binding.studyFromText.text = "$year-${monthOfYear+1}-$dayOfMonth"
                    },
                    newCalendar.get(Calendar.YEAR),
                    newCalendar.get(Calendar.MONTH),
                    newCalendar.get(Calendar.DAY_OF_MONTH)).show()

            }
            R.id.studyToText -> {
                val newCalendar: Calendar = Calendar.getInstance()
                DatePickerDialog(this, { view, year, monthOfYear, dayOfMonth ->
                    val newDate: Calendar = Calendar.getInstance()
                    newDate.set(year, monthOfYear, dayOfMonth)
                    binding.studyToText.text = "$year-${monthOfYear+1}-$dayOfMonth"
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
                            updateEducation(true)
                        }
                    })
            }
            R.id.cancelBtn -> {
//                finish()
                val bottomSheetFragment = BottomSheetFragment()
                val bundle = Bundle()
                bundle.putString("action", "verification")
                bottomSheetFragment.arguments = bundle
                bottomSheetFragment.show(supportFragmentManager, bottomSheetFragment.tag)
            }
            R.id.addMajorBtn ->{
                addSkillFunction()
            }
        }
    }
}