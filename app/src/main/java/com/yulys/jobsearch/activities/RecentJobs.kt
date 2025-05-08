package com.yulys.jobsearch.activities

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.AbsListView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.yulys.jobsearch.R
import com.yulys.jobsearch.adapters.JobTypeAdapter
import com.yulys.jobsearch.adapters.RecentJobAdapter
import com.yulys.jobsearch.adapters.SearchJobAdapter
import com.yulys.jobsearch.databinding.ActivityRecentJobsBinding
import com.yulys.jobsearch.importantFunctions.BookMarkClass
import com.yulys.jobsearch.importantFunctions.LoadingDialog
import com.yulys.jobsearch.interfaces.JobItemListener
import com.yulys.jobsearch.interfaces.StatusListener
import com.yulys.jobsearch.model.JobTypeModel
import com.yulys.jobsearch.model.RecommendedJobModel
import com.yulys.jobsearch.model.apiResponse.JobData
import com.yulys.jobsearch.utils.JobItemClickType
import com.yulys.jobsearch.utils.SessionManager
import com.yulys.jobsearch.viewModels.SearchViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class RecentJobs : AppCompatActivity() {
    private lateinit var binding: ActivityRecentJobsBinding
    private lateinit var searchJobList: MutableList<JobData>
    private lateinit var jobTypeList: ArrayList<JobTypeModel>
    private val recentJobAdapter by lazy { SearchJobAdapter() }
    private lateinit var jobTypeAdapter: JobTypeAdapter
    private val viewModel: SearchViewModel by viewModels()
    @Inject
    lateinit var sessionManager: SessionManager
    @Inject
    lateinit var loadingDialog: LoadingDialog
    private val layoutManager by lazy { LinearLayoutManager(this) }
    private var isScrolling = false
    var currentPage = 1
    var lastPage = 0
    private var title = ""
    private var workPlaceType = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRecentJobsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        intent.extras?.let {
            title = it.getString("title", "")
        }
        init()
        initViewModel()
        setOnClick()
        pullToRefresh()
        callSearchApi()
    }

    override fun onResume() {
        super.onResume()
        if (currentPage < lastPage) {
//            callSearchApi()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        removeViewModelListeners()
    }

    private fun init(){

        binding.toolbar.title.text = title
        binding.toolbar.rightMostBtn.visibility = View.VISIBLE
        binding.toolbar.rightMostBtn.setImageResource(R.drawable.search_icon)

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

                when(jobTypeList[position].name){
                    "All" -> workPlaceType = ""
                    "On Site" -> workPlaceType = "on site"
                    "Remote" -> workPlaceType = "remote"
                    "Hybrid" -> workPlaceType = "hybrid"
                }
                jobTypeAdapter.updateList(jobTypeList)
                currentPage = 1
                callSearchApi()
            }
        }

        searchJobList = mutableListOf()
        binding.recentJobsRecycler.layoutManager = layoutManager
        binding.recentJobsRecycler.adapter = recentJobAdapter
        recentJobAdapter.jobItemListener = object : JobItemListener {
            override fun onItemClick(position: Int, model: JobData, type: JobItemClickType) {
                when(type){
                    JobItemClickType.BookMark ->{
                        val frags = BookMarkClass(sessionManager.getValue(SessionManager.tokenKey),
                            model.slug.toString(),
                            false,
                            object : StatusListener {
                                override fun onStatus(status: Pair<String, String>) {
                                    if (status.first == "200"){
                                        Toast.makeText(this@RecentJobs, "${status.second}", Toast.LENGTH_SHORT).show()
                                    }else {
                                        Toast.makeText(this@RecentJobs, "${status.second}", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            })
                        frags.show(supportFragmentManager, "BookMark")
                    }
                    JobItemClickType.ItemClick ->{
                        val intent = Intent(this@RecentJobs, JobDetail::class.java)
                        intent.putExtra("jobData", searchJobList[position])
                        startActivity(intent)
                    }
                    else ->{}
                }
            }
        }

        binding.recentJobsRecycler.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                super.onScrollStateChanged(recyclerView, newState)
                if (newState == AbsListView.OnScrollListener.SCROLL_STATE_TOUCH_SCROLL) {
                    isScrolling = true
                }
            }

            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                val currentItems: Int = layoutManager.childCount
                val totalItems: Int = layoutManager.itemCount
                val scrollOutItems: Int = layoutManager.findFirstVisibleItemPosition()
                if (isScrolling && currentItems + scrollOutItems == totalItems) {
                    isScrolling = false
                    if (currentPage < lastPage) {
                        currentPage++
                        lifecycleScope.launch {
                            delay(1000)
                            callSearchApi()
                        }
                    }
                }
            }
        })
    }


    /**
     * function to set Listener for swipe to refresh
     * */
    private fun pullToRefresh() {
        binding.swipeRefresh.setOnRefreshListener {
            binding.swipeRefresh.isRefreshing = false
            currentPage = 1
            callSearchApi()
        }
    }

    private fun setOnClick(){
        binding.toolbar.backBtn.setOnClickListener {
            finish()
        }
        binding.toolbar.rightMostBtn.setOnClickListener {
            val intent = Intent(this, SearchJob::class.java)
            startActivity(intent)
        }
    }

    /**
     * function to call search api
     * */
    private fun callSearchApi(){
        val paramsMap: MutableMap<String, Any> = HashMap()
        paramsMap["q[job_title_or_skills_title_or_state_or_industry_title_or_job_company_cont]"] = ""
        paramsMap["q[city_or_workplace_type_cont]"] = workPlaceType
        paramsMap["job_type"] = 0
        paramsMap["page"] = currentPage
        val queryMap = paramsMap.mapValues { entry ->
            entry.value.toString()
        }
        viewModel.search(sessionManager.getValue(SessionManager.tokenKey), queryMap)
    }

    /**
     * function to initialize view model listeners
     * */
    private fun initViewModel(){
        viewModel.searchResponse.observe(this) {
            if (it.status == 200){
                it.pagination?.let { pagination ->
                    currentPage = pagination.currentPage!!
                    lastPage = pagination.totalPages!!
                    binding.itemFoundText.text = "${pagination.totaljobs!!}  Found"
                }
                if (it.data.size > 0) {
                    if (binding.recentJobsRecycler.visibility == View.GONE)
                        binding.recentJobsRecycler.visibility = View.VISIBLE

                    binding.NoDataFoundLay.visibility = View.GONE
                    if (currentPage == 1)
                        searchJobList.clear()

                    searchJobList.addAll(it.data)
//                    binding.itemFoundText.text = "${searchJobList.size} Found"
                }else {
                    binding.recentJobsRecycler.visibility = View.GONE
                    binding.NoDataFoundLay.visibility = View.VISIBLE
//                    binding.itemFoundText.text = "${searchJobList.size} Found"
                    binding.itemFoundText.text = "0  Found"
                }
                submitList()
            }else {
                Toast.makeText(this@RecentJobs, it.message, Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.errorMessage.observe(this) {
            Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
        }

        viewModel.loading.observe(this) {
            val fragmentManager = supportFragmentManager
            val existingDialog = fragmentManager.findFragmentByTag("RecentJobLoadingDialog") as LoadingDialog?
            if (existingDialog == null && it) {
                val loadingDialog = LoadingDialog()
                loadingDialog.show(fragmentManager, "RecentJobLoadingDialog")
            } else {
                if (existingDialog != null) {
                    existingDialog.dismiss()
                }
            }
//            if (it) {
//                loadingDialog.show(supportFragmentManager, "LoadingDialog")
//            } else {
//                loadingDialog.dismiss()
//            }
        }

    }

    /**
     * function to remove view model callback listeners
     * */
    private fun removeViewModelListeners(){
        viewModel.searchResponse.removeObservers(this)
        viewModel.errorMessage.removeObservers(this)
        viewModel.loading.removeObservers(this)
    }

    private fun submitList(){
        val list = searchJobList.map { it.copy() }.distinct()
        recentJobAdapter.submitList(list)
    }

    private fun getTypeDumyList(): ArrayList<JobTypeModel>{
        val list = ArrayList<JobTypeModel>()
        for (u in 1 until 5){
            when(u){
                1 -> list.add(JobTypeModel(u, "All", true))
                2 -> list.add(JobTypeModel(u, "On Site", false))
                3 -> list.add(JobTypeModel(u, "Remote", false))
                4 -> list.add(JobTypeModel(u, "Hybrid", false))
            }
        }

        return list
    }
}