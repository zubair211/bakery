package dao;

/** Thrown by the data tier when the database cannot be reached or a query fails. */
public class DataAccessException extends RuntimeException {
    public DataAccessException(String message, Throwable cause) {
        super("Database error: " + message, cause);
    }
}
