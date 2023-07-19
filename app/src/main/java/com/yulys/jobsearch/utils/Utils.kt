package com.yulys.jobsearch.utils

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.ContentResolver
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.database.Cursor
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.DocumentsContract
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.yulys.jobsearch.R
import com.yulys.jobsearch.model.CountryCodeModel
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import java.net.URISyntaxException


object Utils {

    fun getPdfFileName(context: Context, uri: Uri): String {
        val returnCursor: Cursor = context.contentResolver.query(uri, null, null, null, null)!!
        val nameIndex: Int = returnCursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        returnCursor.moveToFirst()
        val name: String = returnCursor.getString(nameIndex)
        returnCursor.close()
        return name
    }

    fun getPathFromUri(context: Context, uri: Uri, type: String): String? {
        val contentResolver: ContentResolver = context.contentResolver

        // Create a temporary file to copy the content
        var tempFile: File? = null
        when(type){
            "pdf" -> tempFile = createTempFile(context)
            "image" -> tempFile = createTempImageFile(context)
        }

        try {
            val inputStream: InputStream? = contentResolver.openInputStream(uri)
            inputStream?.use { input ->
                val outputStream = FileOutputStream(tempFile)
                outputStream.use { output ->
                    val buffer = ByteArray(4 * 1024) // 4KB buffer size
                    var read: Int
                    while (input.read(buffer).also { read = it } != -1) {
                        output.write(buffer, 0, read)
                    }
                    output.flush()
                }
            }
            return tempFile?.absolutePath
        } catch (e: IOException) {
            e.printStackTrace()
        }
        return null
    }

    private fun createTempFile(context: Context): File {
        val tempDir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
        return File.createTempFile("temp_", ".pdf", tempDir)
    }
    fun createTempImageFile(context: Context): File {
        val tempDir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        return File.createTempFile("temp_", ".png", tempDir)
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
            ContextCompat.checkSelfPermission(
                context!!,
                Manifest.permission.READ_MEDIA_IMAGES
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            ContextCompat.checkSelfPermission(
                context!!,
                Manifest.permission.READ_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED
        }
    }

    fun checkCameraPermissions(context: Context?): Boolean {
        return ContextCompat.checkSelfPermission(
                context!!,
                Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
    }

    fun shouldShowRequestPermissionRationalForCamera(activity: Activity?): Boolean {
        return ActivityCompat.shouldShowRequestPermissionRationale(
                activity!!,
                Manifest.permission.CAMERA
            )
    }

    fun shouldShowRequestPermissionRational(activity: Activity?): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.shouldShowRequestPermissionRationale(
                activity!!,
                Manifest.permission.READ_MEDIA_IMAGES
            )
        } else {
            ActivityCompat.shouldShowRequestPermissionRationale(
                activity!!,
                Manifest.permission.READ_EXTERNAL_STORAGE
            )
        }
    }
}