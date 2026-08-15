package org.travelplanner.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests for the {@link Activity} class.
 * Verifies that the constructor correctly assigns all fields and that
 * every getter returns the expected value.
 */
public class ActivityTest {

    /**
     * Tests that all five constructor arguments are stored correctly
     * and are returned unchanged by their respective getters.
     */
    @Test
    public void testConstructorAndGetters() {
        Activity activity = new Activity(
                "Museum Visit",
                "2025-02-01",
                "10:00",
                "11:00",
                "Museum Island"
        );

        assertEquals("Museum Visit", activity.getName());
        assertEquals("2025-02-01", activity.getDate());
        assertEquals("10:00", activity.getStartTime());
        assertEquals("11:00", activity.getEndTime());
        assertEquals("Museum Island", activity.getLocation());
    }
}