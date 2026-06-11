package ui.schedule;

import domain.AbstractSchedule;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import sealytravel.Session;
import services.ScheduleService;
import ui.Navigator;
import ui.Navigator.View;
import ui.util.Alerts;
import ui.util.Async;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

public class ScheduleController {

    @FXML private GridPane calendarGrid;
    @FXML private Label monthTitle;

    private final Session session;
    private final ScheduleService scheduleService;
    private final Navigator navigator;

    private LocalDate datePivot;

    public ScheduleController(Session session, ScheduleService scheduleService, Navigator navigator) {
        this.session = session;
        this.scheduleService = scheduleService;
        this.navigator = navigator;
    }

    @FXML
    public void initialize() {
        datePivot = LocalDate.now();
        drawCalendar();
    }

    @FXML
    private void handlePreviousMonth() {
        datePivot = datePivot.minusMonths(1);
        drawCalendar();
    }

    @FXML
    private void handleNextMonth() {
        datePivot = datePivot.plusMonths(1);
        drawCalendar();
    }

    @FXML
    private void handleNewEvent() {
        navigator.openModal(View.SCHEDULE_CREATE, "New Event", (CreateScheduleController c) -> {
        });
        drawCalendar();
    }

    private void drawCalendar() {
        String username = session.getUsername();
        Async.run(() -> scheduleService.getAllSchedules(username), this::renderCalendar);
    }

    private void renderCalendar(List<AbstractSchedule> schedules) {
        calendarGrid.getChildren().clear();
        String monthName = datePivot.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
        monthTitle.setText(monthName.substring(0, 1).toUpperCase() + monthName.substring(1) + " " + datePivot.getYear());

        String[] days = {"MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN"};
        for (int i = 0; i < days.length; i++) {
            Label head = new Label(days[i]);
            head.setMinWidth(120);
            head.setMaxWidth(Double.MAX_VALUE);
            head.setAlignment(Pos.CENTER);
            head.getStyleClass().add("calendar-head");
            calendarGrid.add(head, i, 0);
        }

        YearMonth ym = YearMonth.from(datePivot);
        int dayOffset = ym.atDay(1).getDayOfWeek().getValue() - 1;
        int daysInMonth = ym.lengthOfMonth();

        int row = 1;
        for (int day = 1; day <= daysInMonth; day++) {
            int col = (day + dayOffset - 1) % 7;

            VBox cell = new VBox(5);
            cell.setPrefSize(120, 100);
            cell.getStyleClass().add("calendar-cell");

            Label lblDay = new Label(String.valueOf(day));
            lblDay.getStyleClass().add("calendar-day-label");
            cell.getChildren().add(lblDay);

            LocalDate currentCellDate = LocalDate.of(datePivot.getYear(), datePivot.getMonth(), day);
            for (AbstractSchedule schedule : schedules) {
                LocalDate start = schedule.getStartTime();
                LocalDate end = schedule.getEndTime();
                if (!currentCellDate.isBefore(start) && !currentCellDate.isAfter(end)) {
                    cell.getChildren().add(createEventButton(schedule));
                }
            }

            calendarGrid.add(cell, col, row);
            if (col == 6) row++;
        }
    }

    private HBox createEventButton(AbstractSchedule schedule) {
        HBox eventContainer = new HBox();
        eventContainer.setSpacing(5);
        eventContainer.setAlignment(Pos.CENTER_LEFT);
        eventContainer.getStyleClass().add("calendar-event");

        Label label = new Label(schedule.getScheduleName());
        label.setMaxWidth(80);

        Button modifyButton = new Button("✎");
        modifyButton.getStyleClass().add("calendar-event-action");
        modifyButton.setVisible(false);
        modifyButton.setOnAction(e -> {
            navigator.openModal(View.SCHEDULE_MODIFY, "Edit Event",
                    (ModifyScheduleController c) -> c.setEventData(schedule));
            drawCalendar();
        });

        Button btnDelete = new Button("×");
        btnDelete.getStyleClass().add("calendar-event-action");
        btnDelete.setVisible(false);

        eventContainer.setOnMouseEntered(e -> {
            btnDelete.setVisible(true);
            modifyButton.setVisible(true);
        });
        eventContainer.setOnMouseExited(e -> {
            btnDelete.setVisible(false);
            modifyButton.setVisible(false);
        });

        btnDelete.setOnAction(e -> {
            if (!Alerts.confirm("Delete event", "Delete \"" + schedule.getScheduleName() + "\"?")) {
                return;
            }
            int id = schedule.getID();
            Async.run(() -> {
                scheduleService.deleteSchedule(id);
                return null;
            }, ignored -> drawCalendar());
        });

        eventContainer.getChildren().addAll(label, new Region(), modifyButton, btnDelete);
        HBox.setHgrow(eventContainer.getChildren().get(1), Priority.ALWAYS);

        return eventContainer;
    }
}
