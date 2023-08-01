package com.yulys.jobsearch.activities

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import androidx.navigation.Navigation
import androidx.navigation.ui.setupWithNavController
import com.google.firebase.FirebaseApp
import com.yulys.jobsearch.R
import com.yulys.jobsearch.databinding.ActivityJobSeekerMainBinding
import com.yulys.jobsearch.dialogs.MyAlertDialogs
import com.yulys.jobsearch.interfaces.AlertDialogListener
import com.yulys.jobsearch.utils.SessionManager
import com.yulys.jobsearch.utils.Utils
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject


@AndroidEntryPoint
class JobSeekerMain : AppCompatActivity() {
    private lateinit var binding: ActivityJobSeekerMainBinding
    private lateinit var navController: NavController
    @Inject
    lateinit var sessionManager: SessionManager

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            // FCM SDK (and your app) can post notifications.
            Utils.getFcmToken(sessionManager)
            Log.d("JobSeekerMain","Notification permission granted")
        } else {
            Log.d("JobSeekerMain","Notification permission denied")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityJobSeekerMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        FirebaseApp.initializeApp(this)
        init()
        askNotificationPermission()
    }

    private fun init(){
        navController = Navigation.findNavController(this, R.id.jo_seeker_main_nav_host_fragment)
        binding.bottomNavigationView.setupWithNavController(navController)

    }

    private fun askNotificationPermission() {
        // This is only necessary for API level >= 33 (TIRAMISU)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this,
                    Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
                // FCM SDK (and your app) can post notifications.
                Utils.getFcmToken(sessionManager)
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
        }
    }
}