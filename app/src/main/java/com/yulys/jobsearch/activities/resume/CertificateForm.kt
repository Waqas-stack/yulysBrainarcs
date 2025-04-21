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
import com.yulys.jobsearch.databinding.ActivityCertificateFormBinding
import com.yulys.jobsearch.dialogs.MyAlertDialogs
import com.yulys.jobsearch.importantFunctions.LoadingDialog
import com.yulys.jobsearch.interfaces.AlertDialogListener
import com.yulys.jobsearch.model.apiParams.CertificationParam
import com.yulys.jobsearch.model.apiResponse.Certification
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
class CertificateForm : AppCompatActivity(), OnClickListener {
    private lateinit var binding: ActivityCertificateFormBinding
    private var certificate: Certification? = null
    private val viewModel: UpdateResumeViewModel by viewModels()
    @Inject
    lateinit var sessionManager: SessionManager
    @Inject
    lateinit var loadingDialog: LoadingDialog
    private var hasNoExpiry = "false"
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCertificateFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        intent?.let {
            certificate = it.getParcelableExtra("certificate") as Certification?
        }
        init()
        initViewModel()
        setOnClick()
        if (certificate != null){ // set old data for update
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
        binding.toolbar.title.text = resources.getString(R.string.certificates)

        binding.noExpiryCheckBox.setOnCheckedChangeListener{ buttonView, isChecked ->
            if (isChecked){
                hasNoExpiry = "true"
                binding.endDateLay.visibility = View.GONE
            }else {
                hasNoExpiry = "false"
                binding.endDateLay.visibility = View.VISIBLE
            }
        }
    }

    private fun setEditData(){
        certificate?.let {
            binding.editInstitution.setText(it.institute)
            binding.editCertificateName.setText(it.certificate_name)
            binding.startDateText.text = it.start_date
            binding.endDateText.text = it.expiry_date
            binding.editBriefSummary.setText(it.description)
            binding.editCertificateLink.setText(it.certificate_url)

            /** if hasNoExpiry = false set checkbox false else true*/
            it.continueP?.let { currentWork ->
                binding.noExpiryCheckBox.isChecked = currentWork
                if (currentWork){
                    hasNoExpiry = "true"
                    binding.endDateLay.visibility = View.GONE
                }else {
                    hasNoExpiry = "false"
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
                        returnIntent.putExtra("type", "certificate")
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

    private fun updateCertificate(isDelete: Boolean){

        if (binding.editInstitution.text.isEmpty()){
            binding.editInstitution.error = "Please Enter Institution"
            binding.editInstitution.requestFocus()
            return
        }

        if (binding.editCertificateName.text.isEmpty()){
            binding.editCertificateName.error = "Please Enter Certificate Name"
            binding.editCertificateName.requestFocus()
            return
        }

        if (binding.startDateText.text.isEmpty()){
            binding.startDateText.error = "Please enter Start Date"
            binding.startDateText.requestFocus()
            return
        }

        if (hasNoExpiry == "false") {
            if (binding.endDateText.text.isEmpty()) {
                binding.endDateText.error = "Please enter end Date"
                binding.endDateText.requestFocus()
                return
            }
        }

        if (binding.editBriefSummary.text.isEmpty()){
            binding.editBriefSummary.error = "Please enter Brief Summary"
            binding.editBriefSummary.requestFocus()
            return
        }

        val list = mutableListOf<CertificationParam>()

        val paramsMap: MutableMap<String, Any> = HashMap()
        val userMap: MutableMap<String, Any> = HashMap()
        list.add(
            CertificationParam(if (certificate != null) certificate?.id.toString() else "",
                binding.editInstitution.text.toString(),
                binding.editCertificateName.text.toString(),
                hasNoExpiry,
                binding.startDateText.text.toString(),
                binding.endDateText.text.toString(),
                binding.editBriefSummary.text.toString(),
                binding.editCertificateLink.text.toString(),
                if (isDelete) "1" else "")
        )

        userMap["certifications_attributes"] = list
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
                updateCertificate(false)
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
                            updateCertificate(true)
                        }
                    })
            }
            R.id.cancelBtn -> {
                finish()
            }
        }
    }
}