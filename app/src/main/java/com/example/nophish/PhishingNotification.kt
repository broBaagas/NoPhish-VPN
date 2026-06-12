package com.example.nophish

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

const val PHISHING_NOTIFICATION_CHANNEL_ID = "phishing_alerts"
const val PHISHING_NOTIFICATION_ID = 1001

fun normalizeDetectedUrl(url: String): String {
    return url
        .trim()
        .removePrefix("https://")
        .removePrefix("http://")
        .removePrefix("www.")
        .substringBefore('?')
        .substringBefore('#')
        .trimEnd('/')
        .lowercase()
}

fun findPhishingAlert(url: String): PhishingAlert? {
    return phishingDatabase[normalizeDetectedUrl(url)]
}

fun Context.createPhishingNotificationChannel() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

    val channel = NotificationChannel(
        PHISHING_NOTIFICATION_CHANNEL_ID,
        "Peringatan Phishing",
        NotificationManager.IMPORTANCE_HIGH
    ).apply {
        description = "Notifikasi saat website berbahaya terdeteksi"
    }

    getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
}

fun Context.canPostPhishingNotifications(): Boolean {
    return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
}

fun Context.showPhishingNotification(alert: PhishingAlert) {
    createPhishingNotificationChannel()
    if (!canPostPhishingNotifications()) return

    val notification = NotificationCompat.Builder(this, PHISHING_NOTIFICATION_CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_logo)
        .setContentTitle("Website phishing terdeteksi")
        .setContentText("${alert.siteName} berisiko. Hindari memasukkan data akun.")
        .setStyle(NotificationCompat.BigTextStyle().bigText(alert.reason))
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setCategory(NotificationCompat.CATEGORY_ALARM)
        .setAutoCancel(true)
        .build()

    try {
        NotificationManagerCompat.from(this).notify(PHISHING_NOTIFICATION_ID, notification)
    } catch (_: SecurityException) {
        // Notification permission can change while the app is running.
    }
}
