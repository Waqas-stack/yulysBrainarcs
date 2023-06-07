package com.yulys.jobsearch.fragments

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.View.OnClickListener
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.viewModels
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.yulys.jobsearch.R
import com.yulys.jobsearch.activities.LoginOption
import com.yulys.jobsearch.activities.NotificationScreen
import com.yulys.jobsearch.activities.RecentJobs
import com.yulys.jobsearch.activities.SearchJob
import com.yulys.jobsearch.adapters.HomeRecommendationAdapter
import com.yulys.jobsearch.adapters.JobTypeAdapter
import com.yulys.jobsearch.adapters.RecentJobAdapter
import com.yulys.jobsearch.adapters.SearchJobAdapter
import com.yulys.jobsearch.databinding.FragmentHomeBinding
import com.yulys.jobsearch.interfaces.JobItemListener
import com.yulys.jobsearch.interfaces.StatusListener
import com.yulys.jobsearch.model.JobTypeModel
import com.yulys.jobsearch.model.RecommendedJobModel
import com.yulys.jobsearch.importantFunctions.LogoutClass
import com.yulys.jobsearch.model.apiResponse.JobData
import com.yulys.jobsearch.utils.SessionManager
import com.yulys.jobsearch.viewModels.SearchViewModel
import dagger.hilt.android.AndroidEntryPoint

private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

@AndroidEntryPoint
class HomeFragment : Fragment(), OnClickListener {
    private lateinit var binding: FragmentHomeBinding
    private var param1: String? = null
    private var param2: String? = null
    private val viewModel: SearchViewModel by viewModels()
    private lateinit var searchJobList: MutableList<JobData>
    private val sessionManager by lazy { SessionManager(requireContext()) }
    private lateinit var recommendedList: ArrayList<RecommendedJobModel>
    private lateinit var recentJobList: ArrayList<RecommendedJobModel>
    private lateinit var jobTypeList: ArrayList<JobTypeModel>
    private val adapter by lazy { SearchJobAdapter() }
    private val recentJobAdapter by lazy { SearchJobAdapter() }
    private lateinit var jobTypeAdapter: JobTypeAdapter

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment HomeFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            HomeFragment().apply {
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
//        return inflater.inflate(R.layout.fragment_home, container, false)

        binding = FragmentHomeBinding.inflate(inflater, container, false)
        val view = binding.root

        init()
        initViewModel()
        setOnCLick()
        return view
    }

    override fun onDestroyView() {
        super.onDestroyView()
        removeViewModelListeners()
    }

    private fun init(){
        binding.toolbar.homeTitle.text = sessionManager.pref?.let {
            it.getString(SessionManager.firstNameKey, "") + " "+ it.getString(SessionManager.lastNameKey, "")
        }

        searchJobList = mutableListOf()
        binding.recommendationRecycler.layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
//        recommendedList = getDumyList()

        binding.recommendationRecycler.adapter = adapter
//        adapter.submitList(recommendedList)
//        adapter.jobItemListener = object : JobItemListener{
//            override fun onUpdate(position: Int, model: RecommendedJobModel) {
//                recommendedList[position].apply {
//                    this.bookMark = !model.bookMark!!
//                }
//                mapRecommendedListAndSubmit()
//            }
//        }

        binding.recentJobTypeRecycler.layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
        jobTypeList = getTypeDumyList()
        jobTypeAdapter = JobTypeAdapter(jobTypeList)
        binding.recentJobTypeRecycler.adapter = jobTypeAdapter
        jobTypeAdapter.itemListener = object : JobTypeAdapter.ItemClickListener{
            override fun onClick(position: Int, jobTypeModel: JobTypeModel) {
                jobTypeList.filter { it.isSelected }.forEach{it.isSelected = false}
                jobTypeList[position].apply {
                    this.id = jobTypeModel.id
                    this.name = jobTypeModel.name
                    this.isSelected = true
                }
                jobTypeAdapter.updateList(jobTypeList)
            }
        }

        binding.recentJobsRecycler.layoutManager = LinearLayoutManager(context)
//        recentJobList = getDumyList()
        binding.recentJobsRecycler.adapter = recentJobAdapter
//        recentJobAdapter.submitList(recentJobList)
//        recentJobAdapter.jobItemListener = object : JobItemListener{
//            override fun onUpdate(position: Int, model: RecommendedJobModel) {
//                recentJobList[position].apply {
//                    this.bookMark = !model.bookMark!!
//                }
//                mapRecentListAndSubmit()
//            }
//        }

    }

    /**
     * function to call search api
     * */
    private fun callSearchApi(){
        val paramsMap: MutableMap<String, Any> = HashMap()
        paramsMap["q[job_title_or_skills_title_or_state_or_industry_title_or_job_company_cont]"] = ""
        paramsMap["q[city_or_workplace_type_cont]"] = "on site"
        paramsMap["job_type"] = 0
        paramsMap["page"] = 1
        val queryMap = paramsMap.mapValues { entry ->
            entry.value.toString()
        }
        viewModel.search(sessionManager.getValue(SessionManager.tokenKey), queryMap)
    }

    /**
     * function to initialize view model listeners
     * */
    private fun initViewModel(){
        viewModel.searchResponse.observe(viewLifecycleOwner) {
            if (it.status == 200){
                if (it.data.size > 0) {
                    searchJobList.clear()
                    searchJobList.addAll(it.data)
                }
                submitList()
            }else {
                Toast.makeText(requireContext(), it.message, Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) {
            Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
        }

        viewModel.loading.observe(viewLifecycleOwner) {
            if (it) {
                binding.progressBar.visibility = View.VISIBLE
            } else {
                binding.progressBar.visibility = View.GONE
            }
        }

        callSearchApi()
    }

    /**
     * function to remove view model callback listeners
     * */
    private fun removeViewModelListeners(){
        viewModel.searchResponse.removeObservers(viewLifecycleOwner)
        viewModel.errorMessage.removeObservers(viewLifecycleOwner)
        viewModel.loading.removeObservers(viewLifecycleOwner)
    }

    private fun submitList(){
        val list = searchJobList.map { it.copy() }
        adapter.submitList(list)
        recentJobAdapter.submitList(list)
    }

//    fun mapRecommendedListAndSubmit(){
//        val list3 = recommendedList.map {
//            RecommendedJobModel().apply {
//                this.jobId = it.jobId
//                this.positionTitle = it.positionTitle
//                this.companyName = it.companyName
//                this.city = it.city
//                this.salary = it.salary
//                this.bookMark = it.bookMark
//            }
//        }
//        adapter.submitList(list3)
//    }
//
//    fun mapRecentListAndSubmit(){
//        val list3 = recentJobList.map {
//            RecommendedJobModel().apply {
//                this.jobId = it.jobId
//                this.positionTitle = it.positionTitle
//                this.companyName = it.companyName
//                this.city = it.city
//                this.salary = it.salary
//                this.bookMark = it.bookMark
//            }
//        }
//        recentJobAdapter.submitList(list3)
//    }

    private fun getTypeDumyList(): ArrayList<JobTypeModel>{
        val list = ArrayList<JobTypeModel>()
        for (u in 1 until 6){
            when(u){
                1 -> list.add(JobTypeModel(u, "All", true))
                2 -> list.add(JobTypeModel(u, "Trending", false))
                3 -> list.add(JobTypeModel(u, "Design", false))
                4 -> list.add(JobTypeModel(u, "Technology", false))
                5 -> list.add(JobTypeModel(u, "Finance", false))
            }
        }

        return list
    }

//    private fun getDumyList(): ArrayList<RecommendedJobModel>{
//        val list = ArrayList<RecommendedJobModel>()
//        val model = RecommendedJobModel().apply {
//            this.jobId = 1
//            this.positionTitle = "Android Developer"
//            this.companyName = "Google LLC"
//            this.city = "California, United States"
//            this.salary = "$10,000 - $15000 / month"
//            this.bookMark = false
//        }
//        list.add(model)
//
//        val model2 = RecommendedJobModel().apply {
//            this.jobId = 2
//            this.positionTitle = "Dot Net Developer"
//            this.companyName = "Google LLC"
//            this.city = "California, United States"
//            this.salary = "$10,000 - $15000 / month"
//            this.bookMark = false
//        }
//        list.add(model2)
//
//        val model3 = RecommendedJobModel().apply {
//            this.jobId = 3
//            this.positionTitle = "Python Developer"
//            this.companyName = "Google LLC"
//            this.city = "California, United States"
//            this.salary = "$10,000 - $15000 / month"
//            this.bookMark = false
//        }
//        list.add(model3)
//
//        return list
//    }

    private fun setOnCLick(){
        binding.toolbar.burgerMenuBtn.setOnClickListener(this)
        binding.toolbar.bellBtn.setOnClickListener(this)
        binding.searchLay.setOnClickListener(this)
        binding.recentJobsSeeAll.setOnClickListener(this)
    }

    override fun onClick(p0: View?) {
        when(p0?.id){
            R.id.burgerMenuBtn -> {
                val frags = LogoutClass(sessionManager.getValue(SessionManager.tokenKey), object : StatusListener{
                    override fun onStatus(status: String) {
                        if (status == "You are logged out."){
                            sessionManager.logoutUser()
                            sessionManager.logoutGoogle()
                            val i = Intent(context, LoginOption::class.java)
                            i.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                            i.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                            context!!.startActivity(i)
                        }
                    }
                })
                frags.show(childFragmentManager, "LogoutDialog")
            }
            R.id.bellBtn -> {
                val intent = Intent(requireContext(), NotificationScreen::class.java)
                startActivity(intent)
            }
            R.id.recentJobsSeeAll -> {
                val intent = Intent(requireContext(), RecentJobs::class.java)
                startActivity(intent)
            }
            R.id.searchLay -> {
                val intent = Intent(requireContext(), SearchJob::class.java)
                startActivity(intent)
            }
        }
    }
}