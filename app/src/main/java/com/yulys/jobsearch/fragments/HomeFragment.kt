package com.yulys.jobsearch.fragments

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.View.OnClickListener
import android.view.ViewGroup
import android.widget.PopupMenu
import android.widget.Toast
import androidx.activity.result.ActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity.RESULT_OK
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentTransaction
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallException
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallErrorCode
import com.google.android.play.core.install.model.UpdateAvailability
import com.yulys.jobsearch.BuildConfig
import com.yulys.jobsearch.R
import com.yulys.jobsearch.activities.*
import com.yulys.jobsearch.activities.resume.BuildResume
import com.yulys.jobsearch.adapters.JobTypeAdapter
import com.yulys.jobsearch.adapters.SearchJobAdapter
import com.yulys.jobsearch.databinding.FragmentHomeBinding
import com.yulys.jobsearch.activities.ProfileCompletionGuide
import com.yulys.jobsearch.importantFunctions.BookMarkClass
import com.yulys.jobsearch.importantFunctions.LoadingDialog
import com.yulys.jobsearch.interfaces.JobItemListener
import com.yulys.jobsearch.interfaces.StatusListener
import com.yulys.jobsearch.model.JobTypeModel
import com.yulys.jobsearch.model.RecommendedJobModel
import com.yulys.jobsearch.importantFunctions.LogoutClass
import com.yulys.jobsearch.model.apiResponse.JobData
import com.yulys.jobsearch.utils.Constants
import com.yulys.jobsearch.utils.JobItemClickType
import com.yulys.jobsearch.utils.SessionManager
import com.yulys.jobsearch.viewModels.SearchViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

@AndroidEntryPoint
class HomeFragment : Fragment(), OnClickListener {
    private lateinit var binding: FragmentHomeBinding
    private var param1: String? = null
    private var param2: String? = null
    private val viewModel: SearchViewModel by viewModels()
    private lateinit var searchJobList: MutableList<JobData>
    @Inject
    lateinit var sessionManager: SessionManager
    @Inject
    lateinit var loadingDialog: LoadingDialog
    private lateinit var recommendedList: ArrayList<RecommendedJobModel>
    private lateinit var recentJobList: ArrayList<RecommendedJobModel>
    private lateinit var jobTypeList: ArrayList<JobTypeModel>
    private val adapter by lazy { SearchJobAdapter() }
    private val recentJobAdapter by lazy { SearchJobAdapter() }
    private lateinit var jobTypeAdapter: JobTypeAdapter
    private var workPlaceType = ""
    private lateinit var activityResultLauncher: ActivityResultLauncher<IntentSenderRequest>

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
//        fun newInstance(param1: String, param2: String) =
//            HomeFragment().apply {
//                arguments = Bundle().apply {
//                    putString(ARG_PARAM1, param1)
//                    putString(ARG_PARAM2, param2)
//                }
//            }

        fun newInstance(param1: String, param2: String):HomeFragment {
            return HomeFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
        }
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        // Move registration here
        activityResultLauncher = registerForActivityResult(
            ActivityResultContracts.StartIntentSenderForResult()
        ) { result: ActivityResult ->
            if (result.resultCode != RESULT_OK) {
                Log.e("AppUpdate", "Home Update flow failed! Result code: ${result.resultCode}")
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
//        activityResultLauncher = registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result: ActivityResult ->
//            // handle callback
//            if (result.resultCode != RESULT_OK) {
////                Toast.makeText(requireContext(),"Home Update flow failed! Result code: ${result.resultCode}", Toast.LENGTH_SHORT).show()
//                // If the update is canceled or fails, you can request to start the update again.
//            }
//        }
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

    override fun onResume() {
        super.onResume()
        // 🔹 Add this line to check for updates
        checkForUpdates()
        callSearchApi()
    }

    private fun checkForUpdates() {
//        if (BuildConfig.DEBUG) {
//            Log.d("AppUpdate", "Debug build detected. Skipping update check.")
//            return
//        }
        val appUpdateManager = AppUpdateManagerFactory.create(requireContext())
//        Toast.makeText(requireContext(), "Employer Update info 1.....", Toast.LENGTH_SHORT).show()

        // Returns an intent object that you use to check for an update.
        val appUpdateInfoTask = appUpdateManager.appUpdateInfo
        appUpdateInfoTask.addOnSuccessListener { appUpdateInfo ->
//            Toast.makeText(requireContext(), "Home Update info 2.....", Toast.LENGTH_SHORT).show()
            Log.d(tag, "Update availability: ${appUpdateInfo.updateAvailability()}")
            Log.d(tag, "Is immediate update allowed: ${appUpdateInfo.isUpdateTypeAllowed(
                AppUpdateType.IMMEDIATE)}")

            if (appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE
                && appUpdateInfo.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)
            ) {
//                Toast.makeText(requireContext(), "Home Update condition 3.....", Toast.LENGTH_SHORT).show()
                // Request the update.
                try {
                    appUpdateManager.startUpdateFlowForResult(
                        appUpdateInfo,
                        activityResultLauncher,
                        AppUpdateOptions.newBuilder(AppUpdateType.IMMEDIATE).build()
                    )
                } catch (e: Exception) {
                    Log.e("AppUpdate", "Update check failed: "+ e.message);
                }

            } else {
//                Toast.makeText(requireContext(), "Home Update not available or not allowed", Toast.LENGTH_SHORT).show()
            }
        }.addOnFailureListener { exception ->
//            Toast.makeText(requireContext(), "Home Failed to check for updates: ${exception.message}", Toast.LENGTH_SHORT).show()
//            Log.e(tag, "Failed to check for updates", exception)
            if (exception is InstallException && exception.errorCode == InstallErrorCode.ERROR_APP_NOT_OWNED) {
                Log.e("AppUpdate", "App is not installed from Play Store. Skipping update check.",  exception)
            } else {
                Log.e("AppUpdate", "Failed to check for updates", exception)
            }
        }

    }



    override fun onDestroyView() {
        super.onDestroyView()
        removeViewModelListeners()
    }

    private fun init(){
        binding.toolbar.homeTitle.text = sessionManager.pref?.let {
            it.getString(SessionManager.firstNameKey, "")
        }

        binding.toolbar.applicantPic.visibility = View.VISIBLE
        if (sessionManager.getValue(SessionManager.imageKey) != "") {
            sessionManager.getValue(SessionManager.imageKey).let {
                Glide.with(requireContext())
                    .load(it)
                    .placeholder(R.drawable.profile)
                    .into(binding.toolbar.applicantPic)
            }
        }

        searchJobList = mutableListOf()
        binding.recommendationRecycler.layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)

        binding.recommendationRecycler.adapter = adapter
        adapter.jobItemListener = object : JobItemListener {
            override fun onItemClick(position: Int, model: JobData, type: JobItemClickType) {
                when(type){
                    JobItemClickType.BookMark ->{
                        val frags = BookMarkClass(sessionManager.getValue(SessionManager.tokenKey),
                            model.slug.toString(),
                            false,
                            object : StatusListener{
                                override fun onStatus(status: Pair<String, String>) {
                                    if (status.first == "200"){
                                        Toast.makeText(requireContext(), "${status.second}", Toast.LENGTH_SHORT).show()
                                    }else {
                                        Toast.makeText(requireContext(), "${status.second}", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            })
                        frags.show(childFragmentManager, "BookMark")
                    }
                    JobItemClickType.ItemClick ->{
                        val intent = Intent(requireContext(), JobDetail::class.java)
                        intent.putExtra("jobData", searchJobList[position])
                        startActivity(intent)
                    }
                    else ->{}
                }
            }
        }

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

                when(jobTypeList[position].name){
                    "All" -> workPlaceType = ""
                    "On Site" -> workPlaceType = "on site"
                    "Remote" -> workPlaceType = "remote"
                    "Hybrid" -> workPlaceType = "hybrid"
                }
                jobTypeAdapter.updateList(jobTypeList)
                callSearchApi()
            }
        }

        binding.recentJobsRecycler.layoutManager = LinearLayoutManager(context)
        binding.recentJobsRecycler.adapter = recentJobAdapter
        recentJobAdapter.jobItemListener = object : JobItemListener {
            override fun onItemClick(position: Int, model: JobData, type: JobItemClickType) {
                when(type){
                    JobItemClickType.BookMark ->{
                        val frags = BookMarkClass(sessionManager.getValue(SessionManager.tokenKey),
                            model.slug.toString(),
                            false,
                            object : StatusListener{
                                override fun onStatus(status: Pair<String, String>) {
                                    if (status.first == "200"){
                                        Toast.makeText(requireContext(), "${status.second}", Toast.LENGTH_SHORT).show()
                                    }else {
                                        Toast.makeText(requireContext(), "${status.second}", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            })
                        frags.show(childFragmentManager, "BookMark")
                    }
                    JobItemClickType.ItemClick ->{
                        val intent = Intent(requireContext(), JobDetail::class.java)
                        intent.putExtra("jobData", searchJobList[position])
                        startActivity(intent)
                    }
                    else ->{}
                }
            }
        }

    }

    /**
     * function to call search api
     * */
    private fun callSearchApi(){
        val paramsMap: MutableMap<String, Any> = HashMap()
        paramsMap["q[job_title_or_skills_title_or_state_or_industry_title_or_job_company_cont]"] = ""
        paramsMap["q[city_or_workplace_type_cont]"] = workPlaceType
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
                searchJobList.clear()
                if (it.data.size > 0) {
                    if (binding.recentJobsRecycler.visibility == View.GONE)
                        binding.recentJobsRecycler.visibility = View.VISIBLE

                    binding.NoDataFoundLay.visibility = View.GONE
                    searchJobList.addAll(it.data)
                    binding.itemFoundText.text = "${searchJobList.size} Found"
                }else {
                    binding.recentJobsRecycler.visibility = View.GONE
                    binding.NoDataFoundLay.visibility = View.VISIBLE
                    binding.itemFoundText.text = "${searchJobList.size} Found"
                }
                submitList()
            }else {
                Toast.makeText(requireContext(), it.message, Toast.LENGTH_SHORT).show()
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

    private fun getTypeDumyList(): ArrayList<JobTypeModel>{
        val list = ArrayList<JobTypeModel>()
        for (u in 1 until 5){
            when(u){
                1 -> list.add(JobTypeModel(u, "All", true))
                2 -> list.add(JobTypeModel(u, "On Site", false))
                3 -> list.add(JobTypeModel(u, "Remote", false))
                4 -> list.add(JobTypeModel(u, "Hybrid", false))
            }
        }

        return list
    }

    private fun setOnCLick(){
        binding.toolbar.burgerMenuBtn.setOnClickListener(this)
        binding.toolbar.bellBtn.setOnClickListener(this)
        binding.searchLay.setOnClickListener(this)
        binding.recentJobsSeeAll.setOnClickListener(this)
        binding.recommendationSeeAll.setOnClickListener(this)
        binding.homeIntroPic.setOnClickListener(this)
        binding.toolbar.applicantPic.setOnClickListener(this)
    }

    override fun onClick(p0: View?) {
        when(p0?.id){
            R.id.burgerMenuBtn -> {
                val popupMenu = PopupMenu(requireContext(), binding.toolbar.burgerMenuBtn)
                popupMenu.menu.add(0, 1, 1, "Build Resume")
                popupMenu.menu.add(1, 2, 2, "Blog")
                popupMenu.menu.add(2, 3, 3, "Profile Completion Guide")
                popupMenu.menu.add(3, 4, 4, "Contact Us")
                popupMenu.menu.add(4, 5, 5, "Saved Jobs")
                popupMenu.menu.add(5, 6, 6, "Meetings")
                popupMenu.menu.add(6, 7, 7, "Logout")
                popupMenu.setOnMenuItemClickListener {
                    when(it.title){
                        "Build Resume" -> {
                            val intent = Intent(requireContext(), BuildResume::class.java)
                            startActivity(intent)
                        }
                        "Meetings" -> {
                            val intent = Intent(requireContext(), Meeting::class.java)
                            startActivity(intent)
                        }
                        "Blog", "Contact Us" -> {
                            val intent = Intent(Intent.ACTION_VIEW)
                            val url = if (it.title == "Blog") Constants.blogUrl else Constants.contactUsUrl
                            intent.data = Uri.parse(url)
                            intent.setPackage("com.android.chrome") // Explicitly set Chrome package
                            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                            try {
                                if (intent.resolveActivity(requireContext().packageManager) != null) {
                                    startActivity(intent)
                                }
                                else {
                                    // If Chrome is not installed, open the link in the default browser
                                    intent.setPackage(null)
                                    startActivity(intent)
                                }
                            }catch (e: SecurityException) {
                                    Toast.makeText(context, "Permission denied to open the link", Toast.LENGTH_SHORT).show()
                            } catch (e: IllegalArgumentException) {
                                    Toast.makeText(context, "Invalid URL", Toast.LENGTH_SHORT).show()
                            } catch (e: Exception) {
                                    Toast.makeText(context, "Unable to open link", Toast.LENGTH_SHORT).show()
                            }
                        }
                        "Profile Completion Guide" -> {
//                            val intent = Intent(requireContext(), ProfileCompletionGuide::class.java)
//                            startActivity(intent)|
                            val bottomSheetFragment = BottomSheetFragment()
                            val bundle = Bundle()
                            bundle.putString("action", "check")
                            bottomSheetFragment.arguments = bundle
                            bottomSheetFragment.show(childFragmentManager, bottomSheetFragment.tag)
                        }
                        "Saved Jobs" -> {
                            val intent = Intent(requireContext(), SavedJob::class.java)
                            startActivity(intent)
                        }
                        "Logout" -> {
                            val frags = LogoutClass(sessionManager.getValue(SessionManager.tokenKey), object : StatusListener{
                                override fun onStatus(status: Pair<String, String>) {
                                    if (status.first == "200" && status.second == "You are logged out."){
                                        sessionManager.logoutUser()
                                        sessionManager.logoutGoogle()
                                    }else {
                                        Toast.makeText(context, status.second, Toast.LENGTH_SHORT).show()
                                    }
                                }
                            })
                            frags.show(childFragmentManager, "LogoutDialog")
                        }
                    }
                    true
                }
                popupMenu.show()
            }
            R.id.homeIntroPic -> {
//                val intent = Intent(Intent.ACTION_VIEW)
//                intent.data = Uri.parse(Constants.blogUrl)
//                intent.setPackage("com.android.chrome") // Explicitly set Chrome package
//                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
//                if (intent.resolveActivity(requireContext().packageManager) != null) {
//                    startActivity(intent)
//                } else {
//                    // If Chrome is not installed, open the link in the default browser
//                    intent.setPackage(null)
//                    startActivity(intent)
//                }

                val intent = Intent(Intent.ACTION_VIEW)
                intent.data = Uri.parse(Constants.blogUrl)
                intent.setPackage("com.android.chrome") // Explicitly set Chrome package
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                try {
                    if (intent.resolveActivity(requireContext().packageManager) != null) {
                        startActivity(intent)
                    } else {
                        // If Chrome is not installed, open the link in the default browser
                        intent.setPackage(null)
                        startActivity(intent)
                    }
                }catch (e: SecurityException) {
                    Toast.makeText(context, "Permission denied to open the link", Toast.LENGTH_SHORT).show()
                } catch (e: IllegalArgumentException) {
                    Toast.makeText(context, "Invalid URL", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    Toast.makeText(context, "Unable to open link", Toast.LENGTH_SHORT).show()
                }
            }
            R.id.bellBtn -> {
                val intent = Intent(requireContext(), NotificationScreen::class.java)
                startActivity(intent)
            }
            R.id.recentJobsSeeAll -> {
                val intent = Intent(requireContext(), RecentJobs::class.java)
                intent.putExtra("title", resources.getString(R.string.recentJobs))
                startActivity(intent)
            }
            R.id.recommendationSeeAll -> {
                val intent = Intent(requireContext(), RecentJobs::class.java)
                intent.putExtra("title", resources.getString(R.string.recommendation))
                startActivity(intent)
            }
            R.id.searchLay -> {
                val intent = Intent(requireContext(), SearchJob::class.java)
                startActivity(intent)
            }
            R.id.applicantPic ->{
                val intent = Intent(requireContext(), FullSizeImage::class.java)
                if (sessionManager.getValue(SessionManager.imageKey) != "") {
                    sessionManager.getValue(SessionManager.imageKey).let {
                        intent.putExtra("imageUri",
                            Uri.parse(it))
                    }
                }else{
                    intent.putExtra("imageUri", Uri.parse("android.resource://${requireContext().packageName}/${R.drawable.profile}"))
                }
                startActivity(intent)
            }
        }
    }
}