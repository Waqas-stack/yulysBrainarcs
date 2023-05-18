package com.yulys.jobsearch.activities

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import com.yulys.jobsearch.databinding.ActivityVerificationCodeBinding
import `in`.aabhasjindal.otptextview.OTPListener

class VerificationCode : AppCompatActivity() {
    private lateinit var binding: ActivityVerificationCodeBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVerificationCodeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        init()
    }

    private fun init(){
        binding.otpView.otpListener = object : OTPListener{
            override fun onOTPComplete(otp: String) {
                if (otp == "1234")
                    Toast.makeText(this@VerificationCode, "verified", Toast.LENGTH_LONG).show()
                else
                    Toast.makeText(this@VerificationCode, "invalid otp", Toast.LENGTH_LONG).show()
            }

            override fun onInteractionListener() {
            }
        }
    }
}