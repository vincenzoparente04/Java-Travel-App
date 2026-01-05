package ui;

import facade.SessionFacade;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import domain.UserRole;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;


public class RegisterController {

    @FXML private TextField userNameField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField comfirmPasswordField;
    @FXML private Label display;

    @FXML private RadioButton isUser;
    @FXML private RadioButton isProvider;


    private final SessionFacade sessionFacade = SessionFacade.getInstance();

    @FXML
    protected void handleRegisterSubmit(ActionEvent event) {
        String newUsername = userNameField.getText();
        String newPassword = passwordField.getText();
        String confirm = comfirmPasswordField.getText();

        if (display != null) display.setVisible(true);

        if (confirm == null || !confirm.equals(newPassword)) {
            if (display != null) display.setText("Passwords do not match");
            return;
        }

        UserRole role;

        if (isUser.isSelected()) {
            role = UserRole.CUSTOMER;
        } else if (isProvider.isSelected()) {
            role = UserRole.PROVIDER;
        } else {
            if (display != null) display.setText("Please select a user type");
            return;
        }

        boolean ok = sessionFacade.register(newUsername, newPassword, role);

        if (ok) {
            if (display != null) display.setText("Registered! You can login now.");
            Stage stage = (Stage) userNameField.getScene().getWindow();
            stage.close();
        } else {
            if (display != null) display.setText("Register failed (username taken?)");
        }
    }
}
