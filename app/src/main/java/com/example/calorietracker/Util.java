//Haydn McIntyre
//PROG1415 Final Project - Calorie Tracker
//small shared helpers for formatting dates and numbers

package com.example.calorietracker;

import android.content.Context;

import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class Util {

    //dates are stored as yyyy-MM-dd (LocalDate.toString) so they sort correctly in SQL
    private static final DateTimeFormatter LONG_DATE = DateTimeFormatter.ofPattern("EEE, MMM d, yyyy", Locale.CANADA);
    private static final DateTimeFormatter SHORT_DATE = DateTimeFormatter.ofPattern("EEE, MMM d", Locale.CANADA);
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("MMM d, yyyy 'at' h:mm a", Locale.US); //US gives "PM" instead of "p.m."

    //"Today", "Yesterday", "Tomorrow" or "Mon, Dec 7, 2026"
    public static String friendlyDate(Context context, LocalDate date) {
        LocalDate today = LocalDate.now();
        if (date.equals(today))
            return context.getString(R.string.today);
        if (date.equals(today.minusDays(1)))
            return context.getString(R.string.yesterday);
        if (date.equals(today.plusDays(1)))
            return context.getString(R.string.tomorrow);
        return date.format(LONG_DATE);
    }

    public static String longDate(LocalDate date) {
        return date.format(LONG_DATE);
    }

    public static String shortDate(LocalDate date) {
        return date.format(SHORT_DATE);
    }

    //"2026-12-07 14:31:02" -> "Dec 7, 2026 at 2:31 PM"
    public static String niceDateTime(String stored) {
        try {
            return LocalDateTime.parse(stored.replace(' ', 'T')).format(DATE_TIME);
        } catch (Exception e) {
            return stored;
        }
    }

    //1250 -> "1,250"
    public static String num(int n) {
        return String.format(Locale.CANADA, "%,d", n);
    }

    //quantities: 2.0 -> "2", 1.5 -> "1.5" (# means only show the digit if it isn't 0)
    public static String qty(double q) {
        return new DecimalFormat("0.##").format(q);
    }
}
