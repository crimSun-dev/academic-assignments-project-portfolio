/*
 * TaskServiceTest.java
 * CS 320 Module Four Milestone - Task Service
 * Author: Draven Chen
 *
 * JUnit 5 tests that check the TaskService class against its three requirements:
 *   1. Add tasks with a unique ID
 *   2. Delete tasks per task ID
 *   3. Update name and description per task ID
 */
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TaskServiceTest {

    private TaskService service;

    @BeforeEach
    void setUp() {
        service = new TaskService();
    }

    // ---- Requirement 1: Add tasks with a unique ID ----

    @Test
    void testAddTask() {
        Task task = new Task("T1", "Name", "Description");
        service.addTask(task);
        assertEquals(task, service.getTask("T1"));
    }

    @Test
    void testAddMultipleTasks() {
        service.addTask(new Task("T1", "Name one", "Description one"));
        service.addTask(new Task("T2", "Name two", "Description two"));
        assertNotNull(service.getTask("T1"));
        assertNotNull(service.getTask("T2"));
    }

    @Test
    void testAddDuplicateIdThrows() {
        service.addTask(new Task("T1", "Name", "Description"));
        assertThrows(IllegalArgumentException.class,
                () -> service.addTask(new Task("T1", "Other", "Other description")));
        assertEquals("Name", service.getTask("T1").getName()); // original kept
    }

    @Test
    void testAddNullTaskThrows() {
        assertThrows(IllegalArgumentException.class, () -> service.addTask(null));
    }

    // ---- Requirement 2: Delete tasks per task ID ----

    @Test
    void testDeleteTask() {
        service.addTask(new Task("T1", "Name", "Description"));
        service.deleteTask("T1");
        assertNull(service.getTask("T1"));
    }

    @Test
    void testDeleteOnlyRemovesMatchingId() {
        service.addTask(new Task("T1", "Name", "Description"));
        service.addTask(new Task("T2", "Name", "Description"));
        service.deleteTask("T1");
        assertNull(service.getTask("T1"));
        assertNotNull(service.getTask("T2"));
    }

    @Test
    void testDeleteMissingIdThrows() {
        assertThrows(IllegalArgumentException.class, () -> service.deleteTask("NOPE"));
    }

    @Test
    void testDeleteNullIdThrows() {
        assertThrows(IllegalArgumentException.class, () -> service.deleteTask(null));
    }

    @Test
    void testDeletedIdCanBeReused() {
        service.addTask(new Task("T1", "Name", "Description"));
        service.deleteTask("T1");
        service.addTask(new Task("T1", "New", "New description"));
        assertEquals("New", service.getTask("T1").getName());
    }

    // ---- Requirement 3: Update name and description per task ID ----

    @Test
    void testUpdateName() {
        service.addTask(new Task("T1", "Name", "Description"));
        service.updateName("T1", "Updated name");
        assertEquals("Updated name", service.getTask("T1").getName());
    }

    @Test
    void testUpdateDescription() {
        service.addTask(new Task("T1", "Name", "Description"));
        service.updateDescription("T1", "Updated description");
        assertEquals("Updated description", service.getTask("T1").getDescription());
    }

    @Test
    void testUpdateNameInvalidThrows() {
        service.addTask(new Task("T1", "Name", "Description"));
        assertThrows(IllegalArgumentException.class,
                () -> service.updateName("T1", "This name is way too long"));
        assertThrows(IllegalArgumentException.class, () -> service.updateName("T1", null));
        assertEquals("Name", service.getTask("T1").getName());
    }

    @Test
    void testUpdateDescriptionInvalidThrows() {
        service.addTask(new Task("T1", "Name", "Description"));
        assertThrows(IllegalArgumentException.class, () -> service.updateDescription("T1",
                "This description is definitely longer than fifty characters"));
        assertThrows(IllegalArgumentException.class,
                () -> service.updateDescription("T1", null));
        assertEquals("Description", service.getTask("T1").getDescription());
    }

    @Test
    void testUpdateMissingIdThrows() {
        assertThrows(IllegalArgumentException.class, () -> service.updateName("NOPE", "Name"));
        assertThrows(IllegalArgumentException.class,
                () -> service.updateDescription("NOPE", "Description"));
    }
}
