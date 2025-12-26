package sealytravel;

import domain.AbstractUser;
import javafx.application.Application;
import persistance.dao.UserDAO;
import persistance.factory.AbstractFactory;
import ui.LoginFrame;

public class Main {
    public static void main(String[] args) {
        Application.launch(LoginFrame.class, args);
    }
}
