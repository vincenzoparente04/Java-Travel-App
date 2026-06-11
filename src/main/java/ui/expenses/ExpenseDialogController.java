package ui.expenses;

import domain.Expense;
import domain.ExpenseCategory;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import sealytravel.Session;
import services.ExpenseService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

public class ExpenseDialogController {

    @FXML private Label formTitle;
    @FXML private TextField titleField;
    @FXML private ComboBox<ExpenseCategory> categoryBox;
    @FXML private TextField amountField;
    @FXML private DatePicker datePicker;
    @FXML private Label errorLabel;

    private final Session session;
    private final ExpenseService expenseService;

    private Expense editing;
    private boolean saved = false;

    public ExpenseDialogController(Session session, ExpenseService expenseService) {
        this.session = session;
        this.expenseService = expenseService;
    }

    @FXML
    public void initialize() {
        categoryBox.setItems(FXCollections.observableArrayList(ExpenseCategory.values()));
        categoryBox.getSelectionModel().select(ExpenseCategory.OTHER);
    }

    public void initForCreate(YearMonth month) {
        formTitle.setText("New Expense");
        LocalDate today = LocalDate.now();
        datePicker.setValue(YearMonth.from(today).equals(month) ? today : month.atDay(1));
    }

    public void initForEdit(Expense expense) {
        this.editing = expense;
        formTitle.setText("Edit Expense");
        titleField.setText(expense.getTitle());
        categoryBox.getSelectionModel().select(expense.getCategory());
        amountField.setText(expense.getAmount().toPlainString());
        datePicker.setValue(expense.getDate());
    }

    public boolean isSaved() {
        return saved;
    }

    @FXML
    private void handleSave() {
        BigDecimal amount;
        try {
            amount = new BigDecimal(amountField.getText().trim().replace(',', '.'));
        } catch (Exception e) {
            showError("Invalid amount");
            return;
        }

        long id = editing != null ? editing.getId() : 0;
        Expense expense = new Expense(id, session.getUsername(), titleField.getText(),
                categoryBox.getValue(), amount, datePicker.getValue());

        String error = expenseService.save(expense);
        if (error != null) {
            showError(error);
            return;
        }
        saved = true;
        close();
    }

    @FXML
    private void handleCancel() {
        close();
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
    }

    private void close() {
        ((Stage) titleField.getScene().getWindow()).close();
    }
}
