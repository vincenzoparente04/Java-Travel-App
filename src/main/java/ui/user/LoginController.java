package ui.user;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import sealytravel.Session;
import services.UserService;
import ui.Navigator;
import ui.Navigator.View;
import ui.util.Async;

public class LoginController {

    @FXML private TextField userNameField;
    @FXML private PasswordField passwordField;
    @FXML private Label display;

    private final UserService userService;
    private final Session session;
    private final Navigator navigator;

    public LoginController(UserService userService, Session session, Navigator navigator) {
        this.userService = userService;
        this.session = session;
        this.navigator = navigator;
    }

    @FXML
    protected void handleSubmitButtonAction(ActionEvent event) {
        String username = userNameField.getText();
        String password = passwordField.getText();

        Async.run(() -> userService.login(username, password), user -> {
            if (user != null) {
                session.setCurrentUser(user);
                navigator.switchToHome();
            } else {
                display.setVisible(true);
                display.setText("Login Failed");
            }
        });
    }

    @FXML
    protected void handleRegisterButtonAction(ActionEvent event) {
        navigator.openModal(View.REGISTER, "Register", (RegisterController c) -> {
        });
    }
}
