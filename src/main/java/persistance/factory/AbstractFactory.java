package persistance.factory;

import persistance.dao.BookingDAO;
import persistance.dao.ProductDAO;
import persistance.dao.UserDAO;

public abstract class AbstractFactory {

    private static AbstractFactory instance;

    public static AbstractFactory getInstance() {
        if (instance == null) {
            instance = new PostgresFactory();
        }
        return instance;
    }

    public abstract UserDAO getUserDAO();
    public abstract ProductDAO getProductDAO();
    public abstract BookingDAO getBookingDAO();
}
