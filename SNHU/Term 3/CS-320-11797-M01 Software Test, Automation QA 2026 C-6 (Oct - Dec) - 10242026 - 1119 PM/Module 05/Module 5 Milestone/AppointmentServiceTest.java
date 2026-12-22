/*
 * AppointmentServiceTest.java
 * CS 320 Module Five Milestone
 * Author: Draven Chen
 *
 * JUnit 5 tests for the AppointmentService class, covering both requirements:
 *   1. Add appointments with a unique appointment ID
 *   2. Delete appointments by appointment ID
 */

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Date;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class AppointmentServiceTest {

    private static final long ONE_DAY_MS = 24L * 60 * 60 * 1000;

    private AppointmentService service;

    @BeforeEach
    public void setUp() {
        service = new AppointmentService();
    }

    private Appointment makeAppointment(String id) {
        return new Appointment(id,
                new Date(System.currentTimeMillis() + ONE_DAY_MS),
                "Test appointment");
    }

    // ---------- Requirement 1: Add with unique ID ----------

    @Test
    public void testAddAppointment() {
        Appointment appt = makeAppointment("A1");
        service.addAppointment(appt);

        assertSame(appt, service.getAppointment("A1"));
        assertEquals(1, service.getAppointmentCount());
    }

    @Test
    public void testAddMultipleAppointmentsWithUniqueIds() {
        service.addAppointment(makeAppointment("A1"));
        service.addAppointment(makeAppointment("A2"));
        service.addAppointment(makeAppointment("A3"));

        assertEquals(3, service.getAppointmentCount());
    }

    @Test
    public void testAddDuplicateIdThrows() {
        service.addAppointment(makeAppointment("A1"));

        assertThrows(IllegalArgumentException.class,
                () -> service.addAppointment(makeAppointment("A1")));
        // The original appointment is still the only one stored
        assertEquals(1, service.getAppointmentCount());
    }

    @Test
    public void testAddNullAppointmentThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> service.addAppointment(null));
    }

    // ---------- Requirement 2: Delete by ID ----------

    @Test
    public void testDeleteAppointment() {
        service.addAppointment(makeAppointment("A1"));
        service.deleteAppointment("A1");

        assertNull(service.getAppointment("A1"));
        assertEquals(0, service.getAppointmentCount());
    }

    @Test
    public void testDeleteOnlyRemovesMatchingId() {
        service.addAppointment(makeAppointment("A1"));
        service.addAppointment(makeAppointment("A2"));

        service.deleteAppointment("A1");

        assertNull(service.getAppointment("A1"));
        assertEquals("A2", service.getAppointment("A2").getAppointmentId());
        assertEquals(1, service.getAppointmentCount());
    }

    @Test
    public void testDeleteNonexistentIdThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> service.deleteAppointment("NOPE"));
    }

    @Test
    public void testDeleteNullIdThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> service.deleteAppointment(null));
    }

    @Test
    public void testIdCanBeReusedAfterDelete() {
        service.addAppointment(makeAppointment("A1"));
        service.deleteAppointment("A1");
        service.addAppointment(makeAppointment("A1"));

        assertEquals(1, service.getAppointmentCount());
    }
}
