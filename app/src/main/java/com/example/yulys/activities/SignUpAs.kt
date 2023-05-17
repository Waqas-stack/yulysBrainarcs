package com.example.yulys.activities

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
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignUpAsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        init()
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