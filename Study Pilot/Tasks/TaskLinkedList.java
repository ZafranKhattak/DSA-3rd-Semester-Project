package Tasks;

import java.time.LocalDateTime;
import java.math.BigDecimal;

public class TaskLinkedList {

    private static class Node {

        Task task;
        Node next;

        Node(Task task) {

            this.task = task;
            this.next = null;
        }
    }

    private Node head;
    private Node tail;
    private int size;

    public TaskLinkedList() {

        head = null;
        tail = null;
        size = 0;
    }

    // ============== ADD TASK METHOD ==============

    public boolean addTask(Task task) {

        if (task == null ||
                task.getTaskId() <= 0 ||
                searchTask(task.getTaskId()) != null) {

            return false;
        }

        Node newNode = new Node(task);

        if (head == null) {

            head = newNode;
            tail = newNode;
        }

        else {

            tail.next = newNode;
            tail = newNode;
        }

        size++;

        return true;
    }

    // ============== SEARCH TASK ==============

    public Task searchTask(int taskId) {

        if (taskId <= 0) {
            return null;
        }

        Node current = head;

        while (current != null) {

            if (current.task.getTaskId() == taskId) {

                return current.task;
            }

            current = current.next;
        }

        return null;
    }

    // ============== DELETE TASK ==============

    public boolean deleteTask(int taskId) {

        if (head == null || taskId <= 0) {

            return false;
        }

        // Delete first node
        if (head.task.getTaskId() == taskId) {

            head = head.next;

            size--;

            if (head == null) {

                tail = null;
            }

            return true;
        }

        Node current = head;

        while (current.next != null &&
                current.next.task.getTaskId() != taskId) {

            current = current.next;
        }

        // Task not found
        if (current.next == null) {

            return false;
        }

        Node deleteNode = current.next;

        current.next = deleteNode.next;

        // Update tail if last node is deleted
        if (deleteNode == tail) {

            tail = current;
        }

        size--;

        return true;
    }

    // ============== UPDATE TASK ==============

    public boolean updateTask(
            int taskId,
            String title,
            String description,
            String category,
            LocalDateTime deadline,
            String priority,
            BigDecimal estimatedHours,
            String status) {

        Task task = searchTask(taskId);

        if (task == null) {

            return false;
        }

        // Validate all values before modifying existing task
        Task validationTask = new Task(
                task.getUserId(),
                title,
                description,
                category,
                // deadline,
                priority,
                estimatedHours,
                status);

        // Update existing Task object
        task.setTitle(validationTask.getTitle());
        task.setDescription(validationTask.getDescription());
        task.setCategory(validationTask.getCategory());
        // task.setDeadline(validationTask.getDeadline());
        task.setPriority(validationTask.getPriority());
        task.setEstimatedHours(validationTask.getEstimatedHours());
        task.setStatus(validationTask.getStatus());

        return true;
    }

    // ============== DISPLAY ALL TASKS ==============

    public void displayTasks() {

        if (head == null) {

            System.out.println("Task List is Empty!");

            return;
        }

        Node current = head;

        System.out.println("\n========== ALL TASKS ==========");

        while (current != null) {

            System.out.println(current.task);

            System.out.println("----------------------------");

            current = current.next;
        }
    }

    // ============== CONVERT TO ARRAY ==============

    public Task[] toArray() {

        Task[] tasks = new Task[size];

        Node current = head;

        int index = 0;

        while (current != null) {

            tasks[index] = current.task;

            index++;

            current = current.next;
        }

        return tasks;
    }

    // ============== SIZE ==============

    public int getSize() {

        return size;
    }

    // ============== CHECK EMPTY ==============

    public boolean isEmpty() {

        return head == null;
    }

}
