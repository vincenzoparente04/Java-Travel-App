package persistance.factory;

import persistance.dao.conversation.ConversationDAO;
import persistance.dao.message.MessageDAO;
import persistance.dao.diary.DiaryDAO;
import persistance.dao.user.UserDAO;
import persistance.dao.booking.BookingDAO;
import persistance.dao.product.ProductDAO;
import persistance.dao.follow.FollowDAO;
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

    public abstract DiaryDAO getDiaryDAO();
    public abstract FollowDAO getFollowDAO();
    public abstract ConversationDAO getConversationDAO();
    public abstract MessageDAO getMessageDAO();
}
