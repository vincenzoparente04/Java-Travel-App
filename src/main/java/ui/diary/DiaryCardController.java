package ui.diary;

import domain.AbstractDiary;
import facade.DiaryFacade;
import facade.SessionFacade;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.io.IOException;

public class DiaryCardController {
    @FXML private StackPane cardRoot;
    @FXML private HBox actionOverlay;
    @FXML private Label diaryTitleLabel, diaryDateLabel;
    private AbstractDiary diary;
    private DiaryPageController parentController;
    private final DiaryFacade diaryFacade = DiaryFacade.getInstance();
    private final SessionFacade sessionFacade = SessionFacade.getInstance();

    public void initialize() {
        cardRoot.setOnMouseEntered(e -> actionOverlay.setVisible(true));
        cardRoot.setOnMouseExited(e -> actionOverlay.setVisible(false));
    }

    public void setParentController(DiaryPageController parent) {
        this.parentController = parent;
    }

    public void setData(AbstractDiary diary) {
        diaryTitleLabel.setText(diary.getDiaryTitle());
        diaryDateLabel.setText(diary.getLastModifiedDate().toString());
        this.diary = diary;
    }

    @FXML
    private void openDiary() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/pages/diary/DiaryReadPage.fxml"));
            Parent root = loader.load();

            DiaryReadController controller = loader.getController();
            controller.setDiary(diary);

            Stage stage = new Stage();
            stage.setWidth(600);
            stage.setHeight(800);
            stage.setTitle("Diary");
            stage.setScene(new Scene(root));
            stage.showAndWait();
            parentController.drawDiaries();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    @FXML private void handleEdit() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/pages/diary/DiaryModifyPage.fxml"));
            Parent root = loader.load();

            DiaryModifyController controller = loader.getController();
            controller.setDiary(diary);

            Stage stage = new Stage();
            stage.setTitle("Diary");
            stage.setScene(new Scene(root));
            stage.showAndWait();
            parentController.drawDiaries();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML private void handleDelete() {
        diaryFacade.deleteDiary(diary.getId(), sessionFacade.getCurrentUser().getUsername());
        parentController.drawDiaries();
    }
}