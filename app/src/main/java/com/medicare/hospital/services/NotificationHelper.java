package com.medicare.hospital.services;

import android.Manifest;
import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.medicare.hospital.R;
import com.medicare.hospital.activities.NotificationsActivity;

public final class NotificationHelper {
    public static final String CHANNEL_APPOINTMENTS = "medicare_appointments";
    public static final String CHANNEL_ALERTS = "medicare_alerts";

    private NotificationHelper() {}

    public static void createChannels(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager nm = context.getSystemService(NotificationManager.class);
            if (nm == null) return;

            NotificationChannel appt = new NotificationChannel(
                    CHANNEL_APPOINTMENTS, "Appointments & Reminders", NotificationManager.IMPORTANCE_HIGH);
            appt.setDescription("Booking confirmations, status updates, and reminders");
            nm.createNotificationChannel(appt);

            NotificationChannel alerts = new NotificationChannel(
                    CHANNEL_ALERTS, "Hospital Alerts", NotificationManager.IMPORTANCE_DEFAULT);
            alerts.setDescription("Low-stock medicine, billing, and prescription alerts");
            nm.createNotificationChannel(alerts);
        }
    }

    public static void showNotification(Context context, String channelId, String title, String message, int id) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                return;
            }
        }
        Intent intent = new Intent(context, NotificationsActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pi = PendingIntent.getActivity(context, id, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, channelId)
                .setSmallIcon(R.drawable.ic_medical_services)
                .setContentTitle(title)
                .setContentText(message)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pi)
                .setAutoCancel(true);

        try {
            NotificationManagerCompat.from(context).notify(id, builder.build());
        } catch (SecurityException ignored) {
        }
    }

    public static void scheduleReminder(Context context, String title, String message, long triggerAtMillis, int requestCode) {
        if (triggerAtMillis <= System.currentTimeMillis()) return;
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;

        Intent intent = new Intent(context, AppointmentReminderReceiver.class);
        intent.putExtra("title", title);
        intent.putExtra("message", message);
        intent.putExtra("id", requestCode);
        PendingIntent pi = PendingIntent.getBroadcast(context, requestCode, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        try {
            am.set(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi);
        } catch (SecurityException ignored) {
        }
    }
}
