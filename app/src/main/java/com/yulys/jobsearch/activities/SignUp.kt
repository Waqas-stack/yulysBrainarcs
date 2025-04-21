package com.yulys.jobsearch.activities

import android.content.Intent
import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.util.Log
import android.view.View
import android.view.View.OnClickListener
import android.widget.AdapterView
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.facebook.AccessToken
import com.facebook.CallbackManager
import com.facebook.FacebookCallback
import com.facebook.FacebookException
import com.facebook.GraphRequest
import com.facebook.login.LoginManager
import com.facebook.login.LoginResult
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.OAuthProvider
import com.google.gson.Gson
import com.yulys.jobsearch.R
import com.yulys.jobsearch.adapters.MySpinnerAdapter
import com.yulys.jobsearch.databinding.ActivitySignUpBinding
import com.yulys.jobsearch.importantFunctions.LoadingDialog
import com.yulys.jobsearch.importantFunctions.SocialLogin
import com.yulys.jobsearch.interfaces.StatusListener
import com.yulys.jobsearch.model.apiParams.SignUpParams
import com.yulys.jobsearch.model.apiParams.User
import com.yulys.jobsearch.utils.Constants
import com.yulys.jobsearch.utils.SessionManager
import com.yulys.jobsearch.viewModels.SignUpViewModel
import dagger.hilt.android.AndroidEntryPoint
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody
import org.json.JSONException
import java.util.regex.Pattern
import javax.inject.Inject


@AndroidEntryPoint
class SignUp : AppCompatActivity(), OnClickListener {
    private lateinit var binding: ActivitySignUpBinding
    lateinit var callBackManager: CallbackManager
    private lateinit var selectedRole: String
    private val viewModel: SignUpViewModel by viewModels()
    @Inject
    lateinit var sessionManager: SessionManager
    @Inject
    lateinit var loadingDialog: LoadingDialog
    var googleSignInClient: GoogleSignInClient? = null
    var firebaseAuth: FirebaseAuth? = null
    var token = ""
    var socialLoginId = ""
    var socialLoginFirstName = ""
    var socialLoginLastName = ""
    var socialLoginEmail = ""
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
                    if (selectedRole != "Select Role") {
                        binding.spinnerError.visibility = View.GONE
                    }
                }



            }

            override fun onNothingSelected(p0: AdapterView<*>?) {}
        }
        callBackManager = CallbackManager.Factory.create()
        LoginManager.getInstance().registerCallback(callBackManager,
            object : FacebookCallback<LoginResult> {
                override fun onSuccess(loginResult: LoginResult) {
//                    val intent = Intent(this@LoginOption, SignUpAs::class.java)
//                    intent.putExtra("type", "facebook")
//                    startActivity(intent)
                    graphRequest()
                }

                override fun onCancel() {
                    Toast.makeText(this@SignUp, "facebook request cancel", Toast.LENGTH_SHORT).show()
                }

                override fun onError(exception: FacebookException) {
                    Toast.makeText(this@SignUp, "facebook login Exception: ${exception.message}", Toast.LENGTH_SHORT).show()
                }
            })
        firebaseAuth = FirebaseAuth.getInstance();
        // Initialize sign in options the client-id is copied form google-services.json file
        val googleSignInOptions = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(resources.getString(R.string.google_web_client_id))
            .requestEmail()
            .requestProfile()
            .build()

        // Initialize sign in client
        googleSignInClient = GoogleSignIn.getClient(this@SignUp, googleSignInOptions)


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
                if (!loadingDialog.isAdded()) {
                    loadingDialog.show(supportFragmentManager, "LoadingDialogSignUp")
                }
            } else if (loadingDialog.isAdded()){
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
        binding.fbLoginBtn.setOnClickListener(this)
        binding.appleLoginBtn.setOnClickListener(this)
        binding.googleLoginBtn.setOnClickListener {
            val intent = googleSignInClient!!.signInIntent
            startActivityForResult(intent, 100)
        }
        binding.showPasswordBtn.setOnClickListener(this)
        binding.showPasswordConfBtn.setOnClickListener(this)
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
        if (selectedRole == "" || selectedRole == "Select Role"){
            binding.spinnerError.visibility = View.VISIBLE
            return
        }
        if (binding.editPassword.text.isEmpty()){
//            binding.editPassword.error = "Please enter password"
            binding.editPassword.error = "Password must include at least 8 characters, a capital letter, a number, and a special character"
            binding.editPassword.requestFocus()
            return
        }
//        if (binding.editPassword.text.length < 8){
//
//            binding.editPassword.error = "password must greater than 8"
//            binding.editPassword.requestFocus()
//            return
//        }
        if (binding.editPassword.text.isNotEmpty()){
            val capitalLetterPattern = Pattern.compile(".*[A-Z].*")
            val numberPattern = Pattern.compile(".*[0-9].*")
            val specialCharacterPattern = Pattern.compile(".*[@#$%^&+=!].*")

            when {
                binding.editPassword.text.length < 8 ->{
//                  binding.editPassword.error = "password must greater than 8"
                    binding.editPassword.error = "Password must include at least 8 characters, a capital letter, a number, and a special character"
                    binding.editPassword.requestFocus()
                    return
                }
                !capitalLetterPattern.matcher(binding.editPassword.text).matches() -> {
//                  binding.editPassword.error = "Please enter at least one capital letter"
                    binding.editPassword.error = "Password must include at least 8 characters, a capital letter, a number, and a special character"
                    binding.editPassword.requestFocus()
                    return
                }
                !numberPattern.matcher(binding.editPassword.text).matches() -> {
//                  binding.editPassword.error = "Please enter at least one number"
                    binding.editPassword.error = "Password must include at least 8 characters, a capital letter, a number, and a special character"
                    binding.editPassword.requestFocus()
                    return
                }
                !specialCharacterPattern.matcher(binding.editPassword.text).matches() -> {
//                  binding.editPassword.error = "Please enter at least one special character"
                    binding.editPassword.error = "Password must include at least 8 characters, a capital letter, a number, and a special character"
                    binding.editPassword.requestFocus()
                    return
                }
            }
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
            R.id.fbLoginBtn -> {
                LoginManager.getInstance().logInWithReadPermissions(this, listOf("public_profile", "email"))
            }
            R.id.googleLoginBtn -> {
                binding.googleLoginBtn.performClick()
            }
            R.id.btnSignUp -> {
                signUpFunction()
            }
            R.id.appleLoginBtn -> {
                initiateAppleSignIn()
            }
            R.id.haveAccountBtn -> {
                val intent = Intent(this, Login::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                startActivity(intent)
                finish()
            }
            R.id.showPasswordBtn -> {
                val cursorPosition = binding.editPassword.selectionStart
                if (binding.editPassword.transformationMethod == PasswordTransformationMethod.getInstance()) {
                    (p0 as ImageView).setImageResource(R.drawable.eye_close)
                    // Show Password
                    binding.editPassword.transformationMethod = HideReturnsTransformationMethod.getInstance()
                } else {
                    (p0 as ImageView).setImageResource(R.drawable.eye_open)
                    // Hide Password
                    binding.editPassword.transformationMethod = PasswordTransformationMethod.getInstance()
                }
                binding.editPassword.setSelection(cursorPosition)
            }
            R.id.showPasswordConfBtn -> {
                val cursorPosition = binding.editPasswordConf.selectionStart
                if (binding.editPasswordConf.transformationMethod == PasswordTransformationMethod.getInstance()) {
                    (p0 as ImageView).setImageResource(R.drawable.eye_close)
                    // Show Password
                    binding.editPasswordConf.transformationMethod = HideReturnsTransformationMethod.getInstance()
                } else {
                    (p0 as ImageView).setImageResource(R.drawable.eye_open)
                    // Hide Password
                    binding.editPasswordConf.transformationMethod = PasswordTransformationMethod.getInstance()
                }
                binding.editPasswordConf.setSelection(cursorPosition)
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        callBackManager.onActivityResult(requestCode, resultCode, data)
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 100) {
            googleSignInMethod(data)
        }
    }
    private fun socialLogin(provider: String){

        if (socialLoginId.isEmpty()){
            Toast.makeText(this, "social login id empty", Toast.LENGTH_SHORT).show()
            return
        }
        if (socialLoginEmail.isEmpty()){
            Toast.makeText(this, "social login email empty", Toast.LENGTH_SHORT).show()
            return
        }

        val map: java.util.HashMap<String, Any> = java.util.HashMap()
        val user: java.util.HashMap<String, Any> = java.util.HashMap()
        user["first_name"] = socialLoginFirstName
        user["last_name"] = socialLoginLastName
        user["email"] = socialLoginEmail
        user["provider"] = provider
        user["uid"] = socialLoginId

        map["user"] = user

        val json = Gson().toJson(map)
        val requestBody: RequestBody = RequestBody.create("application/json".toMediaTypeOrNull(), json)

        val frags = SocialLogin.newInstance(requestBody, object : StatusListener {
            override fun onStatus(status: Pair<String, String>) {
                if (status.second == "true"){ // role selected
                    if (status.first == "user"){
                        val intent = Intent(this@SignUp, JobSeekerMain::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                        startActivity(intent)
                    }else if (status.first == "employer") {
                        val intent = Intent(this@SignUp, EmployerMain::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                        startActivity(intent)
                    }

                }else { // role not selected
                    val intent = Intent(this@SignUp, SignUpAs::class.java)
                    startActivity(intent)
                }
                finish()
            }
        })
        frags.show(supportFragmentManager, "SocialLogin")
    }

    private fun googleSignInMethod(data: Intent?){
        // When request code is equal to 100 initialize task
        val signInAccountTask: Task<GoogleSignInAccount> = GoogleSignIn.getSignedInAccountFromIntent(data)
        // check condition
        if (signInAccountTask.isSuccessful) {
            // When google sign in successful initialize string
//            Toast.makeText(this, "Google sign in successful", Toast.LENGTH_SHORT).show()
            // Initialize sign in account
            try {
                // Initialize sign in account
                val googleSignInAccount: GoogleSignInAccount = signInAccountTask.getResult(
                    ApiException::class.java)
                val authCredential = GoogleAuthProvider.getCredential(googleSignInAccount.idToken, null)
                // Check credential
                firebaseAuth!!.signInWithCredential(authCredential)
                    .addOnCompleteListener(this) { task ->
                        // Check condition
                        if (task.isSuccessful) {
                            // When task is successful redirect to profile activity display Toast
                            socialLoginId = googleSignInAccount.id.toString()
                            socialLoginEmail = googleSignInAccount.email.toString()
                            socialLoginFirstName = googleSignInAccount.givenName.toString()
                            socialLoginLastName = googleSignInAccount.familyName.toString()
                            sessionManager.logoutGoogle()
                            socialLogin(Constants.socialLoginProvider[0])
//
//                            Toast.makeText(this, "Firebase authentication successful  ${googleSignInAccount.email}  ${googleSignInAccount.displayName}", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(this, "Authentication Failed :${task.exception?.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
            } catch (e: ApiException) {
                e.printStackTrace()
            }
        }
    }

    private fun graphRequest(){
        var accessToken = AccessToken.getCurrentAccessToken()
//    var isLoggedIn = accessToken != null && !accessToken!!.isExpired
        var request = GraphRequest.newMeRequest(accessToken) { obj, response ->
            obj?.let {
                try {
                    socialLoginId = it.getString("id").toString()
                    socialLoginFirstName = it.getString("first_name").toString()
                    socialLoginLastName = it.getString("last_name").toString()
                    if (it.has("email")) {
                        socialLoginEmail = it.getString("email").toString()
                    }
                    LoginManager.getInstance().logOut() // logout from facebook
                    Log.d("profileData", "id:$socialLoginId \nname:$socialLoginFirstName $socialLoginLastName \nemail:$socialLoginEmail")

                    socialLogin(Constants.socialLoginProvider[1])

                }catch (e: JSONException){
                    Toast.makeText(this, "error in json data from facebook", Toast.LENGTH_SHORT).show()
                }
            }?: run {
                Toast.makeText(this@SignUp, "json data is null from facebook", Toast.LENGTH_SHORT).show()
            }

        }
        val parameters = Bundle().apply {
//            this.putString("fields", "id,name,email")
            this.putString("fields", "last_name,first_name,email")
        }
        request.parameters = parameters
        request.executeAsync()
    }

    private fun initiateAppleSignIn() {
        val provider = OAuthProvider.newBuilder("apple.com")
        provider.setScopes(arrayOf("email").toMutableList())

        FirebaseAuth.getInstance()
            .startActivityForSignInWithProvider(this, provider.build())
            .addOnSuccessListener {
                // Sign-in successful, you can access the signed-in user using it
                val user = it.user
                val providerData = user?.providerData?.get(0) // Assuming there is only one provider

                // Extract user information
                val loginId = user?.uid
                val firstName = providerData?.displayName?.split(" ")?.getOrNull(0) ?: ""
                val lastName = providerData?.displayName?.split(" ")?.getOrNull(1) ?: ""
                val email = providerData?.email ?: ""
//                val providerId = providerData?.providerId ?: ""

                // Log or use the extracted information as needed
//                Log.d("Apple Sign", "Login ID: $loginId")
//                Log.d("Apple Sign", "First Name: $firstName")
//                Log.d("Apple Sign", "Last Name: $lastName")
//                Log.d("Apple Sign", "Email: $email")
//                Log.d("Apple Sign", "Provider ID: $providerId")

                socialLoginId = loginId.toString()
                socialLoginEmail = email
                socialLoginFirstName = firstName
                socialLoginLastName = lastName
                sessionManager.logoutAppleFirebase()
                socialLogin(Constants.socialLoginProvider[2])
            }
            .addOnFailureListener {
                // Handle sign-in failure
                Toast.makeText(this, "${it.message}", Toast.LENGTH_SHORT).show()
                Log.e("Apple Sign In", "Sign-in failed", it)
            }
    }
}

