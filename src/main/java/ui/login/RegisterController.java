package ui.login;

import facade.SessionFacade;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class RegisterController {

    @FXML private TextField userNameField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField comfirmPasswordField;
    @FXML private Label display;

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

        boolean ok = sessionFacade.register(newUsername, newPassword);

        if (ok) {
            if (display != null) display.setText("Registered! You can login now.");
            Stage stage = (Stage) userNameField.getScene().getWindow();
            stage.close();
        } else {
            if (display != null) display.setText("Register failed (username taken?)");
        }
    }
}
