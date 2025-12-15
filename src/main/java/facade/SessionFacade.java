package facade;

import domain.AbstractUser;
import services.UserManager;

public class SessionFacade {

    private static volatile SessionFacade instance;

    private final UserManager userManager;
    private AbstractUser currentUser;

    private SessionFacade() {
        this.userManager = UserManager.getInstance();
    }

    public static SessionFacade getInstance() {
        if (instance == null) {
            synchronized (SessionFacade.class) {
                if (instance == null) {
                    instance = new SessionFacade();
                }
            }
        }
        return instance;
    }

    public boolean login(String username, String password) {
        AbstractUser user = userManager.login(username, password);
        if (user == null) return false;

        currentUser = user;
        return true;
    }

    public boolean register(String username, String password) {
        return userManager.register(username, password);
    }

    public void logout() {
        currentUser = null;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public AbstractUser getCurrentUser() {
        return currentUser;
    }
}
