package com.yulys.jobsearch.activities

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.AbsListView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.yulys.jobsearch.R
import com.yulys.jobsearch.adapters.SavedJobsAdapter
import com.yulys.jobsearch.databinding.ActivitySavedJobBinding
import com.yulys.jobsearch.dialogs.MyAlertDialogs
import com.yulys.jobsearch.importantFunctions.BookMarkClass
import com.yulys.jobsearch.importantFunctions.LoadingDialog
import com.yulys.jobsearch.interfaces.JobItemListener
import com.yulys.jobsearch.interfaces.StatusListener
import com.yulys.jobsearch.model.apiResponse.JobData
import com.yulys.jobsearch.model.apiResponse.SavedJobData
import com.yulys.jobsearch.utils.JobItemClickType
import com.yulys.jobsearch.utils.SessionManager
import com.yulys.jobsearch.viewModels.SavedJobsViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class SavedJob : AppCompatActivity() {
    private lateinit var binding: ActivitySavedJobBinding
    private val viewModel: SavedJobsViewModel by viewModels()
    @Inject
    lateinit var sessionManager: SessionManager
    @Inject
    lateinit var loadingDialog: LoadingDialog
    private lateinit var savedJobList: MutableList<SavedJobData>
    private val savedJobAdapter by lazy { SavedJobsAdapter() }
    private val layoutManager by lazy { LinearLayoutManager(this) }
    private var currentPage = 1
    private var lastPage = 1
    private var isScrolling = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySavedJobBinding.inflate(layoutInflater)
        setContentView(binding.root)

        init()
        initViewModel()
        pullToRefresh()
    }

    override fun onResume() {
        super.onResume()
        callApi()
    }

    override fun onDestroy() {
        super.onDestroy()
        removeViewModelListeners()
    }

    private fun init(){
        binding.toolbar.backBtn.setImageResource(R.drawable.yulys_icon)
        binding.toolbar.title.text = resources.getString(R.string.savedJobs)

        savedJobList = mutableListOf()
        binding.savedJobRecycler.layoutManager = layoutManager
        binding.savedJobRecycler.adapter = savedJobAdapter
        binding.savedJobRecycler.itemAnimator = null
        savedJobAdapter.jobItemListener = object : JobItemListener {
            override fun onItemClick(position: Int, model: JobData, type: JobItemClickType) {
                when(type){
                    JobItemClickType.BookMark -> {
                        MyAlertDialogs.removedFromSavedDialog(this@SavedJob, savedJobList[position], object :
                            StatusListener {
                            override fun onStatus(status: Pair<String, String>) {
                                when(status.first){
                                    "remove" -> {
                                        BookMarkClass(sessionManager.getValue(SessionManager.tokenKey),
                                            savedJobList[position].id.toString(),
                                            true,
                                            object : StatusListener {
                                                override fun onStatus(status: Pair<String, String>) {
                                                    Toast.makeText(this@SavedJob, "${status.second}", Toast.LENGTH_SHORT).show()
                                                    when(status.second){
                                                        "Job Removed From Saved Jobs" ->{
                                                            savedJobList.removeAt(position)
                                                            if (savedJobList.size > 0){
                                                                if (binding.NoDataFoundLay.visibility == View.VISIBLE) {
                                                                    binding.savedJobRecycler.visibility = View.VISIBLE
                                                                    binding.NoDataFoundLay.visibility = View.GONE
                                                                }
                                                                submitList()
                                                            }else {
                                                                binding.NoDataFoundLay.visibility = View.VISIBLE
                                                                binding.savedJobRecycler.visibility = View.GONE
                                                            }
                                                        }
                                                    }
                                                }
                                            }).show(supportFragmentManager, "RemoveBookMark")

                                    }
                                }
                            }
                        })
                    }
                    JobItemClickType.ItemClick -> {
                        val intent = Intent(this@SavedJob, JobDetail::class.java)
                        intent.putExtra("jobData", savedJobList[position].jobs)
                        startActivity(intent)
                    }
                    else -> {}
                }
            }
        }

        binding.savedJobRecycler.addOnScrollListener(object : RecyclerView.OnScrollListener() {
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
                            callApi()
                        }
                    }
                }
            }
        })
    }

    private fun callApi(){
        viewModel.savedJobs(sessionManager.getValue(SessionManager.tokenKey), currentPage)
    }

    private fun pullToRefresh() {
        binding.swipeRefresh.setOnRefreshListener {
            binding.swipeRefresh.isRefreshing = false
            currentPage = 1
            callApi()
        }
    }

    private fun initViewModel(){
        viewModel.savedJobsResponse.observe(this) {
            if (it.status == 200){
                it.pages?.let { pagination ->
                    currentPage = pagination.currentPage!!
                    lastPage = pagination.totalPages!!
                }
                if (it.data.size > 0) {
                    if (binding.NoDataFoundLay.visibility == View.VISIBLE) {
                        binding.savedJobRecycler.visibility = View.VISIBLE
                        binding.NoDataFoundLay.visibility = View.GONE
                    }

                    if (currentPage == 1){
                        savedJobList.clear()
                    }
                    savedJobList.addAll(it.data)
                    submitList()
                }else {
                    binding.NoDataFoundLay.visibility = View.VISIBLE
                    binding.savedJobRecycler.visibility = View.GONE
                }
            }else {
                Toast.makeText(this, it.message, Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.errorMessage.observe(this) {
            Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
        }

        viewModel.loading.observe(this) {
            if (it) {
                if (!loadingDialog.isAdded) {
                    loadingDialog.show(supportFragmentManager, "LoadingDialogSavedJob")
                }
            } else {
                if (loadingDialog.isAdded) {
                    loadingDialog.dismiss()
                }
            }
        }
    }

    private fun removeViewModelListeners(){
        viewModel.savedJobsResponse.removeObservers(this)
        viewModel.errorMessage.removeObservers(this)
        viewModel.loading.removeObservers(this)
    }

    fun submitList(){
        val list = savedJobList.map {it.copy()}
        savedJobAdapter.submitList(list)
    }

}