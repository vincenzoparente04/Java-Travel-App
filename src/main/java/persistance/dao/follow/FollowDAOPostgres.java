package persistance.dao.follow;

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

public class FollowDAOPostgres implements FollowDAO {

    private static final Logger log = LoggerFactory.getLogger(FollowDAOPostgres.class);

    private final DataSource dataSource;

    public FollowDAOPostgres(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public boolean follow(String followerUsername, String followeeUsername) {
        String sql = "INSERT INTO follows (follower_username, followee_username) VALUES (?, ?) ON CONFLICT DO NOTHING";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, followerUsername);
            stmt.setString(2, followeeUsername);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            log.error("Failed to follow {} -> {}", followerUsername, followeeUsername, e);
            throw new DataAccessException("Failed to follow " + followeeUsername, e);
        }
    }

    @Override
    public boolean unfollow(String followerUsername, String followeeUsername) {
        String sql = "DELETE FROM follows WHERE follower_username = ? AND followee_username = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, followerUsername);
            stmt.setString(2, followeeUsername);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            log.error("Failed to unfollow {} -> {}", followerUsername, followeeUsername, e);
            throw new DataAccessException("Failed to unfollow " + followeeUsername, e);
        }
    }

    @Override
    public boolean isFollowing(String followerUsername, String followeeUsername) {
        String sql = "SELECT 1 FROM follows WHERE follower_username = ? AND followee_username = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, followerUsername);
            stmt.setString(2, followeeUsername);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            log.error("Failed to check follow {} -> {}", followerUsername, followeeUsername, e);
            throw new DataAccessException("Failed to check follow status", e);
        }
    }

    @Override
    public List<String> getFollowers(String username) {
        return queryUsernames(
                "SELECT follower_username FROM follows WHERE followee_username = ? ORDER BY created_at DESC",
                "follower_username", username);
    }

    @Override
    public List<String> getFollowing(String username) {
        return queryUsernames(
                "SELECT followee_username FROM follows WHERE follower_username = ? ORDER BY created_at DESC",
                "followee_username", username);
    }

    private List<String> queryUsernames(String sql, String column, String username) {
        List<String> list = new ArrayList<>();

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(rs.getString(column));
                }
            }
        } catch (SQLException e) {
            log.error("Failed to load follow list for {}", username, e);
            throw new DataAccessException("Failed to load follow list for " + username, e);
        }
        return list;
    }
}
