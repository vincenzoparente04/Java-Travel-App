package ui;

import domain.User;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import sealytravel.Session;
import services.UserService;
import ui.util.Async;

public class ProfileController {

    @FXML private Label usernameLabel;
    @FXML private Label roleLabel;
    @FXML private TextField emailField;
    @FXML private TextField countryField;
    @FXML private Label statusLabel;

    private final Session session;
    private final UserService userService;

    public ProfileController(Session session, UserService userService) {
        this.session = session;
        this.userService = userService;
    }

    @FXML
    public void initialize() {
        User user = session.getCurrentUser();
        if (user != null) {
            usernameLabel.setText(user.getUsername());
            roleLabel.setText(user.getRole().name());
            emailField.setText(user.getEmail());
            countryField.setText(user.getCountry());
        }
    }

    @FXML
    private void handleSave() {
        User user = session.getCurrentUser();
        if (user == null) return;

        String email = emailField.getText();
        String country = countryField.getText();

        Async.run(() -> userService.updateProfile(user.getUsername(), email, country), error -> {
            if (error != null) {
                statusLabel.setText(error);
                return;
            }
            user.setEmail(email.trim());
            user.setCountry(country.trim());
            statusLabel.setText("Profile updated ✓");
        });
    }
}
