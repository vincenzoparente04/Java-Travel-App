package domain;

import java.time.LocalDateTime;

public class Message {
    private final int messageId;
    private final int conversationId;
    private final String senderId;
    private final String content;
    private final LocalDateTime createdAt;

    /** Full row as loaded from the database. */
    public Message(int messageId, int conversationId, String senderId, String content, LocalDateTime createdAt) {
        this.messageId = messageId;
        this.conversationId = conversationId;
        this.senderId = senderId;
        this.content = content;
        this.createdAt = createdAt;
    }

    /** New outgoing message; id and timestamp are assigned by the database. */
    public Message(int conversationId, String senderId, String content) {
        this(0, conversationId, senderId, content, null);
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
