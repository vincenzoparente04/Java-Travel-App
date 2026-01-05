package ui.diary;

import domain.AbstractDiary;
import javafx.fxml.FXML;
import javafx.stage.Stage;
import javafx.scene.control.Label;


public class DiaryReadController {
    @FXML
    private Label diaryTitleLabel;
    @FXML private Label diaryContentLabel;
    @FXML private Label diaryDescLabel;

    private Runnable onCloseCallback; // callback to notify parent

    public void setDiary(AbstractDiary diary) {
        diaryTitleLabel.setText(diary.getDiaryTitle());
        diaryContentLabel.setText(diary.getDiaryContent());
        diaryDescLabel.setText("Created: " + diary.getInitialDate());
    }

    @FXML
    private void handleClose() {
        Stage stage = (Stage) diaryTitleLabel.getScene().getWindow();
        stage.close();
    }
}
