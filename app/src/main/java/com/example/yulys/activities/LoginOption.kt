package com.example.yulys.activities

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.view.View.OnClickListener
import com.example.yulys.R
import com.example.yulys.databinding.ActivityLoginBinding
import com.example.yulys.databinding.ActivityLoginOptionBinding

class LoginOption : AppCompatActivity(), OnClickListener {
    private lateinit var binding: ActivityLoginOptionBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginOptionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setOnClick()
    }


    /**
     * function to set on click listeners
     * */
    private fun setOnClick(){
        binding.btnContinue.setOnClickListener(this)
        binding.fbLoginBtn.setOnClickListener(this)
        binding.googleLoginBtn.setOnClickListener(this)
        binding.donthaveAccountBtn.setOnClickListener(this)
    }


    /**
     * callback function for on click listeners
     * */
    override fun onClick(p0: View?) {
        when(p0?.id){
            R.id.fbLoginBtn -> {
                val intent = Intent(this, SignUpAs::class.java)
                startActivity(intent)
            }
            R.id.googleLoginBtn -> {
                val intent = Intent(this, SignUpAs::class.java)
                startActivity(intent)
            }
            R.id.btnContinue -> {
                val intent = Intent(this, Login::class.java)
                startActivity(intent)
            }
            R.id.donthaveAccountBtn -> {
                val intent = Intent(this, SignUp::class.java)
                startActivity(intent)
            }
        }
    }
}