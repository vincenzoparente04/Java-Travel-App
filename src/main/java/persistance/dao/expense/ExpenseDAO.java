package persistance.dao.expense;

import domain.Expense;
import domain.ExpenseCategory;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

public interface ExpenseDAO {
    void add(Expense expense);
    void update(Expense expense);
    void delete(long id, String username);

    List<Expense> findByUserAndMonth(String username, YearMonth month);
    Map<ExpenseCategory, BigDecimal> totalsByCategory(String username, YearMonth month);

    /** @return the user's monthly budget, or null if none is set. */
    BigDecimal getBudget(String username);
    void setBudget(String username, BigDecimal monthlyLimit);
}
