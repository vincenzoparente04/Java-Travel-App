package persistance.dao.follow;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FollowDAOPostgres implements FollowDAO {

    private final Connection connection;

    public FollowDAOPostgres(Connection connection) {
        this.connection = connection;
    }

    @Override
    public boolean follow(String followerUsername, String followeeUsername) {
        try {
            PreparedStatement stmt = connection.prepareStatement(
                    "INSERT INTO follows (follower_username, followee_username) VALUES (?, ?) " +
                            "ON CONFLICT DO NOTHING"
            );
            stmt.setString(1, followerUsername);
            stmt.setString(2, followeeUsername);
            int rows = stmt.executeUpdate();
            return rows > 0; // check
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean unfollow(String followerUsername, String followeeUsername) {
        try {
            PreparedStatement stmt = connection.prepareStatement(
                    "DELETE FROM follows WHERE follower_username = ? AND followee_username = ?"
            );
            stmt.setString(1, followerUsername);
            stmt.setString(2, followeeUsername);
            int rows = stmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean isFollowing(String followerUsername, String followeeUsername) {
        try {
            PreparedStatement stmt = connection.prepareStatement(
                    "SELECT 1 FROM follows WHERE follower_username = ? AND followee_username = ?"
            );
            stmt.setString(1, followerUsername);
            stmt.setString(2, followeeUsername);
            ResultSet rs = stmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public List<String> getFollowers(String username) {
        List<String> list = new ArrayList<>();
        try {
            PreparedStatement stmt = connection.prepareStatement(
                    "SELECT follower_username FROM follows WHERE followee_username = ? ORDER BY created_at DESC"
            );
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(rs.getString("follower_username"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public List<String> getFollowing(String username) {
        List<String> list = new ArrayList<>();
        try {
            PreparedStatement stmt = connection.prepareStatement(
                    "SELECT followee_username FROM follows WHERE follower_username = ? ORDER BY created_at DESC"
            );
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(rs.getString("followee_username"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
