package com.example.yulys.activities

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.view.View.OnClickListener
import android.widget.Toast
import com.example.yulys.R
import com.example.yulys.databinding.ActivityLoginBinding
import com.example.yulys.databinding.ActivityLoginOptionBinding
import com.example.yulys.utils.GoogleLogin
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider

class LoginOption : AppCompatActivity(), OnClickListener {
    private lateinit var binding: ActivityLoginOptionBinding
    var googleSignInClient: GoogleSignInClient? = null
    var firebaseAuth: FirebaseAuth? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginOptionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        init()
        setOnClick()
    }


    private fun init(){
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
                val intent = Intent(this, SignUpAs::class.java)
                startActivity(intent)
            }
            R.id.googleLoginBtn -> {
                binding.googleLoginBtn.performClick()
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
                    val googleSignInAccount: GoogleSignInAccount = signInAccountTask.getResult(
                        ApiException::class.java)
                    val authCredential = GoogleAuthProvider.getCredential(googleSignInAccount.idToken, null)
                    // Check credential
                    firebaseAuth!!.signInWithCredential(authCredential)
                        .addOnCompleteListener(this) { task ->
                            // Check condition
                            if (task.isSuccessful) {
                                // When task is successful redirect to profile activity display Toast
                                val intent = Intent(this@LoginOption, SignUpAs::class.java)
                                intent.putExtra("email", googleSignInAccount.email)
                                intent.putExtra("name", googleSignInAccount.displayName)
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