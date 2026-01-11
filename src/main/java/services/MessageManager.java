package services;

import domain.Message;
import persistance.dao.message.MessageDAO;
import persistance.factory.PostgresFactory;

import java.util.List;

public class MessageManager {
    private final MessageDAO messageDAO;

    public MessageManager() {
        this.messageDAO = PostgresFactory.getInstance().getMessageDAO();
    }

    public List<Message> getMessages(int conversationId) {
        return messageDAO.findByConversationId(conversationId);
    }

    public void sendMessage(Message message) {
        messageDAO.save(message);
    }
}
