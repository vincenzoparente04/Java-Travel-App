package ui.expenses;

import domain.Expense;
import domain.ExpenseCategory;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import sealytravel.Session;
import services.ExpenseService;
import ui.Navigator;
import ui.Navigator.View;
import ui.util.Alerts;
import ui.util.Async;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ExpensesController {

    @FXML private Label monthTitle;
    @FXML private ProgressBar budgetBar;
    @FXML private Label budgetLabel;
    @FXML private HBox categoryTotals;
    @FXML private TableView<Expense> expensesTable;
    @FXML private TableColumn<Expense, LocalDate> dateCol;
    @FXML private TableColumn<Expense, String> titleCol;
    @FXML private TableColumn<Expense, ExpenseCategory> categoryCol;
    @FXML private TableColumn<Expense, BigDecimal> amountCol;
    @FXML private Label totalLabel;

    private final Session session;
    private final ExpenseService expenseService;
    private final Navigator navigator;

    private YearMonth month = YearMonth.now();

    private record MonthData(List<Expense> expenses, Map<ExpenseCategory, BigDecimal> totals,
                             BigDecimal budget) {
    }

    public ExpensesController(Session session, ExpenseService expenseService, Navigator navigator) {
        this.session = session;
        this.expenseService = expenseService;
        this.navigator = navigator;
    }

    @FXML
    public void initialize() {
        dateCol.setCellValueFactory(new PropertyValueFactory<>("date"));
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        categoryCol.setCellValueFactory(new PropertyValueFactory<>("category"));
        amountCol.setCellValueFactory(new PropertyValueFactory<>("amount"));

        refresh();
    }

    @FXML
    private void handlePreviousMonth() {
        month = month.minusMonths(1);
        refresh();
    }

    @FXML
    private void handleNextMonth() {
        month = month.plusMonths(1);
        refresh();
    }

    @FXML
    private void handleAddExpense() {
        YearMonth current = month;
        ExpenseDialogController dialog = navigator.openModal(View.EXPENSE_DIALOG, "New Expense",
                (ExpenseDialogController c) -> c.initForCreate(current));
        if (dialog.isSaved()) {
            refresh();
        }
    }

    @FXML
    private void handleEditExpense() {
        Expense selected = expensesTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        ExpenseDialogController dialog = navigator.openModal(View.EXPENSE_DIALOG, "Edit Expense",
                (ExpenseDialogController c) -> c.initForEdit(selected));
        if (dialog.isSaved()) {
            refresh();
        }
    }

    @FXML
    private void handleDeleteExpense() {
        Expense selected = expensesTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        if (!Alerts.confirm("Delete expense", "Delete \"" + selected.getTitle() + "\"?")) {
            return;
        }
        String username = session.getUsername();
        Async.run(() -> {
            expenseService.delete(selected.getId(), username);
            return null;
        }, ignored -> refresh());
    }

    @FXML
    private void handleSetBudget() {
        BigDecimal current = null;
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Monthly budget");
        dialog.setHeaderText("Set your monthly travel budget (€)");
        dialog.setContentText("Amount:");

        dialog.showAndWait().ifPresent(value -> {
            BigDecimal limit;
            try {
                limit = new BigDecimal(value.trim().replace(',', '.'));
            } catch (Exception e) {
                Alerts.error("Invalid amount");
                return;
            }
            String username = session.getUsername();
            Async.run(() -> expenseService.setBudget(username, limit), error -> {
                if (error != null) {
                    Alerts.error(error);
                } else {
                    refresh();
                }
            });
        });
    }

    private void refresh() {
        monthTitle.setText(formatMonth(month));

        String username = session.getUsername();
        YearMonth current = month;
        Async.run(() -> new MonthData(
                expenseService.getMonth(username, current),
                expenseService.getTotalsByCategory(username, current),
                expenseService.getBudget(username)
        ), this::render);
    }

    private void render(MonthData data) {
        expensesTable.setItems(FXCollections.observableArrayList(data.expenses()));

        BigDecimal total = data.totals().values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        totalLabel.setText("Total: € " + total.setScale(2));

        categoryTotals.getChildren().clear();
        for (var entry : data.totals().entrySet()) {
            Label chip = new Label(entry.getKey().getDisplayName() + "  € " + entry.getValue().setScale(2));
            chip.getStyleClass().add("category-chip");
            categoryTotals.getChildren().add(chip);
        }

        budgetBar.getStyleClass().remove("over");
        if (data.budget() == null || data.budget().signum() == 0) {
            budgetBar.setProgress(0);
            budgetLabel.setText("No budget set");
            return;
        }
        double ratio = total.doubleValue() / data.budget().doubleValue();
        budgetBar.setProgress(Math.min(ratio, 1.0));
        budgetLabel.setText(String.format("€ %s of € %s (%.0f%%)",
                total.setScale(2), data.budget().setScale(2), ratio * 100));
        if (ratio > 1.0) {
            budgetBar.getStyleClass().add("over");
            budgetLabel.setText(budgetLabel.getText() + " — over budget!");
        }
    }

    private static String formatMonth(YearMonth month) {
        String name = month.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
        return name + " " + month.getYear();
    }
}
