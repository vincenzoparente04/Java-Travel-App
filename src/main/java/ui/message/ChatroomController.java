package ui.message;

import domain.Conversation;
import domain.Message;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import sealytravel.Session;
import services.ChatService;
import ui.util.Async;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ChatroomController {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("d MMM HH:mm");
    private static final Duration POLL_INTERVAL = Duration.seconds(3);

    @FXML private Label titleLabel;
    @FXML private ListView<Message> messageListView;
    @FXML private TextField messageField;

    private final Session session;
    private final ChatService chatService;

    private Conversation conversation;
    private int lastMessageId = 0;
    private Timeline poller;

    public ChatroomController(Session session, ChatService chatService) {
        this.session = session;
        this.chatService = chatService;
    }

    @FXML
    public void initialize() {
        messageListView.setCellFactory(lv -> new MessageCell());
    }

    public void initConversation(Conversation conversation) {
        this.conversation = conversation;
        titleLabel.setText(conversation.getOtherUserName());

        int conversationId = conversation.getConversationId();
        Async.run(() -> chatService.getMessages(conversationId), messages -> {
            messageListView.getItems().setAll(messages);
            updateLastIdAndScroll(messages);
            startPolling();
        });

        // Stop polling as soon as the chat window closes.
        messageListView.sceneProperty().addListener((obs, oldScene, scene) -> {
            if (scene != null) {
                scene.windowProperty().addListener((o, oldWindow, window) -> {
                    if (window != null) {
                        window.setOnHidden(e -> stopPolling());
                    }
                });
            }
        });
    }

    private void startPolling() {
        stopPolling();
        poller = new Timeline(new KeyFrame(POLL_INTERVAL, e -> fetchNewMessages()));
        poller.setCycleCount(Timeline.INDEFINITE);
        poller.play();
    }

    private void stopPolling() {
        if (poller != null) {
            poller.stop();
            poller = null;
        }
    }

    private void fetchNewMessages() {
        int conversationId = conversation.getConversationId();
        int afterId = lastMessageId;
        Async.run(() -> chatService.getMessagesAfter(conversationId, afterId), newMessages -> {
            if (!newMessages.isEmpty()) {
                messageListView.getItems().addAll(newMessages);
                updateLastIdAndScroll(newMessages);
            }
        });
    }

    private void updateLastIdAndScroll(List<Message> messages) {
        for (Message m : messages) {
            if (m.getMessageId() > lastMessageId) {
                lastMessageId = m.getMessageId();
            }
        }
        if (!messageListView.getItems().isEmpty()) {
            messageListView.scrollTo(messageListView.getItems().size() - 1);
        }
    }

    public void onSend(ActionEvent actionEvent) {
        String text = messageField.getText();
        if (text == null || text.isBlank()) return;

        int conversationId = conversation.getConversationId();
        String sender = session.getUsername();
        messageField.clear();
        Async.run(() -> {
            chatService.sendMessage(conversationId, sender, text);
            return null;
        }, ignored -> fetchNewMessages());
    }

    private class MessageCell extends ListCell<Message> {
        @Override
        protected void updateItem(Message message, boolean empty) {
            super.updateItem(message, empty);
            setText(null);
            if (empty || message == null) {
                setGraphic(null);
                return;
            }

            boolean mine = message.getSenderId() != null
                    && message.getSenderId().equals(session.getUsername());

            Label content = new Label(message.getContent());
            content.setWrapText(true);
            content.setMaxWidth(360);

            Label time = new Label(formatTimestamp(message.getCreatedAt()));
            time.getStyleClass().add("chat-timestamp");

            VBox bubble = new VBox(2, content, time);
            bubble.getStyleClass().add(mine ? "chat-bubble-mine" : "chat-bubble-theirs");
            bubble.setMaxWidth(380);
            bubble.setAlignment(mine ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);

            HBox row = new HBox(bubble);
            row.setAlignment(mine ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
            setGraphic(row);
        }
    }

    private static String formatTimestamp(LocalDateTime createdAt) {
        if (createdAt == null) return "";
        boolean today = createdAt.toLocalDate().equals(LocalDate.now());
        return createdAt.format(today ? TIME_FORMAT : DATE_TIME_FORMAT);
    }
}
