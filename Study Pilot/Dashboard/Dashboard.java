package Dashboard;

import Tasks.*;
import Priority.*;
import Database.DBConnection;
import java.util.*;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.math.BigDecimal;
import java.sql.*;

public class Dashboard {
    private final Scanner in;
    private final TaskManager manager;
    private final PriorityManager priorities;
    private final StudyPlanner planner;

    public Dashboard(int userId) {
        this(userId, new Scanner(System.in));
    }

    public Dashboard(int userId, Scanner scanner) {
        this.in = scanner;
        manager = new TaskManager(userId);
        priorities = new PriorityManager(manager);
        planner = new StudyPlanner(priorities);
        showDashboard();
    }

    private void showDashboard() {
        int choice;
        do {
            System.out.println("\\n========== STUDYPILOT DASHBOARD ==========");
            System.out.println("1. Add Task" + "\n" +
                    "2. View All Tasks" + "\n" +
                    "3. Update Task" + "\n" +
                    "4. Delete Task" + "\n" +
                    "5. Search Task" + "\n" +
                    "6. Tasks Sorted by ID" + "\n" +
                    "7. Prioritized Tasks"  + "\n" +
                    "8. Recommend Next Task"  + "\n" +
                    "9. Generate & Save Study Plan"  + "\n" +
                    "10. Progress Statistics"  + "\n" +
                    "0. Logout" 
                );
            choice = readInt("Choice: ");
            try {
                switch (choice) {
                    case 1:
                        addTask();
                        break;
                    case 2:
                        manager.displayAllTasks();
                        break;
                    case 3:
                        updateTask();
                        break;
                    case 4:
                        deleteTask();
                        break;
                    case 5:
                        searchTask();
                        break;
                    case 6:
                        manager.displayTasksSortedById();
                        break;
                    case 7:
                        priorities.displayPendingTasksByPriority();
                        break;
                    case 8:
                        priorities.displayRecommendedTask();
                        break;
                    case 9:
                        generateStudyPlan();
                        break;
                    case 10:
                        showProgress();
                        break;
                    case 0:
                        System.out.println("Logged out.");
                        break;
                    default:
                        System.out.println("Invalid choice.");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid input: " + e.getMessage());
            }
        } while (choice != 0);
    }

    private void addTask() {
        String title = readText("Task title: ");

        String desc = readOptional("Description (optional): ");

        String category = readChoice("Category" + "\n" + 
                                     "Assignment" + "\n" + 
                                    "Quiz" + "\n" + 
                                    "Exam"+ "\n" + 
                                    "Project"+ "\n" + 
                                    "Presentation"+ "\n" + 
                                    "Other: ",
                new String[] { "Assignment", 
                                "Quiz", 
                                "Exam", 
                                "Project", 
                                "Presentation", 
                                "Other" });
        LocalDateTime deadline = readDate("Deadline (YYYY-MM-DD): ");
        String priority = readChoice("Priority (High /Medium /Low): ",
                         new String[] { "High", "Medium", "Low" });
        BigDecimal hours = readHours("Estimated hours: ");
        String status = readChoice("Status (Pending /In Progress /Completed): ",
                        new String[] { "Pending", "In Progress", "Completed" });

        Task t = new Task(manager.getUserId(), title, desc, category, deadline, priority, hours, status);
        System.out.println(
                manager.addTask(t) ? "Task saved successfully. ID: " + t.getTaskId() : "Task could not be saved.");
    }

    private void updateTask() {
        int id = readInt("Task ID: ");
        Task t = manager.searchTask(id);
        if (t == null) {
            System.out.println("Task not found.");
            return;
        }
        String title = readText("New title: ");
        String desc = readOptional("New description: ");
        String cat = readChoice("Category: ",
                new String[] { "Assignment", 
                                "Quiz", 
                                "Exam", 
                                "Project", 
                                "Presentation", 
                                "Other" });
        LocalDateTime deadline = readDate("Deadline (YYYY-MM-DD): ");
        String priority = readChoice("Priority: ", new String[] { "High", 
                                            "Medium",
                                            "Low" });
        BigDecimal hours = readHours("Estimated hours: ");
        String status = readChoice("Status: ", new String[] {   "Pending", 
                                                                    "In Progress",
                                                                    "Completed" });
        System.out.println(manager.updateTask(id, title, desc, cat, deadline, priority, hours, status) ? "Task updated."
                : "Update failed.");
    }

    private void deleteTask() {
        int id = readInt("Task ID: ");
        System.out.println(manager.deleteTask(id) ? "Task deleted." : "Task not found / delete failed.");
    }

    private void searchTask() {
        String q = readText("Enter task title or ID: ");
        boolean found = false;
        try {
            Task t = manager.searchTask(Integer.parseInt(q));
            if (t != null) {
                System.out.println(t);
                return;
            }
        } catch (NumberFormatException ignored) {
        }
        for (Task t : manager.getAllTasks())
            if (t.getTitle().toLowerCase().contains(q.toLowerCase())) {
                System.out.println(t + "\\n----------------");
                found = true;
            }
        if (!found)
            System.out.println("No matching task found.");
    }

    private void generateStudyPlan() {
        BigDecimal available = readHours("Available study hours: ");
        Task[] tasks = priorities.getPendingTasksInPriorityOrder();
        planner.displayStudyPlan(tasks, available.doubleValue());
        saveStudyPlan(available, tasks);
    }

    private void saveStudyPlan(BigDecimal available, Task[] tasks) {
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement p = c.prepareStatement(
                    "INSERT INTO study_plans(user_id,plan_date,available_hours) VALUES(?,?,?)",
                    Statement.RETURN_GENERATED_KEYS)) {
                p.setInt(1, manager.getUserId());
                p.setDate(2, java.sql.Date.valueOf(LocalDate.now()));
                p.setBigDecimal(3, available);
                p.executeUpdate();
                try (ResultSet keys = p.getGeneratedKeys()) {
                    if (keys.next()) {
                        int planId = keys.getInt(1);
                        double remaining = available.doubleValue();
                        int seq = 1;
                        try (PreparedStatement item = c.prepareStatement(
                                "INSERT INTO study_plan_items(plan_id,task_id,allocated_hours,sequence_no) VALUES(?,?,?,?)")) {
                            for (Task t : tasks) {
                                if (remaining <= 0)
                                    break;
                                double allocation = Math.min(t.getEstimatedHours().doubleValue(), remaining);
                                remaining -= allocation;
                                item.setInt(1, planId);
                                item.setInt(2, t.getTaskId());
                                item.setBigDecimal(3, BigDecimal.valueOf(allocation));
                                item.setInt(4, seq++);
                                item.addBatch();
                            }
                            item.executeBatch();
                        }
                    }
                }
            }
            c.commit();
            System.out.println("Study plan saved to database.");
        } catch (SQLException e) {
            System.out.println("Could not save study plan: " + e.getMessage());
        }
    }

    private void showProgress() {
        int total = manager.getTotalTasks(), done = manager.getCompletedTasks();
        System.out.println(
                "Total tasks: " + total + "\\nCompleted: " + done + "\\nPending / In progress: " + (total - done));
        System.out.printf("Completion: %.2f%%%n", total == 0 ? 0.0 : (done * 100.0 / total));
    }

    private int readInt(String msg) {
        while (true) {
            try {
                System.out.print(msg);
                return Integer.parseInt(in.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Enter a valid whole number.");
            }
        }
    }

    private String readText(String msg) {
        while (true) {
            System.out.print(msg);
            String s = in.nextLine().trim();
            if (!s.isEmpty())
                return s;
            System.out.println("This field is required.");
        }
    }

    private String readOptional(String msg) {
        System.out.print(msg);
        return in.nextLine().trim();
    }

    private BigDecimal readHours(String msg) {
        while (true) {
            try {
                BigDecimal v = new BigDecimal(readText(msg));
                if (v.compareTo(BigDecimal.ZERO) > 0)
                    return v;
            } catch (NumberFormatException ignored) {
            }
            System.out.println("Enter a number greater than zero.");
        }
    }

    private LocalDateTime readDate(String msg) {
        while (true) {
            try {
                return LocalDate.parse(readText(msg)).atTime(23, 59, 59);
            } catch (DateTimeParseException e) {
                System.out.println("Use YYYY-MM-DD.");
            }
        }
    }

    private String readChoice(String msg, String[] choices) {
        while (true) {
            String v = readText(msg);
            for (String c : choices)
                if (c.equalsIgnoreCase(v))
                    return c;
            System.out.println("Allowed: " + String.join(", ", choices));
        }
    }
}
