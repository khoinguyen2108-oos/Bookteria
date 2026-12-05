package com.devon.chat.converter;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Component
public class DateTimeFormatter {

    public String formatDateTime(Instant dateTime) {
        long elapsedSeconds = ChronoUnit.SECONDS.between(dateTime, Instant.now());
        if (elapsedSeconds < 60) {
            return elapsedSeconds + " second(s) ago";
        } else if (elapsedSeconds < 3600) { // 1 hour = 3600 seconds
            long elapsedMinutes = ChronoUnit.MINUTES.between(dateTime, Instant.now());
            return elapsedMinutes + " minute(s) ago";
        } else if (elapsedSeconds < 86400) { // 1 day = 86400 seconds
            long elapsedHours = ChronoUnit.HOURS.between(dateTime, Instant.now());
            return elapsedHours + " hour(s) ago";
        } else {
            // Format the date as "YYYY-MM-DD"
            java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ISO_DATE;
            return dateTime.atZone(java.time.ZoneId.systemDefault()).toLocalDate().format(formatter);
        }
    }
}
