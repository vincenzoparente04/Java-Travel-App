package ui;

import facade.SessionFacade;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.StackPane;

import java.io.IOException;

public class HomePageController {

    @FXML private StackPane contentPane;

    private final SessionFacade session = SessionFacade.getInstance();

    @FXML
    public void initialize() {
        try {
            loadCenter("/pages/StorePage.fxml");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void openStore(ActionEvent event) {
        try {
            loadCenter("/pages/StorePage.fxml");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void openCart(ActionEvent event) {
        try {
            loadCenter("/pages/CartPage.fxml");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void openBookings(ActionEvent event) {
        try {
            loadCenter("/pages/BookingPage.fxml");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void logout(ActionEvent event) {
        try {
            session.logout();
            Parent root = FXMLLoader.load(getClass().getResource("/pages/LoginPage.fxml"));
            contentPane.getScene().setRoot(root);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadCenter(String fxmlPath) throws IOException {
        Parent page = FXMLLoader.load(getClass().getResource(fxmlPath));
        contentPane.getChildren().setAll(page);
    }
    @FXML
    private void showCalendarPage(ActionEvent event) {
        try {
            loadCenter("/pages/schedule/SchedulePage.fxml");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void openMessages(ActionEvent actionEvent) {
        try {
            loadCenter("/pages/ConversationListPage.fxml");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
