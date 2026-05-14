package com.example.relebohilemarupingfarmcaresystem.util;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import com.example.relebohilemarupingfarmcaresystem.R;
import com.example.relebohilemarupingfarmcaresystem.dashboard.farmer.FarmerDashboard;

public class NotificationHelper {

    private static final String CHANNEL_ID   = "farmcare_alerts";
    private static final String CHANNEL_NAME = "Disease Alerts";
    private static final String PREFS_NAME   = "notif_prefs";
    private static final String KEY_LAST_ID  = "last_seen_alert_id";

    public static void createChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, CHANNEL_NAME, NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription("Disease alert notifications for farmers");
            context.getSystemService(NotificationManager.class).createNotificationChannel(channel);
        }
    }

    public static void sendAlertNotification(Context context, String title, String message) {
        createChannel(context);

        Intent intent = new Intent(context, FarmerDashboard.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context, 0, intent, PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(title)
                .setContentText(message)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        NotificationManagerCompat nm = NotificationManagerCompat.from(context);
        nm.notify((int) System.currentTimeMillis(), builder.build());
    }

    public static int getLastSeenAlertId(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getInt(KEY_LAST_ID, 0);
    }

    public static void markAlertsAsSeen(Context context, int latestAlertId) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit().putInt(KEY_LAST_ID, latestAlertId).apply();
    }
}
