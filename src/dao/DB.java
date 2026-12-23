package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DATA TIER - the only place that knows how to open a database connection.
 * Change the defaults below, or set the environment variables
 * BAKERY_DB_URL, BAKERY_DB_USER and BAKERY_DB_PASSWORD.
 */
public class DB {
    private static final String URL = env("BAKERY_DB_URL",
            "jdbc:mysql://localhost:3306/bakery?createDatabaseIfNotExist=true&allowPublicKeyRetrieval=true&useSSL=false");
    private static final String USER = env("BAKERY_DB_USER", "root");
    private static final String PASSWORD = env("BAKERY_DB_PASSWORD", "");

    private static String env(String name, String fallback) {
        String value = System.getenv(name);
        return value == null ? fallback : value;
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
