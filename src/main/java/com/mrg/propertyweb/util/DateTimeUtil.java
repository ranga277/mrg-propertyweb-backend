package com.mrg.propertyweb.util;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 *
 * @author Suranga
 */
public class DateTimeUtil {

    public static String formatDate(long epochTime) {
        if (epochTime == 0) {
            return "";
        }
        Date date = new Date(epochTime * 1000); // Convert seconds to milliseconds
        SimpleDateFormat dayFormat = new SimpleDateFormat("d");
        SimpleDateFormat monthYearFormat = new SimpleDateFormat("MMMM yyyy");

        int day = Integer.parseInt(dayFormat.format(date));
        String suffix = getDaySuffix(day);

        return day + suffix + " " + monthYearFormat.format(date);
    }

    private static String getDaySuffix(int day) {
        if (day >= 11 && day <= 13) {
            return "th";
        }
        switch (day % 10) {
            case 1:
                return "st";
            case 2:
                return "nd";
            case 3:
                return "rd";
            default:
                return "th";
        }
    }
}
