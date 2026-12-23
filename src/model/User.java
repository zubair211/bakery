package model;

/** A registered user (admin, supplier or customer). Plain data only. */
public class User {
    public String username;   // stored in the "email" column
    public String password;
    public String role;       // "admin", "supplier" or "customer"
    public String fullName;

    public User(String username, String password, String role, String fullName) {
        this.username = username;
        this.password = password;
        this.role = role;
        this.fullName = fullName;
    }
}
