package persistance.factory;

import persistance.dao.UserDAO;
import persistance.dao.UserDAOPostgres;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class PostgresFactory extends AbstractFactory {

    private static final String URL = "jdbc:postgresql://localhost:5441/alessandra";
    private static final String USER = "alessandra";
    private static final String PASSWORD = "alessandra";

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
}
