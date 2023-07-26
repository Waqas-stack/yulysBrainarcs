package com.yulys.jobsearch.activities.resume

import android.app.DatePickerDialog
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.view.View.OnClickListener
import android.widget.AdapterView
import android.widget.Toast
import com.google.gson.Gson
import com.yulys.jobsearch.R
import com.yulys.jobsearch.adapters.MySpinnerAdapter
import com.yulys.jobsearch.databinding.ActivityAddEducationBinding
import com.yulys.jobsearch.databinding.ActivityExperienceFormBinding
import com.yulys.jobsearch.model.apiParams.EducationParam
import com.yulys.jobsearch.model.apiResponse.Education
import com.yulys.jobsearch.model.apiResponse.Experience
import com.yulys.jobsearch.utils.Constants
import com.yulys.jobsearch.utils.SessionManager
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.*
import kotlin.collections.HashMap

class ExperienceForm : AppCompatActivity(), OnClickListener {
    private lateinit var binding: ActivityExperienceFormBinding
    private var experience: Experience? = null
    private lateinit var selectedCountry: String
    private lateinit var selectedState: String
    private lateinit var selectedCity: String
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityExperienceFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        intent?.let {
            experience = it.getParcelableExtra("experience") as Experience?
        }
        init()
//        initViewModel()
        setOnClick()
        if (experience != null){ // set old data for update
            binding.addBtn.text = "Update"
            setEditData()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
//        removeViewModelListeners()
    }

    private fun init(){
        binding.toolbar.title.text = resources.getString(R.string.workExperience)

    }

    private fun setEditData(){
        experience?.let {
//            binding.editInstitution.setText(it.institution)
//            binding.editDegree.setText(it.degree)
//            binding.editMajor.setText(it.major)
//            binding.studyFromText.text = it.study_from
//            binding.studyToText.text = it.study_to
//
//            /** function to set already selected employment type*/
//            when(it.degree_type.toString()){
//                "middle_school" -> binding.spinnerDegreeType.setSelection(1)
//                "high_school" -> binding.spinnerDegreeType.setSelection(2)
//                "intermediate" -> binding.spinnerDegreeType.setSelection(3)
//                "bachelor(s)" -> binding.spinnerDegreeType.setSelection(4)
//                "master(s)" -> binding.spinnerDegreeType.setSelection(5)
//                "doctorate" -> binding.spinnerDegreeType.setSelection(6)
//            }
        }
    }

    private fun setOnClick(){
        binding.toolbar.backBtn.setOnClickListener(this)
        binding.addBtn.setOnClickListener(this)
        binding.cancelBtn.setOnClickListener(this)
        binding.startDateText.setOnClickListener(this)
        binding.endDateText.setOnClickListener(this)
    }

//    /**
//     * function to initialize view model listeners
//     * */
//    private fun initViewModel(){
//        viewModel.updateResResponse.observe(this) {
//            if (it.status == 200) {
//                Toast.makeText(this, it.message, Toast.LENGTH_SHORT).show()
//                it.data?.let {list ->
//                    if (list.isNotEmpty()){
//                        val returnIntent = Intent()
//                        returnIntent.putExtra("user", list[0])
//                        returnIntent.putExtra("type", "experience")
//                        setResult(RESULT_OK, returnIntent)
//                        finish()
//                    }else {
//                        Toast.makeText(this, "data list is empty", Toast.LENGTH_SHORT).show()
//                    }
//                }
//            } else {
//                Toast.makeText(this, it.message, Toast.LENGTH_SHORT).show()
//            }
//        }
//
//        viewModel.errorMessage.observe(this) {
//            Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
//        }
//
//        viewModel.loading.observe(this) { isLoading ->
//            if (isLoading) {
//                loadingDialog.show(supportFragmentManager, "LoadingDialogUpdateResume")
//            } else {
//                loadingDialog.dismiss()
//            }
//
//        }
//
//    }
//    /**
//     * function to remove view model callback listeners
//     * */
//    private fun removeViewModelListeners(){
//        viewModel.updateResResponse.removeObservers(this)
//        viewModel.errorMessage.removeObservers(this)
//        viewModel.loading.removeObservers(this)
//    }

    private fun updateExperience(){

        if (binding.editCompanyName.text.isEmpty()){
            binding.editCompanyName.error = "Please Enter Company Name"
            binding.editCompanyName.requestFocus()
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

        if (binding.endDateText.text.isEmpty()){
            binding.endDateText.error = "Please enter end Date"
            binding.endDateText.requestFocus()
            return
        }

//        val list = mutableListOf<EducationParam>()
//
//        val paramsMap: MutableMap<String, Any> = HashMap()
//        val userMap: MutableMap<String, Any> = HashMap()
//        list.add(
//            EducationParam(if (education != null) education?.id.toString() else "",
//            binding.editInstitution.text.toString(),
//            binding.editDegree.text.toString(),
//            selectedDegreeType,
//            binding.studyFromText.text.toString(),
//            binding.studyToText.text.toString(),
//            binding.editMajor.text.toString(),
//            "")
//        )
//
//        userMap["work_experiences_attributes"] = list
//        paramsMap["user"] = userMap
//
//        val json = Gson().toJson(paramsMap)
//        val requestBody: RequestBody = json.toRequestBody("application/json".toMediaTypeOrNull())
//        viewModel.updateResumeEducation(sessionManager.getValue(SessionManager.tokenKey),
//            sessionManager.getIntValue(SessionManager.userIdKey),requestBody)
    }

    override fun onClick(p0: View?) {
        when(p0?.id){
            R.id.backBtn -> {
                finish()
            }
            R.id.addBtn -> {
                updateExperience()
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
            R.id.cancelBtn -> {
                finish()
            }
        }
    }
}