package com.yulys.jobsearch.activities

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.View.OnClickListener
import android.view.inputmethod.EditorInfo
import android.widget.AbsListView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.yulys.jobsearch.R
import com.yulys.jobsearch.adapters.SearchJobAdapter
import com.yulys.jobsearch.databinding.ActivitySearchJobBinding
import com.yulys.jobsearch.importantFunctions.BookMarkClass
import com.yulys.jobsearch.importantFunctions.LoadingDialog
import com.yulys.jobsearch.interfaces.JobItemListener
import com.yulys.jobsearch.interfaces.StatusListener
import com.yulys.jobsearch.model.FilterOptionModel
import com.yulys.jobsearch.model.apiResponse.JobData
import com.yulys.jobsearch.utils.JobItemClickType
import com.yulys.jobsearch.utils.SessionManager
import com.yulys.jobsearch.viewModels.SearchViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject


@AndroidEntryPoint
class SearchJob : AppCompatActivity(), OnClickListener {
    private lateinit var binding: ActivitySearchJobBinding
    private val viewModel: SearchViewModel by viewModels()
    private lateinit var searchJobList: MutableList<JobData>
    private val searchJobAdapter by lazy { SearchJobAdapter() }
    @Inject
    lateinit var loadingDialog: LoadingDialog
    @Inject
    lateinit var sessionManager: SessionManager
    private val layoutManager by lazy { LinearLayoutManager(this) }
    private var isScrolling = false
    var currentPage = 1
    var lastPage = 0
    var searchName = ""
    var jobType = 0
    var jobNature = ArrayList<FilterOptionModel>()

    val filterLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.let {
                jobType = it.getIntExtra("postingDate", 0)
                jobNature = it.getSerializableExtra("employmentType") as ArrayList<FilterOptionModel>
                currentPage = 1
                searchJobList.clear()
//                callSearchApi()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySearchJobBinding.inflate(layoutInflater)
        setContentView(binding.root)

        init()
        initViewModel()
        setOnClick()
        pullToRefresh()
    }

    override fun onResume() {
        super.onResume()
        callSearchApi()
    }

    override fun onDestroy() {
        super.onDestroy()
        removeViewModelListeners()
    }

    private fun init(){
        binding.toolbar.title.text = resources.getText(R.string.searchJobs)

        searchJobList = mutableListOf()
        binding.searchJobsRecycler.layoutManager = layoutManager
        binding.searchJobsRecycler.adapter = searchJobAdapter
//        searchJobAdapter.jobItemListener = object : JobItemListener {
//            override fun onItemClick(position: Int, model: JobData, type: JobItemClickType) {
//                when(type){
//                    JobItemClickType.BookMark ->{
//                        val frags = BookMarkClass(sessionManager.getValue(SessionManager.tokenKey),
//                            model.slug.toString(),
//                            false,
//                            object : StatusListener {
//                                override fun onStatus(status: Pair<String, String>) {
//                                    if (status.first == "200"){
//                                        Toast.makeText(this@SearchJob, "${status.second}", Toast.LENGTH_SHORT).show()
//                                    }else {
//                                        Toast.makeText(this@SearchJob, "${status.second}", Toast.LENGTH_SHORT).show()
//                                    }
//                                }
//                            })
//                        frags.show(supportFragmentManager, "BookMark")
//                    }
//                    JobItemClickType.ItemClick ->{
//                        val intent = Intent(this@SearchJob, JobDetail::class.java)
//                        intent.putExtra("jobData", searchJobList[position])
//                        startActivity(intent)
//                    }
//                    else ->{}
//                }
//            }
//        }

        searchJobAdapter.jobItemListener = object : JobItemListener {// crashes reports  firebase
            override fun onItemClick(position: Int, model: JobData, type: JobItemClickType) {
                when (type) {
                    JobItemClickType.BookMark -> {
                        val frags = BookMarkClass(
                            sessionManager.getValue(SessionManager.tokenKey),
                            model.slug.toString(),
                            false,
                            object : StatusListener {
                                override fun onStatus(status: Pair<String, String>) {
                                    Toast.makeText(this@SearchJob, status.second, Toast.LENGTH_SHORT).show()
                                }
                            }
                        )
                        frags.show(supportFragmentManager, "BookMark")
                    }
                    JobItemClickType.ItemClick -> {
                        if (position in searchJobList.indices) {
                            val intent = Intent(this@SearchJob, JobDetail::class.java)
                            intent.putExtra("jobData", searchJobList[position])
                            startActivity(intent)
                        } else {
                            Toast.makeText(this@SearchJob, "Invalid job position", Toast.LENGTH_SHORT).show()
                        }
                    }
                    else -> {}
                }
            }
        }



        binding.searchJobsRecycler.addOnScrollListener(object : RecyclerView.OnScrollListener() {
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

    /**
     * function to set on click listener
     * */
    private fun setOnClick(){
        binding.editSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                searchJobList.clear()
                currentPage = 1
                searchName = binding.editSearch.text.toString()
                callSearchApi()
            }
            true
        }

        binding.toolbar.backBtn.setOnClickListener(this)
        binding.editFilter.setOnClickListener(this)
    }

    /**
     * function to call search api
     * */
    private fun callSearchApi(){
        val paramsMap: MutableMap<String, Any> = HashMap()
        paramsMap["q[job_title_or_skills_title_or_state_or_industry_title_or_job_company_or_city_cont]"] = searchName
        paramsMap["q[city_or_workplace_type_cont]"] = ""
//        val nature = ArrayList<String>()
//        for (u in 0 until jobNature.size) {
//            if (jobNature[u].isSelected) {
//                nature.add(jobNature[u].name.toString())
//            }
//        }
//        if (nature.size > 0){
//            paramsMap["job_nature"] = nature.toTypedArray()
//        }
        if (jobNature.size > 0) {
            val model = jobNature.filter { it.isSelected }
            if (model.isNotEmpty())
            {
                when (model[0].name.toString()) {
                    "Full-time" -> paramsMap["job_nature"] = "full_time"
                    "Part-time" -> paramsMap["job_nature"] = "part_time"
                    "Contract" -> paramsMap["job_nature"] = "contract"
                    "Temporary" -> paramsMap["job_nature"] = "temporary"
                    "Internship" -> paramsMap["job_nature"] = "internship"
                    "Fresher" -> paramsMap["job_nature"] = "fresher"
                }
//                paramsMap["job_nature"] = model[0].name.toString()
            }
        }
        paramsMap["job_type"] = jobType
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
                    binding.NoDataFoundLay.visibility = View.GONE
                    if (currentPage == 1)
                        searchJobList.clear()

                    searchJobList.addAll(it.data)
//                    binding.itemFoundText.text = "${searchJobList.size} Found"
                }else {
                    binding.NoDataFoundLay.visibility = View.VISIBLE
//                    binding.itemFoundText.text = "${searchJobList.size} Found"
                }
                submitList()
            }else {
                Toast.makeText(this@SearchJob, it.message, Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.errorMessage.observe(this) {
            Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
        }

        viewModel.loading.observe(this) {
            val fragmentManager = supportFragmentManager
            val existingDialog = fragmentManager.findFragmentByTag("LoadingDialogSearchJob") as LoadingDialog?
            if (existingDialog == null && it) {
                val loadingDialog = LoadingDialog()
                loadingDialog.show(fragmentManager, "LoadingDialogSearchJob")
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

    private fun submitList(){
        val list = searchJobList.map { it.copy() }.distinct()
        searchJobAdapter.submitList(list)
    }

    /**
     * function to remove view model callback listeners
     * */
    private fun removeViewModelListeners(){
        viewModel.searchResponse.removeObservers(this)
        viewModel.errorMessage.removeObservers(this)
        viewModel.loading.removeObservers(this)
    }

    override fun onClick(p0: View?) {
        when(p0?.id){
            R.id.backBtn -> {
                finish()
            }
            R.id.editFilter -> {
                val intent = Intent(this, FilterOptions::class.java)
                intent.putExtras(Bundle().apply {
                    this.putSerializable("employmentType",jobNature)
                    this.putInt("postingDate", jobType)
                })
                filterLauncher.launch(intent)
            }
        }
    }
}