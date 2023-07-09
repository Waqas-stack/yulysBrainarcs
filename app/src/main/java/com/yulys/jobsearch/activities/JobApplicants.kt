package com.yulys.jobsearch.activities

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.view.View.OnClickListener
import android.view.inputmethod.EditorInfo
import android.widget.AbsListView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.yulys.jobsearch.R
import com.yulys.jobsearch.adapters.JobApplicantsAdapter
import com.yulys.jobsearch.databinding.ActivityJobApplicantsBinding
import com.yulys.jobsearch.interfaces.ItemClickListener
import com.yulys.jobsearch.model.RecommendedJobModel
import com.yulys.jobsearch.model.apiResponse.JobApplicantData
import com.yulys.jobsearch.model.apiResponse.JobApplicantsModel
import com.yulys.jobsearch.model.apiResponse.JobData
import com.yulys.jobsearch.utils.SessionManager
import com.yulys.jobsearch.viewModels.JobApplicantsViewModel
import com.yulys.jobsearch.viewModels.SearchViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class JobApplicants : AppCompatActivity(), OnClickListener {
    private lateinit var binding: ActivityJobApplicantsBinding
    private val jobApplicantJobAdapter by lazy { JobApplicantsAdapter() }
    private lateinit var jobApplicantList: MutableList<JobApplicantData>
    private val viewModel: JobApplicantsViewModel by viewModels()
    private lateinit var jobTitle: String
    private var jobId: Int = 0
    private val layoutManager by lazy { LinearLayoutManager(this) }
    private val sessionManager by lazy { SessionManager(this) }
    private var isScrolling = false
    var currentPage = 1
    var lastPage = 0
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityJobApplicantsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        intent.extras?.let {
            jobId = it.getInt("jobId", 0)
            jobTitle = it.getString("jobTitle", "")
        }
        init()
//        initViewModel()
//        viewModel.getJobApplicants(sessionManager.getValue(SessionManager.tokenKey), jobId)
        setOnClick()
    }

    override fun onDestroy() {
        super.onDestroy()
//        removeViewModelListeners()
    }

    private fun init(){
        binding.toolbar.title.text = jobTitle

        binding.applicantsJobRecycler.layoutManager = layoutManager
        jobApplicantList = mutableListOf()
        binding.applicantsJobRecycler.adapter = jobApplicantJobAdapter

        binding.applicantsJobRecycler.addOnScrollListener(object : RecyclerView.OnScrollListener() {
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
//                            callSearchApi()
                        }
                    }
                }
            }
        })
    }

    /**
     * function to initialize view model listeners
     * */
    private fun initViewModel(){
        viewModel.jobApplicantResponse.observe(this) {
//            if (it.status == 200){
//                it.pagination?.let { pagination ->
//                    currentPage = pagination.currentPage!!
//                    lastPage = pagination.totalPages!!
//                }
//                if (it.data.size > 0) {
//                    binding.NoDataFoundLay.visibility = View.GONE
//                    searchJobList.addAll(it.data)
//                    binding.itemFoundText.text = "${searchJobList.size} Found"
//                }else {
//                    binding.NoDataFoundLay.visibility = View.VISIBLE
//                    binding.itemFoundText.text = "${searchJobList.size} Found"
//                }
//                submitList()
//            }else {
//                Toast.makeText(this@SearchJob, it.message, Toast.LENGTH_SHORT).show()
//            }
        }

        viewModel.errorMessage.observe(this) {
            Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
        }

        viewModel.loading.observe(this) {
//            if (it) {
//                loadingDialog.show(supportFragmentManager, "LoadingDialog")
//            } else {
//                loadingDialog.dismiss()
//            }
        }
    }

    private fun submitList(){
//        val list = searchJobList.map { it.copy() }
//        jobApplicantJobAdapter.submitList(jobApplicantList)
    }

    /**
     * function to remove view model callback listeners
     * */
    private fun removeViewModelListeners(){
        viewModel.jobApplicantResponse.removeObservers(this)
        viewModel.errorMessage.removeObservers(this)
        viewModel.loading.removeObservers(this)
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