package com.yulys.jobsearch.activities

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import com.yulys.jobsearch.R
import com.yulys.jobsearch.adapters.JobTypeAdapter
import com.yulys.jobsearch.adapters.RecentJobAdapter
import com.yulys.jobsearch.databinding.ActivityRecentJobsBinding
import com.yulys.jobsearch.model.JobTypeModel
import com.yulys.jobsearch.model.RecommendedJobModel

class RecentJobs : AppCompatActivity() {
    private lateinit var binding: ActivityRecentJobsBinding
    private lateinit var recentJobList: ArrayList<RecommendedJobModel>
    private lateinit var jobTypeList: ArrayList<JobTypeModel>
    private val recentJobAdapter by lazy { RecentJobAdapter() }
    private lateinit var jobTypeAdapter: JobTypeAdapter
    private var title = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRecentJobsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        intent.extras?.let {
            title = it.getString("title", "")
        }
        init()
        setOnClick()
    }

    private fun init(){

        binding.toolbar.title.text = title
        binding.toolbar.rightBtn.visibility = View.VISIBLE

        binding.recentJobTypeRecycler.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        jobTypeList = getTypeDumyList()
        jobTypeAdapter = JobTypeAdapter(jobTypeList)
        binding.recentJobTypeRecycler.adapter = jobTypeAdapter
        jobTypeAdapter.itemListener = object : JobTypeAdapter.ItemClickListener{
            override fun onClick(position: Int, jobTypeModel: JobTypeModel) {
                jobTypeList.filter { it.isSelected }.forEach{it.isSelected = false}
                jobTypeList[position].apply {
                    this.id = jobTypeModel.id
                    this.name = jobTypeModel.name
                    this.isSelected = true
                }
                jobTypeAdapter.updateList(jobTypeList)
            }
        }

        binding.recentJobsRecycler.layoutManager = LinearLayoutManager(this)
        recentJobList = getDumyList()
        binding.recentJobsRecycler.adapter = recentJobAdapter
        recentJobAdapter.submitList(recentJobList)
//        recentJobAdapter.jobItemListener = object : JobItemListener {
//            override fun onUpdate(position: Int, model: RecommendedJobModel) {
//                recentJobList[position].apply {
//                    this.bookMark = !model.bookMark!!
//                }
//                mapRecentListAndSubmit()
//            }
//        }
    }

    private fun setOnClick(){
        binding.toolbar.backBtn.setOnClickListener {
            finish()
        }
    }


    fun mapRecentListAndSubmit(){
        val list3 = recentJobList.map {
            RecommendedJobModel().apply {
                this.jobId = it.jobId
                this.positionTitle = it.positionTitle
                this.companyName = it.companyName
                this.city = it.city
                this.salary = it.salary
                this.bookMark = it.bookMark
            }
        }
        recentJobAdapter.submitList(list3)
    }

    private fun getTypeDumyList(): ArrayList<JobTypeModel>{
        val list = ArrayList<JobTypeModel>()
        for (u in 1 until 6){
            when(u){
                1 -> list.add(JobTypeModel(u, "All", true))
                2 -> list.add(JobTypeModel(u, "Trending", false))
                3 -> list.add(JobTypeModel(u, "Design", false))
                4 -> list.add(JobTypeModel(u, "Technology", false))
                5 -> list.add(JobTypeModel(u, "Finance", false))
            }
        }

        return list
    }

    private fun getDumyList(): ArrayList<RecommendedJobModel>{
        val list = ArrayList<RecommendedJobModel>()
        val model = RecommendedJobModel().apply {
            this.jobId = 1
            this.positionTitle = "Android Developer"
            this.companyName = "Google LLC"
            this.city = "California, United States"
            this.salary = "$10,000 - $15000 / month"
            this.bookMark = false
        }
        list.add(model)

        val model2 = RecommendedJobModel().apply {
            this.jobId = 2
            this.positionTitle = "Dot Net Developer"
            this.companyName = "Google LLC"
            this.city = "California, United States"
            this.salary = "$10,000 - $15000 / month"
            this.bookMark = false
        }
        list.add(model2)

        val model3 = RecommendedJobModel().apply {
            this.jobId = 3
            this.positionTitle = "Python Developer"
            this.companyName = "Google LLC"
            this.city = "California, United States"
            this.salary = "$10,000 - $15000 / month"
            this.bookMark = false
        }
        list.add(model3)

        return list
    }
}