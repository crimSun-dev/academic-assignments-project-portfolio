/*
 * TaskService.java
 * CS 320 Module Four Milestone - Task Service
 * Author: Draven Chen
 *
 * In-memory service that adds, deletes, and updates Task objects by ID.
 * Tasks are stored in a HashMap keyed by task ID, so uniqueness checks and
 * lookups are constant time. No database is used.
 */
import java.util.HashMap;
import java.util.Map;

public class TaskService {

    private final Map<String, Task> tasks = new HashMap<>();

    // Adds a task; rejects null tasks and duplicate IDs.
    public void addTask(Task task) {
        if (task == null) {
            throw new IllegalArgumentException("Task must not be null.");
        }
        if (tasks.containsKey(task.getTaskId())) {
            throw new IllegalArgumentException(
                    "Task ID " + task.getTaskId() + " already exists.");
        }
        tasks.put(task.getTaskId(), task);
    }

    // Deletes the task with the given ID.
    public void deleteTask(String taskId) {
        findTask(taskId);
        tasks.remove(taskId);
    }

    // Updates the name of the task with the given ID.
    public void updateName(String taskId, String name) {
        findTask(taskId).setName(name);
    }

    // Updates the description of the task with the given ID.
    public void updateDescription(String taskId, String description) {
        findTask(taskId).setDescription(description);
    }

    // Returns the task with the given ID, or null if none exists.
    public Task getTask(String taskId) {
        return tasks.get(taskId);
    }

    // Looks up a task and throws if the ID is null or not stored.
    private Task findTask(String taskId) {
        if (taskId == null) {
            throw new IllegalArgumentException("Task ID must not be null.");
        }
        Task task = tasks.get(taskId);
        if (task == null) {
            throw new IllegalArgumentException("Task ID " + taskId + " not found.");
        }
        return task;
    }
}
