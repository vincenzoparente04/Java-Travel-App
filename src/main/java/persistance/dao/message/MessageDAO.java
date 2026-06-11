package persistance.dao.message;

import domain.Message;

import java.util.List;

public interface MessageDAO {
    List<Message> findByConversationId(int conversationId);

    /** Messages of the conversation with messageId greater than the given one (cheap polling). */
    List<Message> findByConversationIdAfter(int conversationId, int lastMessageId);

    void save(Message message);
}
