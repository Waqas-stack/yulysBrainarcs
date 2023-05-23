package com.yulys.jobsearch.activities

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import com.google.gson.Gson
import com.yulys.jobsearch.databinding.ActivityVerificationCodeBinding
import com.yulys.jobsearch.utils.SessionManager
import com.yulys.jobsearch.viewModels.OtpViewModel
import dagger.hilt.android.AndroidEntryPoint
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody

@AndroidEntryPoint
class VerificationCode : AppCompatActivity() {
    private lateinit var binding: ActivityVerificationCodeBinding
    private val sessionManager by lazy { SessionManager(this) }
    private val viewModel: OtpViewModel by viewModels()
    private var token = ""
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVerificationCodeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        intent.extras?.let {
            token = it.getString("token", "")
        }
        init()
        initViewModel()
    }

    private fun init(){
//        binding.otpView.otpListener = object : OTPListener{
//            override fun onOTPComplete(otp: String) {
//                if (otp == "1234")
//                    Toast.makeText(this@VerificationCode, "verified", Toast.LENGTH_LONG).show()
//                else
//                    Toast.makeText(this@VerificationCode, "invalid otp", Toast.LENGTH_LONG).show()
//            }
//
//            override fun onInteractionListener() {
//            }
//        }

        binding.btnVerify.setOnClickListener {
            val code = binding.otpView.otp.toString()
            val map: HashMap<String, Any> = HashMap()
            map["otp_code"] = code

            val json = Gson().toJson(map)
            val requestBody: RequestBody = RequestBody.create("application/json".toMediaTypeOrNull(), json)

            Log.d("adsvadva", json.toString())
            viewModel.verifyOtp(token, requestBody)
        }
    }

    /**
     * function to initialize view model listeners
     * */
    private fun initViewModel(){
        viewModel.otpResponse.observe(this) {
            if (it.status == 200 && it.message == "OTP Verified"){
                Toast.makeText(this@VerificationCode, it.message, Toast.LENGTH_SHORT).show()
                it.data!![0].let { user ->
                    sessionManager.createUserSession(
                        user.id,
                        user.first_name,
                        user.last_name,
                        user.email,
                        user.role,
                        token
                    )
                    val intent = Intent(this, JobSeekerMain::class.java)
                    startActivity(intent)
                }
            }else {
                Toast.makeText(this@VerificationCode, it.message, Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.errorMessage.observe(this) {
            Toast.makeText(this, "$it", Toast.LENGTH_SHORT).show()
        }

        viewModel.loading.observe(this) {
            if (it) {
                binding.btnVerify.isEnabled = false
                binding.progressBar.visibility = View.VISIBLE
            } else {
                binding.btnVerify.isEnabled = true
                binding.progressBar.visibility = View.GONE
            }
        }
    }
}