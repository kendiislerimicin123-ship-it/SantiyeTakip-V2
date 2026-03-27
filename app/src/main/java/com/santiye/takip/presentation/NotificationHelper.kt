package com.santiye.takip.presentation

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.santiye.takip.MainActivity
import com.santiye.takip.R

object NotificationHelper {

    const val CHANNEL_ID = "santiye_stok_uyari"
    const val CHANNEL_NAME = "Stok Uyarilari"
    const val CHANNEL_DESC = "Dusuk stok seviyesi bildirimleri"

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = CHANNEL_DESC
                enableVibration(true)
            }
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    fun sendLowStockNotification(
        context: Context,
        materialName: String,
        currentStock: Double,
        unit: String,
        siteName: String,
        notificationId: Int
    ) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("Dusuk Stok Uyarisi - $siteName")
            .setContentText("$materialName: $currentStock $unit kaldi!")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(
                        "$siteName santiyesinde $materialName stogu kritik seviyede!\n" +
                                "Mevcut stok: $currentStock $unit\n" +
                                "Lutfen stok yenilemesi yapin."
                    )
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        } catch (e: SecurityException) {
            // Bildirim izni verilmemis
        }
    }

    fun cancelNotification(context: Context, notificationId: Int) {
        NotificationManagerCompat.from(context).cancel(notificationId)
    }
}