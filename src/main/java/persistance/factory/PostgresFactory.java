package persistance.factory;


import persistance.dao.*;
import persistance.dao.schedule.ScheduleDAO;
import persistance.dao.schedule.ScheduleDAOPostgres;


import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class PostgresFactory extends AbstractFactory {

    private static final String URL = "jdbc:postgresql://localhost:5441/sealytravel";
    private static final String USER = "postgres";
    private static final String PASSWORD = "postgres";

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
}
