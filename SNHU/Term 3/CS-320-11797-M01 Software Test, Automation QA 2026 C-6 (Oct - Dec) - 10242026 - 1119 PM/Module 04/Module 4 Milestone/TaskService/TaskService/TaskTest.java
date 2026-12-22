/*
 * TaskTest.java
 * CS 320 Module Four Milestone - Task Service
 * Author: Draven Chen
 *
 * JUnit 5 tests that check the Task class against its three requirements:
 *   1. Task ID: required, unique, max 10 chars, not null, not updatable
 *   2. Name: required, max 20 chars, not null
 *   3. Description: required, max 50 chars, not null
 * (ID uniqueness is enforced by TaskService and tested in TaskServiceTest.)
 */
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.lang.reflect.Method;

import org.junit.jupiter.api.Test;

class TaskTest {

    private static final String ID_10 = "1234567890";
    private static final String NAME_20 = "abcdefghijklmnopqrst";
    private static final String DESC_50 = "abcdefghijklmnopqrstuvwxyzabcdefghijklmnopqrstuvwx";

    @Test
    void testValidTaskCreation() {
        Task task = new Task("T1", "Write tests", "Write JUnit tests for the task service");
        assertEquals("T1", task.getTaskId());
        assertEquals("Write tests", task.getName());
        assertEquals("Write JUnit tests for the task service", task.getDescription());
    }

    @Test
    void testFieldsAtMaxLengthAreAccepted() {
        Task task = new Task(ID_10, NAME_20, DESC_50);
        assertEquals(ID_10, task.getTaskId());
        assertEquals(NAME_20, task.getName());
        assertEquals(DESC_50, task.getDescription());
    }

    // ---- Requirement 1: Task ID ----

    @Test
    void testTaskIdTooLong() {
        assertThrows(IllegalArgumentException.class,
                () -> new Task("12345678901", "Name", "Description"));
    }

    @Test
    void testTaskIdNull() {
        assertThrows(IllegalArgumentException.class,
                () -> new Task(null, "Name", "Description"));
    }

    @Test
    void testTaskIdNotUpdatable() {
        // There must be no public setter that can change the task ID.
        for (Method method : Task.class.getMethods()) {
            assertFalse(method.getName().equalsIgnoreCase("setTaskId"),
                    "Task ID must not have a setter");
        }
    }

    // ---- Requirement 2: Name ----

    @Test
    void testNameTooLong() {
        assertThrows(IllegalArgumentException.class,
                () -> new Task("T1", NAME_20 + "u", "Description"));
    }

    @Test
    void testNameNull() {
        assertThrows(IllegalArgumentException.class,
                () -> new Task("T1", null, "Description"));
    }

    @Test
    void testSetNameValid() {
        Task task = new Task("T1", "Name", "Description");
        task.setName("New name");
        assertEquals("New name", task.getName());
    }

    @Test
    void testSetNameTooLong() {
        Task task = new Task("T1", "Name", "Description");
        assertThrows(IllegalArgumentException.class, () -> task.setName(NAME_20 + "u"));
        assertEquals("Name", task.getName()); // unchanged after a rejected update
    }

    @Test
    void testSetNameNull() {
        Task task = new Task("T1", "Name", "Description");
        assertThrows(IllegalArgumentException.class, () -> task.setName(null));
    }

    // ---- Requirement 3: Description ----

    @Test
    void testDescriptionTooLong() {
        assertThrows(IllegalArgumentException.class,
                () -> new Task("T1", "Name", DESC_50 + "y"));
    }

    @Test
    void testDescriptionNull() {
        assertThrows(IllegalArgumentException.class,
                () -> new Task("T1", "Name", null));
    }

    @Test
    void testSetDescriptionValid() {
        Task task = new Task("T1", "Name", "Description");
        task.setDescription("New description");
        assertEquals("New description", task.getDescription());
    }

    @Test
    void testSetDescriptionTooLong() {
        Task task = new Task("T1", "Name", "Description");
        assertThrows(IllegalArgumentException.class, () -> task.setDescription(DESC_50 + "y"));
        assertEquals("Description", task.getDescription());
    }

    @Test
    void testSetDescriptionNull() {
        Task task = new Task("T1", "Name", "Description");
        assertThrows(IllegalArgumentException.class, () -> task.setDescription(null));
    }
}
