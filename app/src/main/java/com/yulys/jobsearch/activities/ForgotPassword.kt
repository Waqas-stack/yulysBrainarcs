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
import com.yulys.jobsearch.databinding.ActivityForgotPasswordBinding
import com.yulys.jobsearch.importantFunctions.LoadingDialog
import com.yulys.jobsearch.viewModels.ForgotPasswordViewModel
import com.yulys.jobsearch.viewModels.LoginViewModel
import dagger.hilt.android.AndroidEntryPoint
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody
import javax.inject.Inject

@AndroidEntryPoint
class ForgotPassword : AppCompatActivity(), OnClickListener {

    private lateinit var binding: ActivityForgotPasswordBinding
    private val viewModel: ForgotPasswordViewModel by viewModels()
    @Inject
    lateinit var loadingDialog: LoadingDialog
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityForgotPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setOnClick()
    }
    override fun onStart() {
        super.onStart()
        initViewModel()
    }

    private fun setOnClick() {
        binding.btnforgotPassword.setOnClickListener(this)
    }

    override fun onClick(p0: View?) {
        when(p0?.id) {
            R.id.btnforgotPassword -> {
                forgotPasswordFunction()
            }
        }
    }

    private fun forgotPasswordFunction() {
        if (binding.editEmail.text.isEmpty()){
            binding.editEmail.error = "Please enter email"
            binding.editEmail.requestFocus()
            return
        }

        val map: HashMap<String, Any> = HashMap()
        map["email"] = binding.editEmail.text.toString()

        val json = Gson().toJson(map)
        val requestBody: RequestBody = RequestBody.create("application/json".toMediaTypeOrNull(), json)

        Log.d("Forgot Password Params", "loginParam: $json")
        viewModel.forgotpassword(requestBody)
    }

    private fun initViewModel(){
        viewModel.forgotPasswordResponse.observe(this) {
            if (it.status == 200){
                Toast.makeText(this@ForgotPassword, it.message, Toast.LENGTH_SHORT).show()
                val intent = Intent(this, Login::class.java)
                startActivity(intent)
                finish()
            }else {
                Toast.makeText(this@ForgotPassword, it.message, Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.errorMessage.observe(this) {
            Toast.makeText(this, it.toString(), Toast.LENGTH_SHORT).show()
        }

        viewModel.loading.observe(this) {isLoading ->
            val loadingDialog = supportFragmentManager.findFragmentByTag("LoadingDialogForgotPassword") as? LoadingDialog
            if (isLoading) {
                if (loadingDialog == null || !loadingDialog.isAdded) {
                    LoadingDialog().show(supportFragmentManager, "LoadingDialogForgotPassword")
                }
            } else {
                loadingDialog?.dismissAllowingStateLoss()
            }
        }
    }
}