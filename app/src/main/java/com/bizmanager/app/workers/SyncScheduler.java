package com.bizmanager.app.workers;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.BackoffPolicy;
import androidx.work.Constraints;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.ExistingWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.OneTimeWorkRequest;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import com.bizmanager.app.utils.constants.AppConstants;

import java.util.concurrent.TimeUnit;

import javax.inject.Inject;
import javax.inject.Singleton;

import dagger.hilt.android.qualifiers.ApplicationContext;

/**
 * Schedules periodic background synchronization and on-demand immediate sync jobs.
 */
@Singleton
public class SyncScheduler {

    private static final String WORK_IMMEDIATE_SYNC = "bizmanager_immediate_sync";
    private final WorkManager workManager;

    @Inject
    public SyncScheduler(@ApplicationContext @NonNull Context context) {
        this.workManager = WorkManager.getInstance(context);
    }

    public void schedulePeriodicSync() {
        Constraints constraints = new Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build();

        PeriodicWorkRequest request = new PeriodicWorkRequest.Builder(
                SyncWorker.class, 15, TimeUnit.MINUTES)
                .setConstraints(constraints)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
                .build();

        workManager.enqueueUniquePeriodicWork(
                AppConstants.WORK_SYNC_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
        );
    }

    public void triggerImmediateSync() {
        Constraints constraints = new Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build();

        OneTimeWorkRequest request = new OneTimeWorkRequest.Builder(SyncWorker.class)
                .setConstraints(constraints)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.SECONDS)
                .build();

        workManager.enqueueUniqueWork(
                WORK_IMMEDIATE_SYNC,
                ExistingWorkPolicy.REPLACE,
                request
        );
    }
}
