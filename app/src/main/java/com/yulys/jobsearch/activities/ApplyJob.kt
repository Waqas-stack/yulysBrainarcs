package com.yulys.jobsearch.activities

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.View.OnClickListener
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.yulys.jobsearch.R
import com.yulys.jobsearch.databinding.ActivityApplyJobBinding
import com.yulys.jobsearch.dialogs.MyAlertDialogs
import com.yulys.jobsearch.importantFunctions.LoadingDialog
import com.yulys.jobsearch.interfaces.AlertDialogListener
import com.yulys.jobsearch.model.apiResponse.JobData
import com.yulys.jobsearch.utils.SessionManager
import com.yulys.jobsearch.utils.Utils
import com.yulys.jobsearch.viewModels.ApplyJobViewModel
import com.yulys.jobsearch.viewModels.LoginViewModel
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
    private var jobId = 0
    private var jobSlug = ""
    private var myPdfPath: String = ""
    private var isPdfResume = false
    @Inject
    lateinit var sessionManager: SessionManager
    @Inject
    lateinit var loadingDialog: LoadingDialog
    private val viewModel: ApplyJobViewModel by viewModels()

    private val pdfLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.let {
                val pdfUri: Uri? = it.data
                pdfUri?.let { uri ->
                    binding.optionLay.visibility = View.GONE
                    binding.pdfLay.visibility = View.VISIBLE
                    binding.btnSubmit.visibility = View.VISIBLE
                    myPdfPath = Utils.getPathFromUri(this,uri, "pdf").toString()
                    binding.pdfName.text = "${Utils.getPdfFileName(this, uri)}"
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

        intent.extras?.let {
            jobId = it.getInt("jobId")
            jobSlug = it.getString("jobSlug", "")
        }
        init()
        setOnClick()
    }

    private fun init(){
        binding.toolbar.title.text = resources.getText(R.string.applyJob)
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
        intent.type = "application/pdf"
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

        val jobId: RequestBody = jobId.toString().toRequestBody("text/plain".toMediaTypeOrNull())

        if (isPdfResume) {
            var filePart: MultipartBody.Part? = null
            if (myPdfPath != "") {
                val fileRequestBody = File(myPdfPath).asRequestBody("application/pdf".toMediaTypeOrNull())
                filePart = MultipartBody.Part.createFormData("answer[updated_cv]", File(myPdfPath).name, fileRequestBody)
            }
            viewModel.applyToJobWithCV(sessionManager.getValue(SessionManager.tokenKey), jobSlug, jobId, filePart)
        }else {
            val yulysResume: RequestBody = "yulys_resume".toRequestBody("text/plain".toMediaTypeOrNull())
            viewModel.applyToJobWithYulysResume(sessionManager.getValue(SessionManager.tokenKey), jobSlug, jobId, yulysResume)
        }

    }

    /**
     * function to initialize view model listeners
     * */
    fun initViewModel(){
        viewModel.applyJobResponse.observe(this) {
            Toast.makeText(this, it.message, Toast.LENGTH_SHORT).show()
            finish()
        }

        viewModel.errorMessage.observe(this) {
            Toast.makeText(this, "$it", Toast.LENGTH_SHORT).show()
        }

        viewModel.loading.observe(this) {
            if (it) {
                loadingDialog.show(supportFragmentManager, "LoadingDialog")
            } else {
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

    override fun onClick(p0: View?) {
        when(p0?.id){
            R.id.backBtn -> finish()
            R.id.crossIcon -> {
                binding.optionLay.visibility = View.VISIBLE
                binding.pdfLay.visibility = View.GONE
            }
            R.id.btnSubmit -> {
                applyToJob()
            }
            R.id.buildCVImg -> {
                isPdfResume = false
                applyToJob()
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