package ui.schedule;

import domain.AbstractSchedule;
import facade.ScheduleFacade;
import facade.SessionFacade;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class ScheduleController {

    @FXML private GridPane calendarGrid;
    @FXML private Label monthTitle;
    private final ScheduleFacade scheduleFacade = ScheduleFacade.getInstance();
    private final SessionFacade sessionFacade = SessionFacade.getInstance();
    private LocalDate datePivot;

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
        System.out.println("Ouvrir formulaire d'ajout");
        try {
            Parent root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("/pages/schedule/CreateSchedulePage.fxml")));
            Stage stage = new Stage();
            stage.setTitle("New Event");
            stage.setScene(new Scene(root));
            stage.showAndWait();
            drawCalendar();
        } catch (RuntimeException | IOException ex) {
            throw new RuntimeException(ex);
        }
    }

    private void drawCalendar() {
        List<AbstractSchedule> schedules = scheduleFacade.getAllSchedules(sessionFacade.getCurrentUser().getUsername());
        calendarGrid.getChildren().clear();
        String nomMois = datePivot.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
        monthTitle.setText(nomMois.substring(0, 1).toUpperCase() + nomMois.substring(1) + " " + datePivot.getYear());

        String[] days = {"MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN"};
        for (int i = 0; i < days.length; i++) {
            Label head = new Label(days[i]);
            head.setMinWidth(120);
            head.setAlignment(Pos.CENTER);
            head.setStyle("-fx-font-weight: bold; -fx-padding: 5; -fx-background-color: #f4f4f4;");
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
            cell.setStyle("-fx-border-color: #dfe6e9; -fx-background-color: white;");

            Label lblDay = new Label(String.valueOf(day));
            lblDay.setStyle("-fx-padding: 5; -fx-text-fill: #636e72;");
            cell.getChildren().add(lblDay);

            LocalDate currentCellDate = LocalDate.of(datePivot.getYear(), datePivot.getMonth(), day);
            for (AbstractSchedule schedule : schedules) {
                LocalDate start = schedule.getStartTime().atStartOfDay().toLocalDate();
                LocalDate end = schedule.getEndTime().atStartOfDay().toLocalDate();
                if ((currentCellDate.isAfter(start) || currentCellDate.isEqual(start)) &&
                        (currentCellDate.isBefore(end) || currentCellDate.isEqual(end))) {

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
        eventContainer.setStyle("-fx-background-color: #3498db; -fx-background-radius: 3; -fx-padding: 2 5 2 5;");

        Label label = new Label(schedule.getScheduleName());
        label.setStyle("-fx-text-fill: white; -fx-font-size: 11px;");
        label.setMaxWidth(80);

        Button modifyButton = new Button("✎");
        modifyButton.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-padding: 0; -fx-font-size: 12px; -fx-cursor: hand;");
        modifyButton.setVisible(false);
        modifyButton.setOnAction(e -> {
            System.out.println("Modifier " + schedule.getScheduleName());
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/pages/schedule/ModifySchedulePage.fxml"));
                Parent root = loader.load();

                ModifyScheduleController controller = loader.getController();

                controller.setEventData(schedule);

                Stage stage = new Stage();
                stage.setScene(new Scene(root));
                stage.setTitle("Modifier l'événement");
                stage.showAndWait();
                drawCalendar();

            } catch (IOException err) {
                err.printStackTrace();
            }

        });


        Button btnDelete = new Button("×");
        btnDelete.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-padding: 0; -fx-font-size: 14px; -fx-cursor: hand;");

        btnDelete.setVisible(false);
        eventContainer.setOnMouseEntered(e -> {
            btnDelete.setVisible(true);
            modifyButton.setVisible(true);}
        );
        eventContainer.setOnMouseExited(e -> {
            btnDelete.setVisible(false);
            modifyButton.setVisible(false);
        });

        btnDelete.setOnAction(e -> {
            System.out.println("Supprimer " + schedule.getScheduleName() + " de la base de données");
            scheduleFacade.deleteSchedule(schedule.getID());
            drawCalendar(); // Rafraîchir
        });

        eventContainer.getChildren().addAll(label, new Region(), modifyButton, btnDelete);
        HBox.setHgrow(eventContainer.getChildren().get(1), Priority.ALWAYS);

        return eventContainer;
    }
}