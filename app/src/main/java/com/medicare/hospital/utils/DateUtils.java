package com.medicare.hospital.utils;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public final class DateUtils {
    private static final SimpleDateFormat ISO_DATE = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
    private static final SimpleDateFormat DISPLAY_DATE = new SimpleDateFormat("dd MMM yyyy", Locale.US);
    private static final SimpleDateFormat DISPLAY_DATE_TIME = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US);

    private DateUtils() {}

    public static String todayIso() {
        return ISO_DATE.format(new Date());
    }

    public static String daysFromNowIso(int days) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, days);
        return ISO_DATE.format(cal.getTime());
    }

    public static String formatDisplayDate(long millis) {
        return DISPLAY_DATE.format(new Date(millis));
    }

    public static String formatDateTime(long millis) {
        return DISPLAY_DATE_TIME.format(new Date(millis));
    }

    public static String formatIsoToDisplay(String iso) {
        if (iso == null || iso.isEmpty()) return "-";
        try {
            Date d = ISO_DATE.parse(iso);
            return d != null ? DISPLAY_DATE.format(d) : iso;
        } catch (Exception e) {
            return iso;
        }
    }

    public static boolean isExpired(String expiryIso) {
        if (expiryIso == null || expiryIso.trim().isEmpty()) return false;
        try {
            Date expiry = ISO_DATE.parse(expiryIso.trim());
            Date today = ISO_DATE.parse(todayIso());
            return expiry != null && today != null && expiry.before(today);
        } catch (Exception e) {
            return false;
        }
    }

    public static String formatCurrency(double amount) {
        return String.format(Locale.US, "₹%,.0f", amount);
    }

    public static String formatCurrencyExact(double amount) {
        return String.format(Locale.US, "₹%,.2f", amount);
    }

    public static String greetingByTime() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        if (hour < 12) return "Good morning";
        if (hour < 17) return "Good afternoon";
        return "Good evening";
    }
}
