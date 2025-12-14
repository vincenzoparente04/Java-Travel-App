package ui;

//import facade.SessionFacade;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import facade.SessionFacade;

import java.util.Objects;

public class LoginController {

    private SessionFacade sessionFacade = new SessionFacade();
    @FXML private TextField userNameField;
    @FXML private PasswordField passwordField;
    @FXML private RadioButton isUser;
    @FXML private RadioButton isProvider;
    @FXML private Label display;



    //private SessionFacade loginFacade = new SessionFacade();

    @FXML
    protected void handleSubmitButtonAction(ActionEvent event) {
        String username = userNameField.getText();
        String password = passwordField.getText();
        boolean provider = isProvider.isSelected();

        boolean ok = sessionFacade.login(username, password, provider);

        display.setVisible(true);
        if (ok) {
            display.setText("Login Success!");
        } else {
            display.setText("Login Failed!");
        }
    }


    @FXML protected void handleRegisterButtonAction(ActionEvent event) throws Exception{
        display.setVisible(true);
        display.setText("Pressed Register!");

        Parent root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("RegisterPage.fxml")));
        Stage stage = new Stage();
        stage.setTitle("Register");
        stage.setScene(new Scene(root));
        stage.show();
    }
}
