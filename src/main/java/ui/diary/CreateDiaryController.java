package ui.diary;

import domain.AbstractDiary;
import javafx.fxml.FXML;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import sealytravel.Session;
import services.DiaryService;
import ui.util.Alerts;

import java.time.LocalDate;

public class CreateDiaryController {

    @FXML private TextField titleField;
    @FXML private TextArea descField;

    private final Session session;
    private final DiaryService diaryService;

    private boolean isCreated = false;

    public CreateDiaryController(Session session, DiaryService diaryService) {
        this.session = session;
        this.diaryService = diaryService;
    }

    @FXML
    private void handleSave() {
        if (titleField.getText().trim().isEmpty()) {
            Alerts.error("Please give your diary a title.");
            return;
        }
        AbstractDiary diary = new AbstractDiary(titleField.getText(), descField.getText(),
                LocalDate.now(), LocalDate.now(), session.getUsername());
        diaryService.addDiary(diary);
        this.isCreated = true;
        close();
    }

    @FXML
    private void handleCancel() {
        close();
    }

    public boolean isCreated() {
        return isCreated;
    }

    private void close() {
        ((Stage) titleField.getScene().getWindow()).close();
    }
}
