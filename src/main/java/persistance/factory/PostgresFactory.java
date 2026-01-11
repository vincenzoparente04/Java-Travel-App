package persistance.factory;

import persistance.dao.conversation.ConversationDAO;
import persistance.dao.conversation.ConversationDAOPostgres;
import persistance.dao.message.MessageDAO;
import persistance.dao.message.MessageDAOPostgres;
import persistance.dao.diary.DiaryDAO;
import persistance.dao.diary.DiaryDAOPostgres;
import persistance.dao.user.UserDAO;
import persistance.dao.user.UserDAOPostgres;
import persistance.dao.schedule.ScheduleDAO;
import persistance.dao.schedule.ScheduleDAOPostgres;
import persistance.dao.booking.BookingDAO;
import persistance.dao.booking.BookingDAOPostgres;
import persistance.dao.product.ProductDAO;
import persistance.dao.product.ProductDAOPostgres;
import persistance.dao.follow.FollowDAO;
import persistance.dao.follow.FollowDAOPostgres;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class PostgresFactory extends AbstractFactory {

    private static final String URL = "jdbc:postgresql://ep-wild-surf-agg2qxqp-pooler.c-2.eu-central-1.aws.neon.tech/neondb?sslmode=require&channelBinding=require";
    private static final String USER = "neondb_owner";
    private static final String PASSWORD = "npg_6fBY2VOrSWox";

    private Connection createConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    @Override
    public UserDAO getUserDAO() {
        try {
            return new UserDAOPostgres(createConnection());
        } catch (SQLException e) {
            throw new RuntimeException("Cannot create DB connection (UserDAO)", e);
        }
    }

    @Override
    public ProductDAO getProductDAO() {
        try {
            return new ProductDAOPostgres(createConnection());
        } catch (SQLException e) {
            throw new RuntimeException("Cannot create DB connection (ProductDAO)", e);
        }
    }

    @Override
    public BookingDAO getBookingDAO() {
        try {
            return new BookingDAOPostgres(createConnection());
        } catch (SQLException e) {
            throw new RuntimeException("Cannot create DB connection (BookingDAO)", e);
        }
    }

    @Override
    public ConversationDAO getConversationDAO() {
        try {
            return new ConversationDAOPostgres(createConnection());
        } catch (SQLException e) {
            throw new RuntimeException("Cannot create ConversationDAO", e);
        }
    }

    @Override
    public MessageDAO getMessageDAO() {
        try {
            return new MessageDAOPostgres(createConnection());
        } catch (SQLException e) {
            throw new RuntimeException("Cannot create MessageDAO", e);
        }
    }

    @Override
    public ScheduleDAO getScheduleDAO() {
        try {
            return new ScheduleDAOPostgres(createConnection());
        } catch (SQLException e) {
            throw new RuntimeException("Cannot create DB connection", e);
        }
    }

    @Override
    public DiaryDAO getDiaryDAO() {
        try {
            return new DiaryDAOPostgres(createConnection());
        } catch (SQLException e) {
            throw new RuntimeException("Cannot create DB connection", e);
        }
    }

    @Override
    public FollowDAO getFollowDAO() {
        try {
            return new FollowDAOPostgres(createConnection());
        } catch (SQLException e) {
            throw new RuntimeException("Cannot create DB connection", e);
        }
    }
}
