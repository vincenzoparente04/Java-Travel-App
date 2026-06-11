package persistance.dao.conversation;

import domain.Conversation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import persistance.DataAccessException;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ConversationDAOPostgres implements ConversationDAO {

    private static final Logger log = LoggerFactory.getLogger(ConversationDAOPostgres.class);

    private final DataSource dataSource;

    public ConversationDAOPostgres(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public List<Conversation> findByUsername(String username) {
        List<Conversation> list = new ArrayList<>();

        String sql = """
            SELECT
              c.conversationId,
              CASE
                WHEN c.user1Id = ? THEN c.user2Id
                ELSE c.user1Id
              END AS chatPartner,
              m.content AS lastMessage,
              m.createdAt AS lastTime
            FROM conversations c
            LEFT JOIN LATERAL (
                SELECT content, createdAt
                FROM messages
                WHERE conversationId = c.conversationId
                ORDER BY createdAt DESC
                LIMIT 1
            ) m ON true
            WHERE ? IN (c.user1Id, c.user2Id)
            ORDER BY m.createdAt DESC NULLS LAST
        """;

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setString(2, username);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Timestamp ts = rs.getTimestamp("lastTime");
                    LocalDateTime lastTime = (ts != null) ? ts.toLocalDateTime() : null;

                    list.add(new Conversation(
                            rs.getInt("conversationId"),
                            rs.getString("chatPartner"),
                            rs.getString("lastMessage"),
                            lastTime
                    ));
                }
            }
        } catch (SQLException e) {
            log.error("Failed to load conversations for {}", username, e);
            throw new DataAccessException("Failed to load conversations for " + username, e);
        }
        return list;
    }

    @Override
    public Conversation createConversation(String currentUser, String otherUser) {
        String sql = """
            INSERT INTO conversations (user1Id, user2Id)
            VALUES (LEAST(?, ?), GREATEST(?, ?))
            RETURNING conversationId, createdAt
        """;

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, currentUser);
            stmt.setString(2, otherUser);
            stmt.setString(3, currentUser);
            stmt.setString(4, otherUser);

            try (ResultSet rs = stmt.executeQuery()) {
                rs.next();
                return new Conversation(
                        rs.getInt("conversationId"),
                        otherUser,
                        null,
                        rs.getTimestamp("createdAt").toLocalDateTime()
                );
            }
        } catch (SQLException e) {
            log.error("Failed to create conversation {} <-> {}", currentUser, otherUser, e);
            throw new DataAccessException("Failed to create conversation with " + otherUser, e);
        }
    }
}
