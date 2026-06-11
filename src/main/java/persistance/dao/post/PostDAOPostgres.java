package persistance.dao.post;

import domain.Post;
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

public class PostDAOPostgres implements PostDAO {

    private static final Logger log = LoggerFactory.getLogger(PostDAOPostgres.class);

    private final DataSource dataSource;

    public PostDAOPostgres(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void create(String author, String content) {
        String sql = "INSERT INTO posts (author, content) VALUES (?, ?)";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, author);
            stmt.setString(2, content);
            stmt.executeUpdate();
        } catch (SQLException e) {
            log.error("Failed to create post for {}", author, e);
            throw new DataAccessException("Failed to create post", e);
        }
    }

    @Override
    public void deleteOwn(long postId, String author) {
        String sql = "DELETE FROM posts WHERE id = ? AND author = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, postId);
            stmt.setString(2, author);
            stmt.executeUpdate();
        } catch (SQLException e) {
            log.error("Failed to delete post {}", postId, e);
            throw new DataAccessException("Failed to delete post " + postId, e);
        }
    }

    @Override
    public void like(long postId, String username) {
        String sql = "INSERT INTO post_likes (post_id, username) VALUES (?, ?) ON CONFLICT DO NOTHING";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, postId);
            stmt.setString(2, username);
            stmt.executeUpdate();
        } catch (SQLException e) {
            log.error("Failed to like post {} as {}", postId, username, e);
            throw new DataAccessException("Failed to like post", e);
        }
    }

    @Override
    public void unlike(long postId, String username) {
        String sql = "DELETE FROM post_likes WHERE post_id = ? AND username = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, postId);
            stmt.setString(2, username);
            stmt.executeUpdate();
        } catch (SQLException e) {
            log.error("Failed to unlike post {} as {}", postId, username, e);
            throw new DataAccessException("Failed to unlike post", e);
        }
    }

    @Override
    public List<Post> feed(String username, int limit, int offset) {
        List<Post> list = new ArrayList<>();
        String sql = """
            SELECT p.id, p.author, p.content, p.created_at,
                   (SELECT COUNT(*) FROM post_likes pl WHERE pl.post_id = p.id) AS like_count,
                   EXISTS (SELECT 1 FROM post_likes pl WHERE pl.post_id = p.id AND pl.username = ?) AS liked_by_me
            FROM posts p
            WHERE p.author = ?
               OR p.author IN (SELECT followee_username FROM follows WHERE follower_username = ?)
            ORDER BY p.created_at DESC, p.id DESC
            LIMIT ? OFFSET ?
        """;

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setString(2, username);
            stmt.setString(3, username);
            stmt.setInt(4, limit);
            stmt.setInt(5, offset);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new Post(
                            rs.getLong("id"),
                            rs.getString("author"),
                            rs.getString("content"),
                            rs.getTimestamp("created_at").toLocalDateTime(),
                            rs.getInt("like_count"),
                            rs.getBoolean("liked_by_me")
                    ));
                }
            }
        } catch (SQLException e) {
            log.error("Failed to load feed for {}", username, e);
            throw new DataAccessException("Failed to load feed", e);
        }
        return list;
    }
}
