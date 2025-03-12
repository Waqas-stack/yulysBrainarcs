package com.yulys.jobsearch.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AbsListView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout.OnRefreshListener
import com.yulys.jobsearch.R
import com.yulys.jobsearch.activities.JobDetail
import com.yulys.jobsearch.adapters.SavedJobsAdapter
import com.yulys.jobsearch.databinding.FragmentSavedJobBinding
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


// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

@AndroidEntryPoint
class SavedJobFragment : Fragment() {
    private lateinit var binding: FragmentSavedJobBinding
    private var param1: String? = null
    private var param2: String? = null
    private val viewModel: SavedJobsViewModel by viewModels()
    @Inject
    lateinit var sessionManager: SessionManager
    @Inject
    lateinit var loadingDialog: LoadingDialog
    private lateinit var savedJobList: MutableList<SavedJobData>
    private val savedJobAdapter by lazy { SavedJobsAdapter() }
    private val layoutManager by lazy { LinearLayoutManager(requireContext()) }
    private var currentPage = 1
    private var lastPage = 1
    private var isScrolling = false
    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment SavedJobFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
//        fun newInstance(param1: String, param2: String) =
//            SavedJobFragment().apply {
//                arguments = Bundle().apply {
//                    putString(ARG_PARAM1, param1)
//                    putString(ARG_PARAM2, param2)
//                }
//            }


        fun newInstance(param1: String, param2: String) : SavedJobFragment {
            return SavedJobFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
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
//        return inflater.inflate(R.layout.fragment_saved_job, container, false)

        binding = FragmentSavedJobBinding.inflate(inflater, container, false)
        val view = binding.root

        init()
        pullToRefresh()
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initViewModel()
    }

    override fun onResume() {
        super.onResume()
        callApi()
    }

    override fun onDestroyView() {
        super.onDestroyView()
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
                       MyAlertDialogs.removedFromSavedDialog(requireContext(), savedJobList[position], object : StatusListener{
                           override fun onStatus(status: Pair<String, String>) {
                               when(status.first){
                                   "remove" -> {
                                       BookMarkClass(sessionManager.getValue(SessionManager.tokenKey),
                                           savedJobList[position].id.toString(),
                                           true,
                                           object : StatusListener{
                                               override fun onStatus(status: Pair<String, String>) {
                                                   Toast.makeText(requireContext(), "${status.second}", Toast.LENGTH_SHORT).show()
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
                                           }).show(childFragmentManager, "RemoveBookMark")

                                   }
                               }
                           }
                       })
                   }
                   JobItemClickType.ItemClick -> {
                       val intent = Intent(requireContext(), JobDetail::class.java)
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

    /**
     * function to set Listener for swipe to refresh
     * */
    private fun pullToRefresh() {
        binding.swipeRefresh.setOnRefreshListener {
            binding.swipeRefresh.isRefreshing = false
            currentPage = 1
            callApi()
        }
    }

    /**
     * function to initialize view model listeners
     * */
    private fun initViewModel(){
        viewModel.savedJobsResponse.observe(viewLifecycleOwner) {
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
                Toast.makeText(requireContext(), it.message, Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) {
            Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
        }

        viewModel.loading.observe(viewLifecycleOwner) { isLoading ->
//            val tag = "LoadingDialog"
//            val fragment = childFragmentManager.findFragmentByTag(tag) as? LoadingDialog
//
//            if (isLoading) {
//                if (fragment == null || !fragment.isAdded) {
//                    loadingDialog.show(childFragmentManager, tag)
//                }
//            } else {
//                fragment?.dismissAllowingStateLoss()
//            }
            val tag = "LoadingDialog"
            val fragment = childFragmentManager.findFragmentByTag(tag) as? LoadingDialog

            try {
                if (isLoading) {
                    if (fragment == null || !fragment.isAdded) {
                        if (!childFragmentManager.isStateSaved) {
                            val loadingDialog = LoadingDialog()
                            loadingDialog.show(childFragmentManager, tag)
                        }
                    }
                } else {
                    fragment?.let {
                        if (it.isVisible && !childFragmentManager.isStateSaved) {
                            it.dismissAllowingStateLoss()
                        }
                    }
                }
            } catch (e: Exception) {
                // Handle exceptions to avoid crashes
                e.printStackTrace()
                // Optionally log the exception or show a user-friendly message
            }
        }
    }

    /**
     * function to remove view model callback listeners
     * */
    private fun removeViewModelListeners(){
        viewModel.savedJobsResponse.removeObservers(viewLifecycleOwner)
        viewModel.errorMessage.removeObservers(viewLifecycleOwner)
        viewModel.loading.removeObservers(viewLifecycleOwner)
    }

    fun submitList(){
        val list = savedJobList.map {it.copy()}
        savedJobAdapter.submitList(list)
    }

}