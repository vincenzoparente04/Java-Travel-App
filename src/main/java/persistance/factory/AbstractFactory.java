package persistance.factory;

import persistance.dao.UserDAO;

public abstract class AbstractFactory {

    public static AbstractFactory getInstance() {
        return new PostgresFactory();
    }

    public abstract UserDAO getUserDAO();
}
