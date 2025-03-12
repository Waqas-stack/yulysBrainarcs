package com.yulys.jobsearch.fragments

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AbsListView
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.yulys.jobsearch.R
import com.yulys.jobsearch.activities.ApplicationStatus
import com.yulys.jobsearch.adapters.ApplicationAdapter
import com.yulys.jobsearch.adapters.ApplicationNotiAdapter
import com.yulys.jobsearch.databinding.FragmentApplicationBinding
import com.yulys.jobsearch.importantFunctions.LoadingDialog
import com.yulys.jobsearch.interfaces.ItemClickListener
import com.yulys.jobsearch.model.ApplicationNotificationModel
import com.yulys.jobsearch.model.apiResponse.ApplicationData
import com.yulys.jobsearch.utils.SessionManager
import com.yulys.jobsearch.viewModels.ApplicantStatusViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

@AndroidEntryPoint
class ApplicationFragment : Fragment() {
    private lateinit var binding: FragmentApplicationBinding
    private var param1: String? = null
    private var param2: String? = null
    private lateinit var applicationList: MutableList<ApplicationData>
    private val applicationAdapter by lazy { ApplicationAdapter() }
    private val viewModel: ApplicantStatusViewModel by viewModels()
    @Inject
    lateinit var sessionManager: SessionManager
    @Inject
    lateinit var loadingDialog: LoadingDialog
    private val layoutManager by lazy { LinearLayoutManager(requireContext()) }
    private var isScrolling = false
    private var currentPage = 1
    private var lastPage = 1

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment ApplicationFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
//        fun newInstance(param1: String, param2: String) =
//            ApplicationFragment().apply {
//                arguments = Bundle().apply {
//                    putString(ARG_PARAM1, param1)
//                    putString(ARG_PARAM2, param2)
//                }
//            }

        fun newInstance(param1: String, param2: String): ApplicationFragment{
            return ApplicationFragment().apply {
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
//        return inflater.inflate(R.layout.fragment_application, container, false)

        binding = FragmentApplicationBinding.inflate(inflater, container, false)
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
        currentPage = 1
        viewModel.userApplications(sessionManager.getValue(SessionManager.tokenKey), currentPage)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        removeViewModelListener()
    }

    private fun init(){
        binding.toolbar.backBtn.setImageResource(R.drawable.yulys_icon)
        binding.toolbar.title.text = resources.getString(R.string.application)

        binding.applicationsRecycler.layoutManager = layoutManager
        applicationList = mutableListOf()
        binding.applicationsRecycler.adapter = applicationAdapter
        applicationAdapter.itemClickListener = object : ItemClickListener {
            override fun onClick(position: Int) {
                val intent = Intent(requireContext(), ApplicationStatus::class.java)
                intent.putExtra("ApplicationData",applicationList[position])
                applicationList.clear()
                submitList()
                startActivity(intent)
            }
        }

        binding.applicationsRecycler.addOnScrollListener(object : RecyclerView.OnScrollListener() {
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
                            viewModel.userApplications(sessionManager.getValue(SessionManager.tokenKey), currentPage)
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
            viewModel.userApplications(sessionManager.getValue(SessionManager.tokenKey), currentPage)
        }
    }

    /**
     * function to initialize view model listeners
     * */
    fun initViewModel(){
        viewModel.userApplicationResponse.observe(viewLifecycleOwner) {
            it.pages?.let { pagination ->
                currentPage = pagination.currentPage!!
                lastPage = pagination.totalPages!!
            }

            if (it.data.size > 0) {
                if (binding.NoDataFoundLay.visibility == View.VISIBLE) {
                    binding.applicationsRecycler.visibility = View.VISIBLE
                    binding.NoDataFoundLay.visibility = View.GONE
                }
                if (currentPage == 1)
                    applicationList.clear()
                applicationList.addAll(it.data)
                submitList()
//                applicationAdapter.submitList(applicationList)
//                applicationAdapter.notifyDataSetChanged()
            } else {
                binding.NoDataFoundLay.visibility = View.VISIBLE
                binding.applicationsRecycler.visibility = View.GONE
            }
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) {
            Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
        }

        viewModel.loading.observe(viewLifecycleOwner) {isLoading ->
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

//        viewModel.userApplications(sessionManager.getValue(SessionManager.tokenKey), currentPage)
    }

    /**
     * function to remove view model listeners
     * */
    fun removeViewModelListener(){
        viewModel.userApplicationResponse.removeObservers(viewLifecycleOwner)
        viewModel.errorMessage.removeObservers(viewLifecycleOwner)
        viewModel.loading.removeObservers(viewLifecycleOwner)
    }

    fun submitList(){
        val list = applicationList.map {it.copy()}
        applicationAdapter.submitList(list)
    }

}