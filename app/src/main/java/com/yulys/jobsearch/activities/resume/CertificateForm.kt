package com.yulys.jobsearch.activities.resume

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.yulys.jobsearch.R
import com.yulys.jobsearch.databinding.ActivityCertificateFormBinding
import com.yulys.jobsearch.databinding.ActivityExperienceFormBinding

class CertificateForm : AppCompatActivity() {
    private lateinit var binding: ActivityCertificateFormBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCertificateFormBinding.inflate(layoutInflater)
        setContentView(binding.root)
        init()
    }

    private fun init(){

    }
}