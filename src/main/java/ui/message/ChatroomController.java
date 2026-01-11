package ui.message;

import domain.Conversation;
import facade.ChatFacade;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;


public class ChatroomController {
    @FXML private Label titleLabel;
    @FXML private ListView messageListView;
    @FXML private TextField messageField;

    private ChatFacade chatFacade = new ChatFacade();
    private Conversation conversation;

    public void initConversation(Conversation conversation) {
        this.conversation = conversation;
        loadMessages();
    }

    private void loadMessages() {
        messageListView.getItems().setAll(
                chatFacade.getMessages(conversation.getConversationId())
        );
    }

    public void onSend(ActionEvent actionEvent) {
        String text = messageField.getText();
        if (text.isEmpty()) return;

        chatFacade.sendMessage(conversation.getConversationId(), text);
        loadMessages();
        messageField.clear();
    }
}
