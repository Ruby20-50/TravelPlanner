package org.travelplanner.model;

import org.travelplanner.exceptions.MissingInformationException;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

/**
 * The TravelModel class represents the central data model for a travel planner.
 * It manages destinations, associated means of transport, accommodations, and planned activities.
 * The class provides methods to add and validate travel information.
 *
 */
public class TravelModel {

    /** List of all destinations */
    private List<String> destinations;

    /** Map linking destinations to their means of transport */
    private Map<String, String> transportMap;

    /** Map linking destinations to their accommodations */
    private Map<String, String> accommodationMap;

    /** Map linking destinations to their travel dates */
    private Map<String, String> destinationDateMap;

    /** LinkedList storing all planned activities, sorted by time */
    private LinkedList<Activity> activities;

    /**
     * Constructor initializes all required data structures.
     */
    public TravelModel() {
        this.destinations = new ArrayList<>();
        this.transportMap = new HashMap<>();
        this.accommodationMap = new HashMap<>();
        this.destinationDateMap = new HashMap<>();
        this.activities = new LinkedList<>();
    }

    /**
     * Adds a new destination with a date.
     * Throws a MissingInformationException if destination or date are null.
     *
     * @param destination Name of the destination
     * @param date        Date of the destination
     * @throws MissingInformationException if destination or date are null
     */
    public synchronized void addDestination(String destination, String date)
            throws MissingInformationException {
        if (destination == null || destination.trim().isEmpty()) {
            throw new MissingInformationException("Destination must not be empty!");
        }
        if (date == null || date.trim().isEmpty()) {
            throw new MissingInformationException("Date must not be empty!");
        }

        if (!destinations.contains(destination)) {
            destinations.add(destination);
            destinationDateMap.put(destination, date);
        }
    }

    /**
     * Assigns a means of transport to a destination in a thread-safe manner.
     * Throws a MissingInformationException if destination or transport are null.
     *
     * @param destination Destination
     * @param transport   Means of transport (e.g. train, car, plane, bus)
     * @throws MissingInformationException if destination or transport are null
     */
    public synchronized void addTransport(String destination, String transport)
            throws MissingInformationException {
        if (destination == null || destination.trim().isEmpty()) {
            throw new MissingInformationException("Destination must not be empty!");
        }
        if (transport == null || transport.trim().isEmpty()) {
            throw new MissingInformationException("Means of transport must not be empty!");
        }

        transportMap.put(destination, transport);
    }

    /**
     * Adds a new accommodation in a thread-safe manner and assigns it to a destination.
     *
     * @param destination   Destination
     * @param accommodation Accommodation (e.g. hotel)
     * @throws MissingInformationException if destination or accommodation are null
     */
    public synchronized void addAccommodation(String destination, String accommodation)
            throws MissingInformationException {
        if (destination == null || destination.trim().isEmpty()) {
            throw new MissingInformationException("Destination must not be empty!");
        }
        if (accommodation == null || accommodation.trim().isEmpty()) {
            throw new MissingInformationException("Accommodation must not be empty!");
        }

        accommodationMap.put(destination, accommodation);
    }

    /**
     * Adds a new activity in a thread-safe manner and re-sorts the activity list.
     * Sorting is done by date and, within a day, by start time.
     * The new activity must not be null, otherwise a MissingInformationException is thrown.
     *
     * @param activity The activity to add
     * @throws MissingInformationException if activity is null
     */
    public synchronized void addActivity(Activity activity) throws MissingInformationException {
        if (activity == null) {
            throw new MissingInformationException("Activity must not be null!");
        }

        activities.add(activity);

        // Sort activities by date and start time
        // Tip: this method can be replaced with a Comparator and would then be much shorter
        activities.sort((a1, a2) -> {
            int dateCompare = a1.getDate().compareTo(a2.getDate());
            if (dateCompare != 0) {
                return dateCompare;
            }
            return a1.getStartTime().compareTo(a2.getStartTime());
        });
    }

    /**
     * Checks whether transport and accommodation exist for every destination.
     * Throws a MissingInformationException if any information is missing.
     *
     * @throws MissingInformationException if transport or accommodation are missing for a destination
     */
    public void validateRoute() throws MissingInformationException {
        for (String destination : destinations) {
            if (!transportMap.containsKey(destination)) {
                throw new MissingInformationException(
                        "No means of transport for destination: " + destination
                );
            }
            if (!accommodationMap.containsKey(destination)) {
                throw new MissingInformationException(
                        "No accommodation for destination: " + destination
                );
            }
        }
    }

    /**
     * Returns the list of all planned activities.
     *
     * @return LinkedList of all activities
     */
    public List<Activity> getActivities() {
        return new LinkedList<>(activities);
    }

    /**
     * Returns the list of all destinations.
     *
     * @return List of destinations
     */
    public List<String> getDestinations() {
        return new ArrayList<>(destinations);
    }

    /**
     * Returns the next planned activity, or null if none exists.
     *
     * @return Next activity or null
     */
    public synchronized Activity getNextActivity() {
        if (activities.isEmpty()) {
            return null;
        }
        return activities.getFirst();
    }

    /**
     * Exports the travel plan to a JSON file.
     *
     * @param filePath Path to the JSON file
     * @throws IOException if the file cannot be written
     */
    public void exportToJsonFile(String filePath) throws IOException {
        JSONObject root = new JSONObject();

        // Export destinations
        JSONArray destinationsArray = new JSONArray();
        for (String dest : destinations) {
            JSONObject destObj = new JSONObject();
            destObj.put("name", dest);
            destObj.put("date", destinationDateMap.getOrDefault(dest, ""));
            destObj.put("transport", transportMap.getOrDefault(dest, ""));
            destObj.put("accommodation", accommodationMap.getOrDefault(dest, ""));
            destinationsArray.put(destObj);
        }
        root.put("destinations", destinationsArray);

        // Export activities
        JSONArray activitiesArray = new JSONArray();
        for (Activity activity : activities) {
            JSONObject actObj = new JSONObject();
            actObj.put("name", activity.getName());
            actObj.put("date", activity.getDate());
            actObj.put("startTime", activity.getStartTime());
            actObj.put("endTime", activity.getEndTime());
            actObj.put("location", activity.getLocation());
            activitiesArray.put(actObj);
        }
        root.put("activities", activitiesArray);

        // Write to file
        Files.write(Paths.get(filePath), root.toString(2).getBytes());
    }

    /**
     * Imports a travel plan from a JSON file.
     *
     * @param filePath Path to the JSON file
     * @throws IOException                 if the file cannot be read
     * @throws MissingInformationException if the file contains invalid data
     */
    public void importFromJsonFile(String filePath)
            throws IOException, MissingInformationException {
        // Clear existing data
        destinations.clear();
        transportMap.clear();
        accommodationMap.clear();
        destinationDateMap.clear();
        activities.clear();

        // Read JSON file
        String content = new String(Files.readAllBytes(Paths.get(filePath)));
        JSONObject root = new JSONObject(content);

        // Import destinations
        JSONArray destinationsArray = root.getJSONArray("destinations");
        for (int i = 0; i < destinationsArray.length(); i++) {
            JSONObject destObj = destinationsArray.getJSONObject(i);
            String name = destObj.getString("name");
            String date = destObj.getString("date");
            String transport = destObj.getString("transport");
            String accommodation = destObj.getString("accommodation");

            addDestination(name, date);
            addTransport(name, transport);
            addAccommodation(name, accommodation);
        }

        // Import activities
        JSONArray activitiesArray = root.getJSONArray("activities");
        for (int i = 0; i < activitiesArray.length(); i++) {
            JSONObject actObj = activitiesArray.getJSONObject(i);
            Activity activity = new Activity(
                    actObj.getString("name"),
                    actObj.getString("date"),
                    actObj.getString("startTime"),
                    actObj.getString("endTime"),
                    actObj.getString("location")
            );
            addActivity(activity);
        }
    }
}