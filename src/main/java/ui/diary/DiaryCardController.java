package ui.diary;

import domain.AbstractDiary;
import javafx.fxml.FXML;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.control.Label;

public class DiaryCardController {
    @FXML private StackPane cardRoot;
    @FXML private HBox actionOverlay;
    @FXML private Label diaryTitleLabel, diaryDateLabel;

    public void initialize() {
        cardRoot.setOnMouseEntered(e -> actionOverlay.setVisible(true));
        cardRoot.setOnMouseExited(e -> actionOverlay.setVisible(false));
    }

    public void setData(AbstractDiary diary) {
        diaryTitleLabel.setText(diary.getDiaryTitle());
        diaryDateLabel.setText(diary.getLastModifiedDate().toString());
    }

    @FXML private void openDiary() { /* Logique pour ouvrir la frame de lecture */ }
    @FXML private void handleEdit() { /* Logique modification */ }
    @FXML private void handleDelete() { /* Logique suppression */ }
}