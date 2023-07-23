package com.yulys.jobsearch.activities.resume

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.view.View.OnClickListener
import com.yulys.jobsearch.R
import com.yulys.jobsearch.databinding.ActivityAddEducationBinding

class EducationForm : AppCompatActivity(), OnClickListener {
    private lateinit var binding: ActivityAddEducationBinding
    private var isEdit = false
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEducationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        intent.extras?.let {
            isEdit = it.getBoolean("idEdit")
        }
        init()
        setOnClick()
    }

    private fun init(){
        binding.toolbar.title.text = resources.getString(R.string.education)
        if (isEdit){
            binding.addBtn.text = "Update"
        }
    }

    private fun setOnClick(){
        binding.toolbar.backBtn.setOnClickListener(this)
        binding.addBtn.setOnClickListener(this)
        binding.cancelBtn.setOnClickListener(this)
    }

    override fun onClick(p0: View?) {
        when(p0?.id){
            R.id.backBtn -> {
                finish()
            }
            R.id.addBtn -> {
                // call api
            }
            R.id.cancelBtn -> {
                finish()
            }
        }
    }
}