package Priority;

import Tasks.Task;
import Tasks.TaskManager;

public class PriorityManager {

    private TaskManager taskManager;
    private MaxHeap maxHeap;

    public PriorityManager(TaskManager taskManager) {
        if (taskManager == null) {
            throw new IllegalArgumentException("TaskManager cannot be null");
        }

        this.taskManager = taskManager;
        maxHeap = new MaxHeap();
    }

    public void refreshPriorities() {
        maxHeap.clear();

        Task[] allTasks = taskManager.getAllTasks();

        if (allTasks == null) {
            return;
        }

        for (Task task : allTasks) {
            if (task != null &&
                    !task.getStatus().equalsIgnoreCase("Completed")) {
                maxHeap.insert(task);
            }
        }
    }

    public Task getHighestPriorityTask() {
        refreshPriorities();
        return maxHeap.peek();
    }

    public Task[] getPendingTasksInPriorityOrder() {
        refreshPriorities();
        return maxHeap.getTasksInPriorityOrder();
    }

    public void displayPendingTasksByPriority() {
        Task[] tasks = getPendingTasksInPriorityOrder();

        if (tasks.length == 0) {
            System.out.println("There are no pending tasks.");
            return;
        }

        System.out.println("\nPending Tasks in Priority Order:");

        for (Task task : tasks) {
            System.out.println("--------------------------------");
            System.out.println(task);
            System.out.println("Priority Score: " +
                    PriorityCalculator.calculatePriorityScore(task));
        }
    }

    public void displayRecommendedTask() {
        Task task = getHighestPriorityTask();

        if (task == null) {
            System.out.println("There are no pending tasks.");
            return;
        }

        System.out.println("\nRecommended Task:");
        System.out.println(task);
        System.out.println("Priority Score: " +
                PriorityCalculator.calculatePriorityScore(task));
    }

    public void displayPrioritizedTasks(Task[] tasks) {
        if (tasks == null || tasks.length == 0) { System.out.println("No pending tasks."); return; }
        MaxHeap h = new MaxHeap();
        for (Task t : tasks) if (t != null && !t.getStatus().equalsIgnoreCase("Completed")) h.insert(t);
        for (Task t : h.getTasksInPriorityOrder()) System.out.println(t + "\nPriority Score: " + PriorityCalculator.calculatePriorityScore(t));
    }
    public Task recommendNextTask(Task[] tasks) {
        if (tasks == null) return null;
        MaxHeap h = new MaxHeap();
        for (Task t : tasks) if (t != null && !t.getStatus().equalsIgnoreCase("Completed")) h.insert(t);
        return h.peek();
    }
    public int getPendingTaskCount() {
        refreshPriorities();
        return maxHeap.getSize();
    }
}
