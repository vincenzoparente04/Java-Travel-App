package ui.conversation;

import domain.Conversation;
import facade.ChatFacade;
import facade.SessionFacade;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ListView;
import javafx.scene.control.TextInputDialog;
import javafx.stage.Modality;
import javafx.stage.Stage;
import ui.message.ChatroomController;

import java.io.IOException;

public class ConversationListController {
    @FXML private ListView<Conversation> conversationListView;

    private ChatFacade chatFacade = new ChatFacade();

    @FXML
    public void initialize() {
        refreshList();

        conversationListView.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                openChatRoom(conversationListView.getSelectionModel().getSelectedItem());
            }
        });
    }

    private void refreshList() {
        conversationListView.getItems().setAll(
                chatFacade.getConversationList(SessionFacade.getInstance().getCurrentUser().getUsername())
        );
    }

    public void onNewChat(ActionEvent actionEvent) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("New Chat");
        dialog.setHeaderText("Start a new chat");
        dialog.setContentText("Enter username:");

        dialog.showAndWait().ifPresent(otherUser -> {
            try {
                chatFacade.startConversation(otherUser);
                refreshList();

            } catch (IllegalArgumentException e) {
                showError(e.getMessage());
            }
        });
    }

    private void openChatRoom(Conversation conversation) {

        Conversation selected = conversationListView.getSelectionModel().getSelectedItem();

        if (selected == null) return;

        try{
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/pages/ChatroomPage.fxml"));
            Parent root = loader.load();

            ChatroomController controller = loader.getController();
            controller.initConversation(selected);

            Stage stage = new Stage();
            stage.setTitle(selected + " Chatroom");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));

            stage.showAndWait();
            refreshList();
        }  catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
