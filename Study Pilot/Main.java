import Auth.SignIn;
import Auth.SignUp;
import Auth.ForgetPassword;
import Database.DBConnection;
import java.sql.Connection;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        try(Connection ignored=DBConnection.getConnection()){
            System.out.println("Database connected.");
        }catch(Exception e){
            System.out.println("Cannot connect to StudyPilot database: "+e.getMessage());
            System.out.println("Check MySQL service, database schema, and DB credentials in environment variables.");
            return;
        }
        Scanner input=new Scanner(System.in);
        while(true){
            System.out.println("\\n========== STUDYPILOT ==========");
            System.out.println("1. Sign Up" + "\n" + "2. Sign In" + "\n" + "3. Forgot Password" + "\n"+ "0. Exit");
            System.out.print("Choice: ");String choice=input.nextLine().trim();
            switch(choice){
                case "1":
                    new SignUp(input);
                    break;
                case "2":
                    new SignIn(input);
                break;
                case "3":
                    new ForgetPassword(input);
                    break;
                case "0":
                    System.out.println("Goodbye!");
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }
}
