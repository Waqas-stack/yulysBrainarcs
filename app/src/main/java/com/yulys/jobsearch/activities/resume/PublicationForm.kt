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
import com.yulys.jobsearch.databinding.ActivityPublicationFormBinding
import com.yulys.jobsearch.dialogs.MyAlertDialogs
import com.yulys.jobsearch.importantFunctions.LoadingDialog
import com.yulys.jobsearch.interfaces.AlertDialogListener
import com.yulys.jobsearch.model.apiParams.ProjectParam
import com.yulys.jobsearch.model.apiParams.PublicationParam
import com.yulys.jobsearch.model.apiResponse.Projects
import com.yulys.jobsearch.model.apiResponse.Publications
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
class PublicationForm : AppCompatActivity(), OnClickListener {
    private lateinit var binding: ActivityPublicationFormBinding
    private var publication: Publications? = null
    private val viewModel: UpdateResumeViewModel by viewModels()
    @Inject
    lateinit var sessionManager: SessionManager
    @Inject
    lateinit var loadingDialog: LoadingDialog
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPublicationFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        intent?.let {
            publication = it.getParcelableExtra("publication") as Publications?
        }
        init()
        initViewModel()
        setOnClick()
        if (publication != null){ // set old data for update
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
        binding.toolbar.title.text = resources.getString(R.string.awardAndPublication)
    }

    private fun setEditData(){
        publication?.let {
            binding.editTitle.setText(it.title)
            binding.editUrl.setText(it.link)
            binding.dateText.text = it.month
            binding.editDescription.setText(it.description)

        }
    }

    private fun setOnClick(){
        binding.toolbar.backBtn.setOnClickListener(this)
        binding.addBtn.setOnClickListener(this)
        binding.cancelBtn.setOnClickListener(this)
        binding.deleteBtn.setOnClickListener(this)
        binding.dateText.setOnClickListener(this)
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
                        returnIntent.putExtra("type", "publication")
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

    private fun updatePublication(isDelete: Boolean){

        if (binding.editTitle.text.isEmpty()){
            binding.editTitle.error = "Please Enter Title"
            binding.editTitle.requestFocus()
            return
        }

        if (binding.editUrl.text.isEmpty()){
            binding.editUrl.error = "Please Enter Url"
            binding.editUrl.requestFocus()
            return
        }

        if (binding.dateText.text.isEmpty()){
            binding.dateText.error = "Please enter Date"
            binding.dateText.requestFocus()
            return
        }

        if (binding.editDescription.text.isEmpty()){
            binding.editDescription.error = "Please enter Description"
            binding.editDescription.requestFocus()
            return
        }

        val list = mutableListOf<PublicationParam>()

        val paramsMap: MutableMap<String, Any> = HashMap()
        val userMap: MutableMap<String, Any> = HashMap()
        list.add(
            PublicationParam(if (publication != null) publication?.id.toString() else "",
                binding.editTitle.text.toString(),
                binding.editUrl.text.toString(),
                binding.dateText.text.toString(),
                binding.editDescription.text.toString(),
                if (isDelete) "1" else "")
        )

        userMap["publications_attributes"] = list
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
                updatePublication(false)
            }
            R.id.dateText -> {
                val newCalendar: Calendar = Calendar.getInstance()
                DatePickerDialog(this, { view, year, monthOfYear, dayOfMonth ->
                    val newDate: Calendar = Calendar.getInstance()
                    newDate.set(year, monthOfYear, dayOfMonth)
                    binding.dateText.text = "$year-${monthOfYear+1}-$dayOfMonth"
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
                            updatePublication(true)
                        }
                    })
            }
            R.id.cancelBtn -> {
                finish()
            }
        }
    }
}