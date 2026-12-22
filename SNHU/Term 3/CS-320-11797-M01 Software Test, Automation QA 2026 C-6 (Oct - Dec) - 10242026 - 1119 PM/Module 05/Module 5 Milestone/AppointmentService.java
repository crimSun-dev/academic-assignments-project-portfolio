/*
 * AppointmentService.java
 * CS 320 Module Five Milestone
 * Author: Draven Chen
 *
 * Stores appointments in memory (no database). Supports:
 *   - adding appointments with a unique appointment ID
 *   - deleting appointments by appointment ID
 *   - looking up an appointment by ID
 */

import java.util.HashMap;
import java.util.Map;

public class AppointmentService {

    // Keyed by appointment ID so lookups, duplicate checks and deletes are O(1)
    private final Map<String, Appointment> appointments = new HashMap<>();

    /**
     * Adds an appointment. Throws if the appointment is null or its ID is
     * already in use.
     */
    public void addAppointment(Appointment appointment) {
        if (appointment == null) {
            throw new IllegalArgumentException("Appointment must not be null.");
        }
        String id = appointment.getAppointmentId();
        if (appointments.containsKey(id)) {
            throw new IllegalArgumentException(
                    "An appointment with ID '" + id + "' already exists.");
        }
        appointments.put(id, appointment);
    }

    /**
     * Deletes the appointment with the given ID. Throws if no appointment
     * has that ID.
     */
    public void deleteAppointment(String appointmentId) {
        if (appointmentId == null || !appointments.containsKey(appointmentId)) {
            throw new IllegalArgumentException(
                    "No appointment found with ID '" + appointmentId + "'.");
        }
        appointments.remove(appointmentId);
    }

    /**
     * Returns the appointment with the given ID, or null if there is none.
     */
    public Appointment getAppointment(String appointmentId) {
        return appointments.get(appointmentId);
    }

    /**
     * Returns how many appointments are stored.
     */
    public int getAppointmentCount() {
        return appointments.size();
    }
}
