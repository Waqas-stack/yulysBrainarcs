package com.yulys.jobsearch.activities

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.View.OnClickListener
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.yulys.jobsearch.R
import com.yulys.jobsearch.databinding.ActivityLoginBinding
import com.yulys.jobsearch.utils.SessionManager
import com.yulys.jobsearch.viewModels.LoginViewModel
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.gson.Gson
import dagger.hilt.android.AndroidEntryPoint
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody


@AndroidEntryPoint
class Login : AppCompatActivity(), OnClickListener {
    private val TAG = "Login"
    private lateinit var binding: ActivityLoginBinding
    private val viewModel: LoginViewModel by viewModels()
    private val sessionManager by lazy { SessionManager(this) }
    var googleSignInClient: GoogleSignInClient? = null
    var firebaseAuth: FirebaseAuth? = null
    var token = ""
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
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

    /**
     * function to initialize values and view model listeners
     * */
    private fun init(){
        firebaseAuth = FirebaseAuth.getInstance();
        // Initialize sign in options the client-id is copied form google-services.json file
        val googleSignInOptions = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(resources.getString(R.string.google_web_client_id))
            .requestEmail()
            .requestProfile()
            .build()

        // Initialize sign in client
        googleSignInClient = GoogleSignIn.getClient(this@Login, googleSignInOptions)

//        firebaseAuth = FirebaseAuth.getInstance()
//        val firebaseUser = firebaseAuth!!.currentUser
//        if (firebaseUser != null) {
//            // When user already sign in redirect to profile activity
//            startActivity(
//                Intent(this@MainActivity, SignUpAs::class.java)
//                    .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
//            )
//        }

    }

    /**
     * function to initialize view model listeners
     * */
    private fun initViewModel(){
        viewModel.loginResponse.observe(this) {
            if (it.status == 200){
                it.data!![0].let { user ->
                    if (token.isNotEmpty()) {
                        if (user.is_verified!!){
                            Toast.makeText(this@Login, it.message, Toast.LENGTH_SHORT).show()
                            sessionManager.createUserSession(
                                user.id,
                                user.first_name,
                                user.last_name,
                                user.email,
                                user.role,
                                token
                            )
                            if (user.role == "user"){
                                val intent = Intent(this, JobSeekerMain::class.java)
                                startActivity(intent)
                                finish()
                            }else {
                                val intent = Intent(this, EmployerMain::class.java)
                                startActivity(intent)
                                finish()
                            }
                        }else {
                            val intent = Intent(this, VerificationCode::class.java)
                            intent.putExtra("token", token)
                            startActivity(intent)
                        }
                    }else {
                        Toast.makeText(this@Login, "success with empty token", Toast.LENGTH_SHORT).show()
                    }
                }
            }else {
                Toast.makeText(this@Login, it.message, Toast.LENGTH_SHORT).show()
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
                disableLoginBtn()
                binding.progressBar.visibility = View.VISIBLE
            } else {
                enableLoginBtn()
                binding.progressBar.visibility = View.GONE
            }
        }
    }

    /**
     * function to remove view model callback listeners
     * */
    private fun removeViewModelListeners(){
        viewModel.loginResponse.removeObservers(this)
        viewModel.token.removeObservers(this)
        viewModel.errorMessage.removeObservers(this)
        viewModel.loading.removeObservers(this)
    }

    /**
     * function to set on click listeners
     * */
    private fun setOnClick(){
        binding.donthaveAccountBtn.setOnClickListener(this)
        binding.btnLogin.setOnClickListener(this)

        binding.googleLoginBtn.setOnClickListener {
            val intent = googleSignInClient!!.signInIntent
            startActivityForResult(intent, 100)
        }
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

        if (binding.editPassword.text.length < 6){
            binding.editPassword.error = "password must greater than 6"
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
                binding.googleLoginBtn.performClick()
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

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 100) {
            // When request code is equal to 100 initialize task
            val signInAccountTask: Task<GoogleSignInAccount> = GoogleSignIn.getSignedInAccountFromIntent(data)
            // check condition
            if (signInAccountTask.isSuccessful) {
                // When google sign in successful initialize string
                Toast.makeText(this, "Google sign in successful", Toast.LENGTH_SHORT).show()
                // Initialize sign in account
                try {
                    // Initialize sign in account
                    val googleSignInAccount: GoogleSignInAccount = signInAccountTask.getResult(ApiException::class.java)
                    val authCredential = GoogleAuthProvider.getCredential(googleSignInAccount.idToken, null)
                    // Check credential
                    firebaseAuth!!.signInWithCredential(authCredential)
                        .addOnCompleteListener(this) { task ->
                        // Check condition
                        if (task.isSuccessful) {
                            // When task is successful redirect to profile activity display Toast
                            val intent = Intent(this@Login, SignUpAs::class.java)
                            intent.putExtra("id", googleSignInAccount.id)
                            intent.putExtra("email", googleSignInAccount.email)
                            intent.putExtra("name", googleSignInAccount.displayName)
                            intent.putExtra("type", "google")
                            startActivity(intent)
                            Toast.makeText(this, "Firebase authentication successful  ${googleSignInAccount.email}  ${googleSignInAccount.displayName}", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(this, "Authentication Failed :${task.exception?.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
                } catch (e: ApiException) {
                    e.printStackTrace()
                }
            }
        }
    }
}