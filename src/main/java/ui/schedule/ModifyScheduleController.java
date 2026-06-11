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

public class ModifyScheduleController {

    @FXML private Label formTitle;
    @FXML private TextField titleField;
    @FXML private TextArea descriptionField;
    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;

    private final Session session;
    private final ScheduleService scheduleService;

    private int currentEventId = -1;

    public ModifyScheduleController(Session session, ScheduleService scheduleService) {
        this.session = session;
        this.scheduleService = scheduleService;
    }

    public void setEventData(AbstractSchedule schedule) {
        this.currentEventId = schedule.getID();
        this.formTitle.setText("Modify Event");
        this.titleField.setText(schedule.getScheduleName());
        this.descriptionField.setText(schedule.getScheduleDescription());
        this.startDatePicker.setValue(schedule.getStartTime());
        this.endDatePicker.setValue(schedule.getEndTime());
    }

    @FXML
    private void handleSave() {
        if (!validateInput()) {
            return;
        }
        scheduleService.updateSchedule(new AbstractSchedule(this.currentEventId,
                titleField.getText(),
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
