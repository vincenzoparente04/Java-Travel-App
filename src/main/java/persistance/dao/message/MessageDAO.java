package persistance.dao.message;

import domain.Message;

import java.util.List;

public interface MessageDAO {
    List<Message> findByConversationId(int conversationId);

    void save(Message message);
}
