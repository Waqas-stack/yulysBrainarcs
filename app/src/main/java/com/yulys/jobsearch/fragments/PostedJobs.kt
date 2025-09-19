package com.yulys.jobsearch.fragments

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.View.OnClickListener
import android.view.ViewGroup
import android.widget.AbsListView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.PopupMenu
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.ActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity.RESULT_OK
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.DateValidatorPointForward
import com.google.android.material.datepicker.MaterialDatePicker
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
import com.yulys.jobsearch.activities.StripeActivity
import com.yulys.jobsearch.adapters.CardAdapter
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
import com.yulys.jobsearch.viewModels.BoostJobViewModel
import com.yulys.jobsearch.viewModels.CardViewModel
import com.yulys.jobsearch.viewModels.PostJobViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.util.Calendar
import java.util.Date
import java.time.temporal.ChronoUnit
import java.util.Locale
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
    private var job_type = "free"
    private lateinit var activityResultLauncher: ActivityResultLauncher<IntentSenderRequest>


    private val carModel: CardViewModel by viewModels()
    private val boostModel: BoostJobViewModel by viewModels()
    private var token: String =""
    val cardList = mutableListOf("Select Card")
    val cardIdMap = mutableMapOf<String, Int>()
    private var isCardLoaded = false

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


    }

   override fun onResume() {
        super.onResume()
        // 🔹 Add this line to check for updates
        checkForUpdates()
       val sessionManager = SessionManager(requireContext())
       val tokenresume = sessionManager.getValue(SessionManager.tokenKey)
       cardList.clear()
       cardIdMap.clear()
       carModel.getCardForSelect(tokenresume)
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
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                requireActivity().finishAffinity() // 🔒 Properly closes the app
            }
        })

        initViewModel()


    }

    override fun onDestroyView() {
        super.onDestroyView()
        removeViewModelListeners()
    }

    private fun init(){
        val sessionManager = SessionManager(requireContext())
        token = sessionManager.getValue(SessionManager.tokenKey)
        cardList.clear()
        cardIdMap.clear()
        carModel.getCardForSelect(token)
        carModel.card.observe(viewLifecycleOwner, Observer { response ->
            response?.let {
                cardList.clear()
                val uniqueLabels = mutableSetOf<String>()
                uniqueLabels.add("Select Card")
                it.data.forEach { card ->
                    var cardLabel = ""
                    if (card.cardType=="paypal"){
                        if(card.paypalType=="" || card.paypalType==null){
//                            cardLabel = "${card.last4} (${card.cardType?.replaceFirstChar { it.uppercase() }})"
                            cardLabel = "${card.last4} (Paypal)"

//                            cardLabel = "Paypal"
                        }
                        else{
//                            cardLabel = "**** ${card.last4}  (${card.paypalType?.replaceFirstChar { it.uppercase() }} - ${card.cardType?.replaceFirstChar { it.uppercase() }})"
                            cardLabel = "${card.last4} (Paypal)"
//                            cardLabel = "Paypal"
                        }
                    }else{
                        cardLabel = "**** ${card.last4}  (${card.cardType?.replaceFirstChar { it.uppercase() }})"
                    }
                    if (!cardIdMap.containsKey(cardLabel)) {
                        uniqueLabels.add(cardLabel)
                        cardIdMap[cardLabel] = card.id ?: 0
                    }
                    uniqueLabels.add(cardLabel)
                    isCardLoaded = true
                }

                cardList.clear()
                cardList.addAll(uniqueLabels)
            }
            showLoader(false)
        })

        postedJobsAdapter.onBoostClick = { jobData ->
            if (isCardLoaded) {
                showBoostDialog(jobData)
            } else {
                Toast.makeText(requireContext(), "Loading cards, please wait...", Toast.LENGTH_SHORT).show()
            }
        }

        postedJobsAdapter.onBoostRedirectClick = { jobData ->
            val intent = Intent(requireContext(), StripeActivity::class.java)
            intent.putExtra("job_id", jobData?.id)
            startActivity(intent)
        }

        postedJobsAdapter.onStatusBoostClick = { jobData, BoostStatus ->

            val boost = jobData.id ?: 0

            // Confirmation Dialog
            val message = TextView(requireContext()).apply {
                if(BoostStatus.name=="badge"){
                    text = "Adding a hiring badge will cost $1 per day. Do you want to proceed?"
                }
                else if(BoostStatus.name=="close" && jobData?.closeConfirmation== true){
                    text = "Closing this job now will still charge for 2 full days of boosting. Do you want to proceed?"
                }
                else{
                    text = "Do you want to ${BoostStatus.name?.replaceFirstChar { it.uppercaseChar() }} Boost?"
                }
                gravity = Gravity.START  // Ensure text is aligned to the left inside the TextView
                textAlignment = View.TEXT_ALIGNMENT_VIEW_START
                setPadding(40, 70, 70, 40)
                textSize = 16f
            }
            AlertDialog.Builder(requireContext())
                .setTitle("Confirmation")
                .setView(message)
                .setPositiveButton("Yes") { _, _ ->
                    // Call the function only after confirmation
                    showLoader(true)
                    boostModel.boostJobStatus(token, BoostStatus.name, boost)
                }
                .setNegativeButton("No", null)
                .show()

        }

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
                        AlertDialog.Builder(requireContext())
                            .setTitle("Confirmation")
                            .setMessage("Do you want to Delete this Job?")
                            .setPositiveButton("Yes") { _, _ ->
                                // Call the function only after confirmation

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
                        .setNegativeButton("No", null)
                        .show()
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
                            showLoader(true)
                            postedViewModel.postedJobs(sessionManager.getValue(SessionManager.tokenKey), currentPage, job_type)
                        }
                    }
                }
            }
        })
    }

    private fun setOnClick(){
        highlightSelectedTab()
        binding.toolbar.rightMostBtn.setOnClickListener(this)
        binding.freeTab.setOnClickListener(this)
        binding.boostTab.setOnClickListener(this)
        binding.closTab.setOnClickListener(this)
        binding.expireTab.setOnClickListener(this)
        binding.inreview.setOnClickListener(this)
    }

    /**
     * function to set Listener for swipe to refresh
     * */
    private fun pullToRefresh() {
        binding.swipeRefresh.setOnRefreshListener {
            binding.swipeRefresh.isRefreshing = false
            currentPage = 1
            showLoader(true)
            postedViewModel.postedJobs(sessionManager.getValue(SessionManager.tokenKey), currentPage, job_type)
        }
    }

    override fun onStart() {
        super.onStart()
        showLoader(true)
        postedViewModel.postedJobs(sessionManager.getValue(SessionManager.tokenKey), 1, job_type)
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
                var messageShow = job_type
                if(job_type=="close" || job_type=="expire" ){
                    messageShow = messageShow + "d"
                }
                else if(job_type=="boost"){
                    messageShow = messageShow + "ed"
                }
                binding.noHeading.text = "No ${messageShow?.replaceFirstChar { it.uppercaseChar() }} Job Found!"
                binding.noSubHeading.visibility = View.GONE
                binding.postedJobRecycler.visibility = View.GONE
            }

            showLoader(false)

        }

        postedViewModel.errorMessage.observe(viewLifecycleOwner) {
            Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
            showLoader(false)
        }

        postedViewModel.loading.observe(viewLifecycleOwner) { isLoading ->
//            val tag = "LoadingDialog"
//            val fragment = childFragmentManager.findFragmentByTag(tag) as? LoadingDialog
//
//            try {
//                if (isLoading) {
//                    if (fragment == null || !fragment.isAdded) {
//                        if (!childFragmentManager.isStateSaved) {
//                            val loadingDialog = LoadingDialog()
//                            loadingDialog.show(childFragmentManager, tag)
//                        }
//                    }
//                } else {
//                    fragment?.let {
//                        if (it.isVisible && !childFragmentManager.isStateSaved) {
//                            it.dismissAllowingStateLoss()
//                        }
//                    }
//                }
//            } catch (e: Exception) {
//                // Handle exceptions to avoid crashes
//                e.printStackTrace()
//                // Optionally log the exception or show a u   ser-friendly message
//            }
        }
//        showLoader(true)
//        postedViewModel.postedJobs(sessionManager.getValue(SessionManager.tokenKey), currentPage, job_type)


//        boostModel.boostJobsResponse.observe(viewLifecycleOwner, Observer { response ->
//            Toast.makeText(requireContext(), "waqas ${response.message}", Toast.LENGTH_SHORT).show()
////            showLoader(true)
//            postedViewModel.postedJobs(sessionManager.getValue(SessionManager.tokenKey), 1, job_type)
//
//        })
        boostModel.boostJobsResponse.observe(viewLifecycleOwner) { response ->
            response?.let {
                Toast.makeText(requireContext(), "${it.message}", Toast.LENGTH_SHORT).show()

                // Clear LiveData so this message doesn’t show again after back-navigation
                boostModel.clearBoostResponse()

                postedViewModel.postedJobs(
                    sessionManager.getValue(SessionManager.tokenKey), 1, job_type
                )
            }
        }


//        boostModel.errorMessage.observe(viewLifecycleOwner, Observer { response ->
//            Toast.makeText(requireContext(), "${response}", Toast.LENGTH_SHORT).show()
//            showLoader(false)
//        })

        boostModel.errorMessage.observe(viewLifecycleOwner) { response ->
            response?.let {
                val toast = Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT)
                toast.show()
                boostModel.clearErrorMessage()
                Handler(Looper.getMainLooper()).postDelayed({
                    toast.cancel()
                }, 1000)

                showLoader(false)
            }
        }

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
                popupMenu.menu.add(1, 2, 2, "Meetings")
                popupMenu.menu.add(2, 3, 3, "Add Card")
                popupMenu.menu.add(3, 4, 4, "Payment History")
                popupMenu.menu.add(4, 5, 5, "Contact Us")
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
            R.id.freeTab ->{
                if (job_type != "free"){
                    job_type="free"
                    showLoader(true)
                    highlightSelectedTab()
                    postedViewModel.postedJobs(sessionManager.getValue(SessionManager.tokenKey), 1, job_type)
                }
            }
            R.id.boostTab ->{
                if (job_type != "boost"){
                    job_type="boost"
                    showLoader(true)
                    highlightSelectedTab()
                    postedViewModel.postedJobs(sessionManager.getValue(SessionManager.tokenKey), 1, job_type)
                }
            }
            R.id.closTab ->{
                if (job_type != "close"){
                    job_type="close"
                    showLoader(true)
                    highlightSelectedTab()
                    postedViewModel.postedJobs(sessionManager.getValue(SessionManager.tokenKey), 1, job_type)
                }
            }
            R.id.expireTab ->{
                if (job_type != "expire"){
                    job_type="expire"
                    showLoader(true)
                    highlightSelectedTab()
                    postedViewModel.postedJobs(sessionManager.getValue(SessionManager.tokenKey), 1, job_type)
                }
            }
            R.id.inreview ->{
                if (job_type != "review"){
                    job_type="review"
                    showLoader(true)
                    highlightSelectedTab()
                    postedViewModel.postedJobs(sessionManager.getValue(SessionManager.tokenKey), 1, job_type)
                }
            }
        }
    }

    private fun highlightSelectedTab() {
        val defaultBg = R.drawable.blue_dim_bg
        val defaultTextColor = ContextCompat.getColor(requireContext(), R.color.blue_btn)
        val activeBg = R.drawable.click_tab
        val activeTextColor = ContextCompat.getColor(requireContext(), R.color.white)

        val tabs = listOf(
            binding.inreview,
            binding.freeTab,
            binding.boostTab,
            binding.closTab,
            binding.expireTab
        )

        for (tab in tabs) {
            tab.setBackgroundResource(defaultBg)
            tab.setTextColor(defaultTextColor)
        }

        val selectedTab = when (job_type) {
            "boost" -> binding.boostTab
            "close" -> binding.closTab
            "expire" -> binding.expireTab
            "review" -> binding.inreview
            else -> binding.freeTab
        }
        selectedTab.setBackgroundResource(activeBg)
        selectedTab.setTextColor(activeTextColor)
    }


//    private fun showBoostDialog(jobData: JobData) {
//        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_boost_job, null)
//        val cardSpinner = dialogView.findViewById<Spinner>(R.id.select_card_spinner)
//        val dateRangeEditText = dialogView.findViewById<EditText>(R.id.boost_date_range)
//
//        // set Card select
//        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, cardList)
//        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
//        cardSpinner.adapter = adapter
//
//        // set calender
//        val calendar = Calendar.getInstance()
//        calendar.time = Date()
//        val constraintsBuilder = CalendarConstraints.Builder()
//            .setStart(calendar.timeInMillis) // Disallow past dates
//            .setValidator(DateValidatorPointForward.now()) // Allow only future dates
//
//        // Date Range Picker
//        val dateRangePicker = MaterialDatePicker.Builder.dateRangePicker()
//            .setTitleText("Start date - End date")
//            .setCalendarConstraints(constraintsBuilder.build())
//            .build()
//
//        dateRangeEditText.setOnClickListener {
//            dateRangePicker.show(parentFragmentManager, "date_range_picker")
//        }
//
//        dateRangePicker.addOnPositiveButtonClickListener { selection ->
//            val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
//            val startDate = formatter.format(Date(selection.first))
//            val endDate = formatter.format(Date(selection.second))
//            dateRangeEditText.setText("$startDate to $endDate")
//        }
//
//        // Show modal
//        AlertDialog.Builder(requireContext())
////            .setTitle("Boost Job: ${jobData.jobTitletrun}")
//            .setTitle("Boost Job")
//            .setView(dialogView)
//            .setPositiveButton("Boost Job") { _, _ ->
//                val selectedCard = cardSpinner.selectedItem.toString()
//                val dateRange = dateRangeEditText.text.toString()
//                if (selectedCard != "Select Card") {
////                    && dateRange.isNotBlank()
//                    val cardId = cardIdMap[selectedCard]?: 0
//                    val jobId = jobData.id?: 0
//                    showLoader(true)
//                    boostModel.boostJob(token, dateRange, cardId, jobId )
//                } else {
//                    Toast.makeText(requireContext(), "Please select Card", Toast.LENGTH_SHORT).show()
//                }
//            }
//            .setNegativeButton("Cancel", null)
//            .show()
//    }



    private fun showBoostDialog(jobData: JobData) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_boost_job, null)
        val cardSpinner = dialogView.findViewById<Spinner>(R.id.select_card_spinner)
        val dateRangeEditText = dialogView.findViewById<EditText>(R.id.boost_date_range)

        // set Card select
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, cardList)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        cardSpinner.adapter = adapter

        // set calendar constraints
        val calendar = Calendar.getInstance()
        calendar.time = Date()
        val constraintsBuilder = CalendarConstraints.Builder()
            .setStart(calendar.timeInMillis) // Disallow past dates
            .setValidator(DateValidatorPointForward.now()) // Allow only future dates

        // build date picker once
        val dateRangePicker = MaterialDatePicker.Builder.dateRangePicker()
            .setTitleText("Start date - End date")
            .setCalendarConstraints(constraintsBuilder.build())
            .build()

        // safe listener for date picker
        dateRangeEditText.setOnClickListener {
            try {
                if (isAdded && !parentFragmentManager.isStateSaved) {
                    if (parentFragmentManager.findFragmentByTag("date_range_picker") == null) {
                        dateRangePicker.show(parentFragmentManager, "date_range_picker")
                    }
                }
            } catch (e: Exception) {
                Log.e("BoostDialog", "Failed to show date picker: ${e.message}", e)
            }
        }

        // positive button selection
        dateRangePicker.addOnPositiveButtonClickListener { selection ->
            val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val startDate = formatter.format(Date(selection.first))
            val endDate = formatter.format(Date(selection.second))
            dateRangeEditText.setText("$startDate to $endDate")
        }

        // Show Boost Job dialog
        AlertDialog.Builder(requireContext())
            .setTitle("Boost Job")
            .setView(dialogView)
            .setPositiveButton("Boost Job") { _, _ ->
                val selectedCard = cardSpinner.selectedItem.toString()
                val dateRange = dateRangeEditText.text.toString()
                if (selectedCard != "Select Card") {
                    val cardId = cardIdMap[selectedCard] ?: 0
                    val jobId = jobData.id ?: 0
                    showLoader(true)
                    boostModel.boostJob(token, dateRange, cardId, jobId)
                } else {
                    Toast.makeText(requireContext(), "Please select Card", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }








    private fun showLoader(show: Boolean) {
        val tag = "LoadingDialog"
        val fragmentManager = childFragmentManager
        val existingFragment = fragmentManager.findFragmentByTag(tag) as? LoadingDialog
        try {
            if (show) {
                if (existingFragment == null || !existingFragment.isAdded) {
                    if (!fragmentManager.isStateSaved) {
//                        Toast.makeText(requireContext(), "show .", Toast.LENGTH_SHORT).show()
                        loadingDialog.show(fragmentManager, tag)
                    }
                }
            } else {
                existingFragment?.let {
                    if (it.isVisible && !fragmentManager.isStateSaved) {
//                        Toast.makeText(requireContext(), "hide.", Toast.LENGTH_SHORT).show()
                        it.dismissAllowingStateLoss()
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Log.e("showLoader", "Failed to show/hide loader: ${e.message}")
        }
    }

}