package services;

import domain.Expense;
import domain.ExpenseCategory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import persistance.dao.expense.ExpenseDAO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ExpenseServiceTest {

    @Mock
    private ExpenseDAO expenseDAO;

    private ExpenseService service() {
        return new ExpenseService(expenseDAO);
    }

    private static Expense expense(long id, String title, BigDecimal amount, LocalDate date) {
        return new Expense(id, "anna", title, ExpenseCategory.FOOD, amount, date);
    }

    @Test
    void saveValidatesTitleAmountAndDate() {
        assertNotNull(service().save(expense(0, " ", BigDecimal.TEN, LocalDate.now())));
        assertNotNull(service().save(expense(0, "Pizza", new BigDecimal("-1"), LocalDate.now())));
        assertNotNull(service().save(expense(0, "Pizza", BigDecimal.TEN, null)));
        verify(expenseDAO, never()).add(any());
        verify(expenseDAO, never()).update(any());
    }

    @Test
    void saveInsertsNewAndUpdatesExisting() {
        assertNull(service().save(expense(0, "Pizza", BigDecimal.TEN, LocalDate.now())));
        verify(expenseDAO).add(any());

        assertNull(service().save(expense(42, "Pizza", BigDecimal.TEN, LocalDate.now())));
        verify(expenseDAO).update(any());
    }

    @Test
    void monthTotalSumsAllCategories() {
        when(expenseDAO.totalsByCategory("anna", YearMonth.of(2026, 6))).thenReturn(Map.of(
                ExpenseCategory.FOOD, new BigDecimal("12.50"),
                ExpenseCategory.TRANSPORT, new BigDecimal("24.90")
        ));

        assertEquals(new BigDecimal("37.40"), service().getMonthTotal("anna", YearMonth.of(2026, 6)));
    }

    @Test
    void setBudgetRejectsNegativeValues() {
        assertNotNull(service().setBudget("anna", new BigDecimal("-10")));
        assertNotNull(service().setBudget("anna", null));
        verify(expenseDAO, never()).setBudget(any(), any());

        assertNull(service().setBudget("anna", new BigDecimal("400")));
        verify(expenseDAO).setBudget("anna", new BigDecimal("400"));
    }
}
