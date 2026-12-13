package com.bizmanager.app.utils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Structured application error model for centralized error handling across repositories and UI.
 */
public class AppError {

    public enum ErrorType {
        NETWORK,
        AUTHENTICATION,
        PERMISSION_DENIED,
        VALIDATION,
        NOT_FOUND,
        CONFLICT,
        DATABASE,
        UNKNOWN
    }

    @NonNull
    private final ErrorType type;
    @NonNull
    private final String message;
    @Nullable
    private final Throwable cause;

    public AppError(@NonNull ErrorType type, @NonNull String message) {
        this(type, message, null);
    }

    public AppError(@NonNull ErrorType type, @NonNull String message, @Nullable Throwable cause) {
        this.type = type;
        this.message = message;
        this.cause = cause;
    }

    @NonNull
    public ErrorType getType() {
        return type;
    }

    @NonNull
    public String getMessage() {
        return message;
    }

    @Nullable
    public Throwable getCause() {
        return cause;
    }

    @NonNull
    public static AppError network(@NonNull String message, @Nullable Throwable cause) {
        return new AppError(ErrorType.NETWORK, message, cause);
    }

    @NonNull
    public static AppError validation(@NonNull String message) {
        return new AppError(ErrorType.VALIDATION, message);
    }

    @NonNull
    public static AppError permission(@NonNull String message) {
        return new AppError(ErrorType.PERMISSION_DENIED, message);
    }

    @NonNull
    public static AppError auth(@NonNull String message, @Nullable Throwable cause) {
        return new AppError(ErrorType.AUTHENTICATION, message, cause);
    }

    @NonNull
    public static AppError unknown(@NonNull String message, @Nullable Throwable cause) {
        return new AppError(ErrorType.UNKNOWN, message, cause);
    }
}
