package com.example.yulys.utils

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.widget.Toast
import androidx.annotation.NonNull
import com.example.yulys.activities.LoginOption
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.tasks.OnCompleteListener
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser

class SessionManager(context: Context) {

    private val userSessionPref = "userSession"
    var pref: SharedPreferences? = null
    var editor: SharedPreferences.Editor? = null
    var context: Context? = context
    private val privateMode = 0

    init {
        pref = context.getSharedPreferences(userSessionPref, privateMode)
        editor = pref?.edit()
    }

    /**
     * static preference key variables function which can be access in whole application
     * */
    companion object {
        const val userIdKey = "userId"
        const val firstNameKey = "firstName"
        const val lastNameKey = "lastName"
        const val emailKey = "email"
        const val roleKey = "roleKey"
    }


    /**
     * function to create user seession after login/signUp
     * @param userID person user id from login/signup api
     * @param firstName person first name from login/signup api
     * @param lastName person last name from login/signup api
     * @param email person email from login/signup api
     * */
    fun createUserSession(userID: Int, firstName: String?, lastName: String?, email: String?, role: String?) {
        editor!!.putInt(userIdKey, userID)
        editor!!.putString(firstNameKey, firstName)
        editor!!.putString(lastNameKey, lastName)
        editor!!.putString(emailKey, email)
        editor!!.putString(roleKey, role)
        editor!!.commit()
    }


    /**
     * function to remove user session from preference
     * */
    fun logoutUser() {
        editor!!.clear()
        editor!!.commit()
        val i = Intent(context, LoginOption::class.java)
        // Closing all the Activities
        i.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
        // Add new Flag to start new Activity
        i.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        context!!.startActivity(i)
    }

    fun logoutGoogle(){
        val firebaseAuth = FirebaseAuth.getInstance()
        val firebaseUser: FirebaseUser? = firebaseAuth.currentUser
        if (firebaseUser != null) {
            val googleSignInClient = GoogleSignIn.getClient(context!!, GoogleSignInOptions.DEFAULT_SIGN_IN)
            // Sign out from google
            googleSignInClient.signOut().addOnCompleteListener { task -> // Check condition
                if (task.isSuccessful) {
                    firebaseAuth.signOut()
                    Toast.makeText(context, "Logout successful", Toast.LENGTH_SHORT).show()
                    val i = Intent(context, LoginOption::class.java)
                    i.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                    i.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                    context!!.startActivity(i)
                }
            }
        }
    }
}