package com.example.yulys.utils

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat.startActivityForResult
import com.example.yulys.R
import com.example.yulys.activities.LoginOption
import com.example.yulys.activities.SignUpAs
import com.example.yulys.app.AppController
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider

class GoogleLogin(context: Context): ComponentActivity() {
    @SuppressLint("StaticFieldLeak")
    private var googleSignInClient: GoogleSignInClient? = null
    var firebaseAuth: FirebaseAuth? = null

    var googleSignInCallBack: ActivityResultLauncher<Intent>? = null

    init {
        firebaseAuth = FirebaseAuth.getInstance()
        // Initialize sign in options the client-id is copied form google-services.json file
        val googleSignInOptions = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(AppController.appContext.resources.getString(R.string.google_web_client_id))
            .requestEmail()
            .requestProfile()
            .build()

        // Initialize sign in client
        googleSignInClient = GoogleSignIn.getClient(AppController.appContext, googleSignInOptions)

        googleSignInCallBack = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()) { result: ActivityResult ->
            if (result.resultCode == Activity.RESULT_OK) {
                // When request code is equal to 100 initialize task
                val signInAccountTask: Task<GoogleSignInAccount> = GoogleSignIn.getSignedInAccountFromIntent(result.data)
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
                                    val intent = Intent(AppController.appContext, SignUpAs::class.java)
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

    fun loginCall(){
        val intent = googleSignInClient!!.signInIntent
//        startActivityForResult(intent, 100)
        googleSignInCallBack?.launch(intent)
    }

    fun logoutGoogle(){
        val firebaseUser: FirebaseUser? = firebaseAuth?.currentUser
        if (firebaseUser != null) {
            val googleSignInClient = GoogleSignIn.getClient(AppController.appContext, GoogleSignInOptions.DEFAULT_SIGN_IN)
            // Sign out from google
            googleSignInClient.signOut().addOnCompleteListener { task -> // Check condition
                if (task.isSuccessful) {
                    firebaseAuth?.signOut()
                    Toast.makeText(AppController.appContext, "Logout successful", Toast.LENGTH_SHORT).show()
                    val i = Intent(AppController.appContext, LoginOption::class.java)
                    i.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                    i.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                    AppController.appContext.startActivity(i)
                }
            }
        }
    }
}