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
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.yulys.jobsearch.R
import com.yulys.jobsearch.databinding.ActivityApplyJobBinding
import com.yulys.jobsearch.dialogs.MyAlertDialogs
import com.yulys.jobsearch.interfaces.AlertDialogListener
import com.yulys.jobsearch.utils.Utils


class ApplyJob : AppCompatActivity(), OnClickListener {
    private lateinit var binding: ActivityApplyJobBinding

    private val pdfLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.let {
                val pdfUri: Uri? = it.data
                pdfUri?.let { uri ->
                    binding.optionLay.visibility = View.GONE
                    binding.pdfLay.visibility = View.VISIBLE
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
                        requestStoragePermissionLauncher.launch(Utils.storagePermissions()!![0])
                    }
                })

        } else {
            requestStoragePermissionLauncher.launch(Utils.storagePermissions()!![0])
        }
    }

    override fun onClick(p0: View?) {
        when(p0?.id){
            R.id.backBtn -> finish()
            R.id.crossIcon -> {
                binding.optionLay.visibility = View.VISIBLE
                binding.pdfLay.visibility = View.GONE
            }
            R.id.uploadCVImg -> {
                if (Utils.checkStoragePermissions(this)) {
                    selectPDF()
                }else {
                    requestStoragePermission()
                }
            }
        }
    }
}