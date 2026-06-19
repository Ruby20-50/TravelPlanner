package com.travelplanner.model;

/**
 * Represents a planned activity in the travel itinerary.
 * An activity has a name, a date, a start and end time, and a location.
 *
 */
public class Activity {

    /** Name of the activity */
    private String name;

    /** Date of the activity (format: YYYY-MM-DD) */
    private String date;

    /** Start time of the activity (format: HH:mm) */
    private String startTime;

    /** End time of the activity (format: HH:mm) */
    private String endTime;

    /** Location of the activity */
    private String location;

    /**
     * Creates a new activity with all required information.
     *
     * @param name      Name of the activity
     * @param date      Date of the activity
     * @param startTime Start time of the activity
     * @param endTime   End time of the activity
     * @param location  Location of the activity
     */
    public Activity(String name, String date, String startTime, String endTime, String location) {
        this.name = name;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.location = location;
    }

    /**
     * Returns the name of the activity.
     *
     * @return Name of the activity
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the date of the activity.
     *
     * @return Date of the activity
     */
    public String getDate() {
        return date;
    }

    /**
     * Returns the start time of the activity.
     *
     * @return Start time of the activity
     */
    public String getStartTime() {
        return startTime;
    }

    /**
     * Returns the end time of the activity.
     *
     * @return End time of the activity
     */
    public String getEndTime() {
        return endTime;
    }

    /**
     * Returns the location of the activity.
     *
     * @return Location of the activity
     */
    public String getLocation() {
        return location;
    }

    /**
     * Returns a string representation of the activity.
     * Format: "startTime-endTime on date in location"
     *
     * @return String representation of the activity
     */
    @Override
    public String toString() {
        return startTime + "-" + endTime + " on " + date + " in " + location;
    }
}