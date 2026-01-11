package services;

import domain.Conversation;
import persistance.dao.conversation.ConversationDAO;
import persistance.factory.PostgresFactory;

import java.util.List;

public class ConversationManager {
    private final ConversationDAO conversationDAO;

    public ConversationManager() {
        this.conversationDAO = PostgresFactory.getInstance().getConversationDAO();
    }

    public List<Conversation> getConversationList(String username) {
        return conversationDAO.findByUsername(username);
    }

    public Conversation startConversation(String currentUser, String targetUser) {
        return conversationDAO.createConversation(currentUser, targetUser);
    }
}
