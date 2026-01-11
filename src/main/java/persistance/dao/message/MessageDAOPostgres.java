package persistance.dao.message;

import domain.Message;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MessageDAOPostgres implements MessageDAO{
    private final Connection connection;

    public MessageDAOPostgres(Connection connection) {
        this.connection = connection;
    }

    @Override
    public List<Message> findByConversationId(int conversationId) {
        List<Message> list = new ArrayList<>();

        String sql = """
            SELECT senderId, content
            FROM messages
            WHERE conversationId = ?
            ORDER BY createdAt
        """;

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, conversationId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                list.add(new Message(
                        rs.getString("senderId"),
                        rs.getString("content")
                ));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }

    @Override
    public void save(Message message) {
        String sql = """
            INSERT INTO messages(conversationId, senderId, content)
            VALUES (?, ?, ?)
        """;

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, message.getConversationId());
            stmt.setString(2, message.getSenderId());
            stmt.setString(3, message.getContent());
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to save message", e);
        }
    }
}
