/*
 * Task.java
 * CS 320 Module Four Milestone - Task Service
 * Author: Draven Chen
 *
 * A Task holds a unique, non-updatable ID plus an updatable name and
 * description. Every field is validated so that an invalid Task can never
 * exist: bad input throws IllegalArgumentException.
 */
public class Task {

    public static final int MAX_ID_LENGTH = 10;
    public static final int MAX_NAME_LENGTH = 20;
    public static final int MAX_DESCRIPTION_LENGTH = 50;

    private final String taskId;   // final: the ID cannot be updated
    private String name;
    private String description;

    public Task(String taskId, String name, String description) {
        validate(taskId, MAX_ID_LENGTH, "Task ID");
        validate(name, MAX_NAME_LENGTH, "Name");
        validate(description, MAX_DESCRIPTION_LENGTH, "Description");

        this.taskId = taskId;
        this.name = name;
        this.description = description;
    }

    // Shared rule for every field: required (not null) and within its length limit.
    private static void validate(String value, int maxLength, String fieldName) {
        if (value == null) {
            throw new IllegalArgumentException(fieldName + " must not be null.");
        }
        if (value.length() > maxLength) {
            throw new IllegalArgumentException(
                    fieldName + " must be " + maxLength + " characters or fewer.");
        }
    }

    public String getTaskId() {
        return taskId;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    // No setter for taskId by design.

    public void setName(String name) {
        validate(name, MAX_NAME_LENGTH, "Name");
        this.name = name;
    }

    public void setDescription(String description) {
        validate(description, MAX_DESCRIPTION_LENGTH, "Description");
        this.description = description;
    }
}
