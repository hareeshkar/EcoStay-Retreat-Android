package com.example.ecostayretreat.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;


import com.example.ecostayretreat.util.NotificationHelper;

public class NotificationReceiver extends BroadcastReceiver {

    // Public constants for the data we will pass in the Intent
    public static final String EXTRA_NOTIFICATION_TITLE = "extra_notification_title";
    public static final String EXTRA_NOTIFICATION_CONTENT = "extra_notification_content";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent != null) {
            String title = intent.getStringExtra(EXTRA_NOTIFICATION_TITLE);
            String content = intent.getStringExtra(EXTRA_NOTIFICATION_CONTENT);
            Log.d("NotificationReceiver", "Received alarm to show notification: " + title + " - " + content);
            if (title != null && content != null) {
                // Use your existing NotificationHelper to display the notification
                NotificationHelper.showConfirmationNotification(context, title, content);
            }
        }
    }
}
