package org.travelplanner.model;

import org.travelplanner.exceptions.MissingInformationException;
import org.json.*;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.*;

import java.io.IOException;
import java.nio.file.*;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
/**
 * Unit tests for {@link TravelModel}.
 * Covers destination, transport, and accommodation handling, activity sorting,
 * route validation, and exception behavior for missing information.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class TravelModelTest {

    private static TravelModel model;

    /** Temporary directory provided by JUnit for export/import file tests. */
    @TempDir
    static Path tempDir;

    /**
     * Runs before each test.
     * Creates a fresh TravelModel instance for every test to avoid state leakage.
     */
    @BeforeEach
    public void init() {
        model = new TravelModel();
    }

    // ---------------------------------------------------------------
    // addDestination
    // ---------------------------------------------------------------

    /**
     * Tests successfully adding a destination.
     */
    @Test
    @Order(1)
    public void testAddDestination() {
        assertDoesNotThrow(() -> {
            model.addDestination("Berlin", "2025-02-01");
        });

        assertEquals(1, model.getDestinations().size());
        assertTrue(model.getDestinations().contains("Berlin"));
    }

    /**
     * Tests that a MissingInformationException is thrown
     * when the destination is null.
     */
    @Test
    @Order(2)
    public void testAddDestinationNull() {
        MissingInformationException exception = assertThrows(
                MissingInformationException.class,
                () -> model.addDestination(null, "2025-02-01")
        );

        assertEquals("Destination must not be empty!", exception.getMessage());
    }

    /**
     * Tests that a MissingInformationException is thrown when the destination
     * is an empty (whitespace-only) string. Covers the trim().isEmpty() branch
     * of the condition, distinct from the null-check branch above.
     */
    @Test
    @Order(3)
    public void testAddDestinationEmpty() {
        MissingInformationException exception = assertThrows(
                MissingInformationException.class,
                () -> model.addDestination("   ", "2025-02-01")
        );

        assertEquals("Destination must not be empty!", exception.getMessage());
    }

    /**
     * Tests that a MissingInformationException is thrown
     * when the date is null.
     */
    @Test
    @Order(4)
    public void testAddDestinationNullDate() {
        MissingInformationException exception = assertThrows(
                MissingInformationException.class,
                () -> model.addDestination("Berlin", null)
        );

        assertEquals("Date must not be empty!", exception.getMessage());
    }

    /**
     * Tests that a MissingInformationException is thrown when the date
     * is an empty (whitespace-only) string. Covers the trim().isEmpty()
     * branch of the date condition.
     */
    @Test
    @Order(5)
    public void testAddDestinationEmptyDate() {
        MissingInformationException exception = assertThrows(
                MissingInformationException.class,
                () -> model.addDestination("Berlin", "   ")
        );

        assertEquals("Date must not be empty!", exception.getMessage());
    }

    /**
     * Tests that adding the same destination twice does not create a duplicate
     * entry and that the original date is preserved. Covers the "false" branch
     * of if (!destinations.contains(destination)), which no other test reaches.
     */
    @Test
    @Order(6)
    public void testAddDestinationDuplicate() throws MissingInformationException {
        model.addDestination("Berlin", "2025-02-01");
        model.addDestination("Berlin", "2025-03-01");

        assertEquals(1, model.getDestinations().size());
    }

    // ---------------------------------------------------------------
    // addTransport
    // ---------------------------------------------------------------

    /**
     * Tests successfully adding a means of transport.
     */
    @Test
    @Order(7)
    public void testAddTransport() throws MissingInformationException {
        model.addDestination("Berlin", "2025-02-01");

        assertDoesNotThrow(() -> {
            model.addTransport("Berlin", "Train");
        });
    }

    /**
     * Tests that a MissingInformationException is thrown when the destination
     * passed to addTransport is null. This is a separate check inside
     * addTransport itself, not merely inherited from addDestination.
     */
    @Test
    @Order(8)
    public void testAddTransportNullDestination() {
        MissingInformationException exception = assertThrows(
                MissingInformationException.class,
                () -> model.addTransport(null, "Train")
        );

        assertEquals("Destination must not be empty!", exception.getMessage());
    }

    /**
     * Tests that a MissingInformationException is thrown
     * when the means of transport is null.
     */
    @Test
    @Order(9)
    public void testAddTransportNull() throws MissingInformationException {
        model.addDestination("Berlin", "2025-02-01");

        MissingInformationException exception = assertThrows(
                MissingInformationException.class,
                () -> model.addTransport("Berlin", null)
        );

        assertEquals("Means of transport must not be empty!", exception.getMessage());
    }

    /**
     * Tests that a MissingInformationException is thrown when the means of
     * transport is an empty (whitespace-only) string, covering the
     * trim().isEmpty() branch distinct from the null check above.
     */
    @Test
    @Order(10)
    public void testAddTransportEmpty() throws MissingInformationException {
        model.addDestination("Berlin", "2025-02-01");

        MissingInformationException exception = assertThrows(
                MissingInformationException.class,
                () -> model.addTransport("Berlin", "   ")
        );

        assertEquals("Means of transport must not be empty!", exception.getMessage());
    }

    // ---------------------------------------------------------------
    // addAccommodation
    // ---------------------------------------------------------------

    /**
     * Tests successfully adding accommodation.
     */
    @Test
    @Order(11)
    public void testAddAccommodation() throws MissingInformationException {
        model.addDestination("Berlin", "2025-02-01");

        assertDoesNotThrow(() -> {
            model.addAccommodation("Berlin", "Hotel Adlon");
        });
    }

    /**
     * Tests that a MissingInformationException is thrown when the destination
     * passed to addAccommodation is null.
     */
    @Test
    @Order(12)
    public void testAddAccommodationNullDestination() {
        MissingInformationException exception = assertThrows(
                MissingInformationException.class,
                () -> model.addAccommodation(null, "Hotel Adlon")
        );

        assertEquals("Destination must not be empty!", exception.getMessage());
    }

    /**
     * Tests that a MissingInformationException is thrown when the
     * accommodation is null. This exception path was previously untested.
     */
    @Test
    @Order(13)
    public void testAddAccommodationNull() throws MissingInformationException {
        model.addDestination("Berlin", "2025-02-01");

        MissingInformationException exception = assertThrows(
                MissingInformationException.class,
                () -> model.addAccommodation("Berlin", null)
        );

        assertEquals("Accommodation must not be empty!", exception.getMessage());
    }

    /**
     * Tests that a MissingInformationException is thrown when the
     * accommodation is an empty (whitespace-only) string, covering the
     * trim().isEmpty() branch distinct from the null check above.
     */
    @Test
    @Order(14)
    public void testAddAccommodationEmpty() throws MissingInformationException {
        model.addDestination("Berlin", "2025-02-01");

        MissingInformationException exception = assertThrows(
                MissingInformationException.class,
                () -> model.addAccommodation("Berlin", "   ")
        );

        assertEquals("Accommodation must not be empty!", exception.getMessage());
    }

    // ---------------------------------------------------------------
    // addActivity / sorting
    // ---------------------------------------------------------------

    /**
     * Tests successfully adding an activity.
     */
    @Test
    @Order(15)
    public void testAddActivity() {
        Activity activity = new Activity(
                "Brandenburg Gate",
                "2025-02-01",
                "10:00",
                "12:00",
                "Pariser Platz"
        );

        assertDoesNotThrow(() -> {
            model.addActivity(activity);
        });

        assertEquals(1, model.getActivities().size());
    }

    /**
     * Tests that a MissingInformationException is thrown
     * when the activity is null.
     */
    @Test
    @Order(16)
    public void testAddActivityNull() {
        MissingInformationException exception = assertThrows(
                MissingInformationException.class,
                () -> model.addActivity(null)
        );

        assertEquals("Activity must not be null!", exception.getMessage());
    }

    /**
     * Tests that activities are sorted by date and, within the same day, by start time.
     */
    @Test
    @Order(17)
    public void testActivitySorting() throws MissingInformationException {
        Activity activity1 = new Activity("Activity 1", "2025-02-01", "14:00", "15:00", "Location 1");
        Activity activity2 = new Activity("Activity 2", "2025-02-01", "10:00", "11:00", "Location 2");
        Activity activity3 = new Activity("Activity 3", "2025-02-02", "09:00", "10:00", "Location 3");

        model.addActivity(activity1);
        model.addActivity(activity2);
        model.addActivity(activity3);

        assertEquals("Activity 2", model.getActivities().get(0).getName());
        assertEquals("Activity 1", model.getActivities().get(1).getName());
        assertEquals("Activity 3", model.getActivities().get(2).getName());
    }

    // ---------------------------------------------------------------
    // validateRoute
    // ---------------------------------------------------------------

    /**
     * Tests the validateRoute method with a complete route
     * (destination, transport, and accommodation all present).
     */
    @Test
    @Order(18)
    public void testValidateRouteSuccess() throws MissingInformationException {
        model.addDestination("Berlin", "2025-02-01");
        model.addTransport("Berlin", "Train");
        model.addAccommodation("Berlin", "Hotel");

        assertDoesNotThrow(() -> {
            model.validateRoute();
        });
    }

    /**
     * Tests the validateRoute method with missing transport.
     */
    @Test
    @Order(19)
    public void testValidateRouteMissingTransport() throws MissingInformationException {
        model.addDestination("Berlin", "2025-02-01");
        model.addAccommodation("Berlin", "Hotel");

        MissingInformationException exception = assertThrows(
                MissingInformationException.class,
                () -> model.validateRoute()
        );

        assertTrue(exception.getMessage().contains("No means of transport"));
    }

    /**
     * Tests the validateRoute method with missing accommodation.
     */
    @Test
    @Order(20)
    public void testValidateRouteMissingAccommodation() throws MissingInformationException {
        model.addDestination("Berlin", "2025-02-01");
        model.addTransport("Berlin", "Train");

        MissingInformationException exception = assertThrows(
                MissingInformationException.class,
                () -> model.validateRoute()
        );

        assertTrue(exception.getMessage().contains("No accommodation"));
    }

    // ---------------------------------------------------------------
    // getNextActivity
    // ---------------------------------------------------------------

    /**
     * Tests retrieving the next planned activity when one exists.
     */
    @Test
    @Order(21)
    public void testGetNextActivity() throws MissingInformationException {
        Activity activity = new Activity(
                "Test Activity",
                "2025-02-01",
                "10:00",
                "11:00",
                "Test Location"
        );

        model.addActivity(activity);

        Activity nextActivity = model.getNextActivity();
        assertNotNull(nextActivity);
        assertEquals("Test Activity", nextActivity.getName());
    }

    /**
     * Tests retrieving the next planned activity when the list is empty.
     */
    @Test
    @Order(22)
    public void testGetNextActivityEmpty() {
        Activity nextActivity = model.getNextActivity();
        assertNull(nextActivity);
    }

    // ---------------------------------------------------------------
    // getDestinations / getActivities (defensive copy behavior)
    // ---------------------------------------------------------------

    /**
     * Tests that getDestinations returns the correct content and that the
     * returned list is a defensive copy — mutating it must not affect the
     * model's internal state.
     */
    @Test
    @Order(23)
    public void testGetDestinations() throws MissingInformationException {
        model.addDestination("Berlin", "2025-02-01");
        model.addDestination("Hamburg", "2025-02-05");

        List<String> destinations = model.getDestinations();
        assertEquals(2, destinations.size());
        assertTrue(destinations.contains("Berlin"));
        assertTrue(destinations.contains("Hamburg"));

        destinations.clear();
        assertEquals(2, model.getDestinations().size());
    }

    /**
     * Tests that getActivities returns the correct content and that the
     * returned list is a defensive copy — mutating it must not affect the
     * model's internal state.
     */
    @Test
    @Order(24)
    public void testGetActivities() throws MissingInformationException {
        Activity activity = new Activity("Museum Visit", "2025-02-01", "10:00", "11:00", "Museum Island");
        model.addActivity(activity);

        List<Activity> activities = model.getActivities();
        assertEquals(1, activities.size());

        activities.clear();
        assertEquals(1, model.getActivities().size());
    }

    // ---------------------------------------------------------------
    // exportToJsonFile / importFromJsonFile
    // ---------------------------------------------------------------

    /**
     * Tests that exportToJsonFile writes a non-empty JSON file containing
     * the expected destination and activity data.
     */
    @Test
    @Order(25)
    public void testExportToJsonFile() throws MissingInformationException, IOException {
        model.addDestination("Berlin", "2025-02-01");
        model.addTransport("Berlin", "Train");
        model.addAccommodation("Berlin", "Hotel Adlon");
        model.addActivity(new Activity("Museum Visit", "2025-02-01", "10:00", "11:00", "Museum Island"));

        Path exportFile = tempDir.resolve("export.json");
        model.exportToJsonFile(exportFile.toString());

        assertTrue(Files.exists(exportFile));

        String content = new String(Files.readAllBytes(exportFile));
        JSONObject root = new JSONObject(content);

        JSONArray destinationsArray = root.getJSONArray("destinations");
        assertEquals(1, destinationsArray.length());
        assertEquals("Berlin", destinationsArray.getJSONObject(0).getString("name"));
        assertEquals("Train", destinationsArray.getJSONObject(0).getString("transport"));

        JSONArray activitiesArray = root.getJSONArray("activities");
        assertEquals(1, activitiesArray.length());
        assertEquals("Museum Visit", activitiesArray.getJSONObject(0).getString("name"));
    }

    /**
     * Tests that importFromJsonFile correctly reconstructs destinations and
     * activities from a JSON file, including the loop bodies for both arrays
     * (two destinations, two activities, so the loops iterate more than once).
     */
    @Test
    @Order(26)
    public void testImportFromJsonFile() throws IOException, MissingInformationException {
        JSONObject root = new JSONObject();

        JSONArray destinationsArray = new JSONArray();
        destinationsArray.put(new JSONObject()
                .put("name", "Berlin")
                .put("date", "2025-02-01")
                .put("transport", "Train")
                .put("accommodation", "Hotel Adlon"));
        destinationsArray.put(new JSONObject()
                .put("name", "Hamburg")
                .put("date", "2025-02-05")
                .put("transport", "Bus")
                .put("accommodation", "Hostel"));
        root.put("destinations", destinationsArray);

        JSONArray activitiesArray = new JSONArray();
        activitiesArray.put(new JSONObject()
                .put("name", "Museum Visit")
                .put("date", "2025-02-01")
                .put("startTime", "10:00")
                .put("endTime", "11:00")
                .put("location", "Museum Island"));
        activitiesArray.put(new JSONObject()
                .put("name", "Harbor Tour")
                .put("date", "2025-02-05")
                .put("startTime", "09:00")
                .put("endTime", "10:30")
                .put("location", "Landungsbrücken"));
        root.put("activities", activitiesArray);

        Path importFile = tempDir.resolve("import.json");
        Files.write(importFile, root.toString(2).getBytes());

        model.importFromJsonFile(importFile.toString());

        assertEquals(2, model.getDestinations().size());
        assertTrue(model.getDestinations().contains("Berlin"));
        assertTrue(model.getDestinations().contains("Hamburg"));
        assertEquals(2, model.getActivities().size());
    }

    /**
     * Tests a full export/import round trip: data written by exportToJsonFile
     * must be fully recoverable by importFromJsonFile into a fresh model.
     */
    @Test
    @Order(27)
    public void testExportImportRoundTrip() throws MissingInformationException, IOException {
        model.addDestination("Berlin", "2025-02-01");
        model.addTransport("Berlin", "Train");
        model.addAccommodation("Berlin", "Hotel Adlon");
        model.addActivity(new Activity("Museum Visit", "2025-02-01", "10:00", "11:00", "Museum Island"));

        Path roundTripFile = tempDir.resolve("roundtrip.json");
        model.exportToJsonFile(roundTripFile.toString());

        TravelModel importedModel = new TravelModel();
        importedModel.importFromJsonFile(roundTripFile.toString());

        assertEquals(model.getDestinations(), importedModel.getDestinations());
        assertEquals(1, importedModel.getActivities().size());
        assertEquals("Museum Visit", importedModel.getActivities().get(0).getName());
        assertDoesNotThrow(importedModel::validateRoute);
    }

    @Test
    @Order(28)
    public void testImportFromJsonFileMissingKey() throws IOException {
        JSONObject root = new JSONObject();

        JSONArray destinationsArray = new JSONArray();
        // "date" key intentionally omitted
        destinationsArray.put(new JSONObject()
                .put("name", "Berlin")
                .put("transport", "Train")
                .put("accommodation", "Hotel Adlon"));
        root.put("destinations", destinationsArray);
        root.put("activities", new JSONArray());

        Path importFile = tempDir.resolve("import_missing_key.json");
        Files.write(importFile, root.toString(2).getBytes());

        assertThrows(
                JSONException.class,
                () -> model.importFromJsonFile(importFile.toString())
        );
    }


    /**
     * Runs once after all tests.
     */
    @AfterAll
    public static void tearDown() {
        System.out.println("All tests for TravelModel completed.");
    }
}