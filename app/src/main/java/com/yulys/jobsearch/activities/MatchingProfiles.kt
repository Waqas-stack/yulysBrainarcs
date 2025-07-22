package com.yulys.jobsearch.activities

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.View.OnClickListener
import android.widget.AbsListView
import android.widget.Toast
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.yulys.jobsearch.R
import com.yulys.jobsearch.databinding.ActivityMatchingProfilesBinding
import com.yulys.jobsearch.importantFunctions.CreateChatClass
import com.yulys.jobsearch.importantFunctions.LoadingDialog
import com.yulys.jobsearch.interfaces.StatusListener
import com.yulys.jobsearch.interfaces.TripleStatusListener
import com.yulys.jobsearch.model.apiResponse.JobApplicantsData
import com.yulys.jobsearch.model.apiResponse.UsersResponse
import com.yulys.jobsearch.utils.SessionManager
import com.yulys.jobsearch.viewModels.MatchingProfilesViewModel
import com.yulys.jobsearch.adapters.MatchingProfilesAdapter
import com.yulys.jobsearch.model.apiResponse.User
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject

@AndroidEntryPoint
class MatchingProfiles : AppCompatActivity(), OnClickListener {
    private lateinit var binding: ActivityMatchingProfilesBinding
    private val matchingProfilesAdapter by lazy { MatchingProfilesAdapter() }
//    private lateinit var usersList: MutableList<User>
    private  var usersList: MutableList<User> = mutableListOf()
    private val viewModel: MatchingProfilesViewModel by viewModels()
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
//                    usersList[position].apply {
//                        this.status = st.toInt()
//                    }
                    submitList()
                }
            }
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMatchingProfilesBinding.inflate(layoutInflater)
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

    private fun init(){
        if (!::jobTitle.isInitialized ) {
//            Toast.makeText(this, "please select State & City", Toast.LENGTH_SHORT).show()
            binding.toolbar.title.text = ""
        }else{
            val limitedTitle = if (jobTitle.length > 25) {
                jobTitle.substring(0, 25) + ".."
            } else {
                jobTitle
            }
            binding.toolbar.title.text = limitedTitle
        }


        binding.applicantsJobRecycler.layoutManager = layoutManager
        usersList = mutableListOf()
        binding.applicantsJobRecycler.adapter = matchingProfilesAdapter
        matchingProfilesAdapter.itemClickListener = object : StatusListener {
            override fun onStatus(status: Pair<String, String>) {
                when(status.second){
                    "itemClick" ->{
                        val intent = Intent(this@MatchingProfiles, MatchingProfileDetails::class.java)
                        intent.putExtra("userModel", usersList[status.first.toInt()])
                        intent.putExtra("jobId", jobId)
                        intent.putExtra("applicantPosition", status.first.toInt())
                        startForEditResult.launch(intent)
                    }
                    "message" ->{
                        callCreateConversationApi(usersList[status.first.toInt()])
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

    override fun onDestroy() {
        super.onDestroy()
        removeViewModelListeners()
    }

    private fun initViewModel(){
        viewModel.usersResponse.observe(this) {
            if (it.status == 200){
                it.pages?.let { pagination ->
                    currentPage = pagination.currentPage!!
                    lastPage = pagination.totalPages!!
                }
                if (it.data.size > 0) {
                    binding.NoDataFoundLay.visibility = View.GONE
                    if (currentPage == 1)
                        usersList.clear()
                    usersList.addAll(it.data)
                    binding.applicantCount.text = "Profiles: ${usersList.size}"
                }else {
                    binding.NoDataFoundLay.visibility = View.VISIBLE
                    binding.applicantCount.text = "Profiles: ${usersList.size}"
                }
                submitList()
            }else {
                Toast.makeText(this@MatchingProfiles, it.message, Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.errorMessage.observe(this) {
            Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
        }

        viewModel.loading.observe(this) {
            if (it) {
                if (!loadingDialog.isAdded()) {
                    loadingDialog.show(supportFragmentManager, "MatchingProfileLoadingDialog")
                }
            } else if (loadingDialog.isAdded()){
                loadingDialog.dismiss()
            }
        }
    }

    private fun pullToRefresh() {
        binding.swipeRefresh.setOnRefreshListener {
            binding.swipeRefresh.isRefreshing = false
            currentPage = 1
            jobApplicantApiCall(currentPage)
        }
    }
    private fun callCreateConversationApi(users: User) {
        val paramsMap: MutableMap<String, Any> = HashMap()
        paramsMap["user_id"] = users?.id.toString()
        paramsMap["job_id"] = jobId.toString()
        paramsMap["name"] = users?.first_name.toString()

        val json = Gson().toJson(paramsMap)
        val requestBody: RequestBody = json.toRequestBody("application/json".toMediaTypeOrNull())
        CreateChatClass(sessionManager.getValue(SessionManager.tokenKey),
            requestBody,
            object : TripleStatusListener {
                override fun onStatus(status: Triple<String, String, String>) {
                    if (status.first == "200"){
                        val intent = Intent(this@MatchingProfiles, ChatScreen::class.java)
                        intent.putExtra("title", status.third)
                        intent.putExtra("conversationId", status.second.toInt())
                        startActivity(intent)
                    }else {
                        Toast.makeText(this@MatchingProfiles, status.second, Toast.LENGTH_SHORT).show()
                    }
                }
            }).show(supportFragmentManager, "ApplicantStatus")
    }

    private fun jobApplicantApiCall(page: Int){
        viewModel.matchingProfiles(sessionManager.getValue(SessionManager.tokenKey), jobId.toString(), page)
    }

    private fun submitList(){
        val list = usersList.map { it.copy() }
        matchingProfilesAdapter.submitList(list)
    }

    private fun setOnClick() {
        binding.toolbar.backBtn.setOnClickListener(this)
    }

    private fun removeViewModelListeners(){
        viewModel.usersResponse.removeObservers(this)
        viewModel.errorMessage.removeObservers(this)
        viewModel.loading.removeObservers(this)
    }

    override fun onClick(p0: View?) {
        when(p0?.id){
            R.id.backBtn -> finish()
        }
    }
}