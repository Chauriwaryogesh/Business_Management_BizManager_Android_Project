package com.bizmanager.app.utils;

import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;

import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.inject.Inject;
import javax.inject.Singleton;

/**
 * Global executor pools for the whole application.
 * Separates disk I/O, network I/O, and main-thread callbacks cleanly in Java.
 */
@Singleton
public class AppExecutors {

    private final ExecutorService diskIO;
    private final ExecutorService networkIO;
    private final Executor mainThread;

    @Inject
    public AppExecutors() {
        this(
                Executors.newSingleThreadExecutor(),
                Executors.newFixedThreadPool(4),
                new MainThreadExecutor()
        );
    }

    public AppExecutors(
            @NonNull ExecutorService diskIO,
            @NonNull ExecutorService networkIO,
            @NonNull Executor mainThread) {
        this.diskIO = diskIO;
        this.networkIO = networkIO;
        this.mainThread = mainThread;
    }

    @NonNull
    public ExecutorService diskIO() {
        return diskIO;
    }

    @NonNull
    public ExecutorService networkIO() {
        return networkIO;
    }

    @NonNull
    public Executor mainThread() {
        return mainThread;
    }

    private static class MainThreadExecutor implements Executor {
        private final Handler mainThreadHandler = new Handler(Looper.getMainLooper());

        @Override
        public void execute(@NonNull Runnable command) {
            mainThreadHandler.post(command);
        }
    }
}
