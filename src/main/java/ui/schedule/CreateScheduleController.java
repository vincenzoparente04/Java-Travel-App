package ui.schedule;

import domain.AbstractSchedule;
import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import sealytravel.Session;
import services.ScheduleService;
import ui.util.Alerts;

public class CreateScheduleController {

    @FXML private Label formTitle;
    @FXML private TextField titleField;
    @FXML private TextArea descriptionField;
    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;

    private final Session session;
    private final ScheduleService scheduleService;

    public CreateScheduleController(Session session, ScheduleService scheduleService) {
        this.session = session;
        this.scheduleService = scheduleService;
    }

    @FXML
    private void handleSave() {
        if (!validateInput()) {
            return;
        }
        scheduleService.addSchedule(new AbstractSchedule(titleField.getText(),
                startDatePicker.getValue(),
                endDatePicker.getValue(),
                descriptionField.getText(),
                session.getUsername()));
        closeWindow();
    }

    @FXML
    private void handleCancel() {
        closeWindow();
    }

    private boolean validateInput() {
        if (titleField.getText().isEmpty() || startDatePicker.getValue() == null
                || endDatePicker.getValue() == null
                || startDatePicker.getValue().isAfter(endDatePicker.getValue())) {
            Alerts.error("All inputs must be filled correctly.");
            return false;
        }
        return true;
    }

    private void closeWindow() {
        Stage stage = (Stage) titleField.getScene().getWindow();
        stage.close();
    }
}
