package Priority;
import Tasks.Task;
import java.time.Duration;
import java.time.LocalDateTime;
public class PriorityCalculator {
    public static int calculateUrgencyScore(Task t){return calculateUrgencyScore(t,LocalDateTime.now());}
    public static int calculateUrgencyScore(Task t,LocalDateTime now){
        if(t==null||now==null)throw new IllegalArgumentException("Task and current time cannot be null");
        long h=Duration.between(now,t.getDeadline()).toHours();
        if(h<=24)return 5;if(h<=72)return 4;if(h<=168)return 3;if(h<=336)return 2;return 1;
    }
    public static int calculateImportanceScore(Task t){
        if(t==null)throw new IllegalArgumentException("Task cannot be null");
        switch(t.getPriority()){case "High":return 3;case "Medium":return 2;default:return 1;}
    }
    public static int calculatePriorityScore(Task t){return calculateUrgencyScore(t)*2+calculateImportanceScore(t);}
    public static int compareTasks(Task a,Task b){
        int c=Integer.compare(calculatePriorityScore(a),calculatePriorityScore(b));
        if(c!=0)return c;
        return b.getDeadline().compareTo(a.getDeadline());
    }
}
