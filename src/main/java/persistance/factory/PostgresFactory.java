package persistance.factory;

import persistance.dao.diary.DiaryDAO;
import persistance.dao.diary.DiaryDAOPostgres;
import persistance.dao.user.UserDAO;
import persistance.dao.user.UserDAOPostgres;
import persistance.dao.schedule.ScheduleDAO;
import persistance.dao.schedule.ScheduleDAOPostgres;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class PostgresFactory extends AbstractFactory {

    private static final String URL = "jdbc:postgresql://localhost:5441/sealytravel";
    private static final String USER = "postgres";
    private static final String PASSWORD = "postgres";

    public PostgresFactory() {
        // no need to open connection here
    }

    public Connection createConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    @Override
    public UserDAO getUserDAO() {
        try {
            return new UserDAOPostgres(createConnection());
        } catch (SQLException e) {
            throw new RuntimeException("Cannot create DB connection", e);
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
}
