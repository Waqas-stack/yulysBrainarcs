package com.yulys.jobsearch.activities

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.facebook.AccessToken
import com.facebook.GraphRequest
import com.facebook.login.LoginManager
import com.google.gson.Gson
import com.yulys.jobsearch.adapters.MySpinnerAdapter
import com.yulys.jobsearch.databinding.ActivitySignUpAsBinding
import com.yulys.jobsearch.importantFunctions.LoadingDialog
import com.yulys.jobsearch.utils.Constants
import com.yulys.jobsearch.utils.SessionManager
import com.yulys.jobsearch.viewModels.LoginViewModel
import dagger.hilt.android.AndroidEntryPoint
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody
import org.json.JSONException
import javax.inject.Inject


@AndroidEntryPoint
class SignUpAs : AppCompatActivity() {
    private lateinit var binding: ActivitySignUpAsBinding
    private var selectedRole: String = ""
    private lateinit var email: String
    private lateinit var name: String
    private lateinit var type: String
    private lateinit var id: String
    private val viewModel: LoginViewModel by viewModels()
    @Inject
    lateinit var sessionManager: SessionManager
    @Inject
    lateinit var loadingDialog: LoadingDialog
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
        initViewModel()
        setOnClick()
    }

    override fun onDestroy() {
        super.onDestroy()
        removeViewModelListeners()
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
                        binding.spinnerError.visibility = View.GONE
                        selectedRole = "user"
                    }
                    else if (Constants.roleList[p2] == "employer"){
                        binding.spinnerError.visibility = View.GONE
                        selectedRole = Constants.roleList[p2]
                    }
                    else{
                        selectedRole = ""
                    }
                }

            }

            override fun onNothingSelected(p0: AdapterView<*>?) {}
        }
    }

    private fun setOnClick(){
        binding.btnSignUp.setOnClickListener {
            callRoleFunction()
        }
    }

    private fun callRoleFunction(){

        if(selectedRole=="" || selectedRole=="Select Role"){
            binding.spinnerError.text = "Please Select Role!"
            binding.spinnerError.visibility = View.VISIBLE
            return
        }
        val map: HashMap<String, Any> = HashMap()
        val user: HashMap<String, Any> = HashMap()
        user["role"] = selectedRole

        map["user"] = user

        val json = Gson().toJson(map)
        val requestBody: RequestBody = RequestBody.create("application/json".toMediaTypeOrNull(), json)

        viewModel.selectRole(sessionManager.getValue(SessionManager.tokenKey), requestBody)
    }

    /**
     * function to initialize view model listeners
     * */
    private fun initViewModel(){
        viewModel.loginResponse.observe(this) {
            if (it.status == 200){
                sessionManager.setRoleSession(selectedRole)
                sessionManager.setIsRoleSelectedSession(true)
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
                finish()
            }else {
                Toast.makeText(this@SignUpAs, it.message, Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.errorMessage.observe(this) {
            Toast.makeText(this, "$it", Toast.LENGTH_SHORT).show()
        }

        viewModel.loading.observe(this) {
//            if (it) {
//                loadingDialog.show(supportFragmentManager, "LoadingDialogSignUpAs")
//            } else {
//                loadingDialog.dismiss()
//            }
            if (it) {
                // Ensure unique instance and tag for LoadingDialogSignUpAs
                if (supportFragmentManager.findFragmentByTag("LoadingDialogSignUpAs") == null) {
                    val loadingDialog = LoadingDialog() // Create a new instance
                    loadingDialog.show(supportFragmentManager, "LoadingDialogSignUpAs")
                }
            } else {
                val loadingDialog = supportFragmentManager.findFragmentByTag("LoadingDialogSignUpAs") as? LoadingDialog
                loadingDialog?.dismiss()
            }

        }
    }

    /**
     * function to remove view model callback listeners
     * */
    private fun removeViewModelListeners(){
        viewModel.loginResponse.removeObservers(this)
        viewModel.errorMessage.removeObservers(this)
        viewModel.loading.removeObservers(this)
    }
}