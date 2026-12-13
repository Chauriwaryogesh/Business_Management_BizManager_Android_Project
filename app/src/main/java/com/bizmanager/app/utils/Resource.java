package com.bizmanager.app.utils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Generic wrapper for LiveData state propagation across MVVM layers.
 */
public class Resource<T> {

    public enum Status {
        LOADING,
        SUCCESS,
        ERROR,
        OFFLINE_CACHED
    }

    @NonNull
    private final Status status;
    @Nullable
    private final T data;
    @Nullable
    private final AppError error;

    private Resource(@NonNull Status status, @Nullable T data, @Nullable AppError error) {
        this.status = status;
        this.data = data;
        this.error = error;
    }

    @NonNull
    public static <T> Resource<T> loading(@Nullable T data) {
        return new Resource<>(Status.LOADING, data, null);
    }

    @NonNull
    public static <T> Resource<T> success(@Nullable T data) {
        return new Resource<>(Status.SUCCESS, data, null);
    }

    @NonNull
    public static <T> Resource<T> offlineCached(@Nullable T data) {
        return new Resource<>(Status.OFFLINE_CACHED, data, null);
    }

    @NonNull
    public static <T> Resource<T> error(@NonNull AppError error, @Nullable T data) {
        return new Resource<>(Status.ERROR, data, error);
    }

    @NonNull
    public static <T> Resource<T> error(@NonNull String message, @Nullable T data) {
        return new Resource<>(Status.ERROR, data, new AppError(AppError.ErrorType.UNKNOWN, message));
    }

    @NonNull
    public Status getStatus() {
        return status;
    }

    @Nullable
    public T getData() {
        return data;
    }

    @Nullable
    public AppError getError() {
        return error;
    }
}
