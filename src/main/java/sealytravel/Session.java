package sealytravel;

import domain.User;

/**
 * Holds the currently logged-in user for the lifetime of the application.
 */
public class Session {

    private User currentUser;

    public User getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public String getUsername() {
        return currentUser != null ? currentUser.getUsername() : null;
    }

    public void clear() {
        currentUser = null;
    }
}
