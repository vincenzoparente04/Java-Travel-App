package sealytravel;

import domain.AbstractUser;
import javafx.application.Application;
import persistance.dao.UserDAO;
import persistance.factory.AbstractFactory;
import ui.LoginFrame;

public class Main {
    public static void main(String[] args) {



        /*
        AbstractFactory f = AbstractFactory.getInstance();
        UserDAO userDAO = f.getUserDAO();

        AbstractUser newUser = new AbstractUser("Alessandra", "password");
        userDAO.add(newUser);
        System.out.println("Utilisateur inséré : " + newUser.getUsername());

         */


        Application.launch(LoginFrame.class, args);
    }
}
