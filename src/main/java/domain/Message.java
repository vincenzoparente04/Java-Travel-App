package domain;

import java.time.LocalDateTime;

public class Message {
    private int messageId;
    private int conversationId;
    private String senderId;
    private String content;
    private LocalDateTime createdAt;

    public Message(int messageId, int conversationId, String senderId, String content) {
        this.messageId = messageId;
        this.conversationId = conversationId;
        this.senderId = senderId;
        this.content = content;
        this.createdAt = LocalDateTime.now();
    }

    public Message(int conversationId, String senderId, String content) {
        this.conversationId = conversationId;
        this.senderId = senderId;
        this.content = content;
        this.createdAt = LocalDateTime.now();
    }

    public Message(String senderId, String content) {
        this.senderId = senderId;
        this.content = content;
        this.createdAt = LocalDateTime.now();
    }

    public int getMessageId() { return messageId; }
    public int getConversationId() { return conversationId; }
    public String getSenderId() { return senderId; }
    public String getContent() { return content; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    @Override
    public String toString() {
        return senderId + ": " + content;
    }
}
