package facade;

import domain.Conversation;
import domain.Message;
import services.ConversationManager;
import services.MessageManager;

import java.util.List;

public class ChatFacade {
    private static ChatFacade instance;
    private final ConversationManager conversationManager;
    private final MessageManager messageManager;
    private final SessionFacade session;

    public ChatFacade() {
        this.conversationManager = new ConversationManager();
        this.messageManager = new MessageManager();
        this.session = SessionFacade.getInstance();
    }

    public static ChatFacade getInstance() {
        if (instance == null) {
            instance = new ChatFacade();
        }
        return instance;
    }

    public List<Conversation> getConversationList(String username) {
        return conversationManager.getConversationList(username);
    }

    public List<Message> getMessages(int conversationId) {
        return messageManager.getMessages(conversationId);
    }

    public void sendMessage(int conversationId, String text) {
        Message newMessage = new Message(conversationId, session.getCurrentUser().getUsername(), text);
        messageManager.sendMessage(newMessage);
    }

    public Conversation startConversation(String targetUsername) {
        if (session.getCurrentUser().equals(targetUsername)) {
            throw new IllegalArgumentException("You cannot chat with yourself");
        }

        return conversationManager.startConversation(session.getCurrentUser().getUsername(), targetUsername);
    }
}
