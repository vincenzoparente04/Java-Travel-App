package ui;

import facade.SessionFacade;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import javafx.scene.control.Button;
import javafx.scene.control.MenuItem;
import domain.AbstractUser;

public class HomePageController {

    @FXML private StackPane contentPane;
    @FXML private Button cartButton;
    @FXML private Button bookingButton;

    @FXML private MenuItem menuCart;
    @FXML private MenuItem menuBookings;
    @FXML private MenuItem menuCalendar;
    @FXML private MenuItem diaries;
    @FXML private MenuItem expenses;
    @FXML private MenuItem social;


    private final SessionFacade session = SessionFacade.getInstance();



    @FXML
    public void initialize() {

        AbstractUser user = session.getCurrentUser();

        if (user != null && user.isProvider()) {

            // Sidebar buttons
            //cartButton.setVisible(false);
            //cartButton.setManaged(false);

            //bookingButton.setVisible(false);
            //bookingButton.setManaged(false);

            // Menu items
            menuCart.setVisible(false);
            menuBookings.setVisible(false);
            menuCalendar.setVisible(false);
            diaries.setVisible(false);
            expenses.setVisible(false);
            social.setVisible(false);
        }

        try {
            loadCenter("/pages/schedule/SchedulePage.fxml");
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
    private void openProfile() {
        try {
            loadCenter("/pages/ProfilePage.fxml");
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

    @FXML
    private void showDiaryPage(ActionEvent event) {
        try {
            loadCenter("/pages/diary/DiaryPage.fxml");
        }
        catch (IOException e) {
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

    @FXML
    private void openFollowers (ActionEvent event) {
        try {
            loadCenter("/pages/FollowersPage.fxml");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
