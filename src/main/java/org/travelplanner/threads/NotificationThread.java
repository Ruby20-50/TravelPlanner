package org.travelplanner.threads;

import org.travelplanner.model.Activity;
import org.travelplanner.model.TravelModel;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Thread class for notifications about upcoming activities.
 * Counts down the time until the next planned activity or transport departure.
 */
public class NotificationThread extends Thread {

    /** The next planned activity */
    private Activity nextActivity;

    /** Status indicating whether the thread is running (protected for access in subclasses) */
    protected boolean running;

    /** Reference to the TravelModel */
    private TravelModel model;

    /**
     * Creates a new NotificationThread.
     *
     * @param model The TravelModel containing the activities
     */
    public NotificationThread(TravelModel model) {
        this.model = model;
        this.running = true;
    }

    /**
     * Main method of the thread.
     * Counts down the time until the next activity and prints notifications.
     */
    @Override
    public void run() {
        while (running) {
            try {
                checkNextActivity();
                Thread.sleep(1000); // Update every second for countdown
            } catch (InterruptedException e) {
                System.out.println("NotificationThread was interrupted.");
                break;
            }
        }
    }

    /**
     * Stops the thread.
     */
    public void stopThread() {
        this.running = false;
        this.interrupt();
    }

    /**
     * Checks the next activity and calculates the remaining time.
     */
    private void checkNextActivity() {
        nextActivity = model.getNextActivity();

        if (nextActivity != null) {
            String timeRemaining = calculateTimeRemaining(nextActivity);
            showNotification("Next activity: " + timeRemaining);
        } else {
            showNotification("No activity planned");
        }
    }

    /**
     * Calculates the remaining time until the next activity.
     *
     * @param activity The next activity
     * @return String with the remaining time
     */
    private String calculateTimeRemaining(Activity activity) {
        try {
            LocalDateTime now = LocalDateTime.now();

            // Parse the date and start time of the activity
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

            String dateStr = activity.getDate();
            String timeStr = activity.getStartTime();

            LocalTime activityTime = LocalTime.parse(timeStr, timeFormatter);
            LocalDateTime activityDateTime = LocalDateTime.of(
                    java.time.LocalDate.parse(dateStr, dateFormatter),
                    activityTime
            );

            // Calculate difference
            Duration duration = Duration.between(now, activityDateTime);
            long hoursRemaining = duration.toHours();
            long minutesRemaining = duration.toMinutes() % 60;

            if (hoursRemaining < 0) {
                return activity.getStartTime() + "-" + activity.getEndTime() +
                        " on " + activity.getDate() + " in " + activity.getLocation() +
                        " (already started)";
            } else if (hoursRemaining == 0 && minutesRemaining == 0) {
                return activity.getStartTime() + "-" + activity.getEndTime() +
                        " on " + activity.getDate() + " in " + activity.getLocation() +
                        " (starting now!)";
            } else {
                return activity.getStartTime() + "-" + activity.getEndTime() +
                        " on " + activity.getDate() + " in " + activity.getLocation() +
                        " (" + hoursRemaining + "h " + minutesRemaining + "min remaining)";
            }

        } catch (Exception e) {
            return activity.toString();
        }
    }

    /**
     * Displays a notification (in the console).
     *
     * @param message The message to display
     */
    private void showNotification(String message) {
        System.out.println(message);
    }
}
