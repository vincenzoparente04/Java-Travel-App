package ui.diary;

import domain.AbstractDiary;
import facade.DiaryFacade;
import facade.SessionFacade;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.stage.Stage;

import java.time.LocalDate;

public class DiaryModifyController {

    @FXML private Label diaryTitleLabel;
    @FXML private TextArea diaryContentArea;

    private AbstractDiary currentDiary;

    private final DiaryFacade diaryFacade = DiaryFacade.getInstance();
    private final SessionFacade sessionFacade = SessionFacade.getInstance();

    public void setDiary(AbstractDiary diary) {
        if (diary == null) return;
        this.currentDiary = diary;
        diaryTitleLabel.setText(diary.getDiaryTitle());
        diaryContentArea.setText(diary.getDiaryContent());
    }


    @FXML
    private void handleSave() {
        if (diaryContentArea.getText().isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText("Diary content cannot be empty.");
            alert.show();
            return;
        }

        diaryFacade.updateDiary(new AbstractDiary(currentDiary.getId(),
                currentDiary.getDiaryTitle(),
                diaryContentArea.getText(),
                currentDiary.getInitialDate(),
                LocalDate.now(),
                sessionFacade.getCurrentUser().getUsername())
        );
        closeWindow();
    }

    @FXML
    private void handleCancel() {
        closeWindow();
    }

    private void closeWindow() {
        Stage stage = (Stage) diaryTitleLabel.getScene().getWindow();
        stage.close();
    }
}
