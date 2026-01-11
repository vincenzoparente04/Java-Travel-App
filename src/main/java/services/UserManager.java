package services;

import persistance.dao.user.UserDAO;
import persistance.factory.AbstractFactory;
import domain.AbstractUser;
import domain.UserRole;


public class UserManager {

    private static volatile UserManager instance;

    private final UserDAO userDAO;

    private UserManager() {
        AbstractFactory f = AbstractFactory.getInstance();
        this.userDAO = f.getUserDAO();
    }

    public static UserManager getInstance() {
        if (instance == null) {
            synchronized (UserManager.class) {
                if (instance == null) {
                    instance = new UserManager();
                }
            }
        }
        return instance;
    }

    public AbstractUser login(String username, String password) {
        if (username == null || username.isBlank() ||
                password == null || password.isBlank()) {
            return null;
        }

        AbstractUser user = userDAO.getByUsername(username);
        if (user == null) return null;
        if (!password.equals(user.getPassword())) return null;

        return user;
    }

    public boolean register(String username, String password, UserRole role, String email, String country) {
        if (username == null || username.isBlank() ||
                password == null || password.isBlank() || role ==null) {
            return false;
        }
        AbstractUser alreadyExisting = userDAO.getByUsername(username);
        if (alreadyExisting != null) {
            return false;
        }

        AbstractUser newUser = new AbstractUser(username, password, role, email, country);

        userDAO.add(newUser);

        return true;
    }
}
