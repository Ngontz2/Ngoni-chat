package com.example.notifications

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Rect
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.model.NgoniNotificationType
import com.example.model.NgoniNotificationUi
import kotlin.math.abs

object NgoniNotificationManager {
    const val CHANNEL_ID = "ngoni_heads_up_alerts_v1"
    const val EXTRA_NOTIF_ID = "extra_notif_id"
    const val EXTRA_NOTIF_TYPE = "extra_notif_type"
    const val EXTRA_NOTIF_TARGET_ID = "extra_notif_target_id"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing != null) return

            val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val audioAttrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION_COMMUNICATION_INSTANT)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.notification_channel_desc)
                enableVibration(true)
                enableLights(true)
                lightColor = 0xFFFFC145.toInt()
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                setShowBadge(true)
                setSound(soundUri, audioAttrs)
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
    }

    fun showHeadsUpNotification(
        context: Context,
        notification: NgoniNotificationUi
    ) {
        ensureChannel(context)
        if (!hasNotificationPermission(context)) return

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_NOTIF_ID, notification.id)
            putExtra(EXTRA_NOTIF_TYPE, notification.type)
            putExtra(EXTRA_NOTIF_TARGET_ID, notification.targetId)
        }
        val requestCode = abs(notification.id.hashCode())
        val pendingIntent = PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = if (notification.actorDisplayName.isNotBlank()) {
            "${notification.actorDisplayName} (@${notification.actorUsername})"
        } else {
            "@${notification.actorUsername}"
        }

        val largeIcon = buildCircularAvatarBitmap(
            context = context,
            avatarUri = notification.actorAvatarUri,
            colorHex = notification.actorColorHex,
            fallbackName = notification.actorDisplayName.ifBlank { notification.actorUsername }
        )

        val subText = if (notification.type == NgoniNotificationType.FOLLOW) {
            "Mfuasi Mpya"
        } else if (notification.isPhotoPost) {
            "Picha Mpya"
        } else {
            "Video Mpya"
        }

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setLargeIcon(largeIcon)
            .setContentTitle(title)
            .setContentText(notification.previewText)
            .setSubText(subText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(notification.previewText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setColor(0xFFFFC145.toInt())
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        runCatching {
            NotificationManagerCompat.from(context).notify(requestCode, builder.build())
        }
    }

    private fun buildCircularAvatarBitmap(
        context: Context,
        avatarUri: String,
        colorHex: String,
        fallbackName: String
    ): Bitmap {
        val sizePx = 128
        if (avatarUri.isNotBlank()) {
            val loaded = runCatching {
                context.contentResolver.openInputStream(Uri.parse(avatarUri))?.use { stream ->
                    BitmapFactory.decodeStream(stream)
                }
            }.getOrNull()
            if (loaded != null) {
                return cropToCircle(loaded, sizePx)
            }
        }

        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val bgColor = runCatching { android.graphics.Color.parseColor(colorHex) }
            .getOrDefault(0xFFFFC145.toInt())

        val circlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = bgColor }
        canvas.drawCircle(sizePx / 2f, sizePx / 2f, sizePx / 2f, circlePaint)

        val letter = fallbackName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "N"
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF1A1020.toInt()
            textSize = sizePx * 0.48f
            isFakeBoldText = true
            textAlign = Paint.Align.CENTER
        }
        val textBounds = Rect()
        textPaint.getTextBounds(letter, 0, letter.length, textBounds)
        val y = sizePx / 2f - textBounds.exactCenterY()
        canvas.drawText(letter, sizePx / 2f, y, textPaint)
        return bitmap
    }

    private fun cropToCircle(source: Bitmap, sizePx: Int): Bitmap {
        val scaled = Bitmap.createScaledBitmap(source, sizePx, sizePx, true)
        val output = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val rect = Rect(0, 0, sizePx, sizePx)
        canvas.drawARGB(0, 0, 0, 0)
        canvas.drawCircle(sizePx / 2f, sizePx / 2f, sizePx / 2f, paint)
        paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
        canvas.drawBitmap(scaled, rect, rect, paint)
        if (scaled != source) scaled.recycle()
        return output
    }
}
