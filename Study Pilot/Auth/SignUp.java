package Auth;
import Database.DBConnection;
import java.sql.*;
import java.util.Scanner;

public class SignUp {
    public SignUp(){this(new Scanner(System.in));}
    public SignUp(Scanner input){
        System.out.println("\\n========== STUDYPILOT SIGN UP ==========");
        System.out.print("Full name: ");String name=input.nextLine().trim();
        System.out.print("Email: ");String email=input.nextLine().trim();
        System.out.print("Password (at least 8 characters): ");String password=input.nextLine();
        if(name.isEmpty()||!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")||password.length()<8){
            System.out.println("Invalid name/email or password is shorter than 8 characters.");return;
        }
        String sql="INSERT INTO users(full_name,email,password_hash) VALUES(?,?,?)";
        try(Connection c=DBConnection.getConnection();PreparedStatement p=c.prepareStatement(sql)){
            p.setString(1,name);p.setString(2,email);p.setString(3,password);
            p.executeUpdate();System.out.println("Account created. Please sign in.");
        }catch(SQLIntegrityConstraintViolationException e){System.out.println("This email is already registered.");}
        catch(SQLException e){System.out.println("Signup failed: "+e.getMessage());}
    }
}
