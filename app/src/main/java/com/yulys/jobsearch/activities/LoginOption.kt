package com.yulys.jobsearch.activities

import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.View.OnClickListener
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.facebook.*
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
import com.yulys.jobsearch.importantFunctions.SocialLogin
import com.yulys.jobsearch.R
import com.yulys.jobsearch.databinding.ActivityLoginOptionBinding
import com.yulys.jobsearch.interfaces.StatusListener
import com.yulys.jobsearch.utils.Constants
import com.yulys.jobsearch.utils.SessionManager
import com.yulys.jobsearch.viewModels.SocialLoginViewModel
import dagger.hilt.android.AndroidEntryPoint
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody
import org.json.JSONException
import java.security.MessageDigest
import java.security.NoSuchAlgorithmException
import java.util.*
import javax.inject.Inject


@AndroidEntryPoint
class LoginOption : AppCompatActivity(), OnClickListener {
    private lateinit var binding: ActivityLoginOptionBinding
    lateinit var callBackManager: CallbackManager
    private val viewModel: SocialLoginViewModel by viewModels()
    var googleSignInClient: GoogleSignInClient? = null
    var firebaseAuth: FirebaseAuth? = null
    @Inject
    lateinit var sessionManager: SessionManager
    var socialLoginId = ""
    var socialLoginFirstName = ""
    var socialLoginLastName = ""
    var socialLoginEmail = ""
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginOptionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        init()
        setOnClick()
//        printHashKey()
    }
    fun printHashKey() {
        try {
            val info: PackageInfo = packageManager.getPackageInfo(packageName, PackageManager.GET_SIGNATURES)
            for (signature in info.signatures?: emptyArray()) {
                val md: MessageDigest = MessageDigest.getInstance("SHA")
                md.update(signature.toByteArray())
                val hashKey: String = String(android.util.Base64.encode(md.digest(), 0))
                Log.i("KeyHash", "printHashKey() Hash Key: $hashKey")
            }
        } catch (e: NoSuchAlgorithmException) {
            Log.e("KeyHash", "printHashKey()", e)
        } catch (e: Exception) {
            Log.e("KeyHash", "printHashKey()", e)
        }
    }

    private fun init(){
        callBackManager = CallbackManager.Factory.create()
//        var accessToken = AccessToken.getCurrentAccessToken()
//        var isLoggedIn = accessToken != null && !accessToken.isExpired
//        if (isLoggedIn){ // facebook already logged In
//            val intent = Intent(this@LoginOption, SignUpAs::class.java)
//            intent.putExtra("type", "facebook")
//            startActivity(intent)
//        }
        LoginManager.getInstance().registerCallback(callBackManager,
            object : FacebookCallback<LoginResult> {
                override fun onSuccess(loginResult: LoginResult) {
//                    val intent = Intent(this@LoginOption, SignUpAs::class.java)
//                    intent.putExtra("type", "facebook")
//                    startActivity(intent)
                    graphRequest()
                }

                override fun onCancel() {
                    Toast.makeText(this@LoginOption, "facebook request cancel", Toast.LENGTH_SHORT).show()
                }

                override fun onError(exception: FacebookException) {
                    Toast.makeText(this@LoginOption, "facebook login Exception: ${exception.message}", Toast.LENGTH_SHORT).show()
                }
            })
        firebaseAuth = FirebaseAuth.getInstance()
        // Initialize sign in options the client-id is copied form google-services.json file
        val googleSignInOptions = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(resources.getString(R.string.google_web_client_id))
            .requestEmail()
            .requestProfile()
            .build()

        // Initialize sign in client
        googleSignInClient = GoogleSignIn.getClient(this@LoginOption, googleSignInOptions)
    }

    /**
     * function to set on click listeners
     * */
    private fun setOnClick(){
        binding.btnContinue.setOnClickListener(this)
        binding.fbLoginBtn.setOnClickListener(this)
        binding.googleLoginBtn.setOnClickListener(this)
        binding.appleLoginBtn.setOnClickListener(this)
        binding.donthaveAccountBtn.setOnClickListener(this)
        binding.googleLoginBtn.setOnClickListener {
            val intent = googleSignInClient!!.signInIntent
            startActivityForResult(intent, 100)
        }
    }


    /**
     * callback function for on click listeners
     * */
    override fun onClick(p0: View?) {
        when(p0?.id){
            R.id.fbLoginBtn -> {
                LoginManager.getInstance().logInWithReadPermissions(this, listOf("public_profile", "email"))
//                val intent = Intent(this, SignUpAs::class.java)
//                startActivity(intent)
            }
            R.id.googleLoginBtn -> {
                binding.googleLoginBtn.performClick()
            }
            R.id.appleLoginBtn -> {
                initiateAppleSignIn()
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

    /**
     * function to call facebook graph api for facebook login
     * */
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
                Toast.makeText(this@LoginOption, "json data is null from facebook", Toast.LENGTH_SHORT).show()
            }

        }
        val parameters = Bundle().apply {
//            this.putString("fields", "id,name,email")
            this.putString("fields", "last_name,first_name,email")
        }
        request.parameters = parameters
        request.executeAsync()
    }

    /**
     * function for google signIn after getting successful callback from google sdk
     * @param data param from activity result callBack
     * */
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
//                            val intent = Intent(this@LoginOption, SignUpAs::class.java)
//                            intent.putExtra("id", googleSignInAccount.id)
//                            intent.putExtra("email", googleSignInAccount.email)
//                            intent.putExtra("name", googleSignInAccount.displayName)
//                            intent.putExtra("type", "google")
//                            startActivity(intent)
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

    /**
     * function to create requestBody for social login & call its api
     * @param provider type of login e.g(Google, Facebook)
     * */
    private fun socialLogin(provider: String){

        if (socialLoginId.isEmpty()){
            Toast.makeText(this, "social login id empty", Toast.LENGTH_SHORT).show()
            return
        }
        if (socialLoginEmail.isEmpty()){
            Toast.makeText(this, "social login email empty", Toast.LENGTH_SHORT).show()
            return
        }

        val map: HashMap<String, Any> = HashMap()
        val user: HashMap<String, Any> = HashMap()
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
                        val intent = Intent(this@LoginOption, JobSeekerMain::class.java)
                        startActivity(intent)
                    }else if (status.first == "employer") {
                        val intent = Intent(this@LoginOption, EmployerMain::class.java)
                        startActivity(intent)
                    }

                }else { // role not selected
                    val intent = Intent(this@LoginOption, SignUpAs::class.java)
                    startActivity(intent)
                }
                finish()
            }
        })
//        frags.show(supportFragmentManager, "SocialLogin")

        if (!supportFragmentManager.isStateSaved) {
            frags.show(supportFragmentManager, "SocialLogin")
        }
    }

    /**
     * function to enable btn when api calling is finished
     * */
    private fun enableLoginBtn(){
        binding.fbLoginBtn.isEnabled = true
        binding.googleLoginBtn.isEnabled = true
        binding.btnContinue.isEnabled = true
    }

    /**
     * function to disable btn when api is calling
     * */
    private fun disableLoginBtn(){
        binding.fbLoginBtn.isEnabled = false
        binding.googleLoginBtn.isEnabled = false
        binding.btnContinue.isEnabled = false
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        callBackManager.onActivityResult(requestCode, resultCode, data)
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 100) {
            googleSignInMethod(data)
        }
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