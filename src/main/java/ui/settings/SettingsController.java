package ui.settings;

import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import sealytravel.Session;
import services.UserService;
import ui.util.Async;
import ui.util.ThemeManager;

public class SettingsController {

    @FXML private CheckBox darkModeCheck;
    @FXML private PasswordField currentPasswordField;
    @FXML private PasswordField newPasswordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Label passwordStatusLabel;

    private final Session session;
    private final UserService userService;

    public SettingsController(Session session, UserService userService) {
        this.session = session;
        this.userService = userService;
    }

    @FXML
    public void initialize() {
        darkModeCheck.setSelected(ThemeManager.isDark());
    }

    @FXML
    private void handleThemeToggle() {
        ThemeManager.setDark(darkModeCheck.isSelected());
    }

    @FXML
    private void handleChangePassword() {
        String current = currentPasswordField.getText();
        String newPassword = newPasswordField.getText();
        String confirm = confirmPasswordField.getText();

        if (newPassword == null || !newPassword.equals(confirm)) {
            passwordStatusLabel.setText("New passwords do not match");
            return;
        }

        String username = session.getUsername();
        Async.run(() -> userService.changePassword(username, current, newPassword), error -> {
            if (error != null) {
                passwordStatusLabel.setText(error);
                return;
            }
            currentPasswordField.clear();
            newPasswordField.clear();
            confirmPasswordField.clear();
            passwordStatusLabel.setText("Password changed ✓");
        });
    }
}
