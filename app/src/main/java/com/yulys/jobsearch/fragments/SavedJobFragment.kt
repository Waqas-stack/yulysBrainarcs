package com.yulys.jobsearch.fragments

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import com.yulys.jobsearch.R
import com.yulys.jobsearch.adapters.RecentJobAdapter
import com.yulys.jobsearch.adapters.SavedJobsAdapter
import com.yulys.jobsearch.databinding.FragmentSavedJobBinding
import com.yulys.jobsearch.dialogs.MyAlertDialogs
import com.yulys.jobsearch.importantFunctions.BookMarkClass
import com.yulys.jobsearch.importantFunctions.LoadingDialog
import com.yulys.jobsearch.interfaces.ItemClickListener
import com.yulys.jobsearch.interfaces.JobItemListener
import com.yulys.jobsearch.interfaces.StatusListener
import com.yulys.jobsearch.model.RecommendedJobModel
import com.yulys.jobsearch.model.apiResponse.SavedJobData
import com.yulys.jobsearch.model.apiResponse.SavedJobsModel
import com.yulys.jobsearch.utils.SessionManager
import com.yulys.jobsearch.viewModels.SavedJobsViewModel
import com.yulys.jobsearch.viewModels.SearchViewModel
import dagger.hilt.android.AndroidEntryPoint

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
    private val sessionManager by lazy { SessionManager(requireContext()) }
    private val loadingDialog by lazy { LoadingDialog() }
    private lateinit var savedJobList: MutableList<SavedJobData>
    private val savedJobAdapter by lazy { SavedJobsAdapter() }
    private var currentPage = 1
    private var lastPage = 1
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
        fun newInstance(param1: String, param2: String) =
            SavedJobFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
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
        return view
    }

    override fun onStart() {
        super.onStart()
        initViewModel()
    }

    override fun onStop() {
        super.onStop()
        removeViewModelListeners()
    }

    private fun init(){
        binding.toolbar.backBtn.setImageResource(R.drawable.yulys_icon)
        binding.toolbar.title.text = resources.getString(R.string.savedJobs)

        savedJobList = mutableListOf()
        binding.savedJobRecycler.layoutManager = LinearLayoutManager(context)
        binding.savedJobRecycler.adapter = savedJobAdapter
        binding.savedJobRecycler.itemAnimator = null
        savedJobAdapter.submitList(savedJobList)
        savedJobAdapter.itemListener = object : ItemClickListener {
            override fun onClick(position: Int) {
                MyAlertDialogs.removedFromSavedDialog(requireContext(), savedJobList[position], object : StatusListener{
                    override fun onStatus(status: String) {
                        when(status){
                            "remove" -> {
                                BookMarkClass(sessionManager.getValue(SessionManager.tokenKey),
                                    savedJobList[position].id.toString(),
                                    true,
                                    object : StatusListener{
                                        override fun onStatus(status: String) {
                                            Toast.makeText(requireContext(), "$status", Toast.LENGTH_SHORT).show()
                                            when(status){
                                                "Job Removed From Saved Jobs" ->{
                                                    viewModel.removeItemFromList(savedJobList[position].id!!)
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
        }
    }

    /**
     * function to initialize view model listeners
     * */
    private fun initViewModel(){
//        viewModel.savedJobsResponse.observe(viewLifecycleOwner) {
//            if (it.status == 200){
//                if (it.data.size > 0) {
//                    if (currentPage == 1){
//                        savedJobList.clear()
//                    }
//                    it.pages?.let { pagination ->
//                        currentPage = pagination.currentPage!!
//                        lastPage = pagination.totalPages!!
//                    }
//                    savedJobList.addAll(it.data)
//                }
//
//                if (savedJobList.size > 0){
//                    if (binding.NoDataFoundLay.visibility == View.VISIBLE) {
//                        binding.savedJobRecycler.visibility = View.VISIBLE
//                        binding.NoDataFoundLay.visibility = View.GONE
//                    }
//                    submitList()
//                }else {
//                    binding.NoDataFoundLay.visibility = View.VISIBLE
//                    binding.savedJobRecycler.visibility = View.GONE
//                }
//            }else {
//                Toast.makeText(requireContext(), it.message, Toast.LENGTH_SHORT).show()
//            }
//        }

        viewModel.savedJobsData.observe(requireActivity(), Observer {
            if (it.isNotEmpty()){
                if (binding.NoDataFoundLay.visibility == View.VISIBLE) {
                    binding.savedJobRecycler.visibility = View.VISIBLE
                    binding.NoDataFoundLay.visibility = View.GONE
                }
                savedJobList.clear()
                savedJobList.addAll(it)
                savedJobAdapter.submitList(it)
            }else {
                binding.NoDataFoundLay.visibility = View.VISIBLE
                binding.savedJobRecycler.visibility = View.GONE
            }
        })

        viewModel.errorMessage.observe(viewLifecycleOwner) {
            Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
        }

        viewModel.loading.observe(viewLifecycleOwner) {
            if (it) {
                loadingDialog.show(childFragmentManager, "LoadingDialog")
            } else {
                loadingDialog.dismiss()
            }
        }

        viewModel.savedJobs(sessionManager.getValue(SessionManager.tokenKey))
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