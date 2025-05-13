package com.yulys.jobsearch.fragments

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.View.OnClickListener
import android.view.ViewGroup
import android.widget.AbsListView
import android.widget.PopupMenu
import android.widget.Toast
import androidx.activity.result.ActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity.RESULT_OK
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallException
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallErrorCode
import com.google.android.play.core.install.model.UpdateAvailability
import com.yulys.jobsearch.BuildConfig
import com.yulys.jobsearch.R
import com.yulys.jobsearch.activities.CardActivity
import com.yulys.jobsearch.activities.JobApplicants
import com.yulys.jobsearch.activities.MatchingProfiles
import com.yulys.jobsearch.activities.Meeting
import com.yulys.jobsearch.activities.PaymentHistoryActivity
import com.yulys.jobsearch.activities.PostJob
import com.yulys.jobsearch.adapters.PostedJobsAdapter
import com.yulys.jobsearch.databinding.FragmentPostedJobsBinding
import com.yulys.jobsearch.importantFunctions.DeletePostedJob
import com.yulys.jobsearch.importantFunctions.LoadingDialog
import com.yulys.jobsearch.importantFunctions.LogoutClass
import com.yulys.jobsearch.interfaces.JobItemListener
import com.yulys.jobsearch.interfaces.StatusListener
import com.yulys.jobsearch.model.apiResponse.JobData
import com.yulys.jobsearch.utils.Constants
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
class PostedJobs : Fragment(), OnClickListener {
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
    private lateinit var layoutManager: LinearLayoutManager
    private var isScrolling = false
    private var currentPage = 1
    private var lastPage = 1
    private var editPosition = 0

    private lateinit var activityResultLauncher: ActivityResultLauncher<IntentSenderRequest>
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
//        fun newInstance(param1: String, param2: String) =
//            PostedJobs().apply {
//                arguments = Bundle().apply {
//                    putString(ARG_PARAM1, param1)
//                    putString(ARG_PARAM2, param2)
//                }
//            }



        fun newInstance(param1: String, param2: String): PostedJobs {
            return PostedJobs().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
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
////                Toast.makeText(requireContext(),"Employer Update flow failed! Result code: ${result.resultCode}", Toast.LENGTH_SHORT).show()
//                // If the update is canceled or fails, you can request to start the update again.
//            }
//        }
    }
    override fun onResume() {
        super.onResume()
        // 🔹 Add this line to check for updates
        checkForUpdates()
    }

    private fun checkForUpdates() {

        val appUpdateManager = AppUpdateManagerFactory.create(requireContext())
        val appUpdateInfoTask = appUpdateManager.appUpdateInfo
        appUpdateInfoTask.addOnSuccessListener { appUpdateInfo ->
            if (appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE
                && appUpdateInfo.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)
            ) {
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
//                Toast.makeText(requireContext(), "Employer Update not available or not allowed", Toast.LENGTH_SHORT).show()
            }
        }.addOnFailureListener { exception ->
//            Toast.makeText(requireContext(), "Employer Failed to check for updates: ${exception.message}", Toast.LENGTH_SHORT).show()
            if (exception is InstallException && exception.errorCode == InstallErrorCode.ERROR_APP_NOT_OWNED) {
                Log.e("AppUpdate", "App is not installed from Play Store. Skipping update check.",  exception)
            } else {
                Log.e("AppUpdate", "Failed to check for updates", exception)
            }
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
        setOnClick()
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
        binding.toolbar.rightMostBtn.visibility = View.VISIBLE
        binding.toolbar.rightMostBtn.setImageResource(R.drawable.burger_menu_icon)

        postedJobList = mutableListOf()
        layoutManager = LinearLayoutManager(requireContext())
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
                    JobItemClickType.Matching -> {
                        val intent = Intent(requireContext(), MatchingProfiles::class.java)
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

    private fun setOnClick(){
        binding.toolbar.rightMostBtn.setOnClickListener(this)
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

    override fun onStart() {
        super.onStart()
        postedViewModel.postedJobs(sessionManager.getValue(SessionManager.tokenKey), 1)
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

        postedViewModel.loading.observe(viewLifecycleOwner) { isLoading ->
//            if (it) {
//                if (!loadingDialog.isAdded()) {
//                    loadingDialog.show(childFragmentManager, "LoadingDialogPostedJob")
//                }
//            } else if (loadingDialog.isAdded()){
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

    override fun onClick(p0: View?) {
        when(p0?.id){
            R.id.rightMostBtn -> {
                val popupMenu = PopupMenu(requireContext(), binding.toolbar.rightMostBtn)
                popupMenu.menu.add(0, 1, 1, "Blog")
                popupMenu.menu.add(4, 5, 5, "Add Card")
                popupMenu.menu.add(3, 4, 4, "Payment History")
                popupMenu.menu.add(1, 2, 2, "Contact Us")
                popupMenu.menu.add(2, 3, 3, "Meetings")
                popupMenu.menu.add(5, 6, 6, "Logout")
                popupMenu.setOnMenuItemClickListener {
                    when(it.title){
                        "Add Card" -> {
                            val intent = Intent(requireContext(), CardActivity::class.java)
                            startActivity(intent)
                        }
                        "Payment History" -> {
                            val intent = Intent(requireContext(), PaymentHistoryActivity::class.java)
                            startActivity(intent)
                        }
                        "Blog", "Contact Us" -> {
                            val intent = Intent(Intent.ACTION_VIEW)
                            val url = if (it.title == "Blog") Constants.blogUrl else Constants.contactUsUrl
                            intent.data = Uri.parse(url)
                            intent.setPackage("com.android.chrome") // Explicitly set Chrome package
                            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
//                            if (intent.resolveActivity(requireContext().packageManager) != null) {
//                                startActivity(intent)
//                            } else {
//                                // If Chrome is not installed, open the link in the default browser
//                                intent.setPackage(null)
//                                startActivity(intent)
//                            }
                            try {
                                if (intent.resolveActivity(requireContext().packageManager) != null) {
                                    startActivity(intent)
                                } else {
                                    // If Chrome is not installed, open the link in the default browser
                                    intent.setPackage(null)
                                    startActivity(intent)
                                }
                            }catch (e: SecurityException) {
                                Toast.makeText(requireContext(), "Permission denied to open the link", Toast.LENGTH_SHORT).show()
                            } catch (e: IllegalArgumentException) {
                                Toast.makeText(requireContext(), "Invalid URL", Toast.LENGTH_SHORT).show()
                            } catch (e: Exception) {
                                Toast.makeText(requireContext(), "Unable to open link", Toast.LENGTH_SHORT).show()
                            }
                        }
                        "Meetings" -> {
                            val intent = Intent(requireContext(), Meeting::class.java)
                            startActivity(intent)
                        }
                        "Logout" -> {
                            val frags = LogoutClass(sessionManager.getValue(SessionManager.tokenKey), object : StatusListener {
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
        }
    }
}