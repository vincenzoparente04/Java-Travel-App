package persistance.factory;

import persistance.dao.*;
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

    public abstract ConversationDAO getConversationDAO();
    public abstract MessageDAO getMessageDAO();
}
