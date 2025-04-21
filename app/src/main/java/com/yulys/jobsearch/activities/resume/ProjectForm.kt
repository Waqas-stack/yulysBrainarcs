package com.yulys.jobsearch.activities.resume

import android.app.DatePickerDialog
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.view.View.OnClickListener
import android.widget.Toast
import androidx.activity.viewModels
import com.google.gson.Gson
import com.yulys.jobsearch.R
import com.yulys.jobsearch.databinding.ActivityProjectFormBinding
import com.yulys.jobsearch.dialogs.MyAlertDialogs
import com.yulys.jobsearch.importantFunctions.LoadingDialog
import com.yulys.jobsearch.interfaces.AlertDialogListener
import com.yulys.jobsearch.model.apiParams.ProjectParam
import com.yulys.jobsearch.model.apiResponse.Projects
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
class ProjectForm : AppCompatActivity(), OnClickListener {
    private lateinit var binding: ActivityProjectFormBinding
    private var project: Projects? = null
    private val viewModel: UpdateResumeViewModel by viewModels()
    @Inject
    lateinit var sessionManager: SessionManager
    @Inject
    lateinit var loadingDialog: LoadingDialog
    private var curentlyOnGoing = "false"
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProjectFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        intent?.let {
            project = it.getParcelableExtra("project") as Projects?
        }
        init()
        initViewModel()
        setOnClick()
        if (project != null){ // set old data for update
            binding.addBtn.text = "Update"
            setEditData()
        }else{
            binding.deleteBtn.visibility = View.GONE
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        removeViewModelListeners()
    }

    private fun init(){
        binding.toolbar.title.text = resources.getString(R.string.projects)

        binding.noGoingCheckBox.setOnCheckedChangeListener{ buttonView, isChecked ->
            if (isChecked){
                curentlyOnGoing = "true"
                binding.endDateLay.visibility = View.GONE
            }else {
                curentlyOnGoing = "false"
                binding.endDateLay.visibility = View.VISIBLE
            }
        }
    }

    private fun setEditData(){
        project?.let {
            binding.editProjectName.setText(it.project_name)
            binding.editProjectUrl.setText(it.project_url)
            binding.startDateText.text = it.start_date
            binding.endDateText.text = it.end_date
            binding.editDescription.setText(it.description)

            /** if hasNoExpiry = false set checkbox false else true*/
            it.currently_ongoing?.let { currentWork ->
                binding.noGoingCheckBox.isChecked = currentWork
                if (currentWork){
                    curentlyOnGoing = "true"
                    binding.endDateLay.visibility = View.GONE
                }else {
                    curentlyOnGoing = "false"
                    binding.endDateLay.visibility = View.VISIBLE
                }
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
                        returnIntent.putExtra("type", "project")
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

    private fun updateProject(isDelete: Boolean){

        if (binding.editProjectName.text.isEmpty()){
            binding.editProjectName.error = "Please Enter Project Name"
            binding.editProjectName.requestFocus()
            return
        }

        if (binding.editProjectUrl.text.isEmpty()){
            binding.editProjectUrl.error = "Please Enter Project Url"
            binding.editProjectUrl.requestFocus()
            return
        }

        if (binding.startDateText.text.isEmpty()){
            binding.startDateText.error = "Please enter Start Date"
            binding.startDateText.requestFocus()
            return
        }

        if (curentlyOnGoing == "false") {
            if (binding.endDateText.text.isEmpty()) {
                binding.endDateText.error = "Please enter end Date"
                binding.endDateText.requestFocus()
                return
            }
        }

        if (binding.editDescription.text.isEmpty()){
            binding.editDescription.error = "Please enter Description"
            binding.editDescription.requestFocus()
            return
        }

        val list = mutableListOf<ProjectParam>()

        val paramsMap: MutableMap<String, Any> = HashMap()
        val userMap: MutableMap<String, Any> = HashMap()
        list.add(
            ProjectParam(if (project != null) project?.id.toString() else "",
                binding.editProjectName.text.toString(),
                binding.editProjectUrl.text.toString(),
                curentlyOnGoing,
                binding.startDateText.text.toString(),
                binding.endDateText.text.toString(),
                binding.editDescription.text.toString(),
                if (isDelete) "1" else "")
        )

        userMap["projects_attributes"] = list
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
                updateProject(false)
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
                            updateProject(true)
                        }
                    })
            }
            R.id.cancelBtn -> {
                finish()
            }
        }
    }
}