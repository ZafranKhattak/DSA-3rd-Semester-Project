package Utilities;
import Tasks.TaskManager;
import Dashboard.Dashboard;

/** Legacy entry-point adapter; the authenticated Dashboard is the primary application UI. */
public class ConsoleMenu {
    private final TaskManager taskManager;
    public ConsoleMenu(TaskManager tm, Object priorityManager, Object studyPlanner, Object undoManager, Object taskQueue) {
        this.taskManager=tm;
    }
    public void start() {
        if(taskManager==null || taskManager.getUserId()<=0) {
            System.out.println("Please sign in through the main StudyPilot menu first.");
            return;
        }
        new Dashboard(taskManager.getUserId());
    }
}
