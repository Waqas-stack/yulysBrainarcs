package com.yulys.jobsearch.fragments

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AbsListView
import android.widget.Toast
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.yulys.jobsearch.R
import com.yulys.jobsearch.activities.JobApplicants
import com.yulys.jobsearch.activities.PostJob
import com.yulys.jobsearch.adapters.PostedJobsAdapter
import com.yulys.jobsearch.databinding.FragmentPostedJobsBinding
import com.yulys.jobsearch.importantFunctions.DeletePostedJob
import com.yulys.jobsearch.importantFunctions.LoadingDialog
import com.yulys.jobsearch.interfaces.JobItemListener
import com.yulys.jobsearch.interfaces.StatusListener
import com.yulys.jobsearch.model.apiResponse.JobData
import com.yulys.jobsearch.utils.JobItemClickType
import com.yulys.jobsearch.utils.SessionManager
import com.yulys.jobsearch.viewModels.PostJobViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

@AndroidEntryPoint
class PostedJobs : Fragment() {
    private lateinit var binding: FragmentPostedJobsBinding
    private var param1: String? = null
    private var param2: String? = null
    private val postedViewModel: PostJobViewModel by viewModels()
    @Inject
    lateinit var sessionManager: SessionManager
    @Inject
    lateinit var loadingDialog: LoadingDialog
    private lateinit var postedJobList: MutableList<JobData>
    private val postedJobsAdapter by lazy { PostedJobsAdapter() }
    private val layoutManager by lazy { LinearLayoutManager(requireContext()) }
    private var isScrolling = false
    private var currentPage = 1
    private var lastPage = 1
    private var editPosition = 0

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment PostedJobs.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            PostedJobs().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }

    val startForEditResult = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result: ActivityResult ->
        if (result.resultCode == Activity.RESULT_OK) {
            //  you will get result here in result.data
            result.data?.let {
                val jobData = it.getParcelableExtra("editedModel") as JobData?
                jobData?.let { jData ->
                    postedJobList[editPosition] = jData
                    postedJobsAdapter.changeItemList(editPosition)
                }
            }
        }
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
//        return inflater.inflate(R.layout.fragment_posted_jobs, container, false)

        binding = FragmentPostedJobsBinding.inflate(inflater, container, false)
        val view = binding.root

        init()
        pullToRefresh()
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initViewModel()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        removeViewModelListeners()
    }

    private fun init(){
        binding.toolbar.backBtn.setImageResource(R.drawable.yulys_icon)
        binding.toolbar.title.text = resources.getString(R.string.postedJobs)

        postedJobList = mutableListOf()
        binding.postedJobRecycler.layoutManager = layoutManager
        binding.postedJobRecycler.adapter = postedJobsAdapter
        binding.postedJobRecycler.itemAnimator = null
        postedJobsAdapter.itemListener = object : JobItemListener {
            override fun onItemClick(position: Int, model: JobData, type: JobItemClickType) {
                when(type){
                    JobItemClickType.Delete ->{
                        val frags = DeletePostedJob(sessionManager.getValue(SessionManager.tokenKey),
                            model.slug.toString(),
                            object : StatusListener{
                                override fun onStatus(status: Pair<String, String>) {
                                    if (status.first == "200"){
                                        postedJobList.removeAt(position)
                                        postedJobsAdapter.removeItemList(position)
                                    }else {
                                        Toast.makeText(requireContext(), "${status.second}", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            })
                        frags.show(childFragmentManager, "DeletePostedJob")
                    }
                    JobItemClickType.Edit ->{
                        editPosition = position
                        val intent = Intent(requireContext(), PostJob::class.java)
                        intent.putExtra("editModel", postedJobList[position])
                        startForEditResult.launch(intent)

                    }
                    JobItemClickType.ItemClick -> {
                        val intent = Intent(requireContext(), JobApplicants::class.java)
                        intent.putExtra("jobId", postedJobList[position].id)
                        intent.putExtra("jobTitle", postedJobList[position].jobTitle)
                        startActivity(intent)
                    }
                    else ->{}
                }
            }
        }

        binding.postedJobRecycler.addOnScrollListener(object : RecyclerView.OnScrollListener() {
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
                            postedViewModel.postedJobs(sessionManager.getValue(SessionManager.tokenKey), currentPage)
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
            postedViewModel.postedJobs(sessionManager.getValue(SessionManager.tokenKey), currentPage)
        }
    }

    /**
     * function to initialize view model listeners
     * */
    private fun initViewModel(){

        postedViewModel.postJobResponse.observe(viewLifecycleOwner) {
            it.pages?.let { pagination ->
                currentPage = pagination.currentPage!!
                lastPage = pagination.totalPages!!
            }

            if (it.data.size > 0) {
                if (binding.NoDataFoundLay.visibility == View.VISIBLE) {
                    binding.postedJobRecycler.visibility = View.VISIBLE
                    binding.NoDataFoundLay.visibility = View.GONE
                }
                if (currentPage == 1)
                    postedJobList.clear()
                postedJobList.addAll(it.data)
                postedJobsAdapter.updateList(postedJobList)
            } else {
                binding.NoDataFoundLay.visibility = View.VISIBLE
                binding.postedJobRecycler.visibility = View.GONE
            }
        }

        postedViewModel.errorMessage.observe(viewLifecycleOwner) {
            Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
        }

        postedViewModel.loading.observe(viewLifecycleOwner) {
            if (it) {
                loadingDialog.show(childFragmentManager, "LoadingDialog")
            } else {
                loadingDialog.dismiss()
            }
        }

        postedViewModel.postedJobs(sessionManager.getValue(SessionManager.tokenKey), currentPage)
    }

    /**
     * function to remove view model callback listeners
     * */
    private fun removeViewModelListeners(){
        postedViewModel.postJobResponse.removeObservers(viewLifecycleOwner)
        postedViewModel.errorMessage.removeObservers(viewLifecycleOwner)
        postedViewModel.loading.removeObservers(viewLifecycleOwner)
    }
}