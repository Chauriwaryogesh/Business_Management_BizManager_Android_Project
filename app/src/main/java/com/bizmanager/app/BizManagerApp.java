package com.bizmanager.app;

import android.app.Application;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.os.Build;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.hilt.work.HiltWorkerFactory;
import androidx.work.Configuration;

import com.bizmanager.app.utils.constants.AppConstants;
import com.google.firebase.FirebaseApp;
import com.google.firebase.appcheck.FirebaseAppCheck;
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory;
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory;

import javax.inject.Inject;

import dagger.hilt.android.HiltAndroidApp;

/**
 * Application entry point for BizManager.
 * Initializes Hilt DI, Firebase, App Check, Notification Channels, and WorkManager.
 */
@HiltAndroidApp
public class BizManagerApp extends Application implements Configuration.Provider {

    private static final String TAG = "BizManagerApp";

    @Inject
    HiltWorkerFactory workerFactory;

    @Override
    public void onCreate() {
        super.onCreate();
        initFirebase();
        createNotificationChannels();
    }

    private void initFirebase() {
        try {
            if (FirebaseApp.getApps(this).isEmpty()) {
                FirebaseApp.initializeApp(this);
            }
            FirebaseAppCheck firebaseAppCheck = FirebaseAppCheck.getInstance();
            if (BuildConfig.DEBUG) {
                firebaseAppCheck.installAppCheckProviderFactory(
                        DebugAppCheckProviderFactory.getInstance()
                );
            } else {
                firebaseAppCheck.installAppCheckProviderFactory(
                        PlayIntegrityAppCheckProviderFactory.getInstance()
                );
            }
        } catch (IllegalStateException e) {
            // Gracefully handle missing google-services.json during early local UI testing
            Log.w(TAG, "Firebase initialization skipped or incomplete: " + e.getMessage());
        }
    }

    private void createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager == null) {
                return;
            }

            NotificationChannel alertsChannel = new NotificationChannel(
                    AppConstants.CHANNEL_ALERTS,
                    getString(R.string.channel_alerts_name),
                    NotificationManager.IMPORTANCE_HIGH
            );
            alertsChannel.setDescription(getString(R.string.channel_alerts_desc));

            NotificationChannel syncChannel = new NotificationChannel(
                    AppConstants.CHANNEL_SYNC,
                    getString(R.string.channel_sync_name),
                    NotificationManager.IMPORTANCE_LOW
            );
            syncChannel.setDescription(getString(R.string.channel_sync_desc));

            NotificationChannel remindersChannel = new NotificationChannel(
                    AppConstants.CHANNEL_REMINDERS,
                    getString(R.string.channel_reminders_name),
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            remindersChannel.setDescription(getString(R.string.channel_reminders_desc));

            manager.createNotificationChannel(alertsChannel);
            manager.createNotificationChannel(syncChannel);
            manager.createNotificationChannel(remindersChannel);
        }
    }

    @NonNull
    @Override
    public Configuration getWorkManagerConfiguration() {
        return new Configuration.Builder()
                .setWorkerFactory(workerFactory)
                .setMinimumLoggingLevel(BuildConfig.DEBUG ? Log.DEBUG : Log.INFO)
                .build();
    }
}
