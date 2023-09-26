package com.yulys.jobsearch.utils

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.DownloadManager
import android.content.ContentResolver
import android.content.Context
import android.content.pm.PackageManager
import android.database.Cursor
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.OpenableColumns
import android.provider.Settings
import android.util.Log
import android.webkit.MimeTypeMap
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.messaging.FirebaseMessaging
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.yulys.jobsearch.R
import com.yulys.jobsearch.model.CountryCodeModel
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import java.text.DateFormat
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone


object Utils {

    fun getDeviceID(context: Context): String{
        return Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
    }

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
            "doc", "docx", "pdf" -> tempFile = createTempPdfFile(context, getPdfFileName(context, uri))
            "image" -> tempFile = createTempImageFile(context, getPdfFileName(context, uri))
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

    fun createTempPdfFile(context: Context, filename: String): File {
//        val timeStamp: String = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
//        val imageFileName = "PDF_" + timeStamp + "_"
        val tempDir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
//        return File.createTempFile(filename, ".pdf", tempDir)
        return File(tempDir, filename)
    }

//    fun createTempPdfFile(extension: String): File {
//        val timeStamp: String = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
//        val imageFileName = "file_" + timeStamp + "_"
//        val tempDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
//        return File(tempDir, "$imageFileName.$extension")
//    }

    fun getFileExtension(filename: String): String {
        return filename.substringAfterLast('.', "")
    }

    fun getFileNameFromLink(filename: String): String {
        return filename.substringAfterLast('/', "")
    }
    fun createTempImageFile(context: Context, filename: String? = null): File {
        val timeStamp: String = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        var imageFileName = ""
        if (filename == null) {
            imageFileName = "IMAGE_" + timeStamp + "_"
        }else {
            imageFileName = filename
        }
        val tempDir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        return File.createTempFile(imageFileName, ".png", tempDir)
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

    fun downloadFile(context: Context, url: String) {
        val downloadManager = context.getSystemService(DownloadManager::class.java)
        val fileName= getFileNameFromUri(url)
        val request = DownloadManager.Request(url.toUri())
            .setMimeType(parseMimeType(url))
            .setAllowedNetworkTypes(DownloadManager.Request.NETWORK_MOBILE)
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setTitle(fileName)
//            .addRequestHeader("Authorization", "Bearer <token>")
            .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
        downloadManager.enqueue(request)
    }
    private fun parseMimeType(url: String): String {
        val file = File(url)
        val map = MimeTypeMap.getSingleton()
        val ext = MimeTypeMap.getFileExtensionFromUrl(file.name)
        var type = map.getMimeTypeFromExtension(ext)
        type = type ?: "*/*"
        return type
    }
    private fun getFileNameFromUri(url: String): String {
        return url.substring( url.lastIndexOf('/')+1, url.length)
    }

    /**
     * function to get current date
     * */
    fun getCurrentDate(): String? {
        val c = Calendar.getInstance().time
        val simpleDateFormat = SimpleDateFormat(Constants.dateFormat, Locale.getDefault())
        simpleDateFormat.timeZone = TimeZone.getTimeZone("UTC")
        return simpleDateFormat.format(c.time)
    }

    /**
     * function to check dates (same or not)
     * @param firstDate date to compare
     * @param secondDate current date with whom it will be compared
     * */
    fun checkDateAreEqualOrNot(firstDate: String, secondDate: String): Boolean {
        val df = SimpleDateFormat(Constants.dateFormat, Locale.getDefault())
        df.timeZone = TimeZone.getTimeZone("UTC")
        var date1: Date? = null
        var date2: Date? = null
        try {
            date1 = df.parse(firstDate)
            date2 = df.parse(secondDate)
        } catch (e: ParseException) {
            e.printStackTrace()
        }

        date1?.let {

        }
        val formattedDate = df.format(date1)
        val formattedDate2 = df.format(date2)
        val da = formattedDate.split("T".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
        val da2 = formattedDate2.split("T".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
        val sa = da[0]
        val sa2 = da2[0]
        val f1 = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        var date3: Date? = null
        var date4: Date? = null
        try {
            date3 = f1.parse(sa)
            date4 = f1.parse(sa2)
        } catch (e: ParseException) {
            e.printStackTrace()
        }
        val compare = date3!!.compareTo(date4)

//        compare > 0, if date1 is greater than date2
//        compare = 0, if date1 is equal to date2
//        compare < 0, if date1 is smaller than date2
        return compare == 0
    }


    /**
     * function to get current time from date type 2
     * */
    fun convertUTCToLocal2(s: String): String? {
        val df = SimpleDateFormat(Constants.dateFormat, Locale.getDefault())
        df.timeZone = TimeZone.getTimeZone("UTC")
        var date: Date? = null
        try {
            date = df.parse(s)
        } catch (e: ParseException) {
            e.printStackTrace()
        }
        df.timeZone = TimeZone.getDefault()
        val formattedDate = df.format(date)
        val da = formattedDate.split("T".toRegex()).toTypedArray()
        val sa = da[1]
        val f1: DateFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault()) //HH for hour of the day (0 - 23)
        var d: Date? = null
        try {
            d = f1.parse(sa)
        } catch (e: ParseException) {
            e.printStackTrace()
        }
        val f2: DateFormat = SimpleDateFormat("h:mm a", Locale.getDefault())
        f2.format(d).lowercase() // "12:18am"
        return f2.format(d)
    }

    /**
     * function for getting date difference
     * @param firstDate date to be compare
     * @param secondDate date to be compare
     * */
    fun printDateDifference(firstDate: String, secondDate: String): Triple<Long, Long, Long> {
        val df = SimpleDateFormat(Constants.dateFormat, Locale.getDefault())
        df.timeZone = TimeZone.getTimeZone("UTC")
        var date1: Date? = null
        var date2: Date? = null
        try {
            date1 = df.parse(firstDate)
            date2 = df.parse(secondDate)
        } catch (e: ParseException) {
            e.printStackTrace()
        }

        //milliseconds
        var different = date2!!.time - date1!!.time
        println("startDate : $date1")
        println("endDate : $date2")
        println("different : $different")
        val secondsInMilli: Long = 1000
        val minutesInMilli = secondsInMilli * 60
        val hoursInMilli = minutesInMilli * 60
        val daysInMilli = hoursInMilli * 24
        val elapsedDays = different / daysInMilli
        different %= daysInMilli
        val elapsedHours = different / hoursInMilli
        different %= hoursInMilli
        val elapsedMinutes = different / minutesInMilli
        different %= minutesInMilli
        val elapsedSeconds = different / secondsInMilli
        Log.d("dte", "$elapsedDays days $elapsedHours Hours")

//        String remainingTime = elapsedDays+" days "+elapsedHours+" Hours "+elapsedMinutes+" Mins";
        return Triple(elapsedDays, elapsedHours, elapsedMinutes)
    }

    /**
     * function to get day Name from date
     * @param date from where get day name
    */
    fun getDayName(date: String?): String? {
        val inFormat = SimpleDateFormat(Constants.dateFormat, Locale.getDefault())
        var datee: Date? = null
        try {
            datee = inFormat.parse(date)
        } catch (e: ParseException) {
            e.printStackTrace()
        }
        val outFormat =
            SimpleDateFormat("EEEE", Locale.getDefault())
        return outFormat.format(datee)
    }

    /**
     * function to get only date from full date param
     * @param date from where to get only date
     * */
    fun getDateOnlyFromFullDate(date: String?): String? {
        val inFormat = SimpleDateFormat(Constants.dateFormat, Locale.getDefault())
        var datee: Date? = null
        try {
            datee = inFormat.parse(date)
        } catch (e: ParseException) {
            e.printStackTrace()
        }
        val outFormat =
            SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return outFormat.format(datee)
    }
}