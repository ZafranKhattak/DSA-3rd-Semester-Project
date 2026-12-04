package Priority;
import Tasks.Task;
public class StudyPlanner {
    private final PriorityManager priorityManager;
    public StudyPlanner(PriorityManager pm){if(pm==null)throw new IllegalArgumentException("PriorityManager cannot be null");priorityManager=pm;}
    public void createStudyPlan(double availableHours){displayStudyPlan(priorityManager.getPendingTasksInPriorityOrder(),availableHours);}
    public void displayStudyPlan(Task[] tasks,double availableHours){
        if(availableHours<=0){System.out.println("Available hours must be greater than zero.");return;}
        if(tasks==null||tasks.length==0){System.out.println("There are no pending tasks for the study plan.");return;}
        double remaining=availableHours;
        System.out.println("\n========== STUDY PLAN ==========");
        System.out.println("Available study hours: "+availableHours);
        for(Task t:tasks){
            if(t==null||t.getStatus().equalsIgnoreCase("Completed")||remaining<=0)continue;
            double required=t.getEstimatedHours().doubleValue();
            double allocated=Math.min(required,remaining);remaining-=allocated;
            System.out.println("\nTask: "+t.getTitle()+" (ID: "+t.getTaskId()+")");
            System.out.println("Allocated Hours: "+allocated);
            if(allocated<required)System.out.println("Remaining Work: "+(required-allocated)+" hours");
        }
        System.out.println("\nUnused study hours: "+remaining);
    }
}
