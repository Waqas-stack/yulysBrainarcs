package com.yulys.jobsearch.activities

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.facebook.AccessToken
import com.facebook.GraphRequest
import com.facebook.login.LoginManager
import com.yulys.jobsearch.adapters.MySpinnerAdapter
import com.yulys.jobsearch.databinding.ActivitySignUpAsBinding
import com.yulys.jobsearch.utils.Constants
import org.json.JSONException


class SignUpAs : AppCompatActivity() {
    private lateinit var binding: ActivitySignUpAsBinding
    private lateinit var selectedRole: String
    private lateinit var email: String
    private lateinit var name: String
    private lateinit var type: String
    private lateinit var id: String
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignUpAsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        intent.extras?.let {
            id = it.getString("id", "")
            email = it.getString("email", "")
            name = it.getString("name", "")
            type = it.getString("type", "")
        }
        init()
        binding.btnSignUp.setOnClickListener {
            if (selectedRole == "user"){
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
    }

    private fun init(){
        binding.signupTitle.text = "Signup As*"

        val customAdapter = MySpinnerAdapter(this, Constants.getSpinnerModel("roleList", null, null))
        binding.spinnerSignUpAs.adapter = customAdapter
        selectedRole = Constants.roleList[0]
        binding.spinnerSignUpAs.onItemSelectedListener = object : AdapterView.OnItemSelectedListener{
            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) {

                if(binding.spinnerSignUpAs.selectedItemPosition >= 0){
                    if (Constants.roleList[p2] == "job seeker") { // as per requirement we have to show user job Seeker text but send user in api
                        selectedRole = "user"
                    }else {
                        selectedRole = Constants.roleList[p2]
                    }
                }

            }

            override fun onNothingSelected(p0: AdapterView<*>?) {}
        }
    }
}