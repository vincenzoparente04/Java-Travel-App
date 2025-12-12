package facade;

import domain.AbstractUser;
import persistance.dao.UserDAO;
import persistance.factory.AbstractFactory;

public class SessionFacade {
    public boolean login(String username, String password, boolean isProvider) {

        if (username == null || username.isEmpty()) return false;
        if (password == null || password.isEmpty()) return false;

        AbstractFactory f = AbstractFactory.getInstance();
        UserDAO userDAO = f.getUserDAO();

        if (!isProvider) {
            AbstractUser userDB = userDAO.getByUsername(username);
            if (userDB == null) return false;

            return userDB.getUsername().equals(username)
                    && userDB.getPassword().equals(password);

        }

        return username.equals("provider") && password.equals("8888");
    }
}
