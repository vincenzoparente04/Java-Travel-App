package ui;

import domain.AbstractUser;
import facade.SessionFacade;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class ProfileController {

    @FXML private Label usernameLabel;
    @FXML private Label roleLabel;
    @FXML private Label emailLabel;
    @FXML private Label countryLabel;

    @FXML
    public void initialize() {
        AbstractUser user = SessionFacade.getInstance().getCurrentUser();

        if (user != null) {
            usernameLabel.setText(user.getUsername());
            roleLabel.setText(user.getRole().name());
            emailLabel.setText(user.getEmail());
            countryLabel.setText(user.getCountry());

        }
    }
}