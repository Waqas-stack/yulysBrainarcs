package com.yulys.jobsearch.activities

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.view.View.OnClickListener
import android.view.inputmethod.EditorInfo
import androidx.recyclerview.widget.LinearLayoutManager
import com.yulys.jobsearch.R
import com.yulys.jobsearch.adapters.ApplicantAdapter
import com.yulys.jobsearch.adapters.JobApplicantsAdapter
import com.yulys.jobsearch.databinding.ActivityJobApplicantsBinding
import com.yulys.jobsearch.interfaces.ItemClickListener
import com.yulys.jobsearch.model.RecommendedJobModel
import com.yulys.jobsearch.model.apiResponse.JobData

class JobApplicants : AppCompatActivity(), OnClickListener {
    private lateinit var binding: ActivityJobApplicantsBinding
    private val jobApplicantJobAdapter by lazy { JobApplicantsAdapter() }
    private lateinit var jobApplicantList: ArrayList<RecommendedJobModel>
    private lateinit var jobTitle: String
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityJobApplicantsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        intent.extras?.let {
            jobTitle = it.getString("jobTitle", "")
        }
        init()
        setOnClick()
    }

    private fun init(){
        binding.toolbar.title.text = jobTitle

        binding.applicantsJobRecycler.layoutManager = LinearLayoutManager(this)
        jobApplicantList = getDumyList()
        binding.applicantCount.text = "Applicants: ${jobApplicantList.size}"
        binding.applicantsJobRecycler.adapter = jobApplicantJobAdapter
        jobApplicantJobAdapter.submitList(jobApplicantList)
    }

    private fun getDumyList(): ArrayList<RecommendedJobModel>{
        val list = ArrayList<RecommendedJobModel>()
        val model = RecommendedJobModel().apply {
            this.jobId = 1
            this.positionTitle = "Spider Man"
            this.companyName = "Ui/UX designer"
            this.city = "California, United States"
        }
        list.add(model)

        val model2 = RecommendedJobModel().apply {
            this.jobId = 2
            this.positionTitle = "Iron Man"
            this.companyName = "Ios Developer"
            this.city = "California, United States"
        }
        list.add(model2)

        val model3 = RecommendedJobModel().apply {
            this.jobId = 3
            this.positionTitle = "Thor"
            this.companyName = "Android Developer"
            this.city = "California, United States"
        }
        list.add(model3)

        return list
    }

    private fun setOnClick(){
        binding.toolbar.backBtn.setOnClickListener(this)

//        binding.editSearch.setOnEditorActionListener { _, actionId, _ ->
//            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
//
//            }
//            true
//        }
    }

    override fun onClick(p0: View?) {
        when(p0?.id){
            R.id.backBtn -> finish()
        }
    }
}