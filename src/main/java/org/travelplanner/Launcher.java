package org.travelplanner;

import javafx.application.Application;

/**
 * Standalone launcher class for the TravelPlanner application.
 * Provides the JVM entry point that delegates to the JavaFX Application lifecycle.
 */
public class Launcher {

    /**
     * Main method invoked by the JVM at startup.
     * Launches the JavaFX runtime, which in turn instantiates and starts {@link PlannerApplication}.
     *
     * @param args Command-line arguments passed through to the JavaFX application
     */
    public static void main(String[] args) {
        // Delegate to Application.launch rather than calling new PlannerApplication().start()
        // directly, since JavaFX requires launch() to properly initialize the toolkit
        Application.launch(PlannerApplication.class, args);
    }
}
