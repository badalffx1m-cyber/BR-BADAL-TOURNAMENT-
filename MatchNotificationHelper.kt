package com.example.data

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

object MatchNotificationHelper {
    const val CHANNEL_MATCHES = "badal_match_alerts"
    const val CHANNEL_ROOM_ID = "badal_room_id_alerts"
    private const val PREFS_NAME = "badal_notification_prefs"
    private const val KEY_NOTIFIED_MATCHES = "notified_match_ids"
    private const val KEY_NOTIFIED_ROOMS = "notified_room_ids"
    private const val KEY_PERMISSION_REQUESTED = "notif_permission_requested"

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return

        val matchChannel = NotificationChannel(
            CHANNEL_MATCHES,
            "Match Alerts",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "New tournament matches and schedule updates"
        }
        val roomChannel = NotificationChannel(
            CHANNEL_ROOM_ID,
            "Room ID & Password Alerts",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Instant alert when Room ID and Password are released"
        }
        manager.createNotificationChannel(matchChannel)
        manager.createNotificationChannel(roomChannel)
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun wasPermissionAlreadyRequested(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_PERMISSION_REQUESTED, false)
    }

    fun markPermissionRequested(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_PERMISSION_REQUESTED, true)
            .apply()
    }

    fun checkAndNotifyNewEvents(
        context: Context,
        matches: List<TournamentMatch>,
        userJoins: List<MatchJoin>
    ) {
        if (matches.isEmpty()) return
        ensureChannels(context)
        if (!hasNotificationPermission(context)) return

        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val notifiedMatches = prefs.getStringSet(KEY_NOTIFIED_MATCHES, emptySet())?.toMutableSet() ?: mutableSetOf()
        val notifiedRooms = prefs.getStringSet(KEY_NOTIFIED_ROOMS, emptySet())?.toMutableSet() ?: mutableSetOf()
        val joinedMatchIds = userJoins.map { it.matchId }.toSet()

        var changed = false

        matches.forEach { match ->
            if (match.id.isBlank()) return@forEach

            if ((match.status == "UPCOMING" || match.status == "ONGOING") && !notifiedMatches.contains(match.id)) {
                val feeLabel = if (match.entryFee <= 0L) "FREE" else "₹${match.entryFee}"
                postNotification(
                    context = context,
                    channelId = CHANNEL_MATCHES,
                    notificationId = ("match_${match.id}").hashCode(),
                    title = "New Match: ${match.mapType}",
                    body = "${match.title} • ${match.matchDate} ${match.matchTime} • Entry: $feeLabel • Prize: ₹${match.prizePool}"
                )
                notifiedMatches.add(match.id)
                changed = true
            }

            if (match.roomReleased &&
                match.status != "COMPLETED" &&
                (joinedMatchIds.isEmpty() || joinedMatchIds.contains(match.id)) &&
                !notifiedRooms.contains(match.id)
            ) {
                postNotification(
                    context = context,
                    channelId = CHANNEL_ROOM_ID,
                    notificationId = ("room_${match.id}").hashCode(),
                    title = "Room ID Released! (${match.mapType})",
                    body = "${match.title} ka Room ID & Password release ho gaya hai. Ongoing tab me check karein!"
                )
                notifiedRooms.add(match.id)
                changed = true
            }
        }

        if (changed) {
            prefs.edit()
                .putStringSet(KEY_NOTIFIED_MATCHES, notifiedMatches)
                .putStringSet(KEY_NOTIFIED_ROOMS, notifiedRooms)
                .apply()
        }
    }

    private fun postNotification(
        context: Context,
        channelId: String,
        notificationId: Int,
        title: String,
        body: String
    ) {
        if (!hasNotificationPermission(context)) return
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        }
    }
}
