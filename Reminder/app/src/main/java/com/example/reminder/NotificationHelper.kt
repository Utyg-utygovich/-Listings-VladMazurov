package com.example.reminder

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
private const val CHANNEL_ID = "reminders"

fun createNotificationChannel(context: Context) {

    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
    val channel = NotificationChannel(
        CHANNEL_ID,
        context.getString(R.string.channel_name),
        NotificationManager.IMPORTANCE_DEFAULT
    )
    val manager = context.getSystemService(NotificationManager::class.java)
    manager.createNotificationChannel(channel)
}

fun showReminder(context: Context, text: String) {
    val openApp = Intent(context, MainActivity::class.java)
    val pendingIntent = PendingIntent.getActivity(context, 0, openApp,
        PendingIntent.FLAG_IMMUTABLE)
    val notification = NotificationCompat.Builder(context, CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_notification)
        .setContentTitle(context.getString(R.string.notification_title))
        .setContentText(text)
        .setContentIntent(pendingIntent)
        .setAutoCancel(true) // убрать уведомление после нажатия
        .build()
    val manager = NotificationManagerCompat.from(context)
    if (manager.areNotificationsEnabled()) {
        manager.notify(System.currentTimeMillis().toInt(), notification)
    }
}

