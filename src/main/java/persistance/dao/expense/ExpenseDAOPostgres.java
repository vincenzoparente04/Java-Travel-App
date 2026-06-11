package persistance.dao.expense;

import domain.Expense;
import domain.ExpenseCategory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import persistance.DataAccessException;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class ExpenseDAOPostgres implements ExpenseDAO {

    private static final Logger log = LoggerFactory.getLogger(ExpenseDAOPostgres.class);

    private final DataSource dataSource;

    public ExpenseDAOPostgres(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void add(Expense expense) {
        String sql = "INSERT INTO expenses (username, title, category, amount, expense_date) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, expense.getUsername());
            stmt.setString(2, expense.getTitle());
            stmt.setString(3, expense.getCategory().name());
            stmt.setBigDecimal(4, expense.getAmount());
            stmt.setDate(5, Date.valueOf(expense.getDate()));
            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    expense.setId(rs.getLong(1));
                }
            }
        } catch (SQLException e) {
            log.error("Failed to insert expense for {}", expense.getUsername(), e);
            throw new DataAccessException("Failed to insert expense", e);
        }
    }

    @Override
    public void update(Expense expense) {
        String sql = "UPDATE expenses SET title = ?, category = ?, amount = ?, expense_date = ? WHERE id = ? AND username = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, expense.getTitle());
            stmt.setString(2, expense.getCategory().name());
            stmt.setBigDecimal(3, expense.getAmount());
            stmt.setDate(4, Date.valueOf(expense.getDate()));
            stmt.setLong(5, expense.getId());
            stmt.setString(6, expense.getUsername());
            stmt.executeUpdate();
        } catch (SQLException e) {
            log.error("Failed to update expense {}", expense.getId(), e);
            throw new DataAccessException("Failed to update expense " + expense.getId(), e);
        }
    }

    @Override
    public void delete(long id, String username) {
        String sql = "DELETE FROM expenses WHERE id = ? AND username = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            stmt.setString(2, username);
            stmt.executeUpdate();
        } catch (SQLException e) {
            log.error("Failed to delete expense {}", id, e);
            throw new DataAccessException("Failed to delete expense " + id, e);
        }
    }

    @Override
    public List<Expense> findByUserAndMonth(String username, YearMonth month) {
        List<Expense> list = new ArrayList<>();
        String sql = """
            SELECT id, username, title, category, amount, expense_date
            FROM expenses
            WHERE username = ? AND expense_date >= ? AND expense_date < ?
            ORDER BY expense_date DESC, id DESC
        """;

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setDate(2, Date.valueOf(month.atDay(1)));
            stmt.setDate(3, Date.valueOf(month.plusMonths(1).atDay(1)));

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new Expense(
                            rs.getLong("id"),
                            rs.getString("username"),
                            rs.getString("title"),
                            ExpenseCategory.valueOf(rs.getString("category")),
                            rs.getBigDecimal("amount"),
                            rs.getDate("expense_date").toLocalDate()
                    ));
                }
            }
        } catch (SQLException e) {
            log.error("Failed to load expenses for {} in {}", username, month, e);
            throw new DataAccessException("Failed to load expenses", e);
        }
        return list;
    }

    @Override
    public Map<ExpenseCategory, BigDecimal> totalsByCategory(String username, YearMonth month) {
        Map<ExpenseCategory, BigDecimal> totals = new EnumMap<>(ExpenseCategory.class);
        String sql = """
            SELECT category, SUM(amount) AS total
            FROM expenses
            WHERE username = ? AND expense_date >= ? AND expense_date < ?
            GROUP BY category
        """;

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setDate(2, Date.valueOf(month.atDay(1)));
            stmt.setDate(3, Date.valueOf(month.plusMonths(1).atDay(1)));

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    totals.put(ExpenseCategory.valueOf(rs.getString("category")), rs.getBigDecimal("total"));
                }
            }
        } catch (SQLException e) {
            log.error("Failed to load expense totals for {} in {}", username, month, e);
            throw new DataAccessException("Failed to load expense totals", e);
        }
        return totals;
    }

    @Override
    public BigDecimal getBudget(String username) {
        String sql = "SELECT monthly_limit FROM budgets WHERE username = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getBigDecimal("monthly_limit") : null;
            }
        } catch (SQLException e) {
            log.error("Failed to load budget for {}", username, e);
            throw new DataAccessException("Failed to load budget", e);
        }
    }

    @Override
    public void setBudget(String username, BigDecimal monthlyLimit) {
        String sql = """
            INSERT INTO budgets (username, monthly_limit) VALUES (?, ?)
            ON CONFLICT (username) DO UPDATE SET monthly_limit = EXCLUDED.monthly_limit
        """;

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setBigDecimal(2, monthlyLimit);
            stmt.executeUpdate();
        } catch (SQLException e) {
            log.error("Failed to set budget for {}", username, e);
            throw new DataAccessException("Failed to set budget", e);
        }
    }
}
