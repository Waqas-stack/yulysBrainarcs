package com.yulys.jobsearch.activities

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.view.View.OnClickListener
import com.yulys.jobsearch.R
import com.yulys.jobsearch.databinding.ActivityApplyJobBinding
import com.yulys.jobsearch.databinding.ActivityJobDetailBinding

class ApplyJob : AppCompatActivity(), OnClickListener {
    private lateinit var binding: ActivityApplyJobBinding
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
    }

    override fun onClick(p0: View?) {
        when(p0?.id){
            R.id.backBtn -> finish()
        }
    }
}