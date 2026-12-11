package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Opens connections to the MySQL database. */
public class DBconnection {

    // XAMPP default account: user "root" with an empty password
    private static final String URL = System.getProperty("db.url",
            "jdbc:mysql://localhost:3306/pharmastock");
    private static final String USER = System.getProperty("db.user", "root");
    private static final String PASSWORD = System.getProperty("db.password", "");

    private DBconnection() {
    }

    /** Returns a new connection. Close it with try-with-resources. */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
