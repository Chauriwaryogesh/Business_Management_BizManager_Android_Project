package com.bizmanager.app.data.local.database;

import androidx.annotation.Nullable;
import androidx.room.TypeConverter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * Room type converters for BigDecimal (stored as exact String) and Date (stored as epoch millis).
 * Never converts BigDecimal to Double/Float.
 */
public final class Converters {

    private Converters() {
        // Room uses static converter methods
    }

    @TypeConverter
    @Nullable
    public static BigDecimal fromString(@Nullable String value) {
        return value == null ? null : new BigDecimal(value);
    }

    @TypeConverter
    @Nullable
    public static String bigDecimalToString(@Nullable BigDecimal value) {
        return value == null ? null : value.toPlainString();
    }

    @TypeConverter
    @Nullable
    public static Date fromTimestamp(@Nullable Long value) {
        return value == null ? null : new Date(value);
    }

    @TypeConverter
    @Nullable
    public static Long dateToTimestamp(@Nullable Date date) {
        return date == null ? null : date.getTime();
    }
}
