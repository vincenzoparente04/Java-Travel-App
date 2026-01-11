package persistance.dao.conversation;

import domain.Conversation;

import java.util.List;

public interface ConversationDAO {
    List<Conversation> findByUsername(String username);

    Conversation createConversation(String user1, String user2);
}
