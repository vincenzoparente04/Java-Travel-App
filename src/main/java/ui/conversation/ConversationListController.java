package ui.conversation;

import domain.Conversation;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import sealytravel.Session;
import services.ChatService;
import ui.Navigator;
import ui.Navigator.View;
import ui.message.ChatroomController;
import ui.util.Alerts;
import ui.util.Async;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ConversationListController {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("d MMM");

    @FXML private ListView<Conversation> conversationListView;

    private final Session session;
    private final ChatService chatService;
    private final Navigator navigator;

    public ConversationListController(Session session, ChatService chatService, Navigator navigator) {
        this.session = session;
        this.chatService = chatService;
        this.navigator = navigator;
    }

    @FXML
    public void initialize() {
        conversationListView.setCellFactory(lv -> new ConversationCell());
        refreshList();

        conversationListView.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                openChatRoom();
            }
        });
    }

    private void refreshList() {
        String username = session.getUsername();
        Async.run(() -> chatService.getConversations(username),
                conversations -> conversationListView.getItems().setAll(conversations));
    }

    public void onNewChat(ActionEvent actionEvent) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("New Chat");
        dialog.setHeaderText("Start a new chat");
        dialog.setContentText("Enter username:");

        dialog.showAndWait().ifPresent(otherUser ->
                Async.run(() -> chatService.startConversation(session.getUsername(), otherUser),
                        conversation -> refreshList(),
                        error -> Alerts.error(error.getMessage())));
    }

    private void openChatRoom() {
        Conversation selected = conversationListView.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        navigator.openModal(View.CHATROOM, selected.getOtherUserName() + " — Chatroom",
                (ChatroomController c) -> c.initConversation(selected));
        refreshList();
    }

    private static class ConversationCell extends ListCell<Conversation> {
        @Override
        protected void updateItem(Conversation conversation, boolean empty) {
            super.updateItem(conversation, empty);
            setText(null);
            if (empty || conversation == null) {
                setGraphic(null);
                return;
            }

            String other = conversation.getOtherUserName() != null ? conversation.getOtherUserName() : "?";

            Circle circle = new Circle(18);
            circle.getStyleClass().add("avatar-circle");
            Label initial = new Label(other.substring(0, 1).toUpperCase());
            initial.getStyleClass().add("avatar-letter");
            StackPane avatar = new StackPane(circle, initial);

            Label name = new Label(other);
            name.getStyleClass().add("card-title");
            Label preview = new Label(conversation.getLastMessage() != null
                    ? conversation.getLastMessage() : "No messages yet");
            preview.getStyleClass().add("muted");
            preview.setMaxWidth(320);
            VBox texts = new VBox(2, name, preview);

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            Label time = new Label(formatTime(conversation.getCreatedAt()));
            time.getStyleClass().add("chat-timestamp");

            HBox row = new HBox(12, avatar, texts, spacer, time);
            row.setAlignment(Pos.CENTER_LEFT);
            setGraphic(row);
        }

        private static String formatTime(LocalDateTime time) {
            if (time == null) return "";
            boolean today = time.toLocalDate().equals(LocalDate.now());
            return time.format(today ? TIME_FORMAT : DATE_FORMAT);
        }
    }
}
