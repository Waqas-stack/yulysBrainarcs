package com.yulys.jobsearch.fcm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.TaskStackBuilder
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Color
import android.os.Build
import android.provider.Settings
import android.util.Log
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.yulys.jobsearch.R
import com.yulys.jobsearch.activities.ApplicationStatus
import com.yulys.jobsearch.activities.ChatScreen
import com.yulys.jobsearch.activities.JobApplicantDetail
import com.yulys.jobsearch.activities.JobDetail
import com.yulys.jobsearch.activities.Meeting
import com.yulys.jobsearch.activities.Splash
import com.yulys.jobsearch.app.AppController
import com.yulys.jobsearch.utils.Constants
import com.yulys.jobsearch.utils.SessionManager
import dagger.hilt.android.AndroidEntryPoint
import org.json.JSONObject
import javax.inject.Inject


@AndroidEntryPoint
class MyFirebasePushNotificationService: FirebaseMessagingService() {
    val TAG = "MyFirebasePushNotificationService"
    val NOTIFICATION_CHANNEL_ID = "10001"
    private var mNotificationManager: NotificationManager? = null
    private var mBuilder: NotificationCompat.Builder? = null
    var resultPendingIntent: PendingIntent? = null
    @Inject
    lateinit var sessionManager: SessionManager

    override fun onNewToken(token: String) {
        Log.d(TAG, "Refreshed token: $token")
        sessionManager.setFcmTokenSession(token)
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        if (remoteMessage.data.isNotEmpty()) {
            Log.d(TAG, "Message data payload: " + remoteMessage.data)
            val data: Map<String, String> = remoteMessage.data
            val title: String? = data["title"]
            val body: String? = data["body"]
            val metadata: Map<String, String> = remoteMessage.data
            showNotification(title.toString(), body.toString(), metadata)
        }
    }

    private fun handleMetaData(metaData: Map<String, String>): Triple<String, String, String>?{
        try {
            val json = JSONObject(metaData)
            Log.d(TAG, "message $json")
            val type = json.getString("type")
            if (type == "message"){
                val sender_id = json.getString("sender_id")
                val reciever_id = json.getString("reciever_id")
                val sender_name = json.getString("sender_name")
                val reciever_name = json.getString("reciever_name")
                val conversationId = json.getString("conversationId")

                Constants.notificationCount++
                val intent = Intent()
                intent.action = Constants.NotificationAction
                sendBroadcast(intent)
                return Triple(type, conversationId, sender_name)
            }else if (type == "job" || type == "job_decision"){
                val job_id = json.getString("job_id")
                val job_applicant = json.getString("job_applicant")
                return Triple(type, job_id, job_applicant)
            }else if (type == "industry_job"){
                val job_id = json.getString("job_id")
                val job_applicant = json.getString("industry_id")
                return Triple(type, job_id, job_applicant)
            }else if (type == "meeting"){
                val job_id = json.getString("job_id")
                val status = "meeting"
                return Triple(type, job_id, status)
            }
        }catch (e: Exception){
            Log.d(TAG, "${e.message}")
        }
        return null
    }

    /**
     * function to show notification
     * @param title title of notification
     * @param msg message to show in notification
     * @param data custom data if received
     * */
    private fun showNotification(title: String, msg: String, data: Map<String, String>) {

        val triple = handleMetaData(data)

        var resultIntent: Intent? = null
        if (triple?.first == "message") {
            resultIntent = Intent(this, ChatScreen::class.java)
            triple?.let {
                it.second?.let { it1 -> resultIntent!!.putExtra("conversationId", it1.toInt()) }
                resultIntent!!.putExtra("title", it.third)
                resultIntent!!.putExtra("status", "New Message")
            }
        }else if (triple?.first == "job") {
            resultIntent = Intent(this, JobApplicantDetail::class.java)
            triple?.let {
                resultIntent!!.putExtra("type", it.first)
                resultIntent!!.putExtra("jobId", it.second.toInt())
                resultIntent!!.putExtra("job_applicant", it.third.toInt())
                resultIntent!!.putExtra("status", "New Job")
            }
        }else if (triple?.first == "industry_job") {
            resultIntent = Intent(this, JobDetail::class.java)
            triple?.let {
                resultIntent!!.putExtra("type", it.first)
                resultIntent!!.putExtra("jobId", it.second.toInt())
                resultIntent!!.putExtra("job_applicant", it.third.toInt())
                resultIntent!!.putExtra("status", "New Job")
            }
        }else if (triple?.first == "job_decision") {
            resultIntent = Intent(this, ApplicationStatus::class.java)
            triple?.let {
                resultIntent!!.putExtra("type", it.first)
                resultIntent!!.putExtra("jobId", it.second.toInt())
                resultIntent!!.putExtra("job_applicant", it.third.toInt())
                resultIntent!!.putExtra("status", "Update Job")
            }
        }else if (triple?.first == "meeting") {
            resultIntent = Intent(this, Meeting::class.java)
            triple?.let {
                resultIntent!!.putExtra("type", it.first)
                resultIntent!!.putExtra("jobId", it.second.toInt())
                resultIntent!!.putExtra("status", "meeting")
            }
        }else {
            resultIntent = Intent(this, Splash::class.java)
            triple?.let {
                resultIntent.putExtra("type", it.first)
                resultIntent.putExtra("conversationId", it.second)
                resultIntent.putExtra("sender_name", it.third)
            }
        }


// Create the TaskStackBuilder and add the intent, which inflates the back stack
        val stackBuilder: TaskStackBuilder = TaskStackBuilder.create(this)
        stackBuilder.addNextIntentWithParentStack(resultIntent)
        // Get the PendingIntent containing the entire back stack
        resultIntent.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK
        val intent = PendingIntent.getActivity(this, 0,
            resultIntent, PendingIntent.FLAG_CANCEL_CURRENT or PendingIntent.FLAG_IMMUTABLE)

//        resultPendingIntent = stackBuilder.getPendingIntent(0, PendingIntent.FLAG_UPDATE_CURRENT  or PendingIntent.FLAG_IMMUTABLE)
        val icon = BitmapFactory.decodeResource(resources, R.drawable.yulys_icon)
        mBuilder = NotificationCompat.Builder(this)
        mBuilder?.let {
            it.setSmallIcon(R.drawable.yulys_icon)
            it.setLargeIcon(icon)
            it.setContentTitle(title)
                .setContentText(msg)
                .setAutoCancel(true)
                .setSound(Settings.System.DEFAULT_NOTIFICATION_URI)
                .setContentIntent(intent)

            mNotificationManager = this.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val importance = NotificationManager.IMPORTANCE_HIGH
                val notificationChannel = NotificationChannel(
                    NOTIFICATION_CHANNEL_ID, "NOTIFICATION_CHANNEL_NAME", importance)
                notificationChannel.enableLights(true)
                notificationChannel.lightColor = Color.RED
                notificationChannel.enableVibration(true)
                notificationChannel.vibrationPattern =
                    longArrayOf(100, 200, 300, 400, 500, 400, 300, 200, 400)
                assert(mNotificationManager != null)
                it.setChannelId(NOTIFICATION_CHANNEL_ID)
                mNotificationManager!!.createNotificationChannel(notificationChannel)
            }
            assert(mNotificationManager != null)
            mNotificationManager!!.notify(0 /* Request Code */, it.build())
        }
    }
}
