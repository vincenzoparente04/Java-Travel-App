package ui;



//NOT USED
//NOT USED
//NOT USED
//NOT USED

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.BorderPane;
import java.io.IOException;

public class MainPageController {

    @FXML private BorderPane mainPane; // L'ID défini dans le FXML

    @FXML
    private void showCalendarPage() {
        loadPage("/pages/schedule/SchedulePage.fxml");
    }
    @FXML
    private void showDiaryPage() {
        loadPage("/pages/diary/DiaryPage.fxml");
    }

    private void loadPage(String fxmlPath) {
        try {
            // Charger le fichier FXML de la page
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();

            // Remplacer le contenu central par la nouvelle page
            mainPane.setCenter(root);

        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Erreur lors du chargement de la page : " + fxmlPath);
        }
    }
}