import java.sql.*;

public class DB {
    public static Connection get() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/eventdb", // CHANGE DB NAME IF NEEDED
                    "root", // USERNAME
                    "root"  // PASSWORD
            );
        } catch(Exception e){
            e.printStackTrace();
            return null;
        }
    }
}
