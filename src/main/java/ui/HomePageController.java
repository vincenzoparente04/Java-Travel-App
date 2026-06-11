package ui;

import domain.User;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.StackPane;
import sealytravel.Session;
import services.CartService;
import ui.Navigator.View;

public class HomePageController {

    @FXML private StackPane contentPane;

    @FXML private ToggleButton navCalendar;
    @FXML private ToggleButton navDiary;
    @FXML private ToggleButton navExpenses;
    @FXML private ToggleButton navStore;
    @FXML private ToggleButton navCart;
    @FXML private ToggleButton navBookings;
    @FXML private ToggleButton navSocial;
    @FXML private ToggleButton navMessages;
    @FXML private ToggleButton navProfile;
    @FXML private ToggleButton navSettings;

    private final Session session;
    private final CartService cartService;
    private final Navigator navigator;

    public HomePageController(Session session, CartService cartService, Navigator navigator) {
        this.session = session;
        this.cartService = cartService;
        this.navigator = navigator;
    }

    @FXML
    public void initialize() {
        navigator.setContentHost(contentPane);

        User user = session.getCurrentUser();
        if (user != null && user.isProvider()) {
            // Providers only sell: hide the customer-facing sections.
            hide(navCalendar, navDiary, navExpenses, navCart, navBookings, navSocial);
            navStore.setSelected(true);
            navigator.showInContent(View.STORE);
        } else {
            navCalendar.setSelected(true);
            navigator.showInContent(View.SCHEDULE);
        }
    }

    private void hide(ToggleButton... buttons) {
        for (ToggleButton b : buttons) {
            b.setVisible(false);
            b.setManaged(false);
        }
    }

    @FXML
    private void openStore(ActionEvent event) {
        navStore.setSelected(true);
        navigator.showInContent(View.STORE);
    }

    @FXML
    private void openCart(ActionEvent event) {
        navCart.setSelected(true);
        navigator.showInContent(View.CART);
    }

    @FXML
    private void openBookings(ActionEvent event) {
        navBookings.setSelected(true);
        navigator.showInContent(View.BOOKINGS);
    }

    @FXML
    private void openProfile() {
        navProfile.setSelected(true);
        navigator.showInContent(View.PROFILE);
    }

    @FXML
    private void openExpenses(ActionEvent event) {
        navExpenses.setSelected(true);
        navigator.showInContent(View.EXPENSES);
    }

    @FXML
    private void openSettings(ActionEvent event) {
        navSettings.setSelected(true);
        navigator.showInContent(View.SETTINGS);
    }

    @FXML
    private void logout(ActionEvent event) {
        session.clear();
        cartService.clearCart();
        navigator.switchToLogin();
    }

    @FXML
    private void showCalendarPage(ActionEvent event) {
        navCalendar.setSelected(true);
        navigator.showInContent(View.SCHEDULE);
    }

    @FXML
    private void showDiaryPage(ActionEvent event) {
        navDiary.setSelected(true);
        navigator.showInContent(View.DIARY);
    }

    public void openMessages(ActionEvent actionEvent) {
        navMessages.setSelected(true);
        navigator.showInContent(View.CONVERSATIONS);
    }

    @FXML
    private void openFollowers(ActionEvent event) {
        navSocial.setSelected(true);
        navigator.showInContent(View.SOCIAL);
    }
}
