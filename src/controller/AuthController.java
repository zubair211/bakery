package controller;

import dao.UserDAO;
import model.User;

import java.util.regex.Pattern;

/**
 * BUSINESS TIER - login, sign up, the logged-in session and who may open which page.
 * Every method throws IllegalArgumentException with a message that is safe to show to the user.
 * Data comes from UserDAO; this class holds the rules.
 */
public class AuthController {
    public static final int MIN_PASSWORD = 6;
    public static final int MAX_PASSWORD = 64;
    public static final int MIN_USERNAME = 3;
    public static final int MAX_USERNAME = 30;
    public static final int MAX_NAME = 50;

    private static final Pattern USERNAME_PATTERN = Pattern.compile("[A-Za-z0-9._@+-]+");
    private static final Pattern NAME_PATTERN = Pattern.compile("[\\p{L} .'-]+");

    /** The logged-in user. Null when nobody is logged in. */
    private static User currentUser = null;

    /** Checks the credentials and starts the session. */
    public static User login(String username, String password) {
        if (username == null || password == null || username.trim().isEmpty() || password.isEmpty()) {
            throw new IllegalArgumentException("Enter your username and password.");
        }
        User user = UserDAO.findByUsername(username.trim());
        // The password is compared here (case sensitive), not in SQL, because MySQL text matching ignores case.
        if (user == null) throw new IllegalArgumentException("Incorrect username or password.");
        boolean valid = PasswordUtil.verify(password, user.password);
        // Upgrade accounts created by the earlier plain-text version without losing access.
        if (!valid && !PasswordUtil.isHashed(user.password) && user.password.equals(password)) {
            String upgraded = PasswordUtil.hash(password);
            UserDAO.updatePassword(user.username, upgraded);
            user.password = upgraded;
            valid = true;
        }
        if (!valid) throw new IllegalArgumentException("Incorrect username or password.");
        currentUser = user;
        return user;
    }

    /** Validates the sign up form and creates a customer account. */
    public static void register(String fullName, String username, String password, String confirm) {
        fullName = fullName == null ? "" : fullName.trim();
        username = username == null ? "" : username.trim();
        password = password == null ? "" : password;
        confirm = confirm == null ? "" : confirm;

        if (fullName.isEmpty() || username.isEmpty() || password.isEmpty() || confirm.isEmpty()) {
            throw new IllegalArgumentException("Please complete all fields.");
        }
        if (fullName.length() > MAX_NAME || !NAME_PATTERN.matcher(fullName).matches()) {
            throw new IllegalArgumentException("Enter a valid full name (letters only, up to " + MAX_NAME + " characters).");
        }
        if (username.contains(" ")) {
            throw new IllegalArgumentException("Email / Username cannot contain spaces.");
        }
        if (username.length() < MIN_USERNAME || username.length() > MAX_USERNAME) {
            throw new IllegalArgumentException("Email / Username must be " + MIN_USERNAME + " to " + MAX_USERNAME + " characters.");
        }
        if (!USERNAME_PATTERN.matcher(username).matches()) {
            throw new IllegalArgumentException("Email / Username can only use letters, numbers and . _ @ + -");
        }
        if (UserDAO.exists(username)) {
            throw new IllegalArgumentException("This username already exists.");
        }
        if (password.length() < MIN_PASSWORD) {
            throw new IllegalArgumentException("Password must be at least " + MIN_PASSWORD + " characters.");
        }
        if (password.length() > MAX_PASSWORD) {
            throw new IllegalArgumentException("Password can be at most " + MAX_PASSWORD + " characters.");
        }
        if (password.equalsIgnoreCase(username)) {
            throw new IllegalArgumentException("Password must be different from your username.");
        }
        if (!password.equals(confirm)) {
            throw new IllegalArgumentException("Passwords do not match.");
        }
        UserDAO.insert(new User(username, PasswordUtil.hash(password), "customer", fullName));
    }

    public static void logout() {
        currentUser = null;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    public static String currentRole() {
        return currentUser == null ? null : currentUser.role;
    }

    public static String currentUsername() {
        return currentUser == null ? "" : currentUser.username;
    }

    public static String currentFullName() {
        if (currentUser == null) return "";
        return currentUser.fullName == null || currentUser.fullName.isEmpty()
                ? currentUser.username : currentUser.fullName;
    }

    /** Guests may only see the welcome, guest, login and sign up pages. Dashboards need the matching role. */
    public static boolean canAccess(String page) {
        if ("customer".equals(page) || "admin".equals(page) || "supplier".equals(page)) {
            return page.equals(currentRole());
        }
        return true;
    }

    /** Stops an action unless the logged-in user has the given role. */
    public static void requireRole(String role) {
        if (!role.equals(currentRole())) {
            throw new IllegalArgumentException("You do not have permission to do this. Please login as " + role + ".");
        }
    }
}
