package com.example.ecostayretreat;

import android.app.Application;
import com.example.ecostayretreat.util.NotificationHelper;

public class MyApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        // Ensure the notification channel is created once when the app process starts.
        NotificationHelper.createNotificationChannel(this);
    }
}
