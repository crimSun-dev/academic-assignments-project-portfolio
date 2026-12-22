/*
 * Appointment.java
 * CS 320 Module Five Milestone
 * Author: Draven Chen
 *
 * Represents a single appointment. All fields are validated on creation and
 * on update:
 *   - appointmentId: required, unique, max 10 characters, not null, not updatable
 *   - appointmentDate: required, not null, cannot be in the past
 *   - description: required, max 50 characters, not null
 */

import java.util.Date;

public class Appointment {

    private static final int MAX_ID_LENGTH = 10;
    private static final int MAX_DESCRIPTION_LENGTH = 50;

    // final, with no setter, so the ID cannot be changed after creation
    private final String appointmentId;
    private Date appointmentDate;
    private String description;

    public Appointment(String appointmentId, Date appointmentDate, String description) {
        validateId(appointmentId);
        validateDate(appointmentDate);
        validateDescription(description);

        this.appointmentId = appointmentId;
        // Store a copy so code outside this class cannot change the date
        this.appointmentDate = new Date(appointmentDate.getTime());
        this.description = description;
    }

    // ---------- Getters ----------

    public String getAppointmentId() {
        return appointmentId;
    }

    public Date getAppointmentDate() {
        // Return a copy so callers cannot change the stored date
        return new Date(appointmentDate.getTime());
    }

    public String getDescription() {
        return description;
    }

    // ---------- Setters (no setter for appointmentId) ----------

    public void setAppointmentDate(Date appointmentDate) {
        validateDate(appointmentDate);
        this.appointmentDate = new Date(appointmentDate.getTime());
    }

    public void setDescription(String description) {
        validateDescription(description);
        this.description = description;
    }

    // ---------- Validation ----------

    private static void validateId(String appointmentId) {
        if (appointmentId == null || appointmentId.length() > MAX_ID_LENGTH) {
            throw new IllegalArgumentException(
                    "Appointment ID must not be null and must be at most "
                    + MAX_ID_LENGTH + " characters.");
        }
    }

    private static void validateDate(Date appointmentDate) {
        if (appointmentDate == null || appointmentDate.before(new Date())) {
            throw new IllegalArgumentException(
                    "Appointment date must not be null and must not be in the past.");
        }
    }

    private static void validateDescription(String description) {
        if (description == null || description.length() > MAX_DESCRIPTION_LENGTH) {
            throw new IllegalArgumentException(
                    "Description must not be null and must be at most "
                    + MAX_DESCRIPTION_LENGTH + " characters.");
        }
    }
}
