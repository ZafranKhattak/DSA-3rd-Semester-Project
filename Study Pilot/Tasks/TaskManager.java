package Tasks;

import Database.DBConnection;
import java.sql.*;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class TaskManager {

    private final int userId;
    private final TaskLinkedList list = new TaskLinkedList();
    private final TaskBST bst = new TaskBST();

    // ============== CONSTRUCTOR ==============

    public TaskManager(int userId) {

        if (userId <= 0)
            throw new IllegalArgumentException("Invalid User ID");

        this.userId = userId;
        loadTasks();
    }

    // Compatibility constructor for older modules
    // Authenticated application should use TaskManager(userId).

    public TaskManager() {
        this.userId = -1;
    }

    // ============== DATABASE CONNECTION ==============

    private Connection getConnection() throws SQLException {

        Connection c = DBConnection.getConnection();

        if (c == null)
            throw new SQLException("Database connection failed!");

        return c;
    }

    // ============== LOAD TASKS ==============

    private void loadTasks() {

        if (userId <= 0)
            return;

        String sql =
            "SELECT * FROM tasks WHERE user_id=? ORDER BY task_id";

        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Task t = fromRow(rs);

                    if (!list.addTask(t))
                        throw new IllegalStateException(
                            "LinkedList insertion failed!"
                        );

                    if (!bst.insert(t)) {
                        list.deleteTask(t.getTaskId());

                        throw new IllegalStateException(
                            "BST insertion failed!"
                        );
                    }
                }
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                "Could not load tasks: " + e.getMessage(), e
            );
        }
    }

    // ============== RESULT SET TO TASK ==============

    private Task fromRow(ResultSet rs) throws SQLException {

        Task t = new Task(
            rs.getInt("user_id"),
            rs.getString("title"),
            rs.getString("description"),
            rs.getString("category"),
            rs.getTimestamp("deadline").toLocalDateTime(),
            rs.getString("priority"),
            rs.getBigDecimal("estimated_hours"),
            rs.getString("status")
        );

        t.setTaskId(rs.getInt("task_id"));

        return t;
    }

    // ============== ADD TASK ==============

    public boolean addTask(Task task) {

        if (task == null ||
            userId <= 0 ||
            task.getUserId() != userId ||
            task.getTaskId() > 0) {

            return false;
        }

        String sql =
            "INSERT INTO tasks " +
            "(user_id,title,description,category,deadline,priority,estimated_hours,status) " +
            "VALUES(?,?,?,?,?,?,?,?)";

        boolean listAdded = false;
        boolean bstAdded = false;

        try (Connection c = getConnection()) {

            c.setAutoCommit(false);

            try {

                try (PreparedStatement ps =
                     c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

                    bind(ps, task);

                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {

                        if (!keys.next())
                            throw new SQLException(
                                "Task ID was not generated!"
                            );

                        task.setTaskId(keys.getInt(1));
                    }
                }

                // Insert into LinkedList

                if (!list.addTask(task))
                    throw new SQLException(
                        "LinkedList insertion failed!"
                    );

                listAdded = true;

                // Insert into BST

                if (!bst.insert(task))
                    throw new SQLException(
                        "BST insertion failed!"
                    );

                bstAdded = true;

                // Commit database transaction

                c.commit();

                System.out.println("Task Added Successfully!");

                return true;

            } catch (SQLException | RuntimeException e) {

                c.rollback();

                // Rollback in-memory structures

                if (bstAdded)
                    bst.delete(task.getTaskId());

                if (listAdded)
                    list.deleteTask(task.getTaskId());

                System.out.println(
                    "Error while adding task: " + e.getMessage()
                );

                return false;
            }

        } catch (SQLException e) {

            System.out.println(
                "Database error: " + e.getMessage()
            );

            return false;
        }
    }

    // ============== BIND TASK DATA ==============

    private void bind(PreparedStatement ps, Task t)
            throws SQLException {

        ps.setInt(1, t.getUserId());
        ps.setString(2, t.getTitle());
        ps.setString(3, t.getDescription());
        ps.setString(4, t.getCategory());

        ps.setTimestamp(
            5,
            Timestamp.valueOf(t.getDeadline())
        );

        ps.setString(6, t.getPriority());
        ps.setBigDecimal(7, t.getEstimatedHours());
        ps.setString(8, t.getStatus());
    }

    // ============== SEARCH TASK ==============

    public Task searchTask(int id) {

        if (userId <= 0)
            return null;

        Task t = bst.search(id);

        return t != null && t.getUserId() == userId
                ? t : null;
    }

    // ============== UPDATE TASK ==============

    public boolean updateTask(
            int id,
            String title,
            String description,
            String category,
            LocalDateTime deadline,
            String priority,
            BigDecimal hours,
            String status) {

        Task old = searchTask(id);

        if (old == null)
            return false;

        // Validate new values before database update

        Task v = new Task(
            userId,
            title,
            description,
            category,
            deadline,
            priority,
            hours,
            status
        );

        String sql =
            "UPDATE tasks SET title=?, description=?, category=?, " +
            "deadline=?, priority=?, estimated_hours=?, status=? " +
            "WHERE task_id=? AND user_id=?";

        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, v.getTitle());
            ps.setString(2, v.getDescription());
            ps.setString(3, v.getCategory());

            ps.setTimestamp(
                4,
                Timestamp.valueOf(v.getDeadline())
            );

            ps.setString(5, v.getPriority());
            ps.setBigDecimal(6, v.getEstimatedHours());
            ps.setString(7, v.getStatus());
            ps.setInt(8, id);
            ps.setInt(9, userId);

            if (ps.executeUpdate() != 1)
                return false;

            // Update existing object in memory

            old.setTitle(v.getTitle());
            old.setDescription(v.getDescription());
            old.setCategory(v.getCategory());
            old.setDeadline(v.getDeadline());
            old.setPriority(v.getPriority());
            old.setEstimatedHours(v.getEstimatedHours());
            old.setStatus(v.getStatus());

            System.out.println("Task Updated Successfully!");

            return true;

        } catch (SQLException e) {

            System.out.println(
                "Database error while updating task: " + e.getMessage()
            );

            return false;
        }
    }

    // ============== UPDATE TASK OBJECT ==============

    public boolean updateTask(Task t) {

        return t != null &&
               t.getUserId() == userId &&
               updateTask(
                   t.getTaskId(),
                   t.getTitle(),
                   t.getDescription(),
                   t.getCategory(),
                   t.getDeadline(),
                   t.getPriority(),
                   t.getEstimatedHours(),
                   t.getStatus()
               );
    }

    // ============== DELETE TASK ==============

    public boolean deleteTask(int id) {

        Task t = searchTask(id);

        if (t == null)
            return false;

        // Check consistency before deletion

        if (list.searchTask(id) != t) {

            System.out.println("Data Structure Inconsistency!");

            return false;
        }

        String sql =
            "DELETE FROM tasks WHERE task_id=? AND user_id=?";

        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.setInt(2, userId);

            if (ps.executeUpdate() != 1)
                return false;

            list.deleteTask(id);
            bst.delete(id);

            System.out.println("Task Deleted Successfully!");

            return true;

        } catch (SQLException e) {

            System.out.println(
                "Database error while deleting task: " + e.getMessage()
            );

            return false;
        }
    }

    // ============== MARK COMPLETED ==============

    public boolean markCompleted(int id) {

        Task t = searchTask(id);

        if (t == null)
            return false;

        return updateTask(
            id,
            t.getTitle(),
            t.getDescription(),
            t.getCategory(),
            t.getDeadline(),
            t.getPriority(),
            t.getEstimatedHours(),
            "Completed"
        );
    }

    // ============== DISPLAY ALL TASKS ==============

    public void displayAllTasks() {
        list.displayTasks();
    }

    // ============== DISPLAY SORTED TASKS ==============

    public void displayTasksSortedById() {
        bst.inOrder();
    }

    // ============== GET ALL TASKS ==============

    public Task[] getAllTasks() {
        return list.toArray();
    }

    // ============== GET PENDING TASKS ==============

    public Task[] getPendingTasks() {

        List<Task> out = new ArrayList<>();

        for (Task t : getAllTasks()) {

            if (!t.getStatus().equals("Completed"))
                out.add(t);
        }

        return out.toArray(new Task[0]);
    }

    // ============== TOTAL TASKS ==============

    public int getTotalTasks() {
        return list.getSize();
    }

    // ============== COMPLETED TASKS ==============

    public int getCompletedTasks() {

        int n = 0;

        for (Task t : getAllTasks()) {

            if (t.getStatus().equals("Completed"))
                n++;
        }

        return n;
    }

    // ============== PENDING TASK COUNT ==============

    public int getPendingTaskCount() {
        return getTotalTasks() - getCompletedTasks();
    }

    // ============== CHECK EMPTY ==============

    public boolean isEmpty() {
        return list.isEmpty();
    }

    // ============== CHECK CONSISTENCY ==============

    public boolean isConsistent() {

        if (list.getSize() != bst.getSize())
            return false;

        for (Task t : list.toArray()) {

            if (t.getUserId() != userId ||
                bst.search(t.getTaskId()) != t)
                return false;
        }

        return true;
    }

    // ============== GET USER ID ==============

    public int getUserId() {
        return userId;
    }
}
