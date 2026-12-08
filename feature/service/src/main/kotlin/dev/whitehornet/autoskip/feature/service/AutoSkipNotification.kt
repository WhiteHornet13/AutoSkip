package dev.whitehornet.autoskip.feature.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import androidx.core.app.NotificationCompat
import dev.whitehornet.autoskip.core.common.AppConfig

/**
 * Notificación persistente mientras AutoSkip trabaja con YouTube.
 *
 * Limitación conocida: Android 13+ requiere el permiso POST_NOTIFICATIONS y, desde Android 14,
 * el usuario puede descartar notificaciones «en curso» que no pertenecen a un servicio en primer plano.
 */
class AutoSkipNotification(private val context: Context) {

    private val manager: NotificationManager =
        context.getSystemService(NotificationManager::class.java)

    fun ensureChannel() {
        val channel = NotificationChannel(
            AppConfig.NOTIFICATION_CHANNEL_ID,
            context.getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = context.getString(R.string.notification_channel_description)
            setShowBadge(false)
        }
        manager.createNotificationChannel(channel)
    }

    fun show(sessionSkipped: Int) {
        if (!manager.areNotificationsEnabled()) return

        val active = context.getString(R.string.notification_active)
        val detecting = context.getString(R.string.notification_detecting)
        val details = buildString {
            append(active).append('\n').append(detecting)
            if (sessionSkipped > 0) {
                append('\n').append(context.getString(R.string.notification_skipped, sessionSkipped))
            }
        }

        val launchIntent = context.packageManager.getLaunchIntentForPackage(context.packageName)
        val contentIntent = launchIntent?.let {
            PendingIntent.getActivity(context, 0, it, PendingIntent.FLAG_IMMUTABLE)
        }

        val notification = NotificationCompat.Builder(context, AppConfig.NOTIFICATION_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_autoskip)
            .setContentTitle(context.getString(R.string.notification_title))
            .setContentText(active)
            .setStyle(NotificationCompat.BigTextStyle().bigText(details))
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setShowWhen(false)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setContentIntent(contentIntent)
            .build()

        manager.notify(AppConfig.NOTIFICATION_ID, notification)
    }

    fun cancel() {
        manager.cancel(AppConfig.NOTIFICATION_ID)
    }
}
