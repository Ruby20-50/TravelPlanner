package org.travelplanner.model;
import org.travelplanner.exceptions.MissingInformationException;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;
/**
 * Unit tests for {@link TravelModel}.
 * Covers destination, transport, and accommodation handling, activity sorting,
 * route validation, and exception behavior for missing information.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class TravelModelTest{

    private static TravelModel model;

    /**
     * Runs once before all tests.
     * Initializes the TravelModel.
     */
    @BeforeAll
    public static void setup() {
        model = new TravelModel();
    }

    /**
     * Runs before each test.
     * Creates a fresh TravelModel instance for every test to avoid state leakage.
     */
    @BeforeEach
    public void init() {
        model = new TravelModel();
    }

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
     * Tests that a MissingInformationException is thrown
     * when the date is null.
     */
    @Test
    @Order(3)
    public void testAddDestinationNullDate() {
        MissingInformationException exception = assertThrows(
                MissingInformationException.class,
                () -> model.addDestination("Berlin", null)
        );

        assertEquals("Date must not be empty!", exception.getMessage());
    }

    /**
     * Tests successfully adding a means of transport.
     */
    @Test
    @Order(4)
    public void testAddTransport() throws MissingInformationException {
        model.addDestination("Berlin", "2025-02-01");

        assertDoesNotThrow(() -> {
            model.addTransport("Berlin", "Train");
        });
    }

    /**
     * Tests that a MissingInformationException is thrown
     * when the means of transport is null.
     */
    @Test
    @Order(5)
    public void testAddTransportNull() throws MissingInformationException {
        model.addDestination("Berlin", "2025-02-01");

        MissingInformationException exception = assertThrows(
                MissingInformationException.class,
                () -> model.addTransport("Berlin", null)
        );

        assertEquals("Means of transport must not be empty!", exception.getMessage());
    }

    /**
     * Tests successfully adding accommodation.
     */
    @Test
    @Order(6)
    public void testAddAccommodation() throws MissingInformationException {
        model.addDestination("Berlin", "2025-02-01");

        assertDoesNotThrow(() -> {
            model.addAccommodation("Berlin", "Hotel Adlon");
        });
    }

    /**
     * Tests successfully adding an activity.
     */
    @Test
    @Order(7)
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
    @Order(8)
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
    @Order(9)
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

    /**
     * Tests the validateRoute method with a complete route
     * (destination, transport, and accommodation all present).
     */
    @Test
    @Order(10)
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
    @Order(11)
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
    @Order(12)
    public void testValidateRouteMissingAccommodation() throws MissingInformationException {
        model.addDestination("Berlin", "2025-02-01");
        model.addTransport("Berlin", "Train");

        MissingInformationException exception = assertThrows(
                MissingInformationException.class,
                () -> model.validateRoute()
        );

        assertTrue(exception.getMessage().contains("No accommodation"));
    }

    /**
     * Tests retrieving the next planned activity when one exists.
     */
    @Test
    @Order(13)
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
    @Order(14)
    public void testGetNextActivityEmpty() {
        Activity nextActivity = model.getNextActivity();
        assertNull(nextActivity);
    }

    /**
     * Runs once after all tests.
     */
    @AfterAll
    public static void tearDown() {
        System.out.println("All tests for TravelModel completed.");
    }
}
