package com.yulys.jobsearch.activities

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.View.OnClickListener
import android.widget.Toast
import androidx.activity.viewModels
import com.google.gson.Gson
import com.yulys.jobsearch.R
import com.yulys.jobsearch.databinding.ActivityVerificationCodeBinding
import com.yulys.jobsearch.utils.SessionManager
import com.yulys.jobsearch.viewModels.OtpViewModel
import com.yulys.jobsearch.viewModels.ResendOtpViewModel
import dagger.hilt.android.AndroidEntryPoint
import `in`.aabhasjindal.otptextview.OtpTextView
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody
import javax.inject.Inject

@AndroidEntryPoint
class VerificationCode : AppCompatActivity(), OnClickListener {
    private lateinit var binding: ActivityVerificationCodeBinding
    @Inject
    lateinit var sessionManager: SessionManager
    private val viewModel: OtpViewModel by viewModels()
    private val resendOtpViewModel: ResendOtpViewModel by viewModels()
    private var token = ""
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVerificationCodeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        intent.extras?.let {
            token = it.getString("token", "")
        }
        init()
    }

    override fun onStart() {
        super.onStart()
        initViewModel()
        initResendOtpViewModel()
    }

    override fun onStop() {
        super.onStop()
        removeViewModelListeners()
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

        binding.btnVerify.setOnClickListener(this)
        binding.resendBtn.setOnClickListener(this)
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
                        token,
                        false,
                        user.mobile_code,
                        user.mobile,
                        user.country,
                        user.state,
                        user.gender,
                        user.city,
                        user.address,
                        user.zipcode,
                        user.race,
                        user.vateran_status,
                        user.disability,
                        user.file_url,
                        user.document_url
                    )
                    if (user.role == "user"){
                        val intent = Intent(this, JobSeekerMain::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                        startActivity(intent)
                    }else {
                        val intent = Intent(this, EmployerMain::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                        startActivity(intent)
                    }
                }
            }else {
                Toast.makeText(this@VerificationCode, it.message, Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.errorMessage.observe(this) {

            binding.otpView.setOTP("")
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

    /**
     * function to initialize resend Otp view model listeners
     * */
    private fun initResendOtpViewModel(){
        resendOtpViewModel.resendOtpResponse.observe(this) {
            if (it.status == 200){
                Toast.makeText(this@VerificationCode, it.message, Toast.LENGTH_SHORT).show()
            }else {
                Toast.makeText(this@VerificationCode, it.message, Toast.LENGTH_SHORT).show()
            }
        }

        resendOtpViewModel.errorMessage.observe(this) {
            Toast.makeText(this, "$it", Toast.LENGTH_SHORT).show()
        }

        resendOtpViewModel.loading.observe(this) {
            if (it) {
                binding.resendBtn.isEnabled = false
                binding.progressBar.visibility = View.VISIBLE
            } else {
                binding.resendBtn.isEnabled = true
                binding.progressBar.visibility = View.GONE
            }
        }
    }

    /**
     * function to remove view model callback listeners
     * */
    private fun removeViewModelListeners(){
        viewModel.otpResponse.removeObservers(this)
        viewModel.errorMessage.removeObservers(this)
        viewModel.loading.removeObservers(this)
        resendOtpViewModel.resendOtpResponse.removeObservers(this)
        resendOtpViewModel.errorMessage.removeObservers(this)
        resendOtpViewModel.loading.removeObservers(this)
    }

    override fun onClick(p0: View?) {
        when(p0?.id){
            R.id.btnVerify -> {
                val code = binding.otpView.otp.toString()
                val map: HashMap<String, Any> = HashMap()
                map["otp_code"] = code

                val json = Gson().toJson(map)
                val requestBody: RequestBody = RequestBody.create("application/json".toMediaTypeOrNull(), json)
                viewModel.verifyOtp(token, requestBody)
            }
            R.id.resendBtn -> {
                resendOtpViewModel.resendOtp(token)
            }
        }
    }
}