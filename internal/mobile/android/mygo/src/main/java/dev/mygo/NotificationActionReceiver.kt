package dev.mygo

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper

/**
 * Hears the tap of a notification's action that runs in the background
 * (mygo.NotificationAction without Foreground), which HostImpl.post's
 * PendingIntent sends. Go starts without the Activity when the app is not
 * running, as for the background plugin's worker; the notification goes,
 * as Android leaves one whose action was tapped, and Go hears the action.
 */
class NotificationActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getStringExtra("mygo.notification") ?: return
        val action = intent.getStringExtra("mygo.notification.action") ?: return
        val result = goAsync()
        Handler(Looper.getMainLooper()).post {
            try {
                HostImpl.startHeadless(context.applicationContext)
                HostImpl.cancelNotification(context, id)
                Go.send(Event.notificationAction(id, action))
            } finally {
                result.finish()
            }
        }
    }
}
