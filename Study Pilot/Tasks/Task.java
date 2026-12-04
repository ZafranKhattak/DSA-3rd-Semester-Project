
package Tasks;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Task {

    private int taskId, userId;
    private String title, description, category, priority, status;
    private LocalDateTime deadline;
    private BigDecimal estimatedHours;

    // Main Constructor
    public Task(int userId,
                String title,
                String description,
                String category,
                LocalDateTime deadline,
                String priority,
                BigDecimal estimatedHours,
                String status) {

        if (userId <= 0)
            throw new IllegalArgumentException("Invalid User ID");

        this.userId = userId;

        setTitle(title);
        setDescription(description);
        setCategory(category);
        setDeadline(deadline);
        setPriority(priority);
        setEstimatedHours(estimatedHours);
        setStatus(status);
    }

    // Compatibility Constructor for older modules
    public Task(int userId,
                String title,
                String description,
                String category,
                String priority,
                BigDecimal estimatedHours,
                String status) {

        this(userId,
             title,
             description,
             category,
             LocalDateTime.now().plusDays(1),
             priority,
             estimatedHours,
             status);
    }

    // Copy Constructor
    public Task(Task other) {

        this(other.userId,
             other.title,
             other.description,
             other.category,
             other.deadline,
             other.priority,
             other.estimatedHours,
             other.status);

        this.taskId = other.taskId;
    }

    // Getters

    public int getTaskId() {
        return taskId;
    }

    public int getUserId() {
        return userId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getCategory() {
        return category;
    }

    public LocalDateTime getDeadline() {
        return deadline;
    }

    public String getPriority() {
        return priority;
    }

    public BigDecimal getEstimatedHours() {
        return estimatedHours;
    }

    public String getStatus() {
        return status;
    }

    // Setters

    public void setTaskId(int v) {
        if (v <= 0)
            throw new IllegalArgumentException("Invalid Task ID");

        taskId = v;
    }

    public void setTitle(String v) {
        if (v == null || v.trim().isEmpty())
            throw new IllegalArgumentException("Title cannot be empty");

        title = v.trim();
    }

    public void setDescription(String v) {
        description = v;
    }

    public void setCategory(String v) {

        if (v == null)
            throw new IllegalArgumentException("Category cannot be null");

        String x = v.trim();

        if (!x.equalsIgnoreCase("Assignment") &&
            !x.equalsIgnoreCase("Quiz") &&
            !x.equalsIgnoreCase("Exam") &&
            !x.equalsIgnoreCase("Project") &&
            !x.equalsIgnoreCase("Presentation") &&
            !x.equalsIgnoreCase("Other"))

            throw new IllegalArgumentException("Invalid Category");

        category = capitalize(x);
    }

    public void setDeadline(LocalDateTime v) {

        if (v == null)
            throw new IllegalArgumentException("Deadline cannot be null");

        deadline = v;
    }

    public void setPriority(String v) {

        if (v == null)
            throw new IllegalArgumentException("Priority cannot be null");

        String x = v.trim();

        if (!x.equalsIgnoreCase("High") &&
            !x.equalsIgnoreCase("Medium") &&
            !x.equalsIgnoreCase("Low"))

            throw new IllegalArgumentException("Invalid Priority");

        priority = capitalize(x);
    }

    public void setEstimatedHours(BigDecimal v) {

        if (v == null || v.compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("Hours must be positive");

        estimatedHours = v;
    }

    public void setStatus(String v) {

        if (v == null)
            throw new IllegalArgumentException("Status cannot be null");

        String x = v.trim();

        if (!x.equalsIgnoreCase("Pending") &&
            !x.equalsIgnoreCase("In Progress") &&
            !x.equalsIgnoreCase("Completed"))

            throw new IllegalArgumentException("Invalid Status");

        status = x.equalsIgnoreCase("In Progress")
                 ? "In Progress"
                 : capitalize(x);
    }

    // Capitalize Helper Method

    private static String capitalize(String s) {
        return s.substring(0, 1).toUpperCase()
               + s.substring(1).toLowerCase();
    }

    // Display Task

    @Override
    public String toString() {

        return "Task ID: " + taskId +
               "\nUser ID: " + userId +
               "\nTitle: " + title +
               "\nDescription: " + description +
               "\nCategory: " + category +
               "\nDeadline: " + deadline +
               "\nPriority: " + priority +
               "\nEstimated Hours: " + estimatedHours +
               "\nStatus: " + status;
    }
}
