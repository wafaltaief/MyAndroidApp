package com.example.myapplication;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.core.app.NotificationCompat;

public class NotificationHelper {
    private Context context;
    private NotificationManager notificationManager;
    private static final String CHANNEL_ID = "conversion_channel";
    private static final String CHANNEL_NAME = "Conversion Notifications";

    public NotificationHelper(Context context) {
        this.context = context;
        this.notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        createNotificationChannel();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH  // CHANGED TO HIGH for better visibility
            );
            channel.setDescription("Notifications for currency conversion");
            channel.setShowBadge(true);
            channel.enableLights(true);
            channel.enableVibration(true);
            notificationManager.createNotificationChannel(channel);
        }
    }

    public void showConversionNotification(String username) {
        // Create intent to open MainActivity when notification is clicked
        Intent intent = new Intent(context, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pendingIntent = PendingIntent.getActivity(context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        // Create the notification with better visibility settings
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info) // Use built-in Android icon
                .setContentTitle("Money Converted")
                .setContentText(username + " converted money")
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH)  // CHANGED TO HIGH
                .setDefaults(NotificationCompat.DEFAULT_ALL)    // ADDED: Use default sound, vibration, lights
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC) // ADDED: Show on lock screen
                .setWhen(System.currentTimeMillis())            // ADDED: Set timestamp
                .setShowWhen(true);                             // ADDED: Show timestamp

        // Show notification (unique ID for each notification)
        notificationManager.notify((int) System.currentTimeMillis(), builder.build());
    }
}