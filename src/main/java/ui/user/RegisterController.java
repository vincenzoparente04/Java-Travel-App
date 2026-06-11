package ui.user;

import domain.UserRole;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import services.UserService;
import ui.util.Async;

public class RegisterController {

    @FXML private TextField userNameField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField comfirmPasswordField;
    @FXML private Label display;
    @FXML private TextField emailField;
    @FXML private TextField countryField;

    @FXML private RadioButton isUser;
    @FXML private RadioButton isProvider;

    private final UserService userService;

    public RegisterController(UserService userService) {
        this.userService = userService;
    }

    @FXML
    protected void handleRegisterSubmit(ActionEvent event) {
        String newUsername = userNameField.getText();
        String newPassword = passwordField.getText();
        String confirm = comfirmPasswordField.getText();
        String email = emailField.getText();
        String country = countryField.getText();

        display.setVisible(true);

        if (confirm == null || !confirm.equals(newPassword)) {
            display.setText("Passwords do not match");
            return;
        }

        if (email == null || email.isBlank() || country == null || country.isBlank()) {
            display.setText("Please fill in all required fields");
            return;
        }

        UserRole role;
        if (isUser.isSelected()) {
            role = UserRole.CUSTOMER;
        } else if (isProvider.isSelected()) {
            role = UserRole.PROVIDER;
        } else {
            display.setText("Please select a user type");
            return;
        }

        Async.run(() -> userService.register(newUsername, newPassword, role, email, country), ok -> {
            if (ok) {
                Stage stage = (Stage) userNameField.getScene().getWindow();
                stage.close();
            } else {
                display.setText("Register failed (username taken?)");
            }
        });
    }
}
