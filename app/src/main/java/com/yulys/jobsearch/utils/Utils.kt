package com.yulys.jobsearch.utils

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.database.Cursor
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.yulys.jobsearch.R
import com.yulys.jobsearch.model.CountryCodeModel


object Utils {

    fun getPdfFileName(context: Context, uri: Uri): String {
        val returnCursor: Cursor = context.contentResolver.query(uri, null, null, null, null)!!
        val nameIndex: Int = returnCursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        returnCursor.moveToFirst()
        val name: String = returnCursor.getString(nameIndex)
        returnCursor.close()
        return name
    }

    fun loadJSONFromAsset(context: Context?): ArrayList<CountryCodeModel?> {
        var userArray: ArrayList<CountryCodeModel?>? = null
        val jsonFileString = getJsonFromAssets(context!!)
        Log.i("data", jsonFileString.toString())
        val gson = Gson()
        // Reader reader = new InputStreamReader(ims);
        val userListType = object : TypeToken<ArrayList<CountryCodeModel?>?>() {}.type
        userArray = gson.fromJson<ArrayList<CountryCodeModel?>>(jsonFileString, userListType)
        return userArray
    }

    private fun getJsonFromAssets(context: Context): String {
        return context.resources.openRawResource(R.raw.country_code_flag)
            .bufferedReader().use { it.readText() }
    }

    fun storagePermissions(): Array<String> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(Manifest.permission.READ_MEDIA_IMAGES)
        } else {
            arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
    }

    fun checkStoragePermissions(context: Context?): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context!!,
                Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED
        } else {
            ContextCompat.checkSelfPermission(context!!,
                Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
        }
    }

    fun shouldShowRequestPermissionRational(activity: Activity?): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.shouldShowRequestPermissionRationale(activity!!,
                Manifest.permission.READ_MEDIA_IMAGES)
        } else {
            ActivityCompat.shouldShowRequestPermissionRationale(activity!!,
                        Manifest.permission.READ_EXTERNAL_STORAGE)
        }
    }
}