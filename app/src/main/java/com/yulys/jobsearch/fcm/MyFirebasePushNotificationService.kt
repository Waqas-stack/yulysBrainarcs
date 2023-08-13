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
import com.yulys.jobsearch.activities.Splash
import com.yulys.jobsearch.utils.SessionManager
import dagger.hilt.android.AndroidEntryPoint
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
            showNotification(title.toString(), body.toString(), "")
        }
    }

    /**
     * function to show notification
     * @param title title of notification
     * @param msg message to show in notification
     * @param data custom data if received
     * */
    private fun showNotification(title: String, msg: String, data: String) {

        // Create an Intent for the activity you want to start
        val resultIntent = Intent(this, Splash::class.java)
// Create the TaskStackBuilder and add the intent, which inflates the back stack
        val stackBuilder: TaskStackBuilder = TaskStackBuilder.create(this)
        stackBuilder.addNextIntentWithParentStack(resultIntent)
        // Get the PendingIntent containing the entire back stack
        resultPendingIntent = stackBuilder.getPendingIntent(0, PendingIntent.FLAG_IMMUTABLE)
        val icon = BitmapFactory.decodeResource(resources, R.drawable.yulys_icon)
        mBuilder = NotificationCompat.Builder(this)
        mBuilder?.let {
            it.setSmallIcon(R.drawable.yulys_icon)
            it.setLargeIcon(icon)
            it.setContentTitle(title)
                .setContentText(msg)
                .setAutoCancel(true)
                .setSound(Settings.System.DEFAULT_NOTIFICATION_URI)
                .setContentIntent(resultPendingIntent)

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
