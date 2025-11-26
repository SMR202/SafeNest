package com.example.mappers;

import com.example.model.Schedule;

import java.sql.Time;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Maps between frontend Schedule and backend Schedule models.
 */
public class ScheduleMapper {

    /**
     * Converts backend Schedule to frontend Schedule.
     */
    public static Schedule toFrontendSchedule(com.safenest.model.Schedule backendSchedule) {
        if (backendSchedule == null)
            return null;

        String id = String.valueOf(backendSchedule.getScheduleId());
        String name = "Schedule " + backendSchedule.getScheduleId();
        String description = backendSchedule.getAction() + " system";
        String time = formatTime(backendSchedule.getScheduledTime());
        List<String> days = parseDaysFromRecurrence(backendSchedule.getRecurrence());
        String action = backendSchedule.getAction();
        boolean enabled = backendSchedule.isActive();

        return new Schedule(id, name, description, time, days, action, enabled);
    }

    /**
     * Converts frontend Schedule to backend Schedule.
     */
    public static com.safenest.model.Schedule toBackendSchedule(Schedule frontendSchedule, int homeId) {
        if (frontendSchedule == null)
            return null;

        com.safenest.model.Schedule backendSchedule = new com.safenest.model.Schedule();

        try {
            backendSchedule.setScheduleId(Integer.parseInt(frontendSchedule.getId()));
        } catch (NumberFormatException e) {
            backendSchedule.setScheduleId(0); // Will be auto-generated
        }

        backendSchedule.setHomeId(homeId);
        backendSchedule.setAction(frontendSchedule.getAction());
        backendSchedule.setScheduledTime(parseTime(frontendSchedule.getTime()));
        backendSchedule.setRecurrence(buildRecurrence(frontendSchedule.getDays()));
        backendSchedule.setActive(frontendSchedule.isEnabled());

        return backendSchedule;
    }

    /**
     * Formats java.sql.Time to "HH:MM AM/PM" string.
     */
    private static String formatTime(Time time) {
        if (time == null)
            return "12:00 PM";
        SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a");
        return sdf.format(time);
    }

    /**
     * Parses time string "07:00 AM" to java.sql.Time.
     */
    private static Time parseTime(String timeString) {
        if (timeString == null || timeString.isEmpty()) {
            return Time.valueOf("00:00:00");
        }

        try {
            SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a");
            java.util.Date date = sdf.parse(timeString);
            return new Time(date.getTime());
        } catch (ParseException e) {
            System.err.println("Failed to parse time: " + timeString);
            return Time.valueOf("00:00:00");
        }
    }

    /**
     * Parses recurrence string to list of day abbreviations.
     * Backend stores: "DAILY", "WEEKLY", or comma-separated days.
     */
    private static List<String> parseDaysFromRecurrence(String recurrence) {
        if (recurrence == null || recurrence.isEmpty()) {
            return Arrays.asList("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun");
        }

        if (recurrence.equalsIgnoreCase("DAILY")) {
            return Arrays.asList("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun");
        }

        if (recurrence.equalsIgnoreCase("WEEKLY")) {
            return Arrays.asList("Mon");
        }

        // If it's a comma-separated list of days
        return Arrays.stream(recurrence.split(","))
                .map(String::trim)
                .collect(Collectors.toList());
    }

    /**
     * Builds recurrence string from list of days.
     * If all 7 days selected -> "DAILY"
     * If specific days -> comma-separated list
     */
    private static String buildRecurrence(List<String> days) {
        if (days == null || days.isEmpty())
            return "DAILY";

        if (days.size() == 7) {
            return "DAILY";
        }

        return String.join(",", days);
    }
}
