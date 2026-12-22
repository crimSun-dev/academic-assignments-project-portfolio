/*
 * AppointmentTest.java
 * CS 320 Module Five Milestone
 * Author: Draven Chen
 *
 * JUnit 5 tests for the Appointment class, covering all three requirements:
 *   1. Appointment ID: required, max 10 characters, not null, not updatable
 *   2. Appointment date: required, not null, not in the past
 *   3. Description: required, max 50 characters, not null
 */

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Date;

import org.junit.jupiter.api.Test;

public class AppointmentTest {

    private static final long ONE_DAY_MS = 24L * 60 * 60 * 1000;

    private Date futureDate() {
        return new Date(System.currentTimeMillis() + ONE_DAY_MS);
    }

    private Date pastDate() {
        return new Date(System.currentTimeMillis() - ONE_DAY_MS);
    }

    // ---------- Valid creation ----------

    @Test
    public void testValidAppointmentIsCreated() {
        Date date = futureDate();
        Appointment appt = new Appointment("A1", date, "Dentist checkup");

        assertEquals("A1", appt.getAppointmentId());
        assertEquals(date, appt.getAppointmentDate());
        assertEquals("Dentist checkup", appt.getDescription());
    }

    // ---------- Requirement 1: Appointment ID ----------

    @Test
    public void testIdAtMaxLengthIsAccepted() {
        Appointment appt = new Appointment("1234567890", futureDate(), "Desc");
        assertEquals("1234567890", appt.getAppointmentId());
    }

    @Test
    public void testIdLongerThanTenCharactersThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> new Appointment("12345678901", futureDate(), "Desc"));
    }

    @Test
    public void testNullIdThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> new Appointment(null, futureDate(), "Desc"));
    }

    @Test
    public void testIdIsNotUpdatable() {
        Appointment appt = new Appointment("A1", futureDate(), "Desc");

        // The class has no setter for the ID. Updating every other field
        // must leave the ID unchanged.
        appt.setAppointmentDate(futureDate());
        appt.setDescription("New description");

        assertEquals("A1", appt.getAppointmentId());
    }

    @Test
    public void testIdHasNoSetterMethod() {
        // Checks the class itself: no public method named setAppointmentId exists
        boolean hasSetter = false;
        for (java.lang.reflect.Method m : Appointment.class.getMethods()) {
            if (m.getName().equals("setAppointmentId")) {
                hasSetter = true;
            }
        }
        assertEquals(false, hasSetter);
    }

    // ---------- Requirement 2: Appointment date ----------

    @Test
    public void testNullDateThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> new Appointment("A1", null, "Desc"));
    }

    @Test
    public void testPastDateThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> new Appointment("A1", pastDate(), "Desc"));
    }

    @Test
    public void testSetDateToValidFutureDate() {
        Appointment appt = new Appointment("A1", futureDate(), "Desc");
        Date newDate = new Date(System.currentTimeMillis() + 7 * ONE_DAY_MS);

        appt.setAppointmentDate(newDate);

        assertEquals(newDate, appt.getAppointmentDate());
    }

    @Test
    public void testSetDateToNullThrows() {
        Appointment appt = new Appointment("A1", futureDate(), "Desc");
        assertThrows(IllegalArgumentException.class,
                () -> appt.setAppointmentDate(null));
    }

    @Test
    public void testSetDateToPastThrows() {
        Appointment appt = new Appointment("A1", futureDate(), "Desc");
        assertThrows(IllegalArgumentException.class,
                () -> appt.setAppointmentDate(pastDate()));
    }

    @Test
    public void testDateCannotBeChangedFromOutside() {
        Date date = futureDate();
        long original = date.getTime();
        Appointment appt = new Appointment("A1", date, "Desc");

        // Changing the caller's Date, or the returned Date, must not
        // change the appointment's stored date
        date.setTime(0);
        appt.getAppointmentDate().setTime(0);

        assertEquals(original, appt.getAppointmentDate().getTime());
        assertNotSame(appt.getAppointmentDate(), appt.getAppointmentDate());
    }

    // ---------- Requirement 3: Description ----------

    @Test
    public void testDescriptionAtMaxLengthIsAccepted() {
        String fifty = "a".repeat(50);
        Appointment appt = new Appointment("A1", futureDate(), fifty);
        assertEquals(fifty, appt.getDescription());
    }

    @Test
    public void testDescriptionLongerThanFiftyCharactersThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> new Appointment("A1", futureDate(), "a".repeat(51)));
    }

    @Test
    public void testNullDescriptionThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> new Appointment("A1", futureDate(), null));
    }

    @Test
    public void testSetDescriptionToValidValue() {
        Appointment appt = new Appointment("A1", futureDate(), "Desc");
        appt.setDescription("Updated description");
        assertEquals("Updated description", appt.getDescription());
    }

    @Test
    public void testSetDescriptionTooLongThrows() {
        Appointment appt = new Appointment("A1", futureDate(), "Desc");
        assertThrows(IllegalArgumentException.class,
                () -> appt.setDescription("a".repeat(51)));
    }

    @Test
    public void testSetDescriptionToNullThrows() {
        Appointment appt = new Appointment("A1", futureDate(), "Desc");
        assertThrows(IllegalArgumentException.class,
                () -> appt.setDescription(null));
    }
}
