package com.medicare.hospital.services;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class AppointmentReminderReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String title = intent.getStringExtra("title");
        String message = intent.getStringExtra("message");
        int id = intent.getIntExtra("id", (int) (System.currentTimeMillis() % 100000));
        if (title != null && message != null) {
            NotificationHelper.showNotification(
                    context, NotificationHelper.CHANNEL_APPOINTMENTS, title, message, id);
        }
    }
}
