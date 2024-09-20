package com.yulys.jobsearch.activities

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.view.View.OnClickListener
import android.widget.AbsListView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.yulys.jobsearch.R
import com.yulys.jobsearch.adapters.MeetingAdapter
import com.yulys.jobsearch.databinding.ActivityMeetingBinding
import com.yulys.jobsearch.importantFunctions.LoadingDialog
import com.yulys.jobsearch.model.apiResponse.MeetingData
import com.yulys.jobsearch.utils.SessionManager
import com.yulys.jobsearch.viewModels.MeetingViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class Meeting : AppCompatActivity(), OnClickListener {
    private lateinit var binding: ActivityMeetingBinding
    private val viewModel: MeetingViewModel by viewModels()
    private lateinit var meetingList: MutableList<MeetingData>
    @Inject
    lateinit var loadingDialog: LoadingDialog
    @Inject
    lateinit var sessionManager: SessionManager
    private val meetingAdapter by lazy { MeetingAdapter(sessionManager) }
    private val layoutManager by lazy { LinearLayoutManager(this) }
    private var isScrolling = false
    var currentPage = 1
    var lastPage = 0
    private var type: String? = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMeetingBinding.inflate(layoutInflater)
        setContentView(binding.root)
        intent?.let {
            type = it.getStringExtra("type")
        }
        init()
        callMeetingApi()
        initViewModel()
        setOnClick()
        pullToRefresh()
    }

    override fun onResume() {
        super.onResume()
        callMeetingApi()
    }

    override fun onDestroy() {
        super.onDestroy()
        removeViewModelListeners()
    }

    private fun init(){
        binding.toolbar.title.text = resources.getText(R.string.meetings)
        binding.toolbar.backBtn.visibility = View.VISIBLE

        meetingList = mutableListOf()
        binding.meetingsRecycler.layoutManager = layoutManager
        binding.meetingsRecycler.adapter = meetingAdapter
//        meetingAdapter.jobItemListener = object : JobItemListener {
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


        binding.meetingsRecycler.addOnScrollListener(object : RecyclerView.OnScrollListener() {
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
                            callMeetingApi()
                        }
                    }
                }
            }
        })

    }

    private fun pullToRefresh() {
        binding.swipeRefresh.setOnRefreshListener {
            binding.swipeRefresh.isRefreshing = false
            currentPage = 1
            callMeetingApi()
        }
    }

    private fun callMeetingApi(){
        viewModel.showMeetings(sessionManager.getValue(SessionManager.tokenKey),currentPage)
    }

    private fun initViewModel(){
        viewModel.meetingResponse.observe(this) {
            if (it.status == 200){
                it.pages?.let { pagination ->
                    currentPage = pagination.currentPage!!
                    lastPage = pagination.totalPages!!
                }
                if (it.data.size > 0) {
                    binding.NoDataFoundLay.visibility = View.GONE
                    if (currentPage == 1)
                        meetingList.clear()

                    meetingList.addAll(it.data)
                }else {
                    binding.NoDataFoundLay.visibility = View.VISIBLE
                }
                submitList()
            }else {
                Toast.makeText(this@Meeting, it.message, Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.errorMessage.observe(this) {
            Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
        }

        viewModel.loading.observe(this) {
            val fragmentManager = supportFragmentManager
            val existingDialog = fragmentManager.findFragmentByTag("LoadingDialogMeeting") as LoadingDialog?
            if (existingDialog == null && it) {
                val loadingDialog = LoadingDialog()
                loadingDialog.show(fragmentManager, "LoadingDialogMeeting")
            } else {
                if (existingDialog != null) {
                    existingDialog.dismiss()
                }
            }
        }
    }

    private fun submitList(){
        val list = meetingList.map { it.copy() }
        meetingAdapter.submitList(list)
    }

    private fun removeViewModelListeners(){
        viewModel.meetingResponse.removeObservers(this)
        viewModel.errorMessage.removeObservers(this)
        viewModel.loading.removeObservers(this)
    }

    private fun setOnClick(){
        binding.toolbar.backBtn.setOnClickListener(this)
    }

    override fun onClick(p0: View?) {
        when (p0?.id) {
            R.id.backBtn -> {
                if (type == "meeting" && sessionManager.getValue(SessionManager.roleKey) == "employer"){
                    var resultIntent: Intent? = null
                    resultIntent = Intent(this, EmployerMain::class.java)
                    startActivity(resultIntent)
                }else if (type == "meeting"){
                    var resultIntent: Intent? = null
                    resultIntent = Intent(this, JobSeekerMain::class.java)
                    startActivity(resultIntent)
                }
                finish()
            }
        }
    }
}