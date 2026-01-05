package persistance.dao.user;

import domain.AbstractUser;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import domain.UserRole;


public class UserDAOPostgres implements UserDAO {

    private final Connection connection;

    public UserDAOPostgres(Connection connection) {
        this.connection = connection;
    }

    @Override
    public AbstractUser getByUsername(String username) {

        AbstractUser user = null;

        try {
            PreparedStatement stmt = connection.prepareStatement(
                    "SELECT username, password, role, email, country " +
                            "FROM users WHERE username = ?"
            );
            stmt.setString(1, username);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                user = new AbstractUser(
                        rs.getString("username"),
                        rs.getString("password"),
                        UserRole.valueOf(rs.getString("role")),
                        rs.getString("email"),
                        rs.getString("country")
                );

            }

        } catch (SQLException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

        return user;
    }

    @Override
    public List<AbstractUser> getUsers() {
        List<AbstractUser> list = new ArrayList<>();
        try {
            PreparedStatement stmt = connection.prepareStatement(
                    "SELECT username, password, role, email, country FROM users"
            );
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                list.add(new AbstractUser(
                        rs.getString("username"),
                        rs.getString("password"),
                        UserRole.valueOf(rs.getString("role")),
                        rs.getString("email"),
                        rs.getString("country")
                ));
            }

        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    @Override
    public void add(AbstractUser user) {
        try {
            PreparedStatement stmt = connection.prepareStatement(
                    "INSERT INTO users (username, password, role, email, country) VALUES (?, ?, ?, ?, ?)"
            );
            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getPassword());
            stmt.setString(3, user.getRole().name());
            stmt.setString(4, user.getEmail());
            stmt.setString(5, user.getCountry());

            stmt.executeUpdate();

        } catch (SQLException e) { e.printStackTrace(); }
    }

    @Override
    public void update(AbstractUser user) {
        try {
            PreparedStatement stmt = connection.prepareStatement(
                    "UPDATE users SET password=? WHERE username=?"
            );
            stmt.setString(1, user.getPassword());
            stmt.setString(2, user.getUsername());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void delete(String username) {
        try {
            PreparedStatement stmt = connection.prepareStatement(
                    "DELETE FROM users WHERE username=?"
            );
            stmt.setString(1, username);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<String> searchUsernames(String query, int limit) {
        List<String> results = new ArrayList<>();
        if (query == null) return results;

        String q = query.trim();
        if (q.isEmpty()) return results;

        if (limit <= 0) limit = 20;

        try {
            PreparedStatement stmt = connection.prepareStatement(
                    "SELECT username FROM users WHERE username ILIKE ? ORDER BY username LIMIT ?"
            );
            stmt.setString(1, "%" + q + "%");
            stmt.setInt(2, limit);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                results.add(rs.getString("username"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return results;
    }

}
