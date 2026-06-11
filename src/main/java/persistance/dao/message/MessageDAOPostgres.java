package persistance.dao.message;

import domain.Message;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import persistance.DataAccessException;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class MessageDAOPostgres implements MessageDAO {

    private static final Logger log = LoggerFactory.getLogger(MessageDAOPostgres.class);

    private final DataSource dataSource;

    public MessageDAOPostgres(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    private static Message mapRow(ResultSet rs) throws SQLException {
        Timestamp ts = rs.getTimestamp("createdAt");
        return new Message(
                rs.getInt("messageId"),
                rs.getInt("conversationId"),
                rs.getString("senderId"),
                rs.getString("content"),
                ts != null ? ts.toLocalDateTime() : null
        );
    }

    @Override
    public List<Message> findByConversationId(int conversationId) {
        return query("""
            SELECT messageId, conversationId, senderId, content, createdAt
            FROM messages
            WHERE conversationId = ?
            ORDER BY messageId
        """, conversationId, null);
    }

    @Override
    public List<Message> findByConversationIdAfter(int conversationId, int lastMessageId) {
        return query("""
            SELECT messageId, conversationId, senderId, content, createdAt
            FROM messages
            WHERE conversationId = ? AND messageId > ?
            ORDER BY messageId
        """, conversationId, lastMessageId);
    }

    private List<Message> query(String sql, int conversationId, Integer lastMessageId) {
        List<Message> list = new ArrayList<>();

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, conversationId);
            if (lastMessageId != null) {
                stmt.setInt(2, lastMessageId);
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            log.error("Failed to load messages of conversation {}", conversationId, e);
            throw new DataAccessException("Failed to load messages", e);
        }
        return list;
    }

    @Override
    public void save(Message message) {
        String sql = "INSERT INTO messages(conversationId, senderId, content) VALUES (?, ?, ?)";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, message.getConversationId());
            stmt.setString(2, message.getSenderId());
            stmt.setString(3, message.getContent());
            stmt.executeUpdate();
        } catch (SQLException e) {
            log.error("Failed to save message in conversation {}", message.getConversationId(), e);
            throw new DataAccessException("Failed to save message", e);
        }
    }
}
