package com.yulys.jobsearch.utils

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.widget.Toast
import com.facebook.login.LoginManager
import com.yulys.jobsearch.activities.LoginOption
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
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
        const val roleSelectedKey = "roleSelectedKey"
        const val tokenKey = "tokenKey"
        const val mobileCodeKey = "mobileCodeKey"
        const val mobileKey = "mobileKey"
        const val isSocialKey = "isSocialKey"
        const val countryKey = "countryKey"
        const val stateKey = "stateKey"
        const val genderKey = "genderKey"
        const val cityKey = "cityKey"
        const val addressKey = "addressKey"
        const val zipCodeKey = "zipCodeKey"
        const val raceKey = "raceKey"
        const val veteranStatusKey = "veteranStatusKey"
        const val disabilityKey = "disabilityKey"
        const val imageKey = "imageKey"
        const val documentKey = "documentKey"
        const val fcmTokenKey = "fcmTokenKey"
    }


    /**
     * function to create user seession after login/signUp
     * @param userID person user id from login/signup api
     * @param firstName person first name from login/signup api
     * @param lastName person last name from login/signup api
     * @param email person email from login/signup api
     * */
    fun createUserSession(userID: Int, firstName: String?, lastName: String?, email: String?,
                          role: String?, token: String, isSocialLogin: Boolean, mobileCode: String?,
                          mobile: String?, country: String?, state: String?, gender: String?,
                          city: String?, address: String?, zipCode: String?, race: String?,
                          veteranStatus: String?, disability: String?, image: String?, document: String?) {
        editor!!.putInt(userIdKey, userID)
        editor!!.putString(firstNameKey, firstName)
        editor!!.putString(lastNameKey, lastName)
        editor!!.putString(emailKey, email)
        editor!!.putString(roleKey, role)
        editor!!.putString(tokenKey, token)
        editor!!.putString(mobileCodeKey, mobileCode)
        editor!!.putString(mobileKey, mobile)
        editor!!.putString(countryKey, country)
        editor!!.putString(stateKey, state)
        editor!!.putString(genderKey, gender)
        editor!!.putString(cityKey, city)
        editor!!.putString(addressKey, address)
        editor!!.putString(zipCodeKey, zipCode)
        editor!!.putString(raceKey, race)
        editor!!.putString(veteranStatusKey, veteranStatus)
        editor!!.putString(disabilityKey, disability)
        editor!!.putString(imageKey, image)
        editor!!.putString(documentKey, document)
        editor!!.putBoolean(isSocialKey, isSocialLogin)
        editor!!.commit()
    }

    /**
     * function to save Firebase token
     * @param fcmToken firebase token to be save in preference
     * */
    fun setFcmTokenSession(fcmToken: String?) {
        editor!!.putString(fcmTokenKey, fcmToken)
        editor!!.commit()
    }

    /**
     * function to save role
     * @param role role to be save in preference
     * */
    fun setRoleSession(role: String?) {
        editor!!.putString(roleKey, role)
        editor!!.commit()
    }

    /**
     * function to save isRoleSelected
     * @param role is role selected to be save in preference
     * */
    fun setIsRoleSelectedSession(role: Boolean) {
        editor!!.putBoolean(roleSelectedKey, role)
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

    fun getValue(key: String): String{
        return pref?.getString(key, "").toString()
    }

    fun getIntValue(key: String): Int{
        return pref?.getInt(key, 0)!!.toInt()
    }

    fun getBooleanValue(key: String): Boolean{
        return pref?.getBoolean(key, false)!!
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
//                    val i = Intent(context, LoginOption::class.java)
//                    i.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
//                    i.flags = Intent.FLAG_ACTIVITY_NEW_TASK
//                    context!!.startActivity(i)
                }
            }
        }
    }

    fun logoutAppleFirebase() {
        val firebaseAuth = FirebaseAuth.getInstance()
        val firebaseUser: FirebaseUser? = firebaseAuth.currentUser

        if (firebaseUser != null) {
            firebaseAuth.signOut()
        }
    }

}