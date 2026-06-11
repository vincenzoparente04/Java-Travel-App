package services;

import domain.Expense;
import domain.ExpenseCategory;
import persistance.dao.expense.ExpenseDAO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

public class ExpenseService {

    private final ExpenseDAO expenseDAO;

    public ExpenseService(ExpenseDAO expenseDAO) {
        this.expenseDAO = expenseDAO;
    }

    /**
     * @return null on success, otherwise a user-facing error message.
     */
    public String save(Expense expense) {
        if (expense.getTitle() == null || expense.getTitle().isBlank()) {
            return "Title cannot be empty";
        }
        if (expense.getAmount() == null || expense.getAmount().signum() < 0) {
            return "Amount must be zero or positive";
        }
        if (expense.getDate() == null) {
            return "Date is required";
        }
        if (expense.getId() > 0) {
            expenseDAO.update(expense);
        } else {
            expenseDAO.add(expense);
        }
        return null;
    }

    public void delete(long id, String username) {
        expenseDAO.delete(id, username);
    }

    public List<Expense> getMonth(String username, YearMonth month) {
        return expenseDAO.findByUserAndMonth(username, month);
    }

    public Map<ExpenseCategory, BigDecimal> getTotalsByCategory(String username, YearMonth month) {
        return expenseDAO.totalsByCategory(username, month);
    }

    public BigDecimal getMonthTotal(String username, YearMonth month) {
        return expenseDAO.totalsByCategory(username, month).values().stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getBudget(String username) {
        return expenseDAO.getBudget(username);
    }

    /**
     * @return null on success, otherwise a user-facing error message.
     */
    public String setBudget(String username, BigDecimal monthlyLimit) {
        if (monthlyLimit == null || monthlyLimit.signum() < 0) {
            return "Budget must be zero or positive";
        }
        expenseDAO.setBudget(username, monthlyLimit);
        return null;
    }

    public Expense newExpense(String username, String title, ExpenseCategory category,
                              BigDecimal amount, LocalDate date) {
        return new Expense(0, username, title, category, amount, date);
    }
}
