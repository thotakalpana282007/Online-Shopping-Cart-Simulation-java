import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/shoppingcart"; // Your DB
    private static final String USER = "root"; // Your DB user
    private static final String PASSWORD = "Kalpana@28"; // Your DB password

    // Get connection
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}