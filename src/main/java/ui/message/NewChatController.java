package ui.message;

import domain.Conversation;
import facade.ChatFacade;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class NewChatController {
    @FXML private TextField usernameField;

    private ChatFacade chatFacade = new ChatFacade();

    private Conversation createdConversation;

    @FXML
    private void onConfirm() {
        String targetUsername = usernameField.getText().trim();

        if (targetUsername.isEmpty()) {
            return;
        }

        createdConversation = chatFacade.startConversation(targetUsername);

        close();
    }

    @FXML
    private void onCancel() {
        close();
    }

    private void close() {
        Stage stage = (Stage) usernameField.getScene().getWindow();
        stage.close();
    }

    public Conversation getCreatedConversation() {
        return createdConversation;
    }
}
