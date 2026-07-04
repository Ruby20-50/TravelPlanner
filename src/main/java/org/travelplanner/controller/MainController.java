package org.travelplanner.controller;

import org.travelplanner.exceptions.MissingInformationException;
import org.travelplanner.model.Activity;
import org.travelplanner.model.TravelModel;
import org.travelplanner.threads.NotificationThread;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;

/**
 * Controller class for the Travel Planner application.
 * Connects the view (FXML) with the model and processes user input.
 */
public class MainController implements Initializable {

    @FXML
    private ListView<String> destinationListView;

    @FXML
    private TextArea activityTextArea;

    @FXML
    private Label nextActivityLabel;

    @FXML
    private TextField destinationField;

    @FXML
    private ComboBox<String> transportComboBox;

    @FXML
    private TextField activityField;

    @FXML
    private TextField timeField;

    @FXML
    private TextField locationField;

    /** The data model */
    private TravelModel model;

    /** Thread for notifications */
    private NotificationThread notificationThread;

    FileChooser fileChooser = new FileChooser();


    /**
     * Initializes the controller after the FXML file has been loaded.
     *
     * @param url            URL of the FXML file
     * @param resourceBundle ResourceBundle for localization
     */
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        model = new TravelModel();

        // Start notification thread
        startNotificationThread();

        // Set default transport
        transportComboBox.setValue("Train");
    }

    /**
     * Starts the notification thread.
     */
    private void startNotificationThread() {
        notificationThread = new NotificationThread(model) {
            @Override
            public void run() {
                while (running) {
                    try {
                        Activity nextActivity = model.getNextActivity();

                        Platform.runLater(() -> {
                            if (nextActivity != null) {
                                // Calculate remaining time
                                String timeInfo = calculateTimeRemaining(nextActivity);
                                nextActivityLabel.setText(timeInfo);
                            } else {
                                nextActivityLabel.setText("No activity planned");
                            }
                        });

                        Thread.sleep(1000); // Update every second for countdown
                    } catch (InterruptedException e) {
                        break;
                    }
                }
            }
        };
        notificationThread.setDaemon(true);
        notificationThread.start();
    }

    /**
     * Calculates the remaining time until the next activity.
     *
     * @param activity The next activity
     * @return Formatted string with activity info and remaining time
     */
    private String calculateTimeRemaining(Activity activity) {
        try {
            java.time.LocalDateTime now = java.time.LocalDateTime.now();

            // Parse date and time
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

            LocalDateTime activityDateTime = LocalDateTime.of(
                    LocalDate.parse(activity.getDate(), dateFormatter),
                    LocalTime.parse(activity.getStartTime(), timeFormatter)
            );

            // Calculate difference
            long hoursRemaining = java.time.temporal.ChronoUnit.HOURS.between(now, activityDateTime);
            long minutesRemaining = java.time.temporal.ChronoUnit.MINUTES.between(now, activityDateTime) % 60;

            String baseInfo = activity.getStartTime() + "-" + activity.getEndTime() +
                    " on " + activity.getDate() + " in " + activity.getLocation();

            if (hoursRemaining < 0) {
                return baseInfo + " (already started)";
            } else if (hoursRemaining == 0 && minutesRemaining <= 0) {
                return baseInfo + " (starting now!)";
            } else {
                return baseInfo + " (" + hoursRemaining + "h " + minutesRemaining + "min remaining)";
            }

        } catch (Exception e) {
            return activity.getStartTime() + "-" + activity.getEndTime() +
                    " on " + activity.getDate() + " in " + activity.getLocation();
        }
    }

    /**
     * Handler for the "Add" button.
     * Adds a new destination with a means of transport.
     */
    @FXML
    private void handleAddDestination() {
        try {
            String destination = destinationField.getText();
            String transport = transportComboBox.getValue();
            String date = LocalDate.now().toString();

            // Add destination and transport
            model.addDestination(destination, date);
            model.addTransport(destination, transport);

            // Add default accommodation
            model.addAccommodation(destination, "Hotel");

            // Update ListView
            updateDestinationList();

            // Clear fields
            destinationField.clear();

            showInfo("Destination added: " + destination);

        } catch (MissingInformationException e) {
            showError(e.getMessage());
        }
    }

    /**
     * Handler for the "Activity" button.
     * Adds a new activity.
     */
    @FXML
    private void handleAddActivity() {
        try {
            String activityName = activityField.getText();
            String time = timeField.getText();
            String location = locationField.getText();
            String date = LocalDate.now().toString();

            // Validation
            if (activityName == null || activityName.trim().isEmpty()) {
                showError("Please enter an activity!");
                return;
            }
            if (time == null || time.trim().isEmpty()) {
                showError("Please enter a time!");
                return;
            }
            if (location == null || location.trim().isEmpty()) {
                showError("Please enter a location!");
                return;
            }

            // Split time into start and end (e.g. "12:00-13:00")
            String startTime;
            String endTime;
            if (time.contains("-")) {
                String[] times = time.split("-");
                startTime = times[0].trim();
                endTime = times[1].trim();
            } else {
                startTime = time;
                endTime = time;
            }

            // Create and add activity
            Activity activity = new Activity(activityName, date, startTime, endTime, location);
            model.addActivity(activity);

            // Update view
            updateActivityView();

            // Clear fields
            activityField.clear();
            timeField.clear();
            locationField.clear();

            showInfo("Activity added: " + activityName);

        } catch (MissingInformationException e) {
            showError(e.getMessage());
        }
    }

    /**
     * Handler for the "Validate Route" button.
     * Validates the complete travel route.
     */
    @FXML
    private void handleValidateRoute() {
        try {
            model.validateRoute();
            showInfo("Route is complete! All destinations have transport and accommodation.");
        } catch (MissingInformationException e) {
            showError("Route incomplete: " + e.getMessage());
        }
    }

    /**
     * Handler for the "Export" button.
     * Exports the travel plan as a JSON file.
     */
    @FXML
    private void handleExportJson() {
        fileChooser.setTitle("Export travel plan");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("JSON files", "*.json")
        );
        fileChooser.setInitialFileName("travel-plan.json");

        File file = fileChooser.showSaveDialog(destinationListView.getScene().getWindow());

        if (file != null) {
            try {
                model.exportToJsonFile(file.getAbsolutePath());
                showInfo("Travel plan exported successfully!");
            } catch (IOException e) {
                showError("Error while exporting: " + e.getMessage());
            }
        }
    }

    /**
     * Handler for the "Import" button.
     * Imports a travel plan from a JSON file.
     */
    @FXML
    private void handleImportJson() {
        fileChooser.setTitle("Import travel plan");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("JSON files", "*.json")
        );

        File file = fileChooser.showOpenDialog(destinationListView.getScene().getWindow());

        if (file != null) {
            try {
                model.importFromJsonFile(file.getAbsolutePath());
                updateDestinationList();
                updateActivityView();
                showInfo("Travel plan imported successfully!");
            } catch (IOException e) {
                showError("Error while importing: " + e.getMessage());
            } catch (MissingInformationException e) {
                showError("Invalid data: " + e.getMessage());
            }
        }
    }

    /**
     * Updates the destination list in the ListView.
     */
    private void updateDestinationList() {
        destinationListView.getItems().clear();
        destinationListView.getItems().addAll(model.getDestinations());
    }

    /**
     * Updates the activity display in the TextArea.
     */
    private void updateActivityView() {
        activityTextArea.clear();

        for (Activity activity : model.getActivities()) {
            activityTextArea.appendText(activity.toString() + "\n");
        }
    }

    /**
     * Displays an information message.
     *
     * @param message The message to display
     */
    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Displays an error message.
     *
     * @param message The error message to display
     */
    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Stops the notification thread when the application closes.
     */
    public void shutdown() {
        if (notificationThread != null) {
            notificationThread.stopThread();
        }
    }
}