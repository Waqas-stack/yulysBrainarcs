package com.yulys.jobsearch.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.View.OnClickListener
import android.widget.AdapterView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.yulys.jobsearch.R
import com.yulys.jobsearch.adapters.MySpinnerAdapter
import com.yulys.jobsearch.databinding.ActivitySignUpBinding
import com.yulys.jobsearch.importantFunctions.LoadingDialog
import com.yulys.jobsearch.model.apiParams.SignUpParams
import com.yulys.jobsearch.model.apiParams.User
import com.yulys.jobsearch.utils.Constants
import com.yulys.jobsearch.utils.SessionManager
import com.yulys.jobsearch.viewModels.SignUpViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject


@AndroidEntryPoint
class SignUp : AppCompatActivity(), OnClickListener {
    private lateinit var binding: ActivitySignUpBinding
    private lateinit var selectedRole: String
    private val viewModel: SignUpViewModel by viewModels()
    @Inject
    lateinit var sessionManager: SessionManager
    @Inject
    lateinit var loadingDialog: LoadingDialog
    var token = ""
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignUpBinding.inflate(layoutInflater)
        setContentView(binding.root)

        init()
        setOnClick()
    }

    override fun onStart() {
        super.onStart()
        initViewModel()
    }

    override fun onStop() {
        super.onStop()
        removeViewModelListeners()
    }

    private fun init(){
        val customAdapter = MySpinnerAdapter(this, Constants.getSpinnerModel("roleList", null, null))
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

    /**
     * function to initialize view model listeners
     * */
    private fun initViewModel() {
        viewModel.signUpResponse.observe(this) {
            if (it.status == 200){
                it.data!![0].let { user ->
                    if (token.isNotEmpty()) {
                        if (user.is_verified!!){
                            Toast.makeText(this@SignUp, it.message, Toast.LENGTH_SHORT).show()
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
                        }else {
                            val intent = Intent(this, VerificationCode::class.java)
                            intent.putExtra("token", token)
                            startActivity(intent)
                        }
                    }else {
                        Toast.makeText(this@SignUp, "success with empty token", Toast.LENGTH_SHORT).show()
                    }
                }
            }else {
                Toast.makeText(this@SignUp, it.message, Toast.LENGTH_SHORT).show()
            }

        }

        viewModel.token.observe(this){
            token = it
        }

        viewModel.errorMessage.observe(this) {
            Toast.makeText(this, "$it", Toast.LENGTH_SHORT).show()
        }

        viewModel.loading.observe(this) {
            if (it) {
                loadingDialog.show(supportFragmentManager, "LoadingDialog")
            } else {
                loadingDialog.dismiss()
            }
        }
    }

    /**
     * function to remove view model callback listeners
     * */
    private fun removeViewModelListeners(){
        viewModel.signUpResponse.removeObservers(this)
        viewModel.token.removeObservers(this)
        viewModel.errorMessage.removeObservers(this)
        viewModel.loading.removeObservers(this)
    }

    /**
     * function to set on click listeners
     * */
    private fun setOnClick(){
        binding.btnSignUp.setOnClickListener(this)
        binding.haveAccountBtn.setOnClickListener(this)
    }

    /**
     * signup function which get values from fields and send it to api
     * */
    private fun signUpFunction(){

        if (binding.editFirstName.text.isEmpty()){
            binding.editFirstName.error = "Please enter first name"
            binding.editFirstName.requestFocus()
            return
        }
        if (binding.editLastName.text.isEmpty()){
            binding.editLastName.error = "Please enter last name"
            binding.editLastName.requestFocus()
            return
        }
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
        if (binding.editPassword.text.length < 6){
            binding.editPassword.error = "password must greater than 6"
            binding.editPassword.requestFocus()
            return
        }
        if (binding.editPasswordConf.text.isEmpty()){
            binding.editPasswordConf.error = "Please enter password Confirmation"
            binding.editPasswordConf.requestFocus()
            return
        }
        if (binding.editPassword.text.toString() != binding.editPasswordConf.text.toString()){
            binding.editPasswordConf.error = "Password doesn't match with confirmation password"
            binding.editPasswordConf.requestFocus()
            return
        }

        val signUp = SignUpParams()
        val user = User().apply {
            this.first_name = binding.editFirstName.text.toString()
            this.last_name = binding.editLastName.text.toString()
            this.email = binding.editEmail.text.toString()
            if (selectedRole == "job seeker") { // as per requirement we have to show user job Seeker text but send user in api
                this.role = "user"
            }else {
                this.role = selectedRole
            }
            this.password = binding.editPassword.text.toString()
            this.password_confirmation = binding.editPasswordConf.text.toString()
        }
        signUp.user = user

        viewModel.signUpUser(signUp)
    }

    /**
     * callback function for on click listeners
     * */
    override fun onClick(p0: View?) {
        when(p0?.id){
            R.id.btnSignUp -> {
                signUpFunction()
            }
            R.id.haveAccountBtn -> {
                val intent = Intent(this, Login::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                startActivity(intent)
                finish()
            }
        }
    }
}

