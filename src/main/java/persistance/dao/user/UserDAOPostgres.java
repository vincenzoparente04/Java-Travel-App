package persistance.dao.user;

import domain.User;
import domain.UserRole;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import persistance.DataAccessException;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserDAOPostgres implements UserDAO {

    private static final Logger log = LoggerFactory.getLogger(UserDAOPostgres.class);

    private final DataSource dataSource;

    public UserDAOPostgres(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public User getByUsername(String username) {
        String sql = "SELECT username, password, role, email, country FROM users WHERE username = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new User(
                            rs.getString("username"),
                            rs.getString("password"),
                            UserRole.valueOf(rs.getString("role")),
                            rs.getString("email"),
                            rs.getString("country")
                    );
                }
                return null;
            }
        } catch (SQLException e) {
            log.error("Failed to load user {}", username, e);
            throw new DataAccessException("Failed to load user " + username, e);
        }
    }

    @Override
    public void add(User user) {
        String sql = "INSERT INTO users (username, password, role, email, country) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getPassword());
            stmt.setString(3, user.getRole().name());
            stmt.setString(4, user.getEmail());
            stmt.setString(5, user.getCountry());
            stmt.executeUpdate();
        } catch (SQLException e) {
            log.error("Failed to insert user {}", user.getUsername(), e);
            throw new DataAccessException("Failed to insert user " + user.getUsername(), e);
        }
    }

    @Override
    public void updatePassword(String username, String passwordHash) {
        String sql = "UPDATE users SET password = ? WHERE username = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, passwordHash);
            stmt.setString(2, username);
            stmt.executeUpdate();
        } catch (SQLException e) {
            log.error("Failed to update password for {}", username, e);
            throw new DataAccessException("Failed to update password for " + username, e);
        }
    }

    @Override
    public void updateProfile(String username, String email, String country) {
        String sql = "UPDATE users SET email = ?, country = ? WHERE username = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            stmt.setString(2, country);
            stmt.setString(3, username);
            stmt.executeUpdate();
        } catch (SQLException e) {
            log.error("Failed to update profile for {}", username, e);
            throw new DataAccessException("Failed to update profile for " + username, e);
        }
    }

    @Override
    public List<String> searchUsernames(String query, int limit) {
        List<String> results = new ArrayList<>();
        if (query == null || query.isBlank()) return results;
        if (limit <= 0) limit = 20;

        String sql = "SELECT username FROM users WHERE username ILIKE ? ORDER BY username LIMIT ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, "%" + query.trim() + "%");
            stmt.setInt(2, limit);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    results.add(rs.getString("username"));
                }
            }
        } catch (SQLException e) {
            log.error("Failed to search usernames for '{}'", query, e);
            throw new DataAccessException("Failed to search usernames", e);
        }
        return results;
    }
}
