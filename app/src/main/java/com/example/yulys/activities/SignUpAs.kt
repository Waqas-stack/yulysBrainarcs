package com.example.yulys.activities

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import com.example.yulys.adapters.MySpinnerAdapter
import com.example.yulys.databinding.ActivityLoginOptionBinding
import com.example.yulys.databinding.ActivitySignUpAsBinding
import com.example.yulys.utils.Constants

class SignUpAs : AppCompatActivity() {
    private lateinit var binding: ActivitySignUpAsBinding
    private lateinit var selectedRole: String
    private lateinit var email: String
    private lateinit var name: String
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignUpAsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        intent.extras?.let {
            email = it.getString("email", "")
            name = it.getString("name", "")
        }
        init()
        binding.btnSignUp.setOnClickListener {
            val intent = Intent(this, JobSeekerMain::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
        }
    }

    private fun init(){
        binding.signupTitle.text = "Signup As*"

        val customAdapter = MySpinnerAdapter(this, Constants.roleList)
        binding.spinnerSignUpAs.adapter = customAdapter
        selectedRole = Constants.roleList[0]
        binding.spinnerSignUpAs.onItemSelectedListener = object : AdapterView.OnItemSelectedListener{
            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) {

                if(binding.spinnerSignUpAs.selectedItemPosition >= 0){
                    selectedRole = Constants.roleList[p2]
                }

            }

            override fun onNothingSelected(p0: AdapterView<*>?) {}
        }
    }
}