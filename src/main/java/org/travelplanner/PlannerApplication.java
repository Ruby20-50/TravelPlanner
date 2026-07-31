package org.travelplanner;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Entry point of the TravelPlanner JavaFX application.
 * Bootstraps the primary stage and loads the initial FXML view.
 */
public class PlannerApplication extends Application {

    /**
     * Called by the JavaFX runtime to initialize and show the primary stage.
     * Loads the "planner-view.fxml" layout and attaches it as the root of the scene.
     *
     * @param stage The primary stage provided by the JavaFX runtime
     * @throws IOException If the FXML file cannot be located or loaded
     */
    @Override
    public void start(Stage stage) throws IOException {
        // Load the FXML layout relative to this class's package
        FXMLLoader fxmlLoader = new FXMLLoader(PlannerApplication.class.getResource("planner-view.fxml"));

        // Wrap the loaded layout in a scene with a fixed initial size
        Scene scene = new Scene(fxmlLoader.load(), 320, 240);

        stage.setTitle("Hello!");
        stage.setScene(scene);
        stage.show();
    }
}
