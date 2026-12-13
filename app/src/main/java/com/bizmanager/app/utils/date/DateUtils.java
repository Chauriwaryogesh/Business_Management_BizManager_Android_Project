package com.bizmanager.app.utils.date;

import androidx.annotation.NonNull;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

/**
 * Date, timezone, and financial year utilities.
 */
public final class DateUtils {

    private static final String FORMAT_DISPLAY_DATE = "dd MMM yyyy";
    private static final String FORMAT_DISPLAY_DATE_TIME = "dd MMM yyyy, hh:mm a";
    private static final String FORMAT_DATE_KEY = "yyyy-MM-dd";

    private DateUtils() {
        // Prevent instantiation
    }

    @NonNull
    public static String formatDisplayDate(long epochMillis) {
        SimpleDateFormat sdf = new SimpleDateFormat(FORMAT_DISPLAY_DATE, Locale.getDefault());
        return sdf.format(new Date(epochMillis));
    }

    @NonNull
    public static String formatDisplayDateTime(long epochMillis) {
        SimpleDateFormat sdf = new SimpleDateFormat(FORMAT_DISPLAY_DATE_TIME, Locale.getDefault());
        return sdf.format(new Date(epochMillis));
    }

    @NonNull
    public static String toDateKey(long epochMillis, @NonNull String timeZoneId) {
        SimpleDateFormat sdf = new SimpleDateFormat(FORMAT_DATE_KEY, Locale.US);
        sdf.setTimeZone(TimeZone.getTimeZone(timeZoneId));
        return sdf.format(new Date(epochMillis));
    }

    /**
     * Computes Indian Financial Year label (e.g., "2026-27") for a given timestamp.
     */
    @NonNull
    public static String getIndianFinancialYearLabel(long epochMillis) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(epochMillis);
        int year = cal.get(Calendar.YEAR);
        int month = cal.get(Calendar.MONTH); // 0-indexed: April = 3
        int startYear = (month >= Calendar.APRIL) ? year : year - 1;
        int endYearShort = (startYear + 1) % 100;
        return String.format(Locale.US, "%d-%02d", startYear, endYearShort);
    }

    public static long startOfDayMillis(long epochMillis) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(epochMillis);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis();
    }

    public static long endOfDayMillis(long epochMillis) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(epochMillis);
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        return cal.getTimeInMillis();
    }
}
