package com.yulys.jobsearch.activities

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavController
import androidx.navigation.Navigation
import androidx.navigation.ui.setupWithNavController
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import com.google.gson.Gson
import com.yulys.jobsearch.R
import com.yulys.jobsearch.databinding.ActivityJobSeekerMainBinding
import com.yulys.jobsearch.dialogs.MyAlertDialogs
import com.yulys.jobsearch.importantFunctions.SendFcmTokenClass
import com.yulys.jobsearch.interfaces.AlertDialogListener
import com.yulys.jobsearch.interfaces.StatusListener
import com.yulys.jobsearch.utils.Constants
import com.yulys.jobsearch.utils.SessionManager
import com.yulys.jobsearch.utils.Utils
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject


@AndroidEntryPoint
class JobSeekerMain : AppCompatActivity() {

    private lateinit var binding: ActivityJobSeekerMainBinding
    private val tag = "JobSeekerMain"
    private lateinit var navController: NavController
    private lateinit var deviceID: String
    @Inject
    lateinit var sessionManager: SessionManager
    private var notificationMessageConversationId = 0
    private var notificationMessageSenderName = ""
    private var notificationMessageType = ""
    private var jobId = 0
    private var job_applicant = 0


    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            // FCM SDK (and your app) can post notifications.
            getFcmToken()
            Log.d("JobSeekerMain","Notification permission granted")
        } else {
            Log.d("JobSeekerMain","Notification permission denied")
        }
    }

    private val notificationReceiver: BroadcastReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            // Handle the broadcast message here
            intent.action?.let {
                when(it){
                    Constants.NotificationAction -> {
                        val currentDestination = navController.currentDestination
                        if (currentDestination?.id != R.id.chatFragment) {
                            binding.bottomNavigationView.getOrCreateBadge(R.id.chatFragment).isVisible = true
                        }
                    }
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                finishAffinity()
            }
        })
        binding = ActivityJobSeekerMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        intent.extras?.let {
            notificationMessageConversationId = it.getInt("conversationId", 0)
            notificationMessageSenderName = it.getString("title", "")
            notificationMessageType = it.getString("type", "")
            jobId = it.getInt("jobId", 0)
            job_applicant = it.getInt("job_applicant", 0)
            if (job_applicant == 0){
                job_applicant = it.getInt("industry_id", 0)
            }
        }

        FirebaseApp.initializeApp(this)
        init()
        askNotificationPermission()

    }



    override fun onDestroy() {
        super.onDestroy()
        unregisterReceiver(notificationReceiver)
    }

    private fun init(){
        val filter = IntentFilter()
        filter.addAction(Constants.NotificationAction)
        if (Build.VERSION.SDK_INT >= 34 && application.getApplicationInfo().targetSdkVersion >= 34) {
            registerReceiver(notificationReceiver, filter, Context.RECEIVER_EXPORTED)
        }else{
            registerReceiver(notificationReceiver, filter)
        } //com.yulys.jobsearch.NOTIFICATION_ACTION
        deviceID = Utils.getDeviceID(this)

        navController = Navigation.findNavController(this, R.id.jo_seeker_main_nav_host_fragment)
        binding.bottomNavigationView.setupWithNavController(navController)
        navController.addOnDestinationChangedListener { controller, destination, arguments ->
            when (destination.id) {
                R.id.chatFragment -> {
                    binding.bottomNavigationView.getOrCreateBadge(R.id.chatFragment).isVisible =
                        false
                }
            }
        }

        if (Constants.notificationCount > 0){ // to check if notification count is > 0 then show dot icon on chat fragment icon on bottomNavigationView
            Constants.notificationCount = 0
            binding.bottomNavigationView.getOrCreateBadge(R.id.chatFragment).isVisible = true
        }
//        if (notificationMessageConversationId != ""){
//            val intent = Intent(this, ChatScreen::class.java)
//            intent.putExtra("title", notificationMessageSenderName)
//            intent.putExtra("conversationId", notificationMessageConversationId.toInt())
//            startActivity(intent)

            when (notificationMessageType) {
                "message" -> {
                    val intent = Intent(this, ChatScreen::class.java)
                    intent.putExtra("title", notificationMessageSenderName)
                    intent.putExtra("conversationId", notificationMessageConversationId.toInt())
                    startActivity(intent)
                }
                "job" -> {
                    val intent = Intent(this, JobApplicantDetail::class.java)
                    intent.putExtra("jobId", jobId.toInt())
                    intent.putExtra("job_applicant", job_applicant.toInt())
                    intent.putExtra("type", notificationMessageType)
                    intent.putExtra("status", "New Job")
                    startActivity(intent)
                }
                "industry_job" -> {
                    val intent = Intent(this, JobDetail::class.java)
                    intent.putExtra("jobId", jobId.toInt())
                    intent.putExtra("job_applicant", job_applicant.toInt())
                    intent.putExtra("type", notificationMessageType)
                    intent.putExtra("status", "New Job")
                    startActivity(intent)
                }
                "job_decision" -> {
                    val intent = Intent(this, ApplicationStatus::class.java)
                    intent.putExtra("jobId", jobId.toInt())
                    intent.putExtra("job_applicant", job_applicant.toInt())
                    intent.putExtra("type", notificationMessageType)
                    intent.putExtra("status", "Update Job")
                    startActivity(intent)
                }
                "meeting" -> {
                    val intent = Intent(this, Meeting::class.java)
                    intent.putExtra("jobId", jobId.toInt())
                    intent.putExtra("status", "Meeting")
                    intent.putExtra("type", notificationMessageType)
                    startActivity(intent)
                }
                else -> {}
            }
//        }

    }

    private fun askNotificationPermission() {
        // This is only necessary for API level >= 33 (TIRAMISU)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this,
                    Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
                // FCM SDK (and your app) can post notifications.
                getFcmToken()
            } else if (shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS)) {
                MyAlertDialogs.showDialog(this,
                    "Permission Needed",
                    "Notification Permission is needed to show notification in application, if you cancel your app will not show any notification",
                    "ok", "Cancel", object : AlertDialogListener {
                        override fun onNegativeClick() {}
                        override fun onPositiveClick() {
                            requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    })

            } else {
                // Directly ask for the permission
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }else{
            getFcmToken()
        }
    }

    /**
     * function to get token from firebase
     * */
    fun getFcmToken(){
        FirebaseMessaging.getInstance().token.addOnCompleteListener(OnCompleteListener { task ->
            if (!task.isSuccessful) {
                Log.w("Utils", "Fetching FCM registration token failed", task.exception)
                return@OnCompleteListener
            }
            // Get new FCM registration token
            sessionManager.setFcmTokenSession(task.result)
            callSendFcmApi(task.result)
        })
    }

    /**
     * function to call send Fcm Api
     * @param token from the firebase
     * */
    private fun callSendFcmApi(token: String) {
        if (token.isNotEmpty()){
            val paramsMap: MutableMap<String, Any> = HashMap()
            paramsMap["device_type"] = "Android"
            paramsMap["token"] = token
            paramsMap["device_id"] = deviceID

            val json = Gson().toJson(paramsMap)
            val requestBody: RequestBody = json.toRequestBody("application/json".toMediaTypeOrNull())
//            SendFcmTokenClass(sessionManager.getValue(SessionManager.tokenKey),
//            val dialog = SendFcmTokenClass.newInstance(sessionManager.getValue(SessionManager.tokenKey),
//                requestBody,
//                object : StatusListener {
//                    override fun onStatus(status: Pair<String, String>) {
//                        Log.i(tag, status.second)
//                    }
//                })
//                .show(supportFragmentManager, "sendingFcm")

            val dialog = SendFcmTokenClass.newInstance(sessionManager.getValue(SessionManager.tokenKey))
            dialog.setRequestBodyAndListener(requestBody, object : StatusListener {
                override fun onStatus(status: Pair<String, String>) {
                    Log.i(tag, status.second)
                }
            })
            lifecycleScope.launch(Dispatchers.Main) {
                if (!supportFragmentManager.isStateSaved) {
//                    dialog.show(supportFragmentManager, "sendingFcm")
                } else {
                    supportFragmentManager.beginTransaction()
                        .add(dialog, "sendingFcm")
                        .commitAllowingStateLoss()
                }
            }
        }
    }


}