module org.travelplanner {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.fasterxml.jackson.databind;

    opens org.travelplanner to javafx.fxml;
    opens org.travelplanner.model to com.fasterxml.jackson.databind;
    opens org.travelplanner.controller to javafx.fxml;
    exports org.travelplanner;
    exports org.travelplanner.model;
    exports org.travelplanner.controller;
    exports org.travelplanner.exceptions;
    exports org.travelplanner.threads;
}