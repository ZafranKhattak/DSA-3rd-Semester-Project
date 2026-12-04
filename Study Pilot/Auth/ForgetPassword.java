package Auth;
import Database.DBConnection;
import java.sql.*;
import java.util.Scanner;

public class ForgetPassword {
    public ForgetPassword(){this(new Scanner(System.in));}
    public ForgetPassword(Scanner input){
        System.out.println("\\n========== RESET PASSWORD ==========");
        System.out.print("Registered email: ");String email=input.nextLine().trim();
        System.out.print("New password (at least 8 characters): ");String pass=input.nextLine();
        System.out.print("Confirm password: ");String confirm=input.nextLine();
        if(pass.length()<8||!pass.equals(confirm)){System.out.println("Passwords must match and contain at least 8 characters.");return;}
        try(Connection c=DBConnection.getConnection();PreparedStatement p=c.prepareStatement("UPDATE users SET password_hash=? WHERE email=?")){
            p.setString(1,pass);p.setString(2,email);
            if(p.executeUpdate()>0)System.out.println("Password updated successfully.");
            else System.out.println("No account exists with that email.");
        }catch(SQLException e){System.out.println("Password reset failed: "+e.getMessage());}
    }
}
