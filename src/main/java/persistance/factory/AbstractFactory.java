package persistance.factory;

import persistance.dao.BookingDAO;
import persistance.dao.FollowDAO;
import persistance.dao.ProductDAO;
import persistance.dao.UserDAO;
import persistance.dao.schedule.ScheduleDAO;

public abstract class AbstractFactory {

    private static AbstractFactory instance;

    public static AbstractFactory getInstance() {
        if (instance == null) {
            instance = new PostgresFactory();
        }
        return instance;
    }

    public abstract UserDAO getUserDAO();

    public abstract ScheduleDAO getScheduleDAO();
    public abstract ProductDAO getProductDAO();
    public abstract BookingDAO getBookingDAO();
    public abstract FollowDAO getFollowDAO();
}
