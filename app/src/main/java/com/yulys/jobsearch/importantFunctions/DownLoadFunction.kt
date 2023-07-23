package com.yulys.jobsearch.importantFunctions

import android.util.Log
import com.yulys.jobsearch.interfaces.StatusListener
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.*
import java.net.HttpURLConnection
import java.net.MalformedURLException
import java.net.URL


class DownLoadFunction {

    private val tag = "Download"
    suspend fun downloadFile(fileUrl: String, directory: File, statusListener: StatusListener) {
        val megaByte = 1024 * 1024
        try {
            Log.v(tag, "downloadFile() invoked ")
            Log.v(tag, "downloadFile() fileUrl $fileUrl")
            Log.v(tag, "downloadFile() directory $directory")
            withContext(Dispatchers.IO){
                val url = URL(fileUrl)
                val urlConnection: HttpURLConnection = url.openConnection() as HttpURLConnection
                urlConnection.requestMethod = "GET"
                urlConnection.connect()
                val inputStream: InputStream = urlConnection.inputStream
                val fileOutputStream = FileOutputStream(directory)
                val totalSize: Int = urlConnection.contentLength
                val buffer = ByteArray(megaByte)
                var total: Long = 0
                var bufferLength: Int
                while (inputStream.read(buffer).also { bufferLength = it } > 0) {
                    total += bufferLength
                    if (totalSize > 0) {// only if total length is known
                        val progress = total * 100 / totalSize
                        Log.v(tag, "downloadFile Progress $progress")
                    }
                    withContext(Dispatchers.Main){
                        statusListener.onStatus(Pair(((total * 100 / totalSize).toInt()).toString(),""))
                    }
                    fileOutputStream.write(buffer, 0, bufferLength)
                }
                fileOutputStream.close()
            }
            Log.v(tag, "downloadFile() completed ")
        } catch (e: FileNotFoundException) {
            e.printStackTrace()
            Log.e(tag, "downloadFile() error" + e.message)
            Log.e(tag, "downloadFile() error" + e.stackTrace)
        } catch (e: MalformedURLException) {
            e.printStackTrace()
            Log.e(tag, "downloadFile() error" + e.message)
            Log.e(tag, "downloadFile() error" + e.stackTrace)
        } catch (e: IOException) {
            e.printStackTrace()
            Log.e(tag, "downloadFile() error" + e.message)
            Log.e(tag, "downloadFile() error" + e.stackTrace)
        }
    }
}