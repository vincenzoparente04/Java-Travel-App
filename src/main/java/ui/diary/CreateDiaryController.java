package ui.diary;

import domain.AbstractDiary;
import facade.DiaryFacade;
import facade.ScheduleFacade;
import facade.SessionFacade;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.Date;

public class CreateDiaryController {
    @FXML private TextField titleField;
    @FXML private TextArea descField;

    DiaryFacade diaryFacade = DiaryFacade.getInstance();
    SessionFacade sessionFacade = SessionFacade.getInstance();

    private boolean isCreated = false;

    @FXML
    private void handleSave() {
        if (titleField.getText().trim().isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Validation Error");
            alert.setHeaderText(null);
            alert.setContentText("Please give your diary a title.");
            alert.showAndWait();
            return;
        }
        AbstractDiary diary = new AbstractDiary(getTitle(), getDescription(), LocalDate.now(), LocalDate.now(),sessionFacade.getCurrentUser().getUsername());
        diaryFacade.addDiary(diary);
        System.out.println(diary.getLastModifiedDate());
        this.isCreated = true;
        close();
    }

    @FXML private void handleCancel() { close(); }

    public boolean isCreated() { return isCreated; }
    public String getTitle() { return titleField.getText(); }
    public String getDescription() { return descField.getText(); }

    private void close() {
        ((Stage) titleField.getScene().getWindow()).close();
    }
}