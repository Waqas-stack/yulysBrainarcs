package com.yulys.jobsearch.activities

import android.content.res.ColorStateList
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.view.View.OnClickListener
import androidx.core.content.ContextCompat
import com.yulys.jobsearch.R
import com.yulys.jobsearch.adapters.ApplicationNotiViewHolder
import com.yulys.jobsearch.databinding.ActivityApplicationStatusBinding
import com.yulys.jobsearch.databinding.ActivitySearchJobBinding
import com.yulys.jobsearch.model.ApplicationNotificationModel

class ApplicationStatus : AppCompatActivity(), OnClickListener {
    private lateinit var binding: ActivityApplicationStatusBinding
    private lateinit var applicationStatusModel: ApplicationNotificationModel
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityApplicationStatusBinding.inflate(layoutInflater)
        setContentView(binding.root)

        intent.extras?.let {
            applicationStatusModel = it.getSerializable("ApplicationData") as ApplicationNotificationModel
        }

        init()
        setOnClick()
    }

    private fun init(){
        binding.toolbar.title.text = resources.getString(R.string.applicationStages)
        binding.jobTitle.text = applicationStatusModel.name
        binding.companyName.text = applicationStatusModel.companyName
        changeStatus(applicationStatusModel.status)
    }
    private fun setOnClick(){
        binding.toolbar.backBtn.setOnClickListener(this)
    }

    private fun changeStatus(status: String?){
        binding.statusTv.text = status
        when(status){
            "Application Accepted" -> {
                binding.statusTv.setTextColor(ContextCompat.getColor(this, R.color.green_application_accepted))
                binding.statusTv.backgroundTintList = ColorStateList.valueOf(
                    ContextCompat.getColor(this, R.color.green_application_accepted))
            }
            "Application Pending" -> {
                binding.statusTv.setTextColor(ContextCompat.getColor(this, R.color.green_application_pending))
                binding.statusTv.backgroundTintList = ColorStateList.valueOf(
                    ContextCompat.getColor(this, R.color.green_application_pending))
            }
            "Application Rejected" -> {
                binding.statusTv.setTextColor(ContextCompat.getColor(this, R.color.green_application_rejected))
                binding.statusTv.backgroundTintList = ColorStateList.valueOf(
                    ContextCompat.getColor(this, R.color.green_application_rejected))
            }
            else -> {
                binding.statusTv.setTextColor(ContextCompat.getColor(this, R.color.blue_btn))
                binding.statusTv.backgroundTintList = ColorStateList.valueOf(
                    ContextCompat.getColor(this, R.color.blue_btn))
            }
        }
    }

    override fun onClick(p0: View?) {
        when(p0?.id){
            R.id.backBtn -> finish()
        }
    }
}