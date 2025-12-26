package ui.schedule;

import domain.AbstractSchedule;
import facade.ScheduleFacade;
import facade.SessionFacade;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class CreateScheduleController {

    @FXML private Label formTitle;
    @FXML private TextField titleField;
    @FXML private TextArea descriptionField;
    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;
    ScheduleFacade scheduleFacade = ScheduleFacade.getInstance();
    SessionFacade sessionFacade = SessionFacade.getInstance();

    private int currentEventId = -1;
    private boolean isSaveClicked = false;

    @FXML
    private void handleSave() {
        if (validateInput()) {
            isSaveClicked = true;
            scheduleFacade.addSchedule(new AbstractSchedule(titleField.getText(),
                    startDatePicker.getValue(),
                    endDatePicker.getValue(),
                    descriptionField.getText(),
                    sessionFacade.getCurrentUser().getUsername()));
            closeWindow();
        }
    }

    @FXML
    private void handleCancel() {
        closeWindow();
    }

    private boolean validateInput() {
        if (titleField.getText().isEmpty() || startDatePicker.getValue() == null || endDatePicker.getValue() == null || startDatePicker.getValue().isAfter(endDatePicker.getValue())) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText("All inputs must be filled correctly.");
            alert.show();
            return false;
        }
        return true;
    }

    private void closeWindow() {
        Stage stage = (Stage) titleField.getScene().getWindow();
        stage.close();
    }

    public boolean isSaveClicked() { return isSaveClicked; }
    public String getTitle() { return titleField.getText(); }
    public String getDescription() { return descriptionField.getText(); }
    public LocalDate getStartDate() { return startDatePicker.getValue(); }
    public LocalDate getEndDate() { return endDatePicker.getValue(); }
}