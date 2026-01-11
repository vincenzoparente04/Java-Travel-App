package domain;

import java.time.LocalDateTime;

public class Conversation {
    private int conversationId;
    private String otherUserName;
    private String lastMessage;
    private LocalDateTime createdAt;

    public Conversation(int conversationId, String otherUserName,
                        String lastMessage, LocalDateTime createdAt) {
        this.conversationId = conversationId;
        this.otherUserName = otherUserName;
        this.lastMessage = lastMessage;
        this.createdAt = createdAt;
    }

    public int getConversationId() { return conversationId; }
    public String getOtherUserName() { return otherUserName; }
    public String getLastMessage() { return lastMessage; }
    public LocalDateTime getCreatedAt() { return createdAt; }


    @Override
    public String toString() {
        return otherUserName + "  (" + lastMessage + ")";
    }
}
