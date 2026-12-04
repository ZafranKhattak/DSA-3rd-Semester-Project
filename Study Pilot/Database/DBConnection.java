package Database;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {
    private static final String url = "jdbc:mysql://localhost:3306/studypilot_db";
    private static final String username = "root";
    private static final String password = "ZafranKhan@06";

    public static Connection getConnection() {
        Connection conn = null;    
        try {
            // System.out.println("DataBase started .....");
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection(url, username, password);
            // System.out.println("DataBase connected .....");
            return conn;
        } catch (Exception e) {
            System.out.println("Connection FAIL HOGAYA HAI");
            System.out.println(e.getMessage());
        }
        return conn;
    }

    public static void main(String[] args) {
        
        getConnection();
    }
}
