package services;

import domain.Conversation;
import domain.Message;
import persistance.dao.conversation.ConversationDAO;
import persistance.dao.message.MessageDAO;
import persistance.dao.user.UserDAO;

import java.util.List;

public class ChatService {

    private final ConversationDAO conversationDAO;
    private final MessageDAO messageDAO;
    private final UserDAO userDAO;

    public ChatService(ConversationDAO conversationDAO, MessageDAO messageDAO, UserDAO userDAO) {
        this.conversationDAO = conversationDAO;
        this.messageDAO = messageDAO;
        this.userDAO = userDAO;
    }

    public List<Conversation> getConversations(String username) {
        return conversationDAO.findByUsername(username);
    }

    public List<Message> getMessages(int conversationId) {
        return messageDAO.findByConversationId(conversationId);
    }

    public List<Message> getMessagesAfter(int conversationId, int lastMessageId) {
        return messageDAO.findByConversationIdAfter(conversationId, lastMessageId);
    }

    public void sendMessage(int conversationId, String senderUsername, String text) {
        messageDAO.save(new Message(conversationId, senderUsername, text));
    }

    public Conversation startConversation(String currentUsername, String targetUsername) {
        if (targetUsername == null || targetUsername.isBlank()) {
            throw new IllegalArgumentException("Enter a username");
        }
        String target = targetUsername.trim();
        if (currentUsername.equals(target)) {
            throw new IllegalArgumentException("You cannot chat with yourself");
        }
        if (userDAO.getByUsername(target) == null) {
            throw new IllegalArgumentException("User '" + target + "' does not exist");
        }
        return conversationDAO.createConversation(currentUsername, target);
    }
}
