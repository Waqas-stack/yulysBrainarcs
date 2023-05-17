package com.example.yulys.activities

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.View.OnClickListener
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.yulys.R
import com.example.yulys.databinding.ActivityLoginBinding
import com.example.yulys.utils.SessionManager
import com.example.yulys.viewModels.LoginViewModel
import com.google.gson.Gson
import dagger.hilt.android.AndroidEntryPoint
import okhttp3.MediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody


@AndroidEntryPoint
class Login : AppCompatActivity(), OnClickListener {
    private lateinit var binding: ActivityLoginBinding
    private val viewModel: LoginViewModel by viewModels()
    private val sessionManager by lazy { SessionManager(this) }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        init()
        setOnClick()
    }

    /**
     * function to initialize values and view model listeners
     * */
    private fun init(){
        viewModel.loginResponse.observe(this) {
            if (it.status == 200){
                Toast.makeText(this@Login, it.message, Toast.LENGTH_SHORT).show()
                it.data!![0].let { user ->
                    sessionManager.createUserSession(user.id, user.first_name, user.last_name, user.email, user.role)
                    val intent = Intent(this, JobSeekerMain::class.java)
                    startActivity(intent)
                }
            }else {
                Toast.makeText(this@Login, it.message, Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.errorMessage.observe(this) {
            Toast.makeText(this, "$it", Toast.LENGTH_SHORT).show()
        }

        viewModel.loading.observe(this) {
            if (it) {
                disableLoginBtn()
                binding.progressBar.visibility = View.VISIBLE
            } else {
                enableLoginBtn()
                binding.progressBar.visibility = View.GONE
            }
        }
    }

    /**
     * function to set on click listeners
     * */
    private fun setOnClick(){
        binding.donthaveAccountBtn.setOnClickListener(this)
        binding.btnLogin.setOnClickListener(this)
    }

    /**
     * login function which get values from fields and send it to api
     * */
    private fun loginFunction(){

        if (binding.editEmail.text.isEmpty()){
            binding.editEmail.error = "Please enter email"
            binding.editEmail.requestFocus()
            return
        }
        if (binding.editPassword.text.isEmpty()){
            binding.editPassword.error = "Please enter password"
            binding.editPassword.requestFocus()
            return
        }

        val map: HashMap<String, Any> = HashMap()
        val user: HashMap<String, Any> = HashMap()
        user["email"] = binding.editEmail.text.toString()
        user["password"] = binding.editPassword.text.toString()

        map["user"] = user

        val json = Gson().toJson(map)
        val requestBody: RequestBody = RequestBody.create("application/json".toMediaTypeOrNull(), json)

        Log.d("adsvadva", json.toString())
        viewModel.loginUser(requestBody)
    }

    /**
     * function to enable signUp btn when api calling is finished
     * */
    private fun enableLoginBtn(){
        binding.btnLogin.isEnabled = true
    }

    /**
     * function to disable signUp btn when api is calling
     * */
    private fun disableLoginBtn(){
        binding.btnLogin.isEnabled = false
    }

    /**
     * callback function for on click listeners
     * */
    override fun onClick(p0: View?) {
        when(p0?.id) {
            R.id.fbLoginBtn -> {
                val intent = Intent(this, SignUpAs::class.java)
                startActivity(intent)
                finish()
            }
            R.id.googleLoginBtn -> {
                val intent = Intent(this, SignUpAs::class.java)
                startActivity(intent)
                finish()
            }
            R.id.donthaveAccountBtn -> {
                val intent = Intent(this, SignUp::class.java)
                startActivity(intent)
                finish()
            }
            R.id.btnLogin -> {
                loginFunction()
            }
        }
    }
}