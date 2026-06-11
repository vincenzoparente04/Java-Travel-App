package ui.diary;

import domain.AbstractDiary;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.stage.Stage;
import sealytravel.Session;
import services.DiaryService;
import ui.util.Alerts;

import java.time.LocalDate;

public class DiaryModifyController {

    @FXML private Label diaryTitleLabel;
    @FXML private TextArea diaryContentArea;

    private final Session session;
    private final DiaryService diaryService;

    private AbstractDiary currentDiary;

    public DiaryModifyController(Session session, DiaryService diaryService) {
        this.session = session;
        this.diaryService = diaryService;
    }

    public void setDiary(AbstractDiary diary) {
        if (diary == null) return;
        this.currentDiary = diary;
        diaryTitleLabel.setText(diary.getDiaryTitle());
        diaryContentArea.setText(diary.getDiaryContent());
    }

    @FXML
    private void handleSave() {
        if (diaryContentArea.getText().isEmpty()) {
            Alerts.error("Diary content cannot be empty.");
            return;
        }

        diaryService.updateDiary(new AbstractDiary(currentDiary.getId(),
                currentDiary.getDiaryTitle(),
                diaryContentArea.getText(),
                currentDiary.getInitialDate(),
                LocalDate.now(),
                session.getUsername())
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
