package ui.diary;

import domain.AbstractDiary;
import facade.DiaryFacade;
import facade.SessionFacade;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.FlowPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import persistance.dao.diary.DiaryDAO;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class DiaryPageController implements Initializable {
    @FXML
    private FlowPane diariesContainer;
    DiaryFacade diaryFacade = DiaryFacade.getInstance();
    SessionFacade sessionFacade = SessionFacade.getInstance();

    @FXML
    private void handleNewDiary() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/pages/diary/CreateDiaryPage.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("New Diary");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));

            // On affiche et on attend la fermeture
            stage.showAndWait();

            CreateDiaryController controller = loader.getController();
            if (controller.isCreated()) {
                // Optionnel : enregistrement en DB si pas fait dans le DiaryFormController
                // diaryDAO.save(new Diary(controller.getTitle(), controller.getDescription()));

                drawDiaries(); // On recharge toutes les "cases" de journaux
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void drawDiaries() {
        diariesContainer.getChildren().clear();
        List<AbstractDiary> list = diaryFacade.getAllDiaries(sessionFacade.getCurrentUser().getUsername());

        for (AbstractDiary d : list) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/pages/diary/DiaryCard.fxml"));
                Parent card = loader.load();

                DiaryCardController controller = loader.getController();
                controller.setParentController(this);
                controller.setData(d);

                diariesContainer.getChildren().add(card);
            } catch (IOException e) { e.printStackTrace(); }
        }


    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        drawDiaries();
    }
}
