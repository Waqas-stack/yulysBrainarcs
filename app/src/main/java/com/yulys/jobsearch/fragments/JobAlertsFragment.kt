package com.yulys.jobsearch.fragments

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.View.OnClickListener
import android.widget.AbsListView
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.flexbox.AlignItems
import com.google.android.flexbox.FlexDirection
import com.google.android.flexbox.FlexboxLayoutManager
import com.google.android.flexbox.JustifyContent
import com.google.gson.Gson
import com.yulys.jobsearch.R
import com.yulys.jobsearch.activities.JobDetail
import com.yulys.jobsearch.adapters.JobTypeAdapter
import com.yulys.jobsearch.adapters.SearchDropdownAdapter
import com.yulys.jobsearch.adapters.SearchJobAdapter
import com.yulys.jobsearch.adapters.SkillsAdapter
import com.yulys.jobsearch.databinding.FragmentJobAlertsBinding
import com.yulys.jobsearch.importantFunctions.BookMarkClass
import com.yulys.jobsearch.importantFunctions.LoadingDialog
import com.yulys.jobsearch.interfaces.ItemClickListener
import com.yulys.jobsearch.interfaces.JobItemListener
import com.yulys.jobsearch.interfaces.StatusListener
import com.yulys.jobsearch.model.JobTypeModel
import com.yulys.jobsearch.model.apiResponse.JobData
import com.yulys.jobsearch.utils.JobItemClickType
import com.yulys.jobsearch.utils.SessionManager
import com.yulys.jobsearch.viewModels.AddLikedIndustriesViewModel
import com.yulys.jobsearch.viewModels.IndustryViewModel
import com.yulys.jobsearch.viewModels.UserLikedIndustriesJobsViewModel
import com.yulys.jobsearch.viewModels.UserLikedIndustriesViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import okhttp3.RequestBody
import javax.inject.Inject

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [JobAlertsFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
@AndroidEntryPoint
class JobAlertsFragment : Fragment(), OnClickListener {
    // TODO: Rename and change types of parameters
    private lateinit var binding: FragmentJobAlertsBinding
    private var param1: String? = null
    private var param2: String? = null
    private lateinit var searchDropdownAdapter: SearchDropdownAdapter
    private val industryViewModel: IndustryViewModel by viewModels()
    private val addindustryViewModel: AddLikedIndustriesViewModel by viewModels()
    private val userindustryViewModel: UserLikedIndustriesViewModel by viewModels()
    private val userlikedindustriesJobsViewModel: UserLikedIndustriesJobsViewModel by viewModels()
    @Inject
    lateinit var sessionManager: SessionManager
    private lateinit var skillsList: MutableList<String>
    private lateinit var skillsAdapter: SkillsAdapter
    private lateinit var previewSkillsAdapter: SkillsAdapter

    private lateinit var searchJobList: MutableList<JobData>
    private val searchJobAdapter by lazy { SearchJobAdapter() }
    @Inject
    lateinit var loadingDialog: LoadingDialog
    private val layoutManager2 by lazy { LinearLayoutManager(requireContext()) }
    private var isScrolling = false
    var currentPage = 1
    var lastPage = 0
    private lateinit var jobTypeList: ArrayList<JobTypeModel>
    private lateinit var jobTypeAdapter: JobTypeAdapter
    private var workPlaceType = ""
    private var industryId: Int? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
    }
    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment JobAlertsFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
//        fun newInstance(param1: String, param2: String) =
//            JobAlertsFragment().apply {
//                arguments = Bundle().apply {
//                    putString(ARG_PARAM1, param1)
//                    putString(ARG_PARAM2, param2)
//                }
//            }

        fun newInstance(param1: String, param2: String): JobAlertsFragment {
            return JobAlertsFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        binding = FragmentJobAlertsBinding.inflate(inflater, container, false)
        val view = binding.root

        init()
        setOnClick()
        pullToRefresh()

        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initViewModel1()
        initViewModel2()
        initViewModel3()
        initViewModel4()
    }

    override fun onResume() {
        super.onResume()
        currentPage = 1
        callApi(industryId)
    }

    override fun onDestroyView() {
        removeViewModelListeners()
        super.onDestroyView()
    }

    private fun init() {
        binding.toolbar.backBtn.setImageResource(R.drawable.yulys_icon)
        binding.toolbar.title.text = resources.getString(R.string.likedIndustriesJobs)
        binding.toolbar.addBtn.visibility = View.VISIBLE

        skillsList = mutableListOf()
        val layoutManager = FlexboxLayoutManager(context)
        layoutManager.flexDirection = FlexDirection.ROW
        layoutManager.justifyContent = JustifyContent.FLEX_START
        layoutManager.alignItems = AlignItems.FLEX_START
        binding.skillsRecycler.layoutManager = layoutManager
        skillsAdapter = SkillsAdapter(skillsList, true)
        binding.skillsRecycler.adapter = skillsAdapter
        skillsAdapter.itemListener = object : ItemClickListener {
            override fun onClick(position: Int) {
                skillsList.removeAt(position)
                skillsAdapter.notifyItemRemoved(position)
                skillsAdapter.notifyItemRangeChanged(position, skillsList.size)
                if (::previewSkillsAdapter.isInitialized) {
                    previewSkillsAdapter.notifyItemRemoved(position)
                    previewSkillsAdapter.notifyItemRangeChanged(position, skillsList.size)
                }
                if (skillsList.size == 0 && jobTypeList.size>0)
                {
                    addLikedIndustries()
                    binding.industryGroup.visibility = View.GONE
                }
            }
        }

        val items = listOf("")
        searchDropdownAdapter = SearchDropdownAdapter(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line, items
        )
        binding.editIndustry.setAdapter(searchDropdownAdapter)
        searchDropdownAdapter.addAll(items)
        searchDropdownAdapter.notifyDataSetChanged()

        searchJobList = mutableListOf()
        binding.savedJobRecycler.layoutManager = layoutManager2
        binding.savedJobRecycler.adapter = searchJobAdapter
        searchJobAdapter.jobItemListener = object : JobItemListener {
            override fun onItemClick(position: Int, model: JobData, type: JobItemClickType) {
                when (type) {
                    JobItemClickType.BookMark -> {
                        val frags = BookMarkClass(sessionManager.getValue(SessionManager.tokenKey),
                            model.slug.toString(),
                            false,
                            object : StatusListener {
                                override fun onStatus(status: Pair<String, String>) {
                                    if (status.first == "200") {
                                        Toast.makeText(
                                            context,
                                            "${status.second}",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    } else {
                                        Toast.makeText(
                                            context,
                                            "${status.second}",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            })
                        frags.show(childFragmentManager, "BookMark")
                    }

                    JobItemClickType.ItemClick -> {
                        val intent = Intent(context, JobDetail::class.java)
                        intent.putExtra("jobData", searchJobList[position])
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
                val currentItems: Int = layoutManager2.childCount
                val totalItems: Int = layoutManager2.itemCount
                val scrollOutItems: Int = layoutManager2.findFirstVisibleItemPosition()
                if (isScrolling && currentItems + scrollOutItems == totalItems) {
                    isScrolling = false
                    if (currentPage < lastPage) {
                        currentPage++
                        lifecycleScope.launch {
                            delay(1000)
                            callApi(industryId)
                        }
                    }
                }
            }
        })

        binding.recentJobTypeRecycler.layoutManager =
            LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
        userindustryViewModel.userLikedIndustries(sessionManager.getValue(SessionManager.tokenKey))
    }

    fun initViewModel1() {
        industryViewModel.indutriesResponse.observe(viewLifecycleOwner) {
            if (it.status == 200) {
                val skills = it.data.map { skill ->
                    skill.title ?: ""
                }
                searchDropdownAdapter.clear()
                searchDropdownAdapter.addAll(skills)
                searchDropdownAdapter.notifyDataSetChanged()
            }
        }

//        industryViewModel.errorMessage.observe(viewLifecycleOwner) {
//            Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
//        }
//        industryViewModel.loading.observe(viewLifecycleOwner) { isLoading ->
//
//        }
    }

    fun initViewModel2() {
        addindustryViewModel.indutriesResponse.observe(viewLifecycleOwner) {
            if (it.status == 200) {
                Toast.makeText(context, it.message, Toast.LENGTH_SHORT).show()
                userindustryViewModel.userLikedIndustries(sessionManager.getValue(SessionManager.tokenKey))
                currentPage = 1
                searchJobList.clear()
                searchJobAdapter.submitList(emptyList()) // Set an empty list
                searchJobAdapter.notifyDataSetChanged()
                industryId = null
                callApi(industryId)
            }
        }

//        addindustryViewModel.errorMessage.observe(viewLifecycleOwner) {
//            Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
//        }
//        addindustryViewModel.loading.observe(viewLifecycleOwner) { isLoading ->
//
//        }
    }

    fun initViewModel3() {

        userindustryViewModel.indutriesResponse.observe(viewLifecycleOwner) {
            if (it.status == 200) {
                skillsList.clear()
                skillsAdapter.notifyItemInserted(skillsList.size)
                if (::previewSkillsAdapter.isInitialized) {
                    previewSkillsAdapter.notifyItemInserted(skillsList.size)
                }
                val jobTypeLists = ArrayList<JobTypeModel>()
                if (it.data.size >= 1){
                    jobTypeLists.add(JobTypeModel(0, "All Jobs", true))
                }
                it.data.map { industry ->
                    skillsList.add(industry.title ?: "")
                    skillsAdapter.notifyItemInserted(skillsList.size)
                    if (::previewSkillsAdapter.isInitialized) {
                        previewSkillsAdapter.notifyItemInserted(skillsList.size)
                    }
                    jobTypeLists.add(JobTypeModel(industry.id!!.toInt(), industry.title!!, false))
                }
                jobTypeList = jobTypeLists
                jobTypeAdapter = JobTypeAdapter(jobTypeList)
                binding.recentJobTypeRecycler.adapter = jobTypeAdapter
                jobTypeAdapter.itemListener = object : JobTypeAdapter.ItemClickListener {
                    override fun onClick(position: Int, jobTypeModel: JobTypeModel) {
                        jobTypeList.filter { it.isSelected }.forEach { it.isSelected = false }
                        jobTypeList[position].apply {
                            this.id = jobTypeModel.id
                            this.name = jobTypeModel.name
                            this.isSelected = true
                            currentPage = 1
                            if (jobTypeModel.id == 0)
                            {
                                industryId = null
                            }else{
                                industryId = jobTypeModel.id
                            }
                            callApi(industryId)
                        }
                        jobTypeAdapter.updateList(jobTypeList)
                    }
                }
            }
        }

//        userindustryViewModel.errorMessage.observe(viewLifecycleOwner) {
//            Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
//        }
//        userindustryViewModel.loading.observe(viewLifecycleOwner) { isLoading ->
//
//        }
    }

    fun initViewModel4() {

        userlikedindustriesJobsViewModel.searchResponse.observe(viewLifecycleOwner) {
            if (it.status == 200){
                it.pagination?.let { pagination ->
                    currentPage = pagination.currentPage!!
                    lastPage = pagination.totalPages!!
                }
                if (it.data.size > 0) {
                    if (binding.NoDataFoundLay.visibility == View.VISIBLE) {
                        binding.savedJobRecycler.visibility = View.VISIBLE
                        binding.NoDataFoundLay.visibility = View.GONE
                    }

                    if (currentPage == 1){
                        searchJobList.clear()
                    }
                    searchJobList.addAll(it.data)
                    submitList()
                }else {
                    binding.NoDataFoundLay.visibility = View.VISIBLE
                    binding.savedJobRecycler.visibility = View.GONE
                }
            }
        }
        userlikedindustriesJobsViewModel.errorMessage.observe(viewLifecycleOwner) {
            Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
        }
        userlikedindustriesJobsViewModel.loading.observe(viewLifecycleOwner) { isLoading ->
//            if (isLoading) {
//                if (!loadingDialog.isAdded) {
//                    loadingDialog.show(childFragmentManager, "LoadingDialogJobAlerts")
//                }
//            } else {
//                loadingDialog.dismiss()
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

    private fun setOnClick(){
        binding.btnaddIndutries.setOnClickListener(this)
        binding.toolbar.addBtn.setOnClickListener(this)

        binding.editIndustry.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(charSequence: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(charSequence: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(editable: Editable?) {
                val query = editable.toString().trim()
                if (query.isNotEmpty()) {
                    industryViewModel.industrySearch(
                        sessionManager.getValue(SessionManager.tokenKey),
                        query
                    )
                } else {
                    searchDropdownAdapter.clear()
                    searchDropdownAdapter.notifyDataSetChanged()
                }
            }
        })

        binding.editIndustry.setOnItemClickListener { _, _, position, _ ->
            val selectedSkill = searchDropdownAdapter.getItem(position)
            if (selectedSkill != null) {
                val searchPredicate: (String) -> Boolean =
                    { it.lowercase() == selectedSkill.lowercase() }
                val found = skillsList.any(searchPredicate)
                if (!found) {
                    skillsList.add(selectedSkill)
                    skillsAdapter.notifyItemInserted(skillsList.size)
                    if (::previewSkillsAdapter.isInitialized) {
                        previewSkillsAdapter.notifyItemInserted(skillsList.size)
                    }
                    // Optionally, you can clear the text in the AutoCompleteTextView
                    binding.editIndustry.setText("")
//                    if (skillsList.size>0){
//                        binding.btnaddIndutries.visibility = View.VISIBLE
//                    }else{
//                        binding.btnaddIndutries.visibility = View.GONE
//                    }
                } else {
                    binding.editIndustry.text.clear()
                    binding.editIndustry.error = "This Industry is already added"
                    //Toast.makeText(context, "already added", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun addLikedIndustries(){
        val industries: MutableMap<String, Any> = HashMap()
        industries["industries"] = skillsList
        val json = Gson().toJson(industries)
        val requestBody: RequestBody = RequestBody.create("application/json".toMediaTypeOrNull(), json)
        addindustryViewModel.addLikedIndustries(sessionManager.getValue(SessionManager.tokenKey), requestBody)
    }

    override fun onClick(p0: View?) {
        when(p0?.id) {
            R.id.btnaddIndutries -> {
                if (binding.editIndustry.text.length > 1) {
                    binding.editIndustry.text.clear()
                    binding.editIndustry.error = "This Industry is not available"
                }else{
                    addLikedIndustries()
                    binding.industryGroup.visibility = View.GONE
                }

            }
            R.id.addBtn -> {
                if (binding.industryGroup.visibility == View.GONE){
                    userindustryViewModel.userLikedIndustries(sessionManager.getValue(SessionManager.tokenKey))
                    binding.industryGroup.visibility = View.VISIBLE
                }else{
                    binding.industryGroup.visibility = View.GONE
                }
            }
        }
    }

    private fun callApi(industryId: Int?){
        if (currentPage == 1){
            searchJobList.clear()
        }
        userlikedindustriesJobsViewModel.userLikedIndustriesJobs(sessionManager.getValue(SessionManager.tokenKey), currentPage, industryId)
    }

    private fun pullToRefresh() {
        binding.swipeRefresh.setOnRefreshListener {
            binding.swipeRefresh.isRefreshing = false
            currentPage = 1
            callApi(industryId)
        }
    }

    private fun removeViewModelListeners(){
        industryViewModel.indutriesResponse.removeObservers(viewLifecycleOwner)
//        industryViewModel.errorMessage.removeObservers(viewLifecycleOwner)
//        industryViewModel.loading.removeObservers(viewLifecycleOwner)

        addindustryViewModel.resetdata(viewLifecycleOwner)
//        addindustryViewModel.errorMessage.removeObservers(viewLifecycleOwner)
//        addindustryViewModel.loading.removeObservers(viewLifecycleOwner)

        userindustryViewModel.indutriesResponse.removeObservers(viewLifecycleOwner)
//        userindustryViewModel.errorMessage.removeObservers(viewLifecycleOwner)
//        userindustryViewModel.loading.removeObservers(viewLifecycleOwner)

        userlikedindustriesJobsViewModel.resetdata(viewLifecycleOwner)
        userlikedindustriesJobsViewModel.errorMessage.removeObservers(viewLifecycleOwner)
        userlikedindustriesJobsViewModel.loading.removeObservers(viewLifecycleOwner)
    }

    fun submitList(){
        val list = searchJobList.map {it.copy()}
        searchJobAdapter.submitList(list)
    }
}