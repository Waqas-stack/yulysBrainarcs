package com.yulys.jobsearch.activities

import android.animation.Animator
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import androidx.appcompat.app.AppCompatActivity
import com.yulys.jobsearch.databinding.ActivitySplashBinding
import com.yulys.jobsearch.utils.SessionManager
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class Splash : AppCompatActivity() {
    private lateinit var binding: ActivitySplashBinding
    @Inject
    lateinit var sessionManager: SessionManager
    private var notificationMessageType = ""
    private var notificationMessageConversationId = ""
    private var notificationMessageSenderName = ""
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        intent.extras?.let {
            notificationMessageType = it.getString("type", "")
            notificationMessageConversationId = it.getString("conversationId", "")
            notificationMessageSenderName = it.getString("sender_name", "")
        }

        init()
    }

    private fun init(){
        binding.animationView.addAnimatorListener(object : Animator.AnimatorListener{
            override fun onAnimationStart(p0: Animator) {}
            override fun onAnimationEnd(p0: Animator) {
                navigation()
            }
            override fun onAnimationCancel(p0: Animator) {}

            override fun onAnimationRepeat(p0: Animator) {}
        })

//        Handler().postDelayed({
//            if (userId != 0 && email != null){ // user is logged in
//                if (isSocialLogin!! && (role == "" || role == null)){
//                    val intent = Intent(this, SignUpAs::class.java)
//                    startActivity(intent)
//                    finish()
//                }else {
//                    if (role == "user") {
//                        val intent = Intent(this, JobSeekerMain::class.java)
//                        startActivity(intent)
//                        finish()
//                    } else {
//                        val intent = Intent(this, EmployerMain::class.java)
//                        startActivity(intent)
//                        finish()
//                    }
//                }
//            } else { // user not logged in
//                val intent = Intent(this, Intro::class.java)
//                startActivity(intent)
//                finish()
//            }
//        }, 2000)

    }

    private fun navigation(){
        val userId = sessionManager.pref?.getInt(SessionManager.userIdKey, 0)
        val email = sessionManager.pref?.getString(SessionManager.emailKey, null)
        val role = sessionManager.pref?.getString(SessionManager.roleKey, null)
        val isRoleSelected = sessionManager.pref?.getBoolean(SessionManager.roleSelectedKey, false)
        val isSocialLogin = sessionManager.pref?.getBoolean(SessionManager.isSocialKey, false)

        if (userId != 0 && email != null){ // user is logged in
            if (isSocialLogin!! && (isRoleSelected == false || isRoleSelected == null)){
                val intent = Intent(this, SignUpAs::class.java)
                startActivity(intent)
                finish()
            }else {
                if (role == "user") {
                    var intent = Intent(this, JobSeekerMain::class.java)
                    intent = handleNotificationIntent(intent)
                    startActivity(intent)
                    finish()
                } else {
                    var intent = Intent(this, EmployerMain::class.java)
                    intent = handleNotificationIntent(intent)
                    startActivity(intent)
                    finish()
                }
            }
        } else { // user not logged in
            val intent = Intent(this, Intro::class.java)
            startActivity(intent)
            finish()
        }
    }

    /**
     * function to handle notification intent
     * @param intent intent value
     * @return returning intent after adding values
     * */
    private fun handleNotificationIntent(intent: Intent): Intent{
        if (notificationMessageType == "message"){
            intent.putExtra("title", notificationMessageSenderName)
            intent.putExtra("conversationId", notificationMessageConversationId)
        }
        return intent
    }
}