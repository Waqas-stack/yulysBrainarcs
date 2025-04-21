package com.yulys.jobsearch.activities

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.view.View.OnClickListener
import android.widget.AbsListView
import android.widget.Toast
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.yulys.jobsearch.R
import com.yulys.jobsearch.adapters.JobApplicantsAdapter
import com.yulys.jobsearch.databinding.ActivityJobApplicantsBinding
import com.yulys.jobsearch.importantFunctions.ApplicantStatus
import com.yulys.jobsearch.importantFunctions.CreateChatClass
import com.yulys.jobsearch.importantFunctions.LoadingDialog
import com.yulys.jobsearch.interfaces.ItemClickListener
import com.yulys.jobsearch.interfaces.StatusListener
import com.yulys.jobsearch.interfaces.TripleStatusListener
import com.yulys.jobsearch.model.apiResponse.JobApplicantsData
import com.yulys.jobsearch.utils.SessionManager
import com.yulys.jobsearch.viewModels.JobApplicantsViewModel
import com.yulys.jobsearch.viewModels.MessengerViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject

@AndroidEntryPoint
class JobApplicants : AppCompatActivity(), OnClickListener {
    private lateinit var binding: ActivityJobApplicantsBinding
    private val jobApplicantJobAdapter by lazy { JobApplicantsAdapter() }
    private lateinit var jobApplicantList: MutableList<JobApplicantsData>
    private val viewModel: JobApplicantsViewModel by viewModels()
    private lateinit var jobTitle: String
    private var jobId: Int = 0
    private val layoutManager by lazy { LinearLayoutManager(this) }
    @Inject
    lateinit var sessionManager: SessionManager
    @Inject
    lateinit var loadingDialog: LoadingDialog
    private var isScrolling = false
    var currentPage = 1
    var lastPage = 0

    val startForEditResult = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()) { result: ActivityResult ->
        if (result.resultCode == Activity.RESULT_OK) {
            //  you will get result here in result.data
            result.data?.let {
                val status = it.getStringExtra("status")
                val position = it.getIntExtra("position", 0)
                status?.let { st ->
                    jobApplicantList[position].apply {
                        this.status = st
                    }
                    submitList()
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityJobApplicantsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        intent.extras?.let {
            jobId = it.getInt("jobId", 0)
            jobTitle = it.getString("jobTitle", "")
        }
        init()
        initViewModel()
        jobApplicantApiCall(currentPage)
        setOnClick()
        pullToRefresh()
    }

    override fun onDestroy() {
        super.onDestroy()
        removeViewModelListeners()
    }

    private fun init(){
        val maxLength = 25
        val truncatedTitle = if (jobTitle.length > maxLength) jobTitle.substring(0, maxLength) + "…" else jobTitle
        binding.toolbar.title.text = truncatedTitle
//        binding.toolbar.title.text = jobTitle

        binding.applicantsJobRecycler.layoutManager = layoutManager
        jobApplicantList = mutableListOf()
        binding.applicantsJobRecycler.adapter = jobApplicantJobAdapter
        jobApplicantJobAdapter.itemClickListener = object : StatusListener{
            override fun onStatus(status: Pair<String, String>) {
                when(status.second){
                    "itemClick" ->{
                        val intent = Intent(this@JobApplicants, JobApplicantDetail::class.java)
                        intent.putExtra("userModel", jobApplicantList[status.first.toInt()])
                        intent.putExtra("jobId", jobId)
                        intent.putExtra("applicantPosition", status.first.toInt())
                        startForEditResult.launch(intent)
                    }
                    "message" ->{
                        callCreateConversationApi(jobApplicantList[status.first.toInt()])
                    }
                    "imageView" ->{
                        val user = jobApplicantList[status.first.toInt()]
                        user.users!!.file_url?.let { user ->
                            val intent = Intent(this@JobApplicants, FullSizeImage::class.java)
                            intent.putExtra("imageUri", Uri.parse(user))
                            startActivity(intent)
                        }
                    }
                }
            }
        }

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
                            jobApplicantApiCall(currentPage)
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
            jobApplicantApiCall(currentPage)
        }
    }

    /**
     * function to call create conversation Api
     * */
    private fun callCreateConversationApi(jobApplicantsData: JobApplicantsData) {
        val paramsMap: MutableMap<String, Any> = HashMap()
        paramsMap["user_id"] = jobApplicantsData.users?.id.toString()
        paramsMap["job_id"] = jobId.toString()
        paramsMap["name"] = jobApplicantsData.users?.first_name.toString()

        val json = Gson().toJson(paramsMap)
        val requestBody: RequestBody = json.toRequestBody("application/json".toMediaTypeOrNull())
        CreateChatClass(sessionManager.getValue(SessionManager.tokenKey),
            requestBody,
            object : TripleStatusListener {
                override fun onStatus(status: Triple<String, String, String>) {
                    if (status.first == "200"){
                        val intent = Intent(this@JobApplicants, ChatScreen::class.java)
                        intent.putExtra("title", status.third)
                        intent.putExtra("conversationId", status.second.toInt())
                        startActivity(intent)
                    }else {
                        Toast.makeText(this@JobApplicants, status.second, Toast.LENGTH_SHORT).show()
                    }
                }
            }).show(supportFragmentManager, "ApplicantStatus")
    }

    private fun jobApplicantApiCall(page: Int){
        viewModel.getJobApplicants(sessionManager.getValue(SessionManager.tokenKey), jobId, page)
    }

    /**
     * function to initialize view model listeners
     * */
    private fun initViewModel(){
        viewModel.jobApplicantResponse.observe(this) {
            if (it.status == 200){
                it.pages?.let { pagination ->
                    currentPage = pagination.currentPage!!
                    lastPage = pagination.totalPages!!
                }
                if (it.data.size > 0) {
                    binding.NoDataFoundLay.visibility = View.GONE
                    if (currentPage == 1)
                        jobApplicantList.clear()
                    jobApplicantList.addAll(it.data)
                    binding.applicantCount.text = "Applicants: ${jobApplicantList.size}"
                }else {
                    binding.NoDataFoundLay.visibility = View.VISIBLE
                    binding.applicantCount.text = "Applicants: ${jobApplicantList.size}"
                }
                submitList()
            }else {
                Toast.makeText(this@JobApplicants, it.message, Toast.LENGTH_SHORT).show()
            }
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
            if (it) {
                if (!loadingDialog.isAdded()) {
                    loadingDialog.show(supportFragmentManager, "JobApplicantsLoadingDialog")
                }
            } else if (loadingDialog.isAdded()){
                loadingDialog.dismiss()
            }
        }
    }

    private fun submitList(){
        val list = jobApplicantList.map { it.copy() }
        jobApplicantJobAdapter.submitList(list)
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