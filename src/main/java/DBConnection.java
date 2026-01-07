import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    public static Connection getDBConnection() throws SQLException {
        return DriverManager.getConnection(
                System.getenv("JDBC_URL"),
                System.getenv("USERNAME"),
                System.getenv("PASSWORD")
        );
    }
}
