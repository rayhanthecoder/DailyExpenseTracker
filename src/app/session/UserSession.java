package app.session;

import app.model.User;

/**
 * Simple singleton user session.
 */
public class UserSession {
    private static UserSession instance;
    private final User user;

    private UserSession(User user) {
        this.user = user;
    }

    public static void createSession(User user) {
        instance = new UserSession(user);
    }

    public static UserSession getInstance() {
        if (instance == null) {
            throw new IllegalStateException("No active session. User must log in first.");
        }
        return instance;
    }

    public static void clearSession() {
        instance = null;
    }

    public static boolean isLoggedIn() {
        return instance != null;
    }

    public User getUser() {
        return user;
    }
}
