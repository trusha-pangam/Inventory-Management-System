package DBConnect;
import java.sql.*;

public class DbConnection {
    String driverName="com.mysql.cj.jdbc.Driver";
    String dbURL="jdbc:mysql://localhost:3306/ims";
    String dbUser="root";
    String dbPass="";
    public Connection con;

    // Provides connection  to the database
    public void dbConnect()throws Exception{
        Class.forName(driverName);
        con=DriverManager.getConnection(dbURL, dbUser, dbPass);
        if (con!=null) {
            // System.out.println("Connection Successful");
        } else {
            System.out.println("Connection fail");
        }
    }
    

    
}