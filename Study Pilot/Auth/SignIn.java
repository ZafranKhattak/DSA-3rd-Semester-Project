package Auth;
import Database.DBConnection;
import Dashboard.Dashboard;
import java.sql.*;
import java.util.Scanner;

public class SignIn {
    public SignIn(){this(new Scanner(System.in));}
    public SignIn(Scanner input){
        System.out.println("\\n========== STUDYPILOT SIGN IN ==========");
        for(int attempt=1;attempt<=5;attempt++){
            System.out.print("Email: ");String email=input.nextLine().trim();
            System.out.print("Password: ");String password=input.nextLine();
            String sql="SELECT user_id,full_name FROM users WHERE email=? AND password_hash=?";
            try(Connection c=DBConnection.getConnection();PreparedStatement p=c.prepareStatement(sql)){
                p.setString(1,email);p.setString(2,password);
                try(ResultSet r=p.executeQuery()){
                    if(r.next()){
                        System.out.println("Welcome, "+r.getString("full_name")+"!");
                        new Dashboard(r.getInt("user_id"), input);return;
                    }
                }
                System.out.println("Invalid email or password. Attempts left: "+(5-attempt));
            }catch(SQLException e){System.out.println("Database connection/query failed: "+e.getMessage());return;}
        }
        System.out.println("Too many failed attempts.");
    }
}
